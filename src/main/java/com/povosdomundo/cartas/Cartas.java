package com.povosdomundo.cartas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Modulo das cartas: registro dos itens, da receita e da aba criativa.
 * O resto do mod so conversa com ele por esta classe e por {@link Encaixes}.
 */
public final class Cartas {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<RecipeSerializer<?>> RECEITAS =
            DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<RecipeSerializer<RetirarCartaRecipe>> RETIRAR_CARTA =
            RECEITAS.register("retirar_carta", () -> new SimpleCraftingRecipeSerializer<>(RetirarCartaRecipe::new));

    static {
        for (TipoCarta tipo : TipoCarta.values()) {
            for (NivelCarta nivel : NivelCarta.values()) {
                if (tipo.campeao() == (nivel == NivelCarta.CAMPEAO)) {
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

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        RECEITAS.register(modBus);
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, CartasConfig.SPEC, "povosdomundo-cartas.toml");
    }

    private Cartas() {}
}
