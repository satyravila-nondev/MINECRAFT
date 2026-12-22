package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderiza criaturas nao humanoides com 2 variacoes de cor escolhidas pelo UUID. */
public class CreatureRenderer<T extends Mob> extends MobRenderer<T, CreatureModel<T>> {

    private final ResourceLocation[] textures;
    private final float scale;

    public CreatureRenderer(EntityRendererProvider.Context context, String id, int variants, float scale, float shadow) {
        super(context, new CreatureModel<>(id, context.bakeLayer(GeneratedModels.layer(id)), GeneratedModels.anim(id)), shadow);
        this.textures = new ResourceLocation[variants];
        for (int v = 0; v < variants; v++) {
            textures[v] = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_" + v + ".png");
        }
        this.scale = scale;
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textures[Math.floorMod(entity.getUUID().hashCode(), textures.length)];
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(scale, scale, scale);
    }
}
