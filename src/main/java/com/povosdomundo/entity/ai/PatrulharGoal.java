package com.povosdomundo.entity.ai;

import com.povosdomundo.entity.RaceWarrior;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.LandRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** Patrulha: o lider escolhe pontos distantes e os outros o seguem. Vale a pe ou montado. */
public class PatrulharGoal extends Goal {

    private static final double SEPARADO = 7.0D;

    private final RaceWarrior quem;
    private Vec3 destino;

    public PatrulharGoal(RaceWarrior quem) {
        this.quem = quem;
        this.setFlags(EnumSet.of(Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (!quem.emPatrulha() || quem.getTarget() != null || quem.getRandom().nextInt(reducedTickDelay(20)) != 0) return false;
        LivingEntity lider = quem.lider();
        if (lider == null) {
            destino = LandRandomPos.getPos(quem, 24, 7);
            return destino != null;
        }
        if (quem.distanceToSqr(lider) < SEPARADO * SEPARADO) return false;
        destino = lider.position();
        return true;
    }

    @Override
    public void start() {
        quem.getNavigation().moveTo(destino.x, destino.y, destino.z, 0.8D);
    }

    @Override
    public boolean canContinueToUse() {
        return quem.getTarget() == null && !quem.getNavigation().isDone();
    }

    @Override
    public void stop() {
        quem.getNavigation().stop();
    }
}
