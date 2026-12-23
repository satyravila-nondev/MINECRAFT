package com.povosdomundo.rival.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.rival.Cicatriz;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** As cicatrizes do rival, uma camada um fio acima da pele (senao ela some de longe) para cada tipo de golpe que quase o matou. */
public class MarcasLayer<T extends Mob, M extends EntityModel<T>> extends RenderLayer<T, M> {

    private static final RenderType[] PELES = new RenderType[Cicatriz.values().length];

    static {
        for (Cicatriz c : Cicatriz.values()) PELES[c.ordinal()] = RenderType.entityCutoutNoCullZOffset(new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/cicatriz_" + c.id() + ".png"));
    }

    public MarcasLayer(RenderLayerParent<T, M> pai) {
        super(pai);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource desenho, int luz, T e, float passo, float forca, float parcial, float idade, float giro, float inclina) {
        if (!(e instanceof RaceWarrior w) || w.marcas() == 0 || e.isInvisible()) return;
        for (Cicatriz c : Cicatriz.values()) {
            if ((w.marcas() & c.bit()) != 0) getParentModel().renderToBuffer(pose, desenho.getBuffer(PELES[c.ordinal()]), luz, LivingEntityRenderer.getOverlayCoords(e, 0.0F), 1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
