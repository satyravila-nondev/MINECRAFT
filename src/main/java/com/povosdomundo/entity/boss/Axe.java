package com.povosdomundo.entity.boss;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.anim.Golpe;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Boss do portao 2.
 * - PROVOCACAO: ergue os bracos (0,6 s de aviso) e grita. Quem estiver perto e a vista e arrastado ate ele por 3 s,
 *   e nesse tempo ele fica mais resistente. Da para se afastar antes do grito ou ficar atras de um pilar.
 * - GIRO: a cada 4 golpes corpo a corpo que leva (3 na furia), gira o machado e fere todos em volta.
 *   No penultimo golpe o machado solta faiscas: e a hora de recuar. Flechas nao contam.
 * - EXECUCAO: contra quem tem pouca vida, salta com o machado no alto. O golpe quase sempre mata.
 *   Da para sair de baixo, se curar antes da queda ou bloquear com o escudo, que fica quebrado por uns segundos.
 */
public class Axe extends BossDaArena {

    private enum Especial { NENHUM, PROVOCACAO, GIRO, EXECUCAO }

    public static final double ALCANCE_GRITO = 10.0D, ALCANCE_GIRO = 4.0D;
    /** Parte da vida abaixo da qual ele executa. */
    public static final float POUCA_VIDA = 0.30F;
    private static final double ALCANCE_EXECUCAO = 6.0D, RAIO_EXECUCAO = 3.4D;
    private static final float DANO_GIRO = 11.0F, DANO_EXECUCAO = 60.0F, CURA_EXECUCAO = 40.0F;
    private static final int TEMPO_PROVOCADO = 60, IMPACTO_GIRO = 9;
    private static final AttributeModifier PELE_DURA = new AttributeModifier(UUID.fromString("6c0f5c1e-52d4-4f0f-9c53-3d6b2a8f7e10"),
            "Provocacao do Axe", 10.0D, AttributeModifier.Operation.ADDITION);

    private Especial especial = Especial.NENHUM;
    private int relogio = 0;
    private int esperaGrito = 80, esperaExecucao = 40;
    private int apanhou = 0;
    private int provocando = 0;
    private final List<LivingEntity> provocados = new ArrayList<>();
    @Nullable
    private LivingEntity condenado;

    public Axe(EntityType<? extends Axe> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.RED);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.MACHADO_REDEMOINHO.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 600.0D).add(Attributes.ATTACK_DAMAGE, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.30D).add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public int portao() {
        return 2;
    }

    @Override
    public Golpe golpe() {
        return Golpe.PESADA;
    }

    @Override
    protected boolean ocupado() {
        return especial != Especial.NENHUM;
    }

    @Override
    protected void enfurecer() {
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.36D);
        esperaGrito = Math.min(esperaGrito, 20);
    }

    private int golpesParaGirar() {
        return emFuria() ? 3 : 4;
    }

    @Override
    protected void lutar() {
        if (esperaGrito > 0) esperaGrito--;
        if (esperaExecucao > 0) esperaExecucao--;
        if (provocando > 0) segurarProvocados();
        LivingEntity alvo = this.getTarget();
        switch (especial) {
            case PROVOCACAO -> provocar();
            case GIRO -> girar();
            case EXECUCAO -> executar();
            default -> {
                if (apanhou >= golpesParaGirar()) {
                    comecar(Especial.GIRO, EVENTO_GIRO, SoundEvents.PLAYER_ATTACK_STRONG);
                } else if (esperaExecucao == 0 && comPoucaVida(alvo) && this.onGround() && this.distanceTo(alvo) < ALCANCE_EXECUCAO && this.hasLineOfSight(alvo)) {
                    saltar(alvo);
                } else if (esperaGrito == 0 && serve(alvo) && this.distanceTo(alvo) < ALCANCE_GRITO && this.hasLineOfSight(alvo)) {
                    comecar(Especial.PROVOCACAO, EVENTO_PROVOCAR, SoundEvents.PIGLIN_BRUTE_ANGRY);
                }
            }
        }
    }

    private void comecar(Especial qual, byte evento, SoundEvent som) {
        especial = qual;
        relogio = 0;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, evento);
        this.playSound(som, 2.0F, 0.6F);
    }

    private void acabar() {
        especial = Especial.NENHUM;
        relogio = 0;
    }

    // ------------------------------------------------------------------ provocacao
    private void provocar() {
        this.getNavigation().stop();
        if (++relogio == PREPARO) {
            double alcance = ALCANCE_GRITO + (emFuria() ? 2.0D : 0.0D);
            esperaGrito = emFuria() ? 160 : 240;
            provocando = TEMPO_PROVOCADO;
            provocados.clear();
            for (LivingEntity e : emVolta(alcance, 3.0D)) {
                if (!this.canAttack(e) || !this.hasLineOfSight(e)) continue;
                provocados.add(e);
                if (e instanceof Mob m) m.setTarget(this);
            }
            var armadura = this.getAttribute(Attributes.ARMOR);
            if (!armadura.hasModifier(PELE_DURA)) armadura.addTransientModifier(PELE_DURA);
            this.playSound(SoundEvents.RAVAGER_ROAR, 3.0F, 0.9F);
            anel(ParticleTypes.ANGRY_VILLAGER, alcance * 0.5D, 18, 1.6D);
            anel(ParticleTypes.CLOUD, alcance, 40, 0.2D);
        }
        if (relogio >= PREPARO * 2) acabar();
    }

    /** Arrasta os provocados para perto dele, devagar: da para lutar, mas nao para fugir. */
    private void segurarProvocados() {
        if (--provocando == 0) {
            provocados.clear();
            this.getAttribute(Attributes.ARMOR).removeModifier(PELE_DURA);
            return;
        }
        if (provocando % 4 != 0) return;
        for (LivingEntity e : provocados) {
            if (!serve(e) || this.distanceToSqr(e) > 400.0D) continue;
            double dx = this.getX() - e.getX(), dz = this.getZ() - e.getZ(), longe = Math.sqrt(dx * dx + dz * dz);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 1, false, false), this);
            if (longe < 2.6D) continue;
            double forca = Math.min(0.55D, 0.25D + longe * 0.04D);
            e.setDeltaMovement(dx / longe * forca, e.getDeltaMovement().y, dz / longe * forca);
            e.hurtMarked = true;
            if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.ANGRY_VILLAGER, e.getX(), e.getY() + e.getBbHeight() + 0.3D, e.getZ(), 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
    }

    public boolean provocando() {
        return provocando > 0;
    }

    // ------------------------------------------------------------------ giro
    private void girar() {
        this.getNavigation().stop();
        if (++relogio == IMPACTO_GIRO) {
            apanhou = 0;
            this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.6F);
            anel(ParticleTypes.SWEEP_ATTACK, 2.6D, 10, 1.3D);
            for (LivingEntity e : emVolta(ALCANCE_GIRO, 1.5D)) {
                if (this.canAttack(e) && e.hurt(this.damageSources().mobAttack(this), DANO_GIRO)) e.knockback(0.7D, this.getX() - e.getX(), this.getZ() - e.getZ());
            }
        }
        if (relogio >= PREPARO * 2) acabar();
    }

    public boolean girando() {
        return especial == Especial.GIRO;
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean doeu = super.hurt(fonte, dano);
        if (doeu && this.acordado() && this.isAlive() && !girando() && fonte.getEntity() instanceof LivingEntity && fonte.getDirectEntity() == fonte.getEntity()) {
            if (++apanhou == golpesParaGirar() - 1 && this.level() instanceof ServerLevel s) {      // aviso: o proximo faz girar
                this.playSound(SoundEvents.GRINDSTONE_USE, 1.6F, 1.4F);
                s.sendParticles(ParticleTypes.LAVA, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(), 10, 0.8D, 0.5D, 0.8D, 0.0D);
            }
        }
        return doeu;
    }

    // ------------------------------------------------------------------ execucao
    private boolean comPoucaVida(@Nullable LivingEntity alvo) {
        return serve(alvo) && alvo.getHealth() <= alvo.getMaxHealth() * POUCA_VIDA;
    }

    private void saltar(LivingEntity alvo) {
        comecar(Especial.EXECUCAO, EVENTO_ESPECIAL, SoundEvents.PIGLIN_BRUTE_ANGRY);
        condenado = alvo;
        double dx = alvo.getX() - this.getX(), dz = alvo.getZ() - this.getZ(), longe = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
        double passo = Math.max(0.0D, longe - 1.8D) / 7.6D;
        this.setDeltaMovement(dx / longe * passo, 0.48D, dz / longe * passo);
        this.hasImpulse = true;
    }

    private void executar() {
        this.getNavigation().stop();
        if (condenado != null) this.getLookControl().setLookAt(condenado, 60.0F, 60.0F);
        if (++relogio == PREPARO) {
            esperaExecucao = 70;
            this.playSound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
            anel(ParticleTypes.CRIT, 1.6D, 24, 0.2D);
            if (comPoucaVida(condenado) && this.distanceToSqr(condenado) < RAIO_EXECUCAO * RAIO_EXECUCAO) {
                condenado.invulnerableTime = 0;
                condenado.hurt(this.damageSources().mobAttack(this), DANO_EXECUCAO);
                if (condenado.isDeadOrDying()) comemorar();
            }
            condenado = null;
        }
        if (relogio >= PREPARO * 2) acabar();
    }

    /** Executou alguem: recupera vida e corre atras do proximo. */
    private void comemorar() {
        this.heal(CURA_EXECUCAO);
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1), this);
        this.playSound(SoundEvents.RAVAGER_CELEBRATE, 3.0F, 0.7F);
        anel(ParticleTypes.HEART, 1.0D, 6, 3.0D);
    }

    public boolean executando() {
        return especial == Especial.EXECUCAO;
    }

    /** O golpe da execucao derruba o escudo de quem bloquear. */
    @Override
    public boolean canDisableShield() {
        return executando() || super.canDisableShield();
    }

    // ------------------------------------------------------------------ apoio
    private List<LivingEntity> emVolta(double raio, double altura) {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(raio, altura, raio), e -> {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ(), r = raio + e.getBbWidth() * 0.5D;
            return e != this && e.isAlive() && dx * dx + dz * dz <= r * r;
        });
    }

    private void anel(SimpleParticleType tipo, double raio, int quantas, double altura) {
        if (!(this.level() instanceof ServerLevel s)) return;
        for (int i = 0; i < quantas; i++) {
            double a = Math.PI * 2.0D * i / quantas;
            s.sendParticles(tipo, this.getX() + Math.cos(a) * raio, this.getY() + altura, this.getZ() + Math.sin(a) * raio, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PIGLIN_BRUTE_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PIGLIN_BRUTE_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PIGLIN_BRUTE_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.6F; }
}
