package com.povosdomundo.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import org.joml.Matrix4f;

/** Contorno de bloco que aparece por cima de tudo, mesmo com pedra na frente. */
public final class LuzAtraves extends RenderType {

    private static final RenderType TIPO = create("povosdomundo_atraves", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL)
                    .setDepthTestState(NO_DEPTH_TEST).setWriteMaskState(COLOR_WRITE).createCompositeState(false));
    private static final float MEIA = 0.025F;

    public static VertexConsumer buffer(MultiBufferSource b) {
        return b.getBuffer(TIPO);
    }

    public static void fechar(MultiBufferSource.BufferSource b) {
        RenderSystem.disableDepthTest();      // o estado NO_DEPTH_TEST do jogo so deixa como esta, nao desliga
        b.endBatch(TIPO);
        RenderSystem.enableDepthTest();
    }

    /** As doze arestas, cada uma com duas fitas em cruz, e um leve brilho nas faces. */
    public static void arestas(VertexConsumer v, Matrix4f m, BlockPos p, int cor, float alfa) {
        for (int eixo = 0; eixo < 3; eixo++) {
            for (int i = 0; i < 4; i++) {
                float a = i & 1, b = i >> 1;
                fita(v, m, p, eixo, a - MEIA, b, a + MEIA, b, cor, alfa);
                fita(v, m, p, eixo, a, b - MEIA, a, b + MEIA, cor, alfa);
            }
            for (int lado = 0; lado < 2; lado++) fita(v, m, p, eixo, 0.0F, lado, 1.0F, lado, cor, alfa * 0.12F);
        }
    }

    /** Um retangulo que anda de 0 a 1 ao longo do eixo, entre dois pontos dos outros dois. */
    private static void fita(VertexConsumer v, Matrix4f m, BlockPos p, int eixo, float a0, float b0, float a1, float b1, int cor, float alfa) {
        ponto(v, m, p, eixo, 0.0F, a0, b0, cor, alfa);
        ponto(v, m, p, eixo, 1.0F, a0, b0, cor, alfa);
        ponto(v, m, p, eixo, 1.0F, a1, b1, cor, alfa);
        ponto(v, m, p, eixo, 0.0F, a1, b1, cor, alfa);
    }

    private static void ponto(VertexConsumer v, Matrix4f m, BlockPos p, int eixo, float e, float a, float b, int cor, float alfa) {
        float x = eixo == 0 ? e : eixo == 1 ? b : a, y = eixo == 0 ? a : eixo == 1 ? e : b, z = eixo == 0 ? b : eixo == 1 ? a : e;
        v.vertex(m, p.getX() + x, p.getY() + y, p.getZ() + z).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, (int) (alfa * 255.0F)).endVertex();
    }

    private LuzAtraves() {
        super("", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 0, false, false, () -> { }, () -> { });
    }
}
