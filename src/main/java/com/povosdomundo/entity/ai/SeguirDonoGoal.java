package com.povosdomundo.entity.ai;

import com.povosdomundo.entity.RaceWarrior;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;

import java.util.EnumSet;

/** O companheiro anda atras de quem o chamou. */
public class SeguirDonoGoal extends Goal {

    private static final double COMECA = 6.0D, PARA = 3.0D;

    private final RaceWarrior quem;
    private Player dono;
    private int espera;

    public SeguirDonoGoal(RaceWarrior quem) {
        this.quem = quem;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (quem.dono() == null || quem.getTarget() != null) return false;
        dono = quem.level().getPlayerByUUID(quem.dono());
        return dono != null && !dono.isSpectator() && quem.distanceToSqr(dono) > COMECA * COMECA;
    }

    @Override
    public boolean canContinueToUse() {
        return quem.getTarget() == null && dono.isAlive() && !quem.getNavigation().isDone() && quem.distanceToSqr(dono) > PARA * PARA;
    }

    @Override
    public void start() {
        espera = 0;
    }

    @Override
    public void tick() {
        quem.getLookControl().setLookAt(dono, 10.0F, quem.getMaxHeadXRot());
        if (--espera > 0) return;
        espera = adjustedTickDelay(10);
        quem.getNavigation().moveTo(dono, 1.2D);
    }

    @Override
    public void stop() {
        quem.getNavigation().stop();
    }
}
