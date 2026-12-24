package com.povosdomundo.bicho;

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
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LeapAtTargetGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.animal.Ocelot;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** As pragas, fracas: o escorpiao envenena por pouco tempo e so ataca primeiro no escuro; a ratazana vem em bando e foge de gato; a jararaca envenena e so da o bote em quem passa perto sem agachar; o verme de ossos ronda o vale das almas e nao afunda na areia de la. */
public class Praga extends Monster implements Golpeador {

    private final Bichos.Especie especie;
    private final Movimento movimento = new Movimento();

    public Praga(EntityType<? extends Praga> tipo, Level mundo, Bichos.Especie especie) {
        super(tipo, mundo);
        this.especie = especie;
        this.xpReward = 3;
        if (mundo != null && !mundo.isClientSide) objetivos();
    }

    private boolean escorpiao() {
        return especie == Bichos.Especie.ESCORPIAO;
    }

    private boolean verme() {
        return especie == Bichos.Especie.VERME_OSSOS;
    }

    private boolean venenosa() {
        return escorpiao() || especie == Bichos.Especie.JARARACA;
    }

    private void objetivos() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (especie == Bichos.Especie.RATAZANA) {
            this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Cat.class, 8.0F, 1.1D, 1.3D));
            this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Ocelot.class, 8.0F, 1.1D, 1.3D));
            this.goalSelector.addGoal(2, new LeapAtTargetGoal(this, 0.3F));
        }
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.0D, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true, p -> switch (especie) {
            case ESCORPIAO -> this.getLightLevelDependentMagicValue() < 0.5F;
            case JARARACA -> !p.isCrouching() && p.distanceToSqr(this) < 25.0D;
            default -> true;
        }));
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        if (!super.doHurtTarget(alvo)) return false;
        if (venenosa() && alvo instanceof LivingEntity v) v.addEffect(new MobEffectInstance(MobEffects.POISON, escorpiao() ? 60 : 80), this);
        return true;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance efeito) {
        return !(venenosa() && efeito.getEffect() == MobEffects.POISON) && super.canBeAffected(efeito);
    }

    @Override
    public MobType getMobType() {
        return escorpiao() ? MobType.ARTHROPOD : verme() ? MobType.UNDEAD : super.getMobType();
    }

    /** A areia das almas segura quem anda nela, menos ele. */
    @Override
    protected float getBlockSpeedFactor() {
        return verme() ? 1.0F : super.getBlockSpeedFactor();
    }

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    @Override protected float getSoundVolume() { return 0.6F; }
    @Override protected SoundEvent getAmbientSound() { return especie.voz.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return especie.voz.dor(); }
    @Override protected SoundEvent getDeathSound() { return especie.voz.morte(); }
}
