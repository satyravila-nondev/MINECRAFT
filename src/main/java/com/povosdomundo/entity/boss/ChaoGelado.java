package com.povosdomundo.entity.boss;

import com.povosdomundo.Sons;
import com.povosdomundo.event.Atordoar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Um circulo de chao que congela. Primeiro avisa; depois prende quem ficou; e fica liso e gelado por um tempo.
 * O gelo so existe na tela dos jogadores (que e quem decide se eles escorregam): o mundo nunca muda, entao nada fica para tras.
 */
final class ChaoGelado {

    static final int AVISO = 28, DURA = 160, PRESO = 30;
    static final double RAIO = 4.5D;
    private static final float DANO = 10.0F;

    private final ServerLevel mundo;
    private final Lich dono;
    private final Vec3 centro;
    private final List<BlockPos> pisos = new ArrayList<>();
    private int relogio = 0;

    ChaoGelado(ServerLevel mundo, Lich dono, Vec3 centro) {
        this.mundo = mundo;
        this.dono = dono;
        this.centro = centro;
        BlockPos meio = BlockPos.containing(centro.x, centro.y - 0.5D, centro.z);
        int r = (int) Math.ceil(RAIO);
        for (BlockPos p : BlockPos.betweenClosed(meio.offset(-r, 0, -r), meio.offset(r, 0, r))) {
            double dx = p.getX() + 0.5D - centro.x, dz = p.getZ() + 0.5D - centro.z;
            BlockState piso = mundo.getBlockState(p);
            if (dx * dx + dz * dz <= RAIO * RAIO && piso.isCollisionShapeFullBlock(mundo, p) && !mundo.getBlockState(p.above()).isCollisionShapeFullBlock(mundo, p.above())) pisos.add(p.immutable());
        }
    }

    /** Falso quando o gelo acabou. */
    boolean tick() {
        relogio++;
        if (relogio < AVISO) {
            avisar();
        } else if (relogio == AVISO) {
            congelar();
        } else {
            for (LivingEntity e : dentro()) {
                e.setTicksFrozen(Math.min(e.getTicksRequiredToFreeze(), e.getTicksFrozen() + 4));
                if (relogio % 10 == 0) e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 0, false, false), dono);
            }
            if (relogio % 5 == 0) mundo.sendParticles(ParticleTypes.SNOWFLAKE, centro.x, centro.y + 0.2D, centro.z, 5, RAIO * 0.5D, 0.05D, RAIO * 0.5D, 0.01D);
            if (relogio % 40 == 0) pintar(true);      // quem chegou depois tambem ve
        }
        if (relogio < AVISO + DURA) return true;
        derreter();
        return false;
    }

    private void avisar() {
        if (relogio % 4 != 1) return;
        for (int i = 0; i < 28; i++) {
            double a = Math.PI * 2.0D * i / 28.0D;
            mundo.sendParticles(ParticleTypes.END_ROD, centro.x + Math.cos(a) * RAIO, centro.y + 0.15D, centro.z + Math.sin(a) * RAIO, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
        mundo.sendParticles(ParticleTypes.SNOWFLAKE, centro.x, centro.y + 0.2D, centro.z, 12, RAIO * 0.45D, 0.1D, RAIO * 0.45D, 0.01D);
        mundo.playSound(null, centro.x, centro.y, centro.z, SoundEvents.POWDER_SNOW_STEP, SoundSource.HOSTILE, 1.5F, 0.6F + relogio * 0.03F);
    }

    private void congelar() {
        pintar(true);
        mundo.playSound(null, centro.x, centro.y, centro.z, Sons.GELO.get(), SoundSource.HOSTILE, 1.6F, 1.1F);
        mundo.sendParticles(ParticleTypes.SNOWFLAKE, centro.x, centro.y + 0.6D, centro.z, 90, RAIO * 0.45D, 0.5D, RAIO * 0.45D, 0.08D);
        for (LivingEntity e : dentro()) {
            e.invulnerableTime = 0;      // quem acabou de apanhar de outro golpe tambem fica preso
            if (e.hurt(dono.damageSources().indirectMagic(dono, dono), DANO)) Atordoar.prender(e, PRESO, dono);
        }
    }

    private List<LivingEntity> dentro() {
        return mundo.getEntitiesOfClass(LivingEntity.class, new AABB(centro, centro).inflate(RAIO, 1.2D, RAIO), e -> {
            double dx = e.getX() - centro.x, dz = e.getZ() - centro.z;
            return e != dono && e.isAlive() && dono.canAttack(e) && dx * dx + dz * dz <= RAIO * RAIO;
        });
    }

    /** Mostra o piso como gelo, ou como ele e de verdade. */
    private void pintar(boolean gelo) {
        for (ServerPlayer p : mundo.players()) {
            if (p.distanceToSqr(centro) > 128.0D * 128.0D) continue;
            for (BlockPos b : pisos) p.connection.send(gelo ? new ClientboundBlockUpdatePacket(b, Blocks.PACKED_ICE.defaultBlockState()) : new ClientboundBlockUpdatePacket(mundo, b));
        }
    }

    void derreter() {
        if (relogio >= AVISO) pintar(false);
    }
}
