package com.povosdomundo.entity.montaria;

import com.povosdomundo.Sons;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

/** Montaria dos mortos-vivos, encontrada nas catacumbas. Nao cansa, anda no fundo da agua e nao tem filhotes. */
public class CorcelOssudo extends Montaria {

    public CorcelOssudo(EntityType<? extends CorcelOssudo> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(36.0D, 0.27D, 0.75D).add(Attributes.ARMOR, 4.0D).add(Attributes.ATTACK_DAMAGE, 5.0D);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override public int cores() { return 3; }
    @Override protected double assento() { return 1.63D; }
    @Override public float alturaNaTela() { return 2.9F; }
    @Override public boolean procria() { return false; }
    @Override protected boolean nada() { return false; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.BONE);
    }

    @Override
    public MobType getMobType() {
        return MobType.UNDEAD;      // nao se afoga e a cura e a pocao de dano, como nos outros mortos
    }

    @Override
    protected float getWaterSlowDown() {
        return 0.96F;
    }

    @Override protected SoundEvent passo() { return SoundEvents.SKELETON_STEP; }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.CORCEL.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.CORCEL.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.CORCEL.morte(); }
}
