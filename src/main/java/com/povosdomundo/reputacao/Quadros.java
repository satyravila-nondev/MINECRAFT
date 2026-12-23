package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Os quadros de recompensas do mundo. Cada cidade ganha um, a uns 20 blocos da borda, assim que o terreno em volta dela carrega.
 * Por isso as cidades de mundos antigos tambem recebem o seu. So usa terreno natural: nao mexe em nada que o jogador construiu.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Quadros extends SavedData {

    private static final String ARQUIVO = PovosDoMundo.MOD_ID + "_quadros";
    private static final int DISTANCIA = 20, PASSO = 4, INTERVALO = 100;
    private static final Queue<Cidade> ESPERANDO = new ConcurrentLinkedQueue<>();

    private record Cidade(Race povo, ChunkPos chunk, BoundingBox area) {
        String id() {
            return Reputacao.chave(povo) + "_" + chunk.x + "_" + chunk.z;
        }
    }

    private final Map<String, BlockPos> lugares = new HashMap<>();

    public static Quadros de(ServerLevel mundo) {
        return mundo.getDataStorage().computeIfAbsent(Quadros::ler, Quadros::new, ARQUIVO);
    }

    /** Em volta do quadro os guerreiros dos povos nao atacam jogadores. */
    public static boolean areaNeutra(Player p) {
        if (!(p.level() instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD) return false;
        double raio = ReputacaoConfig.AREA_NEUTRA.get();
        for (BlockPos q : de(mundo).lugares.values()) if (p.distanceToSqr(q.getX() + 0.5D, q.getY(), q.getZ() + 0.5D) <= raio * raio) return true;
        return false;
    }

    public void anotar(String id, BlockPos onde) {
        lugares.put(id, onde);
        setDirty();
    }

    /** O quadro da cidade que comeca neste chunk, ou nulo se ainda nao tem. */
    @Nullable
    public BlockPos da(Race povo, ChunkPos cidade) {
        return lugares.get(Reputacao.chave(povo) + "_" + cidade.x + "_" + cidade.z);
    }

    // ------------------------------------------------------------------ quando por
    @SubscribeEvent
    public static void aoCarregar(ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD || event.getChunk().getAllStarts().isEmpty()) return;
        for (Lugar.Tipo t : Lugar.Tipo.values()) {
            if (t == Lugar.Tipo.ARENA || t == Lugar.Tipo.MORTO) continue;
            StructureStart s = event.getChunk().getAllStarts().get(t.estrutura(mundo));
            if (s != null && s.isValid()) ESPERANDO.add(new Cidade(Race.valueOf(t.name()), event.getChunk().getPos(), s.getBoundingBox()));
        }
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ESPERANDO.isEmpty() || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD
                || mundo.getGameTime() % INTERVALO != 0) return;
        Quadros q = de(mundo);
        for (Iterator<Cidade> i = ESPERANDO.iterator(); i.hasNext(); ) {
            Cidade c = i.next();
            if (q.lugares.containsKey(c.id()) || !carregado(mundo, c.chunk.getMinBlockX(), c.chunk.getMinBlockZ())) {
                i.remove();                                 // ja tem, ou a cidade saiu de perto e volta para a fila quando carregar de novo
                continue;
            }
            BlockPos onde = construir(mundo, c.povo, c.area);
            if (onde == null) continue;
            q.anotar(c.id(), onde);
            i.remove();
        }
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ESPERANDO.clear();
    }

    // ------------------------------------------------------------------ onde por
    private static boolean carregado(ServerLevel mundo, int x, int z) {
        return mundo.getChunkSource().getChunkNow(x >> 4, z >> 4) != null;
    }

    /** Procura em volta da cidade o melhor lugar e monta o quadro la. Nulo enquanto o terreno nao carregou, ou se nada servir. */
    @Nullable
    public static BlockPos construir(ServerLevel mundo, Race povo, BoundingBox area) {
        int pontos = 0, prontos = 0, chao = (area.minY() + area.maxY()) / 2;
        double melhor = Double.MAX_VALUE;
        BlockPos onde = null;
        Direction frente = Direction.NORTH;
        for (int longe = DISTANCIA; longe <= DISTANCIA + 8; longe += PASSO) {
            for (Direction lado : Direction.Plane.HORIZONTAL) {
                boolean emX = lado.getAxis() == Direction.Axis.X;
                int de = emX ? area.minZ() : area.minX(), ate = emX ? area.maxZ() : area.maxX();
                int fixo = switch (lado) {
                    case EAST -> area.maxX() + longe;
                    case WEST -> area.minX() - longe;
                    case SOUTH -> area.maxZ() + longe;
                    default -> area.minZ() - longe;
                };
                for (int v = de; v <= ate; v += PASSO) {
                    int x = emX ? fixo : v, z = emX ? v : fixo;
                    pontos++;
                    if (!carregado(mundo, x - 3, z - 3) || !carregado(mundo, x + 3, z + 3) || !carregado(mundo, x - 3, z + 3) || !carregado(mundo, x + 3, z - 3)) continue;
                    prontos++;
                    double nota = nota(mundo, x, z, lado);
                    if (nota == Double.MAX_VALUE) continue;
                    BlockPos pos = topo(mundo, x, z);
                    nota += Math.abs(pos.getY() - chao) * 0.4D + (longe - DISTANCIA) * 0.3D + Math.abs(v - (de + ate) / 2) * 0.05D;
                    if (nota < melhor) {
                        melhor = nota;
                        onde = pos;
                        frente = lado;
                    }
                }
            }
        }
        if (onde == null || prontos * 2 < pontos) return null;
        montar(mundo, povo, onde, frente);
        return onde;
    }

    private static BlockPos topo(ServerLevel mundo, int x, int z) {
        return mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
    }

    /** Quanto menor, melhor: o desnivel. Agua custa caro; coisa que nao e natural nunca serve. */
    private static double nota(ServerLevel mundo, int x, int z, Direction frente) {
        int y = topo(mundo, x, z).getY();
        double nota = 0.0D;
        for (int a = -2; a <= 2; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos p = topo(mundo, x + desvioX(frente, a, b), z + desvioZ(frente, a, b));
                int degrau = Math.abs(p.getY() - y);
                BlockState piso = mundo.getBlockState(p.below());
                if (degrau > 2 || !natural(piso)) return Double.MAX_VALUE;
                nota += degrau + (piso.getFluidState().isEmpty() ? 0.0D : 4.0D);
                for (int h = 0; h < 4; h++) {
                    BlockState acima = mundo.getBlockState(p.above(h));
                    if (!acima.isAir() && !acima.canBeReplaced() && !acima.is(BlockTags.LEAVES) && !acima.is(BlockTags.FLOWERS)) return Double.MAX_VALUE;
                }
            }
        }
        return nota;
    }

    private static boolean natural(BlockState b) {
        return b.is(BlockTags.DIRT) || b.is(BlockTags.SAND) || b.is(BlockTags.BASE_STONE_OVERWORLD) || b.is(BlockTags.TERRACOTTA) || b.is(BlockTags.SNOW) || b.is(BlockTags.ICE)
                || b.is(Blocks.GRAVEL) || b.is(Blocks.CLAY) || b.is(Blocks.SANDSTONE) || b.is(Blocks.RED_SANDSTONE) || b.is(Blocks.CALCITE) || b.is(Blocks.WATER) && b.getFluidState().isSource();
    }

    /** a: para o lado. b: para a frente. */
    private static int desvioX(Direction frente, int a, int b) {
        return frente.getClockWise().getStepX() * a + frente.getStepX() * b;
    }

    private static int desvioZ(Direction frente, int a, int b) {
        return frente.getClockWise().getStepZ() * a + frente.getStepZ() * b;
    }

    // ------------------------------------------------------------------ o cantinho
    private static Block[] estilo(Race povo) {       // piso, poste e luz
        return switch (povo) {
            case GOBLIN -> new Block[]{Blocks.COARSE_DIRT, Blocks.OAK_FENCE, Blocks.LANTERN};
            case KOBOLD -> new Block[]{Blocks.CUT_COPPER, Blocks.SPRUCE_FENCE, Blocks.LANTERN};
            case LIZARDFOLK -> new Block[]{Blocks.MUD_BRICKS, Blocks.MANGROVE_FENCE, Blocks.LANTERN};
            case ANAO -> new Block[]{Blocks.STONE_BRICKS, Blocks.COBBLESTONE_WALL, Blocks.LANTERN};
            case ELFO -> new Block[]{Blocks.MOSSY_COBBLESTONE, Blocks.BIRCH_FENCE, Blocks.LANTERN};
            case ORC -> new Block[]{Blocks.PACKED_MUD, Blocks.DARK_OAK_FENCE, Blocks.LANTERN};
            default -> new Block[]{Blocks.PURPUR_BLOCK, Blocks.CRIMSON_FENCE, Blocks.SOUL_LANTERN};
        };
    }

    /** centro: onde fica o quadro, virado para fora da cidade. */
    public static void montar(ServerLevel mundo, Race povo, BlockPos centro, Direction frente) {
        Block[] e = estilo(povo);
        for (int a = -2; a <= 2; a++) {
            for (int b = -1; b <= 1; b++) {
                BlockPos p = centro.offset(desvioX(frente, a, b), 0, desvioZ(frente, a, b));
                for (int h = 3; h >= 0; h--) por(mundo, p.above(h), Blocks.AIR.defaultBlockState());
                por(mundo, p.below(), e[0].defaultBlockState());
                for (int h = 2; h <= 4 && !mundo.getBlockState(p.below(h)).isSolid(); h++) por(mundo, p.below(h), e[0].defaultBlockState());
            }
        }
        por(mundo, centro, QuadroBlock.QUADRO.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente).setValue(QuadroBlock.POVO, povo));
        por(mundo, centro.offset(desvioX(frente, 2, 0), 0, desvioZ(frente, 2, 0)),
                QuadroBlock.CAIXA.get().defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, frente).setValue(QuadroBlock.POVO, povo));
        BlockPos poste = centro.offset(desvioX(frente, -2, 0), 0, desvioZ(frente, -2, 0));
        por(mundo, poste, e[1].defaultBlockState());
        por(mundo, poste.above(), e[1].defaultBlockState());
        por(mundo, poste.above(2), e[2].defaultBlockState());
    }

    private static void por(ServerLevel mundo, BlockPos pos, BlockState bloco) {
        if (mundo.getBlockState(pos) != bloco) mundo.setBlock(pos, bloco, Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
    }

    // ------------------------------------------------------------------ gravar
    private static Quadros ler(CompoundTag tag) {
        Quadros q = new Quadros();
        for (Tag t : tag.getList("Quadros", Tag.TAG_COMPOUND)) q.lugares.put(((CompoundTag) t).getString("Cidade"), NbtUtils.readBlockPos(((CompoundTag) t).getCompound("Onde")));
        return q;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        lugares.forEach((cidade, onde) -> {
            CompoundTag t = new CompoundTag();
            t.putString("Cidade", cidade);
            t.put("Onde", NbtUtils.writeBlockPos(onde));
            l.add(t);
        });
        tag.put("Quadros", l);
        return tag;
    }
}
