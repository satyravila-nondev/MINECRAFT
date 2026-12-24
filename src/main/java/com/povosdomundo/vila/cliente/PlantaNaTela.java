package com.povosdomundo.vila.cliente;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.povosdomundo.vila.Construcao;
import com.povosdomundo.vila.Planta;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.RenderShape;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Desenha uma construcao inteira: girando dentro da tela, ou como sombra no mundo. */
public final class PlantaNaTela {

    private static final Map<Planta, List<Planta.Bloco>> A_VISTA = new HashMap<>();

    /** So o que aparece de fora ou por uma abertura; o miolo tapado por todos os lados nao precisa ser desenhado. */
    private static List<Planta.Bloco> aVista(Planta p) {
        return A_VISTA.computeIfAbsent(p, q -> {
            Set<BlockPos> tapa = new HashSet<>();
            for (Planta.Bloco b : q.blocos) if (b.estado().isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) tapa.add(new BlockPos(b.x(), b.y(), b.z()));
            return q.blocos.stream().filter(b -> {
                BlockPos aqui = new BlockPos(b.x(), b.y(), b.z());
                for (Direction d : Direction.values()) if (!tapa.contains(aqui.relative(d))) return true;
                return false;
            }).toList();
        });
    }

    /** A janela esta nas unidades ja escaladas da tela, como em CriaturaNaTela. */
    public static void desenhar(GuiGraphics g, Construcao c, int x0, int y0, int x1, int y1, float escala, float angulo) {
        Planta p = Planta.de(c, 0);
        float diagonal = (float) Math.hypot(p.largura, p.fundo), alto = p.altura + 1 + diagonal * 0.42F;
        float k = Math.min((x1 - x0) / diagonal, (y1 - y0) / alto) * 0.96F;
        g.enableScissor(Math.round(x0 * escala), Math.round(y0 * escala), Math.round(x1 * escala), Math.round(y1 * escala));
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate((x0 + x1) / 2.0F, (y0 + y1) / 2.0F, 200.0F);
        pose.mulPoseMatrix(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
        pose.scale(k, k, k);
        pose.mulPose(Axis.XP.rotationDegrees(25.0F));
        pose.mulPose(Axis.YP.rotationDegrees(angulo));
        pose.translate(-p.largura / 2.0F, -(p.altura + 1) / 2.0F, -p.fundo / 2.0F);
        Lighting.setupFor3DItems();
        BlockRenderDispatcher blocos = Minecraft.getInstance().getBlockRenderer();
        for (Planta.Bloco b : aVista(p)) {
            pose.pushPose();
            pose.translate(b.x(), b.y(), b.z());
            blocos.renderSingleBlock(b.estado(), pose, g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        g.flush();
        pose.popPose();
        g.disableScissor();
    }

    /** A sombra no mundo, com a camera ja descontada. cor: 0xRRGGBB que tinge os blocos. */
    static void sombra(PoseStack pose, MultiBufferSource.BufferSource buffers, Planta p, BlockPos canto, int cor, float alfa) {
        Tinta tinta = new Tinta(buffers.getBuffer(Sheets.translucentCullBlockSheet()), (cor >> 16 & 255) / 255.0F, (cor >> 8 & 255) / 255.0F, (cor & 255) / 255.0F, alfa);
        MultiBufferSource todos = tipo -> tinta;
        BlockRenderDispatcher blocos = Minecraft.getInstance().getBlockRenderer();
        for (Planta.Bloco b : aVista(p)) {
            if (b.terra() || b.estado().getRenderShape() != RenderShape.MODEL) continue;
            pose.pushPose();
            pose.translate(canto.getX() + b.x(), canto.getY() + b.y(), canto.getZ() + b.z());
            blocos.renderSingleBlock(b.estado(), pose, todos, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        buffers.endBatch(Sheets.translucentCullBlockSheet());
    }

    /** Repassa os vertices mudando a cor e a transparencia. */
    private record Tinta(VertexConsumer saida, float r, float g, float b, float a) implements VertexConsumer {
        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            saida.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int cr, int cg, int cb, int ca) {
            saida.color((int) (cr * r), (int) (cg * g), (int) (cb * b), (int) (ca * a));
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            saida.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            saida.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            saida.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            saida.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            saida.endVertex();
        }

        @Override
        public void defaultColor(int cr, int cg, int cb, int ca) {
            saida.defaultColor(cr, cg, cb, ca);
        }

        @Override
        public void unsetDefaultColor() {
            saida.unsetDefaultColor();
        }
    }

    private PlantaNaTela() {}
}
