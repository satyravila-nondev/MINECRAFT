package com.povosdomundo.entity.montaria;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Montaria dos goblins: o mais rapido em distancia curta. A tecla de pulo da uma ARRANCADA. */
public class LoboGigante extends Montaria {

    public LoboGigante(EntityType<? extends LoboGigante> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(32.0D, 0.30D, 0.6D).add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());      // mexeu com um, mexeu com a matilha
    }

    @Override public int cores() { return 4; }
    @Override protected double assento() { return 1.55D; }
    @Override protected int descanso() { return 50; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.BEEF, Items.PORKCHOP, Items.MUTTON, Items.CHICKEN, Items.RABBIT);
    }

    @Override
    protected void executeRidersJump(float forca, Vec3 rumo) {
        arrancar(forca, 1.7D);
    }

    @Override
    protected void habilidade(ServerLevel mundo) {
        mundo.broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.WOLF_GROWL, 1.0F, 0.7F);
    }

    @Override protected SoundEvent passo() { return SoundEvents.WOLF_STEP; }
    @Override protected SoundEvent getAmbientSound() { return this.random.nextInt(4) == 0 ? SoundEvents.WOLF_PANT : SoundEvents.WOLF_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.WOLF_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.WOLF_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.7F; }
}
