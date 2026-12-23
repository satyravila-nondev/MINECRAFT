package com.povosdomundo.ferramentas;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.event.Inimigos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.util.FakePlayer;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A ponta que voa presa numa corda, das duas ferramentas de fisgar.
 * Arpao (lizardfolk): traz itens e bichos ate voce; preso em algo grande, ou na margem quando se esta de barco, leva voce ate la.
 * Arpeu (exilados): crava em qualquer bloco, puxa voce e deixa pendurado enquanto o botao estiver apertado.
 */
public class Corda extends Projectile {

    private static final EntityDataAccessor<Boolean> ARPEU = SynchedEntityData.defineId(Corda.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> PRESA = SynchedEntityData.defineId(Corda.class, EntityDataSerializers.BOOLEAN);
    /** Quem esta fisgado; -1 quando a ponta esta num bloco. */
    private static final EntityDataAccessor<Integer> ALVO = SynchedEntityData.defineId(Corda.class, EntityDataSerializers.INT);
    /** Verdadeiro quando quem anda e o dono, e nao o alvo. */
    private static final EntityDataAccessor<Boolean> LEVA_DONO = SynchedEntityData.defineId(Corda.class, EntityDataSerializers.BOOLEAN);

    private static final double VELOCIDADE = 1.9D;
    private static final int MAXIMO_ARPAO = 160, MAXIMO_ARPEU = 1200;
    private static final float FISGADA = 3.0F;

    private double andou = 0.0D;
    private int preso = 0;

    public Corda(EntityType<? extends Corda> tipo, Level mundo) {
        super(tipo, mundo);
        this.setNoGravity(true);
    }

    public static Corda lancar(Player dono, boolean arpeu) {
        Corda c = new Corda(ModEntities.CORDA.get(), dono.level());
        c.setOwner(dono);
        c.entityData.set(ARPEU, arpeu);
        c.setPos(dono.getEyePosition().add(0.0D, -0.25D, 0.0D));
        c.setDeltaMovement(dono.getLookAngle().scale(VELOCIDADE));
        dono.level().addFreshEntity(c);
        c.playSound(Sons.CORDA.get(), 1.0F, arpeu ? 1.3F : 0.9F);
        return c;
    }

    /** As cordas que ele ja tem esticadas. */
    public static List<Corda> de(Player dono) {
        return dono.level().getEntitiesOfClass(Corda.class, dono.getBoundingBox().inflate(64.0D), c -> c.getOwner() == dono);
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(ARPEU, false);
        this.entityData.define(PRESA, false);
        this.entityData.define(ALVO, -1);
        this.entityData.define(LEVA_DONO, false);
    }

    public boolean arpeu() {
        return this.entityData.get(ARPEU);
    }

    public boolean presa() {
        return this.entityData.get(PRESA);
    }

    public boolean levaDono() {
        return this.entityData.get(LEVA_DONO);
    }

    @Nullable
    public Entity alvo() {
        int id = this.entityData.get(ALVO);
        return id < 0 ? null : this.level().getEntity(id);
    }

    private static double alcance() {
        return FerramentasConfig.CORDA_ALCANCE.get();
    }

    // ------------------------------------------------------------------ cada tick
    @Override
    public void tick() {
        super.tick();
        if (!(this.getOwner() instanceof Player dono) || !dono.isAlive() || dono.level() != this.level()) {
            if (!this.level().isClientSide) this.discard();
            return;
        }
        if (this.level().isClientSide) {
            if (!presa()) this.setPos(this.position().add(this.getDeltaMovement()));
            else if (alvo() != null) this.setPos(meio(alvo()));
            if (presa() && levaDono() && dono.isLocalPlayer()) levar(dono);      // quem manda no proprio corpo e o jogo do jogador
            return;
        }
        if (arpeu() && !segurando(dono) || dono.distanceTo(this) > alcance() + 10.0D) {
            this.discard();
        } else if (presa()) {
            puxar(dono);
        } else {
            voar();
        }
    }

    private static boolean segurando(Player dono) {
        return dono.isUsingItem() && dono.getUseItem().getItem() instanceof ArpeuItem;
    }

    private static Vec3 meio(Entity e) {
        return new Vec3(e.getX(), e.getY(0.55D), e.getZ());
    }

    private void voar() {
        Vec3 passo = this.getDeltaMovement();
        if (!arpeu()) {
            var itens = this.level().getEntitiesOfClass(ItemEntity.class, this.getBoundingBox().expandTowards(passo).inflate(0.5D), Entity::isAlive);
            if (!itens.isEmpty()) {
                fisgar(itens.get(0), false);
                return;
            }
        }
        HitResult batida = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (batida.getType() != HitResult.Type.MISS) {
            this.setPos(batida.getLocation());
            this.onHit(batida);
            return;
        }
        this.setPos(this.position().add(passo));
        andou += passo.length();
        if (andou >= alcance()) this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity alvo) {
        Entity dono = this.getOwner();
        return !arpeu() && dono != null && alvo != dono && alvo != dono.getVehicle() && alvo.isPickable() && super.canHitEntity(alvo);
    }

    private void fisgar(@Nullable Entity quem, boolean levaDono) {
        this.entityData.set(ALVO, quem == null ? -1 : quem.getId());
        this.entityData.set(LEVA_DONO, levaDono);
        this.entityData.set(PRESA, true);
        this.setDeltaMovement(Vec3.ZERO);
    }

    /** Grande demais para ser arrastado. */
    private static boolean pesado(Entity e) {
        return e.getBbWidth() * e.getBbWidth() * e.getBbHeight() > 4.0F || e.getType().is(Tags.EntityTypes.BOSSES)
                || e instanceof LivingEntity v && v.getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) && v.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.9D;
    }

    @Override
    protected void onHitEntity(EntityHitResult batida) {
        super.onHitEntity(batida);
        Entity alvo = batida.getEntity();
        this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.1F);
        // so fere quem e inimigo: amigo, morador e bicho de criacao vem inteiros
        if (alvo instanceof LivingEntity v && this.getOwner() instanceof LivingEntity dono && !(v instanceof Player) && Inimigos.de(dono, v)
                && !v.hurt(this.damageSources().thrown(this, dono), FISGADA)) {
            this.discard();
            return;
        }
        if (alvo.isAlive()) fisgar(alvo, pesado(alvo));
        else this.discard();
    }

    @Override
    protected void onHitBlock(BlockHitResult batida) {
        super.onHitBlock(batida);
        boolean segura = arpeu() || this.getOwner() instanceof Player dono && dono.getVehicle() instanceof Boat;
        this.playSound(arpeu() ? SoundEvents.AMETHYST_BLOCK_HIT : SoundEvents.TRIDENT_HIT_GROUND, 1.2F, 1.0F);
        if (segura) fisgar(null, true);
        else this.discard();
    }

    // ------------------------------------------------------------------ puxar
    private void puxar(Player dono) {
        Entity alvo = alvo();
        if (this.entityData.get(ALVO) >= 0 && (alvo == null || !alvo.isAlive()) || ++preso > (arpeu() ? MAXIMO_ARPEU : MAXIMO_ARPAO)) {
            this.discard();
            return;
        }
        if (alvo != null) this.setPos(meio(alvo));
        dono.fallDistance = 0.0F;
        if (levaDono()) {
            if (!(dono instanceof ServerPlayer) || dono instanceof FakePlayer) levar(dono);
            if (!arpeu() && dono.distanceTo(this) < 3.5D) this.discard();
            return;
        }
        Vec3 ate = dono.position().add(0.0D, 0.4D, 0.0D).subtract(alvo.position());
        if (ate.length() < 1.6D + alvo.getBbWidth() / 2.0D) {
            alvo.setDeltaMovement(Vec3.ZERO);
            alvo.hurtMarked = true;
            this.discard();
            return;
        }
        if (alvo.isPassenger()) alvo.stopRiding();
        Vec3 forca = ate.normalize().scale(Math.min(1.1D, 0.4D + ate.length() * 0.06D));
        alvo.setDeltaMovement(forca.x, Mth.clamp(ate.y * 0.22D, -0.5D, 0.75D) + 0.08D, forca.z);
        alvo.hurtMarked = true;
        alvo.fallDistance = 0.0F;
    }

    /** O dono, ou o barco em que ele esta, vai ate a ponta. */
    private void levar(Player dono) {
        Entity corpo = dono.getVehicle() instanceof Boat barco ? barco : dono;
        Vec3 ate = this.position().subtract(corpo.position().add(0.0D, corpo.getBbHeight() * 0.8D, 0.0D));
        double longe = ate.length();
        corpo.fallDistance = 0.0F;
        if (!arpeu()) {
            if (longe < 3.5D) return;
            Vec3 forca = ate.normalize().scale(corpo == dono ? 0.75D : 0.6D);
            Vec3 agora = corpo.getDeltaMovement().lerp(forca, 0.25D);
            corpo.setDeltaMovement(agora.x, corpo == dono ? agora.y : corpo.getDeltaMovement().y, agora.z);
        } else if (longe < 1.4D) {
            // pendurado: balanca de leve, o que tambem impede o servidor de achar que o jogador esta voando
            corpo.setDeltaMovement(ate.x * 0.25D, ate.y * 0.25D + 0.08D + Math.sin(this.tickCount * Math.PI / 20.0D) * 0.06D, ate.z * 0.25D);
        } else {
            Vec3 forca = ate.normalize().scale(Math.min(0.95D, 0.35D + longe * 0.07D));
            Vec3 agora = corpo.getDeltaMovement().lerp(forca, 0.35D);
            corpo.setDeltaMovement(agora.x, agora.y + 0.05D, agora.z);
        }
    }

    @Override
    public boolean isPickable() {
        return false;
    }
}
