package com.povosdomundo.entity;

import com.povosdomundo.Config;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Campeoes e bosses tem mais vida contra mais gente: so conta quem ja bateu nele nesta luta.
 * A parte da vida que falta continua a mesma quando alguem entra, e o extra so sai quando a luta acaba.
 */
public final class Grupo {

    private static final UUID EXTRA = UUID.fromString("5b0c6a1e-7f3d-4f0e-9a52-2d7c1e94b7a3");
    /** Sem alvo por 30 s, a luta acabou. */
    private static final int FIM = 600;

    private final Set<UUID> quem = new HashSet<>();
    private int parado = 0;

    public void bateu(Mob m, Player p) {
        if (!(p instanceof FakePlayer) && quem.add(p.getUUID())) medir(m, quem.size());
    }

    /** Uma vez por tick, no servidor. */
    public void tick(Mob m) {
        LivingEntity alvo = m.getTarget();
        if (alvo != null && alvo.isAlive()) {
            parado = 0;
        } else if (++parado == FIM) {
            quem.clear();
            trocar(m, 0.0D);
        }
    }

    /** Durante a luta a vida so aumenta. */
    public static void medir(Mob m, int jogadores) {
        double extra = Math.max(0, jogadores - 1) * Config.HEALTH_PER_EXTRA_PLAYER.get();
        if (extra > extra(m)) trocar(m, extra);
    }

    public static double extra(Mob m) {
        AttributeModifier atual = m.getAttribute(Attributes.MAX_HEALTH).getModifier(EXTRA);
        return atual == null ? 0.0D : atual.getAmount();
    }

    /** O jogo nao deixa ninguem passar de 1024 de vida: o que nao couber vira dano menor. */
    public static float parte(Mob m) {
        double cheia = m.getAttributeBaseValue(Attributes.MAX_HEALTH) * (1.0D + extra(m));
        return extra(m) == 0.0D ? 1.0F : (float) Math.min(1.0D, m.getMaxHealth() / cheia);
    }

    private static void trocar(Mob m, double extra) {
        if (extra == extra(m)) return;
        AttributeInstance vida = m.getAttribute(Attributes.MAX_HEALTH);
        float parte = m.getHealth() / m.getMaxHealth();
        vida.removeModifier(EXTRA);
        if (extra > 0.0D) vida.addPermanentModifier(new AttributeModifier(EXTRA, "povosdomundo:grupo", extra, AttributeModifier.Operation.MULTIPLY_TOTAL));
        m.setHealth(m.getMaxHealth() * parte);
    }
}
