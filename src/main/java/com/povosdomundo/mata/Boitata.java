package com.povosdomundo.mata;

import com.povosdomundo.Sons;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Boitata: cobra de fogo que ronda o pantano de noite. De longe parece uma luz andando.
 * So ataca quem carrega fogo na mao; quem guarda a tocha e esquecido em poucos segundos. Quem a encara de perto fica cego por um instante.
 */
public class Boitata extends Monster {

    private static final int ESQUECE = 60, RANCOR = 400;
    /** Por onde a cabeca passou, da mais nova para a mais velha. So na tela: o corpo vem atras. */
    public final Deque<Vec3> rastro = new ArrayDeque<>();
    @Nullable
    private Vec3 destino;
    private int semLuz = 0, rancor = 0, mordida = 0, passa = 0, dia = 0;

    public Boitata(EntityType<? extends Boitata> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 15;
        this.setNoGravity(true);
        this.setMaxUpStep(1.2F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70.0D).add(Attributes.ATTACK_DAMAGE, 7.0D).add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 24.0D).add(Attributes.KNOCKBACK_RESISTANCE, 0.8D).add(Attributes.ARMOR, 4.0D);
    }

    public static boolean podeNascer(EntityType<Boitata> tipo, ServerLevelAccessor mundo, MobSpawnType como, BlockPos pos, RandomSource sorte) {
        return mundo.getDifficulty() != Difficulty.PEACEFUL && mundo.getLevel().isNight() && mundo.canSeeSkyFromBelowWater(pos)
                && mundo.getEntitiesOfClass(Boitata.class, new AABB(pos).inflate(64.0D)).isEmpty();
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor mundo, DifficultyInstance d, MobSpawnType como, @Nullable SpawnGroupData grupo, @Nullable net.minecraft.nbt.CompoundTag tag) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(MataConfig.BOITATA_VIDA.get());
        this.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(MataConfig.BOITATA_DANO.get());
        this.setHealth(this.getMaxHealth());
        return super.finalizeSpawn(mundo, d, como, grupo, tag);
    }

    @Override
    protected void registerGoals() {
    }

    // ------------------------------------------------------------------ quem a ofende
    /** Fogo ou lampada em qualquer das maos. A luz que veio dela mesma nao conta. */
    public static boolean comLuz(LivingEntity e) {
        return acesa(e.getMainHandItem()) || acesa(e.getOffhandItem());
    }

    private static boolean acesa(ItemStack item) {
        if (item.is(Items.LAVA_BUCKET) || item.is(Items.FLINT_AND_STEEL)) return true;
        return item.getItem() instanceof BlockItem b && b != Mata.TOCHA_ITEM.get() && b.getBlock().defaultBlockState().getLightEmission() >= 7;
    }

    private void escolherAlvo() {
        LivingEntity alvo = this.getTarget();
        if (rancor > 0) rancor--;
        if (alvo != null) {
            semLuz = comLuz(alvo) ? 0 : semLuz + 1;
            boolean esqueceu = rancor == 0 && semLuz > ESQUECE;
            if (esqueceu && alvo instanceof Player p) p.displayClientMessage(Mata.texto("boitata.esqueceu").withStyle(net.minecraft.ChatFormatting.GREEN), true);
            if (esqueceu || !alvo.isAlive() || !this.canAttack(alvo) || this.distanceToSqr(alvo) > 40.0D * 40.0D) this.setTarget(null);
        } else if (this.tickCount % 10 == 0) {
            Player p = this.level().getNearestPlayer(this.getX(), this.getY(), this.getZ(), this.getAttributeValue(Attributes.FOLLOW_RANGE), e -> e instanceof Player j && this.canAttack(j) && comLuz(j) && this.hasLineOfSight(j));
            if (p != null) {
                semLuz = 0;
                this.setTarget(p);
                this.playSound(Sons.Voz.BOITATA.ambiente(), 2.2F, 0.8F);
                p.displayClientMessage(Mata.texto("boitata.viu").withStyle(net.minecraft.ChatFormatting.RED), true);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        boolean feriu = super.hurt(fonte, quanto);
        if (feriu && fonte.getEntity() instanceof LivingEntity e && this.canAttack(e) && !this.level().isClientSide) {
            this.setTarget(e);
            rancor = RANCOR;
            semLuz = 0;
        }
        return feriu;
    }

    // ------------------------------------------------------------------ andar
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide) {
            rastro.addFirst(this.position());
            while (rastro.size() > 90) rastro.removeLast();
            if (this.random.nextInt(2) == 0 && rastro.size() > 20) {
                Vec3 v = rastro.stream().skip(this.random.nextInt(rastro.size())).findFirst().orElse(this.position());
                this.level().addParticle(this.random.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, v.x + this.random.nextGaussian() * 0.25D, v.y + 0.7D, v.z + this.random.nextGaussian() * 0.25D, 0.0D, 0.03D, 0.0D);
            }
            return;
        }
        if (this.isNoAi() || !this.isAlive()) return;
        escolherAlvo();
        LivingEntity alvo = this.getTarget();
        if (mordida > 0) mordida--;
        if (passa > 0) passa--;
        double vel = 0.16D;
        Vec3 para;
        if (alvo != null && passa == 0) {
            para = alvo.position().add(0.0D, 0.4D, 0.0D);
            vel = 0.36D;
            if (mordida == 0 && this.getBoundingBox().inflate(0.7D).intersects(alvo.getBoundingBox())) morder(alvo);
        } else {
            if (destino == null || this.position().subtract(destino).horizontalDistanceSqr() < 4.0D || this.tickCount % 200 == 0) destino = passear();
            para = destino;
            if (alvo != null) vel = 0.34D;
        }
        Vec3 rumo = para.subtract(this.position()).multiply(1.0D, 0.0D, 1.0D);
        if (rumo.lengthSqr() > 1.0E-4D) rumo = rumo.normalize();
        double onda = Mth.sin(this.tickCount * 0.22F) * 0.45D;      // serpenteia
        rumo = new Vec3(rumo.x - rumo.z * onda, 0.0D, rumo.z + rumo.x * onda).normalize().scale(vel);
        double chao = alvo != null && passa == 0 && Math.abs(alvo.getY() - this.getY()) < 5.0D ? Math.max(alvo.getY() + 0.3D, piso(this.getX(), this.getZ()) + 0.3D) : piso(this.getX() + rumo.x * 6.0D, this.getZ() + rumo.z * 6.0D) + 0.35D;
        Vec3 v = this.getDeltaMovement();
        double sobe = Mth.clamp((chao - this.getY()) * 0.25D, -0.3D, 0.3D);
        if (this.horizontalCollision) sobe = 0.3D;
        this.setDeltaMovement(Mth.lerp(0.14D, v.x, rumo.x), Mth.lerp(0.4D, v.y, sobe), Mth.lerp(0.14D, v.z, rumo.z));
        v = this.getDeltaMovement();
        if (v.horizontalDistanceSqr() > 1.0E-4D) this.setYRot(Mth.rotLerp(0.3F, this.getYRot(), (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F));
        this.setXRot((float) (-Mth.atan2(v.y, v.horizontalDistance()) * Mth.RAD_TO_DEG) * 0.6F);
        this.yBodyRot = this.yHeadRot = this.getYRot();
        // o dia apaga
        dia = this.level().isDay() && !this.hasCustomName() ? dia + 1 : 0;
        if (dia > 100) {
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 0.5D, this.getZ(), 40, 1.2D, 0.4D, 1.2D, 0.02D);
            this.playSound(net.minecraft.sounds.SoundEvents.FIRE_EXTINGUISH, 1.2F, 0.6F);
            this.discard();
        }
    }

    /** O chao, ou a flor da agua, mais perto da altura dela. */
    private double piso(double x, double z) {
        BlockPos p = BlockPos.containing(x, this.getY() + 2.0D, z);
        for (int i = 0; i < 12; i++, p = p.below()) {
            var estado = this.level().getBlockState(p);
            if (estado.getFluidState().is(FluidTags.WATER) || !estado.getCollisionShape(this.level(), p).isEmpty()) return p.getY() + 1.0D;
        }
        return p.getY();
    }

    /** O proximo ponto da ronda, sem sair do pantano se ja estiver nele. */
    private Vec3 passear() {
        boolean brejo = this.level().getBiome(this.blockPosition()).is(BiomeTags.HAS_SWAMP_HUT) || this.level().getBiome(this.blockPosition()).is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP);
        Vec3 v = this.position();
        for (int i = 0; i < 8; i++) {
            float a = this.getYRot() + (this.random.nextFloat() - 0.5F) * 160.0F;
            v = Vec3.directionFromRotation(0.0F, a).scale(10.0D + this.random.nextDouble() * 10.0D).add(this.position());
            BlockPos p = BlockPos.containing(v);
            if (!this.level().isLoaded(p)) continue;
            var bioma = this.level().getBiome(p);
            if (Math.abs(this.level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()) - this.getY()) < 6.0D
                    && (!brejo || bioma.is(BiomeTags.HAS_SWAMP_HUT) || bioma.is(net.minecraft.world.level.biome.Biomes.MANGROVE_SWAMP))) break;
        }
        return v;
    }

    private void morder(LivingEntity alvo) {
        mordida = 30;
        passa = 26;      // passa direto e faz a volta
        destino = this.position().add(this.getDeltaMovement().multiply(1.0D, 0.0D, 1.0D).normalize().scale(12.0D));
        boolean encara = alvo.getViewVector(1.0F).dot(this.getEyePosition().subtract(alvo.getEyePosition()).normalize()) > 0.6D;
        if (!alvo.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE))) return;
        alvo.setSecondsOnFire(4);
        if (encara) alvo.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50), this);
        this.playSound(Sons.Voz.BOITATA.dor(), 1.6F, 0.7F);
    }

    @Override
    public void travel(Vec3 entrada) {
        this.move(MoverType.SELF, this.getDeltaMovement());
    }

    // ------------------------------------------------------------------ o que nao a incomoda
    @Override
    public boolean causeFallDamage(float altura, float k, DamageSource fonte) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public float getLightLevelDependentMagicValue() {
        return 1.0F;
    }

    @Override
    public boolean isSunBurnTick() {
        return false;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return this.getBoundingBox().inflate(8.0D);
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160.0D * 160.0D;
    }

    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.BOITATA.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.BOITATA.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.BOITATA.morte(); }
}
