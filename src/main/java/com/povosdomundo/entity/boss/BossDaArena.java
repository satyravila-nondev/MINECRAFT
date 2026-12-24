package com.povosdomundo.entity.boss;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.Grupo;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.invocador.Historia;
import com.povosdomundo.portal.Arena;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * O que todo boss da arena tem em comum: barra de vida, despertar (parado e sem levar dano), furia na metade da vida,
 * nao some, nao cai da ilha e, ao morrer, conta a vitoria para quem lutou.
 */
public abstract class BossDaArena extends Monster implements Golpeador {

    public static final int DESPERTAR = 50;
    private static final double RAIO_DA_ARENA = 48.0D;
    /** Id que o jogo da ao dano de qualquer arma (Item.BASE_ATTACK_DAMAGE_UUID, que e protegido). */
    private static final UUID DANO_DA_ARMA = UUID.fromString("CB3F55D3-645C-4F38-A497-9C13A33DB5CF");

    protected final ServerBossEvent barra;
    private final Set<UUID> lutadores = new HashSet<>();
    private final Grupo grupo = new Grupo();
    private int despertando = 0;
    private boolean furia = false;

    protected BossDaArena(EntityType<? extends BossDaArena> tipo, Level mundo, BossEvent.BossBarColor cor) {
        super(tipo, mundo);
        this.barra = new ServerBossEvent(this.getDisplayName(), cor, BossEvent.BossBarOverlay.NOTCHED_10);
        this.xpReward = 300;
        this.setPersistenceRequired();
        this.setMaxUpStep(1.0F);
    }

    /** Numero do portao que ele guarda, de 1 a 5. */
    public abstract int portao();

    /** Jeito de lutar, para o modelo escolher as poses. */
    public abstract Golpe golpe();

    /** Golpes especiais, a cada tick no servidor, ja acordado. */
    protected abstract void lutar();

    /** Chamado uma vez, quando a furia comeca. */
    protected abstract void enfurecer();

    /** Parte da vida em que a furia comeca. */
    protected float inicioDaFuria() {
        return 0.5F;
    }

    /** Verdadeiro enquanto um golpe especial impede os golpes comuns. */
    protected abstract boolean ocupado();

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0D, true));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
    }

    // ------------------------------------------------------------------ despertar
    public void despertar() {
        despertando = DESPERTAR;
        this.playSound(Sons.BOSS_ACORDA.get(), 3.0F, 1.0F);
    }

    public boolean acordado() {
        return despertando == 0;
    }

    /** Enquanto desperta, nao anda nem ataca. */
    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || despertando > 0;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource fonte) {
        return despertando > 0 && !fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || super.isInvulnerableTo(fonte);
    }

    public boolean emFuria() {
        return furia;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!(this.level() instanceof ServerLevel mundo) || !this.isAlive()) return;
        grupo.tick(this);
        this.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(DANO_DA_ARMA);      // o ataque dele e o que a carta e o livro mostram, sem somar a arma
        barra.setProgress(this.getHealth() / this.getMaxHealth());
        if (despertando > 0) {
            mundo.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.3D, this.getZ(), 6, this.getBbWidth() * 0.5D, 0.2D, this.getBbWidth() * 0.5D, 0.02D);
            if (--despertando == 0) rugir(mundo);
            return;
        }
        if (this.level().dimension() == Arena.DIMENSAO && this.getY() < Arena.CENTRO.getY() - 8) {
            this.teleportTo(Arena.CENTRO.getX() + 0.5D, Arena.CENTRO.getY() + 1.0D, Arena.CENTRO.getZ() + 0.5D);      // caiu da ilha
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
        }
        // sem ninguem de pe para enfrentar, descansa
        if (this.getTarget() == null && this.tickCount % 20 == 0 && this.getHealth() < this.getMaxHealth()) this.heal(4.0F);
        if (!furia && this.getHealth() < this.getMaxHealth() * inicioDaFuria()) {
            furia = true;
            barra.setDarkenScreen(true);
            rugir(mundo);
            enfurecer();
        }
        lutar();
    }

    private void rugir(ServerLevel mundo) {
        this.playSound(Sons.BOSS_FURIA.get(), 2.5F, 1.0F);
        mundo.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY() + this.getBbHeight() * 0.5D, this.getZ(), 6, 1.5D, 1.0D, 1.5D, 0.0D);
    }

    /** Durante um golpe especial ele nao da golpes comuns: da tempo de reagir. */
    @Override
    public boolean doHurtTarget(Entity alvo) {
        return !ocupado() && super.doHurtTarget(alvo);
    }

    // ------------------------------------------------------------------ vitoria
    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        if (!this.level().isClientSide && fonte.getEntity() instanceof Player p) lutadores.add(p.getUUID());
        boolean pegou = super.hurt(fonte, fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? dano : dano * Grupo.parte(this));
        if (pegou && !this.level().isClientSide && this.isAlive() && fonte.getEntity() instanceof Player p) grupo.bateu(this, p);
        return pegou;
    }

    /** Verdadeiro para quem ja bateu nele nesta luta. */
    protected final boolean lutou(Player p) {
        return lutadores.contains(p.getUUID());
    }

    /** Conta para quem bateu nele e para quem esta na arena, mesmo caido. */
    @Override
    public void die(DamageSource fonte) {
        boolean primeira = !this.isRemoved() && !this.dead;
        super.die(fonte);
        if (!primeira || !(this.level() instanceof ServerLevel mundo) || mundo.dimension() != Arena.DIMENSAO) return;
        List<ServerPlayer> ouvintes = new ArrayList<>();
        for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
            boolean presente = p.level() == mundo && !p.isSpectator() && p.distanceToSqr(this) < RAIO_DA_ARENA * RAIO_DA_ARENA * 4.0D;
            if (!presente && !lutadores.contains(p.getUUID())) continue;
            if (Arena.vencer(p, portao())) {
                p.sendSystemMessage(Component.translatable(portao() == 5 ? "arena.povosdomundo.vencido_todos" : "arena.povosdomundo.vencido", portao()));
                ouvintes.add(p);
                p.playNotifySound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 1.0F);
            }
        }
        if (portao() == 5) Historia.contar("lich", 6, ouvintes);      // vencido, ele conta quem abriu e quem quebrou o portal
    }

    // ------------------------------------------------------------------ nada o tira da luta
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return false;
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
    protected boolean canRide(Entity montaria) {
        return false;
    }

    @Override
    public boolean causeFallDamage(float altura, float fator, DamageSource fonte) {
        return false;
    }

    // ------------------------------------------------------------------ barra e gravacao
    @Override
    public void startSeenByPlayer(ServerPlayer p) {
        super.startSeenByPlayer(p);
        barra.addPlayer(p);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer p) {
        super.stopSeenByPlayer(p);
        barra.removePlayer(p);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putBoolean("Furia", furia);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        furia = nbt.getBoolean("Furia");
        barra.setDarkenScreen(furia);
        if (this.hasCustomName()) barra.setName(this.getDisplayName());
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
        if (evento == EVENTO_ESPECIAL || evento == EVENTO_PROVOCAR || evento == EVENTO_GIRO) movimento.especial(this.tickCount, evento);
        else super.handleEntityEvent(evento);
    }

    /** Alvo que ainda vale: vivo, no mesmo mundo e que pode levar dano. */
    protected boolean serve(LivingEntity alvo) {
        return alvo != null && alvo.isAlive() && alvo.level() == this.level() && this.canAttack(alvo);
    }
}
