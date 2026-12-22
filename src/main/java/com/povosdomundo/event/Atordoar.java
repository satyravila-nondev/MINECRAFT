package com.povosdomundo.event;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;

/** Atordoar: o alvo nao anda, nao pula e bate fraco por um tempo. Leite cura. Bosses nao sao atordoados. */
public final class Atordoar {

    /** Daqui para cima, o efeito de pulo vira negativo no cliente e segura o jogador no chao. */
    private static final int SEM_PULO = 200;

    public static boolean aplicar(LivingEntity alvo, int ticks, @Nullable LivingEntity autor) {
        if (ticks <= 0 || !alvo.isAlive() || alvo.getType().is(Tags.EntityTypes.BOSSES)) return false;
        prender(alvo, ticks, autor);
        alvo.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 1, false, false, true), autor);
        if (alvo.level() instanceof ServerLevel s) {
            for (int i = 0; i < 8; i++) {
                double a = Math.PI * 0.25D * i;
                s.sendParticles(ParticleTypes.CRIT, alvo.getX() + Math.cos(a) * 0.5D, alvo.getY() + alvo.getBbHeight() + 0.35D, alvo.getZ() + Math.sin(a) * 0.5D, 2, 0.0D, 0.0D, 0.0D, 0.02D);
            }
        }
        return true;
    }

    /** So segura no lugar: quem esta preso ainda bate e atira. */
    public static void prender(LivingEntity alvo, int ticks, @Nullable LivingEntity autor) {
        alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, false, true), autor);
        if (alvo instanceof Player) alvo.addEffect(new MobEffectInstance(MobEffects.JUMP, ticks, SEM_PULO, false, false, false), autor);      // em mobs seria um pulo enorme
        if (alvo instanceof Mob m) m.getNavigation().stop();
    }

    public static boolean atordoado(LivingEntity quem) {
        MobEffectInstance lento = quem.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return lento != null && lento.getAmplifier() >= 9;
    }

    private Atordoar() {}
}
