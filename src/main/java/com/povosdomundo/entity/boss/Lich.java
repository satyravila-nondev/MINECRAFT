package com.povosdomundo.entity.boss;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.portal.Arena;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;

/**
 * Boss do portao 5, o ultimo.
 * - TIRO: bola de gelo em linha reta, a cada 2 s, enquanto recua para manter distancia.
 * - CHAO GELADO: um anel branco aparece embaixo de cada jogador; 1,4 s depois o circulo congela, prende quem ficou e vira gelo liso por 8 s.
 * - ESFERA: junta o gelo entre os bracos (1,2 s) e solta uma esfera lenta que persegue e ricocheteia entre os jogadores; se ha um so,
 *   ela volta no Lich e parte de novo, cada vez mais rapida. Da para rebate-la com um golpe ou uma flecha, e ai fere o Lich.
 * - NOVA: quem fica colado nele leva um estouro de gelo que empurra para longe.
 * - FURIA na metade da vida: congela tambem o chao em volta dele, a esfera ricocheteia mais e tudo volta mais cedo.
 */
public class Lich extends BossDaArena {

    private enum Especial { NENHUM, CHAO, ESFERA, NOVA }

    private static final double PERTO = 4.0D, IDEAL_MINIMO = 7.0D, IDEAL_MAXIMO = 14.0D, ALCANCE = 30.0D, BORDA = 25.0D, RAIO_NOVA = 5.0D;
    private static final float DANO_TIRO = 14.0F, DANO_ESFERA = 14.0F, DANO_NOVA = 12.0F;
    private static final int JUNTAR = 24;

    private final List<ChaoGelado> gelos = new ArrayList<>();
    private Especial especial = Especial.NENHUM;
    private int relogio = 0;
    private int esperaTiro = 30, esperaChao = 60, esperaEsfera = 140, esperaNova = 60;
    @Nullable
    private EsferaGelo esfera;

    public Lich(EntityType<? extends Lich> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.WHITE);
        this.xpReward = 1000;
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CAJADO_INVERNO.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 900.0D).add(Attributes.ATTACK_DAMAGE, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.28D).add(Attributes.ARMOR, 12.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new Distancia());
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    @Override
    public int portao() {
        return 5;
    }

    @Override
    public Golpe golpe() {
        return Golpe.CAJADO;
    }

    @Override
    protected boolean ocupado() {
        return especial != Especial.NENHUM;
    }

    @Override
    protected void enfurecer() {
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
        esperaChao = Math.min(esperaChao, 10);
        esperaEsfera = Math.min(esperaEsfera, 60);
    }

    /** A esfera que esta no ar, se houver. So uma por vez. */
    @Nullable
    public EsferaGelo esfera() {
        return esfera;
    }

    public boolean chaoGelado() {
        return !gelos.isEmpty();
    }

    @Override
    protected void lutar() {
        gelos.removeIf(g -> !g.tick());
        if (esfera != null && esfera.isRemoved()) esfera = null;
        if (esperaTiro > 0) esperaTiro--;
        if (esperaChao > 0) esperaChao--;
        if (esperaNova > 0) esperaNova--;
        if (esperaEsfera > 0 && esfera == null) esperaEsfera--;
        LivingEntity alvo = this.getTarget();
        switch (especial) {
            case CHAO -> congelarChao();
            case ESFERA -> juntarEsfera(alvo);
            case NOVA -> estourar();
            default -> {
                if (!serve(alvo)) return;
                boolean ve = this.distanceTo(alvo) < ALCANCE && this.hasLineOfSight(alvo);
                if (esperaNova == 0 && !inimigos(PERTO).isEmpty()) comecar(Especial.NOVA, EVENTO_ESPECIAL, SoundEvents.EVOKER_PREPARE_ATTACK);
                else if (esperaEsfera == 0 && ve) comecar(Especial.ESFERA, EVENTO_PROVOCAR, SoundEvents.EVOKER_PREPARE_SUMMON);
                else if (esperaChao == 0 && this.distanceTo(alvo) < ALCANCE) comecar(Especial.CHAO, EVENTO_ESPECIAL, SoundEvents.EVOKER_CAST_SPELL);
                else if (esperaTiro == 0 && ve) atirar(alvo);
            }
        }
    }

    private void comecar(Especial qual, byte evento, SoundEvent som) {
        especial = qual;
        relogio = 0;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, evento);
        this.playSound(som, 2.5F, 0.6F);
    }

    private void acabar() {
        especial = Especial.NENHUM;
        relogio = 0;
    }

    private List<LivingEntity> inimigos(double raio) {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(raio, 5.0D, raio), e ->
                e != this && (e instanceof Player || e == this.getTarget()) && serve(e) && this.distanceTo(e) < raio);
    }

    /** Entre as maos, na frente do peito. */
    private Vec3 maos() {
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.yBodyRot);
        return this.position().add(frente.x * 1.5D, this.getBbHeight() * 0.62D, frente.z * 1.5D);
    }

    // ------------------------------------------------------------------ tiro
    private void atirar(LivingEntity alvo) {
        esperaTiro = emFuria() ? 30 : 40;
        this.swing(InteractionHand.MAIN_HAND);
        this.playSound(SoundEvents.SNOW_GOLEM_SHOOT, 2.0F, 0.5F);
        Vec3 origem = maos();
        EsferaGelo.atirar(this, origem, alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D).subtract(origem), DANO_TIRO);
    }

    // ------------------------------------------------------------------ chao gelado
    private void congelarChao() {
        this.getNavigation().stop();
        if (++relogio == PREPARO && this.level() instanceof ServerLevel s) {
            for (LivingEntity e : inimigos(ALCANCE)) gelos.add(new ChaoGelado(s, this, piso(e.position())));
            if (emFuria()) gelos.add(new ChaoGelado(s, this, piso(this.position())));
            esperaChao = emFuria() ? 130 : 190;
        }
        if (relogio >= PREPARO * 2) acabar();
    }

    /** Quem estiver no ar tem o gelo no chao embaixo dele. */
    private Vec3 piso(Vec3 p) {
        for (int i = 0; i < 5; i++) {
            net.minecraft.core.BlockPos b = net.minecraft.core.BlockPos.containing(p.x, p.y - 0.5D - i, p.z);
            if (this.level().getBlockState(b).isCollisionShapeFullBlock(this.level(), b)) return new Vec3(p.x, b.getY() + 1.0D, p.z);
        }
        return p;
    }

    private void derreterTudo() {
        gelos.forEach(ChaoGelado::derreter);
        gelos.clear();
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        if (this.isDeadOrDying()) derreterTudo();
    }

    @Override
    public void remove(RemovalReason motivo) {
        derreterTudo();
        super.remove(motivo);
    }

    // ------------------------------------------------------------------ esfera
    private void juntarEsfera(@Nullable LivingEntity alvo) {
        this.getNavigation().stop();
        if (!serve(alvo)) {
            esperaEsfera = 40;
            acabar();
            return;
        }
        this.getLookControl().setLookAt(alvo, 60.0F, 60.0F);
        float giro = (float) Math.toDegrees(Math.atan2(this.getX() - alvo.getX(), alvo.getZ() - this.getZ()));
        this.setYRot(giro);
        this.setYBodyRot(giro);
        Vec3 maos = maos();
        if (this.level() instanceof ServerLevel s) {
            double r = 1.6D * (1.0D - relogio / (double) JUNTAR);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI / 3.0D * i + relogio * 0.35D;
                s.sendParticles(ParticleTypes.SNOWFLAKE, maos.x + Math.cos(a) * r, maos.y + Math.sin(a) * r, maos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            s.sendParticles(ParticleTypes.END_ROD, maos.x, maos.y, maos.z, 1, 0.1D, 0.1D, 0.1D, 0.01D);
        }
        if (++relogio < JUNTAR) return;
        esfera = EsferaGelo.perseguir(this, maos, alvo, emFuria() ? 9 : 6, DANO_ESFERA, emFuria() ? 0.60D : 0.48D);
        this.playSound(SoundEvents.WITHER_SHOOT, 1.6F, 1.5F);
        esperaEsfera = emFuria() ? 140 : 200;
        esperaTiro = 40;
        acabar();
    }

    // ------------------------------------------------------------------ nova
    private void estourar() {
        this.getNavigation().stop();
        if (++relogio == PREPARO) {
            esperaNova = emFuria() ? 100 : 150;
            this.playSound(SoundEvents.GLASS_BREAK, 3.0F, 0.5F);
            if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 1.0D, this.getZ(), 160, 0.6D, 0.6D, 0.6D, 0.45D);
            for (LivingEntity e : inimigos(RAIO_NOVA)) {
                if (!e.hurt(this.damageSources().indirectMagic(this, this), DANO_NOVA)) continue;
                e.knockback(1.6D, this.getX() - e.getX(), this.getZ() - e.getZ());
                e.hurtMarked = true;
            }
        }
        if (relogio >= PREPARO * 2) acabar();
    }

    /** Fica a meia distancia: chega perto se o alvo sumiu de vista ou esta longe, recua se ele encosta. */
    private final class Distancia extends Goal {

        private int repensar = 0;

        private Distancia() {
            this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return serve(getTarget());
        }

        @Override
        public void start() {
            setAggressive(true);
            repensar = 0;
        }

        @Override
        public void stop() {
            setAggressive(false);
            getNavigation().stop();
        }

        @Override
        public boolean requiresUpdateEveryTick() {
            return true;
        }

        @Override
        public void tick() {
            LivingEntity alvo = getTarget();
            if (alvo == null || ocupado()) return;
            getLookControl().setLookAt(alvo, 40.0F, 40.0F);
            if (--repensar > 0) return;
            repensar = 10;
            double longe = distanceTo(alvo);
            if (longe > IDEAL_MAXIMO || !hasLineOfSight(alvo)) {
                getNavigation().moveTo(alvo, 1.0D);
            } else if (longe < IDEAL_MINIMO) {
                Vec3 fuga = position().subtract(alvo.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(8.0D);
                for (float a : new float[]{0.0F, 0.8F, -0.8F, 1.6F, -1.6F}) {
                    Vec3 p = position().add(fuga.yRot(a));
                    double dx = p.x - Arena.CENTRO.getX() - 0.5D, dz = p.z - Arena.CENTRO.getZ() - 0.5D;
                    if (level().dimension() == Arena.DIMENSAO && dx * dx + dz * dz > BORDA * BORDA) continue;
                    if (getNavigation().moveTo(p.x, p.y, p.z, 0.9D)) return;
                }
            } else {
                getNavigation().stop();
            }
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.EVOKER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SKELETON_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WITHER_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.5F; }
}
