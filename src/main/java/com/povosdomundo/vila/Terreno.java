package com.povosdomundo.vila;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Onde da para construir. O chao tem de estar plano, e quem nivela e o jogador, com os blocos que quiser. O construtor so tira planta e arvore. */
public final class Terreno {

    static final int FUNDACAO = 5;

    /**
     * O que falta para o lugar servir. motivo: nulo se ja serve, "desnivel" se o jogador resolve nivelando, ou a chave do que nao tem jeito ali.
     * tapar: buracos no nivel do chao. tirar: blocos acima dele.
     */
    public record Exame(@Nullable String motivo, List<BlockPos> tapar, List<BlockPos> tirar) {
        private static Exame nao(String motivo) {
            return new Exame(motivo, List.of(), List.of());
        }

        public boolean serve() {
            return motivo == null;
        }

        public boolean desnivel() {
            return "desnivel".equals(motivo);
        }

        public MutableComponent texto() {
            return desnivel() ? Vilas.texto("desnivel", tapar.size(), tirar.size()) : Vilas.texto(motivo);
        }
    }

    /** Vale nos dois lados: a tela usa para pintar a sombra e as marcas, o servidor para decidir. */
    public static Exame examinar(Level mundo, Planta planta, BlockPos canto, BlockPos marco, int raio, List<BoundingBox> obras) {
        BoundingBox caixa = planta.caixa(canto);
        if (caixa.minX() < marco.getX() - raio || caixa.maxX() > marco.getX() + raio || caixa.minZ() < marco.getZ() - raio || caixa.maxZ() > marco.getZ() + raio) return Exame.nao("fora");
        if (caixa.minY() - 1 < mundo.getMinBuildHeight() || caixa.maxY() + 1 >= mundo.getMaxBuildHeight()) return Exame.nao("altura");
        for (BoundingBox o : obras) if (o.intersects(caixa.minX(), caixa.minZ(), caixa.maxX(), caixa.maxZ())) return Exame.nao("ocupado");
        List<BlockPos> tapar = new ArrayList<>(), tirar = new ArrayList<>();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int[] c : planta.colunas) {
            int x = canto.getX() + c[0], z = canto.getZ() + c[1];
            for (int y = planta.altura; y >= 1; y--) {
                p.set(x, canto.getY() + y, z);
                BlockState b = mundo.getBlockState(p);
                if (b.isAir()) continue;
                if (!b.getFluidState().isEmpty()) return Exame.nao("agua");
                if (!mato(b) && !arvore(mundo, p, b)) tirar.add(p.immutable());
            }
            p.set(x, canto.getY(), z);
            if (!piso(mundo, p, mundo.getBlockState(p))) tapar.add(p.immutable());
        }
        return new Exame(tapar.isEmpty() && tirar.isEmpty() ? null : "desnivel", tapar, tirar);
    }

    /** Qualquer bloco firme serve de chao, natural ou posto pelo jogador. Tronco de arvore em pe nao. */
    private static boolean piso(BlockGetter mundo, BlockPos p, BlockState b) {
        if (livre(b)) return false;
        if (b.is(BlockTags.LOGS) && mundo.getBlockState(p.above()).is(BlockTags.LOGS) && arvore(mundo, p, b)) return false;
        return b.is(Blocks.DIRT_PATH) || b.is(Blocks.FARMLAND) || b.isFaceSturdy(mundo, p, Direction.UP);
    }

    /** Mato ou arvore: nao e o chao. */
    public static boolean sai(BlockGetter mundo, BlockPos p) {
        BlockState b = mundo.getBlockState(p);
        return b.isAir() || mato(b) && b.getFluidState().isEmpty() || arvore(mundo, p, b);
    }

    /** Ar, agua e o que some quando se poe um bloco em cima. */
    static boolean livre(BlockState b) {
        return b.isAir() || !b.getFluidState().isEmpty() && !b.isSolid() || mato(b);
    }

    /** Planta solta e folha de arvore, mas nao a folha que alguem colocou. */
    static boolean mato(BlockState b) {
        if (b.getBlock() instanceof LeavesBlock) return !b.getValue(LeavesBlock.PERSISTENT);
        return b.canBeReplaced() || b.is(BlockTags.FLOWERS) || b.is(BlockTags.SAPLINGS) || b.is(Blocks.BROWN_MUSHROOM) || b.is(Blocks.RED_MUSHROOM) || b.is(Blocks.SUGAR_CANE) || b.is(Blocks.SNOW) || b.is(Blocks.CACTUS)
                || b.is(Blocks.SWEET_BERRY_BUSH) || b.is(Blocks.MOSS_CARPET) || b.is(Blocks.PUMPKIN) || b.is(Blocks.MELON) || b.is(Blocks.BEE_NEST) || b.is(Blocks.COCOA);
    }

    static boolean natural(BlockState b) {
        return b.is(BlockTags.DIRT) || b.is(BlockTags.SAND) || b.is(BlockTags.BASE_STONE_OVERWORLD) || b.is(BlockTags.TERRACOTTA) || b.is(BlockTags.ICE) || b.is(Blocks.SNOW_BLOCK) || b.is(Blocks.GRAVEL) || b.is(Blocks.CLAY)
                || b.is(Blocks.SANDSTONE) || b.is(Blocks.RED_SANDSTONE) || b.is(Blocks.CALCITE) || b.is(Blocks.MANGROVE_ROOTS) || b.is(Blocks.MUDDY_MANGROVE_ROOTS)
                || b.is(BlockTags.COAL_ORES) || b.is(BlockTags.IRON_ORES) || b.is(BlockTags.COPPER_ORES) || b.is(Blocks.RED_MUSHROOM_BLOCK) || b.is(Blocks.BROWN_MUSHROOM_BLOCK) || b.is(Blocks.MUSHROOM_STEM);
    }

    /** Tronco so e de arvore se tem folha viva por perto: o da casa de alguem nao tem. */
    static boolean arvore(BlockGetter mundo, BlockPos p, BlockState b) {
        if (!b.is(BlockTags.LOGS)) return false;
        for (BlockPos v : BlockPos.betweenClosed(p.offset(-2, 0, -2), p.offset(2, 9, 2))) {
            BlockState f = mundo.getBlockState(v);
            if (f.getBlock() instanceof LeavesBlock && !f.getValue(LeavesBlock.PERSISTENT)) return true;
        }
        return false;
    }

    private Terreno() {}
}
