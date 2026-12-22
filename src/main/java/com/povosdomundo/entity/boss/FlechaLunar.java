package com.povosdomundo.entity.boss;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.event.Atordoar;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Flecha que doi mais quanto mais longe voa. A da Mirana vai em linha reta, sem cair, e atordoa sempre.
 * A do Arco da Lua cai como as outras e so atordoa de bem longe.
 */
public class FlechaLunar extends AbstractArrow {

    public static final double VELOCIDADE_BOSS = 1.5D;
    private static final int VIDA_BOSS = 40;
    /** Arco da Lua: ganho por bloco, ganho maximo, e distancia e tempo do atordoamento. */
    private static final double POR_BLOCO = 0.025D, GANHO_MAXIMO = 0.75D, LONGE = 20.0D;
    private static final int ATORDOA_ARCO = 30;

    /** De onde saiu. Fica nulo se o mundo foi recarregado com ela no ar, e ai nao ha bonus. */
    @Nullable
    private Vec3 saida;
    private double voou = 0.0D;

    public FlechaLunar(EntityType<? extends FlechaLunar> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public FlechaLunar(Level mundo, LivingEntity dono) {
        super(ModEntities.FLECHA_LUNAR.get(), dono, mundo);
        this.saida = this.position();
    }

    /** O tiro carregado da Mirana. */
    public static FlechaLunar doBoss(LivingEntity dono, Vec3 origem, Vec3 direcao) {
        FlechaLunar f = new FlechaLunar(dono.level(), dono);
        f.setPos(origem);
        f.saida = origem;
        f.setNoGravity(true);
        f.pickup = Pickup.DISALLOWED;
        f.shoot(direcao.x, direcao.y, direcao.z, (float) VELOCIDADE_BOSS, 0.0F);
        dono.level().addFreshEntity(f);
        return f;
    }

    /** A do boss e a unica que nao cai; o cliente tambem sabe disso e a desenha maior. */
    public boolean grande() {
        return this.isNoGravity();
    }

    public static float danoDoBoss(double distancia) {
        return (float) Math.min(30.0D, 10.0D + distancia * 0.6D);
    }

    public static int atordoaDoBoss(double distancia) {
        return (int) Math.min(60.0D, 15.0D + distancia * 1.8D);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            if (this.inGround) return;
            Vec3 v = this.getDeltaMovement();
            for (int i = 0; i < (grande() ? 4 : 1); i++) {
                double k = this.random.nextDouble();
                this.level().addParticle(ParticleTypes.END_ROD, this.getX() - v.x * k, this.getY() - v.y * k, this.getZ() - v.z * k, 0.0D, 0.0D, 0.0D);
            }
        } else if (grande() && this.tickCount > VIDA_BOSS) {
            this.discard();
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult batida) {
        voou = saida == null ? 0.0D : batida.getLocation().distanceTo(saida);
        if (grande()) {
            this.setBaseDamage(danoDoBoss(voou) / Math.max(0.1D, this.getDeltaMovement().length()));
            batida.getEntity().invulnerableTime = 0;
        } else {
            this.setBaseDamage(this.getBaseDamage() * (1.0D + Math.min(GANHO_MAXIMO, voou * POR_BLOCO)));
        }
        super.onHitEntity(batida);
        if (grande() && !this.isRemoved()) estourar();      // o escudo segurou: sem gravidade, ela ficaria boiando
    }

    /** So quando o dano entrou: escudo levantado evita o atordoamento. */
    @Override
    protected void doPostHurtEffects(LivingEntity alvo) {
        super.doPostHurtEffects(alvo);
        LivingEntity dono = this.getOwner() instanceof LivingEntity d ? d : null;
        if (grande()) {
            Atordoar.aplicar(alvo, atordoaDoBoss(voou), dono);
            alvo.playSound(SoundEvents.TRIDENT_THUNDER, 0.7F, 1.8F);
        } else if (voou >= LONGE) {
            Atordoar.aplicar(alvo, ATORDOA_ARCO, dono);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult batida) {
        super.onHitBlock(batida);
        if (grande()) estourar();
    }

    private void estourar() {
        if (this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.END_ROD, this.getX(), this.getY(), this.getZ(), 20, 0.1D, 0.1D, 0.1D, 0.15D);
        this.playSound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.5F, 0.8F);
        this.discard();
    }

    @Override
    protected ItemStack getPickupItem() {
        return new ItemStack(Items.ARROW);
    }
}
