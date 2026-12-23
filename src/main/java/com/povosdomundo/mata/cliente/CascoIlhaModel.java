package com.povosdomundo.mata.cliente;

import com.povosdomundo.mata.CascoIlha;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Passo de jabuti: uma pata de cada vez, a cabeca balancando devagar. */
public class CascoIlhaModel extends HierarchicalModel<CascoIlha> {

    private final ModelPart raiz, cabeca, cauda;
    private final ModelPart[] patas;

    public CascoIlhaModel(ModelPart raiz) {
        this.raiz = raiz;
        cabeca = raiz.getChild("head");
        cauda = raiz.getChild("cauda");
        patas = new ModelPart[]{raiz.getChild("perna_fe"), raiz.getChild("perna_td"), raiz.getChild("perna_fd"), raiz.getChild("perna_te")};
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(CascoIlha e, float passo, float forca, float idade, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float parcial = idade - e.tickCount, andou = Mth.lerp(parcial, e.passadaAntes, e.passada) / 3.5F;
        for (int i = 0; i < 4; i++) {
            float f = Mth.frac(andou + i * 0.25F);
            // tres quartos do tempo empurrando o chao para tras, um quarto no ar
            float balanco = f < 0.75F ? Mth.lerp(f / 0.75F, -1.0F, 1.0F) : Mth.lerp((f - 0.75F) * 4.0F, 1.0F, -1.0F), ergue = f < 0.75F ? 0.0F : Mth.sin((f - 0.75F) * 4.0F * Mth.PI);
            patas[i].xRot += balanco * 0.22F;
            patas[i].y -= ergue * 2.5F;
        }
        cabeca.xRot += Mth.sin(idade * 0.035F) * 0.07F + Mth.sin(andou * Mth.TWO_PI * 2.0F) * 0.04F;
        cabeca.yRot += Mth.sin(idade * 0.017F) * 0.18F;
        cauda.yRot += Mth.sin(idade * 0.05F) * 0.25F;
        float s = e.sacudindo(parcial);
        if (s >= 0.0F) {
            cabeca.xRot += 0.35F * Mth.sin(s * Mth.PI);
            cauda.yRot += Mth.sin(idade * 1.1F) * 0.4F;
        }
    }
}
