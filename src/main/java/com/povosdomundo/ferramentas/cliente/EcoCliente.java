package com.povosdomundo.ferramentas.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.LuzAtraves;
import com.povosdomundo.ferramentas.FerramentasConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.Tags;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Os minerios que responderam a Picareta do Eco, vistos atraves da pedra. A luz se espalha a partir de quem bateu. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class EcoCliente {

    private static final int LIMITE = 250;
    private static final double BLOCOS_POR_TICK = 0.8D;

    private record Achado(BlockPos pos, int cor, double longe) {}

    private static List<Achado> achados = List.of();
    private static Level mundo;
    private static long inicio;

    public static void ecoar(BlockPos centro) {
        mundo = Minecraft.getInstance().level;
        if (mundo == null) return;
        inicio = mundo.getGameTime();
        int r = FerramentasConfig.ECO_RAIO.get();
        List<Achado> lista = new ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(centro.offset(-r, -r, -r), centro.offset(r, r, r))) {
            double longe = Math.sqrt(p.distSqr(centro));
            if (longe > r) continue;
            BlockState b = mundo.getBlockState(p);
            if (b.is(Tags.Blocks.ORES)) lista.add(new Achado(p.immutable(), cor(b), longe));
        }
        lista.sort(Comparator.comparingDouble(Achado::longe));
        achados = lista.size() > LIMITE ? List.copyOf(lista.subList(0, LIMITE)) : lista;
    }

    private static int cor(BlockState b) {
        if (b.is(Tags.Blocks.ORES_DIAMOND)) return 0x4DE8E0;
        if (b.is(Tags.Blocks.ORES_EMERALD)) return 0x2FE36B;
        if (b.is(Tags.Blocks.ORES_GOLD)) return 0xFFD23C;
        if (b.is(Tags.Blocks.ORES_IRON)) return 0xE3B08C;
        if (b.is(Tags.Blocks.ORES_COPPER)) return 0xF08A4B;
        if (b.is(Tags.Blocks.ORES_REDSTONE)) return 0xFF3B30;
        if (b.is(Tags.Blocks.ORES_LAPIS)) return 0x4C74FF;
        if (b.is(Tags.Blocks.ORES_COAL)) return 0x8A8A92;
        if (b.is(Tags.Blocks.ORES_QUARTZ)) return 0xF2ECE2;
        if (b.is(Tags.Blocks.ORES_NETHERITE_SCRAP)) return 0xB0705A;
        return 0xC07CFF;
    }

    @SubscribeEvent
    public static void aoDesenhar(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || achados.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        double t = mc.level == null ? Double.MAX_VALUE : mc.level.getGameTime() - inicio + event.getPartialTick();
        double fim = FerramentasConfig.ECO_SEGUNDOS.get() * 20.0D;
        if (mc.level != mundo || t > fim + 20.0D) {
            achados = List.of();
            mundo = null;
            return;
        }
        Vec3 olho = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-olho.x, -olho.y, -olho.z);
        var buffer = mc.renderBuffers().bufferSource();
        var v = LuzAtraves.buffer(buffer);
        for (Achado a : achados) {
            double desde = t - a.longe / BLOCOS_POR_TICK;
            if (desde < 0.0D || mc.level.getBlockState(a.pos).isAir()) continue;
            float alfa = (float) (Math.min(1.0D, desde / 3.0D) * Math.min(1.0D, (fim + 20.0D - t) / 20.0D));
            LuzAtraves.arestas(v, pose.last().pose(), a.pos, a.cor, alfa);
        }
        LuzAtraves.fechar(buffer);
        pose.popPose();
    }

    private EcoCliente() {}
}
