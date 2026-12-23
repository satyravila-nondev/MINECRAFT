package com.povosdomundo.mata;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Registro dos guardioes da mata. */
public final class Mata {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Item> FRUTO = ITENS.register("fruto_colosso", FrutoItem::new);
    public static final RegistryObject<Item> OVO_ILHA = ITENS.register("ovo_casco_ilha", () -> new ForgeSpawnEggItem(ModEntities.CASCO_ILHA, 0x4B4430, 0x738E3C, new Item.Properties()));

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("mata.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
    }

    private Mata() {}
}
