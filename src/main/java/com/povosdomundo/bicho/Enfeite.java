package com.povosdomundo.bicho;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/**
 * Bicho de enfeite: aves, mariposa do End e cogumelo vivo. So da vida ao cenario, entao tudo aqui e barato de proposito:
 * nenhum objetivo, nenhum calculo de caminho e nenhum empurrao entre eles. Some quando os jogadores se afastam.
 */
public class Enfeite extends PathfinderMob {

    private static final EntityDataAccessor<Boolean> VOANDO = SynchedEntityData.defineId(Enfeite.class, EntityDataSerializers.BOOLEAN),
            QUIETO = SynchedEntityData.defineId(Enfeite.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> COR = SynchedEntityData.defineId(Enfeite.class, EntityDataSerializers.BYTE);

    private final Bichos.Especie especie;
    /** No chao: quanto falta para o proximo gesto. No ar: quanto falta para procurar pouso. */
    private int espera, tempo;
    private float volta;
    private boolean pousando;
    @Nullable private Vec3 alvo, centro;
    /** So na tela, de 0 a 1 (sobe e curva, de -1 a 1). O primeiro e o do tick anterior. */
    private final float[] nado = new float[2], medo = new float[2], voo = new float[2], sobe = new float[2], curva = new float[2];

    public Enfeite(EntityType<? extends Enfeite> tipo, Level mundo, Bichos.Especie especie) {
        super(tipo, mundo);
        this.especie = especie;
        this.setMaxUpStep(1.0F);
        this.espera = 20 + this.random.nextInt(200);
        if (mundo != null && !mundo.isClientSide) cor(this.random.nextInt(especie.variantes));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(VOANDO, false);
        this.entityData.define(QUIETO, false);
        this.entityData.define(COR, (byte) 0);
    }

    public Bichos.Especie especie() {
        return especie;
    }

    public int cor() {
        return this.entityData.get(COR);
    }

    public void cor(int cor) {
        this.entityData.set(COR, (byte) cor);
    }

    public boolean voando() {
        return this.entityData.get(VOANDO);
    }

    /** A coruja dormindo; o cogumelo enterrado, fingindo que e so um cogumelo. */
    public boolean quieto() {
        return this.entityData.get(QUIETO);
    }

    private boolean e(Bichos.Especie qual) {
        return especie == qual;
    }

    /** Os que planam em circulos, alto. */
    private boolean plana() {
        return e(Bichos.Especie.GAIVOTA) || e(Bichos.Especie.URUBU);
    }

    private boolean ave() {
        return !e(Bichos.Especie.COGUMELO);
    }

    // ------------------------------------------------------------------ cabeca
    @Override
    protected void customServerAiStep() {
        if (voando()) {
            voar();
            return;
        }
        if ((this.tickCount + this.getId()) % 10 == 0) olharEmVolta();
        if (this.isInWater()) {
            if (e(Bichos.Especie.GAIVOTA)) boiar();
            else if (ave()) decolar();
            else this.getJumpControl().jump();
        }
        if (voando() || quieto()) return;
        if (alvo != null) {
            if (--tempo <= 0 || alvo.distanceToSqr(this.getX(), alvo.y, this.getZ()) < 0.12D) alvo = null;
            else this.getMoveControl().setWantedPosition(alvo.x, alvo.y, alvo.z, 1.0D);
            return;
        }
        if (--espera > 0) return;
        if (ave() && this.random.nextInt(e(Bichos.Especie.TSURU) ? 12 : 4) == 0) decolar();
        else if (e(Bichos.Especie.TSURU)) passear(2.0D, 5.0D);
        else passear(ave() ? 1.0D : 2.0D, ave() ? 1.5D : 4.0D);
        espera = 40 + this.random.nextInt(ave() ? 120 : 200);
    }

    /** Duas vezes por segundo: quem chega perto assusta, e o dia faz a coruja dormir. Agachado, ninguem se importa. */
    private void olharEmVolta() {
        Player p = this.level().getNearestPlayer(this, ave() ? 5.0D : 4.0D);
        boolean susto = p != null && !p.isCrouching();
        if (ave()) {
            quieto(e(Bichos.Especie.CORUJA) && this.level().isDay());
            if (susto) assustar();
        } else if (susto) {
            quieto(true);
            alvo = null;
            tempo = 60;
        } else if (quieto() && (tempo -= 10) <= 0) quieto(false);
    }

    private void quieto(boolean sim) {
        this.entityData.set(QUIETO, sim);
    }

    /** O bando levanta junto. */
    private void assustar() {
        decolar();
        for (Enfeite outro : this.level().getEntitiesOfClass(Enfeite.class, this.getBoundingBox().inflate(7.0D), o -> o.especie == especie && !o.voando())) outro.decolar();
    }

    private void passear(double menor, double maior) {
        double a = this.random.nextDouble() * Math.PI * 2.0D, r = Mth.lerp(this.random.nextDouble(), menor, maior);
        BlockPos pos = BlockPos.containing(this.getX() + Math.cos(a) * r, this.getY() + 0.1D, this.getZ() + Math.sin(a) * r);
        if (!this.level().hasChunkAt(pos)) return;
        for (int dy = 1; dy >= -1; dy--) {
            BlockPos q = pos.above(dy);
            BlockState chao = this.level().getBlockState(q.below()), aqui = this.level().getBlockState(q);
            if (!chao.isSolid() || !chao.getFluidState().isEmpty() || !aqui.getFluidState().isEmpty() || !aqui.getCollisionShape(this.level(), q).isEmpty()) continue;
            alvo = Vec3.atBottomCenterOf(q);
            tempo = 80;
            return;
        }
    }

    private void boiar() {
        Vec3 v = this.getDeltaMovement();
        double fundo = this.getFluidHeight(FluidTags.WATER);
        this.setDeltaMovement(v.x * 0.9D, fundo > 0.18D ? Math.min(v.y + 0.04D, 0.06D) : v.y * 0.6D, v.z * 0.9D);
        alvo = null;
    }

    // ------------------------------------------------------------------ voo
    public void decolar() {
        if (!ave() || voando()) return;
        this.entityData.set(VOANDO, true);
        quieto(false);
        this.setNoGravity(true);
        this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.28D, 0.0D));
        alvo = null;
        pousando = false;
        centro = this.position();
        volta = this.random.nextFloat() * Mth.TWO_PI;
        espera = plana() ? 300 + this.random.nextInt(400) : 70 + this.random.nextInt(140);
    }

    private void pousar() {
        this.entityData.set(VOANDO, false);
        this.setNoGravity(false);
        this.setDeltaMovement(this.getDeltaMovement().scale(0.2D));
        alvo = null;
        pousando = false;
        espera = 60 + this.random.nextInt(260);
    }

    private void voar() {
        espera--;
        if (pousando) {
            double longe = alvo.distanceToSqr(this.position());
            if (longe < 0.35D || (this.onGround() || this.isInWater()) && longe < 4.0D) {
                pousar();
                return;
            }
            if (espera < -160) {      // nao conseguiu chegar: da mais uma volta
                pousando = false;
                alvo = null;
                espera = 60;
            }
        } else if (espera <= 0 && this.tickCount % 5 == 0) {
            procurarPouso();
        }
        if (!pousando && (alvo == null || this.horizontalCollision || alvo.distanceToSqr(this.position()) < 4.0D || --tempo <= 0)) rumo();
        Vec3 onde = pousando && alvo.distanceToSqr(this.getX(), alvo.y, this.getZ()) > 6.0D ? alvo.add(0.0D, 1.6D, 0.0D) : alvo;
        if (this.isInWater() && !pousando) onde = this.position().add(0.0D, 4.0D, 0.0D);
        Vec3 falta = onde.subtract(this.position()), v = this.getDeltaMovement();
        double passo = Math.min(e(Bichos.Especie.PASSARINHO) ? 0.34D : 0.29D, 0.10D + falta.length() * 0.10D);
        v = v.add(falta.normalize().scale(passo).subtract(v).scale(0.14D));
        this.setDeltaMovement(v);
        if (v.horizontalDistanceSqr() > 1.0E-4D) {
            float giro = (float) (Mth.atan2(v.z, v.x) * Mth.RAD_TO_DEG) - 90.0F;
            this.setYRot(Mth.approachDegrees(this.getYRot(), giro, 14.0F));
            this.yBodyRot = this.yHeadRot = this.getYRot();
        }
    }

    /** O proximo ponto do voo: a gaivota roda em circulos largos, os outros vao de galho em galho. */
    private void rumo() {
        tempo = 80;
        double r = e(Bichos.Especie.URUBU) ? 15.0D : plana() ? 11.0D : 9.0D;
        volta += plana() ? 0.7F : (this.random.nextFloat() - 0.5F) * 4.0F;
        double x = centro.x + Math.cos(volta) * r, z = centro.z + Math.sin(volta) * r;
        BlockPos pos = BlockPos.containing(x, this.getY(), z);
        double chao = this.level().hasChunkAt(pos) ? this.level().getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) : centro.y;
        if (chao <= this.level().getMinBuildHeight()) chao = centro.y;      // embaixo e o vazio do End: fica na altura de onde saiu
        double alto = chao + (e(Bichos.Especie.URUBU) ? 15.0D : plana() ? 7.0D : 2.5D) + this.random.nextDouble() * 4.0D;
        alvo = new Vec3(x, Math.min(alto, this.getY() + 10.0D), z);
    }

    private void procurarPouso() {
        BlockPos pos = BlockPos.containing(this.getX() + (this.random.nextDouble() - 0.5D) * 20.0D, this.getY(), this.getZ() + (this.random.nextDouble() - 0.5D) * 20.0D);
        if (!this.level().hasChunkAt(pos)) return;
        BlockPos topo = this.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, pos);
        BlockState chao = this.level().getBlockState(topo.below());
        boolean agua = chao.getFluidState().is(FluidTags.WATER);
        if (Math.abs(topo.getY() - this.getY()) > 24.0D || !(agua ? e(Bichos.Especie.GAIVOTA) : chao.isSolid() && chao.getFluidState().isEmpty())) return;
        alvo = Vec3.atBottomCenterOf(topo);
        pousando = true;
    }

    // ------------------------------------------------------------------ corpo
    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide) return;
        chegar(voo, voando() ? 1.0F : 0.0F, 0.16F);
        chegar(medo, quieto() ? 1.0F : 0.0F, 0.14F);
        chegar(nado, this.isInWater() && !voando() ? 1.0F : 0.0F, 0.14F);
        chegar(sobe, voando() ? (float) Mth.clamp((this.getY() - this.yo) * 7.0D, -1.0D, 1.0D) : 0.0F, 0.14F);
        chegar(curva, voando() ? Mth.clamp(Mth.wrapDegrees(this.getYRot() - this.yRotO) / 9.0F, -1.0F, 1.0F) : 0.0F, 0.09F);
    }

    private static void chegar(float[] v, float meta, float passo) {
        v[0] = v[1];
        v[1] = Mth.approach(v[1], meta, passo);
    }

    public float nado(float parcial) { return Mth.lerp(parcial, nado[0], nado[1]); }
    public float medo(float parcial) { return Mth.lerp(parcial, medo[0], medo[1]); }
    public float voo(float parcial) { return Mth.lerp(parcial, voo[0], voo[1]); }
    public float sobe(float parcial) { return Mth.lerp(parcial, sobe[0], sobe[1]); }
    public float curva(float parcial) { return Mth.lerp(parcial, curva[0], curva[1]); }

    /** Para o filme de teste: a pose sem precisar do mundo andando. */
    public void posar(float noAr, float subindo, float parado) {
        voo[0] = voo[1] = noAr;
        sobe[0] = sobe[1] = subindo;
        medo[0] = medo[1] = parado;
    }

    @Override
    public boolean hurt(DamageSource fonte, float dano) {
        boolean feriu = super.hurt(fonte, dano);
        if (feriu && this.isAlive() && !this.level().isClientSide) assustar();
        return feriu;
    }

    /** Ninguem empurra nem e empurrado: a conta de vizinhos e a parte mais cara de um bicho parado. */
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public boolean causeFallDamage(float altura, float vezes, DamageSource fonte) { return false; }
    @Override public boolean canBeLeashed(Player p) { return false; }

    // ------------------------------------------------------------------ nascer e guardar
    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor mundo, DifficultyInstance dif, MobSpawnType como, @Nullable SpawnGroupData grupo, @Nullable CompoundTag dados) {
        cor(corDe(mundo));
        return super.finalizeSpawn(mundo, dif, como, grupo, dados);
    }

    private int corDe(ServerLevelAccessor mundo) {
        var bioma = mundo.getBiome(this.blockPosition());
        int d = this.random.nextInt(100);
        return switch (especie) {
            case PASSARINHO -> bioma.is(Biomes.CHERRY_GROVE) ? (d < 60 ? 3 : 2) : bioma.is(Biomes.PLAINS) || bioma.is(Biomes.SUNFLOWER_PLAINS) ? (d < 65 ? 1 : 0) : d < 45 ? 0 : d < 75 ? 2 : d < 90 ? 3 : 1;
            case CORUJA -> bioma.is(Biomes.SNOWY_TAIGA) ? 1 : d < 85 ? 0 : 1;
            case GAIVOTA -> d < 75 ? 0 : 1;
            case COGUMELO -> bioma.is(Biomes.CRIMSON_FOREST) ? 2 : bioma.is(Biomes.WARPED_FOREST) ? 3 : d < 60 ? 0 : 1;
            default -> d < 60 ? 0 : 1;
        };
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Cor", cor());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        cor(Mth.clamp(tag.getInt("Cor"), 0, especie.variantes - 1));
        this.setNoGravity(false);      // salvo no ar, volta caindo devagar e decola sozinho
        espera = 5;
    }

    @Override
    protected float getStandingEyeHeight(net.minecraft.world.entity.Pose pose, net.minecraft.world.entity.EntityDimensions d) {
        return d.height * 0.8F;
    }

    @Override public int getAmbientSoundInterval() { return 320; }
    @Override protected float getSoundVolume() { return 0.35F; }
    @Override protected SoundEvent getAmbientSound() { return quieto() || e(Bichos.Especie.PASSARINHO) && !this.level().isDay() ? null : especie.voz.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return especie.voz.dor(); }
    @Override protected SoundEvent getDeathSound() { return especie.voz.morte(); }
}
