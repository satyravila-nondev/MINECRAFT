package com.povosdomundo.alfa.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.alfa.Alfas;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Olhos em brasa e cicatrizes acesas, so nos Alfas. A textura (id_alfa.png) sai de tools/arte/alfas.py. */
public class OlhosAlfa<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private final RenderType luz;
    private final boolean sempre;

    private OlhosAlfa(RenderLayerParent<T, M> pai, ResourceLocation textura, boolean sempre) {
        super(pai);
        this.sempre = sempre;
        this.luz = RenderType.eyes(textura);
    }

    /** Nulo para as criaturas que nunca sao Alfas. */
    public static <T extends Mob, M extends EntityModel<T>> OlhosAlfa<T, M> de(RenderLayerParent<T, M> pai, EntityRendererProvider.Context c, String id) {
        ResourceLocation t = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_alfa.png");
        return c.getResourceManager().getResource(t).isPresent() ? new OlhosAlfa<>(pai, t, false) : null;
    }

    /** Para quem tem partes acesas o tempo todo (id_luz.png), como a lava do Guardiao. */
    public static <T extends Mob, M extends EntityModel<T>> OlhosAlfa<T, M> sempre(RenderLayerParent<T, M> pai, EntityRendererProvider.Context c, String id) {
        ResourceLocation t = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_luz.png");
        return c.getResourceManager().getResource(t).isPresent() ? new OlhosAlfa<>(pai, t, true) : null;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource desenho, int claridade, T e, float passo, float forca, float parcial, float idade, float giro, float inclina) {
        if (!sempre && !Alfas.alfa(e) || e.isInvisible()) return;
        getParentModel().renderToBuffer(pose, desenho.getBuffer(luz), 0xF000F0, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
    }
}
