package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

/**
 * Crocodilo do Pantano: inimigo natural dos lizardfolk. Anda na terra e nada rapido.
 * Habilidade MORDIDA MORTAL: prende a vitima (lentidao forte) e causa dano dobrado em quem esta na agua.
 */
public class Crocodilo extends Monster implements Golpeador {

    public Crocodilo(EntityType<? extends Crocodilo> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 34.0D).add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.24D).add(Attributes.ARMOR, 6.0D)
                .add(Attributes.FOLLOW_RANGE, 20.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.4D);
    }

    @Override
    protected PathNavigation createNavigation(Level level) {
        return new AmphibiousPathNavigation(this, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3D, true));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        RaceEnemy.addTargets(this, this.targetSelector, Race.LIZARDFOLK);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public void travel(net.minecraft.world.phys.Vec3 input) {
        if (this.isInWater()) {
            this.moveRelative(0.06F, input);
            this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85D));
        } else {
            super.travel(input);
        }
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 3), this);
            if (living.isInWater()) {
                living.hurt(this.damageSources().mobAttack(this), 4.0F);
            }
        }
        return hit;
    }

    @Override public float getVoicePitch() { return super.getVoicePitch() * com.povosdomundo.alfa.Alfas.voz(this); }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.CROCODILO.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.CROCODILO.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.CROCODILO.morte(); }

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
}
