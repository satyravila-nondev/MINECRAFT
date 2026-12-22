package com.povosdomundo.client;

import com.povosdomundo.entity.RaceVillager;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo humanoide com proporcoes proprias por raca.
 * O HumanoidModel padrao reposiciona ombros e quadris a cada quadro; aqui os pivos
 * originais de cada raca sao restaurados depois da animacao, mantendo o formato
 * (goblin curvado, anao largo, elfo alto...). Cubos "v{n}_" so aparecem na variacao n.
 */
public class RaceModel extends HumanoidModel<RaceVillager> {

    private final ModelPart[] parts;
    private final float[][] pivots;
    private final List<ModelPart> variantParts = new ArrayList<>();
    private final List<Integer> variantIds = new ArrayList<>();

    public RaceModel(ModelPart root, String[][] variants) {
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
    }

    public void setVariant(int variant) {
        for (int i = 0; i < variantParts.size(); i++) {
            variantParts.get(i).visible = variantIds.get(i) == variant;
        }
    }

    @Override
    public void setupAnim(RaceVillager entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        for (int i = 0; i < parts.length; i++) {
            parts[i].x = pivots[i][0];
            parts[i].y = pivots[i][1];
            parts[i].z = pivots[i][2];
        }
    }
}
