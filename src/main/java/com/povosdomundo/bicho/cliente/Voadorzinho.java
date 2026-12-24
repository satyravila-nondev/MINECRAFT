package com.povosdomundo.bicho.cliente;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.bicho.Bichos;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Borboleta, vaga-lume, libelula e o bando que passa longe: so efeito visual. Existem apenas na tela de cada jogador, nao colidem,
 * nao sao salvos e o servidor nem sabe deles. As asas sao duas abas da mesma figura, que dobram no eixo do corpo.
 */
public final class Voadorzinho extends TextureSheetParticle {

    enum Tipo { BORBOLETA, VAGA_LUME, LIBELULA, BANDO }

    private final Tipo tipo;
    private final double ox, oy, oz;
    private final float fase, tamanho;
    private double ax, ay, az;
    private float giro, giroAntes;
    private int pousada, pressa;

    private Voadorzinho(Tipo tipo, ClientLevel mundo, double x, double y, double z, double dx, double dz, SpriteSet desenho, int cor, int cores) {
        super(mundo, x, y, z);
        this.tipo = tipo;
        this.ox = ax = x;
        this.oy = ay = y;
        this.oz = az = z;
        this.fase = random.nextFloat() * 100.0F;
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.lifetime = switch (tipo) {
            case BORBOLETA -> 400 + random.nextInt(400);
            case VAGA_LUME -> 160 + random.nextInt(200);
            case LIBELULA -> 300 + random.nextInt(300);
            case BANDO -> 420;
        };
        this.tamanho = switch (tipo) {
            case BORBOLETA -> 0.17F + random.nextFloat() * 0.05F;
            case VAGA_LUME -> 0.11F;
            case LIBELULA -> 0.24F;
            case BANDO -> 0.75F;
        };
        this.setSprite(desenho.get(Math.floorMod(cor, cores), Math.max(1, cores - 1)));
        this.giro = giroAntes = random.nextFloat() * Mth.TWO_PI;
        if (tipo == Tipo.BANDO) {
            this.xd = dx;
            this.zd = dz;
            this.giro = giroAntes = (float) Mth.atan2(dz, dx);
        }
    }

    /** O dx escolhe a cor: 0 e a primeira. No bando, dx e dz sao a velocidade. */
    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Registro {

        @SubscribeEvent
        public static void aoRegistrar(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(Bichos.BORBOLETA.get(), d -> fabrica(Tipo.BORBOLETA, d, 5));
            event.registerSpriteSet(Bichos.VAGA_LUME.get(), d -> fabrica(Tipo.VAGA_LUME, d, 1));
            event.registerSpriteSet(Bichos.LIBELULA.get(), d -> fabrica(Tipo.LIBELULA, d, 3));
            event.registerSpriteSet(Bichos.BANDO.get(), d -> fabrica(Tipo.BANDO, d, 1));
        }

        private static ParticleProvider<SimpleParticleType> fabrica(Tipo tipo, SpriteSet desenho, int cores) {
            return (t, mundo, x, y, z, dx, dy, dz) -> new Voadorzinho(tipo, mundo, x, y, z, dx, dz, desenho, (int) Math.round(dx), cores);
        }
    }

    // ------------------------------------------------------------------ movimento
    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        giroAntes = giro;
        if (age++ >= lifetime) {
            remove();
            return;
        }
        if (tipo == Tipo.BANDO) {
            x += xd;
            y += Mth.sin((age + fase) * 0.03F) * 0.015D;
            z += zd;
            return;
        }
        if (pousada > 0) {
            if (--pousada == 0) escolher();
            return;
        }
        double fx = ax - x, fy = ay - y, fz = az - z, longe = Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (longe < 0.12D || --pressa <= 0) {
            if (tipo == Tipo.BORBOLETA && longe < 0.12D && flor(ax, ay, az)) {
                pousada = 50 + random.nextInt(110);
                xd = yd = zd = 0.0D;
                return;
            }
            escolher();
        }
        double passo = switch (tipo) {
            case BORBOLETA -> 0.075D;
            case VAGA_LUME -> 0.018D;
            default -> Math.min(0.30D, longe * 0.35D);      // a libelula dispara e freia no ar
        }, vira = tipo == Tipo.LIBELULA ? 0.35D : 0.10D, k = longe < 1.0E-3D ? 0.0D : Math.min(passo, longe) / longe;
        xd += (fx * k - xd) * vira;
        yd += (fy * k - yd) * vira;
        zd += (fz * k - zd) * vira;
        x += xd;
        y += yd + (tipo == Tipo.BORBOLETA && longe > 0.5D ? Mth.sin((age + fase) * 0.55F) * 0.030D : 0.0D);
        z += zd;
        if (xd * xd + zd * zd > 2.0E-5D) giro += Mth.wrapDegrees((float) (Mth.atan2(zd, xd) - giro) * Mth.RAD_TO_DEG) * Mth.DEG_TO_RAD * 0.25F;
        if (age % 10 == 0 && !level.getBlockState(BlockPos.containing(x, y, z)).getCollisionShape(level, BlockPos.containing(x, y, z)).isEmpty()) {      // bateu em algo: volta para onde nasceu
            ax = ox;
            ay = oy;
            az = oz;
        }
    }

    private boolean flor(double x, double y, double z) {
        return level.getBlockState(BlockPos.containing(x, y - 0.3D, z)).is(BlockTags.FLOWERS);
    }

    private void escolher() {
        double r = tipo == Tipo.LIBELULA ? 5.0D : tipo == Tipo.BORBOLETA ? 3.5D : 2.0D;
        ax = ox + (random.nextDouble() - 0.5D) * 2.0D * r;
        az = oz + (random.nextDouble() - 0.5D) * 2.0D * r;
        ay = oy + random.nextDouble() * (tipo == Tipo.LIBELULA ? 1.0D : 1.8D);
        pressa = tipo == Tipo.LIBELULA ? 25 + random.nextInt(60) : 40 + random.nextInt(60);
        if (tipo != Tipo.BORBOLETA || random.nextInt(3) != 0) return;
        for (int i = 0; i < 6; i++) {
            BlockPos p = BlockPos.containing(ox + random.nextInt(7) - 3, oy - 0.3D, oz + random.nextInt(7) - 3);
            if (!level.getBlockState(p).is(BlockTags.FLOWERS)) continue;
            ax = p.getX() + 0.5D;
            ay = p.getY() + 0.72D;
            az = p.getZ() + 0.5D;
            pressa = 200;
            return;
        }
    }

    // ------------------------------------------------------------------ desenho
    @Override
    public void render(VertexConsumer v, Camera camera, float parcial) {
        float t = age + parcial, k = tamanho * Mth.clamp(Math.min(t, lifetime - t) / 16.0F, 0.0F, 1.0F);
        if (tipo == Tipo.VAGA_LUME) {      // acende e apaga, cada um no seu tempo
            float brilho = Mth.clamp(Mth.sin((t + fase * 7.0F) * 0.09F) * 1.6F, 0.0F, 1.0F);
            if (brilho <= 0.01F) return;
            this.alpha = brilho;
            this.quadSize = k;
            super.render(v, camera, parcial);
            return;
        }
        float asa = switch (tipo) {
            case BORBOLETA -> pousada > 0 ? 1.05F + 0.35F * Mth.sin(t * 0.12F) : 0.45F + 0.85F * Mth.sin((t + fase) * 1.35F);
            case LIBELULA -> 0.10F + 0.22F * Mth.sin((t + fase) * 2.9F);
            default -> 0.18F + 0.55F * Mth.sin((t + fase) * 0.42F) * Mth.clamp(Mth.sin((t + fase) * 0.05F) + 0.7F, 0.0F, 1.0F);
        };
        var c = camera.getPosition();
        float px = (float) (Mth.lerp(parcial, xo, x) - c.x), py = (float) (Mth.lerp(parcial, yo, y) - c.y), pz = (float) (Mth.lerp(parcial, zo, z) - c.z);
        float g = Mth.lerp(parcial, giroAntes, giro), fx = Mth.cos(g) * k, fz = Mth.sin(g) * k, abre = Mth.cos(asa), alto = Mth.sin(asa) * k;
        float a = tipo == Tipo.BANDO ? Mth.clamp(Math.min(t, lifetime - t) / 60.0F, 0.0F, 1.0F) * 0.85F : 1.0F, um = (getU0() + getU1()) * 0.5F, v0 = getV0(), v1 = getV1();
        int luz = tipo == Tipo.BANDO ? LightTexture.pack(0, 15) : getLightColor(parcial);
        for (int s = -1; s <= 1; s += 2) {
            float lx = -fz * abre * s, lz = fx * abre * s, u = s < 0 ? getU0() : getU1();
            for (int lado = 0; lado < 2; lado++) {      // as duas faces, porque o jogo esconde a de tras
                for (int i = 0; i < 4; i++) {
                    int q = lado == 0 ? i : 3 - i;
                    boolean frente = q == 0 || q == 1, fora = q == 1 || q == 2;
                    float f = frente ? 1.0F : -1.0F;
                    v.vertex(px + fx * f + (fora ? lx : 0.0F), py + (fora ? alto : 0.0F), pz + fz * f + (fora ? lz : 0.0F)).uv(fora ? u : um, frente ? v0 : v1).color(1.0F, 1.0F, 1.0F, a).uv2(luz).endVertex();
                }
            }
        }
    }

    @Override
    protected int getLightColor(float parcial) {
        return tipo == Tipo.VAGA_LUME ? LightTexture.FULL_BRIGHT : super.getLightColor(parcial);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return tipo == Tipo.VAGA_LUME || tipo == Tipo.BANDO ? ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT : ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }
}
