package com.povosdomundo.mata;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.Block;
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

    public static final RegistryObject<Item> ASSOBIO = ITENS.register("assobio_curupira", AssobioItem::new);
    public static final RegistryObject<Item> ESCAMA = ITENS.register("escama_boitata", () -> new Item(new Item.Properties().fireResistant()) {
        @Override
        public int getBurnTime(ItemStack item, @javax.annotation.Nullable RecipeType<?> forno) {
            return 6400;
        }
    });
    public static final RegistryObject<Item> LANTERNA = ITENS.register("lanterna_boitata", LanternaItem::new);
    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final RegistryObject<Block> TOCHA = BLOCOS.register("tocha_boitata", TochaBlock::new);
    public static final RegistryObject<Item> TOCHA_ITEM = ITENS.register("tocha_boitata", () -> new BlockItem(TOCHA.get(), new Item.Properties()));
    public static final RegistryObject<Item> OVO_CURUPIRA = ITENS.register("ovo_curupira", () -> new ForgeSpawnEggItem(ModEntities.CURUPIRA, 0x47311D, 0xFFB43A, new Item.Properties()));
    public static final RegistryObject<Item> OVO_BOITATA = ITENS.register("ovo_boitata", () -> new ForgeSpawnEggItem(ModEntities.BOITATA, 0x181518, 0xE87A1C, new Item.Properties()));

    public static final DeferredRegister<ParticleType<?>> PARTICULAS = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, PovosDoMundo.MOD_ID);
    /** Marca de pe no chao. A velocidade x e z diz para onde o pe aponta. */
    public static final RegistryObject<SimpleParticleType> PEGADA = PARTICULAS.register("pegada", () -> new SimpleParticleType(true));

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("mata.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        BLOCOS.register(modBus);
        PARTICULAS.register(modBus);
    }

    private Mata() {}
}
