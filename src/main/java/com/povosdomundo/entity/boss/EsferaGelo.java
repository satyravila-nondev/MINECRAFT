package com.povosdomundo.entity.boss;

import com.povosdomundo.entity.ModEntities;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;

/**
 * Esfera de gelo. A grande persegue o alvo e ricocheteia para o proximo; com um jogador so, volta no Lich e parte de novo.
 * Um golpe ou uma flecha nela a manda de volta para quem lancou, e ai doi nele. Paredes e pilares a quebram.
 * A pequena e o tiro comum do Lich: vai em linha reta e nao ricocheteia.
 */
public class EsferaGelo extends Projectile {

    private static final EntityDataAccessor<Boolean> GRANDE = SynchedEntityData.defineId(EsferaGelo.class, EntityDataSerializers.BOOLEAN);
    public static final float DANO_DEVOLVIDA = 40.0F;
    private static final double ALCANCE_LICH = 18.0D, ALCANCE_JOGADOR = 10.0D, VELOCIDADE_MAXIMA = 1.0D;
    private static final int VIDA = 400;

    @Nullable
    private LivingEntity alvo;
    /** Direcao fixa da pequena. */
    @Nullable
    private Vec3 reta;
    @Nullable
    private LivingEntity devolveu;
    private int ricochetes = 0;
    private float dano = 12.0F;
    private double velocidade = 0.5D;

    public EsferaGelo(EntityType<? extends EsferaGelo> tipo, Level mundo) {
        super(tipo, mundo);
        this.setNoGravity(true);
    }

    public static EsferaGelo perseguir(LivingEntity dono, Vec3 origem, LivingEntity alvo, int ricochetes, float dano, double velocidade) {
        EsferaGelo e = criar(dono, origem, dano, velocidade);
        e.alvo = alvo;
        e.ricochetes = ricochetes;
        e.entityData.set(GRANDE, true);
        dono.level().addFreshEntity(e);
        return e;
    }

    public static EsferaGelo atirar(LivingEntity dono, Vec3 origem, Vec3 direcao, float dano) {
        EsferaGelo e = criar(dono, origem, dano, 0.9D);
        e.reta = direcao.normalize().scale(e.velocidade);
        dono.level().addFreshEntity(e);
        return e;
    }

    private static EsferaGelo criar(LivingEntity dono, Vec3 origem, float dano, double velocidade) {
        EsferaGelo e = new EsferaGelo(ModEntities.ESFERA_GELO.get(), dono.level());
        e.setOwner(dono);
        e.dano = dano;
        e.velocidade = velocidade;
        e.setPos(origem.x, origem.y - e.getBbHeight() * 0.5D, origem.z);
        return e;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(GRANDE, false);
    }

    public boolean grande() {
        return this.entityData.get(GRANDE);
    }

    public int ricochetes() {
        return ricochetes;
    }

    private Vec3 meio() {
        return this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            for (int i = 0; i < (grande() ? 3 : 1); i++) this.level().addParticle(ParticleTypes.SNOWFLAKE, this.getRandomX(0.6D), this.getRandomY(), this.getRandomZ(0.6D), 0.0D, 0.0D, 0.0D);
            return;
        }
        if (!(this.getOwner() instanceof LivingEntity dono) || !dono.isAlive() || dono.level() != this.level() || this.tickCount > VIDA) {
            quebrar();
        } else if (reta != null) {
            irReto();
        } else {
            perseguir(dono);
        }
    }

    // ------------------------------------------------------------------ pequena
    private void irReto() {
        this.setDeltaMovement(reta);
        HitResult batida = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (batida instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity quem) ferir(quem);
        if (batida.getType() != HitResult.Type.MISS || this.tickCount > 50) quebrar();
        else this.setPos(this.position().add(reta));
    }

    @Override
    protected boolean canHitEntity(Entity outro) {
        return outro instanceof LivingEntity && outro != this.getOwner() && super.canHitEntity(outro);
    }

    // ------------------------------------------------------------------ grande
    private void perseguir(LivingEntity dono) {
        if (alvo == null || !alvo.isAlive() || alvo.level() != this.level()) {
            if (devolveu != null || !proximo(dono)) {
                quebrar();
                return;
            }
        }
        Vec3 aqui = meio(), falta = alvo.position().add(0.0D, alvo.getBbHeight() * 0.5D, 0.0D).subtract(aqui);
        Vec3 passo = falta.length() <= velocidade ? falta : falta.normalize().scale(velocidade);
        if (this.level().clip(new ClipContext(aqui, aqui.add(passo), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
            quebrar();
            return;
        }
        this.setDeltaMovement(passo);
        this.setPos(this.position().add(passo));
        if (this.getBoundingBox().inflate(0.1D).intersects(alvo.getBoundingBox())) bater(dono);
    }

    private void bater(LivingEntity dono) {
        if (devolveu != null) {
            dono.invulnerableTime = 0;
            dono.hurt(this.damageSources().indirectMagic(this, devolveu), DANO_DEVOLVIDA);
            quebrar();
            return;
        }
        if (alvo != dono) {
            ferir(alvo);
            if (--ricochetes < 0) {
                quebrar();
                return;
            }
            velocidade = Math.min(VELOCIDADE_MAXIMA, velocidade * 1.08D);
        }
        this.playSound(SoundEvents.AMETHYST_CLUSTER_HIT, 2.0F, 0.7F + this.random.nextFloat() * 0.3F);
        if (!proximo(dono)) quebrar();
    }

    /** Falso se o escudo segurou. */
    private boolean ferir(LivingEntity quem) {
        quem.invulnerableTime = 0;
        if (!quem.hurt(this.damageSources().thrown(this, this.getOwner()), dano)) return false;
        quem.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, false, false, true), this.getOwner());
        quem.setTicksFrozen(Math.min(quem.getTicksRequiredToFreeze(), quem.getTicksFrozen() + 60));
        return true;
    }

    /** O mais perto que ainda nao e o da vez. O Lich, sem outro jogador por perto, recebe a esfera e a lanca de novo. */
    private boolean proximo(LivingEntity dono) {
        LivingEntity ultimo = alvo;
        double alcance = dono instanceof Player ? ALCANCE_JOGADOR : ALCANCE_LICH;
        alvo = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(alcance), e -> e != ultimo && e != dono && serve(dono, e) && this.distanceTo(e) < alcance && ve(e))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        if (alvo == null && dono instanceof Lich && ultimo != dono && this.distanceTo(dono) < 40.0F) alvo = dono;
        return alvo != null;
    }

    private boolean serve(LivingEntity dono, LivingEntity e) {
        if (!e.isAlive() || !dono.canAttack(e)) return false;
        if (dono instanceof Lich l) return e instanceof Player || e == l.getTarget();
        return e instanceof Enemy && !(e instanceof OwnableEntity o && dono.getUUID().equals(o.getOwnerUUID()));
    }

    private boolean ve(LivingEntity e) {
        return this.level().clip(new ClipContext(meio(), e.getEyePosition(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
    }

    /** Rebatida: volta para o Lich, mais rapida. A de um jogador nao pode ser rebatida. */
    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        if (this.level().isClientSide || !grande() || devolveu != null || !(this.getOwner() instanceof Lich lich)) return false;
        if (!(fonte.getEntity() instanceof LivingEntity quem) || quem == lich) return false;
        devolveu = quem;
        alvo = lich;
        velocidade = VELOCIDADE_MAXIMA;
        this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 2.0F, 0.8F);
        this.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.0F, 1.4F);
        return true;
    }

    private void quebrar() {
        if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.4D, this.getZ(), grande() ? 40 : 12, 0.3D, 0.3D, 0.3D, 0.12D);
        this.playSound(SoundEvents.GLASS_BREAK, grande() ? 1.8F : 0.8F, 0.8F);
        this.discard();
    }

    @Override
    public boolean isPickable() {
        return grande();
    }

    @Override
    public float getPickRadius() {
        return 0.6F;
    }
}
