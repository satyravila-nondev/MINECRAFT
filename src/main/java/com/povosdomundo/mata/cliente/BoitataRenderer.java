package com.povosdomundo.mata.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.mata.Boitata;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.Iterator;

/** Cabeca, gomos e cauda seguindo o caminho por onde ela passou, e um clarao que de longe parece uma lampada andando. */
public class BoitataRenderer extends EntityRenderer<Boitata> {

    private static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/boitata_0.png"), BRILHO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/boitata_0_brilho.png"),
            CLARAO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/boitata_clarao.png");
    private static final int GOMOS = 13;
    private static final float ESCALA = 1.15F, PASSO = 0.62F;

    private final ModelPart cabeca, mandibula, gomo, cauda;

    public BoitataRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        ModelPart raiz = contexto.bakeLayer(GeneratedModels.layer("boitata"));
        cabeca = raiz.getChild("head");
        mandibula = raiz.getChild("mandibula");
        gomo = raiz.getChild("corpo");
        cauda = raiz.getChild("cauda");
        mandibula.setPos(0.0F, 1.5F, 0.0F);
        for (ModelPart p : new ModelPart[]{cabeca, gomo, cauda}) p.setPos(0.0F, 0.0F, 0.0F);
        this.shadowRadius = 0.5F;
    }

    @Override
    public ResourceLocation getTextureLocation(Boitata e) {
        return TEXTURA;
    }

    @Override
    public void render(Boitata e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float idade = e.tickCount + parcial, some = e.deathTime > 0 ? Mth.clamp(1.0F - (e.deathTime + parcial) / 20.0F, 0.02F, 1.0F) : 1.0F;
        int tinta = OverlayTexture.pack(0.0F, e.hurtTime > 0 || e.deathTime > 0), claro = LightTexture.pack(Math.max(11, LightTexture.block(luz)), LightTexture.sky(luz));
        float altura = 0.55F, rumo = Mth.rotLerp(parcial, e.yRotO, e.getYRot()), inclina = Mth.lerp(parcial, e.xRotO, e.getXRot());
        mandibula.xRot = 0.16F + 0.12F * Mth.sin(idade * 0.11F) + (e.isAggressive() || e.getTarget() != null ? 0.25F : 0.0F);
        pose.pushPose();
        pose.translate(0.0F, altura + Mth.sin(idade * 0.12F) * 0.06F, 0.0F);
        girar(pose, rumo, inclina, ESCALA * some);
        desenhar(pose, buffer, claro, tinta, cabeca, mandibula);
        pose.popPose();

        // o corpo: pontos a distancias iguais ao longo do rastro
        Vec3 aqui = e.getPosition(parcial), antes = aqui;
        Iterator<Vec3> rastro = e.rastro.iterator();
        Vec3 proximo = rastro.hasNext() ? rastro.next() : null;
        Vec3 reta = Vec3.directionFromRotation(0.0F, rumo).scale(-1.0D);
        for (int i = 1; i <= GOMOS + 1; i++) {
            double falta = PASSO * (i == 1 ? 1.15D : 1.0D);
            Vec3 de = antes;
            while (proximo != null) {
                double d = proximo.distanceTo(antes);
                if (d >= falta) {
                    antes = antes.add(proximo.subtract(antes).scale(falta / d));
                    falta = 0.0D;
                    break;
                }
                falta -= d;
                antes = proximo;
                proximo = rastro.hasNext() ? rastro.next() : null;
            }
            if (falta > 0.0D) antes = antes.add(reta.scale(falta));      // rastro curto: acabou de nascer, ou esta no livro
            Vec3 frente = de.subtract(antes);
            float g = (float) (Mth.atan2(frente.z, frente.x) * Mth.RAD_TO_DEG) - 90.0F, x = (float) (-Mth.atan2(frente.y, frente.horizontalDistance()) * Mth.RAD_TO_DEG);
            if (frente.horizontalDistanceSqr() > 1.0E-6D) reta = new Vec3(-frente.x, 0.0D, -frente.z).normalize();
            float fino = 1.0F - 0.5F * i / (GOMOS + 1);
            pose.pushPose();
            pose.translate(antes.x - aqui.x, antes.y - aqui.y + altura * (0.6F + 0.4F * fino) + Mth.sin(idade * 0.12F - i * 0.55F) * 0.07F, antes.z - aqui.z);
            girar(pose, g, x, ESCALA * fino * some);
            desenhar(pose, buffer, claro, tinta, i > GOMOS ? cauda : gomo);
            pose.popPose();
        }
        if (!e.rastro.isEmpty()) clarao(e, idade, some, pose, buffer);
        super.render(e, giro, parcial, pose, buffer, luz);
    }

    private static void girar(PoseStack pose, float giro, float inclina, float k) {
        pose.mulPose(Axis.YP.rotationDegrees(180.0F - giro));
        pose.mulPose(Axis.XP.rotationDegrees(-inclina));
        pose.scale(-k, -k, k);
    }

    private static void desenhar(PoseStack pose, MultiBufferSource buffer, int luz, int tinta, ModelPart... partes) {
        VertexConsumer v = buffer.getBuffer(RenderType.entityCutoutNoCull(TEXTURA));
        for (ModelPart p : partes) p.render(pose, v, luz, tinta);
        v = buffer.getBuffer(RenderType.eyes(BRILHO));
        for (ModelPart p : partes) p.render(pose, v, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    /** Cresce com a distancia: perto e so um halo, longe e a luz que chama os curiosos. */
    private void clarao(Boitata e, float idade, float some, PoseStack pose, MultiBufferSource buffer) {
        float longe = (float) Math.sqrt(this.entityRenderDispatcher.distanceToSqr(e)), k = (1.3F + Mth.clamp((longe - 10.0F) / 9.0F, 0.0F, 6.0F)) * some * (1.0F + 0.08F * Mth.sin(idade * 0.31F));
        int forca = (int) (255.0F * Mth.clamp(0.30F + (longe - 8.0F) / 40.0F, 0.30F, 1.0F));
        pose.pushPose();
        pose.translate(0.0F, 0.7F, 0.0F);
        pose.mulPose(this.entityRenderDispatcher.cameraOrientation());
        pose.scale(k, k, k);
        var m = pose.last();
        VertexConsumer v = buffer.getBuffer(RenderType.eyes(CLARAO));
        float[][] q = {{-1, -1, 0, 1}, {1, -1, 1, 1}, {1, 1, 1, 0}, {-1, 1, 0, 0}};
        for (int lado = 0; lado < 2; lado++) for (int i = 0; i < 4; i++) {
            float[] c = q[lado == 0 ? i : 3 - i];
            v.vertex(m.pose(), c[0], c[1], 0.0F).color(forca, forca, forca, 255).uv(c[2], c[3]).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(m.normal(), 0.0F, 1.0F, 0.0F).endVertex();
        }
        pose.popPose();
    }
}
