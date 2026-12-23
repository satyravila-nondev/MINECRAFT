package com.povosdomundo.entity.monster;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.PatrulhaOrc;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.montaria.Montaria;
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
        mundo.broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(Sons.Voz.JAVALI.dor(), 1.2F, 0.8F);
    }

    @Override
    protected float trombada() {
        return 10.0F;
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
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.JAVALI.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.JAVALI.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.JAVALI.morte(); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.88F; }
}
