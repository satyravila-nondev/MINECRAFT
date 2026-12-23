package com.povosdomundo.ferramentas.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.ferramentas.Corda;
import com.povosdomundo.ferramentas.Ferramentas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** A ponta do arpao ou do arpeu e a corda trancada ate a mao. */
public class CordaRenderer extends EntityRenderer<Corda> {

    /** Modelos so da ponta (tools/arte/ferramentas.py), carregados em ClientSetup. */
    public static final ResourceLocation PONTA_ARPAO = new ResourceLocation(PovosDoMundo.MOD_ID, "item/arpao_ponta"), PONTA_ARPEU = new ResourceLocation(PovosDoMundo.MOD_ID, "item/arpeu_ponta");
    private static final int PEDACOS = 24;

    private final ItemStack item = new ItemStack(Ferramentas.ARPAO.get());

    public CordaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(Corda corda, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        if (!(corda.getOwner() instanceof Player dono)) return;
        Vec3 mao = mao(dono, parcial), linha = mao.subtract(corda.getPosition(parcial));
        double longe = linha.length();
        if (longe < 0.05D) return;
        Minecraft mc = Minecraft.getInstance();
        // cravada, a ponta fica dentro do bloco, onde nao chega luz: vale a de quem segura
        int naMao = LevelRenderer.getLightColor(corda.level(), BlockPos.containing(dono.getEyePosition(parcial)));
        luz = LightTexture.pack(Math.max(LightTexture.block(luz), LightTexture.block(naMao)), Math.max(LightTexture.sky(luz), LightTexture.sky(naMao)));

        pose.pushPose();
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), linha.scale(-1.0D / longe).toVector3f()));
        pose.scale(0.9F, 0.9F, 0.9F);
        mc.getItemRenderer().render(item, ItemDisplayContext.NONE, false, pose, buffer, luz, OverlayTexture.NO_OVERLAY,
                mc.getModelManager().getModel(corda.arpeu() ? PONTA_ARPEU : PONTA_ARPAO));
        pose.popPose();

        // bamba enquanto voa, esticada quando prende
        float barriga = corda.presa() ? 0.02F : 0.10F;
        int clara = corda.arpeu() ? 0xB9A2FF : 0x9C7A4A, escura = corda.arpeu() ? 0x6A4FC0 : 0x5E4527;
        VertexConsumer v = buffer.getBuffer(RenderType.leash());
        Matrix4f m = pose.last().pose();
        for (int i = 0; i <= PEDACOS; i++) no(v, m, linha, barriga, i, 0.03F, 0.0F, i % 2 == 0 ? clara : escura, luz);
        for (int i = PEDACOS; i >= 0; i--) no(v, m, linha, barriga, i, 0.0F, 0.03F, i % 2 == 0 ? clara : escura, luz);
        super.render(corda, giro, parcial, pose, buffer, luz);
    }

    private static void no(VertexConsumer v, Matrix4f m, Vec3 linha, float barriga, int i, float largo, float alto, int cor, int luz) {
        float t = (float) i / PEDACOS, cai = (float) (Mth.sin(t * Mth.PI) * barriga * linha.length());
        float x = (float) linha.x * t, y = (float) linha.y * t - cai, z = (float) linha.z * t;
        double plano = Math.max(1.0E-4D, linha.horizontalDistance());
        float lx = (float) (-linha.z / plano) * largo, lz = (float) (linha.x / plano) * largo;
        v.vertex(m, x - lx, y - alto, z - lz).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, 255).uv2(luz).endVertex();
        v.vertex(m, x + lx, y + alto, z + lz).color(cor >> 16 & 255, cor >> 8 & 255, cor & 255, 255).uv2(luz).endVertex();
    }

    /** A mao direita, ou o canto da tela quando a vista e a do proprio jogador. */
    private static Vec3 mao(Player dono, float parcial) {
        Minecraft mc = Minecraft.getInstance();
        int lado = dono.getMainArm() == HumanoidArm.RIGHT ? 1 : -1;
        if (dono == mc.player && mc.options.getCameraType().isFirstPerson()) {
            Vec3 olhar = dono.getViewVector(parcial), direita = olhar.cross(new Vec3(0.0D, 1.0D, 0.0D));
            direita = direita.lengthSqr() < 1.0E-4D ? Vec3.ZERO : direita.normalize();
            return dono.getEyePosition(parcial).add(olhar.scale(0.6D)).add(direita.scale(0.35D * lado)).add(0.0D, -0.3D, 0.0D);
        }
        double giro = Math.toRadians(Mth.rotLerp(parcial, dono.yBodyRotO, dono.yBodyRot));
        double fx = -Math.sin(giro), fz = Math.cos(giro);
        return dono.getPosition(parcial).add(-fz * 0.38D * lado + fx * 0.45D, dono.getBbHeight() * 0.65D, fx * 0.38D * lado + fz * 0.45D);
    }

    /** A corda pode estar na tela mesmo com a ponta fora dela. */
    @Override
    public boolean shouldRender(Corda corda, Frustum visao, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(Corda corda) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
