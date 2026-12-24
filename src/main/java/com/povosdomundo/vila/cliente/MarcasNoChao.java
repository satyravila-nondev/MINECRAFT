package com.povosdomundo.vila.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.povosdomundo.vila.Planta;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** O que vai em volta da sombra: azul onde falta chao, vermelho no que sobra, o contorno do terreno e a seta que entra pela porta. */
final class MarcasNoChao {

    /** Com a camera ja descontada. */
    static void desenhar(PoseStack pose, MultiBufferSource.BufferSource buffers, Planta p, BlockPos canto, List<BlockPos> tapar, List<BlockPos> tirar) {
        VertexConsumer cheio = buffers.getBuffer(RenderType.debugFilledBox());
        for (BlockPos b : tapar) caixa(pose, cheio, new AABB(b).deflate(0.04D), 0.25F, 0.6F, 1.0F, 0.4F);
        for (BlockPos b : tirar) caixa(pose, cheio, new AABB(b).inflate(0.006D), 1.0F, 0.3F, 0.2F, 0.4F);
        seta(pose, cheio, p, canto);
        buffers.endBatch(RenderType.debugFilledBox());

        VertexConsumer linha = buffers.getBuffer(RenderType.lines());
        for (BlockPos b : tapar) LevelRenderer.renderLineBox(pose, linha, new AABB(b).deflate(0.04D), 0.4F, 0.75F, 1.0F, 1.0F);
        for (BlockPos b : tirar) LevelRenderer.renderLineBox(pose, linha, new AABB(b).inflate(0.006D), 1.0F, 0.4F, 0.3F, 1.0F);
        BoundingBox c = p.caixa(canto);
        LevelRenderer.renderLineBox(pose, linha, new AABB(c.minX(), c.minY() + 1.0D, c.minZ(), c.maxX() + 1.0D, c.minY() + 1.05D, c.maxZ() + 1.0D), 1.0F, 0.85F, 0.4F, 1.0F);
        buffers.endBatch(RenderType.lines());
    }

    /** Deitada no chao, do lado de fora, apontando para dentro. */
    private static void seta(PoseStack pose, VertexConsumer v, Planta p, BlockPos canto) {
        Direction fora = p.frente;
        double x = canto.getX() + (fora == Direction.EAST ? p.largura : fora == Direction.WEST ? 0.0D : p.portaX + 0.5D);
        double z = canto.getZ() + (fora == Direction.SOUTH ? p.fundo : fora == Direction.NORTH ? 0.0D : p.portaZ + 0.5D);
        double y = canto.getY() + 1.06D;
        for (int i = 0; i < 6; i++) faixa(pose, v, x, y, z, fora, 0.3D + i * 0.2D, 0.2D, 0.12D + i * 0.2D);
        faixa(pose, v, x, y, z, fora, 1.5D, 1.6D, 0.35D);
    }

    /** Uma tira atravessada, a esta distancia da beirada. */
    private static void faixa(PoseStack pose, VertexConsumer v, double x, double y, double z, Direction fora, double longe, double fundura, double meia) {
        int dx = fora.getStepX(), dz = fora.getStepZ();
        double ax = x + dx * longe, az = z + dz * longe, bx = ax + dx * fundura, bz = az + dz * fundura;
        double lx = Math.abs(dz) * meia, lz = Math.abs(dx) * meia;
        caixa(pose, v, new AABB(Math.min(ax, bx) - lx, y, Math.min(az, bz) - lz, Math.max(ax, bx) + lx, y + 0.08D, Math.max(az, bz) + lz), 1.0F, 0.8F, 0.2F, 0.9F);
    }

    private static void caixa(PoseStack pose, VertexConsumer v, AABB c, float r, float g, float b, float a) {
        LevelRenderer.addChainedFilledBoxVertices(pose, v, c.minX, c.minY, c.minZ, c.maxX, c.maxY, c.maxZ, r, g, b, a);
    }

    private MarcasNoChao() {}
}
