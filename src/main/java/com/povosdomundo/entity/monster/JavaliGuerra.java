package com.povosdomundo.entity.monster;

import com.povosdomundo.entity.PatrulhaOrc;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Javali de Guerra: montaria dos orcs. Nao e um monstro: so ataca quem o fere, e por isso os guerreiros nao o cacam.
 * Montado, quem guia e o orc (o jogo passa os caminhos do montador para a montaria) e o alvo do orc vira o alvo da INVESTIDA.
 */
public class JavaliGuerra extends PathfinderMob implements Golpeador {

    /** Altura da sela, de acordo com o modelo em tools/arte/criaturas.py. */
    private static final double SELA = 1.42D;

    private final Investida investida = new Investida(this, 9.0F);
    private boolean patrulha = false;

    public JavaliGuerra(EntityType<? extends JavaliGuerra> type, Level level) {
        super(type, level);
        this.xpReward = 8;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 50.0D).add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.32D).add(Attributes.KNOCKBACK_RESISTANCE, 0.7D)
                .add(Attributes.FOLLOW_RANGE, 24.0D).add(Attributes.ARMOR, 7.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    public double getPassengersRidingOffset() {
        return SELA;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        if (this.getFirstPassenger() instanceof RaceWarrior orc) this.setTarget(orc.getTarget());
        investida.tick();
    }

    /** Ferir a montaria e comprar briga com o montador. */
    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean feriu = super.hurt(fonte, dano);
        if (feriu && !this.level().isClientSide && this.getFirstPassenger() instanceof RaceWarrior orc && orc.getTarget() == null
                && fonte.getEntity() instanceof LivingEntity quem && quem != orc && orc.canAttack(quem)) {
            orc.setTarget(quem);
        }
        return feriu;
    }

    // ------------------------------------------------------------------ patrulha
    public void entrarNaPatrulha() {
        patrulha = true;
    }

    @Override
    public boolean removeWhenFarAway(double distanciaAoQuadrado) {
        return patrulha && distanciaAoQuadrado > PatrulhaOrc.LONGE * PatrulhaOrc.LONGE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (patrulha) tag.putBoolean("Patrulha", true);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        patrulha = tag.getBoolean("Patrulha");
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.8F; }

    // ------------------------------------------------------------------ animacao
    private final Movimento movimento = new Movimento();

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ESPECIAL) movimento.especial(this.tickCount);
        else super.handleEntityEvent(evento);
    }
}
