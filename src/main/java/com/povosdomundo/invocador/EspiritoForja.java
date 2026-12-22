package com.povosdomundo.invocador;

import com.povosdomundo.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Espirito de fogo chamado pelo Invocador: um blaze pequeno, que nao deixa nada e se apaga sozinho. */
public class EspiritoForja extends Blaze {

    private static final int VIDA = 500;

    public EspiritoForja(EntityType<? extends EspiritoForja> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 0;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Blaze.createAttributes().add(Attributes.MAX_HEALTH, 24.0D).add(Attributes.ATTACK_DAMAGE, 7.0D).add(Attributes.FOLLOW_RANGE, 40.0D);
    }

    @Nullable
    static EspiritoForja chamar(ServerLevel mundo, Invocador dono, Vec3 onde, LivingEntity alvo) {
        EspiritoForja e = ModEntities.ESPIRITO_FORJA.get().create(mundo);
        if (e == null) return null;
        e.moveTo(onde.x, onde.y, onde.z, dono.getYRot(), 0.0F);
        e.setTarget(alvo);
        mundo.addFreshEntity(e);
        mundo.sendParticles(ParticleTypes.LAVA, onde.x, onde.y + 0.8D, onde.z, 16, 0.3D, 0.5D, 0.3D, 0.1D);
        return e;
    }

    /** As magias do dono e os outros espiritos nao o ferem. */
    @Override
    public boolean isInvulnerableTo(DamageSource fonte) {
        Entity quem = fonte.getEntity();
        return quem instanceof Invocador || quem instanceof EspiritoForja || super.isInvulnerableTo(fonte);
    }

    @Override
    public boolean canAttack(LivingEntity alvo) {
        return !(alvo instanceof Invocador) && !(alvo instanceof EspiritoForja) && super.canAttack(alvo);
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && this.tickCount > VIDA) {
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.7D, this.getZ(), 10, 0.2D, 0.4D, 0.2D, 0.02D);
            this.discard();
        }
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return distancia > 96.0D * 96.0D;
    }
}
