package com.povosdomundo.entity.boss;

import com.povosdomundo.portal.Arena;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Fica a meia distancia: chega perto se o alvo sumiu de vista ou esta longe, recua se ele encosta. */
public final class MeiaDistancia extends Goal {

    private static final double BORDA = 25.0D;

    private final BossDaArena boss;
    private final double minimo, maximo;
    private int repensar = 0;

    public MeiaDistancia(BossDaArena boss, double minimo, double maximo) {
        this.boss = boss;
        this.minimo = minimo;
        this.maximo = maximo;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return boss.serve(boss.getTarget());
    }

    @Override
    public void start() {
        boss.setAggressive(true);
        repensar = 0;
    }

    @Override
    public void stop() {
        boss.setAggressive(false);
        boss.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity alvo = boss.getTarget();
        if (alvo == null || boss.ocupado()) return;
        boss.getLookControl().setLookAt(alvo, 40.0F, 40.0F);
        if (--repensar > 0) return;
        repensar = 10;
        double longe = boss.distanceTo(alvo);
        if (longe > maximo || !boss.hasLineOfSight(alvo)) {
            boss.getNavigation().moveTo(alvo, 1.0D);
        } else if (longe < minimo) {
            Vec3 fuga = boss.position().subtract(alvo.position()).multiply(1.0D, 0.0D, 1.0D).normalize().scale(8.0D);
            for (float a : new float[]{0.0F, 0.8F, -0.8F, 1.6F, -1.6F}) {
                Vec3 p = boss.position().add(fuga.yRot(a));
                double dx = p.x - Arena.CENTRO.getX() - 0.5D, dz = p.z - Arena.CENTRO.getZ() - 0.5D;
                if (boss.level().dimension() == Arena.DIMENSAO && dx * dx + dz * dz > BORDA * BORDA) continue;
                if (boss.getNavigation().moveTo(p.x, p.y, p.z, 0.9D)) return;
            }
        } else {
            boss.getNavigation().stop();
        }
    }
}
