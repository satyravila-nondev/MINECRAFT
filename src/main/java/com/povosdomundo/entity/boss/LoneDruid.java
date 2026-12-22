package com.povosdomundo.entity.boss;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.event.Atordoar;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Boss do portao 4.
 * - URSO: luta ao lado dele o tempo todo. Se o urso cair, o druida sente a dor (75 de dano) e fica abalado por 3 s;
 *   25 s depois ele chama outro.
 * - RAIZES: ergue os bracos e o chao racha embaixo de cada jogador. Quem ainda estiver no circulo 1 s depois fica preso.
 * - FORMA DE URSO: na metade da vida ele mesmo vira urso, mais forte e mais rapido, e investe em linha reta. Nao chama mais ninguem,
 *   mas o urso que estiver de pe continua na luta.
 */
public class LoneDruid extends BossDaArena {

    private static final EntityDataAccessor<Boolean> URSO = SynchedEntityData.defineId(LoneDruid.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDimensions TAMANHO_URSO = EntityDimensions.scalable(2.3F, 2.5F);
    private static final ParticleOptions FOLHAS = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.OAK_LEAVES.defaultBlockState());
    private static final ParticleOptions TERRA = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ROOTED_DIRT.defaultBlockState());

    public static final float DOR_DO_URSO = 75.0F;
    private static final double ALCANCE_RAIZES = 24.0D, RAIO_RAIZES = 2.4D;
    private static final float DANO_RAIZES = 8.0F;
    private static final int BROTAR = 20, PRESO = 40, ABALADO = 60, NOVO_URSO = 500;
    /** Na forma de homem ele bate mais fraco: o ataque da carta e o do urso. */
    private static final AttributeModifier HOMEM = new AttributeModifier(UUID.fromString("0f6b2d5e-8a3c-4c71-b0d4-91c5a7e3f842"), "Forma de homem", -8.0D, AttributeModifier.Operation.ADDITION);

    private final InvestidaUrso investida = new InvestidaUrso(this, 22.0F, 110);
    private final List<Vec3> raizes = new ArrayList<>();
    @Nullable
    private UrsoEspiritual urso;
    private int esperaUrso = 5, esperaRaizes = 100, brotando = 0, abalado = 0;

    public LoneDruid(EntityType<? extends LoneDruid> tipo, Level mundo) {
        super(tipo, mundo, BossEvent.BossBarColor.GREEN);
        this.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(ModItems.CAJADO_URSO.get()));
        this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        if (!mundo.isClientSide) this.getAttribute(Attributes.ATTACK_DAMAGE).addTransientModifier(HOMEM);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
                .add(Attributes.MAX_HEALTH, 750.0D).add(Attributes.ATTACK_DAMAGE, 22.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.27D).add(Attributes.ARMOR, 14.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(URSO, false);
    }

    @Override
    public int portao() {
        return 4;
    }

    @Override
    public Golpe golpe() {
        return virouUrso() ? Golpe.MAOS : Golpe.CAJADO;
    }

    @Override
    protected boolean ocupado() {
        return brotando > 0 || abalado > 0 || investida.correndo();
    }

    /** O urso que esta lutando com ele agora. */
    @Nullable
    public UrsoEspiritual urso() {
        return urso;
    }

    public boolean abalado() {
        return abalado > 0;
    }

    @Override
    public boolean canAttack(LivingEntity alvo) {
        return !(alvo instanceof UrsoEspiritual u && u.getOwner() == this) && super.canAttack(alvo);
    }

    // ------------------------------------------------------------------ forma de urso
    public boolean virouUrso() {
        return this.entityData.get(URSO);
    }

    @Override
    protected void enfurecer() {
        virar();
        brotando = 0;
        raizes.clear();
        this.playSound(SoundEvents.POLAR_BEAR_WARNING, 3.0F, 0.5F);
        if (this.level() instanceof ServerLevel s) s.sendParticles(FOLHAS, this.getX(), this.getY() + 1.3D, this.getZ(), 160, 1.0D, 1.0D, 1.0D, 0.1D);
    }

    private void virar() {
        this.entityData.set(URSO, true);
        this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        this.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(HOMEM);
        this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.35D);
        this.refreshDimensions();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (emFuria()) virar();
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dado) {
        super.onSyncedDataUpdated(dado);
        if (URSO.equals(dado)) this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return virouUrso() ? TAMANHO_URSO : super.getDimensions(pose);
    }

    // ------------------------------------------------------------------ luta
    @Override
    protected void lutar() {
        cuidarDoUrso();
        if (abalado > 0) {
            abalado--;
            this.getNavigation().stop();
            if (abalado % 6 == 0 && this.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.SMOKE, this.getX(), this.getY() + this.getBbHeight() + 0.2D, this.getZ(), 4, 0.4D, 0.1D, 0.4D, 0.01D);
            return;
        }
        if (virouUrso()) {
            investida.tick();
            return;
        }
        if (brotando > 0) {
            brotar();
        } else if (esperaRaizes > 0) {
            esperaRaizes--;
        } else if (serve(this.getTarget()) && this.distanceTo(this.getTarget()) < ALCANCE_RAIZES) {
            comecarRaizes();
        }
    }

    private void cuidarDoUrso() {
        if (urso != null && !urso.isAlive()) {
            boolean caiu = urso.isDeadOrDying();      // se so sumiu, ele chama outro em seguida
            urso = null;
            esperaUrso = caiu ? NOVO_URSO : 20;
            if (caiu) {
                abalado = ABALADO;
                brotando = 0;
                raizes.clear();
                this.invulnerableTime = 0;
                this.hurt(this.damageSources().magic(), DOR_DO_URSO);
                this.playSound(SoundEvents.EVOKER_PREPARE_WOLOLO, 2.5F, 0.6F);
            }
        }
        if (urso != null || virouUrso()) return;
        if (esperaUrso > 0) esperaUrso--;
        else if (this.getTarget() != null) urso = UrsoEspiritual.doBoss(this);
    }

    // ------------------------------------------------------------------ raizes
    private void comecarRaizes() {
        raizes.clear();
        for (LivingEntity e : this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(ALCANCE_RAIZES, 6.0D, ALCANCE_RAIZES), e ->
                (e instanceof Player || e == this.getTarget()) && serve(e) && this.distanceTo(e) < ALCANCE_RAIZES)) raizes.add(e.position());
        if (raizes.isEmpty()) return;
        brotando = BROTAR;
        this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.ROOTED_DIRT_BREAK, 3.0F, 0.6F);
        this.playSound(SoundEvents.EVOKER_CAST_SPELL, 2.0F, 0.6F);
    }

    private void brotar() {
        this.getNavigation().stop();
        if (!(this.level() instanceof ServerLevel s)) return;
        brotando--;
        for (Vec3 p : raizes) {
            if (brotando > 0) {
                for (int i = 0; i < 6; i++) {
                    double a = Math.PI / 3.0D * i + brotando * 0.25D;
                    s.sendParticles(TERRA, p.x + Math.cos(a) * RAIO_RAIZES, p.y + 0.1D, p.z + Math.sin(a) * RAIO_RAIZES, 2, 0.1D, 0.05D, 0.1D, 0.0D);
                }
                for (int i = 0; i < 16 && brotando % 4 == 3; i++) {      // anel verde: a terra sozinha some no piso escuro
                    double a = Math.PI * 0.125D * i;
                    s.sendParticles(ParticleTypes.HAPPY_VILLAGER, p.x + Math.cos(a) * RAIO_RAIZES, p.y + 0.25D, p.z + Math.sin(a) * RAIO_RAIZES, 1, 0.0D, 0.0D, 0.0D, 0.0D);
                }
                continue;
            }
            s.sendParticles(FOLHAS, p.x, p.y + 0.8D, p.z, 60, RAIO_RAIZES * 0.45D, 0.6D, RAIO_RAIZES * 0.45D, 0.05D);
            for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, new net.minecraft.world.phys.AABB(p, p).inflate(RAIO_RAIZES, 2.0D, RAIO_RAIZES), this::serve)) {
                double dx = e.getX() - p.x, dz = e.getZ() - p.z;
                if (dx * dx + dz * dz > RAIO_RAIZES * RAIO_RAIZES) continue;
                e.invulnerableTime = 0;      // quem acabou de apanhar de outro golpe tambem fica preso
                if (e.hurt(this.damageSources().indirectMagic(this, this), DANO_RAIZES)) Atordoar.prender(e, PRESO, this);
            }
        }
        if (brotando > 0) return;
        this.playSound(SoundEvents.AZALEA_LEAVES_BREAK, 3.0F, 0.6F);
        raizes.clear();
        esperaRaizes = 170;
    }

    @Override protected SoundEvent getAmbientSound() { return virouUrso() ? SoundEvents.POLAR_BEAR_AMBIENT : SoundEvents.PILLAGER_AMBIENT; }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return virouUrso() ? SoundEvents.POLAR_BEAR_HURT : SoundEvents.PILLAGER_HURT; }
    @Override protected SoundEvent getDeathSound() { return virouUrso() ? SoundEvents.POLAR_BEAR_DEATH : SoundEvents.PILLAGER_DEATH; }
    @Override protected float getSoundVolume() { return 1.6F; }
    @Override public float getVoicePitch() { return 0.6F; }
}
