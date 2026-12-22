package com.povosdomundo.invocador;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.entity.boss.MeiaDistancia;
import com.povosdomundo.event.Atordoar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/**
 * O boss final, chamado no altar do Overworld. Tres orbes giram em volta dele e mostram, antes de cada magia, a combinacao dela.
 * - Vida cheia: uma magia por vez, so as de um elemento.
 * - Com 60%: as dez magias, e o Tornado ja vem com o Meteoro no lugar da queda.
 * - Com 25%: duas magias seguidas, e o Raio Solar cai em todos ao mesmo tempo.
 */
public class Invocador extends BossDaArena {

    private static final EntityDataAccessor<Integer> ORBES = SynchedEntityData.defineId(Invocador.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> CONJURANDO = SynchedEntityData.defineId(Invocador.class, EntityDataSerializers.BOOLEAN);

    private static final String ESTALO = PovosDoMundo.MOD_ID + ":estalo", ESTALO_ESPERA = PovosDoMundo.MOD_ID + ":estalo_espera";
    private static final double ALCANCE = 36.0D, LONGE_DO_ALTAR = 48.0D, PLATEIA = 96.0D;
    private static final float FASE_2 = 0.60F, FASE_3 = 0.25F;
    /** O jogo nao deixa nenhuma vida passar de 1024. Com 1000 e esta divisao do dano, ele aguenta como se tivesse 1200. */
    private static final float DUREZA = 1.2F;
    private static final int DURA_ESTALO = 110, DURA_FANTASMA = 80, DURA_PRONTIDAO = 130, ABANDONO = 1200, MAXIMO_FORJADOS = 4;

    private final Deque<Feitico> recentes = new ArrayDeque<>();
    private final List<EspiritoForja> forjados = new ArrayList<>();
    @Nullable
    private Feitico conjurando;
    @Nullable
    private Feitico emSeguida;
    @Nullable
    private Vec3 miraEmSeguida;
    @Nullable
    private BlockPos altar;
    private int relogio = 0, preparo = 0, espera = 50, esperaBola = 30, fantasma = 0, prontidao = 0, sozinho = 0;
    private boolean dupla = false;
    /** Na tela: 0 = orbes em volta do corpo, 1 = juntas acima das maos. */
    private float junta = 0.0F, juntaAntes = 0.0F;

    public Invocador(EntityType<? extends Invocador> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.PURPLE);
        this.xpReward = 2000;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 1000.0D).add(Attributes.ATTACK_DAMAGE, 26.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ORBES, Feitico.EXPLOSAO.codigo());
        this.entityData.define(CONJURANDO, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeiaDistancia(this, 7.0D, 15.0D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    /** Ele nao guarda portao nenhum: fica fora da contagem da arena. */
    @Override
    public int portao() {
        return 6;
    }

    @Override
    public Golpe golpe() {
        return Golpe.MAOS;
    }

    @Override
    public boolean ocupado() {
        return conjurando != null;
    }

    @Override
    protected float inicioDaFuria() {
        return FASE_2;
    }

    @Override
    protected void enfurecer() {
        espera = Math.min(espera, 20);
    }

    public int fase() {
        return this.getHealth() <= this.getMaxHealth() * FASE_3 ? 3 : emFuria() ? 2 : 1;
    }

    /** A orbe i (0 a 2) neste momento. */
    public Orbe orbe(int i) {
        return Feitico.orbe(this.entityData.get(ORBES), i);
    }

    public boolean conjura() {
        return this.entityData.get(CONJURANDO);
    }

    public float junta(float parcial) {
        return Mth.lerp(parcial, juntaAntes, junta);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide) return;
        juntaAntes = junta;
        junta += ((conjura() ? 1.0F : 0.0F) - junta) * 0.25F;
    }

    public void nascerNoAltar(BlockPos altar) {
        this.altar = altar.immutable();
    }

    /** Quem as magias dele atingem: jogadores, quem ele persegue e quem briga com ele. */
    public boolean enfrenta(LivingEntity e) {
        return serve(e) && (e instanceof Player || e == this.getTarget() || e instanceof Mob m && m.getTarget() == this);
    }

    private List<LivingEntity> inimigos(double raio) {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(raio, raio * 0.5D, raio), e -> enfrenta(e) && this.distanceTo(e) < raio);
    }

    // ------------------------------------------------------------------ luta
    @Override
    protected void lutar() {
        ServerLevel mundo = (ServerLevel) this.level();
        if (voltarAoAltar(mundo)) return;
        forjados.removeIf(f -> !f.isAlive());
        if (this.tickCount % 5 == 0) mostrarEstalo(mundo);
        if (prontidao > 0 && --prontidao == 0) this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.30D);
        if (prontidao > 0 && prontidao % 4 == 0) mundo.sendParticles(ParticleTypes.ELECTRIC_SPARK, this.getX(), this.getY() + 1.4D, this.getZ(), 4, 0.5D, 0.8D, 0.5D, 0.1D);
        if (fantasma > 0) {
            if (fantasma % 3 == 0) mundo.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.1D, this.getZ(), 3, 0.2D, 0.02D, 0.2D, 0.0D);      // as pegadas que o entregam
            if (--fantasma == 0) aparecer();
        }
        LivingEntity alvo = this.getTarget();
        if (conjurando != null) {
            conjurar(mundo, alvo);
            return;
        }
        if (!serve(alvo)) return;
        if (espera > 0) espera--;
        if (esperaBola > 0) esperaBola--;
        boolean ve = this.distanceTo(alvo) < ALCANCE && this.hasLineOfSight(alvo);
        if (fantasma > 0) return;
        if (espera == 0 && this.distanceTo(alvo) < ALCANCE) comecar(emSeguida != null ? emSeguida : escolher(alvo, ve));
        else if (esperaBola == 0 && ve) bola(alvo);
    }

    /** Longe demais do altar ele volta; sem ninguem por perto por um minuto, vai embora e o altar pode chama-lo de novo. */
    private boolean voltarAoAltar(ServerLevel mundo) {
        if (altar == null) return false;
        sozinho = mundo.getNearestPlayer(this, PLATEIA) == null ? sozinho + 1 : 0;
        if (sozinho > ABANDONO) {
            this.discard();
            return true;
        }
        if (this.tickCount % 20 != 0 || this.distanceToSqr(Vec3.atCenterOf(altar)) < LONGE_DO_ALTAR * LONGE_DO_ALTAR) return false;
        surgir(mundo, Magia.piso(mundo, Vec3.atBottomCenterOf(altar).add(4.0D, 1.0D, 4.0D)));
        return false;
    }

    private void surgir(ServerLevel mundo, Vec3 la) {
        mundo.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.4D, this.getZ(), 60, 0.4D, 0.9D, 0.4D, 0.05D);
        this.teleportTo(la.x, la.y, la.z);
        this.getNavigation().stop();
        this.playSound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 2.0F, 1.2F);
    }

    // ------------------------------------------------------------------ escolha
    /** Sorteia uma magia que faca sentido agora e que nao tenha saido ha pouco. */
    private Feitico escolher(LivingEntity alvo, boolean ve) {
        List<Feitico> podem = new ArrayList<>(Arrays.stream(Feitico.values()).filter(f -> faseDe(f) <= fase() && cabe(f, alvo, ve)).toList());
        if (podem.size() > 1) podem.removeIf(f -> recentes.contains(f) && podem.size() > 1);
        return podem.isEmpty() ? Feitico.RAIO : podem.get(this.random.nextInt(podem.size()));
    }

    static int faseDe(Feitico f) {
        return f.puro() ? 1 : 2;
    }

    private boolean cabe(Feitico f, LivingEntity alvo, boolean ve) {
        double longe = this.distanceTo(alvo);
        return switch (f) {
            case FANTASMA -> longe < 9.0D;
            case MURALHA -> ve && longe > 5.0D && longe < 20.0D;
            case EXPLOSAO -> ve && longe < 14.0D;
            case TORNADO -> ve && longe < 24.0D;
            case PRONTIDAO -> ve && prontidao == 0;
            case FORJADOS -> forjados.size() < MAXIMO_FORJADOS;
            default -> true;
        };
    }

    /** As orbes ja mudam no comeco do preparo: e o aviso. Quanto mais ferido ele esta, menos tempo da. */
    public void comecar(Feitico f) {
        conjurando = f;
        relogio = 0;
        preparo = emSeguida != null ? 14 : switch (fase()) { case 1 -> 34; case 2 -> 27; default -> 22; };
        this.entityData.set(ORBES, f.codigo());
        this.entityData.set(CONJURANDO, true);
        recentes.addLast(f);
        while (recentes.size() > (fase() == 1 ? 1 : 4)) recentes.removeFirst();
        this.getNavigation().stop();
        this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 2.0F, 1.3F);
    }

    @Nullable
    public Feitico conjurando() {
        return conjurando;
    }

    private void conjurar(ServerLevel mundo, @Nullable LivingEntity alvo) {
        this.getNavigation().stop();
        if (serve(alvo)) this.getLookControl().setLookAt(alvo, 60.0F, 60.0F);
        if (++relogio == Math.max(1, preparo - PREPARO)) mundo.broadcastEntityEvent(this, EVENTO_ESPECIAL);      // as maos descem junto com a magia
        for (int i = 0; i < 3; i++) if ((relogio + i) % 3 == 0) mundo.sendParticles(orbe(i).particula, this.getX(), this.getY() + 1.6D, this.getZ(), 1, 0.7D, 0.5D, 0.7D, 0.02D);
        if (relogio < preparo) return;
        Feitico f = conjurando;
        conjurando = null;
        this.entityData.set(CONJURANDO, false);
        boolean seguida = emSeguida == f;
        emSeguida = null;
        if (serve(alvo)) lancar(mundo, f, alvo, seguida);
        miraEmSeguida = null;
        if (emSeguida == null && fase() == 3 && !dupla && !seguida) {      // a segunda da dupla
            dupla = true;
            espera = 8;
        } else if (emSeguida == null) {
            dupla = false;
            espera = switch (fase()) { case 1 -> 80; case 2 -> 60; default -> 55; };
        }
        esperaBola = Math.max(esperaBola, 14);
    }

    // ------------------------------------------------------------------ as dez magias
    private void lancar(ServerLevel mundo, Feitico f, LivingEntity alvo, boolean seguida) {
        Vec3 ate = alvo.position().subtract(this.position()), rumo = ate.multiply(1.0D, 0.0D, 1.0D).normalize();
        switch (f) {
            case ESTALO -> {
                som(SoundEvents.PLAYER_HURT_FREEZE, 0.6F);
                for (LivingEntity e : inimigos(ALCANCE)) e.getPersistentData().putLong(ESTALO, mundo.getGameTime() + DURA_ESTALO);
            }
            case FANTASMA -> sumir(mundo, alvo);
            case MURALHA -> Magia.soltar(this, Magia.Tipo.MURALHA, Orbe.QUAS, Magia.piso(mundo, alvo.position().subtract(rumo.scale(2.5D))), rumo, 1.0F);
            case PULSO -> Magia.soltar(this, Magia.Tipo.PULSO, Orbe.WEX, Magia.piso(mundo, alvo.position()), rumo, 1.0F);
            case TORNADO -> Magia.soltar(this, Magia.Tipo.TORNADO, Orbe.WEX, Magia.piso(mundo, this.position().add(rumo.scale(1.5D))), rumo, 1.0F);
            case PRONTIDAO -> {
                som(SoundEvents.TRIDENT_THUNDER, 1.8F);
                prontidao = DURA_PRONTIDAO;
                esperaBola = 0;
                this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.42D);
            }
            case RAIO -> {
                for (LivingEntity e : fase() == 3 ? inimigos(ALCANCE) : List.of(alvo)) Magia.soltar(this, Magia.Tipo.RAIO, Orbe.EXORT, Magia.piso(mundo, e.position()), rumo, 1.0F);
            }
            case FORJADOS -> {
                som(SoundEvents.BLAZE_AMBIENT, 0.7F);
                for (int i = -1; i <= 1; i += 2) {
                    if (forjados.size() >= MAXIMO_FORJADOS) break;
                    EspiritoForja e = EspiritoForja.chamar(mundo, this, Magia.piso(mundo, this.position().add(-rumo.z * 2.2D * i, 0.5D, rumo.x * 2.2D * i)), alvo);
                    if (e != null) forjados.add(e);
                }
            }
            case METEORO -> {
                Vec3 onde = seguida && miraEmSeguida != null ? miraEmSeguida : Magia.piso(mundo, alvo.position().subtract(rumo.scale(3.0D)));
                Magia.soltar(this, Magia.Tipo.METEORO, Orbe.EXORT, onde, rumo, 1.0F);
            }
            case EXPLOSAO -> Magia.soltar(this, Magia.Tipo.EXPLOSAO, Orbe.WEX, this.position(), rumo, 1.0F);
        }
    }

    private void som(SoundEvent s, float tom) {
        this.playSound(s, 2.5F, tom);
    }

    /** O Tornado dele pegou alguem: o Meteoro ja vem, para cair onde a pessoa vai cair. */
    void levantou(LivingEntity e) {
        if (fase() == 1 || emSeguida != null || conjurando != null || !(this.level() instanceof ServerLevel mundo)) return;
        emSeguida = Feitico.METEORO;
        miraEmSeguida = Magia.piso(mundo, e.position().add(e.getDeltaMovement().multiply(8.0D, 0.0D, 8.0D)));
        espera = 0;
        this.setTarget(e);
    }

    private void bola(LivingEntity alvo) {
        esperaBola = prontidao > 0 ? 9 : fase() == 1 ? 36 : 28;
        this.swing(InteractionHand.MAIN_HAND);
        Orbe o = orbe(this.random.nextInt(3));
        som(o == Orbe.EXORT ? SoundEvents.BLAZE_SHOOT : o == Orbe.QUAS ? SoundEvents.SNOW_GOLEM_SHOOT : SoundEvents.ILLUSIONER_CAST_SPELL, 1.3F);
        Vec3 origem = this.position().add(0.0D, this.getBbHeight() * 0.7D, 0.0D);
        Magia.soltar(this, Magia.Tipo.BOLA, o, origem, alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D).subtract(origem), 1.0F);
    }

    // ------------------------------------------------------------------ andar fantasma
    private void sumir(ServerLevel mundo, LivingEntity alvo) {
        Vec3 la = this.position();
        for (int i = 0; i < 12; i++) {
            double a = this.random.nextDouble() * Math.PI * 2.0D;
            Vec3 p = Magia.piso(mundo, alvo.position().add(Math.cos(a) * 12.0D, 0.0D, Math.sin(a) * 12.0D));
            if (mundo.noCollision(this, this.getBoundingBox().move(p.subtract(this.position())))) {
                la = p;
                break;
            }
        }
        for (LivingEntity e : inimigos(6.0D)) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false, true), this);
        fantasma = DURA_FANTASMA;
        this.setInvisible(true);
        surgir(mundo, la);
    }

    private void aparecer() {
        fantasma = 0;
        this.setInvisible(false);
        espera = Math.min(espera, 5);
        this.playSound(SoundEvents.ILLUSIONER_PREPARE_MIRROR, 2.0F, 1.2F);
    }

    /** Um golpe quebra a invisibilidade. */
    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean entrou = super.hurt(fonte, dano / DUREZA);
        if (entrou && fantasma > 0 && !this.level().isClientSide) aparecer();
        return entrou;
    }

    // ------------------------------------------------------------------ estalo gelido
    public static boolean noEstalo(LivingEntity e) {
        return e.getPersistentData().getLong(ESTALO) > e.level().getGameTime();
    }

    private void mostrarEstalo(ServerLevel mundo) {
        for (LivingEntity e : inimigos(PLATEIA)) if (noEstalo(e)) mundo.sendParticles(ParticleTypes.SNOWFLAKE, e.getX(), e.getY() + e.getBbHeight() * 0.6D, e.getZ(), 6, 0.4D, 0.5D, 0.4D, 0.02D);
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class Eventos {

        /** Enquanto o Estalo Gelido dura, cada golpe que entra trava a pessoa por um instante. */
        @SubscribeEvent
        public static void aoFerir(LivingHurtEvent event) {
            LivingEntity e = event.getEntity();
            if (e.level().isClientSide || event.getAmount() < 1.0F || event.getSource().getEntity() == null || !noEstalo(e)) return;
            long agora = e.level().getGameTime();
            if (e.getPersistentData().getLong(ESTALO_ESPERA) > agora) return;
            e.getPersistentData().putLong(ESTALO_ESPERA, agora + 16);
            Atordoar.aplicar(e, 9, null);
            e.level().playSound(null, e.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, SoundSource.PLAYERS, 1.0F, 1.3F);
        }
    }

    /** Carta do Invocador: um dos tres elementos, sorteado. Gelo prende, vento joga para o alto e fogo queima. */
    public static void elemento(LivingEntity atacante, LivingEntity alvo) {
        Orbe o = Orbe.de(atacante.getRandom().nextInt(3));
        switch (o) {
            case QUAS -> {
                alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3), atacante);
                alvo.setTicksFrozen(Math.max(alvo.getTicksFrozen(), 100));
            }
            case WEX -> {
                double solto = 1.0D - Math.min(1.0D, alvo.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
                alvo.setDeltaMovement(alvo.getDeltaMovement().add(0.0D, 0.75D * solto, 0.0D));
                alvo.hurtMarked = true;
            }
            case EXORT -> alvo.setSecondsOnFire(6);
        }
        if (alvo.level() instanceof ServerLevel s) s.sendParticles(o.particula, alvo.getX(), alvo.getY() + alvo.getBbHeight() * 0.5D, alvo.getZ(), 24, 0.4D, 0.6D, 0.4D, 0.05D);
    }

    // ------------------------------------------------------------------ fim
    @Override
    public void die(DamageSource fonte) {
        boolean primeira = !this.isRemoved() && !this.dead;
        super.die(fonte);
        if (!primeira || !(this.level() instanceof ServerLevel mundo)) return;
        this.setInvisible(false);
        List<ServerPlayer> venceram = mundo.players().stream().filter(p -> !p.isSpectator() && p.distanceToSqr(this) < PLATEIA * PLATEIA || lutou(p)).toList();
        for (ServerPlayer p : venceram) p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 1.0F);
        Historia.contar("invocador", 4, venceram);
    }

    @Override
    public void remove(RemovalReason motivo) {
        if (!this.level().isClientSide) forjados.forEach(EspiritoForja::discard);
        super.remove(motivo);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (altar != null) nbt.put("Altar", NbtUtils.writeBlockPos(altar));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("Altar")) altar = NbtUtils.readBlockPos(nbt.getCompound("Altar"));
        this.setInvisible(false);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.ILLUSIONER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.ILLUSIONER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ILLUSIONER_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.8F; }
}
