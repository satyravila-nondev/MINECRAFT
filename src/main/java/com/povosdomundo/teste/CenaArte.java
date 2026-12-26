package com.povosdomundo.teste;

import com.mojang.logging.LogUtils;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.portal.Arena;
import com.povosdomundo.portal.Chamado;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Fotos para o fundo da tela inicial: cria um mundo normal, viaja ate cada cidade e fotografa, sem mao nem barra.
 * gradlew runClient -Pcapturas=arte
 */
final class CenaArte {

    /** cidade, comeco do nome dos guerreiros, hora das fotos de longe, hora das fotos de perto */
    private record Lugar(String cidade, String povo, long longe, long perto) {}

    private static final List<Lugar> LUGARES = List.of(
            new Lugar("cidade_orc", "ORC", 12500L, 12250L),
            new Lugar("cidade_elfos", "ELFO", 1200L, 1500L),
            new Lugar("cidade_exilado", "EXILADO", 23300L, 13100L),
            new Lugar("cidade_goblin", "GOBLIN", 12700L, 12100L),
            new Lugar("cidade_anao", "ANAO", 400L, 1000L),
            new Lugar("cidade_kobold", "KOBOLD", 12600L, 1800L),
            new Lugar("cidade_lizardfolk", "LIZARDFOLK", 1000L, 12000L),
            new Lugar("cidade_morto", "MORTO", 13000L, 13050L));

    private record Passo(int espera, boolean terreno, Consumer<ServerPlayer> servidor, String foto) {}

    private static final List<Passo> PASSOS = new ArrayList<>();
    private static int passo = 0, espera = 0, esperouTerreno = 0;
    private static boolean criado = false;
    private static BoundingBox caixa;
    private static int cx, cz, chao;
    private static double raio;
    private static final List<Entity> elenco = new ArrayList<>();

    private static void ir(int espera, Consumer<ServerPlayer> a) { PASSOS.add(new Passo(espera, false, a, null)); }
    private static void viajar(Consumer<ServerPlayer> a) { PASSOS.add(new Passo(60, true, a, null)); }
    private static void foto(String nome) { PASSOS.add(new Passo(1, false, null, nome)); }

    static {
        if (false) for (Lugar l : LUGARES) {
            viajar(p -> achar(p, l));
            viajar(p -> medir(p, l));
            ir(10, p -> {
                p.serverLevel().setDayTime(l.perto());
                escolher(p.serverLevel());
            });
            for (int i = 0; i < 8; i++) {
                int n = i;
                ir(34, p -> elenco(p, l, n));
                foto(l.cidade() + "_elenco_" + i);
            }
            ir(1, p -> limparElenco());
        }
        ir(200, p -> {
            p.serverLevel().setDayTime(18000L);
            Arena.entrar(p);
        });
        ir(40, CenaArte::chefes);
        double[][] cam = {{0, 1.0, 10}, {0, 1.4, 11.5}, {1.5, 0.8, 10.5}, {0, 3.0, 13}};
        for (int c = 0; c < cam.length; c++) {
            double[] q = cam[c];
            ir(24, p -> olhar(p, Arena.CENTRO.getX() + 0.5D + q[0], Arena.CENTRO.getY() + 1 + q[1], Arena.CENTRO.getZ() - 4 + q[2], Arena.CENTRO.getX() + 0.5D, Arena.CENTRO.getY() + 3.4D, Arena.CENTRO.getZ() - 5));
            ir(8, p -> golpe());
            for (int i = 0; i < 4; i++) {
                foto("arena_" + c + "_" + i);
                ir(6, p -> { });
            }
            ir(30, p -> { });
        }
        ir(100, p -> {
            limparElenco();
            Arena.sair(p);
        });
        ir(100, CenaVisual::covil);
        ir(50, p -> CenaVisual.guardiao(p, false));
        foto("covil_0");
        ir(60, p -> p.teleportTo(p.serverLevel(), p.getX() + 3.0D, p.getY() + 0.8D, p.getZ() - 1.0D, 2.0F, -4.0F));
        foto("covil_1");
        ir(40, p -> p.teleportTo(p.serverLevel(), p.getX() - 6.0D, p.getY() - 0.4D, p.getZ() + 1.0D, -2.0F, -6.0F));
        foto("covil_2");
    }

    static void tick(Minecraft mc) {
        if (!criado) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            criado = true;
            mc.options.hideGui = true;
            mc.options.fov().set(58);
            mc.options.gamma().set(1.0D);
            mc.options.renderDistance().set(12);
            GameRules r = new GameRules();
            r.getRule(GameRules.RULE_DAYLIGHT).set(false, null);
            r.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, null);
            r.getRule(GameRules.RULE_ANNOUNCE_ADVANCEMENTS).set(false, null);
            mc.createWorldOpenFlows().createFreshLevel("arte", new LevelSettings("arte", GameType.SPECTATOR, false, Difficulty.NORMAL, true, r, WorldDataConfiguration.DEFAULT),
                    new WorldOptions(20261225L, true, false), WorldPresets::createNormalWorldDimensions);
            return;
        }
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
        if (mc.screen != null) mc.setScreen(null);
        mc.getToasts().clear();
        if (espera > 0) {
            espera--;
            return;
        }
        if (passo > 0 && PASSOS.get(passo - 1).terreno() && esperouTerreno++ < 1200 && !(esperouTerreno > 160 && mc.levelRenderer.hasRenderedAllChunks())) return;
        esperouTerreno = 0;
        if (passo >= PASSOS.size()) {
            mc.stop();
            return;
        }
        Passo q = PASSOS.get(passo++);
        espera = q.espera();
        if (q.foto() != null) CapturasCliente.foto(q.foto());
        if (q.servidor() != null) {
            var id = mc.player.getUUID();
            mc.getSingleplayerServer().execute(() -> {
                try {
                    q.servidor().accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id));
                } catch (Exception e) {
                    LogUtils.getLogger().error("ARTE erro", e);
                }
            });
        }
    }

    // ------------------------------------------------------------------ cidades
    private static void achar(ServerPlayer p, Lugar l) {
        ServerLevel m = p.server.overworld();
        p.setGameMode(GameType.SPECTATOR);
        m.setDayTime(l.longe());
        var chave = ResourceKey.create(Registries.STRUCTURE, new ResourceLocation(PovosDoMundo.MOD_ID, l.cidade()));
        var achou = m.getChunkSource().getGenerator().findNearestMapStructure(m, HolderSet.direct(m.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(chave)), BlockPos.ZERO, 100, false);
        LogUtils.getLogger().info("ARTE {} em {}", l.cidade(), achou == null ? null : achou.getFirst());
        if (achou == null) return;
        cx = achou.getFirst().getX();
        cz = achou.getFirst().getZ();
        p.teleportTo(m, cx, 170.0D, cz, 0.0F, 60.0F);
    }

    private static void medir(ServerPlayer p, Lugar l) {
        ServerLevel m = p.serverLevel();
        var e = m.registryAccess().registryOrThrow(Registries.STRUCTURE).get(new ResourceLocation(PovosDoMundo.MOD_ID, l.cidade()));
        for (StructureStart s : m.structureManager().startsForStructure(SectionPos.of(new BlockPos(cx, 70, cz)), e)) caixa = s.getBoundingBox();
        cx = (caixa.minX() + caixa.maxX()) / 2;
        cz = (caixa.minZ() + caixa.maxZ()) / 2;
        raio = Math.max(caixa.getXSpan(), caixa.getZSpan()) / 2.0D;
        chao = altura(m, cx, cz);
        LogUtils.getLogger().info("ARTE {} caixa {} chao {}", l.cidade(), caixa, chao);
        p.teleportTo(m, cx, chao + 50.0D, cz, 0.0F, 60.0F);
    }

    private static int altura(ServerLevel m, double x, double z) {
        return m.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
    }

    private static void olhar(ServerPlayer p, double x, double y, double z, double ax, double ay, double az) {
        double dx = ax - x, dy = ay - y, dz = az - z;
        p.teleportTo(p.serverLevel(), x, y - p.getEyeHeight(), z, (float) Math.toDegrees(Math.atan2(-dx, dz)), (float) -Math.toDegrees(Math.atan2(dy, Math.hypot(dx, dz))));
    }

    private static void deLonge(ServerPlayer p, double graus, double longe, double alto) {
        double g = Math.toRadians(graus), x = cx + Math.cos(g) * raio * longe, z = cz + Math.sin(g) * raio * longe;
        olhar(p, x, Math.max(altura(p.serverLevel(), x, z) + 4.0D, chao + raio * alto), z, cx, chao + 3.0D, cz);
    }

    private static void limparElenco() {
        elenco.forEach(Entity::discard);
        elenco.clear();
    }

    private static final double[][] MARCAS = {{5.4D, 3.3D}, {5.4D, -3.5D}, {7.4D, -6.0D}, {8.2D, 6.2D}, {9.6D, -4.2D}};      // frente, lado
    private static final List<double[]> PONTOS = new ArrayList<>();

    /** Os 8 melhores pontos em volta e dentro da cidade: chao plano e seco, elenco a vista e a cidade aparecendo no fundo. */
    private static void escolher(ServerLevel m) {
        List<double[]> todos = new ArrayList<>();
        for (int graus = 0; graus < 360; graus += 10) for (double t = 0.35D; t <= 1.45D; t += 0.08D) {
            double g = Math.toRadians(graus), x = cx + Math.cos(g) * raio * t, z = cz + Math.sin(g) * raio * t, h = altura(m, x, z), nota = 0.0D;
            if (molhado(m, x, z)) continue;
            Vec3 olho = new Vec3(x, h + 1.6D, z);
            if (!livre(m, olho, olho.add(0.0D, 6.0D, 0.0D))) continue;
            for (double[] q : MARCAS) {
                double ex = x - Math.cos(g) * q[0] - Math.sin(g) * q[1], ez = z - Math.sin(g) * q[0] + Math.cos(g) * q[1], eh = altura(m, ex, ez);
                nota += Math.abs(eh - h) * 2.0D + (molhado(m, ex, ez) ? 5.0D : 0.0D);
                if (Math.abs(eh - h) > 2.0D) nota += 8.0D;
                if (!livre(m, olho, new Vec3(ex, eh + 0.5D, ez)) || !livre(m, olho, new Vec3(ex, eh + 1.7D, ez))) nota += 8.0D;
            }
            for (int s = -10; s <= 10; s += 5) {      // o fundo: nem parede no nariz nem campo vazio
                Vec3 longe = new Vec3(x - Math.cos(g) * 26.0D - Math.sin(g) * s, h + 5.0D, z - Math.sin(g) * 26.0D + Math.cos(g) * s);
                var bate = m.clip(new ClipContext(olho, longe, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, null));
                double d = bate.getLocation().distanceTo(olho);
                nota += d < 11.0D ? 5.0D : bate.getType() == HitResult.Type.MISS ? 1.2D : 0.0D;
            }
            todos.add(new double[]{nota, g, x, z, h});
        }
        todos.sort(java.util.Comparator.comparingDouble(q -> q[0]));
        PONTOS.clear();
        for (double[] q : todos) if (PONTOS.size() < 8 && PONTOS.stream().noneMatch(o -> Math.hypot(o[2] - q[2], o[3] - q[3]) < 9.0D)) PONTOS.add(q);
        LogUtils.getLogger().info("ARTE notas {}", PONTOS.stream().map(q -> String.format("%.1f", q[0])).toList());
    }

    private static boolean livre(ServerLevel m, Vec3 de, Vec3 ate) {
        return m.clip(new ClipContext(de, ate, ClipContext.Block.VISUAL, ClipContext.Fluid.ANY, null)).getType() == HitResult.Type.MISS;
    }

    private static boolean molhado(ServerLevel m, double x, double z) {
        return !m.getFluidState(BlockPos.containing(x, altura(m, x, z) - 1.0D, z)).isEmpty();
    }

    /** O Campeao e os guerreiros na frente da camera, com a cidade atras; o meio fica livre para os botoes. */
    private static void elenco(ServerPlayer p, Lugar l, int n) {
        limparElenco();
        ServerLevel m = p.serverLevel();
        double[] ponto = PONTOS.get(n);
        double g = ponto[1], x = ponto[2], z = ponto[3], h = ponto[4];
        List<EntityType<? extends Mob>> quem = new ArrayList<>();
        quem.add(ModEntities.CHAMPIONS.get(ChampionType.valueOf("CAMPEAO_" + l.povo())).get());
        for (WarriorType w : WarriorType.values()) if (w.name().startsWith(l.povo() + "_")) quem.add(ModEntities.WARRIORS.get(w).get());
        for (int i = 0; i < quem.size() && i < MARCAS.length; i++) {
            double ex = x - Math.cos(g) * MARCAS[i][0] - Math.sin(g) * MARCAS[i][1], ez = z - Math.sin(g) * MARCAS[i][0] + Math.cos(g) * MARCAS[i][1];
            Mob b = quem.get(i).create(m);
            float giro = (float) Math.toDegrees(Math.atan2(-(x - ex), z - ez)) + (MARCAS[i][1] > 0 ? 14.0F : -14.0F);
            b.moveTo(ex, altura(m, ex, ez), ez, giro, 0.0F);
            b.finalizeSpawn(m, m.getCurrentDifficultyAt(b.blockPosition()), MobSpawnType.COMMAND, null, null);
            b.setNoAi(true);
            b.setYBodyRot(giro);
            b.setYHeadRot(giro);
            m.addFreshEntity(b);
            elenco.add(b);
        }
        olhar(p, x, h + 1.5D, z, x - Math.cos(g) * 10.0D, h + 2.6D, z - Math.sin(g) * 10.0D);
    }

    // ------------------------------------------------------------------ arena
    private static void chefes(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        for (Entity e : m.getEntitiesOfClass(Entity.class, new AABB(Arena.CENTRO).inflate(90.0D), e -> !(e instanceof Player))) e.discard();
        double[] x = {-4.4D, 4.4D, -7.8D, 7.8D, 0.0D}, z = {0.4D, 0.4D, 0.6D, 0.6D, -2.0D};      // no meio, atras dos botoes, so a coroa do Lich
        for (int i = 0; i < 5; i++) {
            BossDaArena b = Chamado.chamar(m, i + 1);
            campo(b, "despertando", 0);
            ((ServerBossEvent) campo(b, "barra", null)).setVisible(false);
            b.setNoAi(true);
            float giro = (float) (x[i] * 3.0D);
            b.moveTo(Arena.CENTRO.getX() + 0.5D + x[i], Arena.CENTRO.getY() + 1.0D, Arena.CENTRO.getZ() - 4.0D + z[i], giro, 0.0F);
            b.setYBodyRot(giro);
            b.setYHeadRot(giro);
            elenco.add(b);
        }
    }

    private static void golpe() {
        for (Entity e : elenco) e.level().broadcastEntityEvent(e, Golpeador.EVENTO_ESPECIAL);
    }

    private static Object campo(Object de, String nome, Object valor) {
        for (Class<?> c = de.getClass(); c != null; c = c.getSuperclass()) try {
            Field f = c.getDeclaredField(nome);
            f.setAccessible(true);
            if (valor != null) f.set(de, valor);
            return f.get(de);
        } catch (NoSuchFieldException ignored) {
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
        throw new IllegalStateException(nome);
    }

    private CenaArte() {}
}
