package com.povosdomundo.lugares.cliente;

import com.mojang.blaze3d.systems.RenderSystem;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.lugares.Chegada;
import com.povosdomundo.entity.Race;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.cliente.ReputacaoCliente;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

/** O nome do lugar no alto da tela, na cor do povo, entre dois filetes que se abrem. */
public final class TituloDoLugar {

    private static final int ENTRA = 12, FICA = 70, SAI = 24, DURA = ENTRA + FICA + SAI;
    private static final float ESCALA = 2.0F;

    @Nullable
    private static Chegada.Aviso aviso;
    private static int idade;

    public static void mostrar(Chegada.Aviso novo) {
        aviso = novo;
        idade = 0;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6F, 0.8F));
    }

    private static void desenhar(ForgeGui gui, GuiGraphics g, float parcial, int largura, int altura) {
        if (aviso == null || Minecraft.getInstance().options.hideGui) return;
        float t = idade + parcial;
        float forca = t < ENTRA ? t / ENTRA : t > ENTRA + FICA ? 1.0F - (t - ENTRA - FICA) / SAI : 1.0F;
        int alfa = Mth.clamp((int) (forca * 255.0F), 0, 255);
        if (alfa < 8) return;      // a fonte desenha opaco quando o alfa e quase zero
        Font fonte = Minecraft.getInstance().font;
        Component titulo = Lugar.titulo(aviso.tipo(), aviso.nome()), sub = subtitulo(aviso.tipo());
        float escala = Math.min(ESCALA, (largura - 60.0F) / Math.max(1, fonte.width(titulo)));
        int cor = aviso.tipo().cor, meio = largura / 2, y = Math.max(34, altura / 6);
        RenderSystem.enableBlend();
        g.pose().pushPose();
        g.pose().translate(meio, y, 0.0F);
        g.pose().scale(escala, escala, 1.0F);
        g.drawString(fonte, titulo, -fonte.width(titulo) / 2, 0, alfa << 24 | cor, true);
        g.pose().popPose();
        int fim = y + (int) (fonte.lineHeight * escala) + 3, meiaSub = fonte.width(sub) / 2 + 8;
        g.drawString(fonte, sub, meio - fonte.width(sub) / 2, fim, alfa << 24 | 0xF2F2F2, true);
        int filete = (int) (46.0F * Mth.clamp(t / (ENTRA * 1.6F), 0.0F, 1.0F)), linha = fim + fonte.lineHeight / 2 - 1;
        for (int i = 0; i < filete; i++) {      // some aos poucos para fora
            int c = (int) (alfa * (1.0F - i / 46.0F)) << 24 | cor;
            g.fill(meio - meiaSub - i - 1, linha, meio - meiaSub - i, linha + 1, c);
            g.fill(meio + meiaSub + i, linha, meio + meiaSub + i + 1, linha + 1, c);
        }
        RenderSystem.disableBlend();
    }

    /** Nas cidades, tambem o que o povo pensa do jogador. */
    private static Component subtitulo(Lugar.Tipo tipo) {
        Component sub = Lugar.subtitulo(tipo);
        if (tipo == Lugar.Tipo.ARENA || tipo == Lugar.Tipo.MORTO) return sub;
        Nivel n = ReputacaoCliente.nivel(Race.valueOf(tipo.name()));
        return Component.empty().append(sub).append(" - ").append(n.nome().copy().withStyle(s -> s.withColor(n.cor)));
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class NoMod {
        @SubscribeEvent
        public static void aoRegistrar(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.TITLE_TEXT.id(), "nome_do_lugar", TituloDoLugar::desenhar);
        }
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class NoJogo {
        @SubscribeEvent
        public static void aoTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || aviso == null || Minecraft.getInstance().isPaused()) return;
            if (++idade >= DURA || Minecraft.getInstance().level == null) aviso = null;
        }
    }

    private TituloDoLugar() {}
}
