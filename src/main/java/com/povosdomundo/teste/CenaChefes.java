package com.povosdomundo.teste;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.logging.LogUtils;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.portal.Arena;
import com.povosdomundo.portal.Chamado;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Timer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.TickEvent;
import org.lwjgl.opengl.GL11;
import org.lwjgl.system.MemoryUtil;

import java.lang.reflect.Field;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.channels.Channels;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Filme dos 5 chefes da arena. O relogio do jogo anda a passo fixo (30 quadros por segundo, com o servidor esperando a tela),
 * entao o filme sai liso mesmo num computador lento. Cada tomada vira um mp4 em run/filme.
 */
final class CenaChefes {

    private static final double QUADRO = 20.0D / 30.0D;      // ticks por quadro

    private interface Acao { void fazer(ServerLevel m, int tick); }

    /** giro em graus (90 = camera ao sul), longe e alto em blocos; peso: 0 olha o chefe, 1 olha o rival. */
    private record Tomada(String nome, int previa, int ticks, Acao acao, float giro0, float giro1, double longe0, double longe1, double alto0, double alto1, double mira, double peso) {}

    private static final int[] ANGULOS = {-90, -18, 54, 126, 198};
    private static final String[] NOMES = {"pudge", "axe", "mirana", "druida", "lich"};
    private static final List<Tomada> TOMADAS = new ArrayList<>();
    private static final List<BossDaArena> grupo = new ArrayList<>();

    private static BossDaArena boss;
    private static Mob rival;
    private static volatile int idBoss = -1, idRival = -1;
    private static int espera = 0, tomada = -1;
    private static volatile int tick = 0;
    private static double tela = 0.0D;
    private static int quadro = 0;
    private static Vec3 foco;
    private static volatile boolean ativo = false, acabou = false;
    private static final Semaphore vez = new Semaphore(0), pronto = new Semaphore(0);
    private static Process ffmpeg;
    private static WritableByteChannel cano;
    private static ByteBuffer pixels;
    private static final Set<String> sons = new TreeSet<>();

    static {
        for (int i = 0; i < 5; i++) {
            int n = i;
            float g = ANGULOS[i] + 180.0F;
            boolean alto = i == 2 || i == 4;
            TOMADAS.add(new Tomada(NOMES[i] + "_0", 12, 68, (m, t) -> {
                if (t == 0) {
                    limpar(m);
                    boss = Chamado.chamar(m, n + 1);
                    preparar(boss);
                }
                if (t == 51) boss.setNoAi(true);      // fica de frente para a camera
                if (t == 52 && n != 2) m.broadcastEntityEvent(boss, n == 1 ? Golpeador.EVENTO_PROVOCAR : Golpeador.EVENTO_ESPECIAL);
            }, g - 24.0F, g + 10.0F, 9.5D, alto ? 6.2D : 5.4D, 1.0D, 1.6D, alto ? 1.9D : 1.7D, 0.0D));
        }
        // Pudge: gancho, puxao, mordida e nuvem
        TOMADAS.add(new Tomada("pudge_1", 14, 116, (m, t) -> {
            if (t == 0) {
                duelo(m, 0, WarriorType.ANAO_GUERREIRO, 5.5D, 5.5D);
                rival.removeFreeWill();
                boss.setHealth(boss.getMaxHealth() * 0.45F);
                por(boss, "esperaGancho", 200);
            }
            if (t == 10) por(boss, "esperaGancho", 6);
            if (t == 1) por(boss, "esperaNuvem", 48);
        }, 68.0F, 104.0F, 12.0D, 8.5D, 3.0D, 2.6D, 1.4D, 0.4D));
        // Axe: grito, giro e execucao
        TOMADAS.add(new Tomada("axe_1", 10, 126, (m, t) -> {
            if (t == 0) {
                duelo(m, 1, WarriorType.ORC_GUERREIRO, 4.0D, 4.0D);
                por(boss, "esperaGrito", 14);
                por(boss, "esperaExecucao", 999);
            }
            if (t == 58) por(boss, "apanhou", 4);
            if (t >= 90 && boss.distanceTo(rival) < 6.0F && rival.isAlive() && rival.onGround()) {
                rival.setHealth(Math.min(rival.getHealth(), 30.0F));
                if (t == 90) por(boss, "esperaExecucao", 0);
            }
        }, 70.0F, 108.0F, 9.5D, 8.2D, 3.0D, 2.2D, 1.5D, 0.45D));
        // Mirana: flecha da lua
        TOMADAS.add(new Tomada("mirana_1", 10, 56, (m, t) -> {
            if (t == 0) {
                duelo(m, 2, WarriorType.ORC_BERSERKER, 4.8D, 4.8D);
                rival.removeFreeWill();
                por(boss, "esperaTiro", 999);
                por(boss, "esperaFlecha", 8);
                por(boss, "esperaSalto", 999);
            }
        }, 62.0F, 86.0F, 10.5D, 9.5D, 2.4D, 2.6D, 1.5D, 0.48D));
        // Mirana: salto e ronda atirando
        TOMADAS.add(new Tomada("mirana_2", 8, 62, (m, t) -> {
            if (t == 0) {
                duelo(m, 2, WarriorType.ORC_BERSERKER, 0.0D, 3.6D);
                por(boss, "esperaTiro", 30);
                por(boss, "esperaFlecha", 999);
                por(boss, "esperaSalto", 10);
            }
        }, 100.0F, 76.0F, 10.5D, 10.0D, 3.0D, 2.6D, 1.7D, 0.25D));
        // Lone Druid: urso e raizes
        TOMADAS.add(new Tomada("druida_1", 34, 72, (m, t) -> {
            if (t == 0) {
                duelo(m, 3, WarriorType.EXILADO_VINDICANTE, 5.0D, 4.6D);
                rival.setNoAi(true);
                por(boss, "esperaUrso", 14);
                por(boss, "esperaRaizes", 40);
            }
            if (t < 30) boss.getNavigation().stop();
            if (t == 30) rival.setNoAi(false);
        }, 64.0F, 100.0F, 11.0D, 9.6D, 3.2D, 2.8D, 1.4D, 0.5D));
        // Lone Druid: vira urso e investe
        TOMADAS.add(new Tomada("druida_2", 10, 82, (m, t) -> {
            if (t == 0) {
                duelo(m, 3, WarriorType.EXILADO_VINDICANTE, 5.0D, 4.0D);
                rival.removeFreeWill();
                por(boss, "esperaUrso", 999);
                por(boss, "esperaRaizes", 999);
                boss.setNoAi(true);
            }
            if (t == 20) boss.setHealth(boss.getMaxHealth() * 0.45F);
            if (t == 38) {
                boss.setNoAi(false);
                por(campo(boss, "investida"), "espera", 0);
            }
        }, 58.0F, 98.0F, 9.6D, 10.4D, 2.4D, 2.6D, 1.5D, 0.4D));
        // Lich: chao gelado
        TOMADAS.add(new Tomada("lich_1", 10, 58, (m, t) -> {
            if (t == 0) {
                duelo(m, 4, WarriorType.ORC_GUERREIRO, 4.5D, 4.5D);
                rival.removeFreeWill();
                por(boss, "esperaTiro", 999);
                por(boss, "esperaChao", 10);
                por(boss, "esperaEsfera", 999);
            }
        }, 66.0F, 88.0F, 10.6D, 9.8D, 3.6D, 3.4D, 1.6D, 0.5D));
        // Lich: esfera que ricocheteia
        TOMADAS.add(new Tomada("lich_2", 10, 88, (m, t) -> {
            if (t == 0) {
                duelo(m, 4, WarriorType.ORC_GUERREIRO, 4.7D, 4.5D);
                rival.removeFreeWill();
                por(boss, "esperaTiro", 999);
                por(boss, "esperaChao", 999);
                por(boss, "esperaEsfera", 10);
                por(boss, "esperaNova", 999);
            }
        }, 112.0F, 80.0F, 10.4D, 9.8D, 2.4D, 3.0D, 1.7D, 0.48D));
        // os cinco juntos
        TOMADAS.add(new Tomada("todos", 30, 110, (m, t) -> {
            if (t == 0) {
                limpar(m);
                double[] x = {-4.2D, 4.2D, -8.0D, 8.0D, 0.0D}, z = {-0.6D, -0.6D, 1.0D, 1.0D, -1.6D};
                for (int i = 0; i < 5; i++) {
                    BossDaArena b = Chamado.chamar(m, i + 1);
                    por(b, "despertando", 0);
                    b.setNoAi(true);
                    preparar(b);
                    virado(b, Arena.CENTRO.getX() + 0.5D + x[i], Arena.CENTRO.getZ() - 4.0D + z[i], (float) (x[i] * 3.0D));
                    grupo.add(b);
                }
                boss = grupo.get(4);
                idBoss = boss.getId();
            }
            int[] ordem = {2, 0, 4, 1, 3};
            for (int i = 0; i < 5; i++) if (t == 58 + i * 7) {
                BossDaArena b = grupo.get(ordem[i]);
                m.broadcastEntityEvent(b, ordem[i] == 1 ? Golpeador.EVENTO_PROVOCAR : Golpeador.EVENTO_ESPECIAL);
                b.playSound(new com.povosdomundo.Sons.Voz[]{com.povosdomundo.Sons.Voz.PUDGE, com.povosdomundo.Sons.Voz.AXE, com.povosdomundo.Sons.Voz.MIRANA, com.povosdomundo.Sons.Voz.DRUIDA, com.povosdomundo.Sons.Voz.LICH}[ordem[i]].ambiente(), 1.6F, 1.0F);
            }
            if (t == 100) boss.playSound(com.povosdomundo.Sons.BOSS_FURIA.get(), 2.0F, 1.0F);
        }, 74.0F, 100.0F, 18.0D, 15.6D, 1.5D, 2.4D, 1.9D, 0.0D));
    }

    // ------------------------------------------------------------------ servidor
    private static void limpar(ServerLevel m) {
        for (Entity e : m.getEntitiesOfClass(Entity.class, new AABB(Arena.CENTRO).inflate(90.0D), e -> !(e instanceof Player))) e.discard();
        grupo.clear();
        rival = null;
        idRival = -1;
    }

    private static void preparar(BossDaArena b) {
        idBoss = b.getId();
        ((ServerBossEvent) campo(b, "barra")).setVisible(false);      // sem barra, o ceu nao escurece na furia
    }

    private static void virado(Mob b, double x, double z, float giro) {
        b.moveTo(x, Arena.CENTRO.getY() + 1.0D, z, giro, 0.0F);
        b.setYBodyRot(giro);
        b.setYHeadRot(giro);
    }

    private static void duelo(ServerLevel m, int n, WarriorType quem, double dele, double do_rival) {
        limpar(m);
        double x = Arena.CENTRO.getX() + 0.5D, z = Arena.CENTRO.getZ() + 0.5D;
        boss = Chamado.chamar(m, n + 1);
        por(boss, "despertando", 0);
        preparar(boss);
        virado(boss, x - dele, z, -90.0F);
        rival = ModEntities.WARRIORS.get(quem).get().create(m);
        rival.getAttribute(Attributes.MAX_HEALTH).setBaseValue(400.0D);
        rival.setHealth(400.0F);
        virado(rival, x + do_rival, z, 90.0F);
        m.addFreshEntity(rival);
        idRival = rival.getId();
    }

    private static Field achar(Class<?> c, String nome) {
        for (; c != null; c = c.getSuperclass()) try {
            Field f = c.getDeclaredField(nome);
            f.setAccessible(true);
            return f;
        } catch (NoSuchFieldException ignored) { }
        throw new IllegalStateException(nome);
    }

    private static Object campo(Object de, String nome) {
        try {
            return achar(de.getClass(), nome).get(de);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void por(Object em, String nome, Object valor) {
        try {
            achar(em.getClass(), nome).set(em, valor);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void aoTickServidor(TickEvent.ServerTickEvent ev) {
        if (!ativo) return;
        if (ev.phase == TickEvent.Phase.END) {
            pronto.release();
            return;
        }
        try {
            if (!vez.tryAcquire(10, TimeUnit.SECONDS)) return;
            ServerLevel m = ev.getServer().getLevel(Arena.DIMENSAO);
            int n = tomada;
            if (n < 0 || n >= TOMADAS.size()) return;
            TOMADAS.get(n).acao().fazer(m, tick);
            if (boss != null && rival != null && rival.isAlive()) {
                boss.setTarget(rival);
                rival.setTarget(boss);
            }
            tick++;
        } catch (Exception e) {
            LogUtils.getLogger().error("FILME erro", e);
        }
    }

    public static void aoSom(PlayLevelSoundEvent ev) {
        if (!ativo || ev.getLevel().isClientSide || ev.getSound() == null || tomada < 0 || tomada >= TOMADAS.size()) return;
        String id = ev.getSound().value().getLocation().toString();
        synchronized (sons) {
            sons.add(id);
        }
        LogUtils.getLogger().info("FILME_SOM|{}|{}|{}|{}|{}", TOMADAS.get(tomada).nome(), tick - 1 - TOMADAS.get(tomada).previa(), id, ev.getNewVolume(), ev.getNewPitch());
    }

    // ------------------------------------------------------------------ tela
    /** Relogio que anda sempre o mesmo tanto por quadro. */
    private static final class Fixo extends Timer {
        private double resto = 0.0D;

        private Fixo() {
            super(20.0F, 0L);
        }

        @Override
        public int advanceTime(long agora) {
            resto += QUADRO;
            int n = (int) Math.floor(resto + 1.0E-6D);
            resto = Math.max(0.0D, resto - n);
            this.tickDelta = (float) QUADRO;
            this.partialTick = (float) resto;
            return n;
        }
    }

    static void tick(Minecraft mc) {
        espera++;
        if (espera == 1) {
            mc.options.hideGui = true;
            mc.options.fov().set(46);
            mc.options.gamma().set(1.0D);
            mc.options.framerateLimit().set(260);
            mc.options.enableVsync().set(false);
            mc.setScreen(null);
            mc.getSingleplayerServer().execute(() -> {
                ServerPlayer p = mc.getSingleplayerServer().getPlayerList().getPlayers().get(0);
                p.setGameMode(GameType.SPECTATOR);
                Arena.entrar(p);
            });
        }
        if (espera == 160) {
            new File(mc.gameDirectory, "filme/sons").mkdirs();
            MinecraftForge.EVENT_BUS.addListener(CenaChefes::aoTickServidor);
            MinecraftForge.EVENT_BUS.addListener(CenaChefes::aoSom);
            MinecraftForge.EVENT_BUS.addListener(CenaChefes::aoQuadro);
            por(mc, "timer", new Fixo());
            tomada = 0;
            ativo = true;
            vez.release();
            return;
        }
        if (!ativo) return;
        try {
            if (!pronto.tryAcquire(10, TimeUnit.SECONDS)) LogUtils.getLogger().error("FILME servidor atrasado");
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        tela += 1.0D;
        Tomada a = TOMADAS.get(tomada);
        if (tela >= a.previa() + a.ticks()) {
            fechar();
            LogUtils.getLogger().info("FILME fim de {}: {} quadros", a.nome(), quadro);
            tomada++;
            tick = 0;
            tela = 0.0D;
            quadro = 0;
            foco = null;
            mc.particleEngine.setLevel(mc.level);
            if (tomada >= TOMADAS.size()) {
                ativo = false;
                vez.release(1000);
                guardarSons(mc);
                mc.stop();
                return;
            }
        }
        vez.release();
    }

    public static void aoQuadro(TickEvent.RenderTickEvent ev) {
        Minecraft mc = Minecraft.getInstance();
        if (!ativo || mc.level == null || mc.player == null || tomada >= TOMADAS.size()) return;
        Tomada a = TOMADAS.get(tomada);
        if (ev.phase == TickEvent.Phase.START) {
            mc.getToasts().clear();
            camera(mc, a, ev.renderTickTime);
        } else if (tela >= a.previa() && foco != null) {
            filmar(mc, a);
        }
    }

    private static void camera(Minecraft mc, Tomada a, float parte) {
        Entity b = mc.level.getEntity(idBoss), r = mc.level.getEntity(idRival);
        if (b == null) return;
        Vec3 onde = b.getPosition(parte);
        if (r != null && a.peso() > 0.0D) onde = onde.lerp(r.getPosition(parte), a.peso());
        onde = new Vec3(onde.x, Mth.lerp(0.35D, Arena.CENTRO.getY() + 1.0D, onde.y), onde.z);
        foco = foco == null || tela < 4 ? onde : foco.lerp(onde, 0.07D);
        double u = Mth.clamp((tela + parte - a.previa()) / a.ticks(), 0.0D, 1.0D);
        u = u * u * (3.0D - 2.0D * u) * 0.5D + u * 0.5D;
        double g = Math.toRadians(Mth.lerp(u, a.giro0(), a.giro1())), d = Mth.lerp(u, a.longe0(), a.longe1()), h = Mth.lerp(u, a.alto0(), a.alto1());
        Vec3 olho = foco.add(Math.cos(g) * d, h, Math.sin(g) * d), mira = foco.add(0.0D, a.mira(), 0.0D), v = mira.subtract(olho);
        var p = mc.player;
        float giro = (float) Math.toDegrees(Math.atan2(-v.x, v.z)), inclina = (float) -Math.toDegrees(Math.atan2(v.y, v.horizontalDistance()));
        p.setDeltaMovement(Vec3.ZERO);
        p.setPos(olho.x, olho.y - p.getEyeHeight(), olho.z);
        p.xo = p.xOld = p.getX();
        p.yo = p.yOld = p.getY();
        p.zo = p.zOld = p.getZ();
        p.setYRot(giro);
        p.setXRot(inclina);
        p.yRotO = giro;
        p.xRotO = inclina;
        p.setYHeadRot(giro);
        p.yHeadRotO = giro;
    }

    private static void filmar(Minecraft mc, Tomada a) {
        RenderTarget rt = mc.getMainRenderTarget();
        try {
            if (ffmpeg == null) {
                ffmpeg = new ProcessBuilder("ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgba", "-s", rt.width + "x" + rt.height, "-r", "30", "-i", "-",
                        "-vf", "vflip", "-c:v", "libx264", "-preset", "fast", "-crf", "20", "-pix_fmt", "yuv420p", new File(mc.gameDirectory, "filme/" + a.nome() + ".mp4").getAbsolutePath())
                        .redirectErrorStream(true).redirectOutput(new File(mc.gameDirectory, "filme/ffmpeg.log")).start();
                cano = Channels.newChannel(ffmpeg.getOutputStream());
            }
            if (pixels == null) pixels = MemoryUtil.memAlloc(rt.width * rt.height * 4);
            rt.bindRead();
            GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
            rt.unbindRead();
            pixels.rewind();
            while (pixels.hasRemaining()) cano.write(pixels);
            pixels.rewind();
            quadro++;
        } catch (Exception e) {
            LogUtils.getLogger().error("FILME erro", e);
            ativo = false;
            vez.release(1000);
            mc.stop();
        }
    }

    private static void fechar() {
        try {
            if (cano != null) cano.close();
            if (ffmpeg != null) ffmpeg.waitFor();
        } catch (Exception e) {
            LogUtils.getLogger().error("FILME erro", e);
        }
        cano = null;
        ffmpeg = null;
    }

    /** Um arquivo de cada som ouvido, para a montagem. */
    private static void guardarSons(Minecraft mc) {
        for (String id : sons) try {
            var evento = mc.getSoundManager().getSoundEvent(new ResourceLocation(id));
            if (evento == null) continue;
            var arquivo = evento.getSound(net.minecraft.util.RandomSource.create(3L)).getPath();
            try (var de = mc.getResourceManager().open(arquivo)) {
                Files.copy(de, new File(mc.gameDirectory, "filme/sons/" + id.replace(':', '-') + ".ogg").toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            LogUtils.getLogger().error("FILME som {}", id, e);
        }
    }

    private CenaChefes() {}
}
