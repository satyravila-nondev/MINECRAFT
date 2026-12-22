package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.jakiro.Jakiro;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.DragonBreathParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.projectile.DragonFireball;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** O que se ve do sopro do Jakiro: o jato que sai da cabeca certa e as bolas de fogo e de gelo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class JakiroCliente {

    private static final double ALCANCE_DO_JATO = 14.0D, ABERTURA = 0.85D;

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.level == null || mc.isPaused()) return;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof DragonFireball bola) {
                for (int i = 0; i < 4; i++) mc.level.addParticle(Jakiro.gelo(bola) ? ParticleTypes.SNOWFLAKE : ParticleTypes.FLAME, bola.getRandomX(0.6D), bola.getRandomY(), bola.getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
            } else if (e instanceof EnderDragon dragao) {
                Jakiro.alargarCabeca(dragao);
                if (dragao.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.SITTING_FLAMING) jato(mc, dragao);
            }
        }
    }

    /** As particulas roxas do sopro ganham a cor da cabeca que sopra ou da bola que as solta; sem nenhuma por perto, saem misturadas. */
    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Particulas {

        @SubscribeEvent
        public static void registrar(RegisterParticleProvidersEvent event) {
            event.registerSpriteSet(ParticleTypes.DRAGON_BREATH, sprites -> {
                var original = new DragonBreathParticle.Provider(sprites);
                return (tipo, mundo, x, y, z, dx, dy, dz) -> {
                    Particle p = original.createParticle(tipo, mundo, x, y, z, dx, dy, dz);
                    if (p != null) pintar(p, elemento(mundo, x, y, z), mundo.random.nextFloat());
                    return p;
                };
            });
        }

        private static boolean elemento(ClientLevel mundo, double x, double y, double z) {
            AABB perto = new AABB(x, y, z, x, y, z).inflate(3.0D);
            for (DragonFireball bola : mundo.getEntitiesOfClass(DragonFireball.class, perto)) return Jakiro.gelo(bola);
            for (AreaEffectCloud nuvem : mundo.getEntitiesOfClass(AreaEffectCloud.class, perto.inflate(ALCANCE_DO_JATO))) {
                if (nuvem.getParticle() == ParticleTypes.SNOWFLAKE) return true;
                if (nuvem.getParticle() == ParticleTypes.FLAME) return false;
            }
            return mundo.random.nextBoolean();
        }

        private static void pintar(Particle p, boolean gelo, float tom) {
            if (gelo) p.setColor(0.45F + tom * 0.35F, 0.78F + tom * 0.2F, 1.0F);
            else p.setColor(1.0F, 0.30F + tom * 0.45F, 0.05F + tom * 0.12F);
        }
    }

    /** Pousado, a nuvem no chao diz qual das cabecas esta soprando. */
    private static void jato(Minecraft mc, EnderDragon dragao) {
        Vec3 cabeca = dragao.head.getBoundingBox().getCenter();
        for (AreaEffectCloud nuvem : mc.level.getEntitiesOfClass(AreaEffectCloud.class, dragao.head.getBoundingBox().inflate(ALCANCE_DO_JATO))) {
            ParticleOptions p = nuvem.getParticle();
            boolean gelo = p == ParticleTypes.SNOWFLAKE;
            if (!gelo && p != ParticleTypes.FLAME) continue;
            Vec3 frente = nuvem.position().subtract(cabeca), plano = new Vec3(frente.x, 0.0D, frente.z).normalize();
            Vec3 boca = cabeca.add(plano.z * (gelo ? ABERTURA : -ABERTURA), 0.0D, -plano.x * (gelo ? ABERTURA : -ABERTURA)).add(plano.scale(1.2D));
            Vec3 rumo = nuvem.position().add(0.0D, 0.3D, 0.0D).subtract(boca).normalize();
            for (int i = 0; i < 10; i++) {
                double forca = 0.25D + mc.level.random.nextDouble() * 0.35D;
                mc.level.addParticle(p, boca.x, boca.y, boca.z, rumo.x * forca + mc.level.random.nextGaussian() * 0.05D, rumo.y * forca + mc.level.random.nextGaussian() * 0.05D, rumo.z * forca + mc.level.random.nextGaussian() * 0.05D);
            }
            return;
        }
    }

    /** A bola do dragao: um miolo de magma ou de gelo que gira. */
    public static class BolaRenderer extends EntityRenderer<DragonFireball> {

        public BolaRenderer(EntityRendererProvider.Context contexto) {
            super(contexto);
        }

        @Override
        public void render(DragonFireball bola, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
            float idade = bola.tickCount + parcial;
            var bloco = (Jakiro.gelo(bola) ? Blocks.BLUE_ICE : Blocks.MAGMA_BLOCK).defaultBlockState();
            for (int i = 0; i < 2; i++) {
                pose.pushPose();
                pose.translate(0.0F, bola.getBbHeight() * 0.5F, 0.0F);
                pose.mulPose(Axis.YP.rotationDegrees(idade * (i == 0 ? 14.0F : -10.0F)));
                pose.mulPose(Axis.XP.rotationDegrees(45.0F * i + idade * 8.0F));
                float t = 0.95F + Mth.sin(idade * 0.5F) * 0.06F;
                pose.scale(t, t, t);
                pose.translate(-0.5F, -0.5F, -0.5F);
                Minecraft.getInstance().getBlockRenderer().renderSingleBlock(bloco, pose, buffer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
                pose.popPose();
            }
            super.render(bola, giro, parcial, pose, buffer, luz);
        }

        @Override
        public ResourceLocation getTextureLocation(DragonFireball bola) {
            return TextureAtlas.LOCATION_BLOCKS;
        }
    }

    private JakiroCliente() {}
}
