package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EnderDragonRenderer;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import org.joml.Matrix4f;

/**
 * O Jakiro: o corpo, o voo e a morte seguem as contas do dragao do jogo, com dois pescocos que saem do mesmo peito e se abrem.
 * O lado do fogo fica em x positivo e o do gelo em x negativo (ver tools/arte/jakiro.py).
 */
public class JakiroRenderer extends EntityRenderer<EnderDragon> {

    private static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/jakiro_0.png");
    private static final ResourceLocation OLHOS = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/jakiro_olhos.png");
    private static final ResourceLocation EXPLODINDO = new ResourceLocation("textures/entity/enderdragon/dragon_exploding.png");
    private static final RenderType CORPO = RenderType.entityCutoutNoCull(TEXTURA), DECALQUE = RenderType.entityDecal(TEXTURA), BRILHO = RenderType.eyes(OLHOS);
    private static final float VOLTA = Mth.TWO_PI, GRAU = Mth.DEG_TO_RAD, METADE_RAIZ_3 = (float) (Math.sqrt(3.0D) / 2.0D);
    /** Quanto cada gomo do pescoco vira para fora: abre perto do peito e volta a ficar reto na cabeca. */
    private static final float[] ABRE = {0.32F, 0.22F, 0.08F, -0.06F, -0.14F};

    private static final class Lado {
        final float s;
        final ModelPart pescoco, cabeca, mandibula, asa, asaPonta, braco, antebraco, mao, coxa, canela, pe;

        Lado(ModelPart raiz, String nome, float s) {
            this.s = s;
            pescoco = raiz.getChild("pescoco_" + nome);
            cabeca = raiz.getChild("cabeca_" + nome);
            mandibula = raiz.getChild("mandibula_" + nome);
            asa = raiz.getChild("asa_" + nome);
            asaPonta = raiz.getChild("asa_ponta_" + nome);
            braco = raiz.getChild("braco_" + nome);
            antebraco = raiz.getChild("antebraco_" + nome);
            mao = raiz.getChild("mao_" + nome);
            coxa = raiz.getChild("coxa_" + nome);
            canela = raiz.getChild("canela_" + nome);
            pe = raiz.getChild("pe_" + nome);
        }
    }

    private final ModelPart corpo, cauda, caudaPonta;
    private final Lado[] lados;

    public JakiroRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
        this.shadowRadius = 0.5F;
        ModelPart raiz = contexto.bakeLayer(GeneratedModels.layer("jakiro"));
        corpo = raiz.getChild("corpo");
        cauda = raiz.getChild("cauda");
        caudaPonta = raiz.getChild("cauda_ponta");
        lados = new Lado[]{new Lado(raiz, "fogo", 1.0F), new Lado(raiz, "gelo", -1.0F)};
    }

    @Override
    public void render(EnderDragon dragao, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        float rumo = (float) dragao.getLatencyPos(7, parcial)[0];
        float subida = (float) (dragao.getLatencyPos(5, parcial)[1] - dragao.getLatencyPos(10, parcial)[1]);
        pose.mulPose(Axis.YP.rotationDegrees(-rumo));
        pose.mulPose(Axis.XP.rotationDegrees(subida * 10.0F));
        pose.translate(0.0F, 0.0F, 1.0F);
        pose.scale(-1.0F, -1.0F, 1.0F);
        pose.translate(0.0F, -1.501F, 0.0F);
        int machucado = OverlayTexture.pack(0.0F, dragao.hurtTime > 0);
        if (dragao.dragonDeathTime > 0) {
            float some = dragao.dragonDeathTime / 200.0F;
            montar(dragao, parcial, pose, buffer.getBuffer(RenderType.dragonExplosionAlpha(EXPLODINDO)), luz, OverlayTexture.NO_OVERLAY, some);
            montar(dragao, parcial, pose, buffer.getBuffer(DECALQUE), luz, machucado, 1.0F);
        } else {
            montar(dragao, parcial, pose, buffer.getBuffer(CORPO), luz, machucado, 1.0F);
        }
        montar(dragao, parcial, pose, buffer.getBuffer(BRILHO), luz, OverlayTexture.NO_OVERLAY, 1.0F);
        if (dragao.dragonDeathTime > 0) raios((dragao.dragonDeathTime + parcial) / 200.0F, pose, buffer.getBuffer(RenderType.lightning()));
        pose.popPose();
        if (dragao.nearestCrystal != null) {
            pose.pushPose();
            float x = (float) (dragao.nearestCrystal.getX() - Mth.lerp(parcial, dragao.xo, dragao.getX()));
            float y = (float) (dragao.nearestCrystal.getY() - Mth.lerp(parcial, dragao.yo, dragao.getY()));
            float z = (float) (dragao.nearestCrystal.getZ() - Mth.lerp(parcial, dragao.zo, dragao.getZ()));
            EnderDragonRenderer.renderCrystalBeams(x, y + net.minecraft.client.renderer.entity.EndCrystalRenderer.getY(dragao.nearestCrystal, parcial), z, parcial, dragao.tickCount, pose, buffer, luz);
            pose.popPose();
        }
        super.render(dragao, giro, parcial, pose, buffer, luz);
    }

    // ------------------------------------------------------------------ corpo
    private void montar(EnderDragon dragao, float parcial, PoseStack pose, VertexConsumer v, int luz, int sobre, float alfa) {
        pose.pushPose();
        float bate = Mth.lerp(parcial, dragao.oFlapTime, dragao.flapTime) * VOLTA;
        float ergue = Mth.sin(bate - 1.0F) + 1.0F;
        ergue = (ergue * ergue + ergue * 2.0F) * 0.05F;
        pose.translate(0.0F, ergue - 2.0F, -3.0F);
        pose.mulPose(Axis.XP.rotationDegrees(ergue * 2.0F));
        double[] base = dragao.getLatencyPos(6, parcial);
        float curva = Mth.wrapDegrees((float) (dragao.getLatencyPos(5, parcial)[0] - dragao.getLatencyPos(10, parcial)[0]));
        float rumo = Mth.wrapDegrees((float) (dragao.getLatencyPos(5, parcial)[0] + curva / 2.0F));
        for (Lado l : lados) pescocoECabeca(l, dragao, parcial, bate, base, rumo, pose, v, luz, sobre, alfa);

        pose.pushPose();
        pose.translate(0.0F, 1.0F, 0.0F);
        pose.mulPose(Axis.ZP.rotationDegrees(-curva * 1.5F));
        pose.translate(0.0F, -1.0F, 0.0F);
        desenhar(corpo, pose, v, luz, sobre, alfa);
        for (Lado l : lados) {
            girar(l.asa, 0.125F - Mth.cos(bate) * 0.2F, -0.25F * l.s, -(Mth.sin(bate) + 0.125F) * 0.8F * l.s);
            girar(l.asaPonta, 0.0F, 0.0F, (Mth.sin(bate + 2.0F) + 0.5F) * 0.75F * l.s);
            girar(l.coxa, 1.0F + ergue * 0.1F, 0.0F, 0.0F);
            girar(l.canela, 0.5F + ergue * 0.1F, 0.0F, 0.0F);
            girar(l.pe, 0.75F + ergue * 0.1F, 0.0F, 0.0F);
            girar(l.braco, 1.3F + ergue * 0.1F, 0.0F, 0.0F);
            girar(l.antebraco, -0.5F - ergue * 0.1F, 0.0F, 0.0F);
            girar(l.mao, 0.75F + ergue * 0.1F, 0.0F, 0.0F);
            corrente(pose, v, luz, sobre, alfa, l.asa, l.asaPonta);
            corrente(pose, v, luz, sobre, alfa, l.braco, l.antebraco, l.mao);
            corrente(pose, v, luz, sobre, alfa, l.coxa, l.canela, l.pe);
        }
        pose.popPose();
        caudaInteira(dragao, parcial, bate, rumo, pose, v, luz, sobre, alfa);
        pose.popPose();
    }

    private static void pescocoECabeca(Lado l, EnderDragon dragao, float parcial, float bate, double[] base, float rumo, PoseStack pose, VertexConsumer v, int luz, int sobre, float alfa) {
        float x = 8.0F * l.s, y = 20.0F, z = -12.0F;
        float onda = bate + (l.s < 0.0F ? 0.9F : 0.0F);      // as cabecas nao se mexem juntas
        for (int i = 0; i < 5; i++) {
            double[] p = dragao.getLatencyPos(5 - i, parcial);
            float vira = Mth.wrapDegrees((float) (p[0] - base[0])) * GRAU * 1.5F - ABRE[i] * l.s;
            float desce = Mth.cos(i * 0.45F + onda) * 0.15F + dragao.getHeadPartYOffset(i, base, p) * GRAU * 1.5F * 5.0F;
            girar(l.pescoco, desce, vira, -Mth.wrapDegrees((float) (p[0] - rumo)) * GRAU * 1.5F);
            l.pescoco.setPos(x, y, z);
            desenhar(l.pescoco, pose, v, luz, sobre, alfa);
            y += Mth.sin(desce) * 10.0F;
            z -= Mth.cos(vira) * Mth.cos(desce) * 10.0F;
            x -= Mth.sin(vira) * Mth.cos(desce) * 10.0F;
        }
        double[] p = dragao.getLatencyPos(0, parcial);
        l.cabeca.setPos(x, y, z);
        girar(l.cabeca, Mth.wrapDegrees(dragao.getHeadPartYOffset(6, base, p)) * GRAU * 1.5F * 5.0F + Mth.sin(onda) * 0.05F,
                Mth.wrapDegrees((float) (p[0] - base[0])) * GRAU - 0.12F * l.s, -Mth.wrapDegrees((float) (p[0] - rumo)) * GRAU);
        girar(l.mandibula, (Mth.sin(onda) + 1.0F) * 0.2F, 0.0F, 0.0F);
        corrente(pose, v, luz, sobre, alfa, l.cabeca, l.mandibula);
    }

    private void caudaInteira(EnderDragon dragao, float parcial, float bate, float rumo, PoseStack pose, VertexConsumer v, int luz, int sobre, float alfa) {
        float x = 0.0F, y = 10.0F, z = 60.0F, onda = 0.0F;
        double[] base = dragao.getLatencyPos(11, parcial);
        for (int i = 0; i < 12; i++) {
            double[] p = dragao.getLatencyPos(12 + i, parcial);
            onda += Mth.sin(i * 0.45F + bate) * 0.05F;
            ModelPart gomo = i < 11 ? cauda : caudaPonta;
            // o do jogo vira o gomo do pescoco de costas; os nossos ja apontam para tras
            float vira = Mth.wrapDegrees((float) (p[0] - base[0])) * 1.5F * GRAU, desce = onda + (float) (p[1] - base[1]) * GRAU * 1.5F * 5.0F;
            girar(gomo, -desce, vira, Mth.wrapDegrees((float) (p[0] - rumo)) * GRAU * 1.5F);
            gomo.setPos(x, y, z);
            desenhar(gomo, pose, v, luz, sobre, alfa);
            y += Mth.sin(desce) * 10.0F;
            z += Mth.cos(vira) * Mth.cos(desce) * 10.0F;
            x += Mth.sin(vira) * Mth.cos(desce) * 10.0F;
        }
    }

    private static void girar(ModelPart p, float x, float y, float z) {
        p.xRot = x;
        p.yRot = y;
        p.zRot = z;
    }

    private static void desenhar(ModelPart p, PoseStack pose, VertexConsumer v, int luz, int sobre, float alfa) {
        p.render(pose, v, luz, sobre, 1.0F, 1.0F, 1.0F, alfa);
    }

    /** Desenha cada parte presa na anterior. */
    private static void corrente(PoseStack pose, VertexConsumer v, int luz, int sobre, float alfa, ModelPart... partes) {
        pose.pushPose();
        for (ModelPart p : partes) {
            desenhar(p, pose, v, luz, sobre, alfa);
            p.translateAndRotate(pose);
        }
        pose.popPose();
    }

    // ------------------------------------------------------------------ morte
    /** Os raios de luz da morte do dragao, metade em fogo e metade em gelo. */
    private static void raios(float idade, PoseStack pose, VertexConsumer v) {
        float fim = Math.min(idade > 0.8F ? (idade - 0.8F) / 0.2F : 0.0F, 1.0F);
        RandomSource sorte = RandomSource.create(432L);
        pose.pushPose();
        pose.translate(0.0F, -1.0F, -2.0F);
        for (int i = 0; i < (idade + idade * idade) / 2.0F * 60.0F; i++) {
            pose.mulPose(Axis.XP.rotationDegrees(sorte.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(sorte.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(sorte.nextFloat() * 360.0F));
            pose.mulPose(Axis.XP.rotationDegrees(sorte.nextFloat() * 360.0F));
            pose.mulPose(Axis.YP.rotationDegrees(sorte.nextFloat() * 360.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(sorte.nextFloat() * 360.0F + idade * 90.0F));
            float longe = sorte.nextFloat() * 20.0F + 5.0F + fim * 10.0F, largo = sorte.nextFloat() * 2.0F + 1.0F + fim * 2.0F;
            Matrix4f m = pose.last().pose();
            int alfa = (int) (255.0F * (1.0F - fim)), g = i % 2 == 0 ? 110 : 200, r = i % 2 == 0 ? 255 : 60, b = i % 2 == 0 ? 20 : 255;
            float[][] borda = {{-METADE_RAIZ_3 * largo, longe, -0.5F * largo}, {METADE_RAIZ_3 * largo, longe, -0.5F * largo}, {0.0F, longe, largo}};
            for (int k = 0; k < 3; k++) {
                float[] a = borda[k], c = borda[(k + 1) % 3];
                v.vertex(m, 0.0F, 0.0F, 0.0F).color(255, 255, 255, alfa).endVertex();
                v.vertex(m, 0.0F, 0.0F, 0.0F).color(255, 255, 255, alfa).endVertex();
                v.vertex(m, a[0], a[1], a[2]).color(r, g, b, 0).endVertex();
                v.vertex(m, c[0], c[1], c[2]).color(r, g, b, 0).endVertex();
            }
        }
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(EnderDragon dragao) {
        return TEXTURA;
    }
}
