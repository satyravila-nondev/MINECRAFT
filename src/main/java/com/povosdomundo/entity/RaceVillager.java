package com.povosdomundo.entity;

import com.povosdomundo.Sons;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Conversa;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.reputacao.ReputacaoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.InteractGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TradeWithPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Morador de uma raca (Goblin, Kobold, Lizardfolk, Anao, Elfo).
 * Comporta-se como um aldeao: passeia, olha para o jogador, foge de zumbis e faz trocas.
 */
public class RaceVillager extends AbstractVillager {

    private final Race race;

    public RaceVillager(EntityType<? extends RaceVillager> type, Level level, Race race) {
        super(type, level);
        this.race = race;
    }

    public Race race() {
        return race;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new TradeWithPlayerGoal(this));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Zombie.class, 8.0F, 0.5D, 0.5D));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, net.minecraft.world.entity.monster.Monster.class, 10.0F, 0.5D, 0.6D,
                e -> e.getClass().getPackageName().endsWith(".monster") && e.getClass().getName().startsWith("com.povosdomundo")));
        this.goalSelector.addGoal(1, new AvoidEntityGoal<>(this, RaceWarrior.class, 10.0F, 0.5D, 0.6D,
                e -> e instanceof RaceWarrior w && (w.hostil() && !race.hostil() || w.invasor())));
        this.goalSelector.addGoal(1, new PanicGoal(this, 0.5D));
        this.goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        this.goalSelector.addGoal(4, new MoveTowardsRestrictionGoal(this, 0.35D));
        this.goalSelector.addGoal(8, new WaterAvoidingRandomStrollGoal(this, 0.35D));
        this.goalSelector.addGoal(9, new InteractGoal(this, Player.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtPlayerGoal(this, Mob.class, 8.0F));
        this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    }

    /** Quem trabalha numa vila de jogador: nao se grava, nao se fere e responde quanto falta. Nulo nos moradores comuns. */
    @Nullable
    private java.util.function.Supplier<net.minecraft.network.chat.Component> andamento;

    public void virarConstrutor(java.util.function.Supplier<net.minecraft.network.chat.Component> andamento) {
        this.andamento = andamento;
        this.goalSelector.removeAllGoals(g -> true);
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.setInvulnerable(true);
        this.setPersistenceRequired();
    }

    /** A cama da casa em que mora, na vila de um jogador. Nulo nos moradores das cidades. */
    @Nullable
    private net.minecraft.core.BlockPos lar;

    @Nullable
    public net.minecraft.core.BlockPos lar() {
        return lar;
    }

    public void morar(net.minecraft.core.BlockPos lar) {
        this.lar = lar.immutable();
        this.setPersistenceRequired();
        if (this.getNavigation() instanceof net.minecraft.world.entity.ai.navigation.GroundPathNavigation n) n.setCanOpenDoors(true);
        this.goalSelector.addGoal(2, new net.minecraft.world.entity.ai.goal.OpenDoorGoal(this, true));
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (lar != null && this.tickCount % 20 == 0) com.povosdomundo.vila.Moradores.cuidar(this);
    }

    @Override
    public void die(DamageSource source) {
        super.die(source);
        if (lar != null && this.level() instanceof ServerLevel mundo) com.povosdomundo.vila.Moradores.morreu(mundo, this);
    }

    @Override
    public boolean shouldBeSaved() {
        return andamento == null && super.shouldBeSaved();
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (andamento != null) {
            if (hand == InteractionHand.MAIN_HAND) player.displayClientMessage(andamento.get(), true);
            return InteractionResult.CONSUME;
        }
        if (this.isAlive() && !race.hostil() && player.isSecondaryUseActive()) {
            if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) Conversa.falar(this, p, p.getItemInHand(hand));
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (this.isAlive() && !this.isTrading() && !this.isBaby() && !this.getOffers().isEmpty()) {
            if (player instanceof ServerPlayer p) {
                if (!race.hostil() && Reputacao.nivel(p, race) == Nivel.INIMIGO) {
                    p.displayClientMessage(Reputacao.texto("sem_negocio", Ataque.povo(race)).withStyle(ChatFormatting.RED), true);
                    this.playSound(this.getHurtSound(this.damageSources().generic()), 0.6F, this.getVoicePitch());
                    return InteractionResult.CONSUME;
                }
                if (lar != null && Reputacao.nivel(p, race) != Nivel.ALIADO) {
                    p.displayClientMessage(com.povosdomundo.vila.Vilas.texto("loja_fechada", ReputacaoConfig.ALIADO.get(), Ataque.povo(race)).withStyle(ChatFormatting.RED), true);
                    this.playSound(this.getHurtSound(this.damageSources().generic()), 0.6F, this.getVoicePitch());
                    return InteractionResult.CONSUME;
                }
                if (com.povosdomundo.moeda.Moedas.antigas(this.getOffers()) || race.faltaCarta(this.getOffers())) {
                    this.getOffers().clear();
                    this.updateTrades();
                }
                repor();
                this.setTradingPlayer(player);
                Conversa.descontar(this.getOffers(), p, race);
                exclusivas = Conversa.exclusivas(p, race);
                this.getOffers().addAll(exclusivas);
                this.openTradingScreen(player, this.getDisplayName(), 1);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return super.mobInteract(player, hand);
    }

    /** O que so o aliado que esta negociando agora ve: entra na lista ao abrir e sai ao fechar. */
    private List<MerchantOffer> exclusivas = List.of();
    private long diaDasTrocas = -1L;

    @Override
    public void setTradingPlayer(@Nullable Player player) {
        super.setTradingPlayer(player);
        if (player != null || exclusivas.isEmpty()) return;
        this.getOffers().removeAll(exclusivas);
        exclusivas = List.of();
    }

    /** As trocas esgotadas voltam a cada dia. */
    private void repor() {
        long hoje = this.level().getDayTime() / 24000L;
        if (diaDasTrocas != hoje) this.getOffers().forEach(MerchantOffer::resetUses);
        diaDasTrocas = hoje;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        if (!exclusivas.isEmpty()) this.getOffers().removeAll(exclusivas);
        super.addAdditionalSaveData(tag);
        if (!exclusivas.isEmpty()) this.getOffers().addAll(exclusivas);
        tag.putLong("DiaDasTrocas", diaDasTrocas);
        if (lar != null) tag.put("Lar", net.minecraft.nbt.NbtUtils.writeBlockPos(lar));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        diaDasTrocas = tag.contains("DiaDasTrocas") ? tag.getLong("DiaDasTrocas") : -1L;
        if (tag.contains("Lar")) morar(net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("Lar")));
    }

    @Override
    protected void updateTrades() {
        race.addTrades(this.getOffers());
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (this.getTradingPlayer() instanceof ServerPlayer p && Reputacao.contarTroca(p, race)) Reputacao.mudar(p, race, ReputacaoConfig.TROCA.get(), false);
        if (race.hostil() && this.getTradingPlayer() instanceof ServerPlayer p) com.povosdomundo.ferramentas.Aprendizado.ensinar(p, race);      // o coveiro ensina a quem negocia com ele
        if (offer.shouldRewardExp()) {
            int xp = 3 + this.random.nextInt(4);
            this.level().addFreshEntity(new ExperienceOrb(this.level(), this.getX(), this.getY() + 0.5D, this.getZ(), xp));
        }
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    public MobType getMobType() {
        return race.hostil() ? MobType.UNDEAD : super.getMobType();
    }

    /** Zumbis e afins cacam moradores, mas nao os que ja morreram. */
    @Override
    public boolean canBeSeenAsEnemy() {
        return !race.hostil() && super.canBeSeenAsEnemy();
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return Sons.de(race).ambiente();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return Sons.de(race).dor();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return Sons.de(race).morte();
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return Sons.de(race).ambiente();
    }

    @Override
    protected SoundEvent getTradeUpdatedSound(boolean aceitou) {
        return aceitou ? Sons.de(race).ambiente() : Sons.de(race).dor();
    }
}
