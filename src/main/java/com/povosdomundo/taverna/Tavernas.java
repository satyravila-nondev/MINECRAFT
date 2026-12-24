package com.povosdomundo.taverna;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.ferramentas.Ferramentas;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.reputacao.Contratados;
import com.povosdomundo.reputacao.Rede;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Contratar a elite com os mercenarios de uma taverna, e saber onde fica a taverna mais proxima de cada povo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Tavernas {

    private static final ResourceLocation GRADE = new ResourceLocation(PovosDoMundo.MOD_ID, "tavernas");
    /** Ate onde procurar, em celulas da grade, e quantos chunks no maximo abrir numa busca. */
    private static final int ALCANCE = 10, ABRIR = 48;
    private static final double PERTO = 8.0D;
    /** O que nasce em cada chunk sai da semente do mundo: a resposta para o mesmo quadro nao muda. */
    private static final Map<String, Optional<Achada>> ACHADAS = new HashMap<>();

    public record Achada(Taverna qual, BlockPos onde) {}

    // ------------------------------------------------------------------ onde fica
    /** A taverna mais proxima com gente deste povo, ja de pe ou ainda por nascer. Terreno explorado antes das tavernas fica de fora. */
    @Nullable
    public static Achada perto(ServerLevel mundo, Race povo, BlockPos daqui) {
        if (mundo.dimension() != Level.OVERWORLD) return null;
        String chave = povo + " " + daqui.asLong();
        if (!ACHADAS.containsKey(chave)) ACHADAS.put(chave, Optional.ofNullable(procurar(mundo, povo, daqui)));
        return ACHADAS.get(chave).orElse(null);
    }

    @Nullable
    private static Achada procurar(ServerLevel mundo, Race povo, BlockPos daqui) {
        StructureSet conjunto = mundo.registryAccess().registryOrThrow(Registries.STRUCTURE_SET).get(GRADE);
        var estado = mundo.getChunkSource().getGeneratorState();
        if (conjunto == null || !(conjunto.placement() instanceof RandomSpreadStructurePlacement grade) || !mundo.getServer().getWorldData().worldGenOptions().generateStructures()
                || estado.possibleStructureSets().stream().noneMatch(s -> s.is(GRADE))) return null;
        Map<Taverna, Structure> servem = new HashMap<>();
        for (Taverna t : Taverna.values()) if (t.povos.contains(povo) && t.estrutura(mundo) != null) servem.put(t, t.estrutura(mundo));
        ChunkPos aqui = new ChunkPos(daqui);
        List<ChunkPos> candidatos = new ArrayList<>();
        for (int i = -ALCANCE; i <= ALCANCE; i++) for (int j = -ALCANCE; j <= ALCANCE; j++) {
            candidatos.add(grade.getPotentialStructureChunk(estado.getLevelSeed(), aqui.x + i * grade.spacing(), aqui.z + j * grade.spacing()));
        }
        candidatos.sort(Comparator.comparingLong(c -> (long) (c.x - aqui.x) * (c.x - aqui.x) + (long) (c.z - aqui.z) * (c.z - aqui.z)));
        int abertos = 0;
        for (ChunkPos c : candidatos) {
            if (servem.values().stream().allMatch(e -> mundo.structureManager().checkStructurePresence(c, e, false) == StructureCheckResult.START_NOT_PRESENT)) continue;
            if (++abertos > ABRIR) return null;
            var chunk = mundo.getChunk(c.x, c.z, ChunkStatus.STRUCTURE_STARTS);
            for (var e : servem.entrySet()) {
                StructureStart s = chunk.getStartForStructure(e.getValue());
                if (s != null && s.isValid()) return new Achada(e.getKey(), s.getBoundingBox().getCenter());
            }
        }
        return null;
    }

    /** A taverna em que esta posicao fica, como um lugar com nome. */
    @Nullable
    public static Lugar em(ServerLevel mundo, BlockPos pos) {
        if (mundo.dimension() != Level.OVERWORLD || !mundo.isLoaded(pos)) return null;
        for (Taverna t : Taverna.values()) {
            Structure estrutura = t.estrutura(mundo);
            if (estrutura == null) continue;
            for (StructureStart s : mundo.structureManager().startsForStructure(SectionPos.of(pos), estrutura)) {
                if (s.isValid() && s.getBoundingBox().isInside(pos)) return new Lugar(Lugar.Tipo.TAVERNA, t.ordinal(), s.getBoundingBox());
            }
        }
        return null;
    }

    /** O que o quadro da cidade diz no lugar do botao de contratar. */
    public static CompoundTag indicar(ServerPlayer p, Race povo, BlockPos quadro) {
        CompoundTag t = new CompoundTag();
        Achada a = perto(p.serverLevel(), povo, quadro);
        t.putInt("Qual", a == null ? -1 : a.qual.ordinal());
        if (a == null) return t;
        int dx = a.onde.getX() - quadro.getX(), dz = a.onde.getZ() - quadro.getZ();
        t.putInt("Longe", (int) (Math.round(Math.sqrt((double) dx * dx + (double) dz * dz) / 10.0D) * 10L));
        t.putString("Direcao", Ferramentas.direcao(dx, dz));
        return t;
    }

    // ------------------------------------------------------------------ contratar
    /** Falar com qualquer mercenario mostra todos os que se contratam na casa. */
    public static void abrir(ServerPlayer p, RaceWarrior mercenario) {
        Taverna t = mercenario.taverna();
        if (t == null) return;
        CompoundTag dados = new CompoundTag();
        dados.putInt("Taverna", t.ordinal());
        dados.put("Guerreiros", Contratados.escrever(p, t));
        dados.put("Quadro", NbtUtils.writeBlockPos(mercenario.blockPosition()));
        Rede.estado(p);
        Rede.quadro(p, dados);
    }

    @Nullable
    private static RaceWarrior mercenario(ServerPlayer p, @Nullable Race povo) {
        BlockPos aqui = BlockPos.containing(p.getX(), p.getY(), p.getZ());
        return p.serverLevel().getEntitiesOfClass(RaceWarrior.class, new net.minecraft.world.phys.AABB(aqui).inflate(PERTO),
                w -> w.isAlive() && w.taverna() != null && (povo == null || w.taverna().povos.contains(povo))).stream().findFirst().orElse(null);
    }

    /** Vale com um mercenario por perto cuja taverna tenha gente desse povo. */
    public static boolean contratar(ServerPlayer p, WarriorType quem) {
        RaceWarrior m = mercenario(p, quem.race);
        if (m == null || !Contratados.elite(quem)) {
            p.displayClientMessage(texto("ninguem").withStyle(ChatFormatting.RED), true);
            return false;
        }
        boolean fechou = Contratados.contratar(p, quem.race, quem);
        abrir(p, m);
        return fechou;
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("taverna.povosdomundo." + chave, partes);
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ACHADAS.clear();
    }

    private Tavernas() {}
}
