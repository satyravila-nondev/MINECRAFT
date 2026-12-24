package com.povosdomundo.vila.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.vila.Construcao;
import com.povosdomundo.vila.Planta;
import com.povosdomundo.vila.RedeVila;
import com.povosdomundo.vila.Terreno;
import com.povosdomundo.vila.Vilas;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.List;

/** Escolher o lugar: a construcao aparece transparente onde o jogador olha, verde se cabe e vermelha se nao. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SombraCliente {

    private static final double ALCANCE = 48.0D;

    @Nullable
    private static Construcao oque;
    private static BlockPos marco = BlockPos.ZERO;
    private static int raio, giro;
    private static List<BoundingBox> obras = List.of();
    @Nullable
    private static Level mundo;
    @Nullable
    private static BlockPos canto;
    @Nullable
    private static String motivo;
    private static int espera;

    static void comecar(Construcao c, BlockPos marcoDaVila, int raioDaVila, List<BoundingBox> prontas) {
        oque = c;
        marco = marcoDaVila;
        raio = raioDaVila;
        obras = prontas;
        giro = 0;
        espera = 0;
        canto = null;
        mundo = Minecraft.getInstance().level;
    }

    static void parar() {
        if (oque == null) return;
        oque = null;
        canto = null;
        mundo = null;
        var gui = Minecraft.getInstance().gui;
        gui.setOverlayMessage(Component.empty(), false);
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || oque == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.level != mundo || !mc.player.isAlive()) {
            parar();
            return;
        }
        BlockPos antes = canto;
        canto = mirar(mc);
        // conferir o terreno custa: so quando a sombra anda, ou de meio em meio segundo
        if (canto != null && (!canto.equals(antes) || --espera <= 0)) {
            espera = 10;
            motivo = Terreno.problema(mc.level, Planta.de(oque, giro), canto, marco, raio, obras);
        }
        mc.gui.setOverlayMessage(canto != null && motivo != null ? Vilas.texto(motivo).withStyle(ChatFormatting.RED) : Vilas.texto("sombra"), false);
    }

    /** O bloco do chao para onde o jogador olha vira o meio da construcao. */
    @Nullable
    private static BlockPos mirar(Minecraft mc) {
        HitResult r = mc.player.pick(ALCANCE, 1.0F, false);
        if (r.getType() != HitResult.Type.BLOCK) return null;
        BlockPos alvo = ((BlockHitResult) r).getBlockPos();
        while (alvo.getY() > mc.level.getMinBuildHeight() && Terreno.sai(mc.level, alvo)) alvo = alvo.below();      // atravessa mato e arvore ate o chao
        Planta p = Planta.de(oque, giro);
        return alvo.offset(-p.largura / 2, 0, -p.fundo / 2);
    }

    @SubscribeEvent
    public static void aoClicar(InputEvent.InteractionKeyMappingTriggered event) {
        if (oque == null || event.isPickBlock()) return;
        event.setCanceled(true);
        event.setSwingHand(false);
        Minecraft mc = Minecraft.getInstance();
        if (event.isAttack()) {
            som(mc, 1.4F);
            if (mc.player != null && mc.player.isSecondaryUseActive()) {
                parar();
                return;
            }
            giro = giro + 1 & 3;
            canto = null;
        } else if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && canto != null) {
            if (motivo != null) {
                som(mc, 0.6F);
                return;
            }
            som(mc, 1.0F);
            RedeVila.mandar(new RedeVila.Lugar(marco, oque, canto, giro));
            parar();
        }
    }

    private static void som(Minecraft mc, float tom) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, tom));
    }

    @SubscribeEvent
    public static void aoDesenhar(RenderLevelStageEvent event) {
        if (oque == null || canto == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 olho = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-olho.x, -olho.y, -olho.z);
        PlantaNaTela.sombra(pose, mc.renderBuffers().bufferSource(), Planta.de(oque, giro), canto, motivo == null ? 0xA0FFB0 : 0xFF6A5A, 0.55F);
        pose.popPose();
    }

    private SombraCliente() {}
}
