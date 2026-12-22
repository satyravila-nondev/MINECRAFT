package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.boss.Mirana;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;

/** A Mirana sentada no felino. Os dois sao um mob so: aqui o felino e desenhado embaixo e ela, na altura da sela. */
public class MiranaRenderer extends RaceRenderer<Mirana> {

    /** Quanto ela sobe para sentar na sela, em blocos (modelos em tools/arte/bosses.py). */
    private static final double SELA = 1.02D;

    private static final float FELINO = 1.35F;

    private final CreatureRenderer<Mirana> felino;

    public MiranaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, "mirana", 1, 1.15F);
        this.shadowRadius = 1.0F;
        this.felino = new CreatureRenderer<>(contexto, "felino", 1, FELINO, 0.0F) {
            @Override
            protected boolean shouldShowName(Mirana m) {
                return false;      // o nome ja aparece uma vez, em cima dela
            }
        };
    }

    @Override
    public void render(Mirana m, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float corpo = Mth.rotLerp(parcial, m.yBodyRotO, m.yBodyRot);
        float salto = m.movimento().faseEspecial(m.tickCount + parcial, Golpe.DURACAO_ESPECIAL);
        float inclina = inclinacao(salto);
        pose.pushPose();
        if (inclina != 0.0F) {      // no salto, os dois inclinam juntos
            pose.mulPose(Axis.YP.rotationDegrees(-corpo));
            pose.mulPose(Axis.XP.rotation(inclina));
            pose.mulPose(Axis.YP.rotationDegrees(corpo));
        }
        felino.render(m, giro, parcial, pose, buffer, luz);
        pose.translate(0.0D, SELA - CreatureModel.abaixar(salto) * CreatureModel.ABAIXA * FELINO / 16.0F, 0.0D);
        super.render(m, giro, parcial, pose, buffer, luz);
        pose.popPose();
    }

    /** Focinho para cima ao subir e para baixo ao cair. */
    private static float inclinacao(float fase) {
        if (fase < 0.25F) return 0.0F;
        float t = (fase - 0.25F) / 0.75F;
        return -0.38F * Mth.sin(t * Mth.TWO_PI) * (1.0F - t * 0.4F);
    }
}
