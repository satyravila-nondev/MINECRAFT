package com.povosdomundo.fera;

import com.povosdomundo.Sons;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Lebre Galhada: corre mais que qualquer jogador, desvia de flecha e imita um creeper nas suas costas enquanto foge. So cai em laco com cenoura dourada. */
public class LebreGalhada extends Animal {

    private int susto = 0;

    public LebreGalhada(EntityType<? extends LebreGalhada> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 10;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes().add(Attributes.MAX_HEALTH, 10.0D).add(Attributes.MOVEMENT_SPEED, 0.34D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 2.0D));
        this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, 16.0F, 1.5D, 1.9D, p -> assusta((Player) p)));
        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    /** Agachado, da para chegar a sete blocos; em pe, ela ouve de longe. */
    private boolean assusta(Player p) {
        return !p.isSpectator() && !p.isCreative() && (!p.isCrouching() || p.distanceToSqr(this) < 49.0D);
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (susto > 0) susto--;
        if (susto > 0 || this.tickCount % 10 != 0 || this.getNavigation().isDone()) return;
        Player p = this.level().getNearestPlayer(this, 14.0D);
        if (p != null && assusta(p)) imitar(p);
    }

    /** Um som do jogo, bem nas costas de quem persegue. */
    public void imitar(Player p) {
        susto = 100 + this.random.nextInt(120);
        SoundEvent[] vozes = {SoundEvents.CREEPER_PRIMED, SoundEvents.CREEPER_PRIMED, SoundEvents.SKELETON_SHOOT, SoundEvents.ZOMBIE_AMBIENT, SoundEvents.ENDERMAN_STARE, SoundEvents.WOLF_GROWL, SoundEvents.WITCH_AMBIENT};
        Vec3 tras = Vec3.directionFromRotation(0.0F, p.getYRot() + 180.0F).scale(2.2D).add(p.position());
        this.level().playSound(null, tras.x, tras.y + 1.0D, tras.z, vozes[this.random.nextInt(vozes.length)], SoundSource.HOSTILE, 1.0F, 0.9F + this.random.nextFloat() * 0.15F);
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        if (fonte.is(DamageTypeTags.IS_PROJECTILE) && !this.level().isClientSide && this.random.nextInt(4) != 0) {      // salta de lado antes de a flecha chegar
            float a = this.random.nextFloat() * 360.0F;
            Vec3 v = Vec3.directionFromRotation(0.0F, a).scale(0.7D);
            this.setDeltaMovement(v.x, 0.45D, v.z);
            this.hasImpulse = true;
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.3D, this.getZ(), 6, 0.2D, 0.1D, 0.2D, 0.02D);
            return false;
        }
        return super.hurt(fonte, quanto);
    }

    @Override
    public boolean isFood(ItemStack item) {
        return item.is(Items.GOLDEN_CARROT);
    }

    /** Nao se cria em cercado. */
    @Override
    public boolean canFallInLove() {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob outro) {
        return null;
    }

    @Override
    public boolean causeFallDamage(float altura, float k, DamageSource fonte) {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.LEBRE.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.LEBRE.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.LEBRE.morte(); }
}
