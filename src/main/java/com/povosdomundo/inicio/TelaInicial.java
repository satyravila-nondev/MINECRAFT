package com.povosdomundo.inicio;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import com.mojang.logging.LogUtils;
import com.povosdomundo.Config;
import com.povosdomundo.PovosDoMundo;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SplashRenderer;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.CubeMap;
import net.minecraft.client.renderer.PanoramaRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Troca o fundo, o letreiro e a frase amarela da tela inicial do jogo pelos do mod. Os botoes continuam os do jogo,
 * entao os que outros mods poem ali seguem funcionando. As telas de antes do mundo (escolher mundo, opcoes) usam o mesmo
 * fundo, mais escuro, no lugar da terra. Desliga em config: inicio.tela_do_mod
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TelaInicial {

    private static final ResourceLocation LETREIRO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/inicio/letreiro.png");
    private static final int LARGO = 280, ALTO = 52;
    private static final String[] FRASES = {
            "Oito povos, um portal!", "O Pudge está com fome!", "Cuidado com o gancho!", "Feito por pai e filho!",
            "O Axe não pede licença!", "Tem Dobrão aí?", "Junte três cartas iguais!", "O Curupira viu você!", "Assobie com a tecla H!",
            "Cinco portões, cinco chefões!", "Leia o Livro dos Povos!", "O Colecionador paga bem?", "Goblin honesto? Raridade!"};

    private static final class Fundo extends PanoramaRenderer {
        private Fundo() {
            super(new CubeMap(new ResourceLocation("textures/gui/title/background/panorama")));
        }

        @Override
        public void render(float passou, float alfa) {
            Minecraft mc = Minecraft.getInstance();
            GuiGraphics g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            FundoInicio.desenhar(g, mc.getWindow().getGuiScaledWidth(), mc.getWindow().getGuiScaledHeight(), 1.0F - alfa);
        }
    }

    private static final class Letreiro extends LogoRenderer {
        private Letreiro() {
            super(false);
        }

        @Override
        public void renderLogo(GuiGraphics g, int largura, float alfa, int y) {
            float escala = Math.min(1.0F, (largura - 16.0F) / LARGO);
            RenderSystem.enableBlend();
            g.setColor(1.0F, 1.0F, 1.0F, alfa);
            g.pose().pushPose();
            g.pose().translate(largura / 2.0F, y - 10.0F, 0.0F);
            g.pose().scale(escala, escala, 1.0F);
            g.blit(LETREIRO, -LARGO / 2, 0, LARGO, ALTO, 0.0F, 0.0F, LARGO, ALTO, LARGO, ALTO);
            g.pose().popPose();
            g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }

    /** A frase amarela, um pouco abaixo de onde o jogo poe: o letreiro do mod e mais largo que o do Minecraft. */
    private static final class Frase extends SplashRenderer {
        private final String texto;

        private Frase(String texto) {
            super(texto);
            this.texto = texto;
        }

        @Override
        public void render(GuiGraphics g, int largura, Font fonte, int alfa) {
            float pulsa = 1.25F - Mth.abs(Mth.sin((Util.getMillis() % 1000L) / 1000.0F * Mth.TWO_PI) * 0.08F);
            g.pose().pushPose();
            g.pose().translate(largura / 2.0F + 92.0F, 86.0F, 0.0F);
            g.pose().mulPose(Axis.ZP.rotationDegrees(-7.0F));
            g.pose().scale(pulsa, pulsa, 1.0F);
            g.drawCenteredString(fonte, texto, 0, -4, 0xFFE45C | alfa);
            g.pose().popPose();
        }
    }

    private static boolean ligada() {
        return Config.TITLE_SCREEN.get();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void aoAbrir(ScreenEvent.Opening e) {
        if (!(e.getNewScreen() instanceof TitleScreen tela) || !ligada()) return;
        trocar(tela, PanoramaRenderer.class, new Fundo());
        trocar(tela, LogoRenderer.class, new Letreiro());
        trocar(tela, SplashRenderer.class, new Frase(FRASES[RandomSource.create().nextInt(FRASES.length)]));
    }

    /** Pelo tipo do campo, que e unico na tela: o nome muda entre o jogo e o ambiente de programacao. */
    private static void trocar(TitleScreen tela, Class<?> tipo, Object valor) {
        for (Field f : TitleScreen.class.getDeclaredFields()) {
            if (f.getType() != tipo || Modifier.isStatic(f.getModifiers())) continue;
            try {
                f.setAccessible(true);
                f.set(tela, valor);
            } catch (ReflectiveOperationException | RuntimeException erro) {      // fica o do jogo
                LogUtils.getLogger().warn("Tela inicial: {} continua o do jogo", tipo.getSimpleName(), erro);
            }
            return;
        }
    }

    // ------------------------------------------------------------------ telas de antes do mundo
    @SubscribeEvent
    public static void aoFundo(ScreenEvent.BackgroundRendered e) {
        if (Minecraft.getInstance().level != null || e.getScreen() instanceof TitleScreen || !ligada()) return;
        FundoInicio.desenhar(e.getGuiGraphics(), e.getScreen().width, e.getScreen().height, 0.55F);
    }

    /** As listas (mundos, servidores, opcoes) pintam terra por conta propria. */
    @SubscribeEvent
    public static void aoMontar(ScreenEvent.Init.Post e) {
        if (Minecraft.getInstance().level != null || !ligada()) return;
        for (var filho : e.getListenersList()) {
            if (!(filho instanceof AbstractSelectionList<?> lista)) continue;
            lista.setRenderBackground(false);
            lista.setRenderTopAndBottom(false);
        }
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent e) {
        if (e.phase == TickEvent.Phase.END && Minecraft.getInstance().level != null) FundoInicio.largar();
    }

    private TelaInicial() {}
}
