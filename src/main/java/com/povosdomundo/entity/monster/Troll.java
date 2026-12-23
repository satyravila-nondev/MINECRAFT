package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Troll da Montanha: inimigo natural dos anoes.
 * - REGENERACAO: recupera vida no escuro.
 * - PEDRA AO SOL: sob o sol fica lento e fraco (os anoes atacam de dia!).
 * - TERREMOTO: a cada 6 s ergue os bracos e golpeia o chao, ferindo e empurrando quem ainda estiver em volta.
 */
public class Troll extends Monster implements Golpeador {

    private int slamCooldown = 60;
    private int preparo = 0;

    public Troll(EntityType<? extends Troll> type, Level level) {
        super(type, level);
        this.xpReward = 20;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 80.0D).add(Attributes.ATTACK_DAMAGE, 10.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.26D).add(Attributes.ARMOR, 6.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).add(Attributes.FOLLOW_RANGE, 28.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 10.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        RaceEnemy.addTargets(this, this.targetSelector, Race.ANAO);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        boolean sun = RaceEnemy.inSunlight(this);
        if (sun) {
            if (this.tickCount % 40 == 0) {
                this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, true));
                this.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, true));
                if (this.level() instanceof ServerLevel s) {
                    s.sendParticles(ParticleTypes.ASH, this.getX(), this.getY() + 2.0D, this.getZ(), 8, 0.6D, 0.8D, 0.6D, 0.0D);
                }
            }
        } else if (this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) {
            this.heal(1.0F);
        }
        if (slamCooldown > 0) slamCooldown--;
        LivingEntity target = this.getTarget();
        if (target != null && slamCooldown == 0 && this.distanceTo(target) < 4.5F && this.onGround()) {
            slamCooldown = 120;
            preparo = PREPARO;
            this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
            this.playSound(Sons.Voz.TROLL.ambiente(), 1.6F, 0.9F);
        } else if (preparo > 0) {
            this.getNavigation().stop();
            if (--preparo == 0) RaceEnemy.slam(this, 4.0D, sun ? 4.0F : 7.0F, 1.2D);
        }
    }

    /** Quem monta no Alfa cansado senta nos ombros. */
    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight() * 0.88D;
    }

    @Override public float getVoicePitch() { return super.getVoicePitch() * com.povosdomundo.alfa.Alfas.voz(this); }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.TROLL.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.TROLL.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.TROLL.morte(); }

    /** Durante o aviso do golpe especial ele nao da golpes comuns: da tempo de sair de perto. */
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity alvo) {
        return preparo == 0 && super.doHurtTarget(alvo);
    }

    public boolean preparando() {
        return preparo > 0;
    }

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
