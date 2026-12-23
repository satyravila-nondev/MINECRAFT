package com.povosdomundo.cartas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

/**
 * Modulo das cartas: registro dos itens, da bancada e da aba criativa.
 * O resto do mod so conversa com ele por esta classe e por {@link Encaixes}.
 */
public final class Cartas {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> BANCADA = BLOCOS.register("bancada_cartas",
            () -> new BancadaCartasBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(2.5F)
                    .sound(SoundType.WOOD).lightLevel(s -> 9).noOcclusion()));
    public static final RegistryObject<MenuType<BancadaCartasMenu>> BANCADA_MENU = MENUS.register("bancada_cartas",
            () -> new MenuType<>(BancadaCartasMenu::new, FeatureFlags.DEFAULT_FLAGS));

    static {
        ITENS.register("bancada_cartas", () -> new BlockItem(BANCADA.get(), new Item.Properties()));
    }

    static {
        for (TipoCarta tipo : TipoCarta.values()) {
            for (NivelCarta nivel : NivelCarta.values()) {
                if (tipo.campeao() ? nivel == tipo.nivelUnico() : nivel.ordinal() <= NivelCarta.LENDARIA.ordinal()) {
                    ITENS.register(nome(tipo, nivel), () -> new CartaItem(tipo, nivel));
                }
            }
        }
        PovosDoMundo.TABS.register("cartas", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.povosdomundo.cartas"))
                .withTabsBefore(PovosDoMundo.MAIN_TAB.getId())
                .icon(() -> new ItemStack(item(TipoCarta.CAMPEAO_ANAO, NivelCarta.CAMPEAO)))
                .displayItems((params, saida) -> {
                    ITENS.getEntries().forEach(i -> saida.accept(i.get()));
                    // uma versao lendaria de cada arma, para testar os encaixes
                    ForgeRegistries.ITEMS.getValues().stream().map(ItemStack::new).filter(Encaixes::aceitaCartas)
                            .forEach(s -> saida.accept(Encaixes.comRaridade(s, RaridadeArma.LENDARIA)));
                })
                .build());
    }

    public static String nome(TipoCarta tipo, NivelCarta nivel) {
        return tipo.campeao() ? "carta_" + tipo.id : "carta_" + tipo.id + "_" + nivel.id;
    }

    public static CartaItem item(TipoCarta tipo, NivelCarta nivel) {
        return (CartaItem) ForgeRegistries.ITEMS.getValue(
                new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, nome(tipo, nivel)));
    }

    /** Carta do nivel seguinte, ou null se esta nao pode ser fundida (lendaria, Campeao e boss). */
    @Nullable
    public static CartaItem fundir(CartaItem carta) {
        return carta.nivel().ordinal() >= NivelCarta.LENDARIA.ordinal() ? null
                : item(carta.tipo(), NivelCarta.values()[carta.nivel().ordinal() + 1]);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        BLOCOS.register(modBus);
        MENUS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CartasConfig.SPEC, "povosdomundo-cartas.toml");
    }

    private Cartas() {}
}
