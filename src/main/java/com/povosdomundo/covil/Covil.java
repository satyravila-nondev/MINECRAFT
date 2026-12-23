package com.povosdomundo.covil;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registro do covil: o ninho, o Aegis, o queijo e a bussola que leva ate la. */
public final class Covil {

    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TIPOS = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> NINHO = BLOCOS.register("ninho_guardiao", NinhoBlock::new);
    public static final RegistryObject<BlockEntityType<NinhoBlock.Ninho>> TIPO_NINHO = TIPOS.register("ninho_guardiao", () -> BlockEntityType.Builder.of(NinhoBlock.Ninho::new, NINHO.get()).build(null));

    public static final RegistryObject<Item> AEGIS = ITENS.register("aegis", AegisItem::new);
    public static final RegistryObject<Item> QUEIJO = ITENS.register("queijo_guardiao", QueijoItem::new);
    public static final RegistryObject<Item> BUSSOLA = ITENS.register("bussola_covil", BussolaCovilItem::new);
    public static final RegistryObject<Item> OVO = ITENS.register("ovo_guardiao_caverna", () -> new ForgeSpawnEggItem(ModEntities.GUARDIAO_CAVERNA, 0x7A2418, 0xFF9A2E, new Item.Properties()));

    public static void iniciar(IEventBus modBus) {
        ITENS.register("ninho_guardiao", () -> new BlockItem(NINHO.get(), new Item.Properties().rarity(Rarity.EPIC)));
        BLOCOS.register(modBus);
        ITENS.register(modBus);
        TIPOS.register(modBus);
    }

    private Covil() {}
}
