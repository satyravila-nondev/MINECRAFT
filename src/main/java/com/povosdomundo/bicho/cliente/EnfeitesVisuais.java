package com.povosdomundo.bicho.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.bicho.Bichos;
import com.povosdomundo.bicho.BichosConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Espalha os enfeites visuais em volta do jogador: olha tres lugares por tick e respeita um teto de cada tipo.
 * Segue a opcao de particulas do jogo (reduzidas: menos da metade; minimas: nenhum) e a config bichos.visuais.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class EnfeitesVisuais {

    public static final int BORBOLETAS = 12, VAGA_LUMES = 30, LIBELULAS = 6;

    private static final List<Particle> borboletas = new ArrayList<>(), vagaLumes = new ArrayList<>(), libelulas = new ArrayList<>(), bando = new ArrayList<>();
    private static ClientLevel ultimo;

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.player == null || mc.isPaused()) return;
        if (mc.level != ultimo || "0".equals(mc.particleEngine.countParticles())) {      // trocar de mundo (ou recarregar as texturas) apaga as particulas sem avisar
            ultimo = mc.level;
            for (var l : List.of(borboletas, vagaLumes, libelulas, bando)) l.clear();
        }
        double quanto = quanto(mc);
        if (quanto <= 0.0D) return;
        if (mc.player.tickCount % 10 == 0) for (var l : List.of(borboletas, vagaLumes, libelulas, bando)) l.removeIf(p -> !p.isAlive());
        long hora = mc.level.getDayTime() % 24000L;
        boolean dia = hora < 12300L || hora > 23300L, noite = hora > 12900L && hora < 23000L, chuva = mc.level.isRaining();
        if (chuva) return;
        for (int i = 0; i < 3; i++) lugar(mc, dia, noite, quanto);
        if (dia && bando.isEmpty() && mc.level.random.nextInt(1800) == 0 && mc.level.dimensionType().natural() && mc.level.getBrightness(LightLayer.SKY, mc.player.blockPosition()) > 13) passarBando(mc);
    }

    /** De 0 a 2: a opcao de particulas do jogo vezes a config. */
    private static double quanto(Minecraft mc) {
        double jogo = switch (mc.options.particles().get()) {
            case ALL -> 1.0D;
            case DECREASED -> 0.4D;
            case MINIMAL -> 0.0D;
        };
        return jogo * BichosConfig.numero(BichosConfig.VISUAIS, 100) / 100.0D;
    }

    private static void lugar(Minecraft mc, boolean dia, boolean noite, double quanto) {
        ClientLevel mundo = mc.level;
        RandomSource r = mundo.random;
        boolean faltaDia = borboletas.size() < BORBOLETAS * quanto || libelulas.size() < LIBELULAS * quanto, faltaNoite = vagaLumes.size() < VAGA_LUMES * quanto;
        if (!(dia && faltaDia || noite && faltaNoite)) return;
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(mc.player.getBlockX() + r.nextInt(45) - 22, mc.player.getBlockY() + r.nextInt(9) - 2, mc.player.getBlockZ() + r.nextInt(45) - 22);
        var bioma = mundo.getBiome(p);
        boolean borboleta = dia && borboletas.size() < BORBOLETAS * quanto && bioma.is(Bichos.COM_BORBOLETAS), libelula = dia && libelulas.size() < LIBELULAS * quanto && bioma.is(Bichos.COM_LIBELULAS),
                lume = noite && faltaNoite && bioma.is(Bichos.COM_VAGA_LUMES);
        if (!borboleta && !libelula && !lume) return;
        BlockState aqui = mundo.getBlockState(p);
        if (!aqui.isAir()) return;
        for (int i = 0; i < 7 && aqui.isAir(); i++) aqui = mundo.getBlockState(p.move(0, -1, 0));      // desce ate o chao
        if (aqui.isAir() || mundo.getBrightness(LightLayer.SKY, p.above()) < 8) return;
        double x = p.getX() + 0.5D, y = p.getY() + 1.0D, z = p.getZ() + 0.5D;
        if (lume) {
            if (r.nextInt(3) == 0) soltar(mc, Bichos.VAGA_LUME.get(), vagaLumes, x, y + 0.3D + r.nextDouble() * 1.2D, z, 0.0D, 0.0D);
        } else if (libelula && aqui.getFluidState().is(FluidTags.WATER)) {
            soltar(mc, Bichos.LIBELULA.get(), libelulas, x, y + 0.4D, z, r.nextInt(3), 0.0D);
        } else if (borboleta) {      // muito mais onde tem flor
            boolean flor = aqui.is(BlockTags.FLOWERS);
            if (!flor && (r.nextInt(12) != 0 || !aqui.getFluidState().isEmpty())) return;
            soltar(mc, Bichos.BORBOLETA.get(), borboletas, x, flor ? y : y + 0.6D, z, bioma.is(Bichos.COM_BORBOLETAS_AZUIS) && r.nextInt(4) != 0 ? 3.0D : r.nextInt(5), 0.0D);
        }
    }

    private static void soltar(Minecraft mc, SimpleParticleType tipo, List<Particle> lista, double x, double y, double z, double dx, double dz) {
        Particle p = mc.particleEngine.createParticle(tipo, x, y, z, dx, 0.0D, dz);
        if (p != null) lista.add(p);
    }

    /** Um V de aves cruzando o ceu, longe e alto. */
    private static void passarBando(Minecraft mc) {
        passarBando(mc, mc.level.random.nextDouble() * Math.PI * 2.0D, 210.0D);
    }

    /** a: para onde vao; antes: quantos ticks faltam para passarem perto do jogador. */
    public static void passarBando(Minecraft mc, double a, double antes) {
        RandomSource r = mc.level.random;
        double vx = Math.cos(a) * 0.30D, vz = Math.sin(a) * 0.30D, lado = (r.nextBoolean() ? 1 : -1) * (18.0D + r.nextDouble() * 25.0D);
        double x = mc.player.getX() - vx * antes - Math.sin(a) * lado, z = mc.player.getZ() - vz * antes + Math.cos(a) * lado, y = mc.player.getY() + 28.0D + r.nextDouble() * 12.0D;
        int quantas = 5 + r.nextInt(5);
        for (int i = 0; i < quantas; i++) {
            double atras = (i + 1) / 2 * 2.2D, abre = (i % 2 == 0 ? 1 : -1) * (i + 1) / 2 * 1.9D;
            soltar(mc, Bichos.BANDO.get(), bando, x - Math.cos(a) * atras - Math.sin(a) * abre, y + r.nextDouble() * 0.5D, z - Math.sin(a) * atras + Math.cos(a) * abre, vx, vz);
        }
    }

    /** Para o filme e a medicao de desempenho: enche ate o teto em volta do jogador, em qualquer bioma: os de dia, os de noite ou todos. */
    public static void encher(Minecraft mc, boolean dia, boolean noite) {
        RandomSource r = mc.level.random;
        for (int i = 0; dia && i < BORBOLETAS; i++) soltar(mc, Bichos.BORBOLETA.get(), borboletas, mc.player.getX() + r.nextInt(9) - 4, mc.player.getY() + 0.4D, mc.player.getZ() + 3 + r.nextInt(6), i % 5, 0.0D);
        for (int i = 0; dia && i < LIBELULAS; i++) soltar(mc, Bichos.LIBELULA.get(), libelulas, mc.player.getX() + r.nextInt(9) - 4, mc.player.getY() + 0.7D, mc.player.getZ() + 3 + r.nextInt(6), i % 3, 0.0D);
        for (int i = 0; noite && i < VAGA_LUMES; i++) soltar(mc, Bichos.VAGA_LUME.get(), vagaLumes, mc.player.getX() + r.nextInt(13) - 6, mc.player.getY() + r.nextDouble() * 1.5D, mc.player.getZ() + 3 + r.nextInt(8), 0.0D, 0.0D);
    }

    private EnfeitesVisuais() {}
}
