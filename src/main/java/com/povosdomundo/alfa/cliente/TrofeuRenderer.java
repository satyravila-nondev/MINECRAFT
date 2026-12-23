package com.povosdomundo.alfa.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.alfa.TrofeuBlock;
import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A miniatura parada em cima do pedestal, com os olhos acesos do Alfa. */
public class TrofeuRenderer implements BlockEntityRenderer<TrofeuBlock.Trofeu> {

    private static final double TOPO = 7.0D / 16.0D;

    public TrofeuRenderer(BlockEntityRendererProvider.Context c) {}

    @Override
    public void render(TrofeuBlock.Trofeu t, float parcial, PoseStack pose, MultiBufferSource desenho, int luz, int cobertura) {
        if (t.miniatura == null) {
            LivingEntity nova = CriaturaNaTela.criar(t.especie);
            AttributeInstance a = nova == null ? null : nova.getAttribute(Alfas.TAMANHO.get());
            if (a == null) return;
            a.setBaseValue(1.02D);      // o bastante para acender os olhos
            nova.setYRot(0.0F);
            nova.yBodyRot = nova.yBodyRotO = nova.yHeadRot = nova.yHeadRotO = 0.0F;
            t.miniatura = nova;
        }
        if (!(t.miniatura instanceof LivingEntity e)) return;
        float alto = Math.max(e.getBbHeight(), e.getBbWidth() * 1.1F);
        if (e instanceof Montaria m) alto = Math.max(alto, m.alturaNaTela());
        float k = 0.62F / alto;
        pose.pushPose();
        pose.translate(0.5D, TOPO, 0.5D);
        pose.mulPose(Axis.YP.rotationDegrees(-t.getBlockState().getValue(TrofeuBlock.FACING).toYRot()));
        pose.scale(k, k, k);
        EntityRenderDispatcher todos = Minecraft.getInstance().getEntityRenderDispatcher();
        todos.setRenderShadow(false);
        todos.render(e, 0.0D, 0.0D, 0.0D, 0.0F, 0.0F, pose, desenho, luz);
        todos.setRenderShadow(true);
        pose.popPose();
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registro {
        @SubscribeEvent
        public static void aoRegistrar(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(TrofeuBlock.TIPO.get(), TrofeuRenderer::new);
        }
    }
}
