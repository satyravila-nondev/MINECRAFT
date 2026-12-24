package com.povosdomundo.assobio.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.assobio.RedeAssobio;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

/** Um toque na tecla assobia; segurar abre a lista. */
public final class AssobioCliente {

    public static final KeyMapping TECLA = new KeyMapping("key.povosdomundo.assobio", InputConstants.KEY_H, "itemGroup.povosdomundo");
    private static final int SEGURAR = 8;
    private static int segurando = 0;

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class NoMod {
        @SubscribeEvent
        public static void teclas(RegisterKeyMappingsEvent event) {
            event.register(TECLA);
        }
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class NoJogo {
        @SubscribeEvent
        public static void aoTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            boolean tocou = false;
            while (TECLA.consumeClick()) tocou = true;
            if (mc.player == null || mc.screen != null) {
                segurando = 0;
            } else if (TECLA.isDown()) {
                if (++segurando == SEGURAR) RedeAssobio.mandar(new RedeAssobio.Pedir());
            } else {
                if (segurando > 0 && segurando < SEGURAR || segurando == 0 && tocou) RedeAssobio.mandar(new RedeAssobio.Chamar(Optional.empty()));
                segurando = 0;
            }
        }
    }

    private AssobioCliente() {}
}
