package com.povosdomundo.entity.monster;

import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.RaceWarrior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Utilidades dos monstros selvagens: cada um tem uma raca como presa natural
 * (ataca moradores e guerreiros dessa raca, alem de jogadores).
 */
public final class RaceEnemy {

    public static void addTargets(Mob mob, net.minecraft.world.entity.ai.goal.GoalSelector targets, Race prey) {
        targets.addGoal(1, new HurtByTargetGoal((net.minecraft.world.entity.PathfinderMob) mob));
        targets.addGoal(2, new NearestAttackableTargetGoal<>(mob, Player.class, true));
        targets.addGoal(3, new NearestAttackableTargetGoal<>(mob, RaceVillager.class, 10, true, false,
                e -> e instanceof RaceVillager v && v.race() == prey));
        targets.addGoal(3, new NearestAttackableTargetGoal<>(mob, RaceWarrior.class, 10, true, false,
                e -> e instanceof RaceWarrior w && w.warrior() != null && w.warrior().race == prey));
    }

    /** Golpe em area: dano e empurrao em quem esta perto (menos o proprio). */
    public static void slam(Mob mob, double radius, float damage, double knock) {
        slam(mob, radius, damage, knock, e -> true);
    }

    public static void slam(Mob mob, double radius, float damage, double knock, java.util.function.Predicate<LivingEntity> hits) {
        if (!(mob.level() instanceof ServerLevel level)) return;
        AABB box = mob.getBoundingBox().inflate(radius, 1.0D, radius);
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, box, e -> e != mob && e.isAlive())) {
            if (e.getClass() == mob.getClass() || !hits.test(e)) continue;
            e.hurt(mob.damageSources().mobAttack(mob), damage);
            double dx = e.getX() - mob.getX();
            double dz = e.getZ() - mob.getZ();
            double len = Math.max(0.01D, Math.sqrt(dx * dx + dz * dz));
            e.push(dx / len * knock, 0.45D, dz / len * knock);
            e.hurtMarked = true;
        }
        level.sendParticles(ParticleTypes.EXPLOSION, mob.getX(), mob.getY() + 0.2D, mob.getZ(), 3, radius * 0.4D, 0.1D, radius * 0.4D, 0.0D);
        level.playSound(null, mob.blockPosition(), net.minecraft.sounds.SoundEvents.GENERIC_EXPLODE,
                net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 0.7F);
    }

    public static boolean inSunlight(Mob mob) {
        return mob.level().isDay() && !mob.level().isRaining()
                && mob.level().canSeeSky(mob.blockPosition().above());
    }

    private RaceEnemy() {}
}
