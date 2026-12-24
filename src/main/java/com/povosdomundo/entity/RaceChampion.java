package com.povosdomundo.entity;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.monster.JavaliGuerra;
import com.povosdomundo.entity.monster.RaceEnemy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Campeao da cidade: neutro como os guerreiros (so luta se for atacado ou para defender o povo), menos o dos mortos-vivos.
 * - Barra de chefe enquanto luta.
 * - GOLPE SISMICO a cada ~7 s quando o alvo esta perto: ergue a arma, avisa e bate no chao.
 * - FURIA abaixo de 50% de vida: forca e velocidade.
 * - Nao despawna. Drop garantido: Emblema da raca (loot table).
 */
public class RaceChampion extends RaceWarrior {

    private final ChampionType champion;
    private final ServerBossEvent bossBar;
    private final Grupo grupo = new Grupo();
    private int slamCooldown = 80;
    private int preparo = 0;
    private boolean enraged = false;

    public RaceChampion(EntityType<? extends RaceChampion> type, Level level, ChampionType champion) {
        super(type, level, champion.base);
        this.champion = champion;
        this.xpReward = 40 + champion.tier * 20;
        this.bossBar = new ServerBossEvent(Component.translatable("entity.povosdomundo." + champion.id),
                BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_10);
        this.bossBar.setVisible(false);
        this.setPersistenceRequired();
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes(ChampionType c) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, c.health)
                .add(Attributes.ATTACK_DAMAGE, c.damage)
                .add(Attributes.MOVEMENT_SPEED, 0.28D)
                .add(Attributes.ARMOR, c.armor)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected boolean isChampion() {
        return true;
    }

    public ChampionType champion() {
        return champion;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) return;
        grupo.tick(this);
        LivingEntity target = this.getTarget();
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());
        bossBar.setVisible(target != null && target.isAlive());
        if (slamCooldown > 0) slamCooldown--;
        if (target != null && slamCooldown == 0 && this.distanceTo(target) < 5.0F && this.onGround()) {
            slamCooldown = enraged ? 90 : 140;
            preparo = PREPARO;
            this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
            this.playSound(Sons.de(povo()).dor(), 1.6F, 0.7F);
        } else if (preparo > 0) {
            this.getNavigation().stop();
            if (--preparo == 0) RaceEnemy.slam(this, 4.5D, 4.0F + champion.tier * 1.5F, 1.1D,
                    this::atingidoPeloSismico);
        }
        if (!enraged && this.getHealth() < this.getMaxHealth() / 2) {
            enraged = true;
            this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 60 * 10, 0));
            this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60 * 10, 0));
            this.playSound(Sons.RUGIDO_CAMPEAO.get(), 1.8F, 1.0F);
        }
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean pegou = super.hurt(fonte, dano);
        if (pegou && !this.level().isClientSide && this.isAlive() && fonte.getEntity() instanceof Player p) grupo.bateu(this, p);
        return pegou;
    }

    /** Entre os povos do pacto e os orcs ninguem se fere; os mortos-vivos ferem e sao feridos por todos. */
    private boolean atingidoPeloSismico(LivingEntity e) {
        boolean dosPovos = e instanceof RaceVillager || e instanceof RaceWarrior || e instanceof JavaliGuerra;
        return !dosPovos || inimigoDoPovo(e) || e instanceof RaceWarrior w && w.contrato() != null && w.povo() != povo() || champion.base.race.hostil() && e instanceof JavaliGuerra;
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
    }

    /** Durante o aviso do golpe especial ele nao da golpes comuns: da tempo de sair de perto. */
    @Override
    public boolean doHurtTarget(net.minecraft.world.entity.Entity alvo) {
        return preparo == 0 && super.doHurtTarget(alvo);
    }

    public boolean preparando() {
        return preparo > 0;
    }

    @Override
    public void performRangedAttack(LivingEntity alvo, float forca) {
        if (preparo == 0) super.performRangedAttack(alvo, forca);
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        bossBar.removePlayer(player);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Enraged", enraged);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        enraged = tag.getBoolean("Enraged");
        if (this.hasCustomName()) bossBar.setName(this.getDisplayName());
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }
}
