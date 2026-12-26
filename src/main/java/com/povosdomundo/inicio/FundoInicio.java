package com.povosdomundo.inicio;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import com.povosdomundo.PovosDoMundo;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;

/**
 * O fundo da tela inicial: fotos do proprio mod que se aproximam devagar e trocam entre si, com fagulhas ou neve por cima.
 * So a foto da vez e a seguinte ficam na memoria; ao entrar num mundo, nenhuma.
 */
public final class FundoInicio {

    /** direcao: para onde a foto desliza (-1 a 1). cor e sobe: o que flutua na frente. */
    private record Cena(String nome, float direcao, int cor, boolean sobe) {}

    private static final Cena[] CENAS = {
            new Cena("orcs", 1.0F, 0xFFB060, true),
            new Cena("exilados", -1.0F, 0xECE8FF, false),
            new Cena("arena", 1.0F, 0xB98CFF, true),
            new Cena("elfos", -1.0F, 0xFFF2A8, true),
            new Cena("mortos", 1.0F, 0x7DF2D8, true),
            new Cena("goblins", -1.0F, 0xFFA64D, true),
            new Cena("kobolds", 1.0F, 0xD9A8FF, true),
            new Cena("lizardfolks", -1.0F, 0xCDEB8A, false),
            new Cena("anoes", 1.0F, 0xFFB060, true)
    };
    /** Tempos em milissegundos. */
    private static final long DURA = 11000L, TROCA = 1800L;
    private static final float APROXIMA = 0.07F, DESLIZA = 0.02F, FOLGA = 1.05F;
    private static final int FLOCOS = 46;

    /** Uma foto sendo lida, na placa de video ou com defeito. */
    private static final class Foto {
        private final int cena;
        private final CompletableFuture<NativeImage> leitura;
        @Nullable
        private DynamicTexture textura;
        private boolean defeito;

        private Foto(int cena) {
            this.cena = cena;
            ResourceLocation onde = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/inicio/" + CENAS[cena].nome() + ".jpg");
            this.leitura = CompletableFuture.supplyAsync(() -> {
                try (InputStream de = Minecraft.getInstance().getResourceManager().open(onde)) {
                    return NativeImage.read(de);
                } catch (Exception e) {
                    throw new IllegalStateException("Foto da tela inicial: " + onde, e);
                }
            }, Util.backgroundExecutor());
        }

        private boolean pronta() {
            if (textura != null) return true;
            if (defeito || !leitura.isDone()) return false;
            try {
                textura = new DynamicTexture(leitura.join());
                textura.setFilter(true, false);
            } catch (RuntimeException e) {
                defeito = true;
                LogUtils.getLogger().warn("Tela inicial sem uma das fotos", e);
            }
            return textura != null;
        }

        private void largar() {
            if (textura != null) textura.close();
            else leitura.thenAccept(NativeImage::close);
        }
    }

    @Nullable
    private static Foto atual, proxima;
    private static long comeco = -1L;
    private static int ultima = -1;

    /** Desenha a tela toda. escuro: 0 a 1, para as telas com texto por cima. */
    public static void desenhar(GuiGraphics g, int largura, int altura, float escuro) {
        long agora = Util.getMillis();
        if (atual == null) {
            atual = new Foto(ultima < 0 ? 0 : ultima);
            comeco = -1L;
        }
        g.flush();
        g.fill(0, 0, largura, altura, 0xFF0B0A10);
        g.flush();
        if (atual.defeito) passar(agora);
        else if (atual.pronta()) {
            if (comeco < 0L) comeco = agora;
            if (proxima == null && agora - comeco > DURA / 2) proxima = new Foto((atual.cena + 1) % CENAS.length);
            long t = agora - comeco;
            foto(g, atual, t, largura, altura, Math.min(1.0F, t / 600.0F + (ultima < 0 ? 0.0F : 1.0F)));
            float troca = 0.0F;
            if (t >= DURA - TROCA && proxima != null) {
                if (proxima.defeito) passar(agora);
                else if (proxima.pronta()) {
                    troca = Mth.clamp((t - DURA + TROCA) / (float) TROCA, 0.0F, 1.0F);
                    foto(g, proxima, t - DURA + TROCA, largura, altura, troca * troca * (3.0F - 2.0F * troca));
                }
            }
            flocos(g, CENAS[atual.cena], agora, largura, altura, 1.0F - troca);
            if (troca > 0.0F) flocos(g, CENAS[proxima.cena], agora, largura, altura, troca);
            if (troca >= 1.0F) {
                ultima = proxima.cena;
                atual.largar();
                atual = proxima;
                proxima = null;
                comeco = agora - TROCA;      // a foto nova ja andou durante a troca
            }
        }
        // cantos e bordas mais escuros, para o letreiro e os textos de baixo
        int forte = (int) (Mth.clamp(escuro, 0.0F, 1.0F) * 255.0F);
        if (forte > 0) g.fill(0, 0, largura, altura, forte << 24 | 0x07060C);
        g.fillGradient(0, 0, largura, altura / 2, 0x90000000, 0x00000000);
        g.fillGradient(0, altura * 2 / 3, largura, altura, 0x00000000, 0xA0000000);
        g.flush();
    }

    private static void passar(long agora) {
        int quem = proxima != null && proxima.defeito ? proxima.cena : atual.cena;
        if (proxima != null && proxima.defeito) {
            proxima.largar();
            proxima = new Foto((quem + 1) % CENAS.length);
            return;
        }
        atual.largar();
        atual = proxima != null ? proxima : new Foto((quem + 1) % CENAS.length);
        proxima = null;
        comeco = agora;
    }

    private static void foto(GuiGraphics g, Foto f, long t, int largura, int altura, float alfa) {
        Minecraft mc = Minecraft.getInstance();
        float movimento = mc.options.panoramaSpeed().get().floatValue();      // quem desliga o movimento do fundo no jogo desliga aqui tambem
        NativeImage img = f.textura.getPixels();
        float u = t / (float) DURA * movimento, tela = largura / (float) altura, dela = img.getWidth() / (float) img.getHeight();
        float perto = 1.0F / (FOLGA + APROXIMA * u);
        float mu = perto * Math.min(1.0F, tela / dela) / 2.0F, mv = perto * Math.min(1.0F, dela / tela) / 2.0F;
        float mouseX = (float) (mc.mouseHandler.xpos() / Math.max(1, mc.getWindow().getScreenWidth())) - 0.5F;
        float mouseY = (float) (mc.mouseHandler.ypos() / Math.max(1, mc.getWindow().getScreenHeight())) - 0.5F;
        float cu = 0.5F + CENAS[f.cena].direcao() * DESLIZA * (u - 0.5F) + Mth.clamp(mouseX, -0.5F, 0.5F) * 0.012F * movimento;
        float cv = 0.5F + Mth.clamp(mouseY, -0.5F, 0.5F) * 0.012F * movimento;
        cu = Mth.clamp(cu, mu, 1.0F - mu);
        cv = Mth.clamp(cv, mv, 1.0F - mv);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, f.textura.getId());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alfa);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        b.vertex(m, 0.0F, altura, 0.0F).uv(cu - mu, cv + mv).endVertex();
        b.vertex(m, largura, altura, 0.0F).uv(cu + mu, cv + mv).endVertex();
        b.vertex(m, largura, 0.0F, 0.0F).uv(cu + mu, cv - mv).endVertex();
        b.vertex(m, 0.0F, 0.0F, 0.0F).uv(cu - mu, cv - mv).endVertex();
        BufferUploader.drawWithShader(b.end());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableDepthTest();
    }

    /** Fagulhas que sobem ou neve que cai: quadradinhos, cada um no seu passo, sem guardar nada. */
    private static void flocos(GuiGraphics g, Cena c, long agora, int largura, int altura, float forca) {
        float movimento = Minecraft.getInstance().options.panoramaSpeed().get().floatValue();
        if (movimento <= 0.0F || forca <= 0.02F) return;
        double s = agora / 1000.0D * movimento;
        for (int i = 0; i < FLOCOS; i++) {
            double a = frac(i * 0.61803D), b = frac(i * 0.75487D + 0.3D), passo = 0.025D + 0.045D * frac(i * 0.38196D);
            double y = frac(b + s * passo), x = a + Math.sin(s * (0.35D + b * 0.5D) + i) * 0.018D;
            if (c.sobe()) y = 1.0D - y;
            double some = Math.min(1.0D, Math.min(y, 1.0D - y) * 6.0D) * (0.55D + 0.45D * Math.sin(s * (1.5D + a * 2.0D) + i * 2.0D));
            int alfa = (int) (some * forca * 190.0D), px = (int) (x * largura), py = (int) (y * altura), lado = i % 5 == 0 ? 2 : 1;
            if (alfa > 8) g.fill(px, py, px + lado, py + lado, alfa << 24 | c.cor());
        }
        g.flush();
    }

    private static double frac(double v) {
        return v - Math.floor(v);
    }

    /** Dentro do mundo nada disto ocupa memoria. */
    static void largar() {
        if (atual != null) {
            ultima = atual.cena;
            atual.largar();
        }
        if (proxima != null) proxima.largar();
        atual = proxima = null;
    }

    private FundoInicio() {}
}
