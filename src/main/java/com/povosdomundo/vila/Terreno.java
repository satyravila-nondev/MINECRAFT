package com.povosdomundo.vila;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import javax.annotation.Nullable;
import java.util.List;

/** Onde da para construir. A regra e nunca tocar no que alguem fez: so terreno natural, planta e arvore saem do caminho. */
public final class Terreno {

    static final int FUNDACAO = 5;
    private static final int MORRO = 4;

    /** Nulo se serve; senao, a chave do motivo. Vale nos dois lados: a tela usa para pintar a sombra, o servidor para decidir. */
    @Nullable
    public static String problema(Level mundo, Planta planta, BlockPos canto, BlockPos marco, int raio, List<BoundingBox> obras) {
        BoundingBox caixa = planta.caixa(canto);
        if (caixa.minX() < marco.getX() - raio || caixa.maxX() > marco.getX() + raio || caixa.minZ() < marco.getZ() - raio || caixa.maxZ() > marco.getZ() + raio) return "fora";
        if (caixa.minY() - 1 < mundo.getMinBuildHeight() || caixa.maxY() + 1 >= mundo.getMaxBuildHeight()) return "altura";
        for (BoundingBox o : obras) if (o.intersects(caixa.minX(), caixa.minZ(), caixa.maxX(), caixa.maxZ())) return "ocupado";
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int[] c : planta.colunas) {
            int x = canto.getX() + c[0], z = canto.getZ() + c[1];
            for (int y = planta.altura; y >= 1; y--) {
                p.set(x, canto.getY() + y, z);
                BlockState b = mundo.getBlockState(p);
                if (b.isAir()) continue;
                if (!b.getFluidState().isEmpty()) return "agua";
                if (mato(b)) continue;
                if (!natural(b) && !arvore(mundo, p, b)) return "construido";
                if (y > MORRO && natural(b)) return "morro";
            }
            boolean apoio = false;
            for (int d = 0; d <= FUNDACAO && !apoio; d++) {
                BlockState b = mundo.getBlockState(p.set(x, canto.getY() - d, z));
                if (!livre(b) && !natural(b) && !arvore(mundo, p, b)) return "construido";
                apoio = !livre(b) && natural(b);
            }
            if (!apoio) return "buraco";
        }
        return null;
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
