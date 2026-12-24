package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderiza criaturas nao humanoides com variacoes de cor: nas montarias, a cor de nascenca; nas outras, pelo UUID. */
public class CreatureRenderer<T extends Mob> extends MobRenderer<T, CreatureModel<T>> {

    private final ResourceLocation[] textures;
    private final RenderType[] brilhos;
    private final float scale, sombra;
    private final boolean vidro;

    public CreatureRenderer(EntityRendererProvider.Context context, String id, int variants, float scale, float shadow) {
        super(context, new CreatureModel<>(id, context.bakeLayer(GeneratedModels.layer(id)), GeneratedModels.anim(id)), shadow);
        this.textures = new ResourceLocation[variants];
        for (int v = 0; v < variants; v++) {
            textures[v] = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_" + v + ".png");
        }
        this.scale = scale;
        this.sombra = shadow;
        this.vidro = "viuva".equals(id) || "agua_viva".equals(id);
        boolean brilha = false;
        this.brilhos = new RenderType[variants];
        for (int v = 0; v < variants; v++) {
            ResourceLocation luz = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_" + v + "_brilho.png");
            if (context.getResourceManager().getResource(luz).isEmpty()) continue;
            brilhos[v] = RenderType.eyes(luz);
            brilha = true;
        }
        if (brilha) this.addLayer(new Brilho());
        var olhos = com.povosdomundo.alfa.cliente.OlhosAlfa.de(this, context, id);
        if (olhos != null) this.addLayer(olhos);
    }

    private int cor(T entity) {
        if (entity instanceof com.povosdomundo.devorador.Devorador d) return d.pele();
        if (entity instanceof com.povosdomundo.bicho.Enfeite f) return f.cor();
        return entity instanceof Montaria m ? Math.min(m.cor(), textures.length - 1) : Math.floorMod(entity.getUUID().hashCode(), textures.length);
    }

    /** Olhos, brasas e pintas que continuam acesos no escuro. */
    private class Brilho extends RenderLayer<T, CreatureModel<T>> {
        Brilho() {
            super(CreatureRenderer.this);
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffer, int luz, T entity, float passo, float forca, float parcial, float idade, float giro, float inclina) {
            RenderType tipo = brilhos[cor(entity)];
            if (tipo != null && !entity.isInvisible()) {
                getParentModel().renderToBuffer(pose, buffer.getBuffer(tipo), 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        }
    }

    /** A Viuva e de vidro e a agua-viva, de gelatina: da para ver o que ela tem dentro. */
    @Override
    protected RenderType getRenderType(T entity, boolean visivel, boolean fantasma, boolean contorno) {
        return vidro && visivel ? RenderType.entityTranslucent(getTextureLocation(entity)) : super.getRenderType(entity, visivel, fantasma, contorno);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textures[cor(entity)];
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float alfa = com.povosdomundo.alfa.Alfas.tamanho(entity) * (entity instanceof com.povosdomundo.fera.Auroque a ? a.porte() : entity instanceof com.povosdomundo.devorador.Devorador d ? d.tamanho() : 1.0F), k = (entity.isBaby() ? scale * 0.55F : scale) * alfa;
        this.shadowRadius = sombra * alfa;
        poseStack.scale(k, k, k);
    }
}
