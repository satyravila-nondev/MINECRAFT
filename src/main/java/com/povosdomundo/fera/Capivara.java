package com.povosdomundo.fera;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

import javax.annotation.Nullable;

/**
 * Capivara do Brejo: amiga de todo mundo. Perto dela nenhum monstro comum ataca o jogador, e ao lado dela dentro da agua a vida volta devagar.
 * A paz acaba por dez segundos para quem bate em alguem, e por um dia para quem mata uma.
 */
public class Capivara extends Animal {

    private static final String MAGOA = "povos_capivara_ate";
    private static final Ingredient COMIDA = Ingredient.of(Items.MELON_SLICE, Items.SEAGRASS, Items.APPLE);

    public Capivara(EntityType<? extends Capivara> tipo, Level mundo) {
        super(tipo, mundo);
        this.setMaxUpStep(1.0F);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.MOVEMENT_SPEED, 0.2D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new PanicGoal(this, 1.5D));
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, COMIDA, false));
        this.goalSelector.addGoal(4, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new RandomStrollGoal(this, 0.7D, 200));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ paz
    /** Chefes nao se acalmam com capivara. */
    public static boolean acalma(Mob m) {
        return m.getMaxHealth() < 150.0F;
    }

    public static boolean protege(Player p) {
        if (p.getPersistentData().getLong(MAGOA) > p.level().getGameTime()) return false;
        if (p.getLastHurtMob() != null && p.tickCount - p.getLastHurtMobTimestamp() < 200) return false;      // quem esta brigando nao esta em paz
        return !p.level().getEntitiesOfClass(Capivara.class, p.getBoundingBox().inflate(FerasConfig.CAPIVARA_RAIO.get()), LivingEntity::isAlive).isEmpty();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.tickCount % 20 != 0) return;
        ServerLevel mundo = (ServerLevel) this.level();
        for (Player p : mundo.getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(FerasConfig.CAPIVARA_RAIO.get()), p -> !p.isSpectator() && protege(p))) {
            for (Mob m : mundo.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(20.0D), m -> m.getTarget() == p && acalma(m))) {
                m.setTarget(null);
                m.getNavigation().stop();
            }
            if (this.tickCount % 60 == 0 && p.isInWater() && p.getHealth() < p.getMaxHealth()) {
                p.heal(1.0F);
                mundo.sendParticles(ParticleTypes.HEART, p.getX(), p.getY() + p.getBbHeight(), p.getZ(), 1, 0.3D, 0.1D, 0.3D, 0.0D);
            }
        }
    }

    @Override
    public void die(DamageSource fonte) {
        super.die(fonte);
        if (fonte.getEntity() instanceof ServerPlayer p) {
            p.getPersistentData().putLong(MAGOA, p.level().getGameTime() + 24000L);
            p.displayClientMessage(Feras.texto("capivara.magoa").withStyle(ChatFormatting.RED), true);
        }
    }

    // ------------------------------------------------------------------ o resto
    @Override
    public boolean isFood(ItemStack item) {
        return COMIDA.test(item);
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    protected float getWaterSlowDown() {
        return 0.94F;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob outro) {
        return ModEntities.CAPIVARA.get().create(mundo);
    }

    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.CAPIVARA.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.CAPIVARA.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.CAPIVARA.morte(); }
}
