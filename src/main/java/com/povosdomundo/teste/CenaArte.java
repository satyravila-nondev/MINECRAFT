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
import net.minecraft.world.phys.AABB;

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
            new Lugar("cidade_orc", "ORC", 12500L, 12900L),
            new Lugar("cidade_elfos", "ELFO", 1200L, 300L),
            new Lugar("cidade_exilado", "EXILADO", 23300L, 13300L),
            new Lugar("cidade_goblin", "GOBLIN", 12700L, 1500L),
            new Lugar("cidade_anao", "ANAO", 400L, 12600L),
            new Lugar("cidade_kobold", "KOBOLD", 12600L, 2000L),
            new Lugar("cidade_lizardfolk", "LIZARDFOLK", 1000L, 12600L),
            new Lugar("cidade_morto", "MORTO", 13000L, 13400L));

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
        for (Lugar l : LUGARES) {
            viajar(p -> achar(p, l));
            viajar(p -> medir(p, l));
            for (int i = 0; i < 6; i++) {
                double g = i * 60.0D + 15.0D;
                ir(30, p -> deLonge(p, g, 1.12D, 0.5D));
                foto(l.cidade() + "_longe_" + i);
            }
            ir(1, p -> p.serverLevel().setDayTime(l.perto()));
            for (int i = 0; i < 6; i++) {
                double g = i * 60.0D + 15.0D;
                ir(34, p -> elenco(p, l, g));
                foto(l.cidade() + "_elenco_" + i);
            }
            ir(1, p -> limparElenco());
        }
        ir(200, p -> {
            p.serverLevel().setDayTime(18000L);
            Arena.entrar(p);
        });
        ir(40, CenaArte::chefes);
        double[][] cam = {{0, 1.2, 12}, {0, 2.4, 14}, {5, 1.0, 10}, {-5, 1.0, 10}};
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
        ir(40, p -> p.teleportTo(p.serverLevel(), p.getX() + 3.0D, p.getY() + 0.8D, p.getZ() - 1.0D, 14.0F, 0.0F));
        foto("covil_1");
        ir(40, p -> p.teleportTo(p.serverLevel(), p.getX() - 6.0D, p.getY() - 0.4D, p.getZ() + 1.0D, -14.0F, -4.0F));
        foto("covil_2");
    }

    static void tick(Minecraft mc) {
        if (!criado) {
            if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null) return;
            criado = true;
            mc.options.hideGui = true;
            mc.options.fov().set(58);
            mc.options.gamma().set(0.6D);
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

    /** O Campeao e os guerreiros na frente da camera, com a cidade atras; o meio fica livre para os botoes. */
    private static void elenco(ServerPlayer p, Lugar l, double graus) {
        limparElenco();
        ServerLevel m = p.serverLevel();
        double g = Math.toRadians(graus), longe = raio * 0.92D, melhor = 1.0E9D;
        for (double t = 0.62D; t <= 1.3D; t += 0.04D) {      // o ponto mais plano nesta direcao
            double x = cx + Math.cos(g) * raio * t, z = cz + Math.sin(g) * raio * t, h = altura(m, x, z), dif = Math.abs(t - 0.95D) * 6.0D;
            for (int k = 1; k <= 12; k++) for (int s = -4; s <= 4; s += 2) dif += Math.min(6.0D, Math.abs(altura(m, x - Math.cos(g) * k - Math.sin(g) * s, z - Math.sin(g) * k + Math.cos(g) * s) - h));
            if (dif < melhor) {
                melhor = dif;
                longe = raio * t;
            }
        }
        double x = cx + Math.cos(g) * longe, z = cz + Math.sin(g) * longe, h = altura(m, x, z);
        List<EntityType<? extends Mob>> quem = new ArrayList<>();
        quem.add(ModEntities.CHAMPIONS.get(ChampionType.valueOf("CAMPEAO_" + l.povo())).get());
        for (WarriorType w : WarriorType.values()) if (w.name().startsWith(l.povo() + "_")) quem.add(ModEntities.WARRIORS.get(w).get());
        double[][] lugar = {{5.4D, 3.0D}, {5.2D, -3.2D}, {7.2D, -5.6D}, {8.2D, 5.8D}, {9.0D, -3.4D}};      // frente, lado
        for (int i = 0; i < quem.size() && i < lugar.length; i++) {
            double ex = x - Math.cos(g) * lugar[i][0] - Math.sin(g) * lugar[i][1], ez = z - Math.sin(g) * lugar[i][0] + Math.cos(g) * lugar[i][1];
            Mob b = quem.get(i).create(m);
            float giro = (float) Math.toDegrees(Math.atan2(-(x - ex), z - ez)) + (lugar[i][1] > 0 ? 14.0F : -14.0F);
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
        double[] x = {-3.6D, 3.6D, -6.6D, 6.6D, 0.0D}, z = {0.4D, 0.4D, 0.0D, 0.0D, -3.0D};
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
