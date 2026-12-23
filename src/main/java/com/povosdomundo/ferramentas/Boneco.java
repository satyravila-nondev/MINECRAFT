package com.povosdomundo.ferramentas;

import com.povosdomundo.ModItems;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.Tags;

/** Boneco de Sucata dos goblins: chocalha, chama os monstros para si e explode quando quebra. */
public class Boneco extends Mob {

    private int vida = 0;

    public Boneco(EntityType<? extends Boneco> tipo, Level mundo) {
        super(tipo, mundo);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel mundo) || !this.isAlive()) return;
        vida++;
        if (vida % 35 == 1) {
            this.playSound(Sons.BONECO.get(), 1.6F, 0.85F + this.random.nextFloat() * 0.3F);
            this.swing(InteractionHand.MAIN_HAND);
            mundo.sendParticles(ParticleTypes.NOTE, this.getX(), this.getY() + 2.0D, this.getZ(), 1, 0.2D, 0.1D, 0.2D, 0.5D);
        }
        if (vida % 10 == 0) chamar();
        if (vida >= FerramentasConfig.BONECO_SEGUNDOS.get() * 20) desmontar();
    }

    /** Quem ja caca um jogador, ou e monstro e esta a toa, passa a cacar o boneco. */
    private void chamar() {
        for (Mob m : this.level().getEntitiesOfClass(Mob.class, this.getBoundingBox().inflate(FerramentasConfig.BONECO_RAIO.get()), this::escuta)) {
            m.setTarget(this);
        }
    }

    private boolean escuta(Mob m) {
        if (m == this || !m.isAlive() || m instanceof Boneco || m instanceof RaceChampion || m.getType().is(Tags.EntityTypes.BOSSES) || !m.canAttack(this)) return false;
        LivingEntity alvo = m.getTarget();
        return alvo instanceof Player || alvo == null && m instanceof Enemy && !(m instanceof NeutralMob);
    }

    /** Acabou a corda: cai aos pedacos, sem explodir. */
    private void desmontar() {
        this.playSound(SoundEvents.ITEM_BREAK, 1.0F, 0.6F);
        this.spawnAtLocation(new ItemStack(ModItems.MATERIAIS.get(Race.GOBLIN).get()));
        this.discard();
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        if (this.isRemoved() || !(this.level() instanceof ServerLevel mundo)) return;
        this.discard();
        mundo.explode(this, this.getX(), this.getY() + 0.8D, this.getZ(), FerramentasConfig.BONECO_EXPLOSAO.get().floatValue(), Level.ExplosionInteraction.NONE);
    }

    /** Agachado, com o boneco inteiro, da para pegar de volta. */
    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mao) {
        if (!p.isSecondaryUseActive() || this.getHealth() < this.getMaxHealth()) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            ItemStack item = new ItemStack(Ferramentas.BONECO.get());
            if (!p.getInventory().add(item)) p.drop(item, false);
            this.discard();
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("Vida", vida);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        vida = nbt.getInt("Vida");
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void doPush(Entity e) {}

    @Override
    public boolean canBeLeashed(Player p) {
        return false;
    }

    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.CHAIN_HIT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.ITEM_BREAK; }
}
