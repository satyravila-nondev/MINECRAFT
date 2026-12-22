package com.povosdomundo.entity.boss;

import com.povosdomundo.entity.anim.Golpeador;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/**
 * INVESTIDA dos ursos: ergue o corpo e ruge (0,6 s de aviso), escolhe a direcao e corre em linha reta, atropelando quem estiver na frente.
 * A direcao nao muda depois do rugido: um passo para o lado basta.
 */
final class InvestidaUrso {

    private static final int CORRIDA = 12;
    private static final double VELOCIDADE = 0.95D, MINIMO = 5.0D, MAXIMO = 16.0D;

    private final Mob urso;
    private final float dano;
    private final int intervalo;
    private int espera;
    private int relogio = 0;
    @Nullable
    private Vec3 direcao;
    private final Set<LivingEntity> atropelados = new HashSet<>();

    InvestidaUrso(Mob urso, float dano, int intervalo) {
        this.urso = urso;
        this.dano = dano;
        this.intervalo = intervalo;
        this.espera = intervalo / 2;
    }

    boolean correndo() {
        return relogio > 0;
    }

    /** Chamado a cada tick, so no servidor. */
    void tick() {
        if (relogio == 0) {
            LivingEntity alvo = urso.getTarget();
            if (espera > 0) espera--;
            else if (alvo != null && alvo.isAlive() && urso.onGround() && urso.distanceTo(alvo) > MINIMO && urso.distanceTo(alvo) < MAXIMO && urso.hasLineOfSight(alvo)) comecar(alvo);
            return;
        }
        urso.getNavigation().stop();
        relogio++;
        if (direcao == null) return;
        if (relogio <= Golpeador.PREPARO) {
            virar();
            return;
        }
        urso.setDeltaMovement(direcao.x * VELOCIDADE, urso.getDeltaMovement().y, direcao.z * VELOCIDADE);
        virar();
        if (urso.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.CLOUD, urso.getX(), urso.getY() + 0.1D, urso.getZ(), 3, 0.5D, 0.0D, 0.5D, 0.01D);
        for (LivingEntity e : urso.level().getEntitiesOfClass(LivingEntity.class, urso.getBoundingBox().inflate(0.5D, 0.0D, 0.5D), e -> e != urso && e.isAlive() && urso.canAttack(e))) {
            if (!atropelados.add(e) || !e.hurt(urso.damageSources().mobAttack(urso), dano)) continue;
            e.push(direcao.x * 1.3D, 0.45D, direcao.z * 1.3D);
            e.hurtMarked = true;
        }
        if (relogio > Golpeador.PREPARO + CORRIDA || urso.horizontalCollision) {
            relogio = 0;
            espera = intervalo;
        }
    }

    private void comecar(LivingEntity alvo) {
        relogio = 1;
        atropelados.clear();
        Vec3 ate = alvo.position().subtract(urso.position()).multiply(1.0D, 0.0D, 1.0D);
        direcao = ate.normalize();
        urso.getNavigation().stop();
        urso.level().broadcastEntityEvent(urso, Golpeador.EVENTO_ESPECIAL);
        urso.playSound(SoundEvents.POLAR_BEAR_WARNING, 2.5F, 0.6F);
    }

    private void virar() {
        float giro = (float) Math.toDegrees(Math.atan2(-direcao.x, direcao.z));
        urso.setYRot(giro);
        urso.setYBodyRot(giro);
        urso.setYHeadRot(giro);
    }
}
