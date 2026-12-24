package com.povosdomundo.teste;

import com.povosdomundo.assobio.Estabulo;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.List;

/** O assobio de verdade: tres montarias deixadas longe, de volta em casa, e a ultima correndo ate o jogador. */
final class CenaAssobio {

    private static final int X = 2600, Z = 2600;
    private static int filme = -1;

    static void preparar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        m.setDayTime(4000L);
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        var vilas = com.povosdomundo.vila.Vilas.de(p.server);
        vilas.esquecer(p.getUUID());
        List<EntityType<? extends AbstractHorse>> tipos = List.of(ModEntities.CERVO_REAL.get(), ModEntities.DRAGONETE.get(), EntityType.HORSE, ModEntities.LOBO_GIGANTE.get());
        List<String> nomes = List.of("Galhada", "", "Pé de Pano", "Carpeado");
        m.getChunk((X + 400) >> 4, Z >> 4);
        p.teleportTo(m, X + 400.5D, m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X + 400, Z), Z + 0.5D, 0.0F, 5.0F);
        for (int i = 0; i < tipos.size(); i++) {
            AbstractHorse h = tipos.get(i).create(m);
            h.moveTo(X + 396.0D + i * 3.0D, p.getY(), Z + 4.0D, 180.0F, 0.0F);
            h.setTamed(true);
            h.setOwnerUUID(p.getUUID());
            h.equipSaddle(SoundSource.NEUTRAL);
            if (!nomes.get(i).isEmpty()) h.setCustomName(Component.literal(nomes.get(i)));
            m.addFreshEntity(h);
            p.startRiding(h, true);
            p.stopRiding();
        }
        // volta para casa sem elas, como com um Waystone
        m.getChunk(X >> 4, Z >> 4);
        BlockPos marco = m.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(X, 0, Z));
        m.setBlockAndUpdate(marco, com.povosdomundo.vila.MarcoBlock.MARCO.get().defaultBlockState());
        vilas.fundar(p, marco);
        p.teleportTo(m, X + 0.5D, marco.getY() + 5.0D, Z - 17.0D, 0.0F, 18.0F);
        p.setGameMode(GameType.SPECTATOR);
        for (int i = 0; i < 12; i++) Estabulo.de(p.server).cuidar(p, true);
    }

    static void irParaLonge(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        m.getChunk(X >> 4, (Z + 600) >> 4);
        p.setGameMode(GameType.SURVIVAL);
        p.teleportTo(m, X + 0.5D, m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z + 600), Z + 600.5D, 0.0F, 8.0F);
        Estabulo.descansar(p);
    }

    /** O jogador se vira para ver a montaria chegar por tras. */
    static void filmar() {
        filme = 0;
        net.minecraft.client.Minecraft.getInstance().player.setYRot(180.0F);
    }

    static boolean quadro() {
        return filme >= 0 && ++filme <= 100 && filme % 3 == 0;
    }

    static String numero() {
        return String.format("%03d", filme);
    }

    private CenaAssobio() {}
}
