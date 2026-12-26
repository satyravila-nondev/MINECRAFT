package com.povosdomundo.teste;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.controls.KeyBindsScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** Fotos da tela inicial, uma por cena, e das telas que vem logo depois dela. gradlew runClient -Pcapturas=inicio */
final class CenaInicio {

    private static int t = 0;

    static void tick(Minecraft mc) {
        if (mc.getOverlay() != null || t == 0 && !(mc.screen instanceof TitleScreen)) return;
        t++;
        int fim = 9 * 220 + 40;      // cada cena fica uns 11 segundos
        if (t < fim && (t % 220 == 120 || t == 215)) CapturasCliente.foto("inicio_" + String.format("%04d", t));
        if (t == fim) mc.setScreen(new SelectWorldScreen(new TitleScreen()));
        if (t == fim + 60) CapturasCliente.foto("inicio_mundos");
        if (t == fim + 61) mc.setScreen(new OptionsScreen(new TitleScreen(), mc.options));
        if (t == fim + 90) CapturasCliente.foto("inicio_opcoes");
        if (t == fim + 91) mc.setScreen(new KeyBindsScreen(new TitleScreen(), mc.options));
        if (t == fim + 120) CapturasCliente.foto("inicio_teclas");
        if (t == fim + 121) mc.setScreen(new JoinMultiplayerScreen(new TitleScreen()));
        if (t == fim + 150) CapturasCliente.foto("inicio_servidores");
        if (t == fim + 151) mc.setScreen(new net.minecraftforge.client.gui.ModListScreen(new TitleScreen()));
        if (t == fim + 180) CapturasCliente.foto("inicio_mods");
        if (t == fim + 190) mc.stop();
    }

    private CenaInicio() {}
}
