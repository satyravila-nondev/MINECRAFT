package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.entity.boss.Lich;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** O Lich nao anda: flutua, subindo e descendo devagar. */
public class LichRenderer extends RaceRenderer<Lich> {

    public LichRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, "lich", 1, 1.55F);
    }

    @Override
    public void render(Lich lich, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        if (!lich.isDeadOrDying()) pose.translate(0.0F, 0.22F + Mth.sin((lich.tickCount + parcial) * 0.07F) * 0.12F, 0.0F);
        super.render(lich, giro, parcial, pose, buffer, luz);
        pose.popPose();
    }
}
