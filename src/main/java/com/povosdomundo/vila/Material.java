package com.povosdomundo.vila;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HayBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;
import java.util.Locale;

/** Os materiais de obra, em familias: qualquer madeira serve de madeira. O que e raro ou miudo ja esta na mao de obra. */
public enum Material {
    MADEIRA(Items.OAK_LOG), PEDRA(Items.COBBLESTONE), BARRO(Items.BRICKS), PANO(Items.WHITE_WOOL), VIDRO(Items.GLASS), METAL(Items.IRON_INGOT);

    public final Item icone;

    Material(Item icone) {
        this.icone = icone;
    }

    public Component nome() {
        return Vilas.texto("material." + name().toLowerCase(Locale.ROOT));
    }

    /** De que familia e este bloco da construcao; nulo para terra, planta e agua, que nao custam nada. */
    @Nullable
    public static Material doBloco(BlockState b) {
        Block bloco = b.getBlock();
        if (b.isAir() || Planta.planta(b) || !b.getFluidState().isEmpty() && !b.isSolid() || b.is(BlockTags.DIRT) || b.is(BlockTags.SAND) || b.is(BlockTags.SNOW) || b.is(BlockTags.ICE)
                || b.is(Blocks.GRAVEL) || b.is(Blocks.CLAY) || b.is(Blocks.DIRT_PATH)) return null;
        String nome = BuiltInRegistries.BLOCK.getKey(bloco).getPath();
        if (b.is(BlockTags.WOOL) || b.is(BlockTags.WOOL_CARPETS) || bloco instanceof BedBlock || bloco instanceof HayBlock || b.is(BlockTags.BANNERS)) return PANO;
        if (nome.contains("glass")) return VIDRO;
        if (nome.contains("copper") || nome.contains("iron") || nome.contains("chain") || nome.contains("lantern") || nome.contains("cauldron") || nome.contains("anvil") || nome.contains("rail") && b.is(BlockTags.RAILS)) return METAL;
        if (nome.contains("mud_brick") || nome.contains("terracotta") || nome.equals("packed_mud") || nome.equals("bricks")) return BARRO;
        if (b.is(BlockTags.MINEABLE_WITH_AXE)) return MADEIRA;
        return b.is(BlockTags.MINEABLE_WITH_PICKAXE) ? PEDRA : null;
    }

    /** Quanto um destes vale como este material; 0 se nao serve. Item com nome ou encantado nunca serve. */
    public int valor(ItemStack s) {
        if (s.isEmpty() || s.hasTag()) return 0;
        return switch (this) {
            case MADEIRA -> s.is(ItemTags.LOGS) || s.is(Items.BAMBOO_BLOCK) ? 4 : s.is(ItemTags.PLANKS) ? 1 : 0;
            case PEDRA -> s.is(Tags.Items.STONE) || s.is(Tags.Items.COBBLESTONE) || s.is(ItemTags.STONE_BRICKS) || s.is(ItemTags.STONE_CRAFTING_MATERIALS) || s.is(Tags.Items.SANDSTONE) || s.is(Items.SMOOTH_STONE)
                    || s.is(Items.DEEPSLATE_BRICKS) || s.is(Items.POLISHED_DEEPSLATE) || s.is(Items.CALCITE) || s.is(Items.TUFF) || s.is(Items.BLACKSTONE) ? 1 : 0;
            case BARRO -> s.is(ItemTags.TERRACOTTA) || s.is(Items.BRICKS) || s.is(Items.CLAY) || s.is(Items.MUD) || s.is(Items.PACKED_MUD) || s.is(Items.MUD_BRICKS) ? 1 : 0;
            case PANO -> s.is(ItemTags.WOOL) || s.is(Items.HAY_BLOCK) ? 1 : 0;
            case VIDRO -> s.is(Tags.Items.GLASS) ? 1 : 0;
            case METAL -> s.is(Tags.Items.INGOTS_IRON) || s.is(Tags.Items.INGOTS_COPPER) ? 1 : s.is(Items.IRON_BLOCK) || s.is(Items.COPPER_BLOCK) ? 9 : 0;
        };
    }
}
