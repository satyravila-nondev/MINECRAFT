package com.povosdomundo.mata;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Curupira: o dono da mata. Vem em tres jeitos: com RAIVA de quem cacou demais, em VISITA para dar o Assobio a quem respeita, e para AJUDAR quem o chama.
 * Nao morre: vencido, ri e some. Salta de um canto para outro e prende os pes do alvo com raizes.
 */
public class Curupira extends PathfinderMob implements Golpeador {

    public enum Jeito { SOLTO, RAIVA, VISITA, AJUDA }

    private Jeito jeito = Jeito.SOLTO;
    @Nullable
    private UUID quem;
    @Nullable
    private ServerPlayer jogador;
    private int vida = 0, preparo = 0, raiz = 70, salto = 60;
    private boolean entregou;

    public Curupira(EntityType<? extends Curupira> tipo, Level mundo) {
        super(tipo, mundo);
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes().add(Attributes.MAX_HEALTH, 80.0D).add(Attributes.ATTACK_DAMAGE, 6.0D).add(Attributes.MOVEMENT_SPEED, 0.34D)
                .add(Attributes.ARMOR, 4.0D).add(Attributes.FOLLOW_RANGE, 40.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.3D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.8D) {
            @Override
            public boolean canUse() {
                return jeito != Jeito.VISITA && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 16.0F));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    // ------------------------------------------------------------------ chegar
    @Nullable
    private static Curupira chegar(ServerPlayer p, Jeito jeito, double longe, float meio, float leque) {
        ServerLevel mundo = p.serverLevel();
        BlockPos onde = Caca.canto(p, longe, meio, leque);
        if (onde == null) return null;
        Curupira c = ModEntities.CURUPIRA.get().create(mundo);
        if (c == null) return null;
        c.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, p.getYRot() + 180.0F, 0.0F);
        c.jeito = jeito;
        c.quem = p.getUUID();
        c.cobra = p.blockPosition();
        c.jogador = p;
        c.getAttribute(Attributes.MAX_HEALTH).setBaseValue(MataConfig.CURUPIRA_VIDA.get());
        c.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(MataConfig.CURUPIRA_DANO.get());
        c.setHealth(c.getMaxHealth());
        c.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, p.getEyePosition());
        mundo.addFreshEntity(c);
        c.fumaca();
        return c;
    }

    /** Vem cobrar de quem cacou demais. */
    @Nullable
    public static Curupira cacar(ServerPlayer p) {
        if (!p.serverLevel().getEntitiesOfClass(Curupira.class, p.getBoundingBox().inflate(64.0D), c -> p.getUUID().equals(c.quem)).isEmpty()) return null;
        Curupira c = chegar(p, Jeito.RAIVA, 9.0D, 0.0F, 120.0F);
        if (c == null) return null;
        c.playSound(Sons.CURUPIRA_RI.get(), 2.0F, 0.8F);
        c.setTarget(p);
        p.displayClientMessage(Mata.texto("caca.4").withStyle(ChatFormatting.RED), false);
        return c;
    }

    /** Vem dar o Assobio. */
    @Nullable
    public static Curupira visitar(ServerPlayer p) {
        Curupira c = chegar(p, Jeito.VISITA, 5.0D, 0.0F, 60.0F);
        if (c == null) {
            p.getInventory().placeItemBackInInventory(new ItemStack(Mata.ASSOBIO.get()));
            return null;
        }
        c.vida = 240;
        c.playSound(Sons.ASSOBIO_MATA.get(), 1.5F, 1.0F);
        return c;
    }

    /** Vem ajudar quem usou o Assobio. */
    @Nullable
    public static Curupira ajudar(ServerPlayer p) {
        Curupira c = chegar(p, Jeito.AJUDA, 3.5D, 0.0F, 140.0F);
        if (c != null) {
            c.vida = MataConfig.ASSOBIO_SEGUNDOS.get() * 20;
            c.playSound(Sons.CURUPIRA_RI.get(), 1.5F, 1.0F);
        }
        return c;
    }

    /** Onde estava o jogador quando ele veio: perto da divisa entre duas matas, e essa a conta que vale. */
    @Nullable
    private BlockPos cobra;

    private BlockPos divida() {
        return cobra == null ? this.blockPosition() : cobra;
    }

    public Jeito jeito() {
        return jeito;
    }

    // ------------------------------------------------------------------ viver
    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        ServerLevel mundo = (ServerLevel) this.level();
        if (this.tickCount % 3 == 0) mundo.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY() + this.getBbHeight() + 0.2D, this.getZ(), 1, 0.18D, 0.15D, 0.18D, 0.005D);
        if (this.tickCount % 5 == 0 && this.onGround() && this.getDeltaMovement().horizontalDistanceSqr() > 0.003D) {
            // os pes sao virados: a pegada aponta para onde ele nao foi
            Caca.pegada(mundo, this.getX(), this.getBlockY(), this.getZ(), this.yBodyRot + 180.0F);
        }
        if (quem != null && (jogador == null || jogador.isRemoved())) jogador = (ServerPlayer) mundo.getPlayerByUUID(quem);      // morreu e voltou e outro objeto
        ServerPlayer p = jogador != null && jogador.level() == mundo ? jogador : null;
        if (jeito != Jeito.SOLTO && (p == null || !p.isAlive() || p.distanceToSqr(this) > 52.0D * 52.0D)) {
            if (jeito == Jeito.RAIVA && p != null && !p.isAlive()) Caca.conta(mundo, quem, divida()).pontos = 0.0D;      // conta paga
            sumir();
            return;
        }
        if (vida > 0 && --vida == 0) {
            sumir();
            return;
        }
        switch (jeito) {
            case RAIVA -> {
                if (Caca.conta(mundo, quem, divida()).estagio() == 0) {
                    p.displayClientMessage(Mata.texto("curupira.foi").withStyle(ChatFormatting.GREEN), true);
                    sumir();
                    return;
                }
                if (this.getTarget() == null && this.tickCount % 10 == 0 && this.canAttack(p)) this.setTarget(p);
            }
            case VISITA -> {
                this.getLookControl().setLookAt(p, 30.0F, 30.0F);
                if (!entregou && this.tickCount > 40) {
                    entregou = true;
                    this.swing(InteractionHand.MAIN_HAND);
                    ItemEntity i = new ItemEntity(mundo, this.getX(), this.getY() + 1.0D, this.getZ(), new ItemStack(Mata.ASSOBIO.get()));
                    i.setDeltaMovement(p.position().subtract(this.position()).scale(0.09D).add(0.0D, 0.22D, 0.0D));
                    i.setTarget(p.getUUID());
                    mundo.addFreshEntity(i);
                    this.playSound(Sons.CURUPIRA_RI.get(), 1.2F, 1.1F);
                    p.displayClientMessage(Mata.texto("curupira.presente").withStyle(ChatFormatting.GREEN), false);
                    var conquista = p.server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation(com.povosdomundo.PovosDoMundo.MOD_ID, "assobio_curupira"));
                    if (conquista != null) p.getAdvancements().award(conquista, "ganhou");
                }
            }
            case AJUDA -> {
                if (this.tickCount % 10 == 0 && (this.getTarget() == null || !this.getTarget().isAlive())) this.setTarget(perigo(mundo, p));
                if (this.getTarget() == null && this.distanceToSqr(p) > 25.0D) this.getNavigation().moveTo(p, 1.1D);
            }
            default -> { }
        }
        lutar(mundo);
    }

    @Nullable
    private LivingEntity perigo(ServerLevel mundo, ServerPlayer p) {
        if (p.getLastHurtByMob() != null && p.getLastHurtByMob().isAlive() && this.canAttack(p.getLastHurtByMob())) return p.getLastHurtByMob();
        return mundo.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(16.0D, 6.0D, 16.0D), e -> e instanceof Enemy && this.canAttack(e) && this.hasLineOfSight(e))
                .stream().min(java.util.Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
    }

    private void lutar(ServerLevel mundo) {
        LivingEntity alvo = this.getTarget();
        if (raiz > 0) raiz--;
        if (salto > 0) salto--;
        if (preparo > 0) {
            this.getNavigation().stop();
            if (--preparo == 0 && alvo != null) raizes(mundo, alvo);
            return;
        }
        if (alvo == null || !alvo.isAlive()) return;
        double d = this.distanceTo(alvo);
        if (raiz == 0 && d < 14.0D && this.hasLineOfSight(alvo)) {
            raiz = 130;
            preparo = PREPARO;
            mundo.broadcastEntityEvent(this, EVENTO_ESPECIAL);
            this.playSound(Sons.Voz.CURUPIRA.ambiente(), 1.4F, 0.8F);
        } else if (salto == 0 && d > 6.0D) {
            saltar(alvo);
        }
    }

    /** As raizes saem do chao debaixo do alvo. Quem andou enquanto ele erguia os bracos escapa por pouco. */
    private void raizes(ServerLevel mundo, LivingEntity alvo) {
        mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MANGROVE_ROOTS.defaultBlockState()), alvo.getX(), alvo.getY() + 0.2D, alvo.getZ(), 50, 0.5D, 0.3D, 0.5D, 0.1D);
        mundo.playSound(null, alvo.blockPosition(), net.minecraft.sounds.SoundEvents.MANGROVE_ROOTS_BREAK, this.getSoundSource(), 1.6F, 0.6F);
        if (!alvo.onGround()) return;      // pulou na hora certa
        alvo.hurt(this.damageSources().mobAttack(this), 4.0F);
        alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 5), this);
    }

    /** Some e aparece nas costas do alvo. */
    private boolean saltar(LivingEntity alvo) {
        salto = 90;
        BlockPos onde = Caca.canto(alvo, 3.0D, 180.0F, 120.0F);
        if (onde == null) return false;
        fumaca();
        this.teleportTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D);
        this.getNavigation().stop();
        fumaca();
        return true;
    }

    private void fumaca() {
        if (!(this.level() instanceof ServerLevel mundo)) return;
        mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState()), this.getX(), this.getY() + 0.9D, this.getZ(), 40, 0.35D, 0.6D, 0.35D, 0.1D);
        mundo.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.9D, this.getZ(), 12, 0.3D, 0.5D, 0.3D, 0.02D);
        this.playSound(net.minecraft.sounds.SoundEvents.AZALEA_LEAVES_BREAK, 1.4F, 0.7F);
    }

    public void sumir() {
        fumaca();
        this.discard();
    }

    // ------------------------------------------------------------------ apanhar e conversar
    @Override
    public boolean canAttack(LivingEntity e) {
        if (jeito == Jeito.VISITA || (jeito == Jeito.AJUDA && (e instanceof Player || e.getUUID().equals(quem)))) return false;
        return super.canAttack(e);
    }

    @Override
    protected void actuallyHurt(DamageSource fonte, float quanto) {
        super.actuallyHurt(fonte, quanto);
        if (this.getHealth() > 0.0F || fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        this.setHealth(1.0F);
        this.playSound(Sons.CURUPIRA_RI.get(), 1.8F, 0.9F);
        if (this.level() instanceof ServerLevel mundo) {
            if (jeito == Jeito.RAIVA && quem != null) {
                Caca.conta(mundo, quem, divida()).pontos = Math.max(0.0D, MataConfig.CACA_ASSOBIO.get() - 1.0D);
                if (jogador != null) jogador.displayClientMessage(Mata.texto("curupira.vencido").withStyle(ChatFormatting.GOLD), false);
            }
            if (jeito != Jeito.AJUDA) ExperienceOrb.award(mundo, this.position(), 25);
        }
        sumir();
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        if (jeito == Jeito.VISITA && !fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            if (!this.level().isClientSide) sumir();      // bateu em quem trazia presente
            return false;
        }
        boolean feriu = super.hurt(fonte, quanto);
        if (feriu && !this.isRemoved() && salto < 60 && fonte.getEntity() instanceof LivingEntity e && !this.level().isClientSide && this.random.nextInt(3) == 0) saltar(e);
        return feriu;
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mao) {
        ItemStack item = p.getItemInHand(mao);
        if (!item.is(Caca.OFERENDAS)) return InteractionResult.PASS;
        if (p instanceof ServerPlayer s) {
            Caca.aceitar(s, s.serverLevel(), s.getUUID().equals(quem) ? net.minecraft.world.phys.Vec3.atCenterOf(divida()) : this.position(), item);
            this.heal(20.0F);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        return preparo == 0 && super.doHurtTarget(alvo);
    }

    @Override
    public boolean causeFallDamage(float altura, float k, DamageSource fonte) {
        return false;
    }

    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.CURUPIRA.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.CURUPIRA.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.CURUPIRA.morte(); }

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
