package com.povosdomundo.entity.boss;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.portal.Arena;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Urso de espirito, chamado pelo Lone Druid, pelo Cajado do Urso ou pela carta. Luta contra o alvo do dono e some com ele.
 * Nao e gravado com o mundo: quem o chamou chama de novo.
 */
public class UrsoEspiritual extends PathfinderMob implements Golpeador, OwnableEntity {

    private static final double LONGE_DEMAIS = 24.0D;

    private final InvestidaUrso investida = new InvestidaUrso(this, 14.0F, 160);
    @Nullable
    private LivingEntity dono;
    /** Ticks que ainda fica; negativo = enquanto o dono viver. */
    private int resta = -1;

    public UrsoEspiritual(EntityType<? extends UrsoEspiritual> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 0;
        this.setMaxUpStep(1.0F);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0D).add(Attributes.ATTACK_DAMAGE, 16.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.33D).add(Attributes.ARMOR, 8.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.9D).add(Attributes.FOLLOW_RANGE, 48.0D);
    }

    /** O do boss: vida cheia e fica ate um dos dois cair. */
    @Nullable
    static UrsoEspiritual doBoss(LivingEntity druida) {
        return chamar(druida, -1, 200.0D, 16.0D);
    }

    /** O de um jogador: menor na forca e por tempo contado. */
    @Nullable
    public static UrsoEspiritual doJogador(Player jogador, int duracao) {
        return chamar(jogador, duracao, 80.0D, 10.0D);
    }

    @Nullable
    private static UrsoEspiritual chamar(LivingEntity dono, int duracao, double vida, double dano) {
        if (!(dono.level() instanceof ServerLevel mundo)) return null;
        UrsoEspiritual urso = ModEntities.URSO_ESPIRITUAL.get().create(mundo);
        if (urso == null) return null;
        urso.dono = dono;
        urso.resta = duracao;
        urso.getAttribute(Attributes.MAX_HEALTH).setBaseValue(vida);
        urso.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(dano);
        urso.setHealth((float) vida);
        urso.irParaPerto();
        mundo.addFreshEntity(urso);
        urso.brilhar(40);
        urso.playSound(SoundEvents.POLAR_BEAR_WARNING, 2.0F, 0.7F);
        return urso;
    }

    /** O urso que este jogador ja tem por perto, se tiver. */
    public static boolean jaTem(Player jogador) {
        return !jogador.level().getEntitiesOfClass(UrsoEspiritual.class, jogador.getBoundingBox().inflate(48.0D), u -> u.isAlive() && u.dono == jogador).isEmpty();
    }

    /** Um lugar livre ao lado do dono; se nao houver, em cima dele mesmo. */
    private void irParaPerto() {
        if (dono == null) return;
        for (int i = 0; i < 16; i++) {
            double a = Math.toRadians(dono.getYRot()) + Math.PI * 0.125D * (i % 2 == 0 ? i / 2 : -(i + 1) / 2);
            double longe = 1.2D + (dono.getBbWidth() + this.getBbWidth()) * 0.5D;
            double x = dono.getX() + Math.cos(a) * longe, z = dono.getZ() + Math.sin(a) * longe;
            this.moveTo(x, dono.getY(), z, dono.getYRot(), 0.0F);
            BlockPos chao = BlockPos.containing(x, dono.getY() - 0.5D, z);
            if (this.level().noCollision(this) && (this.level().getBlockState(chao).isSolid() || this.level().getBlockState(chao.below()).isSolid())) return;
        }
        this.moveTo(dono.getX(), dono.getY(), dono.getZ(), dono.getYRot(), 0.0F);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel) || !this.isAlive()) return;
        if (dono == null || !dono.isAlive() || dono.level() != this.level() || resta == 0) {
            brilhar(30);
            this.discard();
            return;
        }
        if (resta > 0) resta--;
        if (this.tickCount % 10 == 0) brilhar(1);
        boolean caiu = this.level().dimension() == Arena.DIMENSAO && this.getY() < Arena.CENTRO.getY() - 8;
        if (caiu || this.distanceTo(dono) > LONGE_DEMAIS && dono instanceof Player && dono.onGround()) {
            irParaPerto();
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        }
        escolherAlvo();
        if (this.getTarget() == null && this.distanceTo(dono) > 6.0F && this.tickCount % 10 == 0) this.getNavigation().moveTo(dono, 1.1D);
        investida.tick();
    }

    private void escolherAlvo() {
        LivingEntity alvo = dono instanceof Mob m ? m.getTarget() : null;
        if (dono instanceof Player p) {
            alvo = this.getTarget();
            if (alvo == null || !alvo.isAlive()) {
                LivingEntity bateu = p.getLastHurtMob(), apanhou = p.getLastHurtByMob();
                alvo = apanhou != null && apanhou.isAlive() ? apanhou : bateu != null && bateu.isAlive() ? bateu : null;
            }
        }
        this.setTarget(alvo != null && alvo.isAlive() && this.canAttack(alvo) && this.distanceTo(alvo) < 40.0F ? alvo : null);
    }

    /** Nunca o dono, nem outro bicho do mesmo dono, nem jogadores que o dono nao pode ferir. */
    @Override
    public boolean canAttack(LivingEntity alvo) {
        if (alvo == dono || alvo instanceof OwnableEntity o && dono != null && dono.getUUID().equals(o.getOwnerUUID())) return false;
        if (dono instanceof Player p && alvo instanceof Player outro && !p.canHarmPlayer(outro)) return false;
        return super.canAttack(alvo);
    }

    @Override
    public boolean isAlliedTo(Entity outro) {
        return outro == dono || super.isAlliedTo(outro);
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        return (fonte.getEntity() == null || fonte.getEntity() != dono) && super.hurt(fonte, dano);
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        return !investida.correndo() && super.doHurtTarget(alvo);
    }

    public boolean investindo() {
        return investida.correndo();
    }

    private void brilhar(int quantas) {
        if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getY() + 1.2D, this.getZ(), quantas, 1.0D, 0.8D, 1.0D, 0.0D);
    }

    @Override
    @Nullable
    public UUID getOwnerUUID() {
        return dono == null ? null : dono.getUUID();
    }

    @Override
    @Nullable
    public LivingEntity getOwner() {
        return dono;
    }

    @Override
    public boolean removeWhenFarAway(double distancia) {
        return false;
    }

    @Override
    public boolean canChangeDimensions() {
        return false;
    }

    @Override
    public boolean causeFallDamage(float altura, float fator, DamageSource fonte) {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return SoundEvents.POLAR_BEAR_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.POLAR_BEAR_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.POLAR_BEAR_DEATH; }
    @Override public float getVoicePitch() { return 0.7F; }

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
