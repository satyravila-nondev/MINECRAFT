package com.povosdomundo.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo humanoide com proporcoes proprias por raca.
 * - Restaura os pivos de cada raca depois da animacao padrao (goblin curvado, anao largo...).
 * - Cubos "v{n}_" so aparecem na variacao n.
 * - Anima cauda (balanca), orelhas (mexem) e capa/cabelo (esvoacam ao andar).
 * - Pose agressiva: bracos sobem quando o mob esta em combate.
 */
public class RaceModel<T extends Mob> extends HumanoidModel<T> {

    private final ModelPart[] parts;
    private final float[][] pivots;
    private final List<ModelPart> variantParts = new ArrayList<>();
    private final List<Integer> variantIds = new ArrayList<>();
    private final List<Anim> anims = new ArrayList<>();

    private record Anim(ModelPart part, String kind, float side, float x, float y, float z) {}

    public RaceModel(ModelPart root, String[][] variants, String[][] animated) {
        super(root);
        this.parts = new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg};
        this.pivots = new float[parts.length][];
        for (int i = 0; i < parts.length; i++) {
            pivots[i] = new float[]{parts[i].x, parts[i].y, parts[i].z};
        }
        for (String[] v : variants) {
            variantParts.add(root.getChild(v[0]).getChild(v[1]));
            variantIds.add(Integer.parseInt(v[2]));
        }
        for (String[] a : animated) {
            ModelPart p = root.getChild(a[0]).getChild(a[1]);
            anims.add(new Anim(p, a[2], Float.parseFloat(a[3]), p.xRot, p.yRot, p.zRot));
        }
    }

    public void setVariant(int variant) {
        for (int i = 0; i < variantParts.size(); i++) {
            variantParts.get(i).visible = variantIds.get(i) == variant;
        }
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        for (int i = 0; i < parts.length; i++) {
            parts[i].x = pivots[i][0];
            parts[i].y = pivots[i][1];
            parts[i].z = pivots[i][2];
        }
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float step = limbSwing * 0.6662F;
        for (Anim a : anims) {
            switch (a.kind) {
                case "tail" -> {
                    a.part.yRot = a.y + Mth.sin(ageInTicks * 0.08F) * 0.12F + Mth.sin(step) * walk * 0.45F;
                    a.part.xRot = a.x + Mth.sin(ageInTicks * 0.05F) * 0.04F;
                }
                case "ear" -> a.part.zRot = a.z + a.side * (Mth.sin(ageInTicks * 0.09F) * 0.05F
                        + Math.abs(Mth.sin(step)) * walk * 0.22F);
                case "cape" -> a.part.xRot = a.x + walk * 0.35F + Mth.sin(ageInTicks * 0.07F) * 0.03F;
                default -> { }
            }
        }
        if (entity.isAggressive() && this.attackTime <= 0.0F) {
            this.rightArm.xRot = -0.9F + Mth.cos(ageInTicks * 0.15F) * 0.05F;
            this.leftArm.xRot = -0.6F;
        }
    }
}
