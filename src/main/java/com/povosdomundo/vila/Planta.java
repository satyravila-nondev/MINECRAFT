package com.povosdomundo.vila;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * O desenho de uma construcao, igual no servidor e na tela do jogador. Sai do modelo da cidade sem o terreno em volta: so ficam as colunas do predio
 * e uma de folga. Nada de valor vem junto: minerio vira pedra e os baus chegam vazios.
 */
public final class Planta {

    /** y 0 e o nivel do chao. terra: pedaco de chao comum, que so e posto onde o terreno tem buraco. */
    public record Bloco(int x, int y, int z, BlockState estado, boolean terra) {}

    private static final Map<Integer, Planta> PRONTAS = new ConcurrentHashMap<>();
    private static final Set<Block> CHAO = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.ROOTED_DIRT, Blocks.PODZOL, Blocks.MUD, Blocks.MOSS_BLOCK, Blocks.GRAVEL, Blocks.SAND, Blocks.RED_SAND, Blocks.CLAY,
            Blocks.STONE, Blocks.ANDESITE, Blocks.GRANITE, Blocks.DIORITE, Blocks.TUFF, Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE, Blocks.SNOW_BLOCK, Blocks.PACKED_ICE, Blocks.BLUE_ICE, Blocks.DIRT_PATH, Blocks.FARMLAND, Blocks.WATER);
    /** Trocas para que derrubar a construcao nunca renda mais do que ela custou. */
    private static final Map<Block, Block> TROCAS = Map.ofEntries(Map.entry(Blocks.IRON_ORE, Blocks.ANDESITE), Map.entry(Blocks.COAL_ORE, Blocks.COBBLED_DEEPSLATE), Map.entry(Blocks.COPPER_ORE, Blocks.GRANITE),
            Map.entry(Blocks.RAW_IRON_BLOCK, Blocks.GRANITE), Map.entry(Blocks.RAW_COPPER_BLOCK, Blocks.GRANITE), Map.entry(Blocks.COAL_BLOCK, Blocks.BLACKSTONE), Map.entry(Blocks.GOLD_BLOCK, Blocks.YELLOW_TERRACOTTA),
            Map.entry(Blocks.EMERALD_BLOCK, Blocks.LIME_TERRACOTTA), Map.entry(Blocks.COPPER_BLOCK, Blocks.CUT_COPPER));

    public final int largura, fundo, altura;
    public final List<Bloco> blocos;
    /** As colunas (x, z) que a construcao ocupa. */
    public final List<int[]> colunas;

    /** Para que lado a entrada olha, e a coluna em que ela esta. */
    public final Direction frente;
    public final int portaX, portaZ;

    private Planta(int largura, int fundo, List<Bloco> blocos, List<int[]> colunas, Direction frente, int portaX, int portaZ) {
        this.frente = frente;
        this.portaX = portaX;
        this.portaZ = portaZ;
        this.largura = largura;
        this.fundo = fundo;
        this.blocos = List.copyOf(blocos);
        this.colunas = List.copyOf(colunas);
        this.altura = blocos.stream().mapToInt(Bloco::y).max().orElse(0);
    }

    /** giro: quartos de volta no sentido do relogio. */
    public static Planta de(Construcao c, int giro) {
        int g = giro & 3;
        Planta pronta = PRONTAS.get(c.ordinal() * 4 + g);
        if (pronta == null) PRONTAS.put(c.ordinal() * 4 + g, pronta = g == 0 ? ler(c) : de(c, g - 1).girada());
        return pronta;
    }

    /** O giro que deixa a entrada virada para este lado. */
    public static int giroPara(Construcao c, Direction lado) {
        return lado.get2DDataValue() - c.frente().get2DDataValue() & 3;
    }

    static boolean planta(BlockState b) {
        return b.getBlock() instanceof BushBlock || b.getBlock() instanceof LeavesBlock || b.getBlock() instanceof SugarCaneBlock || b.is(Blocks.VINE) || b.is(Blocks.SNOW) || b.is(Blocks.MOSS_CARPET);
    }

    // ------------------------------------------------------------------ ler o modelo
    private static Planta ler(Construcao c) {
        CompoundTag tag;
        try (InputStream in = Planta.class.getResourceAsStream(c.arquivo())) {
            if (in == null) throw new IOException("falta " + c.arquivo());
            tag = NbtIo.readCompressed(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        List<BlockState> estados = new ArrayList<>();
        for (Tag t : tag.getList("palette", Tag.TAG_COMPOUND)) {
            BlockState b = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) t);
            Block troca = TROCAS.get(b.getBlock());
            estados.add(troca == null ? b : troca.defaultBlockState());
        }
        ListTag medidas = tag.getList("size", Tag.TAG_INT);
        int lx = medidas.getInt(0), lz = medidas.getInt(2);
        Map<BlockPos, BlockState> todos = new HashMap<>();
        int[] cheios = new int[2];
        for (Tag t : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag bloco = (CompoundTag) t;
            ListTag p = bloco.getList("pos", Tag.TAG_INT);
            BlockState b = estados.get(bloco.getInt("state"));
            if (b.isAir() || b.is(Blocks.JIGSAW) || b.is(Blocks.STRUCTURE_BLOCK) || b.is(Blocks.STRUCTURE_VOID)) continue;
            todos.put(new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2)), b);
            if (p.getInt(1) < 2) cheios[p.getInt(1)]++;
        }
        // alguns modelos tem agua ou estaca abaixo do piso: neles o chao e a segunda camada
        int chao = c == Construcao.POCO_MINA || cheios[1] > cheios[0] * 1.1D && cheios[1] > lx * lz * 0.7D ? 1 : 0;
        boolean[][] predio = new boolean[lx][lz], usa = new boolean[lx][lz];
        todos.forEach((p, b) -> {
            if (!planta(b) && (p.getY() > chao || p.getY() == chao && !CHAO.contains(b.getBlock()))) predio[p.getX()][p.getZ()] = true;
        });
        int x0 = lx, z0 = lz, x1 = 0, z1 = 0;
        for (int x = 0; x < lx; x++) {
            for (int z = 0; z < lz; z++) {
                for (int i = 0; i < 9 && !usa[x][z]; i++) {
                    int vx = x + i % 3 - 1, vz = z + i / 3 - 1;
                    usa[x][z] = vx >= 0 && vz >= 0 && vx < lx && vz < lz && predio[vx][vz];
                }
                if (!usa[x][z]) continue;
                x0 = Math.min(x0, x);
                z0 = Math.min(z0, z);
                x1 = Math.max(x1, x);
                z1 = Math.max(z1, z);
            }
        }
        List<int[]> colunas = new ArrayList<>();
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (usa[x][z]) colunas.add(new int[]{x - x0, z - z0});
        List<Bloco> blocos = new ArrayList<>();
        for (var e : todos.entrySet()) {
            BlockPos p = e.getKey();
            BlockState b = e.getValue();
            if (p.getY() < chao || !usa[p.getX()][p.getZ()]) continue;
            if (b.is(Blocks.WATER) && !cercada(p, todos, usa)) b = Blocks.MUD.defaultBlockState();
            blocos.add(new Bloco(p.getX() - x0, p.getY() - chao, p.getZ() - z0, b, p.getY() == chao && CHAO.contains(b.getBlock()) && !b.is(Blocks.WATER)));
        }
        int largura = x1 - x0 + 1, fundo = z1 - z0 + 1;
        Direction frente = c.frente();
        // a porta perto do chao que olha para a frente; sem porta, o meio
        Bloco porta = blocos.stream().filter(b -> b.y <= 3 && b.estado.getBlock() instanceof DoorBlock && b.estado.getValue(DoorBlock.FACING) == frente).findFirst().orElse(null);
        return new Planta(largura, fundo, ordenar(blocos), colunas, frente, porta == null ? largura / 2 : porta.x, porta == null ? fundo / 2 : porta.z);
    }

    /** Agua que perdeu a margem no corte escorreria. */
    private static boolean cercada(BlockPos p, Map<BlockPos, BlockState> todos, boolean[][] usa) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos v = p.relative(d);
            BlockState b = todos.get(v);
            if (b == null || v.getX() < 0 || v.getZ() < 0 || v.getX() >= usa.length || v.getZ() >= usa[0].length || !usa[v.getX()][v.getZ()] || !b.is(Blocks.WATER) && !b.isSolid()) return false;
        }
        return true;
    }

    /** De baixo para cima, em vaivem como quem assenta tijolo. A agua fica para o fim. */
    private static List<Bloco> ordenar(List<Bloco> blocos) {
        List<Bloco> l = new ArrayList<>(blocos);
        l.sort(Comparator.comparing((Bloco b) -> b.estado.is(Blocks.WATER)).thenComparingInt(Bloco::y).thenComparingInt(Bloco::x).thenComparingInt(b -> b.x % 2 == 0 ? b.z : -b.z));
        return l;
    }

    private Planta girada() {
        List<Bloco> b = new ArrayList<>();
        for (Bloco q : blocos) b.add(new Bloco(fundo - 1 - q.z, q.y, q.x, q.estado.rotate(Rotation.CLOCKWISE_90), q.terra));
        List<int[]> c = new ArrayList<>();
        for (int[] q : colunas) c.add(new int[]{fundo - 1 - q[1], q[0]});
        return new Planta(fundo, largura, ordenar(b), c, frente.getClockWise(), fundo - 1 - portaZ, portaX);
    }

    // ------------------------------------------------------------------ medidas e materiais
    /** canto: o bloco do chao no canto de menor x e z. */
    public BoundingBox caixa(BlockPos canto) {
        return new BoundingBox(canto.getX(), canto.getY(), canto.getZ(), canto.getX() + largura - 1, canto.getY() + altura, canto.getZ() + fundo - 1);
    }

    /** Quantos itens de cada material, na ordem de Material. */
    public int[] materiais() {
        int[] n = new int[Material.values().length];
        for (Bloco b : blocos) {
            Material m = b.terra ? null : Material.doBloco(b.estado);
            if (m != null) n[m.ordinal()]++;
        }
        int porItem = VilaConfig.BLOCOS_POR_ITEM.get();
        for (int i = 0; i < n.length; i++) n[i] = (n[i] + porItem - 1) / porItem;
        return n;
    }
}
