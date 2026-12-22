package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.boss.FlechaLunar;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;

/** Flecha de luz: brilha no escuro, e a da Mirana e bem maior, para dar para ver chegando. */
public class FlechaLunarRenderer extends ArrowRenderer<FlechaLunar> {

    private static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/flecha_lunar.png");

    public FlechaLunarRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(FlechaLunar flecha, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        if (flecha.grande()) pose.scale(2.4F, 2.4F, 2.4F);
        super.render(flecha, giro, parcial, pose, buffer, luz);
        pose.popPose();
    }

    @Override
    protected int getBlockLightLevel(FlechaLunar flecha, BlockPos onde) {
        return 15;
    }

    @Override
    public ResourceLocation getTextureLocation(FlechaLunar flecha) {
        return TEXTURA;
    }
}
