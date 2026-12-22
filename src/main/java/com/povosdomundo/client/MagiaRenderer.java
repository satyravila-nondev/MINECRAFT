package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.povosdomundo.invocador.AltarPovosBlock;
import com.povosdomundo.invocador.Magia;
import com.povosdomundo.invocador.Orbe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.List;

/** O desenho de cada magia do Invocador e do ritual do altar. */
public class MagiaRenderer extends EntityRenderer<Magia> {

    public MagiaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(Magia magia, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float t = magia.tickCount + parcial;
        pose.pushPose();
        switch (magia.tipo()) {
            case BOLA -> InvocadorRenderer.orbe(magia.orbe(), 0.8F, t * 3.0F, pose, buffer, entityRenderDispatcher);
            case MURALHA -> muralha(magia, t, pose, buffer);
            case PULSO -> pulso(t, pose, buffer);
            case TORNADO -> tornado(t, pose, buffer);
            case RAIO -> raio(t, pose, buffer);
            case METEORO -> meteoro(magia, t, pose, buffer);
            case EXPLOSAO -> explosao(magia, t, pose, buffer);
            case RITUAL -> ritual(t, pose, buffer);
        }
        pose.popPose();
        super.render(magia, giro, parcial, pose, buffer, luz);
    }

    private static void bloco(BlockState b, PoseStack pose, MultiBufferSource buffer) {
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(b, pose, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
    }

    /** Nove colunas tortas de gelo que brotam do chao e afundam no fim. */
    private static void muralha(Magia m, float t, PoseStack pose, MultiBufferSource buffer) {
        float sobe = Mth.clamp(Math.min(t / 7.0F, (Magia.Tipo.MURALHA.dura - t) / 12.0F), 0.0F, 1.0F);
        if (sobe <= 0.0F) return;
        pose.mulPose(Axis.YP.rotationDegrees(-m.rumo()));
        BlockState[] gelos = {Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState()};
        for (int i = -4; i <= 4; i++) {
            float alto = (2.5F + Mth.sin(i * 2.4F + 1.0F) * 0.65F - Math.abs(i) * 0.12F) * sobe;
            pose.pushPose();
            pose.translate(i * 1.05F, 0.0F, Mth.sin(i * 1.7F) * 0.22F);
            pose.mulPose(Axis.YP.rotationDegrees(i * 23.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(i * 3.1F) * 7.0F));
            pose.scale(1.05F, alto, 0.95F);
            pose.translate(-0.5F, -0.08F, -0.5F);
            bloco(gelos[Math.floorMod(i, 3)], pose, buffer);
            pose.popPose();
            pose.pushPose();      // lasca fina ao pe da coluna
            pose.translate(i * 1.05F + 0.4F, 0.0F, i % 2 == 0 ? 0.6F : -0.6F);
            pose.mulPose(Axis.XP.rotationDegrees(i % 2 == 0 ? 16.0F : -16.0F));
            pose.scale(0.34F, alto * 0.42F, 0.34F);
            pose.translate(-0.5F, -0.05F, -0.5F);
            bloco(Blocks.BLUE_ICE.defaultBlockState(), pose, buffer);
            pose.popPose();
        }
    }

    private static void pulso(float t, PoseStack pose, MultiBufferSource buffer) {
        int cor = Orbe.WEX.cor;
        if (t < Magia.AVISO_PULSO) {
            float k = t / Magia.AVISO_PULSO;
            Luz.aviso(buffer, pose, Magia.RAIO_PULSO, cor, k);
            pose.translate(0.0F, 1.6F, 0.0F);
            float treme = Mth.sin(t * (0.6F + k)) * 0.08F;
            Luz.bola(Luz.brilho(buffer), pose, 0.35F + k * 0.55F + treme, 0xFFFFFF, 0.45F);
            Luz.bola(Luz.brilho(buffer), pose, 0.70F + k * 0.75F + treme, cor, 0.40F);
            return;
        }
        float k = Mth.clamp((t - Magia.AVISO_PULSO) / (Magia.Tipo.PULSO.dura - Magia.AVISO_PULSO), 0.0F, 1.0F);
        double r = Magia.RAIO_PULSO * Math.sqrt(0.08F + 0.92F * k);
        pose.translate(0.0F, 0.6F, 0.0F);
        Luz.bola(Luz.brilho(buffer), pose, r, cor, 0.55F * (1.0F - k));
        Luz.bola(Luz.brilho(buffer), pose, r * 0.7D, 0xFFFFFF, 0.40F * (1.0F - k));
    }

    /** Funil de fitas: cada andar gira um pouco adiante do de baixo. */
    private static void tornado(float t, PoseStack pose, MultiBufferSource buffer) {
        float vida = Mth.clamp(Math.min(t / 5.0F, (Magia.Tipo.TORNADO.dura - t) / 6.0F), 0.0F, 1.0F);
        VertexConsumer v = Luz.tinta(buffer);
        Matrix4f m = pose.last().pose();
        int andares = 11, fitas = 5;
        for (int casca = 0; casca < 2; casca++) {
            double grosso = casca == 0 ? 1.0D : 0.62D;
            for (int i = 0; i < andares; i++) {
                double y0 = i * 0.48D, y1 = y0 + 0.54D;
                double r0 = (0.35D + y0 * 0.34D) * grosso, r1 = (0.35D + y1 * 0.34D) * grosso;
                double bx = Math.sin(t * 0.25D + i * 0.45D) * 0.05D * i, bz = Math.cos(t * 0.21D + i * 0.45D) * 0.05D * i;
                for (int f = 0; f < fitas; f++) {
                    for (int s = 0; s < 4; s++) {      // a fita comeca forte e some para tras
                        double a = -t * 0.55D * (casca == 0 ? 1.0D : 1.5D) + i * 0.50D + f * Math.PI * 2.0D / fitas + s * 0.20D, b = a + 0.20D;
                        float forte = (0.62F - s * 0.13F) * vida, fraco = (0.49F - s * 0.13F) * vida;
                        int cor = (i + f) % 3 == 0 ? Orbe.QUAS.cor : (i + f) % 3 == 1 ? 0xF2F4FF : 0xB9B4DC;
                        Luz.ponto(v, m, bx + Math.cos(a) * r0, y0, bz + Math.sin(a) * r0, cor, forte);
                        Luz.ponto(v, m, bx + Math.cos(b) * r0, y0, bz + Math.sin(b) * r0, cor, fraco);
                        Luz.ponto(v, m, bx + Math.cos(b) * r1, y1, bz + Math.sin(b) * r1, cor, fraco);
                        Luz.ponto(v, m, bx + Math.cos(a) * r1, y1, bz + Math.sin(a) * r1, cor, forte);
                    }
                }
            }
        }
    }

    private static void raio(float t, PoseStack pose, MultiBufferSource buffer) {
        int cor = Orbe.EXORT.cor;
        if (t < Magia.AVISO_RAIO) {
            float k = t / Magia.AVISO_RAIO;
            Luz.aviso(buffer, pose, Magia.RAIO_SOLAR, cor, k);
            Luz.anel(Luz.brilho(buffer), pose, 0.10D, 0.0D, cor, 0.55F, 0.10D, 40.0D, cor, 0.0F);
            return;
        }
        float k = Mth.clamp((t - Magia.AVISO_RAIO) / (Magia.Tipo.RAIO.dura - Magia.AVISO_RAIO), 0.0F, 1.0F), some = 1.0F - k * k;
        double r = Magia.RAIO_SOLAR * (1.0D - 0.55D * k);
        VertexConsumer v = Luz.brilho(buffer);
        Luz.anel(v, pose, r, 0.0D, cor, 0.60F * some, r, 60.0D, cor, 0.0F);
        Luz.anel(v, pose, r * 0.66D, 0.0D, 0xFFE08A, 0.70F * some, r * 0.66D, 60.0D, 0xFFE08A, 0.05F * some);
        Luz.anel(v, pose, r * 0.34D, 0.0D, 0xFFFFFF, 0.90F * some, r * 0.34D, 60.0D, 0xFFFFFF, 0.20F * some);
        Luz.anel(v, pose, 0.0D, 0.08D, 0xFFFFFF, 0.80F * some, Magia.RAIO_SOLAR * (1.0D + k), 0.08D, cor, 0.0F);
    }

    private static void meteoro(Magia m, float t, PoseStack pose, MultiBufferSource buffer) {
        if (!m.rolando()) return;
        double rad = Math.toRadians(m.rumo()), dx = -Math.sin(rad), dz = Math.cos(rad);
        if (t < Magia.QUEDA) {      // o circulo fica onde ele vai cair
            double falta = 1.0D - t / Magia.QUEDA;
            pose.pushPose();
            pose.translate(dx * 6.0D * falta, -16.0D * falta, dz * 6.0D * falta);
            Luz.aviso(buffer, pose, 2.1D, 0xFF6A1E, t / Magia.QUEDA);
            pose.popPose();
        }
        pose.translate(0.0F, 1.25F, 0.0F);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-m.rumo()));
        pose.mulPose(Axis.XP.rotationDegrees(t * 17.0F));      // rola para a frente
        for (int i = 0; i < 3; i++) {
            pose.pushPose();
            pose.mulPose(Axis.YP.rotationDegrees(i * 45.0F));
            pose.mulPose(Axis.ZP.rotationDegrees(i * 38.0F));
            float s = 1.85F - i * 0.06F;
            pose.scale(s, s, s);
            pose.translate(-0.5F, -0.5F, -0.5F);
            bloco((i == 1 ? Blocks.BLACKSTONE : Blocks.MAGMA_BLOCK).defaultBlockState(), pose, buffer);
            pose.popPose();
        }
        pose.popPose();
        Luz.bola(Luz.brilho(buffer), pose, 1.65D + Mth.sin(t * 0.7F) * 0.08D, 0xFF7A1E, 0.28F);
    }

    /** Onda curva que passa de azul a roxo e a laranja. */
    private static void explosao(Magia m, float t, PoseStack pose, MultiBufferSource buffer) {
        float some = Mth.clamp((Magia.Tipo.EXPLOSAO.dura - t) / 8.0F, 0.0F, 1.0F);
        pose.mulPose(Axis.YP.rotationDegrees(-m.rumo()));
        int gomos = 18;
        for (int eco = 0; eco < 4; eco++) {
            double meia = Magia.meiaLargura(t) * (1.0D - eco * 0.10D), alto = 2.7D - eco * 0.35D;
            float alfa = (0.75F - eco * 0.17F) * some;
            VertexConsumer v = Luz.tinta(buffer);
            Matrix4f p = pose.last().pose();
            for (int i = 0; i < gomos; i++) {
                double a = i / (double) gomos * 2.0D - 1.0D, b = (i + 1) / (double) gomos * 2.0D - 1.0D;
                double za = -a * a * meia * 0.35D - eco * 0.55D, zb = -b * b * meia * 0.35D - eco * 0.55D;
                int ca = cor((a + 1.0D) / 2.0D), cb = cor((b + 1.0D) / 2.0D);
                Luz.ponto(v, p, a * meia, 0.05D, za, ca, alfa); Luz.ponto(v, p, b * meia, 0.05D, zb, cb, alfa);
                Luz.ponto(v, p, b * meia, alto, zb - 0.5D, cb, 0.05F * some); Luz.ponto(v, p, a * meia, alto, za - 0.5D, ca, 0.05F * some);
            }
        }
    }

    private static int cor(double k) {
        Orbe a = k < 0.5D ? Orbe.QUAS : Orbe.WEX, b = k < 0.5D ? Orbe.WEX : Orbe.EXORT;
        float f = (float) (k < 0.5D ? k * 2.0D : k * 2.0D - 1.0D);
        int r = (int) Mth.lerp(f, a.cor >> 16 & 255, b.cor >> 16 & 255), g = (int) Mth.lerp(f, a.cor >> 8 & 255, b.cor >> 8 & 255), z = (int) Mth.lerp(f, a.cor & 255, b.cor & 255);
        return r << 16 | g << 8 | z;
    }

    /** Os oito Emblemas sobem do altar, giram cada vez mais juntos e um feixe se abre no meio. */
    private static void ritual(float t, PoseStack pose, MultiBufferSource buffer) {
        float k = Mth.clamp(t / Magia.Tipo.RITUAL.dura, 0.0F, 1.0F);
        List<Item> emblemas = AltarPovosBlock.emblemas();
        Minecraft mc = Minecraft.getInstance();
        for (int i = 0; i < emblemas.size(); i++) {
            float a = Mth.TWO_PI * i / emblemas.size() + t * 0.05F + t * t * 0.0014F, raio = 1.9F * Mth.sin(Math.min(1.0F, k * 3.0F) * Mth.HALF_PI) * (1.0F - 0.7F * k * k);
            pose.pushPose();
            pose.translate(Mth.cos(a) * raio, 0.4F + k * 2.6F, Mth.sin(a) * raio);
            pose.mulPose(Axis.YP.rotation(-a + Mth.HALF_PI));
            pose.scale(0.7F, 0.7F, 0.7F);
            mc.getItemRenderer().renderStatic(new ItemStack(emblemas.get(i)), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer, mc.level, i);
            pose.popPose();
        }
        VertexConsumer v = Luz.brilho(buffer);
        for (int i = 0; i < 3; i++) {
            double r = (0.15D + 0.25D * i) * (0.3D + k);
            Luz.anel(v, pose, r, 0.0D, Orbe.de(i).cor, 0.45F * k, r, 6.0D + 44.0D * k, Orbe.de(i).cor, 0.0F);
        }
        Luz.anel(v, pose, 0.0D, 0.03D, 0xFFFFFF, 0.5F * k, 1.0D + 2.5D * k, 0.03D, Orbe.WEX.cor, 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(Magia magia) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
