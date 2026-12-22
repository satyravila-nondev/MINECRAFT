package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.entity.boss.LoneDruid;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** O druida e, depois da metade da vida, o urso em que ele se transforma (o mesmo modelo do companheiro, maior). */
public class LoneDruidRenderer extends RaceRenderer<LoneDruid> {

    private final CreatureRenderer<LoneDruid> urso;

    public LoneDruidRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, "lone_druid", 1, 1.35F);
        this.urso = new CreatureRenderer<>(contexto, "urso_espiritual", 1, 1.75F, 0.0F);
    }

    @Override
    public void render(LoneDruid d, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        this.shadowRadius = d.virouUrso() ? 1.3F : 0.6F;
        if (d.virouUrso()) urso.render(d, giro, parcial, pose, buffer, luz);
        else super.render(d, giro, parcial, pose, buffer, luz);
    }
}
