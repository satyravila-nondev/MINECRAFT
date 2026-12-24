package com.povosdomundo.portal;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/** Registro dos blocos do portal e da arena. A montagem fica em {@link Moldura} e a dimensao em {@link Arena}. */
public final class Portal {

    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    /** Uma por povo, deixada pelo Campeao. */
    public static final Map<Race, RegistryObject<Block>> PEDRAS = new EnumMap<>(Race.class);

    static {
        for (Race povo : Race.values()) {
            String id = "pedra_runica_" + povo.name().toLowerCase(Locale.ROOT);
            RegistryObject<Block> pedra = BLOCOS.register(id, () -> new Block(BlockBehaviour.Properties.of().mapColor(MapColor.STONE)
                    .strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(SoundType.DEEPSLATE_BRICKS)
                    .lightLevel(s -> 7).pushReaction(PushReaction.BLOCK)));
            PEDRAS.put(povo, pedra);
            ITENS.register(id, () -> new BlockItem(pedra.get(), new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
        }
    }

    /** As duas de baixo da moldura, feitas na bancada so para o portal. */
    public static final RegistryObject<Block> JURAMENTO = base("pedra_juramento", MapColor.COLOR_BLUE, SoundType.NETHERITE_BLOCK, 5);
    public static final RegistryObject<Block> PRANTO = base("pedra_pranto", MapColor.COLOR_PURPLE, SoundType.STONE, 9);

    private static RegistryObject<Block> base(String id, MapColor cor, SoundType som, int luz) {
        RegistryObject<Block> bloco = BLOCOS.register(id, () -> new Block(BlockBehaviour.Properties.of().mapColor(cor)
                .strength(5.0F, 1200.0F).requiresCorrectToolForDrops().sound(som).lightLevel(s -> luz).pushReaction(PushReaction.BLOCK)));
        ITENS.register(id, () -> new BlockItem(bloco.get(), new Item.Properties().rarity(Rarity.RARE).fireResistant()));
        return bloco;
    }

    public static final RegistryObject<Block> PORTAL = BLOCOS.register("portal_povos",
            () -> new PortalPovosBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).noCollission().noOcclusion()
                    .strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.GLASS).lightLevel(s -> 12).pushReaction(PushReaction.BLOCK)));

    /** Fecha os portoes da arena. */
    public static final RegistryObject<Block> SELO = BLOCOS.register("selo_portao",
            () -> new SeloPortaoBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).strength(-1.0F, 3600000.0F)
                    .noLootTable().sound(SoundType.NETHERITE_BLOCK).lightLevel(s -> s.getValue(SeloPortaoBlock.MARCA) ? 10 : 5)
                    .pushReaction(PushReaction.BLOCK)));

    public static void iniciar(IEventBus modBus) {
        BLOCOS.register(modBus);
        ITENS.register(modBus);
    }

    private Portal() {}
}
