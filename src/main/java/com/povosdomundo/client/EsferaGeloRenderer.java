package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.entity.boss.EsferaGelo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/** Miolo de gelo azul girando dentro de cascas de gelo claro: de qualquer lado parece uma bola de cristal quebrado. */
public class EsferaGeloRenderer extends EntityRenderer<EsferaGelo> {

    public EsferaGeloRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.shadowRadius = 0.4F;
    }

    @Override
    public void render(EsferaGelo esfera, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float idade = esfera.tickCount + parcial, t = esfera.grande() ? 1.0F : 0.42F;
        pose.pushPose();
        pose.translate(0.0F, esfera.getBbHeight() * 0.5F, 0.0F);
        pose.scale(t, t, t);
        cubo(Blocks.BLUE_ICE.defaultBlockState(), 0.62F, idade * 9.0F, 20.0F, pose, buffer);
        cubo(Blocks.PACKED_ICE.defaultBlockState(), 0.62F, -idade * 7.0F, 65.0F, pose, buffer);
        cubo(Blocks.ICE.defaultBlockState(), 0.92F, idade * 5.0F, 45.0F, pose, buffer);
        cubo(Blocks.ICE.defaultBlockState(), 0.92F, -idade * 4.0F, 0.0F, pose, buffer);
        pose.popPose();
        super.render(esfera, giro, parcial, pose, buffer, luz);
    }

    private static void cubo(BlockState bloco, float tamanho, float giro, float inclina, PoseStack pose, MultiBufferSource buffer) {
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(giro));
        pose.mulPose(Axis.XP.rotationDegrees(inclina + giro * 0.5F));
        pose.scale(tamanho, tamanho, tamanho);
        pose.translate(-0.5F, -0.5F, -0.5F);
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(bloco, pose, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EsferaGelo esfera) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
