package com.povosdomundo.entity.montaria;

import com.povosdomundo.ModItems;
import com.povosdomundo.item.OvoDragoneteItem;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Montaria dos kobolds: voa enquanto tiver folego e descansa no chao. Nasce de um ovo ({@link OvoDragoneteItem}).
 * Quem decide se esta voando e quanto folego resta e o servidor; quem move e o cliente do montador, como em toda montaria do jogo.
 */
public class Dragonete extends Montaria {

    private static final EntityDataAccessor<Boolean> VOANDO = SynchedEntityData.defineId(Dragonete.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Integer> FOLEGO = SynchedEntityData.defineId(Dragonete.class, EntityDataSerializers.INT);
    /** Folego da especie em ticks; o pulo herdado aumenta ou diminui. */
    public static final int FOLEGO_PADRAO = 500;
    private static final double VOO = 0.60D;
    private static final int DECOLAGEM = 12, TRACOS = 10;

    private int folego = FOLEGO_PADRAO, noAr = 0, decolando = 0;
    private float asas = 0.0F, asasAntes = 0.0F;

    public Dragonete(EntityType<? extends Dragonete> tipo, Level mundo) {
        super(tipo, mundo);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return atributos(34.0D, 0.23D, 0.7D).add(Attributes.ARMOR, 4.0D).add(Attributes.ATTACK_DAMAGE, 6.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VOANDO, false);
        this.entityData.define(FOLEGO, FOLEGO_PADRAO);
    }

    @Override
    protected void instintos() {
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override public int cores() { return 4; }
    @Override protected double assento() { return 1.50D; }
    @Override public float alturaNaTela() { return 2.9F; }

    @Override
    protected Ingredient comida() {
        return Ingredient.of(Items.COOKED_BEEF, Items.COOKED_PORKCHOP, Items.COOKED_MUTTON, Items.COOKED_CHICKEN, Items.COOKED_RABBIT);
    }

    // ------------------------------------------------------------------ voo
    /** Tambem levanta voo de dentro da agua. */
    @Override
    protected boolean arrancaNaAgua() {
        return true;
    }

    public boolean voando() {
        return this.entityData.get(VOANDO) || decolando > 0;
    }

    public int folego() {
        return this.level().isClientSide ? this.entityData.get(FOLEGO) : folego;
    }

    public int folegoMaximo() {
        return (int) Math.round(FOLEGO_PADRAO * this.getAttributeBaseValue(Attributes.JUMP_STRENGTH) / padrao(Attributes.JUMP_STRENGTH));
    }

    /** Precisa de um quinto do folego para levantar voo de novo. */
    public boolean podeDecolar() {
        return folego() * 5 >= folegoMaximo();
    }

    @Override
    protected void executeRidersJump(float forca, Vec3 rumo) {
        if (!podeDecolar()) {
            super.executeRidersJump(forca * 0.6F, rumo);
            return;
        }
        decolando = DECOLAGEM;
        Vec3 v = this.getDeltaMovement();
        this.setDeltaMovement(v.x, 0.55D + 0.35D * forca, v.z);
        this.setIsJumping(true);
        this.hasImpulse = true;
    }

    @Override
    protected void habilidade(ServerLevel mundo) {
        if (podeDecolar()) decolar();
    }

    public void decolar() {
        noAr = 0;
        this.entityData.set(VOANDO, true);
        this.setNoGravity(true);      // tambem avisa o servidor dedicado de que nao e trapaca
        this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.8F, 1.4F);
    }

    private void pousar() {
        this.entityData.set(VOANDO, false);
        this.setNoGravity(false);
    }

    /** O voo segue o olhar. Sem andar, plana devagar para baixo; sem folego, desce de asas abertas. */
    @Override
    public void travel(Vec3 rumo) {
        if (!voando() || !this.isControlledByLocalInstance() || !(this.getControllingPassenger() instanceof Player p) || this.onGround() && decolando == 0) {
            super.travel(rumo);
            return;
        }
        double ritmo = rumo.z > 0.0D ? velocidadeDeVoo() : rumo.z < 0.0D ? -0.12D : 0.0D;
        Vec3 alvo = p.getLookAngle().scale(ritmo);
        double y = folego() <= 0 ? Math.min(alvo.y, -0.16D) : ritmo > 0.0D ? alvo.y : -0.03D;
        Vec3 v = this.getDeltaMovement().lerp(new Vec3(alvo.x, y, alvo.z), decolando > 0 ? 0.05D : 0.13D);
        this.setDeltaMovement(v);
        this.move(MoverType.SELF, v);
        this.calculateEntityAnimation(false);
    }

    /** Em blocos por tick; cresce com a velocidade herdada. */
    public double velocidadeDeVoo() {
        return VOO * this.getAttributeValue(Attributes.MOVEMENT_SPEED) / padrao(Attributes.MOVEMENT_SPEED);
    }

    @Override
    public void tick() {
        super.tick();
        if (decolando > 0) decolando--;
        if (this.level().isClientSide) {
            asasAntes = asas;
            asas = Mth.clamp(asas + (voando() || !this.onGround() && !this.isInWater() ? 0.14F : -0.10F), 0.0F, 1.0F);
            return;
        }
        if (this.entityData.get(VOANDO)) {
            folego = Math.max(0, folego - 1);
            if (++noAr % 14 == 0) this.playSound(SoundEvents.ENDER_DRAGON_FLAP, 0.45F, 1.5F);
            if (noAr % 10 == 0 && this.getControllingPassenger() instanceof Player p) p.displayClientMessage(barra(), true);
            if (!(this.getControllingPassenger() instanceof Player) || noAr > DECOLAGEM && (this.onGround() || this.isInWater())) pousar();
        } else if (folego < folegoMaximo() && this.onGround()) {
            folego++;
            if (folego % 10 == 0 && this.getControllingPassenger() instanceof Player p) p.displayClientMessage(barra(), true);
        }
        if (this.tickCount % 5 == 0) this.entityData.set(FOLEGO, folego);
    }

    private Component barra() {
        int cheios = Mth.ceil(folego * (float) TRACOS / folegoMaximo());
        ChatFormatting cor = cheios > 5 ? ChatFormatting.AQUA : cheios > 2 ? ChatFormatting.GOLD : ChatFormatting.RED;
        return Component.translatable("montaria.povosdomundo.folego").append(" ").append(Component.literal("|".repeat(cheios)).withStyle(cor)).append(Component.literal("|".repeat(TRACOS - cheios)).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** 0 = asas recolhidas, 1 = abertas. */
    public float asas(float parcial) {
        return Mth.lerp(parcial, asasAntes, asas);
    }

    @Override
    public boolean causeFallDamage(float altura, float fator, DamageSource fonte) {
        return false;
    }

    // ------------------------------------------------------------------ ovo
    /** Em vez do filhote, os pais deixam um ovo com o que ele herdou. */
    @Override
    public void spawnChildFromBreeding(ServerLevel mundo, Animal outro) {
        AgeableMob filhote = this.getBreedOffspring(mundo, outro);
        if (!(filhote instanceof Dragonete d)) return;
        ItemStack ovo = new ItemStack(ModItems.OVO_DE_DRAGONETE.get());
        ovo.getOrCreateTag().put(OvoDragoneteItem.GENES, d.genes());
        this.finalizeSpawnChildFromBreeding(mundo, outro, d);
        this.spawnAtLocation(ovo);
        this.playSound(SoundEvents.CHICKEN_EGG, 1.0F, 0.6F);
    }

    // ------------------------------------------------------------------ gravacao
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Folego", folego);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        folego = tag.contains("Folego") ? tag.getInt("Folego") : FOLEGO_PADRAO;
        this.entityData.set(FOLEGO, folego);
        this.setNoGravity(false);      // salvo no meio do voo: desce ao voltar
    }

    @Override protected SoundEvent passo() { return SoundEvents.PIG_STEP; }
    @Override protected SoundEvent getAmbientSound() { return SoundEvents.PHANTOM_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.PHANTOM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.PHANTOM_DEATH; }
    @Override public float getVoicePitch() { return super.getVoicePitch() * 0.8F; }
}
