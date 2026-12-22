package com.povosdomundo.invocador;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registro do Altar dos Povos. */
public final class Altar {

    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> BLOCO = BLOCOS.register("altar_povos",
            () -> new AltarPovosBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(5.0F, 1200.0F).sound(SoundType.POLISHED_DEEPSLATE).lightLevel(s -> 9).noOcclusion()));

    public static void iniciar(IEventBus modBus) {
        ITENS.register("altar_povos", () -> new BlockItem(BLOCO.get(), new Item.Properties().rarity(Rarity.RARE)));
        BLOCOS.register(modBus);
        ITENS.register(modBus);
    }

    private Altar() {}
}
