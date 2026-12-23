package com.povosdomundo.event;

import com.povosdomundo.entity.RaceWarrior;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;

/** Quem os poderes em area das armas e cartas podem atingir, sem pegar moradores, guardas em paz nem os bichos do proprio jogador. */
public final class Inimigos {

    public static boolean de(LivingEntity quem, LivingEntity e) {
        if (e == quem || !e.isAlive() || !quem.canAttack(e)) return false;
        if (e instanceof OwnableEntity o && quem.getUUID().equals(o.getOwnerUUID())) return false;
        if (e instanceof Mob m && m.getTarget() == quem) return true;
        if (e instanceof RaceWarrior w) return w.hostil() || w.invasor();
        return e instanceof Enemy && !(e instanceof NeutralMob);
    }

    private Inimigos() {}
}
