package com.povosdomundo.ferramentas;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.event.Atordoar;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;

/** Voando, gira; ao pegar as pernas de alguem, segura por alguns segundos. Acertando ou nao, cai no chao e da para pegar de volta. */
public class Boleadeira extends ThrowableItemProjectile {

    public Boleadeira(EntityType<? extends Boleadeira> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public Boleadeira(Level mundo, LivingEntity quem) {
        super(ModEntities.BOLEADEIRA.get(), quem, mundo);
    }

    @Override
    protected Item getDefaultItem() {
        return Ferramentas.BOLEADEIRA.get();
    }

    @Override
    protected void onHitEntity(EntityHitResult batida) {
        super.onHitEntity(batida);
        if (this.level().isClientSide || !(batida.getEntity() instanceof LivingEntity alvo)) return;
        alvo.hurt(this.damageSources().thrown(this, this.getOwner()), 1.0F);
        enrolar(alvo, this.getOwner() instanceof LivingEntity dono ? dono : null);
        this.playSound(SoundEvents.LEASH_KNOT_PLACE, 1.4F, 0.7F);
    }

    /** Boss e bicho pesado so tropecam. */
    public static void enrolar(LivingEntity alvo, @Nullable LivingEntity autor) {
        int ticks = FerramentasConfig.BOLEADEIRA_SEGUNDOS.get() * 20 / (alvo instanceof Player ? 2 : 1);
        if (alvo instanceof RaceChampion || alvo.getType().is(Tags.EntityTypes.BOSSES) || alvo.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.9D) {
            alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1), autor);
            return;
        }
        Atordoar.prender(alvo, ticks, autor);
        alvo.setDeltaMovement(0.0D, Math.min(0.0D, alvo.getDeltaMovement().y), 0.0D);
        alvo.hurtMarked = true;
    }

    @Override
    protected void onHit(HitResult batida) {
        super.onHit(batida);
        if (this.level().isClientSide || this.isRemoved()) return;
        if (!(this.getOwner() instanceof Player p) || !p.getAbilities().instabuild) {
            ItemEntity item = new ItemEntity(this.level(), this.getX(), this.getY() + 0.1D, this.getZ(), this.getItem().copyWithCount(1));
            item.setDefaultPickUpDelay();
            this.level().addFreshEntity(item);
        }
        this.discard();
    }
}
