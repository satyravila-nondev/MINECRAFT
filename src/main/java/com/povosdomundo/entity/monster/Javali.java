package com.povosdomundo.entity.monster;

import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraft.world.phys.Vec3;

/**
 * Javali Presa-de-Ferro: inimigo natural dos goblins.
 * Habilidade INVESTIDA: a cada 4 s, se o alvo estiver entre 4 e 14 blocos, corre em linha reta
 * e acerta com dano extra e um empurrao forte.
 */
public class Javali extends Monster implements Golpeador {

    private int chargeCooldown = 40;
    private int charging = 0;

    public Javali(EntityType<? extends Javali> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 30.0D).add(Attributes.ATTACK_DAMAGE, 5.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D).add(Attributes.KNOCKBACK_RESISTANCE, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D).add(Attributes.ARMOR, 3.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        RaceEnemy.addTargets(this, this.targetSelector, Race.GOBLIN);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        LivingEntity target = this.getTarget();
        if (chargeCooldown > 0) chargeCooldown--;
        if (charging > 0) {
            charging--;
            if (target != null) {
                Vec3 dir = target.position().subtract(this.position()).multiply(1, 0, 1).normalize();
                this.setDeltaMovement(dir.x * 0.6D, this.getDeltaMovement().y, dir.z * 0.6D);
                this.getLookControl().setLookAt(target);
                if (this.distanceTo(target) < 1.8F) {
                    target.hurt(this.damageSources().mobAttack(this), 8.0F);
                    target.push(dir.x * 1.6D, 0.5D, dir.z * 1.6D);
                    target.hurtMarked = true;
                    charging = 0;
                }
            }
            if (this.level() instanceof ServerLevel s && this.tickCount % 3 == 0) {
                s.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1D, this.getZ(), 2, 0.2D, 0.0D, 0.2D, 0.0D);
            }
        } else if (target != null && chargeCooldown == 0) {
            double d = this.distanceTo(target);
            if (d > 4.0D && d < 14.0D && this.onGround()) {
                charging = 25;
                this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
                chargeCooldown = 80;
                this.playSound(SoundEvents.RAVAGER_ROAR, 0.8F, 1.6F);
            }
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }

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
