package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.ModItems;
import com.povosdomundo.invocador.Invocador;
import com.povosdomundo.invocador.Orbe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** O Invocador flutua, e as tres orbes giram em volta dele. Quando conjura, elas sobem e se juntam acima das maos. */
public class InvocadorRenderer extends RaceRenderer<Invocador> {

    public InvocadorRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, "invocador", 1, 1.4F);
    }

    @Override
    public void render(Invocador boss, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        float idade = boss.tickCount + parcial;
        pose.pushPose();
        if (!boss.isDeadOrDying()) pose.translate(0.0F, 0.16F + Mth.sin(idade * 0.08F) * 0.10F, 0.0F);
        super.render(boss, giro, parcial, pose, buffer, luz);
        if (!boss.isInvisible() && !boss.isDeadOrDying()) {
            float junta = boss.junta(parcial);
            for (int i = 0; i < 3; i++) {
                float a = idade * 0.09F + i * Mth.TWO_PI / 3.0F, raio = Mth.lerp(junta, 1.20F, 0.55F);
                pose.pushPose();
                pose.translate(Mth.cos(a) * raio, Mth.lerp(junta, 1.75F, 3.35F) + Mth.sin(idade * 0.11F + i * 2.1F) * 0.12F, Mth.sin(a) * raio);
                orbe(boss.orbe(i), 0.55F + junta * 0.15F, idade, pose, buffer, entityRenderDispatcher);
                pose.popPose();
            }
        }
        pose.popPose();
    }

    static Item item(Orbe o) {
        return switch (o) {
            case QUAS -> ModItems.ORBE_QUAS.get();
            case WEX -> ModItems.ORBE_WEX.get();
            case EXORT -> ModItems.ORBE_EXORT.get();
        };
    }

    /** A figura da orbe, sempre de frente para quem olha, com uma bola de luz em volta. */
    static void orbe(Orbe o, float tamanho, float idade, PoseStack pose, MultiBufferSource buffer, EntityRenderDispatcher camera) {
        pose.pushPose();
        pose.mulPose(camera.cameraOrientation());
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.scale(tamanho, tamanho, tamanho);
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(new ItemStack(item(o)), ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffer, mc.level, 0);
        pose.popPose();
        Luz.bola(Luz.brilho(buffer), pose, tamanho * (0.58F + Mth.sin(idade * 0.2F) * 0.05F), o.cor, 0.22F);
    }
}
