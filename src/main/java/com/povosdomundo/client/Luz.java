package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

/** Formas de luz sem textura: circulos no chao, feixes, bolas e ondas. Usadas pelas magias do Invocador. */
final class Luz {

    private static final int LADOS = 28;

    /** Tinta: cobre o que esta atras, boa para avisos no chao, mesmo de dia. */
    static VertexConsumer tinta(MultiBufferSource b) {
        return b.getBuffer(Tipos.TINTA);
    }

    /** Brilho: soma luz ao que esta atras. */
    static VertexConsumer brilho(MultiBufferSource b) {
        return b.getBuffer(Tipos.BRILHO);
    }

    /** Como os do jogo, mas sem marcar a profundidade: a luz nunca esconde o que esta dentro ou atras dela. */
    private static final class Tipos extends RenderType {
        private static final RenderType TINTA = tipo("tinta", TRANSLUCENT_TRANSPARENCY, NO_CULL), BRILHO = tipo("brilho", LIGHTNING_TRANSPARENCY, CULL);

        private static RenderType tipo(String nome, TransparencyStateShard mistura, CullStateShard lados) {
            return create("povosdomundo_" + nome, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 1536, false, true,
                    CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(mistura).setCullState(lados)
                            .setWriteMaskState(COLOR_WRITE).createCompositeState(false));
        }

        private Tipos() {
            super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
        }
    }

    static void ponto(VertexConsumer v, Matrix4f m, double x, double y, double z, int cor, float alfa) {
        v.vertex(m, (float) x, (float) y, (float) z).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, Mth.clamp((int) (alfa * 255.0F), 0, 255)).endVertex();
    }

    /** Anel ou cone entre dois circulos. Dois raios na mesma altura: disco no chao. Desenha os dois lados. */
    static void anel(VertexConsumer v, PoseStack p, double r0, double y0, int cor0, float a0, double r1, double y1, int cor1, float a1) {
        Matrix4f m = p.last().pose();
        for (int i = 0; i < LADOS; i++) {
            double a = Math.PI * 2.0D * i / LADOS, b = Math.PI * 2.0D * (i + 1) / LADOS;
            double ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b);
            ponto(v, m, ca * r0, y0, sa * r0, cor0, a0); ponto(v, m, cb * r0, y0, sb * r0, cor0, a0);
            ponto(v, m, cb * r1, y1, sb * r1, cor1, a1); ponto(v, m, ca * r1, y1, sa * r1, cor1, a1);
            ponto(v, m, ca * r1, y1, sa * r1, cor1, a1); ponto(v, m, cb * r1, y1, sb * r1, cor1, a1);
            ponto(v, m, cb * r0, y0, sb * r0, cor0, a0); ponto(v, m, ca * r0, y0, sa * r0, cor0, a0);
        }
    }

    /** Circulo de aviso no chao: borda acesa e um miolo que enche ate a hora do golpe. */
    static void aviso(MultiBufferSource b, PoseStack p, double raio, int cor, float quanto) {
        VertexConsumer v = tinta(b);
        anel(v, p, 0.0D, 0.04D, cor, 0.40F, raio * Mth.clamp(quanto, 0.0F, 1.0F), 0.04D, cor, 0.40F);
        anel(v, p, 0.0D, 0.03D, cor, 0.14F, raio, 0.03D, cor, 0.14F);
        anel(v, p, raio - 0.16D, 0.06D, 0xFFFFFF, 0.90F, raio, 0.06D, cor, 0.95F);
    }

    /** Bola de luz feita de aneis. */
    static void bola(VertexConsumer v, PoseStack p, double raio, int cor, float alfa) {
        int faixas = 8;
        for (int i = 0; i < faixas; i++) {
            double a = Math.PI * i / faixas - Math.PI / 2.0D, b = Math.PI * (i + 1) / faixas - Math.PI / 2.0D;
            anel(v, p, Math.cos(a) * raio, Math.sin(a) * raio, cor, alfa, Math.cos(b) * raio, Math.sin(b) * raio, cor, alfa);
        }
    }

    /** Brilho em volta de algo: cascas uma dentro da outra, fortes no meio e quase nada na borda. */
    static void halo(MultiBufferSource b, PoseStack p, double raio, int cor, float alfa) {
        VertexConsumer v = tinta(b);
        for (int i = 1; i <= 5; i++) bola(v, p, raio * i / 5.0D, cor, alfa * (0.45F - 0.07F * i));
    }

    private Luz() {}
}
