package com.povosdomundo.forja.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.forja.Forja;
import com.povosdomundo.forja.Melhoria;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** O nivel do item na descricao, em estrelas, logo acima da raridade. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ForjaCliente {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMostrarDescricao(ItemTooltipEvent event) {
        ItemStack item = event.getItemStack();
        Melhoria.Nivel n = Melhoria.aceita(item) ? Melhoria.atual(item) : null;
        if (n == null) return;
        var linhas = event.getToolTip();
        linhas.add(Math.min(2, linhas.size()), Component.literal("\u2605".repeat(n.numero())).withStyle(ChatFormatting.GOLD)
                .append(Component.literal("\u2606".repeat(Melhoria.MAXIMO - n.numero())).withStyle(ChatFormatting.DARK_GRAY))
                .append(Component.literal(" ").append(ForjaScreen.ganho(item, n)).withStyle(ChatFormatting.GRAY)));
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void aoIniciar(FMLClientSetupEvent event) {
            event.enqueueWork(() -> MenuScreens.register(Forja.MENU.get(), ForjaScreen::new));
        }
    }

    private ForjaCliente() {}
}
