package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Aranha de Cristal: inimiga natural dos kobolds. Escala paredes como a aranha comum.
 * - Picada envenena.
 * - ESTILHACO: ao cair para metade da vida, explode em cristais que ferem e deixam lento quem esta perto.
 */
public class AranhaCristal extends Spider implements Golpeador {

    private boolean shattered = false;

    public AranhaCristal(EntityType<? extends AranhaCristal> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Spider.createAttributes()
                .add(Attributes.MAX_HEALTH, 26.0D).add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ARMOR, 4.0D).add(Attributes.MOVEMENT_SPEED, 0.32D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        RaceEnemy.addTargets(this, this.targetSelector, Race.KOBOLD);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && target instanceof LivingEntity living) {
            living.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0), this);
        }
        return hit;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean result = super.hurt(source, amount);
        if (result && !shattered && this.isAlive() && this.getHealth() < this.getMaxHealth() / 2
                && this.level() instanceof ServerLevel level) {
            shattered = true;
            AABB box = this.getBoundingBox().inflate(3.0D);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != this)) {
                e.hurt(this.damageSources().mobAttack(this), 4.0F);
                e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1), this);
            }
            level.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY() + 0.5D, this.getZ(), 30, 1.2D, 0.6D, 1.2D, 0.05D);
            this.playSound(net.minecraft.sounds.SoundEvents.AMETHYST_CLUSTER_BREAK, 1.5F, 0.8F);
        }
        return result;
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

    @Override public float getVoicePitch() { return super.getVoicePitch() * com.povosdomundo.alfa.Alfas.voz(this); }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.ARANHA.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.ARANHA.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.ARANHA.morte(); }
}
