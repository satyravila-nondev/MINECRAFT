package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.boss.Gancho;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Gancho voando e a corrente esticada ate a mao de quem lancou. */
public class GanchoRenderer extends EntityRenderer<Gancho> {

    /** Modelo so da ponta (tools/arte/armas.py, gancho_ponta), carregado em ClientSetup. */
    public static final ResourceLocation PONTA = new ResourceLocation(PovosDoMundo.MOD_ID, "item/gancho_ponta");
    private static final float ELO = 0.55F;

    private final ItemStack arma = new ItemStack(ModItems.GANCHO_ACOUGUEIRO.get());

    public GanchoRenderer(EntityRendererProvider.Context contexto) {
        super(contexto);
    }

    @Override
    public void render(Gancho gancho, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        if (!(gancho.getOwner() instanceof LivingEntity dono)) return;
        Vec3 aqui = gancho.getPosition(parcial), mao = mao(dono, parcial);
        Vec3 linha = aqui.subtract(mao);
        float comprimento = (float) linha.length();
        if (comprimento < 0.05F) return;
        boolean grande = !(dono instanceof net.minecraft.world.entity.player.Player);
        Quaternionf direcao = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), linha.normalize().toVector3f());
        Minecraft mc = Minecraft.getInstance();
        luz = LightTexture.pack(Math.max(LightTexture.block(luz), 11), LightTexture.sky(luz));      // da para ver vindo, mesmo na noite da arena

        pose.pushPose();
        pose.mulPose(direcao);
        float t = grande ? 2.6F : 1.1F;
        pose.scale(t, t, t);
        pose.translate(0.0F, 0.3F, 0.0F);      // a argola do gancho fica no fim da corrente
        mc.getItemRenderer().render(arma, ItemDisplayContext.NONE, false, pose, buffer, luz, OverlayTexture.NO_OVERLAY, mc.getModelManager().getModel(PONTA));
        pose.popPose();

        float elo = grande ? ELO * 2.2F : ELO;
        pose.pushPose();
        pose.translate(-linha.x, -linha.y, -linha.z);
        pose.mulPose(direcao);
        for (float d = 0.0F; d < comprimento; d += elo) {
            float parte = Math.min(elo, comprimento - d);
            pose.pushPose();
            pose.translate(-elo / 2.0F, d, -elo / 2.0F);
            pose.scale(elo, parte, elo);
            mc.getBlockRenderer().renderSingleBlock(Blocks.CHAIN.defaultBlockState(), pose, buffer, luz, OverlayTexture.NO_OVERLAY,
                    net.minecraftforge.client.model.data.ModelData.EMPTY, null);
            pose.popPose();
        }
        pose.popPose();
        super.render(gancho, giro, parcial, pose, buffer, luz);
    }

    /** Na primeira pessoa a mao aparece no canto da tela, e nao ao lado do corpo. */
    private static Vec3 mao(LivingEntity dono, float parcial) {
        Minecraft mc = Minecraft.getInstance();
        if (dono != mc.player || !mc.options.getCameraType().isFirstPerson()) return Gancho.mao(dono, parcial);
        Vec3 olhar = dono.getViewVector(parcial);
        Vec3 direita = olhar.cross(new Vec3(0.0D, 1.0D, 0.0D));
        direita = direita.lengthSqr() < 1.0E-4D ? Vec3.ZERO : direita.normalize();
        return dono.getEyePosition(parcial).add(olhar.scale(0.7D)).add(direita.scale(0.4D)).add(0.0D, -0.35D, 0.0D);
    }

    /** A corrente pode estar na tela mesmo com o gancho fora dela. */
    @Override
    public boolean shouldRender(Gancho gancho, Frustum visao, double x, double y, double z) {
        return true;
    }

    @Override
    public ResourceLocation getTextureLocation(Gancho gancho) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
