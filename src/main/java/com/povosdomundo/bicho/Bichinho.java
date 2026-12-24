package com.povosdomundo.bicho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.PanicGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Os mansos. Cada um tem um jeito: o caranguejo belisca quem bate nele, o tatu vira bola, o marreco, o pinguim e a foca nadam bem,
 * e o esquilo foge de longe e sobe pelas paredes. O mico tambem sobe, o suricato da o alarme quando ve monstro, o calango foge
 * de quem anda em pe, o caracol se esconde no casco e o ourico vira uma bola que espeta quem bate com a mao.
 * O besouro de brasa vive no Nether, come carvao e nao se queima.
 */
public class Bichinho extends Animal {

    private static final EntityDataAccessor<Boolean> BOLA = SynchedEntityData.defineId(Bichinho.class, EntityDataSerializers.BOOLEAN);

    private final Bichos.Especie especie;
    private int enrolado, alarme;
    /** So na tela, de 0 a 1: na agua, encolhido de medo e no ar. O primeiro e o do tick anterior. */
    private final float[] nado = new float[2], medo = new float[2], voo = new float[2];

    public Bichinho(EntityType<? extends Bichinho> tipo, Level mundo, Bichos.Especie especie) {
        super(tipo, mundo);
        this.especie = especie;
        if (mundo != null && !mundo.isClientSide) objetivos();
        if (aquatico()) this.setPathfindingMalus(BlockPathTypes.WATER, 0.0F);
        if (aquatico()) this.setMaxUpStep(1.0F);
        if (e(Bichos.Especie.BESOURO_BRASA)) this.setPathfindingMalus(BlockPathTypes.DANGER_FIRE, 0.0F);      // vive em cima de magma
    }

    public Bichos.Especie especie() {
        return especie;
    }

    /** So o tatu e o esquilo dao pele. */
    public boolean temPelo() {
        return e(Bichos.Especie.TATU) || e(Bichos.Especie.ESQUILO);
    }

    private boolean e(Bichos.Especie qual) {
        return especie == qual;
    }

    private boolean aquatico() {
        return e(Bichos.Especie.MARRECO) || e(Bichos.Especie.PINGUIM) || e(Bichos.Especie.CARANGUEJO) || e(Bichos.Especie.FOCA);
    }

    private boolean seFecha() {
        return e(Bichos.Especie.TATU) || e(Bichos.Especie.CARACOL) || e(Bichos.Especie.OURICO);
    }

    private boolean trepa() {
        return e(Bichos.Especie.ESQUILO) || e(Bichos.Especie.MICO);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(BOLA, false);
    }

    /** O construtor da classe de cima chama registerGoals antes de a especie existir, entao os objetivos entram depois. */
    private void objetivos() {
        Ingredient comida = Ingredient.of(especie.comida.get().toArray(Item[]::new));
        if (!e(Bichos.Especie.CARANGUEJO)) this.goalSelector.addGoal(0, new FloatGoal(this));
        if (e(Bichos.Especie.CARANGUEJO)) {
            this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3D, false));
            this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        } else if (!seFecha()) {
            this.goalSelector.addGoal(1, new PanicGoal(this, 1.6D));
        }
        this.goalSelector.addGoal(2, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.1D, comida, e(Bichos.Especie.ESQUILO)));
        if (e(Bichos.Especie.SURICATO)) this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Monster.class, 9.0F, 1.2D, 1.6D));
        if (e(Bichos.Especie.ESQUILO) || e(Bichos.Especie.CALANGO)) {
            this.goalSelector.addGoal(4, new AvoidEntityGoal<>(this, Player.class, 7.0F, 1.1D, 1.5D, p -> !(p instanceof Player j && (j.isCrouching() || j.isCreative() || comida.test(j.getMainHandItem())))));
        }
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, aquatico() ? new RandomStrollGoal(this, 0.9D, 100) : new WaterAvoidingRandomStrollGoal(this, 0.9D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 6.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    // ------------------------------------------------------------------ os que se fecham: tatu, caracol e ourico
    public boolean bola() {
        return this.entityData.get(BOLA);
    }

    private static void chegar(float[] v, boolean liga, float passo) {
        v[0] = v[1];
        v[1] = Mth.clamp(v[1] + (liga ? passo : -passo), 0.0F, 1.0F);
    }

    public float nado(float parcial) {
        return Mth.lerp(parcial, nado[0], nado[1]);
    }

    public float medo(float parcial) {
        return Mth.lerp(parcial, medo[0], medo[1]);
    }

    public float voo(float parcial) {
        return Mth.lerp(parcial, voo[0], voo[1]);
    }

    /** Para o filme de teste: a pose de medo ou de nado sem precisar do mundo andando. */
    public void posar(float fechado, float nadando) {
        medo[0] = medo[1] = fechado;
        nado[0] = nado[1] = nadando;
    }

    private void enrolar(int tempo) {
        enrolado = tempo;
        if (bola()) return;
        this.entityData.set(BOLA, true);
        this.getNavigation().stop();
        this.playSound(SoundEvents.ARMOR_EQUIP_TURTLE, 0.7F, 1.2F);
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean protegido = bola() && !fonte.is(DamageTypeTags.BYPASSES_ARMOR) && !fonte.is(DamageTypeTags.IS_FIRE);
        boolean feriu = super.hurt(fonte, protegido ? dano * 0.25F : dano);
        if (feriu && seFecha() && this.isAlive() && !this.level().isClientSide && fonte.getEntity() instanceof LivingEntity) enrolar(100);
        if (feriu && e(Bichos.Especie.OURICO) && !this.level().isClientSide && !fonte.is(DamageTypes.THORNS) && fonte.getDirectEntity() instanceof LivingEntity quem && quem != this) {
            quem.hurt(this.damageSources().thorns(this), 2.0F);      // so quem bate de perto; flecha nao volta
        }
        return feriu;
    }

    @Override
    protected boolean isImmobile() {
        return super.isImmobile() || bola();
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (this.tickCount % 10 == 0 && seFecha()) {      // quem chega correndo assusta
            for (Player p : this.level().getEntitiesOfClass(Player.class, this.getBoundingBox().inflate(5.0D), p -> p.isSprinting() && !p.isSpectator())) enrolar(60);
        }
        if (alarme > 0) alarme--;
        else if (this.tickCount % 20 == 0 && e(Bichos.Especie.SURICATO) && !this.level().getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(10.0D, 4.0D, 10.0D), this::hasLineOfSight).isEmpty()) {
            this.playSound(especie.voz.dor(), 0.9F, 1.1F);
            alarme = 160;
        }
    }

    // ------------------------------------------------------------------ corpo
    @Override
    public void aiStep() {
        super.aiStep();
        this.updateSwingTime();      // bicho manso nao conta o tempo do golpe sozinho, e o caranguejo belisca
        if (this.level().isClientSide) {
            if (e(Bichos.Especie.BESOURO_BRASA) && this.random.nextInt(50) == 0) this.level().addParticle(ParticleTypes.SMALL_FLAME, this.getX(), this.getY() + 0.5D, this.getZ(), 0.0D, 0.02D, 0.0D);
            boolean agua = this.isInWater();
            chegar(nado, agua && (e(Bichos.Especie.MARRECO) || e(Bichos.Especie.PINGUIM) || e(Bichos.Especie.FOCA)) && !this.onGround(), 0.15F);
            chegar(medo, bola(), 0.17F);
            chegar(voo, e(Bichos.Especie.MARRECO) && !agua && !this.onGround() && !this.isPassenger(), 0.25F);
        }
        if (!this.level().isClientSide && enrolado > 0 && --enrolado == 0) this.entityData.set(BOLA, false);
        Vec3 v = this.getDeltaMovement();
        if (e(Bichos.Especie.MARRECO) && !this.onGround() && !this.isInWater() && v.y < 0.0D) this.setDeltaMovement(v.multiply(1.0D, 0.6D, 1.0D));      // bate as asas e cai devagar
    }

    @Override
    public boolean causeFallDamage(float altura, float vezes, DamageSource fonte) {
        return !e(Bichos.Especie.MARRECO) && !trepa() && super.causeFallDamage(altura, vezes, fonte);
    }

    @Override
    public boolean onClimbable() {
        return trepa() && this.horizontalCollision || super.onClimbable();
    }

    @Override
    public boolean canBreatheUnderwater() {
        return e(Bichos.Especie.CARANGUEJO) || e(Bichos.Especie.FOCA) || super.canBreatheUnderwater();
    }

    @Override
    protected float getWaterSlowDown() {
        return e(Bichos.Especie.PINGUIM) || e(Bichos.Especie.FOCA) ? 0.96F : aquatico() ? 0.92F : super.getWaterSlowDown();
    }

    // ------------------------------------------------------------------ criar
    @Override
    public boolean isFood(ItemStack item) {
        return especie.comida.get().contains(item.getItem());
    }

    /** Todos usam esta mesma classe, e o jogo so compara a classe. */
    @Override
    public boolean canMate(Animal outro) {
        return outro.getType() == this.getType() && super.canMate(outro);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob outro) {
        return (Bichinho) especie.tipo.get().create(mundo);
    }

    @Override
    public float getWalkTargetValue(BlockPos pos, net.minecraft.world.level.LevelReader mundo) {
        return 0.0F;      // nao procura grama: vive na areia, na neve e na lama
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions d) {
        return d.height * 0.8F;
    }

    @Override public int getAmbientSoundInterval() { return 240; }
    @Override protected float getSoundVolume() { return 0.5F; }
    @Override protected SoundEvent getAmbientSound() { return bola() ? null : especie.voz.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return bola() ? SoundEvents.SHIELD_BLOCK : especie.voz.dor(); }
    @Override protected SoundEvent getDeathSound() { return especie.voz.morte(); }
}
