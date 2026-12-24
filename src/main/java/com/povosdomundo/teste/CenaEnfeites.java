package com.povosdomundo.teste;

import com.mojang.logging.LogUtils;
import com.povosdomundo.bicho.Bichos;
import com.povosdomundo.bicho.BichosConfig;
import com.povosdomundo.bicho.Enfeite;
import com.povosdomundo.bicho.cliente.EnfeitesVisuais;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.function.Consumer;

/** Um campinho com flores, lago e arvore: filma os enfeites de dia e de noite e mede o peso deles, alternando com e sem. */
final class CenaEnfeites {

    private static final int X = 3100, Z = 3100, FASES = 8, FASE = 140, FOLGA = 40, MEDE = 420;
    private static int t, y;
    private static long quadros, soma, anterior;

    /** Chamado a cada tick; verdadeiro quando acabou. */
    static boolean tick(Minecraft mc, Consumer<Consumer<ServerPlayer>> servidor) {
        t++;
        if (t == 1) {
            mc.options.framerateLimit().set(260);
            mc.options.enableVsync().set(false);
            servidor.accept(CenaEnfeites::montar);
        }
        if (t == 80) servidor.accept(p -> soltar(p, 2));
        if (t == 60) for (int i = 0; i < 3; i++) EnfeitesVisuais.passarBando(mc, 0.0D, 90.0D);
        if (t == 90) EnfeitesVisuais.encher(mc, true, false);
        if (t >= 100 && t < 220 && t % 2 == 0) CapturasCliente.foto(String.format("mundo_dia_%02d", (t - 100) / 2));
        if (t == 150) servidor.accept(p -> p.serverLevel().getEntitiesOfClass(Enfeite.class, area()).forEach(Enfeite::decolar));
        if (t == 225) servidor.accept(p -> p.serverLevel().setDayTime(17500L));
        if (t == 250) {
            mc.particleEngine.setLevel(mc.level);
            EnfeitesVisuais.encher(mc, false, true);
        }
        if (t >= 300 && t < 360 && t % 2 == 0) CapturasCliente.foto(String.format("mundo_noite_%02d", (t - 300) / 2));
        if (t == MEDE - 40) servidor.accept(p -> p.serverLevel().setDayTime(6000L));
        int n = t - MEDE;
        if (n < 0) return false;
        int fase = n / FASE, resto = n % FASE;
        if (fase >= FASES) return true;
        boolean com = fase % 2 == 1;
        if (resto == 0) {
            servidor.accept(p -> {
                p.serverLevel().getEntitiesOfClass(Mob.class, area()).forEach(Mob::discard);
                if (com) soltar(p, 3);
            });
            mc.particleEngine.setLevel(mc.level);
            BichosConfig.VISUAIS.set(com ? 100 : 0);      // sem: nem os que nascem sozinhos
            if (com) EnfeitesVisuais.encher(mc, true, true);
        }
        if (resto == FOLGA) quadros = soma = 0L;
        if (resto == FASE - 1) {
            LogUtils.getLogger().info("PESO|tela|{}|{} ms por quadro|{} quadros|servidor {} ms por tick|{} particulas", com ? "com" : "sem", String.format("%.3f", soma / 1.0E6D / Math.max(1L, quadros)), quadros,
                    String.format("%.3f", mc.getSingleplayerServer().getAverageTickTime()), mc.particleEngine.countParticles());
        }
        return false;
    }

    /** Os de terra firme soltos no campinho, e depois o bando passando no ceu. */
    static boolean terra(Minecraft mc, Consumer<Consumer<ServerPlayer>> servidor) {
        t++;
        if (t == 1) servidor.accept(CenaEnfeites::montar);
        if (t == 60) servidor.accept(p -> {
            ServerLevel m = p.serverLevel();
            var tipos = java.util.Arrays.stream(Bichos.Especie.values()).filter(e -> e.ordinal() >= Bichos.Especie.MICO.ordinal() && e.ordinal() <= Bichos.Especie.TSURU.ordinal()).toList();
            for (int i = 0; i < tipos.size() * 2; i++) {
                var e = tipos.get(i % tipos.size());
                var b = e.tipo.get().create(m);
                double x = X - 6.0D + (i % 9) * 1.6D, z = Z + 5.0D + i / 9 * 4.0D;
                b.moveTo(x, m.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)), z, i * 47.0F, 0.0F);
                m.addFreshEntity(b);
            }
        });
        if (t >= 80 && t < 200 && t % 2 == 0) CapturasCliente.foto(String.format("campo_%02d", (t - 80) / 2));
        if (t == 200) servidor.accept(p -> p.teleportTo(p.serverLevel(), X + 0.5D, y + 0.8D, Z + 0.2D, 0.0F, -32.0F));
        if (t == 205) for (int i = 0; i < 4; i++) EnfeitesVisuais.passarBando(mc, 0.0D, 110.0D);
        if (t >= 280 && t < 350 && t % 2 == 0) CapturasCliente.foto(String.format("ceu_%02d", (t - 280) / 2));
        return t > 355;
    }

    /** Um aquario: os do oceano nadando, filmados de dentro da agua, e as focas na beira. */
    static boolean mar(Minecraft mc, Consumer<Consumer<ServerPlayer>> servidor) {
        t++;
        if (t == 1) servidor.accept(p -> {
            montar(p);
            ServerLevel m = p.serverLevel();
            for (BlockPos q : BlockPos.betweenClosed(X - 13, y - 1, Z - 5, X + 13, y + 8, Z + 24)) {
                boolean parede = Math.abs(q.getX() - X) == 13 || q.getZ() == Z - 5 || q.getZ() == Z + 24, fundo = q.getY() == y - 1;
                m.setBlock(q, (parede ? Blocks.BARRIER : fundo ? Blocks.SAND : Blocks.WATER).defaultBlockState(), 18);
                if (q.getY() == y && !parede && Math.floorMod(q.getX() * 13 + q.getZ() * 7, 5) == 0) m.setBlock(q, Blocks.SEAGRASS.defaultBlockState(), 18);
            }
            for (BlockPos q : BlockPos.betweenClosed(X - 5, y + 8, Z + 8, X + 5, y + 8, Z + 16)) m.setBlock(q, Blocks.PACKED_ICE.defaultBlockState(), 18);
            p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 6000, 0, false, false));
            p.teleportTo(m, X + 0.5D, y + 2.0D, Z - 3.0D, 0.0F, 0.0F);
        });
        if (t == 60) servidor.accept(p -> {
            ServerLevel m = p.serverLevel();
            for (var e : Bichos.Especie.values()) {
                boolean foca = e == Bichos.Especie.FOCA;
                for (int i = 0; i < (e.mar() || foca ? e == Bichos.Especie.TUBARAO ? 1 : 3 : 0); i++) {
                    var b = e.tipo.get().create(m);
                    b.moveTo(X - 4.0D + i * 4.0D, foca ? y + 9.0D : y + 1.0D + i * 1.4D, Z + (foca ? 12.0D : 3.0D + e.ordinal() % 4 * 2.0D), i * 70.0F, 0.0F);
                    m.addFreshEntity(b);
                }
            }
        });
        if (t >= 110 && t < 250 && t % 2 == 0) CapturasCliente.foto(String.format("aquario_%02d", (t - 110) / 2));
        if (t == 250) servidor.accept(p -> p.teleportTo(p.serverLevel(), X + 0.5D, y + 9.4D, Z + 5.0D, 0.0F, 14.0F));
        if (t >= 270 && t < 350 && t % 2 == 0) CapturasCliente.foto(String.format("gelo_%02d", (t - 270) / 2));
        return t > 355;
    }

    /** Uma clareira no Nether e uma ilha solta no End, para ver os de la no proprio lugar, inclusive a mariposa voando em cima do vazio. */
    static boolean fora(Minecraft mc, Consumer<Consumer<ServerPlayer>> servidor) {
        t++;
        if (t == 1) servidor.accept(p -> {
            ServerLevel m = clareira(p, net.minecraft.world.level.Level.NETHER, 60, 13, 24);
            for (BlockPos q : BlockPos.betweenClosed(X - 13, 59, Z - 3, X + 13, 59, Z + 24)) {
                int faixa = Math.floorDiv(q.getX() - X + 13, 7);
                m.setBlock(q, (faixa == 0 ? Blocks.NETHERRACK : faixa == 1 ? Blocks.SOUL_SAND : faixa == 2 ? Blocks.CRIMSON_NYLIUM : Blocks.WARPED_NYLIUM).defaultBlockState(), 18);
                if (faixa >= 2 && Math.floorMod(q.getX() * 13 + q.getZ() * 7, 6) == 0) m.setBlock(q.above(), (faixa == 2 ? Blocks.CRIMSON_ROOTS : Blocks.WARPED_ROOTS).defaultBlockState(), 18);
            }
        });
        if (t == 100) servidor.accept(p -> {
            ServerLevel m = p.serverLevel();
            for (int i = 0; i < 3; i++) {
                solto(m, Bichos.Especie.BESOURO_BRASA, X - 9.0D + i, 60, Z + 4.0D + i * 3.0D, i);
                if (i < 2) solto(m, Bichos.Especie.VERME_OSSOS, X - 3.0D + i * 2.0D, 60, Z + 6.0D + i * 4.0D, i);
                for (int k = 0; k < 2; k++) ((Enfeite) solto(m, Bichos.Especie.COGUMELO, X + 3.0D + k * 6.0D, 60, Z + 4.0D + i * 3.0D, i)).cor(2 + k);
            }
        });
        if (t >= 130 && t < 250 && t % 2 == 0) CapturasCliente.foto(String.format("inferno_%02d", (t - 130) / 2));
        if (t == 252) servidor.accept(p -> {
            ServerLevel m = clareira(p, net.minecraft.world.level.Level.END, 70, 16, 24);
            for (BlockPos q : BlockPos.betweenClosed(X - 8, 67, Z - 3, X + 8, 69, Z + 14)) if (Math.hypot(q.getX() - X, q.getZ() - Z - 6) < 6.0D + (q.getY() - 67)) m.setBlock(q, Blocks.END_STONE.defaultBlockState(), 18);
        });
        if (t == 340) servidor.accept(p -> {
            for (int i = 0; i < 6; i++) solto(p.serverLevel(), Bichos.Especie.MARIPOSA, X - 4.0D + i * 1.6D, 70, Z + 4.0D + i % 3 * 2.0D, i);
        });
        if (t == 400) servidor.accept(p -> p.serverLevel().getEntitiesOfClass(Enfeite.class, area()).forEach(Enfeite::decolar));
        if (t >= 360 && t < 540 && t % 2 == 0) CapturasCliente.foto(String.format("fim_%02d", (t - 360) / 2));
        if (t == 545) servidor.accept(p -> {
            var vivas = p.serverLevel().getEntitiesOfClass(Enfeite.class, area());
            LogUtils.getLogger().info("PESO|mariposas no End|{} de 6|altura {}", vivas.size(), vivas.stream().map(b -> String.format("%.0f", b.getY())).toList());
        });
        if (t == 550) servidor.accept(p -> p.teleportTo(p.server.overworld(), X + 0.5D, 100.0D, Z + 0.5D, 0.0F, 0.0F));
        return t > 640;
    }

    private static ServerLevel clareira(ServerPlayer p, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> onde, int piso, int largo, int fundo) {
        ServerLevel m = p.server.getLevel(onde);
        p.setGameMode(GameType.SPECTATOR);
        for (BlockPos q : BlockPos.betweenClosed(X - largo, piso - 1, Z - 4, X + largo, piso + 9, Z + fundo)) m.setBlock(q, Blocks.AIR.defaultBlockState(), 18);
        for (int x = -largo; x <= largo; x += 4) for (int z = 0; z <= fundo; z += 4) m.setBlock(new BlockPos(X + x, piso + 5, Z + z), Blocks.LIGHT.defaultBlockState(), 18);
        m.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, p.server);
        m.getEntitiesOfClass(Mob.class, new AABB(new BlockPos(X, piso, Z)).inflate(60.0D)).forEach(Mob::discard);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 6000, 0, false, false));
        p.teleportTo(m, X + 0.5D, piso + 1.0D, Z - 1.0D, 0.0F, 12.0F);
        return m;
    }

    private static Mob solto(ServerLevel m, Bichos.Especie e, double x, double y, double z, int i) {
        Mob b = e.tipo.get().create(m);
        b.moveTo(x, y, z, i * 70.0F, 0.0F);
        m.addFreshEntity(b);
        return b;
    }

    static void quadro() {
        long agora = System.nanoTime();
        if (anterior != 0L) {
            soma += agora - anterior;
            quadros++;
        }
        anterior = agora;
    }

    private static AABB area() {
        return new AABB(X - 60, -64, Z - 60, X + 60, 300, Z + 60);
    }

    private static void montar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        p.setGameMode(GameType.SPECTATOR);
        m.setDayTime(6000L);
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) m.getChunk((X >> 4) + dx, (Z >> 4) + dz);
        y = m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z);
        m.getEntitiesOfClass(Mob.class, area()).forEach(Mob::discard);
        List<Block> flores = List.of(Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.AZURE_BLUET, Blocks.ALLIUM);
        for (int dx = -14; dx <= 14; dx++) for (int dz = -2; dz <= 22; dz++) {
            BlockPos chao = new BlockPos(X + dx, y - 1, Z + dz);
            boolean lago = Math.hypot(dx + 7, dz - 9) < 3.6D;
            m.setBlock(chao, (lago ? Blocks.WATER : Blocks.GRASS_BLOCK).defaultBlockState(), 2);
            if (lago) m.setBlock(chao.below(), Blocks.CLAY.defaultBlockState(), 2);
            else if (Math.floorMod(dx * 31 + dz * 17 + dx * dz, 9) == 0) m.setBlock(chao.above(), flores.get(Math.floorMod(dx + dz * 3, 5)).defaultBlockState(), 2);
            else if (Math.floorMod(dx * 13 + dz * 7, 4) == 0 && dz > 7) m.setBlock(chao.above(), Blocks.GRASS.defaultBlockState(), 2);
        }
        BlockPos tronco = new BlockPos(X + 6, y, Z + 11);
        for (BlockPos f : BlockPos.betweenClosed(tronco.offset(-2, 3, -2), tronco.offset(2, 5, 2))) if (f.distManhattan(tronco.above(4)) < 5) m.setBlock(f, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 2);
        for (int i = 0; i < 4; i++) m.setBlock(tronco.above(i), Blocks.OAK_LOG.defaultBlockState(), 2);
        for (int i = 0; i < 3; i++) m.setBlock(new BlockPos(X - 1, y + i, Z + 14), Blocks.OAK_FENCE.defaultBlockState(), 2);
        p.teleportTo(m, X + 0.5D, y + 0.8D, Z + 0.2D, 0.0F, 6.0F);
    }

    private static void soltar(ServerPlayer p, int cada) {
        ServerLevel m = p.serverLevel();
        for (var e : Bichos.Especie.values()) {
            if (!e.enfeite) continue;
            for (int i = 0; i < cada; i++) {
                Enfeite b = (Enfeite) e.tipo.get().create(m);
                double x = X + 0.5D + switch (e) {
                    case PASSARINHO -> 0.3D + i * 1.1D;
                    case COGUMELO -> -2.6D + i * 1.4D;
                    case GAIVOTA -> -7.0D + i * 1.6D;
                    default -> -1.0D + i * 7.0D;
                }, z = Z + 0.5D + switch (e) {
                    case PASSARINHO -> 3.4D + i * 0.7D;
                    case COGUMELO -> 5.0D;
                    case GAIVOTA -> 9.0D;
                    default -> 14.0D - i * 3.0D;
                };
                b.cor(i % e.variantes);
                b.moveTo(x, m.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)), z, Direction.NORTH.toYRot() + i * 50.0F, 0.0F);
                m.addFreshEntity(b);
            }
        }
    }

    private CenaEnfeites() {}
}
