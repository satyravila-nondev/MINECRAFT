package com.povosdomundo.entity.boss;

import com.povosdomundo.Sons;
import com.povosdomundo.covil.Covil;
import com.povosdomundo.covil.CovilConfig;
import com.povosdomundo.covil.Covis;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.event.Atordoar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * Guardiao da Caverna, dono do covil. Renasce no ninho um tempo depois de cair e fica mais forte a cada derrota.
 * - PANCADA: ergue os bracos (0,6 s de aviso) e bate no chao. Fere e deixa lento quem estiver com os pes no chao: pule na hora.
 * - DESABAMENTO: urra, e pedras caem onde cada jogador esta. A poeira mostra o lugar pouco mais de um segundo antes.
 * - PATADA: o golpe comum as vezes atordoa.
 * - COURACA: a cada 5 s ignora a primeira flecha ou magia que o acertar.
 * Nao sai do covil: longe do ninho, volta e se recupera.
 */
public class Guardiao extends BossDaArena {

    public static final double RAIO_PANCADA = 7.0D, RAIO_PEDRA = 1.9D;
    public static final int QUEDA = 26, COURACA = 100;
    private static final double CORDA = 26.0D, FUGIU = 36.0D, VISAO = 26.0D;

    private enum Especial { NENHUM, PANCADA, DESABAMENTO }

    private static final class Pedra {
        private final Vec3 onde;
        private int falta = QUEDA;

        private Pedra(Vec3 onde) {
            this.onde = onde;
        }
    }

    private Especial especial = Especial.NENHUM;
    private int relogio = 0, esperaPancada = 60, esperaPedras = 100, couraca = 0;
    private final List<Pedra> pedras = new ArrayList<>();
    @Nullable
    private BlockPos ninho;

    public Guardiao(EntityType<? extends Guardiao> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.YELLOW);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 300.0D).add(Attributes.ATTACK_DAMAGE, 14.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.ARMOR, 10.0D).add(Attributes.ATTACK_KNOCKBACK, 1.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    /** Nao guarda nenhum portao da arena. */
    @Override
    public int portao() {
        return 0;
    }

    @Override
    public Golpe golpe() {
        return Golpe.MAOS;
    }

    @Nullable
    public BlockPos ninho() {
        return ninho;
    }

    /** Sai do ninho com a forca de quem ja caiu tantas vezes neste mundo. */
    public void nascerEm(BlockPos onde, int vitorias) {
        ninho = onde.immutable();
        int v = Math.min(vitorias, CovilConfig.MAIS_FORTE_ATE.get());
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(CovilConfig.VIDA.get() * (1.0D + v * CovilConfig.VIDA_POR_VITORIA.get()));
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(CovilConfig.DANO.get() * (1.0D + v * CovilConfig.DANO_POR_VITORIA.get()));
        this.setHealth(this.getMaxHealth());
    }

    @Override
    protected boolean ocupado() {
        return especial != Especial.NENHUM;
    }

    @Override
    protected void enfurecer() {
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.32D);
        esperaPedras = Math.min(esperaPedras, 10);
    }

    // ------------------------------------------------------------------ luta
    @Override
    protected void lutar() {
        ServerLevel mundo = (ServerLevel) this.level();
        if (esperaPancada > 0) esperaPancada--;
        if (esperaPedras > 0) esperaPedras--;
        if (couraca > 0) couraca--;
        cairPedras(mundo);
        if (voltarAoNinho(mundo)) return;
        LivingEntity alvo = this.getTarget();
        switch (especial) {
            case PANCADA -> {
                this.getNavigation().stop();
                if (++relogio == PREPARO) bater(mundo);
                if (relogio >= PREPARO * 2) especial = Especial.NENHUM;
            }
            case DESABAMENTO -> {
                this.getNavigation().stop();
                if (++relogio == PREPARO) derrubarTeto(mundo);
                if (relogio >= PREPARO * 2) especial = Especial.NENHUM;
            }
            default -> {
                if (!serve(alvo)) return;
                double longe = this.distanceTo(alvo);
                if (esperaPancada == 0 && longe < RAIO_PANCADA - 1.0D && this.onGround()) {
                    comecar(Especial.PANCADA, EVENTO_ESPECIAL);
                } else if (esperaPedras == 0 && (longe > 5.0D || emFuria()) && longe < VISAO) {
                    comecar(Especial.DESABAMENTO, EVENTO_PROVOCAR);
                }
            }
        }
    }

    private void comecar(Especial qual, byte evento) {
        especial = qual;
        relogio = 0;
        this.getNavigation().stop();
        this.level().broadcastEntityEvent(this, evento);
        this.playSound(Sons.Voz.GUARDIAO.ambiente(), 2.0F, qual == Especial.PANCADA ? 0.8F : 1.05F);
    }

    private void bater(ServerLevel mundo) {
        esperaPancada = emFuria() ? 80 : 130;
        this.playSound(Sons.PANCADA.get(), 2.5F, 0.8F);
        var poeira = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BASALT.defaultBlockState());
        for (int volta = 1; volta <= 3; volta++) {
            double r = RAIO_PANCADA * volta / 3.0D;
            for (int i = 0; i < 12 * volta; i++) {
                double a = Math.PI * i / (6.0D * volta);
                mundo.sendParticles(poeira, this.getX() + Math.cos(a) * r, this.getY() + 0.2D, this.getZ() + Math.sin(a) * r, 3, 0.1D, 0.2D, 0.1D, 0.1D);
            }
        }
        float dano = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.9F;
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(RAIO_PANCADA, 2.0D, RAIO_PANCADA), this::atinge)) {
            if (e.distanceTo(this) > RAIO_PANCADA + this.getBbWidth() * 0.5D || !e.onGround() || !e.hurt(this.damageSources().mobAttack(this), dano)) continue;
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), this);
            e.setDeltaMovement(e.getDeltaMovement().add(0.0D, 0.45D, 0.0D));
            e.hurtMarked = true;
        }
    }

    /** Uma pedra em cima de cada jogador; na furia, mais duas em volta. */
    private void derrubarTeto(ServerLevel mundo) {
        esperaPedras = emFuria() ? 90 : 160;
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(VISAO, 14.0D, VISAO), e -> atinge(e) && (e instanceof Player || e == this.getTarget()))) {
            for (int i = 0; i < (emFuria() ? 3 : 1); i++) {
                Vec3 aonde = i == 0 ? e.position() : e.position().add((this.random.nextDouble() - 0.5D) * 9.0D, 0.0D, (this.random.nextDouble() - 0.5D) * 9.0D);
                pedras.add(new Pedra(aonde));
            }
        }
    }

    private void cairPedras(ServerLevel mundo) {
        var poeira = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BLACKSTONE.defaultBlockState());
        for (Iterator<Pedra> it = pedras.iterator(); it.hasNext(); ) {
            Pedra p = it.next();
            p.falta--;
            if (p.falta > 0) {
                if (p.falta % 3 == 0) {
                    mundo.sendParticles(ParticleTypes.LARGE_SMOKE, p.onde.x, p.onde.y + 0.1D, p.onde.z, 6, RAIO_PEDRA * 0.45D, 0.02D, RAIO_PEDRA * 0.45D, 0.0D);
                    mundo.sendParticles(poeira, p.onde.x, p.onde.y + 1.0D + p.falta * 0.3D, p.onde.z, 14, 0.7D, 0.5D, 0.7D, 0.0D);
                }
                continue;
            }
            it.remove();
            mundo.sendParticles(poeira, p.onde.x, p.onde.y + 0.5D, p.onde.z, 80, RAIO_PEDRA * 0.5D, 0.4D, RAIO_PEDRA * 0.5D, 0.2D);
            mundo.playSound(null, BlockPos.containing(p.onde), SoundEvents.DEEPSLATE_BREAK, this.getSoundSource(), 2.5F, 0.5F);
            float dano = (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.8F;
            for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, new AABB(p.onde, p.onde).inflate(RAIO_PEDRA, 2.0D, RAIO_PEDRA), this::atinge)) {
                double dx = e.getX() - p.onde.x, dz = e.getZ() - p.onde.z;
                if (dx * dx + dz * dz <= RAIO_PEDRA * RAIO_PEDRA) e.hurt(this.damageSources().mobAttack(this), dano);
            }
        }
    }

    private boolean atinge(LivingEntity e) {
        return e != this && serve(e) && !(e instanceof Monster && e != this.getTarget());
    }

    @Override
    public boolean doHurtTarget(Entity alvo) {
        boolean acertou = super.doHurtTarget(alvo);
        if (acertou && alvo instanceof LivingEntity v && this.random.nextFloat() < 0.15F) Atordoar.aplicar(v, 20, this);
        return acertou;
    }

    /** O primeiro tiro bate na casca e nao faz nada; ate ela fechar de novo, os seguintes entram. */
    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean deLonge = fonte.is(DamageTypeTags.IS_PROJECTILE) || fonte.is(DamageTypeTags.WITCH_RESISTANT_TO);
        if (deLonge && couraca == 0 && this.level() instanceof ServerLevel mundo && this.acordado() && this.isAlive()) {
            couraca = COURACA;
            this.playSound(SoundEvents.SHIELD_BLOCK, 1.6F, 0.6F);
            mundo.sendParticles(ParticleTypes.CRIT, this.getX(), this.getY() + this.getBbHeight() * 0.6D, this.getZ(), 24, 0.9D, 0.8D, 0.9D, 0.2D);
            return false;
        }
        return super.hurt(fonte, dano);
    }

    // ------------------------------------------------------------------ casa
    private boolean voltarAoNinho(ServerLevel mundo) {
        if (ninho == null) return false;
        double longe = Math.sqrt(this.distanceToSqr(ninho.getCenter()));
        if (longe > FUGIU) {
            this.teleportTo(ninho.getX() + 0.5D, ninho.getY() + 0.7D, ninho.getZ() + 0.5D);
            this.setTarget(null);
            return true;
        }
        LivingEntity alvo = this.getTarget();
        if (alvo != null && Math.sqrt(alvo.distanceToSqr(ninho.getCenter())) > CORDA) this.setTarget(null);
        if (this.getTarget() == null && longe > 5.0D && this.getNavigation().isDone()) this.getNavigation().moveTo(ninho.getX() + 0.5D, ninho.getY() + 1.0D, ninho.getZ() + 0.5D, 1.0D);
        return false;
    }

    /** So enxerga quem entrou no covil. */
    @Override
    public boolean canAttack(LivingEntity alvo) {
        return super.canAttack(alvo) && (ninho == null || alvo.distanceToSqr(ninho.getCenter()) < CORDA * CORDA);
    }

    // ------------------------------------------------------------------ fim
    /** O Aegis esta na tabela de itens; o queijo so vem da segunda vitoria em diante. */
    @Override
    protected void dropCustomDeathLoot(DamageSource fonte, int pilhagem, boolean porJogador) {
        super.dropCustomDeathLoot(fonte, pilhagem, porJogador);
        if (this.level() instanceof ServerLevel mundo && Covis.de(mundo).vitorias() > 0) this.spawnAtLocation(new ItemStack(Covil.QUEIJO.get()));
    }

    @Override
    public void die(DamageSource fonte) {
        boolean primeira = !this.isRemoved() && !this.dead;
        super.die(fonte);
        if (!primeira || !this.dead || ninho == null || !(this.level() instanceof ServerLevel mundo)) return;
        List<ServerPlayer> quem = new ArrayList<>();
        for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) if (lutou(p)) quem.add(p);
        Covis.de(mundo).caiu(mundo, ninho, quem);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (ninho != null) nbt.put("Ninho", NbtUtils.writeBlockPos(ninho));
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        ninho = nbt.contains("Ninho") ? NbtUtils.readBlockPos(nbt.getCompound("Ninho")) : null;
    }

    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.GUARDIAO.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.GUARDIAO.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.GUARDIAO.morte(); }
    @Override protected float getSoundVolume() { return 1.6F; }
}
