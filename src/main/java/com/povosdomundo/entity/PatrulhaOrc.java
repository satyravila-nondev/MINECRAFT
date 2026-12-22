package com.povosdomundo.entity;

import com.povosdomundo.Config;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.monster.JavaliGuerra;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Patrulhas de orcs montados. Aparecem perto de jogadores nas terras dos orcs (tag povosdomundo:terras_orc) e somem
 * quando ficam longe de todos. Como os outros guerreiros, cacam monstros e so enfrentam quem as ataca.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PatrulhaOrc {

    public static final TagKey<Biome> TERRAS = TagKey.create(Registries.BIOME, new ResourceLocation(PovosDoMundo.MOD_ID, "terras_orc"));
    /** Distancia de todos os jogadores a partir da qual a patrulha some. */
    public static final double LONGE = 112.0D;
    private static final int MINUTO = 1200;

    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.getGameTime() % MINUTO != 0) return;
        int minutos = Config.ORC_PATROL_MINUTES.get();
        if (minutos == 0 || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) return;
        for (ServerPlayer p : level.players()) {
            if (!p.isSpectator() && level.random.nextInt(minutos) == 0) tentar(level, p.blockPosition());
        }
    }

    /** Procura um lugar aberto entre 28 e 52 blocos do jogador. */
    private static void tentar(ServerLevel level, BlockPos jogador) {
        if (!level.getEntitiesOfClass(JavaliGuerra.class, new AABB(jogador).inflate(LONGE, 64.0D, LONGE), JavaliGuerra::isVehicle).isEmpty()) return;
        RandomSource random = level.random;
        for (int i = 0; i < 12; i++) {
            double giro = random.nextDouble() * Math.PI * 2.0D, longe = 28.0D + random.nextDouble() * 24.0D;
            BlockPos pos = jogador.offset((int) (Math.cos(giro) * longe), 0, (int) (Math.sin(giro) * longe));
            if (!level.isPositionEntityTicking(pos)) continue;
            BlockPos chao = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            if (level.getBiome(chao).is(TERRAS) && !montar(level, chao, 3 + random.nextInt(2)).isEmpty()) return;
        }
    }

    /** Monta a patrulha em volta do ponto e devolve os orcs; o primeiro e o lider. Quem nao couber no terreno fica de fora. */
    public static List<RaceWarrior> montar(ServerLevel level, BlockPos centro, int quantos) {
        List<RaceWarrior> grupo = new ArrayList<>();
        int solo = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centro).getY();
        for (int i = 0; i < quantos; i++) {
            BlockPos pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, centro.offset(3 * (i % 2), 0, 3 * (i / 2)));
            JavaliGuerra javali = ModEntities.JAVALI_GUERRA.get().create(level);
            WarriorType classe = i == 0 ? WarriorType.ORC_GUERREIRO : i % 2 == 1 ? WarriorType.ORC_CACADOR : WarriorType.ORC_BERSERKER;
            RaceWarrior orc = ModEntities.WARRIORS.get(classe).get().create(level);
            if (javali == null || orc == null) continue;
            float giro = level.random.nextFloat() * 360.0F;
            javali.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, giro, 0.0F);
            if (Math.abs(pos.getY() - solo) > 6 || !level.getBlockState(pos.below()).isSolid() || !level.getFluidState(pos).isEmpty()
                    || !level.noCollision(javali, javali.getBoundingBox().expandTowards(0.0D, 1.6D, 0.0D))) continue;
            orc.moveTo(javali.getX(), javali.getY(), javali.getZ(), giro, 0.0F);
            javali.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.PATROL, null, null);
            orc.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), MobSpawnType.PATROL, null, null);
            javali.entrarNaPatrulha();
            orc.entrarNaPatrulha(grupo.isEmpty() ? null : grupo.get(0));
            orc.startRiding(javali, true);
            level.addFreshEntityWithPassengers(javali);
            grupo.add(orc);
        }
        return grupo;
    }

    private PatrulhaOrc() {}
}
