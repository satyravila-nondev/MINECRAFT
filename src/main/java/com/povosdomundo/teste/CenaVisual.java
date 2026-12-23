package com.povosdomundo.teste;

import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.forja.Forja;
import com.povosdomundo.invocador.Altar;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Retratos de perto dos blocos e dos bichos, de dia e de noite. */
final class CenaVisual {

    private static final int X = 2100, Z = 2100;

    private static int limpar(ServerPlayer p, long hora) {
        ServerLevel m = p.serverLevel();
        p.stopRiding();
        p.setGameMode(GameType.SPECTATOR);
        p.getInventory().clearContent();
        m.setDayTime(hora);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) m.getChunk((X >> 4) + dx, (Z >> 4) + dz);
        for (Mob b : m.getEntitiesOfClass(Mob.class, new AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) b.discard();
        return m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z - 6);
    }

    static void blocos(ServerPlayer p) {
        int y = limpar(p, 9000L);
        List<Block> fila = List.of(Cartas.BANCADA.get(), Forja.BLOCO.get(), Altar.BLOCO.get());
        for (int i = 0; i < 3; i++) p.serverLevel().setBlock(new BlockPos(X + 2 - i * 2, y, Z), fila.get(i).defaultBlockState(), 2);
        p.teleportTo(p.serverLevel(), X + 0.6D, y + 0.4D, Z - 2.6D, 0.0F, 28.0F);
    }

    static void semBlocos(ServerPlayer p) {
        int y = p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z - 6);
        for (int i = 0; i < 3; i++) p.serverLevel().setBlock(new BlockPos(X + 2 - i * 2, y, Z), Blocks.AIR.defaultBlockState(), 2);
    }

    static void bichos(ServerPlayer p, long hora, List<EntityType<? extends Mob>> tipos) {
        int y = limpar(p, hora);
        for (int i = 0; i < tipos.size(); i++) {
            Mob b = tipos.get(i).create(p.serverLevel());
            b.setNoAi(true);
            b.moveTo(X + 3.2D - i * 3.4D, y, Z, 150.0F, 0.0F);
            b.setYBodyRot(150.0F);
            b.setYHeadRot(165.0F);
            p.serverLevel().addFreshEntity(b);
        }
        p.teleportTo(p.serverLevel(), X + 0.3D, y + 0.6D, Z - 5.2D, 0.0F, 6.0F);
    }

    static List<EntityType<? extends Mob>> terra() {
        return List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.CERVO_REAL.get(), ModEntities.CORCEL_OSSUDO.get());
    }

    static List<EntityType<? extends Mob>> raros() {
        return List.of(ModEntities.DRAGONETE.get(), ModEntities.JAVALI_GUERRA.get(), ModEntities.CROCODILO_GIGANTE.get());
    }

    static List<EntityType<? extends Mob>> selvagens() {
        return List.of(ModEntities.TROLL.get(), ModEntities.ENT.get(), ModEntities.ARANHA_CRISTAL.get());
    }

    private CenaVisual() {}
}
