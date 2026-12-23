package com.povosdomundo.mata.cliente;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.mata.Mata;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Marca de pe deitada no chao, que some aos poucos. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class PegadaParticle extends TextureSheetParticle {

    private final float fx, fz;

    private PegadaParticle(ClientLevel mundo, double x, double y, double z, double fx, double fz, SpriteSet desenho) {
        super(mundo, x, y, z);
        double n = Math.max(1.0E-4D, Math.sqrt(fx * fx + fz * fz));
        this.fx = (float) (fx / n);
        this.fz = (float) (fz / n);
        this.lifetime = 240;
        this.quadSize = 0.24F;
        this.hasPhysics = false;
        this.y = this.yo = y + mundo.random.nextDouble() * 0.004D;
        this.pickSprite(desenho);
    }

    @SubscribeEvent
    public static void aoRegistrar(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(Mata.PEGADA.get(), desenho -> (tipo, mundo, x, y, z, fx, fy, fz) -> new PegadaParticle(mundo, x, y, z, fx, fz, desenho));
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime) this.remove();
        this.alpha = Mth.clamp((this.lifetime - this.age) / 80.0F, 0.0F, 1.0F);
    }

    @Override
    public void render(VertexConsumer v, Camera camera, float parcial) {
        var c = camera.getPosition();
        float px = (float) (this.x - c.x), py = (float) (this.y - c.y), pz = (float) (this.z - c.z), k = this.quadSize;
        int luz = this.getLightColor(parcial);
        // frente do pe = (fx, fz); direita = (-fz, fx)
        float[][] cantos = {{-1, -1}, {-1, 1}, {1, 1}, {1, -1}};
        float[] us = {getU0(), getU0(), getU1(), getU1()}, vs = {getV1(), getV0(), getV0(), getV1()};
        for (int i = 0; i < 4; i++) {
            float lado = cantos[i][0] * k, frente = cantos[i][1] * k;
            v.vertex(px - fz * lado + fx * frente, py, pz + fx * lado + fz * frente).uv(us[i], vs[i]).color(1.0F, 1.0F, 1.0F, this.alpha).uv2(luz).endVertex();
        }
        for (int i = 3; i >= 0; i--) {      // os dois lados, qualquer que seja o sentido
            float lado = cantos[i][0] * k, frente = cantos[i][1] * k;
            v.vertex(px - fz * lado + fx * frente, py, pz + fx * lado + fz * frente).uv(us[i], vs[i]).color(1.0F, 1.0F, 1.0F, this.alpha).uv2(luz).endVertex();
        }
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }
}
