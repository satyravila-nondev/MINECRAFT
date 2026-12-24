package com.povosdomundo.client;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.SetBonus;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.boss.Mirana;
import com.povosdomundo.item.BussolaItem;
import com.povosdomundo.item.RaceArmorItem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.item.CompassItemPropertyFunction;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.Locale;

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
        public static void onModels(net.minecraftforge.client.event.ModelEvent.RegisterAdditional event) {
            event.register(GanchoRenderer.PONTA);
            event.register(com.povosdomundo.ferramentas.cliente.CordaRenderer.PONTA_ARPAO);
            event.register(com.povosdomundo.ferramentas.cliente.CordaRenderer.PONTA_ARPEU);
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                ItemProperties.register(ModItems.ARCO_ELFO.get(), new ResourceLocation("pull"),
                        (stack, level, entity, seed) -> {
                            if (miraDeMob(entity)) return puxada(entity);
                            if (entity == null || entity.getUseItem() != stack) return 0.0F;
                            return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                        });
                ItemProperties.register(ModItems.ARCO_ELFO.get(), new ResourceLocation("pulling"),
                        (stack, level, entity, seed) ->
                                miraDeMob(entity) && puxada(entity) > 0.0F || entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                for (var bow : ModItems.BOWS) {
                    ItemProperties.register(bow.get(), new ResourceLocation("pull"), (stack, level, entity, seed) -> {
                        if (miraDeMob(entity)) return puxada(entity);
                        if (entity == null || entity.getUseItem() != stack) return 0.0F;
                        return (stack.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
                    });
                    ItemProperties.register(bow.get(), new ResourceLocation("pulling"), (stack, level, entity, seed) ->
                            miraDeMob(entity) && puxada(entity) > 0.0F || entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
                }
                for (var bussola : ModItems.BUSSOLAS.values()) {
                    ItemProperties.register(bussola.get(), new ResourceLocation("angle"),
                            new CompassItemPropertyFunction((level, stack, entity) -> BussolaItem.alvo(stack)));
                }
                ItemProperties.register(com.povosdomundo.covil.Covil.BUSSOLA.get(), new ResourceLocation("angle"),
                        new CompassItemPropertyFunction((level, stack, entity) -> BussolaItem.alvo(stack)));
                ItemProperties.register(com.povosdomundo.colecionador.Colecoes.BUSSOLA.get(), new ResourceLocation("angle"),
                        new CompassItemPropertyFunction((level, stack, entity) -> BussolaItem.alvo(stack)));
                ItemProperties.register(ModItems.ESCUDO_GOBLIN.get(), new ResourceLocation("blocking"),
                        (stack, level, entity, seed) ->
                                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
            });
        }

        /** Guerreiros nao "usam" o arco como o jogador, entao o quanto ele esta puxado vem do relogio dos golpes. */
        private static boolean miraDeMob(@Nullable LivingEntity e) {
            return (e instanceof RaceWarrior || e instanceof Mirana) && ((Mob) e).isAggressive();
        }

        private static float puxada(LivingEntity e) {
            return ((Golpeador) e).movimento().puxada(e.tickCount);
        }
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBus {
        @SubscribeEvent
        public static void onTooltip(ItemTooltipEvent event) {
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
            if (event.getItemStack().getItem() instanceof com.povosdomundo.cartas.CartaItem) return;   // descricao propria
            if (id == null || !PovosDoMundo.MOD_ID.equals(id.getNamespace())) return;
            String dica = "tooltip." + PovosDoMundo.MOD_ID + "." + id.getPath();
            if (net.minecraft.client.resources.language.I18n.exists(dica)) event.getToolTip().add(1, Component.translatable(dica).withStyle(ChatFormatting.GRAY));
            if (event.getItemStack().getItem() instanceof RaceArmorItem peca) conjunto(event, peca.povo());
        }

        /** Quantas pecas do povo o jogador ja veste e o que elas dao juntas. */
        private static void conjunto(ItemTooltipEvent event, Race povo) {
            int n = event.getEntity() == null ? 0 : SetBonus.pecas(event.getEntity(), povo);
            String chave = "conjunto." + PovosDoMundo.MOD_ID + "." + povo.name().toLowerCase(Locale.ROOT);
            event.getToolTip().add(2, Component.translatable(chave, n).withStyle(n == 4 ? ChatFormatting.GOLD : ChatFormatting.YELLOW));
            event.getToolTip().add(3, Component.translatable(chave + ".bonus").withStyle(n == 4 ? ChatFormatting.GREEN : ChatFormatting.DARK_GRAY));
        }
    }

    private ClientSetup() {}
}
