package com.povosdomundo.entity.montaria;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Montaria dos elfos: foge de briga e pula mais alto que qualquer outra. */
public class CervoReal extends Montaria {

    public CervoReal(EntityType<? extends CervoReal> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(30.0D, 0.27D, 1.1D);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.4D));
    }

    @Override public int cores() { return 3; }
    @Override protected double assento() { return 1.70D; }
    @Override public float alturaNaTela() { return 3.4F; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.APPLE, Items.SWEET_BERRIES, Items.GLOW_BERRIES);
    }

    /** Cai do proprio salto sem se machucar. */
    @Override
    protected int calculateFallDamage(float altura, float fator) {
        return super.calculateFallDamage(Math.max(0.0F, altura - 5.0F), fator);
    }

    @Override protected SoundEvent passo() { return SoundEvents.HORSE_STEP; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.GOAT_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.GOAT_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.GOAT_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.6F; }
}
