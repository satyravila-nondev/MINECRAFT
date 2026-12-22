package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.RaceVillager;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

/** Renderiza os moradores com escala propria e 3 variacoes (roupa e acessorio) escolhidas pelo UUID. */
public class RaceRenderer extends MobRenderer<RaceVillager, RaceModel> {

    public static final int VARIANTS = 3;

    private final ResourceLocation[] textures = new ResourceLocation[VARIANTS];
    private final float scale;

    public RaceRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer, String[][] variants,
                        String name, float scale) {
        super(context, new RaceModel(context.bakeLayer(layer), variants), 0.4F * scale);
        for (int v = 0; v < VARIANTS; v++) {
            textures[v] = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + name + "_" + v + ".png");
        }
        this.scale = scale;
    }

    private static int variantOf(RaceVillager entity) {
        return Math.floorMod(entity.getUUID().hashCode(), VARIANTS);
    }

    @Override
    public void render(RaceVillager entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        this.model.setVariant(variantOf(entity));
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(RaceVillager entity) {
        return textures[variantOf(entity)];
    }

    @Override
    protected void scale(RaceVillager entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(scale, scale, scale);
    }

    public static void registerAll(EntityRenderersEvent.RegisterRenderers event) {
        // escalas iguais as das fichas em tools/arte/mobs.py
        event.registerEntityRenderer(ModEntities.GOBLIN.get(),
                ctx -> new RaceRenderer(ctx, GeneratedModels.GOBLIN, GeneratedModels.GOBLIN_VARIANTS, "goblin", 0.78F));
        event.registerEntityRenderer(ModEntities.KOBOLD.get(),
                ctx -> new RaceRenderer(ctx, GeneratedModels.KOBOLD, GeneratedModels.KOBOLD_VARIANTS, "kobold", 0.8F));
        event.registerEntityRenderer(ModEntities.LIZARDFOLK.get(),
                ctx -> new RaceRenderer(ctx, GeneratedModels.LIZARDFOLK, GeneratedModels.LIZARDFOLK_VARIANTS, "lizardfolk", 0.95F));
        event.registerEntityRenderer(ModEntities.ANAO.get(),
                ctx -> new RaceRenderer(ctx, GeneratedModels.ANAO, GeneratedModels.ANAO_VARIANTS, "anao", 0.88F));
        event.registerEntityRenderer(ModEntities.ELFO.get(),
                ctx -> new RaceRenderer(ctx, GeneratedModels.ELFO, GeneratedModels.ELFO_VARIANTS, "elfo", 0.95F));
    }
}
