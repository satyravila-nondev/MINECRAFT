package com.povosdomundo.entity.montaria;

import com.povosdomundo.Sons;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

/**
 * Montaria dos lizardfolk: devagar na terra, o mais rapido na agua. Fica na superficie e mergulha quando o montador olha para baixo.
 * A tecla de pulo da um BOTE, na terra e na agua.
 */
public class CrocodiloGigante extends Montaria {

    private static final double NADO = 0.62D;
    /** Angulo do olhar, em graus, a partir do qual ele mergulha ou sobe. */
    private static final float MERGULHO = 25.0F;

    public CrocodiloGigante(EntityType<? extends CrocodiloGigante> tipo, Level mundo) {
        super(tipo, mundo);
        this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(44.0D, 0.22D, 0.5D).add(Attributes.ARMOR, 6.0D).add(Attributes.ATTACK_DAMAGE, 7.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.5D);
    }

    @Override
    protected PathNavigation createNavigation(Level mundo) {
        return new AmphibiousPathNavigation(this, mundo);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.2D, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override public int cores() { return 4; }
    @Override protected double assento() { return 1.12D; }
    @Override public float alturaNaTela() { return 3.0F; }
    @Override protected int descanso() { return 60; }
    @Override protected float trombada() { return 8.0F; }
    @Override protected boolean arrancaNaAgua() { return true; }
    @Override protected boolean nada() { return false; }      // tem o proprio nado
    @Override public boolean canBreatheUnderwater() { return true; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.COD, Items.SALMON, Items.TROPICAL_FISH);
    }

    @Override
    protected void executeRidersJump(float forca, Vec3 rumo) {
        arrancar(forca, this.isInWater() ? 1.5D : 0.9D);
    }

    @Override
    protected void habilidade(ServerLevel mundo) {
        this.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
        this.playSound(Sons.Voz.CROCODILO.dor(), 1.2F, 0.9F);
    }

    /** Velocidade na agua, em blocos por tick; cresce com a velocidade herdada. */
    public double nado() {
        return NADO * this.getAttributeValue(Attributes.MOVEMENT_SPEED) / padrao(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void travel(Vec3 rumo) {
        if (!this.isInWater() || !this.isControlledByLocalInstance()) {
            super.travel(rumo);
            return;
        }
        Vec3 v = this.getDeltaMovement();
        if (this.getControllingPassenger() instanceof Player p) {
            double ritmo = (rumo.z > 0.0D ? 1.0D : rumo.z < 0.0D ? -0.3D : 0.0D) * nado();
            Vec3 olhar = p.getLookAngle(), frente = Vec3.directionFromRotation(0.0F, p.getYRot());
            double y = Math.abs(p.getXRot()) > MERGULHO && ritmo > 0.0D ? olhar.y * ritmo : this.getFluidHeight(FluidTags.WATER) > 0.55D ? 0.12D : -0.03D;
            v = v.lerp(new Vec3(frente.x * ritmo, y, frente.z * ritmo), 0.16D);
            this.setDeltaMovement(v);
            this.move(MoverType.SELF, v);
            v = this.getDeltaMovement();
            if (this.horizontalCollision && this.isFree(v.x, v.y + 0.7D, v.z)) this.setDeltaMovement(v.x, 0.32D, v.z);      // sobe na margem
        } else {
            this.moveRelative(0.05F, rumo);
            this.move(MoverType.SELF, this.getDeltaMovement());
            this.setDeltaMovement(this.getDeltaMovement().scale(0.85D));
        }
        this.calculateEntityAnimation(false);
    }

    @Override protected SoundEvent passo() { return SoundEvents.TURTLE_SHAMBLE; }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.CROCODILO.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.CROCODILO.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.CROCODILO.morte(); }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.82F; }
}
