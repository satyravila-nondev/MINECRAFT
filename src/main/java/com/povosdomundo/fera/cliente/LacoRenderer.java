package com.povosdomundo.fera.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.fera.Feras;
import com.povosdomundo.fera.LacoBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A isca deitada no meio do laco. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LacoRenderer implements BlockEntityRenderer<LacoBlock.Laco> {

    @SubscribeEvent
    public static void aoRegistrar(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(Feras.TIPO_LACO.get(), c -> new LacoRenderer());
    }

    @Override
    public void render(LacoBlock.Laco l, float parcial, PoseStack pose, MultiBufferSource buffer, int luz, int tinta) {
        if (l.isca().isEmpty()) return;
        pose.pushPose();
        pose.translate(0.5F, 0.05F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(90.0F));
        pose.mulPose(Axis.ZP.rotationDegrees(35.0F));
        pose.scale(0.5F, 0.5F, 0.5F);
        Minecraft.getInstance().getItemRenderer().renderStatic(l.isca(), ItemDisplayContext.FIXED, luz, tinta, pose, buffer, l.getLevel(), 0);
        pose.popPose();
    }
}
