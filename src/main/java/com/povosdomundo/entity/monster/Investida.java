package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.anim.Golpeador;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * INVESTIDA dos javalis: a cada 4 s, se o alvo estiver entre 4 e 14 blocos, corre em linha reta
 * e acerta com dano extra e um empurrao forte.
 */
public final class Investida {

    private final Mob javali;
    private final float dano;
    private final java.util.function.Supplier<net.minecraft.sounds.SoundEvent> voz;
    private int espera = 40;
    private int correndo = 0;

    Investida(Mob javali, float dano) {
        this(javali, dano, () -> Sons.Voz.JAVALI.dor());
    }

    public Investida(Mob javali, float dano, java.util.function.Supplier<net.minecraft.sounds.SoundEvent> voz) {
        this.voz = voz;
        this.javali = javali;
        this.dano = dano;
    }

    /** Chamado a cada tick, so no servidor. */
    public void tick() {
        LivingEntity alvo = javali.getTarget();
        if (espera > 0) espera--;
        if (correndo > 0) {
            correndo--;
            if (alvo != null) {
                Vec3 dir = alvo.position().subtract(javali.position()).multiply(1, 0, 1).normalize();
                javali.setDeltaMovement(dir.x * 0.6D, javali.getDeltaMovement().y, dir.z * 0.6D);
                javali.getLookControl().setLookAt(alvo);
                if (javali.distanceTo(alvo) < javali.getBbWidth() + 0.7F) {
                    alvo.hurt(javali.damageSources().mobAttack(javali), dano);
                    alvo.push(dir.x * 1.6D, 0.5D, dir.z * 1.6D);
                    alvo.hurtMarked = true;
                    correndo = 0;
                }
            }
            if (javali.level() instanceof ServerLevel s && javali.tickCount % 3 == 0) {
                s.sendParticles(ParticleTypes.CLOUD, javali.getX(), javali.getY() + 0.1D, javali.getZ(), 2, 0.2D, 0.0D, 0.2D, 0.0D);
            }
        } else if (alvo != null && espera == 0) {
            double d = javali.distanceTo(alvo);
            if (d > 4.0D && d < 14.0D && javali.onGround()) {
                correndo = 25;
                espera = 80;
                javali.level().broadcastEntityEvent(javali, Golpeador.EVENTO_ESPECIAL);
                javali.playSound(voz.get(), 1.2F, 0.9F);
            }
        }
    }
}
