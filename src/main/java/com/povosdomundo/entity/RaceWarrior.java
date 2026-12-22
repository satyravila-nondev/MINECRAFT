package com.povosdomundo.entity;

import com.povosdomundo.Config;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Guerreiro de uma raca (arqueiro, guarda, xama...).
 * Por padrao e neutro: defende a vila contra monstros e revida se for atacado (chama os aliados).
 * Com a opcao "guerreiros_atacam_jogador" na config, ataca jogadores tambem.
 * Itens e ataques a distancia entram numa proxima versao.
 */
public class RaceWarrior extends PathfinderMob {

    private final WarriorType warrior;

    public RaceWarrior(EntityType<? extends RaceWarrior> type, Level level, WarriorType warrior) {
        super(type, level);
        this.warrior = warrior;
        this.xpReward = 5;
    }

    public WarriorType warrior() {
        return warrior;
    }

    public static AttributeSupplier.Builder createAttributes(WarriorType w) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, w.health)
                .add(Attributes.ATTACK_DAMAGE, w.damage)
                .add(Attributes.MOVEMENT_SPEED, w.speed)
                .add(Attributes.ARMOR, w.armor)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                e -> !(e instanceof Creeper)));
        if (hostileToPlayers()) {
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    private static boolean hostileToPlayers() {
        try {
            return Config.WARRIORS_ATTACK_PLAYERS.get();
        } catch (IllegalStateException configNotLoaded) {
            return false;
        }
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (warrior == null ? 1.0F : warrior.race.voicePitch);
    }
}
