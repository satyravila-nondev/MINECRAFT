package com.povosdomundo.client;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

/** Animacoes do arco/escudo e textos de descricao dos itens. Somente cliente. */
public final class ClientSetup {

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void onLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
            GeneratedModels.registerAll(event);
        }

        @SubscribeEvent
        public static void onRenderers(EntityRenderersEvent.RegisterRenderers event) {
            RaceRenderer.registerAll(event);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemProperties.register(ModItems.ARCO_ELFO.get(), new ResourceLocation("pull"),
                        (stack, level, entity, seed) -> {
                            if (entity == null || entity.getUseItem() != stack) return 0.0F;
                            return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                        });
                ItemProperties.register(ModItems.ARCO_ELFO.get(), new ResourceLocation("pulling"),
                        (stack, level, entity, seed) ->
                                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                for (var bow : ModItems.BOWS) {
                    ItemProperties.register(bow.get(), new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                        if (entity == null || entity.getUseItem() != stack) return 0.0F;
                        return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                    });
                    ItemProperties.register(bow.get(), new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                }
                ItemProperties.register(ModItems.ESCUDO_GOBLIN.get(), new ResourceLocation("blocking"),
                        (stack, level, entity, seed) ->
                                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            });
        }
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
            if (event.getItemStack().getItem() instanceof com.povosdomundo.cartas.CartaItem) return;   // descricao propria
            if (id == null || !PovosDoMundo.MOD_ID.equals(id.getNamespace())) return;
            event.getToolTip().add(1, Component.translatable("tooltip." + PovosDoMundo.MOD_ID + "." + id.getPath())
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    private ClientSetup() {}
}
