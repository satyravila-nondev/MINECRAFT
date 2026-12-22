package com.povosdomundo.entity.monster;

import com.povosdomundo.entity.PatrulhaOrc;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/**
 * Javali de Guerra: montaria dos orcs. Nao e um monstro: so ataca quem o fere, e por isso os guerreiros nao o cacam.
 * Montado, quem guia e o orc (o jogo passa os caminhos do montador para a montaria) e o alvo do orc vira o alvo da INVESTIDA.
 * Solto ou sem dono, um jogador pode doma-lo; montado por ele, a tecla de pulo faz a INVESTIDA.
 */
public class JavaliGuerra extends Montaria {

    /** Altura da sela, de acordo com o modelo em tools/arte/criaturas.py. */
    private static final double SELA = 1.42D;

    private final Investida investida = new Investida(this, 9.0F);
    private boolean patrulha = false;
    /** Investida mandada pelo jogador: ticks que faltam e quem ja levou a trombada. */
    private static final int CORRIDA = 14;
    private static final float TROMBADA = 10.0F;
    private int correndo = 0;
    private final Set<Integer> atingidos = new HashSet<>();

    public JavaliGuerra(EntityType<? extends JavaliGuerra> type, Level level) {
        super(type, level);
        this.xpReward = 8;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(50.0D, 0.32D, 0.6D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.7D).add(Attributes.ARMOR, 7.0D);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, false));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override public int cores() { return 3; }
    @Override protected int descanso() { return 70; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.CARROT, Items.POTATO, Items.BEETROOT);
    }

    /** Criado pelos orcs, ja anda de sela; o jogador precisa por a dele. */
    @Override
    public boolean mostraSela() {
        return !this.isTamed() && !this.isBaby() || super.mostraSela();
    }

    /** Pesado: com o jogador em cima nao acompanha o lobo nem o cervo. */
    @Override
    protected float getRiddenSpeed(Player p) {
        return super.getRiddenSpeed(p) * 0.75F;
    }

    @Override
    protected void executeRidersJump(float forca, Vec3 rumo) {
        arrancar(forca, 1.25D);
    }

    @Override
    protected void habilidade(ServerLevel mundo) {
        correndo = CORRIDA;
        atingidos.clear();
        mundo.broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.RAVAGER_ROAR, 0.8F, 1.6F);
    }

    private void atropelar(ServerLevel mundo) {
        correndo--;
        LivingEntity guia = this.getControllingPassenger();
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.getYRot());
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5D, 0.2D, 0.5D).move(frente.scale(0.8D)))) {
            if (e == this || e == guia || !this.canAttack(e) || e.isAlliedTo(this) || e instanceof Montaria m && m.isTamed()) continue;
            if (guia instanceof Player p && e instanceof Player outro && !p.canHarmPlayer(outro) || !atingidos.add(e.getId())) continue;
            e.hurt(guia == null ? this.damageSources().mobAttack(this) : this.damageSources().mobAttack(guia), TROMBADA);
            e.push(frente.x * 1.4D, 0.45D, frente.z * 1.4D);
            e.hurtMarked = true;
        }
        if (correndo % 2 == 0) mundo.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1D, this.getZ(), 3, 0.4D, 0.0D, 0.4D, 0.0D);
    }

    @Override
    protected double assento() {
        return SELA;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        if (this.getFirstPassenger() instanceof RaceWarrior orc) this.setTarget(orc.getTarget());
        if (this.level() instanceof ServerLevel mundo && correndo > 0) atropelar(mundo);
        if (!(this.getControllingPassenger() instanceof Player)) investida.tick();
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
    protected void aoDomar() {
        patrulha = false;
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

    @Override protected SoundEvent passo() { return SoundEvents.HOGLIN_STEP; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.HOGLIN_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.HOGLIN_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.HOGLIN_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.8F; }
}
