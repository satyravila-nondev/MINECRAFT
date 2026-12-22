package com.povosdomundo.client;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de criatura nao humanoide (javali, aranha, crocodilo).
 * Partes animadas vem da ficha gerada: head (olha), leg (anda), spider (pernas de aranha),
 * tail (balanca) e jaw (abre ao atacar).
 */
public class CreatureModel<T extends Mob> extends HierarchicalModel<T> {

    private final ModelPart root;
    private final List<Anim> anims = new ArrayList<>();

    private record Anim(ModelPart part, String kind, float phase) {}

    public CreatureModel(ModelPart root, String[][] animated) {
        this.root = root;
        for (String[] a : animated) {
            anims.add(new Anim(root.getChild(a[0]), a[1], Float.parseFloat(a[2])));
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float step = limbSwing * 0.6662F;
        float attack = this.attackTime > 0.0F ? Mth.sin(this.attackTime * (float) Math.PI) : 0.0F;
        for (Anim a : anims) {
            ModelPart p = a.part;
            switch (a.kind) {
                case "head" -> {
                    p.yRot += netHeadYaw * ((float) (Math.PI / 180.0)) * 0.6F;
                    p.xRot += headPitch * ((float) (Math.PI / 180.0)) * 0.6F + attack * 0.5F;
                }
                case "leg" -> p.xRot += Mth.cos(step + a.phase) * 1.1F * walk;
                case "spider" -> {
                    p.yRot += Mth.cos(step * 2.0F + a.phase) * 0.4F * walk;
                    p.zRot += Math.abs(Mth.sin(step + a.phase)) * 0.3F * walk * Math.signum(p.zRot);
                }
                case "tail" -> p.yRot += Mth.sin(ageInTicks * 0.08F) * 0.15F + Mth.sin(step) * walk * 0.5F;
                case "jaw" -> p.xRot += attack * 0.7F + Mth.sin(ageInTicks * 0.05F) * 0.03F;
                default -> { }
            }
        }
    }
}
