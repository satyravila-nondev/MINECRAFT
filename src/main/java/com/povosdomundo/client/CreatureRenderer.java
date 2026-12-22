package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderiza criaturas nao humanoides com variacoes de cor: nas montarias, a cor de nascenca; nas outras, pelo UUID. */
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
        if (entity instanceof Montaria m) return textures[Math.min(m.cor(), textures.length - 1)];
        return textures[Math.floorMod(entity.getUUID().hashCode(), textures.length)];
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float k = entity.isBaby() ? scale * 0.55F : scale;
        poseStack.scale(k, k, k);
    }
}
