package com.povosdomundo.entity.monster;

import com.povosdomundo.entity.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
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

/**
 * Troll da Montanha: inimigo natural dos anoes.
 * - REGENERACAO: recupera vida no escuro.
 * - PEDRA AO SOL: sob o sol fica lento e fraco (os anoes atacam de dia!).
 * - TERREMOTO: a cada 6 s golpeia o chao, ferindo e empurrando tudo em volta.
 */
public class Troll extends Monster {

    private int slamCooldown = 60;

    public Troll(EntityType<? extends Troll> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D).add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D).add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        RaceEnemy.addTargets(this, this.targetSelector, Race.ANAO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        boolean sun = RaceEnemy.inSunlight(this);
        if (sun) {
            if (this.tickCount % 40 == 0) {
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, true));
                this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, true));
                if (this.level() instanceof ServerLevel s) {
                    s.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 2.0D, this.getZ(), 8, 0.6D, 0.8D, 0.6D, 0.0D);
                }
            }
        } else if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        if (slamCooldown > 0) slamCooldown--;
        LivingEntity target = this.getTarget();
        if (target != null && slamCooldown == 0 && this.distanceTo(target) < 4.5F && this.onGround()) {
            slamCooldown = 120;
            this.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            RaceEnemy.slam(this, 4.0D, sun ? 4.0F : 7.0F, 1.2D);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.RAVAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override public float getVoicePitch() { return 0.7F; }
}
