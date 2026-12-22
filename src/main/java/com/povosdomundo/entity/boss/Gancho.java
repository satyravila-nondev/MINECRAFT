package com.povosdomundo.entity.boss;

import com.povosdomundo.entity.ModEntities;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Gancho na corrente, do Pudge e da arma feita com os elos dele. Vai em linha reta; se pegar alguem, volta puxando.
 * Escudo levantado, parede ou alvo pesado demais (os que nao levam empurrao) fazem voltar vazio.
 */
public class Gancho extends Projectile {

    private static final EntityDataAccessor<Boolean> VOLTANDO = SynchedEntityData.defineId(Gancho.class, EntityDataSerializers.BOOLEAN);
    private static final double VELOCIDADE = 1.5D;
    /** Nunca fica preso para sempre em um canto. */
    private static final int VOLTA_MAXIMA = 50;

    private double alcance = 16.0D, andou = 0.0D;
    private float dano = 4.0F;
    private int volta = 0;
    @Nullable
    private LivingEntity preso;

    public Gancho(EntityType<? extends Gancho> tipo, Level mundo) {
        super(tipo, mundo);
        this.setNoGravity(true);
    }

    public static Gancho lancar(LivingEntity dono, Vec3 direcao, double alcance, float dano) {
        Gancho g = new Gancho(ModEntities.GANCHO.get(), dono.level());
        g.setOwner(dono);
        g.alcance = alcance;
        g.dano = dano;
        g.setPos(mao(dono, 1.0F));
        g.setDeltaMovement(direcao.normalize().scale(VELOCIDADE));
        dono.level().addFreshEntity(g);
        g.playSound(SoundEvents.TRIDENT_THROW, 1.5F, 0.6F);
        return g;
    }

    /** De onde sai a corrente: mao esquerda do Pudge; mao direita de quem usa a arma. */
    public static Vec3 mao(LivingEntity quem, float parcial) {
        double lado = quem instanceof Pudge ? 0.62D : -0.55D, altura = quem instanceof Pudge ? 0.48D : 0.62D;
        double giro = Math.toRadians(Mth.rotLerp(parcial, quem.yBodyRotO, quem.yBodyRot));
        double frenteX = -Math.sin(giro), frenteZ = Math.cos(giro);
        double larg = quem.getBbWidth();
        return quem.getPosition(parcial).add(frenteZ * larg * lado + frenteX * larg * 0.5D, quem.getBbHeight() * altura, -frenteX * larg * lado + frenteZ * larg * 0.5D);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(VOLTANDO, false);
    }

    public boolean voltando() {
        return this.entityData.get(VOLTANDO);
    }

    @Nullable
    public LivingEntity preso() {
        return preso;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (!voltando()) this.setPos(this.position().add(this.getDeltaMovement()));      // na volta, quem manda e o servidor
            return;
        }
        if (!(this.getOwner() instanceof LivingEntity dono) || !dono.isAlive() || dono.level() != this.level() || dono.distanceTo(this) > alcance + 12.0D) {
            this.discard();
        } else if (voltando()) {
            voltar(dono);
        } else {
            ir();
        }
    }

    private void ir() {
        Vec3 passo = this.getDeltaMovement();
        HitResult batida = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (batida.getType() == HitResult.Type.MISS) {
            this.setPos(this.position().add(passo));
        } else {
            this.setPos(batida.getLocation());
            this.onHit(batida);
        }
        andou += passo.length();
        if (andou >= alcance) recolher();
    }

    @Override
    protected boolean canHitEntity(Entity alvo) {
        return alvo instanceof LivingEntity && alvo != this.getOwner() && super.canHitEntity(alvo);
    }

    @Override
    protected void onHitEntity(EntityHitResult batida) {
        super.onHitEntity(batida);
        recolher();
        if (!(batida.getEntity() instanceof LivingEntity alvo)) return;
        this.playSound(SoundEvents.TRIDENT_HIT, 1.5F, 0.7F);
        alvo.invulnerableTime = 0;
        boolean pegou = alvo.hurt(this.damageSources().thrown(this, this.getOwner()), dano);      // falso se o escudo segurou
        if (pegou && alvo.isAlive() && alvo.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) < 0.9D) {
            alvo.stopRiding();
            preso = alvo;
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult batida) {
        super.onHitBlock(batida);
        this.playSound(SoundEvents.ANVIL_LAND, 0.6F, 1.6F);
        recolher();
    }

    private void recolher() {
        this.entityData.set(VOLTANDO, true);
        this.setDeltaMovement(Vec3.ZERO);
    }

    private void voltar(LivingEntity dono) {
        Vec3 falta = mao(dono, 1.0F).subtract(this.position());
        if (++volta > VOLTA_MAXIMA) {
            this.discard();
            return;
        }
        if (volta % 3 == 0) this.playSound(SoundEvents.CHAIN_STEP, 1.2F, 0.9F);
        if (preso == null || !preso.isAlive() || preso.level() != this.level()) {
            preso = null;
            if (falta.length() < 1.8D) this.discard();
            else this.setPos(this.position().add(falta.normalize().scale(1.7D)));
            return;
        }
        Vec3 ate = dono.position().subtract(preso.position());
        if (ate.horizontalDistance() < (dono.getBbWidth() + preso.getBbWidth()) / 2.0D + 0.9D) {
            preso.setDeltaMovement(Vec3.ZERO);
            preso.hurtMarked = true;
            this.discard();
            if (dono instanceof Pudge p) p.chegou(preso);
            return;
        }
        double forca = Math.min(1.3D, 0.35D + ate.length() * 0.12D);
        Vec3 puxao = ate.normalize().scale(forca);
        preso.setDeltaMovement(puxao.x, Mth.clamp(ate.y * 0.25D, -0.6D, 0.6D) + 0.1D, puxao.z);
        preso.hurtMarked = true;      // avisa o jogo do jogador puxado
        preso.fallDistance = 0.0F;
        this.setPos(preso.getX(), preso.getY(0.55D), preso.getZ());
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
