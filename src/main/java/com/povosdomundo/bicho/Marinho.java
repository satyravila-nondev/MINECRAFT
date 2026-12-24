package com.povosdomundo.bicho;

import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Os que so vivem na agua: agua-viva, arraia, cavalo-marinho e tubarao. Como os enfeites, nao calculam caminho: escolhem um ponto com agua
 * por perto e nadam ate la. A agua-viva queima quem encosta; o tubarao so caca jogador ferido; os outros se afastam de quem chega.
 */
public class Marinho extends WaterAnimal implements Golpeador {

    private final Bichos.Especie especie;
    private final Movimento movimento = new Movimento();
    private int tempo, descanso, susto;
    @Nullable private Vec3 alvo;
    @Nullable private Player presa;
    /** So na tela: dentro da agua, de 0 a 1, e a curva, de -1 a 1. O primeiro e o do tick anterior. */
    private final float[] nado = {1.0F, 1.0F}, curva = new float[2];

    public Marinho(EntityType<? extends Marinho> tipo, Level mundo, Bichos.Especie especie) {
        super(tipo, mundo);
        this.especie = especie;
    }

    public Bichos.Especie especie() {
        return especie;
    }

    private boolean e(Bichos.Especie qual) {
        return especie == qual;
    }

    // ------------------------------------------------------------------ cabeca
    @Override
    protected void customServerAiStep() {
        this.setNoGravity(this.isInWater());
        if (!this.isInWater()) {      // fora da agua, se debate
            if (this.onGround() && this.tickCount % 12 == 0) this.setDeltaMovement((this.random.nextDouble() - 0.5D) * 0.2D, 0.3D, (this.random.nextDouble() - 0.5D) * 0.2D);
            return;
        }
        if (descanso > 0) descanso--;
        if (susto > 0) susto--;
        if ((this.tickCount + this.getId()) % 10 == 0) olharEmVolta();
        if (presa != null) cacar();
        if (alvo == null || --tempo <= 0 || this.horizontalCollision || alvo.distanceToSqr(this.position()) < 1.0D) escolher();
        if (alvo != null) nadar(alvo.subtract(this.position()), presa != null ? 0.42D : susto > 0 ? 0.34D : passo());
        else this.setDeltaMovement(this.getDeltaMovement().scale(0.9D));
    }

    private double passo() {
        return switch (especie) {
            case AGUA_VIVA -> 0.05D;
            case CAVALO_MARINHO -> 0.07D;
            case ARRAIA -> 0.15D;
            default -> 0.20D;
        };
    }

    private void nadar(Vec3 falta, double passo) {
        Vec3 v = this.getDeltaMovement();
        v = v.add(falta.normalize().scale(passo).subtract(v).scale(0.25D));
        this.setDeltaMovement(v);
        if (e(Bichos.Especie.AGUA_VIVA) || v.horizontalDistanceSqr() < 1.0E-5D) return;
        this.setYRot(Mth.approachDegrees(this.getYRot(), (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F, presa != null ? 14.0F : 6.0F));
        this.yBodyRot = this.yHeadRot = this.getYRot();
        float sobe = e(Bichos.Especie.CAVALO_MARINHO) ? 0.0F : (float) -(Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG);
        this.setXRot(Mth.approachDegrees(this.getXRot(), Mth.clamp(sobe, -40.0F, 40.0F), 4.0F));
    }

    /** Um ponto por perto que tenha agua em volta. Se nao achar, tenta de novo no proximo tick. */
    private void escolher() {
        alvo = null;
        double longe = switch (especie) {
            case AGUA_VIVA, CAVALO_MARINHO -> 4.0D;
            case ARRAIA -> 9.0D;
            default -> 14.0D;
        };
        double a = this.random.nextDouble() * Math.PI * 2.0D, r = longe * (0.4D + this.random.nextDouble() * 0.6D);
        BlockPos.MutableBlockPos p = BlockPos.containing(this.getX() + Math.cos(a) * r, this.getY() + (this.random.nextDouble() - 0.5D) * longe * 0.6D, this.getZ() + Math.sin(a) * r).mutable();
        if (!this.level().hasChunkAt(p) || !agua(p)) return;
        if (e(Bichos.Especie.ARRAIA)) for (int i = 0; i < 6 && agua(p.below()); i++) p.move(0, -1, 0);      // rente ao fundo
        alvo = Vec3.atCenterOf(p);
        tempo = 60 + this.random.nextInt(120);
    }

    private boolean agua(BlockPos p) {
        return this.level().getFluidState(p).is(FluidTags.WATER) && this.level().getFluidState(p.above()).is(FluidTags.WATER);
    }

    /** Duas vezes por segundo. */
    private void olharEmVolta() {
        switch (especie) {
            case AGUA_VIVA -> {
                for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(0.15D), p -> !p.isCreative() && !p.isSpectator())) queimar(p);
            }
            case TUBARAO -> {
                if (presa != null && !(presa.isAlive() && presa.isInWater() && quer(presa) && presa.distanceToSqr(this) < 576.0D)) presa = null;
                if (presa != null || susto > 0) return;
                for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(16.0D), p -> p.isInWater() && quer(p) && this.hasLineOfSight(p))) presa = p;
            }
            default -> {
                Player p = this.level().getNearestPlayer(this, 4.0D);
                if (p != null && !p.isCrouching() && susto == 0) fugir(p);
            }
        }
    }

    private void fugir(LivingEntity de) {
        Vec3 v = this.position().subtract(de.position()).multiply(1.0D, 0.3D, 1.0D).normalize().scale(8.0D);
        presa = null;
        susto = 50;
        tempo = 50;
        alvo = this.position().add(v);
        if (!agua(BlockPos.containing(alvo))) escolher();
    }

    // ------------------------------------------------------------------ agua-viva e tubarao
    public void queimar(LivingEntity quem) {
        if (quem.hurt(this.damageSources().mobAttack(this), 1.0F)) quem.addEffect(new MobEffectInstance(MobEffects.POISON, 50), this);
    }

    /** So interessa quem ja perdeu vida. */
    public boolean quer(Player p) {
        return this.level().getDifficulty() != Difficulty.PEACEFUL && !p.isCreative() && !p.isSpectator() && p.getHealth() < p.getMaxHealth();
    }

    private void cacar() {
        alvo = presa.position().add(0.0D, presa.getBbHeight() * 0.4D, 0.0D);
        tempo = 20;
        if (descanso > 0 || !this.getBoundingBox().inflate(0.6D).intersects(presa.getBoundingBox())) return;
        descanso = 35;
        this.swing(InteractionHand.MAIN_HAND);
        this.doHurtTarget(presa);
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean feriu = super.hurt(fonte, dano);
        if (feriu && this.isAlive() && !this.level().isClientSide && fonte.getEntity() instanceof LivingEntity quem && !e(Bichos.Especie.AGUA_VIVA)) fugir(quem);
        return feriu;
    }

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    // ------------------------------------------------------------------ corpo
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) return;
        nado[0] = nado[1];
        nado[1] = Mth.approach(nado[1], this.isInWater() ? 1.0F : 0.0F, 0.12F);
        curva[0] = curva[1];
        curva[1] = Mth.approach(curva[1], Mth.clamp(Mth.wrapDegrees(this.getYRot() - this.yRotO) / 6.0F, -1.0F, 1.0F), 0.08F);
    }

    public float nado(float parcial) { return Mth.lerp(parcial, nado[0], nado[1]); }
    public float curva(float parcial) { return Mth.lerp(parcial, curva[0], curva[1]); }

    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean canBeLeashed(Player p) { return false; }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions d) {
        return d.height * 0.6F;
    }

    @Override public int getAmbientSoundInterval() { return 300; }
    @Override protected float getSoundVolume() { return 0.4F; }
    @Override protected SoundEvent getSwimSound() { return SoundEvents.FISH_SWIM; }
    @Override protected SoundEvent getAmbientSound() { return especie.voz.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return especie.voz.dor(); }
    @Override protected SoundEvent getDeathSound() { return especie.voz.morte(); }
}
