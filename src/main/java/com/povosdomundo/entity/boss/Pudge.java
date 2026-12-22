package com.povosdomundo.entity.boss;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.anim.Golpe;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import javax.annotation.Nullable;

/**
 * Boss do portao 1.
 * - GANCHO: de longe, gira a corrente (0,6 s de aviso) e a lanca em linha reta. Quem for pego e puxado ate ele.
 *   Da para sair da frente, bloquear com escudo ou ficar atras de um pilar.
 * - NUVEM: de perto, solta um gas que envenena e deixa lento. O veneno nunca mata sozinho.
 * - FURIA na metade da vida: mais rapido, nuvem maior e, ao puxar alguem, segura e morde, recuperando vida.
 *   Bater nele enquanto morde faz soltar.
 */
public class Pudge extends BossDaArena {

    public static final double ALCANCE_GANCHO = 26.0D;
    private static final double PERTO_DEMAIS = 5.0D;
    private static final float DANO_GANCHO = 7.0F, DANO_MORDIDA = 6.0F, CURA_MORDIDA = 8.0F;
    /** Dano que ele aguenta mordendo antes de soltar. */
    private static final float SOLTA_COM = 15.0F;
    private static final DustParticleOptions GAS = new DustParticleOptions(new Vector3f(0.45F, 0.66F, 0.18F), 3.0F);

    private int esperaGancho = 60, preparo = 0;
    private int esperaNuvem = 100, nuvem = 0;
    private int mordidas = 0, esperaMordida = 0;
    private float danoMordendo = 0.0F;
    @Nullable
    private Gancho gancho;
    @Nullable
    private LivingEntity presa;

    public Pudge(EntityType<? extends Pudge> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.GREEN);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CUTELO_ACOUGUEIRO.get()));
        this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.GANCHO_ACOUGUEIRO.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        this.setDropChance(EquipmentSlot.OFFHAND, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 500.0D).add(Attributes.ATTACK_DAMAGE, 18.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.ARMOR, 10.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    public int portao() {
        return 1;
    }

    @Override
    public Golpe golpe() {
        return Golpe.ACOUGUE;
    }

    @Override
    protected boolean ocupado() {
        return preparo > 0 || gancho != null || mordidas > 0;
    }

    @Override
    protected void enfurecer() {
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
        esperaGancho = Math.min(esperaGancho, 20);
        esperaNuvem = 0;
    }

    @Override
    protected void lutar() {
        LivingEntity alvo = this.getTarget();
        if (gancho != null && gancho.isRemoved()) gancho = null;
        if (gancho == null && preparo == 0 && this.getOffhandItem().isEmpty()) {
            this.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.GANCHO_ACOUGUEIRO.get()));      // o gancho voltou para a mao
        }
        if (esperaGancho > 0) esperaGancho--;
        if (preparo > 0) preparar(alvo);
        else if (gancho != null) this.getNavigation().stop();
        else if (mordidas > 0) morder();
        else if (esperaGancho == 0 && serve(alvo) && this.distanceTo(alvo) > PERTO_DEMAIS && this.distanceTo(alvo) < ALCANCE_GANCHO - 2.0D
                && this.onGround() && this.hasLineOfSight(alvo)) {
            preparo = PREPARO;
            this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
            this.playSound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
            this.playSound(SoundEvents.HOGLIN_ANGRY, 2.0F, 0.6F);
        }
        nuvem(alvo);
    }

    // ------------------------------------------------------------------ gancho
    private void preparar(@Nullable LivingEntity alvo) {
        this.getNavigation().stop();
        if (!serve(alvo)) {
            preparo = 0;
            esperaGancho = 40;
            return;
        }
        this.getLookControl().setLookAt(alvo, 60.0F, 60.0F);
        double dx = alvo.getX() - this.getX(), dz = alvo.getZ() - this.getZ();
        this.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
        this.setYBodyRot(this.getYRot());
        if (--preparo > 0) {
            if (preparo % 4 == 0) this.playSound(SoundEvents.CHAIN_STEP, 2.0F, 0.8F);
            return;
        }
        esperaGancho = emFuria() ? 90 : 140;
        Vec3 mira = alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D);
        gancho = Gancho.lancar(this, mira.subtract(Gancho.mao(this, 1.0F)), ALCANCE_GANCHO, DANO_GANCHO);
        this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
    }

    public boolean ganchoNoAr() {
        return gancho != null;
    }

    /** O gancho trouxe alguem ate ele. */
    void chegou(LivingEntity quem) {
        this.setTarget(quem instanceof net.minecraft.world.entity.player.Player ? quem : this.getTarget());
        if (!emFuria()) return;
        presa = quem;
        mordidas = 3;
        esperaMordida = 8;
        danoMordendo = 0.0F;
    }

    private void morder() {
        this.getNavigation().stop();
        if (!serve(presa) || this.distanceTo(presa) > 4.0F) {
            soltar();
            return;
        }
        this.getLookControl().setLookAt(presa, 60.0F, 60.0F);
        presa.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 5, false, false), this);
        if (--esperaMordida > 0) return;
        esperaMordida = 12;
        mordidas--;
        presa.invulnerableTime = 0;
        this.swing(InteractionHand.MAIN_HAND);
        this.playSound(SoundEvents.PLAYER_BURP, 1.5F, 0.5F);
        if (presa.hurt(this.damageSources().mobAttack(this), DANO_MORDIDA)) {
            this.heal(CURA_MORDIDA);
            if (this.level() instanceof ServerLevel s) {
                s.sendParticles(ParticleTypes.CRIMSON_SPORE, presa.getX(), presa.getY() + 1.0D, presa.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.0D);
                s.sendParticles(ParticleTypes.HEART, this.getX(), this.getY() + this.getBbHeight(), this.getZ(), 3, 0.8D, 0.3D, 0.8D, 0.0D);
            }
        }
        if (mordidas == 0) soltar();
    }

    private void soltar() {
        mordidas = 0;
        presa = null;
    }

    public boolean mordendo() {
        return mordidas > 0;
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean doeu = super.hurt(fonte, dano);
        if (doeu && mordidas > 0 && (danoMordendo += dano) >= SOLTA_COM) {
            soltar();
            this.playSound(SoundEvents.SHIELD_BREAK, 1.5F, 0.7F);
        }
        return doeu;
    }

    // ------------------------------------------------------------------ nuvem
    private void nuvem(@Nullable LivingEntity alvo) {
        double raio = emFuria() ? 6.0D : 4.5D;
        if (nuvem == 0) {
            if (esperaNuvem > 0) esperaNuvem--;
            else if (serve(alvo) && this.distanceTo(alvo) < 8.0F) {
                nuvem = emFuria() ? 150 : 100;
                this.playSound(SoundEvents.PUFFER_FISH_BLOW_OUT, 2.5F, 0.5F);
            }
            return;
        }
        if (--nuvem == 0) esperaNuvem = emFuria() ? 120 : 180;
        if (!(this.level() instanceof ServerLevel mundo)) return;
        if (nuvem % 2 == 0) {
            mundo.sendParticles(GAS, this.getX(), this.getY() + 0.9D, this.getZ(), emFuria() ? 16 : 10, raio * 0.45D, 0.5D, raio * 0.45D, 0.0D);
            mundo.sendParticles(ParticleTypes.SNEEZE, this.getX(), this.getY() + 0.4D, this.getZ(), 5, raio * 0.4D, 0.2D, raio * 0.4D, 0.01D);
        }
        if (nuvem % 25 != 0) return;
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(raio, 1.0D, raio), e -> e != this && e.isAlive())) {
            double dx = e.getX() - this.getX(), dz = e.getZ() - this.getZ();
            if (dx * dx + dz * dz > raio * raio) continue;
            e.addEffect(new MobEffectInstance(MobEffects.POISON, 60, emFuria() ? 1 : 0), this);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0), this);
        }
    }

    public boolean naNuvem() {
        return nuvem > 0;
    }

    /** O proprio gas nao faz nada com ele. */
    @Override
    public boolean canBeAffected(MobEffectInstance efeito) {
        return efeito.getEffect() != MobEffects.POISON && super.canBeAffected(efeito);
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.RAVAGER_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.55F; }
}
