package com.povosdomundo.ferramentas.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.ferramentas.Boleadeira;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

/** Deitada e girando, como as de verdade. */
public class BoleadeiraRenderer extends EntityRenderer<Boleadeira> {

    public BoleadeiraRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(Boleadeira b, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        pose.translate(0.0F, 0.12F, 0.0F);
        pose.mulPose(Axis.YP.rotationDegrees((b.tickCount + parcial) * 38.0F));
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.scale(1.1F, 1.1F, 1.1F);
        Minecraft.getInstance().getItemRenderer().renderStatic(b.getItem(), ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, pose, buffer, b.level(), b.getId());
        pose.popPose();
        super.render(b, giro, parcial, pose, buffer, luz);
    }

    @Override
    public ResourceLocation getTextureLocation(Boleadeira b) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
