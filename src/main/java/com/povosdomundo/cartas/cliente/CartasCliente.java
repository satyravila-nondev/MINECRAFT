package com.povosdomundo.cartas.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.RaridadeArma;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Mostra a raridade e os encaixes na descricao da arma. Somente cliente. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CartasCliente {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void aoMostrarDescricao(ItemTooltipEvent event) {
        ItemStack arma = event.getItemStack();
        if (!Encaixes.aceitaCartas(arma)) return;
        RaridadeArma raridade = Encaixes.raridade(arma);
        List<CartaItem> cartas = Encaixes.cartas(arma);
        List<Component> novas = new ArrayList<>();
        novas.add(Component.translatable("carta.povosdomundo.raridade." + raridade.id + (Encaixes.ehPeca(arma) ? ".peca" : "")).withStyle(raridade.cor));
        for (CartaItem c : cartas) {
            novas.add(Component.literal("\u25C6 ").append(c.getName(ItemStack.EMPTY)).withStyle(c.nivel().cor)
                    .append(Component.literal(" ").append(c.efeito()).withStyle(ChatFormatting.BLUE)));
        }
        for (int i = cartas.size(); i < raridade.encaixes(); i++) {
            novas.add(Component.literal("\u25C7 ").append(Component.translatable("carta.povosdomundo.vazio")).withStyle(ChatFormatting.DARK_GRAY));
        }
        List<Component> linhas = event.getToolTip();
        if (raridade != RaridadeArma.COMUM && !linhas.isEmpty()) {
            linhas.set(0, linhas.get(0).copy().withStyle(raridade.cor));
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(arma.getItem());
        int pos = id != null && PovosDoMundo.MOD_ID.equals(id.getNamespace()) ? 2 : 1;   // depois da descricao da arma
        linhas.addAll(Math.min(pos, linhas.size()), novas);
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBus {
        @SubscribeEvent
        public static void aoIniciar(FMLClientSetupEvent event) {
            event.enqueueWork(() -> MenuScreens.register(Cartas.BANCADA_MENU.get(), BancadaCartasScreen::new));
        }
    }

    private CartasCliente() {}
}
