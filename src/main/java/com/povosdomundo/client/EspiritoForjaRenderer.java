package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.BlazeRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.monster.Blaze;

/** O blaze do jogo, menor. */
public class EspiritoForjaRenderer extends BlazeRenderer {

    public EspiritoForjaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.shadowRadius = 0.35F;
    }

    @Override
    protected void scale(Blaze espirito, PoseStack pose, float parcial) {
        pose.scale(0.75F, 0.75F, 0.75F);
    }
}
