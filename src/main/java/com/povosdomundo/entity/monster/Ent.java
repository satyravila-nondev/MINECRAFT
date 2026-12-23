package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

/**
 * Ent Corrompido: inimigo natural dos elfos. Uma arvore antiga tomada pela corrupcao.
 * - RAIZES: a cada 5 s ergue os galhos e prende o alvo no chao (lentidao extrema) e causa dano.
 * - FRAQUEZA AO FOGO: recebe o dobro de dano de fogo.
 */
public class Ent extends Monster implements Golpeador {

    private int rootCooldown = 60;
    private int preparo = 0;

    public Ent(EntityType<? extends Ent> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 70.0D).add(Attributes.ATTACK_DAMAGE, 8.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.22D).add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.6D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        RaceEnemy.addTargets(this, this.targetSelector, Race.ELFO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        if (rootCooldown > 0) rootCooldown--;
        LivingEntity target = this.getTarget();
        if (target != null && rootCooldown == 0 && this.distanceTo(target) < 12.0F && this.hasLineOfSight(target)) {
            rootCooldown = 100;
            preparo = PREPARO;
            this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
            this.playSound(Sons.Voz.ENT.dor(), 1.5F, 0.8F);
        } else if (preparo > 0) {
            this.getNavigation().stop();
            if (--preparo > 0 || target == null || this.distanceTo(target) >= 12.0F || !this.hasLineOfSight(target)) return;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 5), this);
            target.hurt(this.damageSources().mobAttack(this), 3.0F);
            if (this.level() instanceof ServerLevel s) {
                s.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState()),
                        target.getX(), target.getY() + 0.2D, target.getZ(), 40, 0.5D, 0.3D, 0.5D, 0.1D);
            }
            this.playSound(Sons.RAIZES.get(), 1.4F, 1.1F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) {
            amount *= 2.0F;
        }
        return super.hurt(source, amount);
    }

    /** Quem monta no Alfa cansado senta nos ombros. */
    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.88D;
    }

    @Override public float getVoicePitch() { return super.getVoicePitch() * com.povosdomundo.alfa.Alfas.voz(this); }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.ENT.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.ENT.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.ENT.morte(); }

    /** Durante o aviso do golpe especial ele nao da golpes comuns: da tempo de sair de perto. */
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity alvo) {
        return preparo == 0 && super.doHurtTarget(alvo);
    }

    public boolean preparando() {
        return preparo > 0;
    }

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
