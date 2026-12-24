package com.povosdomundo.lugares;

import com.povosdomundo.PovosDoMundo;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * O metal dourado das naves dos Exilados, e a troca nas naves que nasceram antes dele: ate a v0.52.0 elas eram de ouro, e nas duas seguintes, de favo de mel.
 * So mudam os lugares que o desenho da nave manda, e uma vez so por chunk: ouro posto por jogador depois disso, ou em qualquer outro ponto, fica como esta.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Naves extends SavedData {

    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    /** So enfeite: nao vira ouro, nem entra em receita. */
    public static final RegistryObject<Block> LIGA = BLOCOS.register("liga_exilada", () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD)
            .strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.COPPER)));

    static {
        ITENS.register("liga_exilada", () -> new BlockItem(LIGA.get(), new Item.Properties()));
    }

    public static void iniciar(IEventBus modBus) {
        BLOCOS.register(modBus);
        ITENS.register(modBus);
    }

    // ------------------------------------------------------------------ naves antigas
    private static final ResourceLocation DESENHO = new ResourceLocation(PovosDoMundo.MOD_ID, "exilado/cidade");
    private static final String VISTOS = "Vistos";
    /** Chunks de nave que acabaram de carregar; a troca espera o fim do tick, porque mexer no mundo durante o carregamento trava o jogo. */
    private static final LongOpenHashSet ESPERA = new LongOpenHashSet();

    private final LongOpenHashSet vistos = new LongOpenHashSet();

    private static Naves em(ServerLevel mundo) {
        return mundo.getDataStorage().computeIfAbsent(Naves::ler, Naves::new, "povosdomundo_naves");
    }

    private static Naves ler(CompoundTag nbt) {
        Naves n = new Naves();
        for (long l : nbt.getLongArray(VISTOS)) n.vistos.add(l);
        return n;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        nbt.putLongArray(VISTOS, vistos.toLongArray());
        return nbt;
    }

    /** Onde fica o metal dourado desta nave, no mundo. */
    public static List<BlockPos> dourados(ServerLevel mundo, StructureStart nave) {
        List<BlockPos> l = new ArrayList<>();
        StructureTemplate desenho = mundo.getStructureManager().getOrCreate(DESENHO);
        for (StructurePiece p : nave.getPieces()) {
            if (!(p instanceof PoolElementStructurePiece peca)) continue;
            for (var b : desenho.filterBlocks(peca.getPosition(), new StructurePlaceSettings().setRotation(peca.getRotation()), LIGA.get())) l.add(b.pos());
        }
        return l;
    }

    /** Troca o que houver neste chunk e o marca como visto. Devolve quantos blocos mudaram. */
    public static int trocar(ServerLevel mundo, ChunkPos chunk) {
        Naves n = em(mundo);
        Structure estrutura = Lugar.Tipo.EXILADO.estrutura(mundo);
        if (estrutura == null || n.vistos.contains(chunk.toLong())) return 0;
        int mudou = 0;
        for (StructureStart nave : mundo.structureManager().startsForStructure(SectionPos.of(chunk, 0), estrutura)) {
            if (!nave.isValid()) continue;
            for (BlockPos p : dourados(mundo, nave)) {
                if (p.getX() >> 4 != chunk.x || p.getZ() >> 4 != chunk.z) continue;
                BlockState b = mundo.getBlockState(p);
                if (!b.is(Blocks.GOLD_BLOCK) && !b.is(Blocks.HONEYCOMB_BLOCK)) continue;
                mundo.setBlock(p, LIGA.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                mudou++;
            }
        }
        n.vistos.add(chunk.toLong());
        n.setDirty();
        return mudou;
    }

    @SubscribeEvent
    public static void aoCarregar(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD) return;
        var perto = event.getChunk().getAllReferences();
        if (perto.isEmpty()) return;
        Structure estrutura = Lugar.Tipo.EXILADO.estrutura(mundo);
        var naves = estrutura == null ? null : perto.get(estrutura);
        if (naves != null && !naves.isEmpty()) ESPERA.add(event.getChunk().getPos().toLong());
    }

    @SubscribeEvent
    public static void aoPassar(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ESPERA.isEmpty() || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD) return;
        long[] agora = ESPERA.toLongArray();
        ESPERA.clear();
        for (long l : agora) {
            ChunkPos c = new ChunkPos(l);
            if (mundo.hasChunk(c.x, c.z)) trocar(mundo, c);       // se ja descarregou, volta para a fila quando carregar de novo
        }
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ESPERA.clear();
    }

    private Naves() {}
}
