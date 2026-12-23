package com.povosdomundo.devorador;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.fera.Capivara;
import com.povosdomundo.item.BussolaItem;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.mata.Caca;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.Locale;

/**
 * Devorador: comeca do tamanho de um cachorro, foge de gente e come o que acha. A cada tantas refeicoes sobe um estagio, ate o quinto.
 * Do terceiro em diante suga o que esta na frente; se engolir algo indigesto, engasga e fica exposto. Ferido, corre atras de comida para se curar.
 * Adulto, vai para a cidade mais proxima. Se ninguem o parar, come ate se fartar e some com o premio.
 */
public class Devorador extends Monster implements Golpeador {

    public static final int MAIOR = 5;
    private static final float[] TAMANHO = {0.5F, 0.85F, 1.3F, 1.9F, 2.7F};
    private static final double[] VIDA = {18, 45, 100, 200, 380}, DANO = {3, 6, 9, 13, 18}, ARMADURA = {0, 2, 5, 8, 10}, PASSO = {0.33D, 0.31D, 0.29D, 0.28D, 0.27D};
    private static final int SUGA = 40, ENGASGO = 100;

    private static final EntityDataAccessor<Integer> ESTAGIO = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);
    /** 0 nada, 1 sugando, 2 engasgado. */
    private static final EntityDataAccessor<Integer> ESTADO = SynchedEntityData.defineId(Devorador.class, EntityDataSerializers.INT);

    private final ServerBossEvent barra = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_6);
    private int comidos = 0, fome = 200, relogio = 0, espera = 100, procura = 0;
    @Nullable private BlockPos destino;
    @Nullable private Lugar.Tipo tipoDestino;
    private int nomeDestino = 0, naCidade = 0;
    private float rumo = 0.0F;

    public Devorador(EntityType<? extends Devorador> tipo, Level mundo) {
        super(tipo, mundo);
        this.setMaxUpStep(1.0F);
        this.setPersistenceRequired();
        aplicar();
        this.setHealth(this.getMaxHealth());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, VIDA[0]).add(Attributes.ATTACK_DAMAGE, DANO[0]).add(Attributes.MOVEMENT_SPEED, PASSO[0])
                .add(Attributes.FOLLOW_RANGE, 40.0D).add(Attributes.ARMOR, 0.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.0D).add(Attributes.ATTACK_KNOCKBACK, 0.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ESTAGIO, 1);
        this.entityData.define(ESTADO, 0);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 9.0F, 1.15D, 1.35D, p -> estagio() == 1));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true) {
            @Override
            public boolean canUse() {
                return estado() == 0 && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return estado() == 0 && super.canContinueToUse();
            }
        });
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return estado() == 0 && destino == null && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 12.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this) {
            @Override
            public boolean canUse() {
                return estagio() > 1 && super.canUse();
            }
        });
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, p -> estagio() >= 3 && p.distanceToSqr(this) < Mth.square(4.0D + estagio() * 4.0D)));
    }

    // ------------------------------------------------------------------ estagio
    public int estagio() {
        return this.entityData.get(ESTAGIO);
    }

    private int estado() {
        return this.entityData.get(ESTADO);
    }

    public boolean sugando() {
        return estado() == 1;
    }

    public boolean engasgado() {
        return estado() == 2;
    }

    public int comidos() {
        return comidos;
    }

    /** Vezes o tamanho do desenho. */
    public float tamanho() {
        return TAMANHO[estagio() - 1];
    }

    /** Qual pele usar: liso, marcado, coberto de restos. */
    public int pele() {
        return estagio() <= 2 ? 0 : estagio() <= 4 ? 1 : 2;
    }

    public void estagio(int novo) {
        this.entityData.set(ESTAGIO, Mth.clamp(novo, 1, MAIOR));
        comidos = 0;
        aplicar();
        this.setHealth(this.getMaxHealth());
    }

    private void aplicar() {
        int i = estagio() - 1;
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(VIDA[i] * DevoradorConfig.VIDA.get());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(DANO[i] * DevoradorConfig.DANO.get());
        this.getAttribute(Attributes.ARMOR).setBaseValue(ARMADURA[i]);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(PASSO[i]);
        this.getAttribute(Attributes.KNOCKBACK_RESISTANCE).setBaseValue(i * 0.25D);
        this.getAttribute(Attributes.ATTACK_KNOCKBACK).setBaseValue(i * 0.4D);
        this.setMaxUpStep(i >= 3 ? 1.6F : 1.0F);
        this.xpReward = 6 * (i + 1) * (i + 1);
        this.refreshDimensions();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dado) {
        super.onSyncedDataUpdated(dado);
        if (ESTAGIO.equals(dado)) this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return super.getDimensions(pose).scale(tamanho());
    }

    // ------------------------------------------------------------------ comer
    /** O que ele aceita como comida. Bicho com dono, com nome ou montado fica de fora. */
    public boolean presa(LivingEntity e) {
        if (!e.isAlive() || e == this || e instanceof Player || e instanceof Devorador || e instanceof Capivara || e.hasCustomName() || e.isVehicle() || e.getMaxHealth() > this.getMaxHealth() * 1.5F) return false;
        if (e instanceof TamableAnimal t && t.isTame() || e instanceof AbstractHorse c && c.isTamed() || e instanceof com.povosdomundo.entity.montaria.Montaria m && m.isTamed()) return false;
        if (e instanceof RaceWarrior) return naCidade > 0;
        return e instanceof Animal || e instanceof Monster && !(e instanceof Creeper) && estagio() >= 2 && e.getMaxHealth() <= this.getMaxHealth();
    }

    /** Quem morre na boca dele nao deixa nada no chao. */
    @Override
    public boolean killedEntity(ServerLevel mundo, LivingEntity morto) {
        if (morto instanceof Player) return super.killedEntity(mundo, morto);
        comer(mundo, morto);
        return false;
    }

    public void comer(ServerLevel mundo, LivingEntity morto) {
        mundo.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BEEF)), morto.getX(), morto.getY() + 0.5D, morto.getZ(), 24, 0.4D, 0.3D, 0.4D, 0.08D);
        this.playSound(Sons.DEVORADOR_COME.get(), 1.0F + estagio() * 0.2F, this.getVoicePitch());
        this.heal(this.getMaxHealth() * 0.12F);
        fome = DevoradorConfig.FOME_SEGUNDOS.get() * 20;
        this.setTarget(null);
        if (estagio() < MAIOR && ++comidos >= DevoradorConfig.REFEICOES.get()) crescer(mundo);
    }

    private void crescer(ServerLevel mundo) {
        float parte = this.getHealth() / this.getMaxHealth();
        estagio(estagio() + 1);
        this.setHealth(this.getMaxHealth() * Math.max(parte, 0.6F));
        mundo.playSound(null, this.blockPosition(), Sons.DEVORADOR_CRESCE.get(), SoundSource.HOSTILE, 1.0F + estagio() * 0.6F, this.getVoicePitch());
        mundo.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(), estagio() * 2, this.getBbWidth() * 0.4D, 0.3D, this.getBbWidth() * 0.4D, 0.0D);
        avisar(mundo, 48.0D + estagio() * 24.0D, Devoradores.texto("cresceu." + estagio()).withStyle(estagio() >= 4 ? ChatFormatting.RED : ChatFormatting.GOLD));
    }

    private void avisar(ServerLevel mundo, double longe, Component o) {
        for (ServerPlayer p : mundo.players()) if (p.distanceToSqr(this) < longe * longe) p.displayClientMessage(o, false);
    }

    @Nullable
    private LivingEntity comida(double raio) {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(raio, 8.0D, raio), this::presa).stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
    }

    // ------------------------------------------------------------------ viver
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel mundo = (ServerLevel) this.level();
        barra.setName(Devoradores.texto("barra", this.getDisplayName(), estagio()));
        barra.setProgress(this.getHealth() / this.getMaxHealth());
        barra.setVisible(estagio() >= 4);
        if (fome > 0) fome--;
        if (espera > 0) espera--;
        if (estado() != 0) {
            relogio--;
            this.getNavigation().stop();
            if (sugando()) sugar(mundo);
            else if (relogio <= 0) this.entityData.set(ESTADO, 0);
            return;
        }
        LivingEntity alvo = this.getTarget();
        if (this.tickCount % 20 == 0) {
            boolean ferido = estagio() >= 3 && this.getHealth() < this.getMaxHealth() * 0.5F;
            if (fome == 0 && (alvo == null || ferido && !presa(alvo))) {
                LivingEntity c = comida(alvo == null ? 32.0D : 20.0D);
                if (c != null) this.setTarget(alvo = c);
                else fome = 100;
            }
            if (naCidade > 0) atacarCidade(mundo);
            else if (estagio() == MAIOR && mundo.dimension() == Level.OVERWORLD) viajar(mundo, alvo);
        }
        if (naCidade > 0 && ++naCidade > DevoradorConfig.CIDADE_MINUTOS.get() * 1200) {
            fartar(mundo);
            return;
        }
        if (estagio() >= 3) {
            if (alvo != null && espera == 0 && this.onGround()) {
                double d = this.distanceTo(alvo) - this.getBbWidth() * 0.5D;
                if (d > 2.0D && d < 9.0D && this.hasLineOfSight(alvo)) comecarASugar();
            }
            if (this.tickCount % 12 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.002D) Caca.pegada(mundo, this.getX(), this.getBlockY(), this.getZ(), this.getYRot());
        }
        if (estagio() >= 4 && this.tickCount % 10 == 0 && this.horizontalCollision && DevoradorConfig.QUEBRA.get()) abrirCaminho(mundo);
    }

    private void abrirCaminho(ServerLevel mundo) {
        if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(mundo, this)) return;
        AABB b = this.getBoundingBox().inflate(0.5D, 0.0D, 0.5D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ))) {
            BlockState s = mundo.getBlockState(p);
            if (s.is(BlockTags.LEAVES) || s.is(BlockTags.FENCES) || s.is(BlockTags.FENCE_GATES)) mundo.destroyBlock(p, true, this);
        }
    }

    // ------------------------------------------------------------------ sugar e engasgar
    public void comecarASugar() {
        this.entityData.set(ESTADO, 1);
        relogio = SUGA;
        rumo = this.getYRot();
        espera = 200 + this.random.nextInt(60);
        this.level().playSound(null, this.blockPosition(), Sons.DEVORADOR_SUGA.get(), SoundSource.HOSTILE, 1.0F + estagio() * 0.4F, this.getVoicePitch());
    }

    private void sugar(ServerLevel mundo) {
        LivingEntity alvo = this.getTarget();
        if (alvo != null) {      // vira devagar: da para correr para o lado
            float quer = (float) Math.toDegrees(Math.atan2(alvo.getZ() - this.getZ(), alvo.getX() - this.getX())) - 90.0F;
            rumo = Mth.approachDegrees(rumo, quer, 2.5F);
        }
        this.setYRot(rumo);      // o ultimo passo que ele dava nao pode vira-lo
        this.yBodyRot = this.yHeadRot = this.getYRot();
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.getYRot());
        Vec3 boca = this.position().add(frente.scale(this.getBbWidth() * 0.6D)).add(0.0D, this.getBbHeight() * 0.35D, 0.0D);
        double alcance = 9.0D + this.getBbWidth() * 0.5D, perto = 1.0D + this.getBbWidth() * 0.35D;
        for (Entity e : mundo.getEntities(this, this.getBoundingBox().inflate(alcance, 3.0D, alcance), e -> (e instanceof ItemEntity || e instanceof LivingEntity l && l.isAlive() && l.getBbWidth() < this.getBbWidth() * 1.2F) && !e.isSpectator() && !(e instanceof Player p && p.isCreative()))) {
            Vec3 ate = boca.subtract(e.position());
            double d = ate.length();
            if (d > alcance || d > perto && ate.normalize().dot(frente) > -0.55D) continue;      // so o que esta diante da boca
            if (e instanceof ItemEntity i && d < perto + 0.4D) {
                if (engolir(mundo, i)) return;
                continue;
            }
            double forca = (e instanceof ItemEntity ? 0.12D : 0.085D) * (e instanceof LivingEntity l ? 1.0D - l.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) * 0.6D : 1.0D);
            Vec3 puxa = ate.normalize().scale(forca);
            e.push(puxa.x, puxa.y * 0.4D, puxa.z);
            e.hurtMarked = true;
        }
        if (relogio % 2 == 0) {
            Vec3 longe = boca.add(frente.scale(6.0D)).add((this.random.nextDouble() - 0.5D) * 5.0D, this.random.nextDouble() * 2.0D - 0.5D, (this.random.nextDouble() - 0.5D) * 5.0D), v = boca.subtract(longe);
            mundo.sendParticles(ParticleTypes.CLOUD, longe.x, longe.y, longe.z, 0, v.x, v.y, v.z, 0.12D);
        }
        if (relogio > 0) return;
        this.entityData.set(ESTADO, 0);
        this.swing(InteractionHand.MAIN_HAND);
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, new AABB(boca, boca).inflate(perto + 0.6D), e -> e != this && this.canAttack(e))) {
            e.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.3F);
        }
    }

    /** Verdadeiro se engasgou. */
    private boolean engolir(ServerLevel mundo, ItemEntity i) {
        ItemStack item = i.getItem();
        boolean ruim = item.is(Devoradores.INDIGESTO), tnt = item.is(Items.TNT);
        if (!ruim && !tnt && !item.isEdible()) return false;      // o que nao presta fica no chao
        if (item.isEdible() && !ruim) this.heal(this.getMaxHealth() * 0.01F * Math.min(8, item.getCount()));
        if (ruim || tnt) item.shrink(1);
        else item.setCount(0);
        if (item.isEmpty()) i.discard();
        else i.setItem(item.copy());
        if (ruim || tnt) engasgar(mundo, tnt);
        return ruim || tnt;
    }

    public void engasgar(ServerLevel mundo, boolean estouro) {
        this.entityData.set(ESTADO, 2);
        relogio = estouro ? ENGASGO + 40 : ENGASGO;
        this.setHealth(Math.max(1.0F, this.getHealth() - this.getMaxHealth() * (estouro ? 0.12F : 0.06F)));
        this.addEffect(new MobEffectInstance(MobEffects.GLOWING, relogio, 0, false, false));
        mundo.playSound(null, this.blockPosition(), Sons.DEVORADOR_ENGASGA.get(), SoundSource.HOSTILE, 1.0F + estagio() * 0.4F, this.getVoicePitch());
        if (estouro) {
            mundo.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.5F, 0.6F);
            mundo.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(), 30, 0.6D, 0.4D, 0.6D, 0.05D);
        }
        avisar(mundo, 32.0D, Devoradores.texto("engasgou").withStyle(ChatFormatting.GREEN));
    }

    /** Engasgado, apanha em dobro. */
    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        return super.hurt(fonte, engasgado() ? quanto * 2.0F : quanto);
    }

    // ------------------------------------------------------------------ cidade
    /** Procurar cidade pesa: um povo por segundo. */
    private void viajar(ServerLevel mundo, @Nullable LivingEntity alvo) {
        int alcance = DevoradorConfig.CIDADE_ALCANCE.get();
        if (alcance == 0) return;
        if (procura < Lugar.Tipo.values().length) {
            Lugar.Tipo t = Lugar.Tipo.values()[procura++];
            BlockPos achou = t == Lugar.Tipo.ARENA ? null : BussolaItem.procurar(mundo, t, this.blockPosition(), 1 + alcance / 900);
            if (achou != null && plano(achou) < (destino == null ? alcance : plano(destino))) {
                destino = achou;
                tipoDestino = t;
                nomeDestino = Lugar.nome(mundo.getSeed(), new ChunkPos(achou));
            }
            if (procura == Lugar.Tipo.values().length && destino != null) avisar(mundo, 200.0D, Devoradores.texto("rumo", Lugar.titulo(tipoDestino, nomeDestino), (int) plano(destino)).withStyle(ChatFormatting.RED));
            return;
        }
        if (destino == null) return;
        Lugar aqui = Lugar.em(mundo, this.blockPosition());
        if (aqui != null && aqui.tipo() == tipoDestino) {
            naCidade = 1;
            avisar(mundo, 200.0D, Devoradores.texto("chegou", Lugar.titulo(tipoDestino, nomeDestino)).withStyle(ChatFormatting.DARK_RED));
            mundo.playSound(null, this.blockPosition(), Sons.DEVORADOR_CRESCE.get(), SoundSource.HOSTILE, 4.0F, 0.7F);
            return;
        }
        if (alvo == null && this.getNavigation().isDone()) {
            Vec3 passo = plano(destino) < 20.0D ? Vec3.atBottomCenterOf(destino) : DefaultRandomPos.getPosTowards(this, 18, 8, Vec3.atBottomCenterOf(destino), Math.PI / 2.0D);
            if (passo != null) this.getNavigation().moveTo(passo.x, passo.y, passo.z, 1.0D);
        }
    }

    private double plano(BlockPos p) {
        return Math.sqrt(Mth.square(p.getX() - this.getX()) + Mth.square(p.getZ() - this.getZ()));
    }

    private void atacarCidade(ServerLevel mundo) {
        for (RaceWarrior w : mundo.getEntitiesOfClass(RaceWarrior.class, this.getBoundingBox().inflate(28.0D, 12.0D, 28.0D), LivingEntity::isAlive)) {
            if (w.getTarget() == null) w.setTarget(this);
            if (this.getTarget() == null) this.setTarget(w);
        }
    }

    /** Comeu a cidade: vai embora por baixo da terra, sem deixar nada. */
    private void fartar(ServerLevel mundo) {
        avisar(mundo, 400.0D, Devoradores.texto("fartou", tipoDestino == null ? Component.empty() : Lugar.titulo(tipoDestino, nomeDestino)).withStyle(ChatFormatting.DARK_RED));
        mundo.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 60, 1.6D, 0.4D, 1.6D, 0.02D);
        mundo.playSound(null, this.blockPosition(), SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 3.0F, 0.8F);
        this.discard();
    }

    // ------------------------------------------------------------------ morrer
    @Override
    protected void dropCustomDeathLoot(DamageSource fonte, int pilhagem, boolean porJogador) {
        super.dropCustomDeathLoot(fonte, pilhagem, porJogador);
        Devoradores.premio(this, pilhagem);
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        if (fonte.getEntity() instanceof ServerPlayer p && naCidade > 0 && tipoDestino != null) {
            Reputacao.mudar(p, Race.valueOf(tipoDestino.name()), 10, true);
            p.displayClientMessage(Devoradores.texto("salvou", Lugar.titulo(tipoDestino, nomeDestino)).withStyle(ChatFormatting.GREEN), false);
        }
    }

    // ------------------------------------------------------------------ gravar
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Estagio", estagio());
        tag.putInt("Comidos", comidos);
        tag.putInt("Fome", fome);
        tag.putInt("NaCidade", naCidade);
        tag.putInt("Procura", procura);
        if (destino != null && tipoDestino != null) {
            tag.put("Destino", NbtUtils.writeBlockPos(destino));
            tag.putString("Cidade", tipoDestino.name().toLowerCase(Locale.ROOT));
            tag.putInt("Nome", nomeDestino);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        float vida = tag.getFloat("Health");
        if (tag.contains("Estagio")) estagio(tag.getInt("Estagio"));
        super.readAdditionalSaveData(tag);
        if (tag.contains("Health")) this.setHealth(vida);
        comidos = tag.getInt("Comidos");
        fome = tag.getInt("Fome");
        naCidade = tag.getInt("NaCidade");
        procura = tag.getInt("Procura");
        for (Lugar.Tipo t : Lugar.Tipo.values()) if (t.name().toLowerCase(Locale.ROOT).equals(tag.getString("Cidade"))) tipoDestino = t;
        destino = tipoDestino == null ? null : NbtUtils.readBlockPos(tag.getCompound("Destino"));
        nomeDestino = tag.getInt("Nome");
    }

    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * (1.75F - estagio() * 0.2F); }
    @Override protected float getSoundVolume() { return 0.6F + estagio() * 0.25F; }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.DEVORADOR.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.DEVORADOR.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.DEVORADOR.morte(); }

    // ------------------------------------------------------------------ animacao
    private final Movimento movimento = new Movimento();

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ESPECIAL) movimento.especial(this.tickCount);
        else super.handleEntityEvent(evento);
    }
}
