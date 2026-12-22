package com.povosdomundo.entity;

import com.povosdomundo.Config;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.entity.ai.PatrulharGoal;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * Guerreiro de uma raca (arqueiro, guarda, xama...).
 * - Neutro por padrao: defende a vila contra monstros e revida se atacado (chama aliados).
 *   Com "guerreiros_atacam_jogador" na config, ataca jogadores tambem.
 * - Nasce com a arma da classe. Arqueiros atiram flechas, xamas e magos lancam pocoes,
 *   os demais lutam corpo a corpo.
 */
public class RaceWarrior extends PathfinderMob implements Golpeador, RangedAttackMob {

    protected final WarriorType warrior;

    public RaceWarrior(EntityType<? extends RaceWarrior> type, Level level, WarriorType warrior) {
        super(type, level);
        this.warrior = warrior;
        this.xpReward = 5;
        if (warrior != null) {
            switch (warrior.style) {
                case BOW -> this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0D, 30, 15.0F));
                case MAGIC -> this.goalSelector.addGoal(2, new RangedAttackGoal(this, 1.0D, 50, 10.0F));
                default -> this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.1D, true));
            }
        }
    }

    public WarriorType warrior() {
        return warrior;
    }

    public static AttributeSupplier.Builder createAttributes(WarriorType w) {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, w.health)
                .add(Attributes.ATTACK_DAMAGE, w.damage)
                .add(Attributes.MOVEMENT_SPEED, w.speed)
                .add(Attributes.ARMOR, w.armor)
                .add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new PatrulharGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                e -> !(e instanceof Creeper)));
        if (hostileToPlayers()) {
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    private static boolean hostileToPlayers() {
        try {
            return Config.WARRIORS_ATTACK_PLAYERS.get();
        } catch (IllegalStateException configNotLoaded) {
            return false;
        }
    }

    // ------------------------------------------------------------------ equipamento
    protected String weaponId() {
        return warrior == null ? "" : warrior.weapon;
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType reason,
                                        @Nullable SpawnGroupData data, @Nullable CompoundTag tag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, reason, data, tag);
        equipWeapon();
        return result;
    }

    /** Campeoes carregam armas de raridade maior. */
    protected boolean isChampion() {
        return false;
    }

    protected void equipWeapon() {
        if (!this.getMainHandItem().isEmpty() || weaponId().isEmpty()) return;
        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(weaponId()));
        if (item != null && item != Items.AIR) {
            ItemStack arma = Encaixes.comRaridade(new ItemStack(item), RaridadeArma.sortear(this.random, isChampion()));
            this.setItemSlot(EquipmentSlot.MAINHAND, arma);
            this.setDropChance(EquipmentSlot.MAINHAND, isChampion() ? 2.0F : 0.085F);   // Campeao sempre deixa a arma, inteira
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && warrior != null && warrior.style != WarriorType.Style.MELEE) {
            LivingEntity alvo = this.getTarget();      // os que lutam de perto ja avisam sozinhos
            this.setAggressive(alvo != null && alvo.isAlive());
        }
        if (!this.level().isClientSide && this.tickCount == 5) {
            equipWeapon();            // guerreiros colocados por estrutura ou comando tambem recebem a arma
        }
    }

    // ------------------------------------------------------------------ ataque a distancia
    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        double dx = target.getX() - this.getX();
        double dz = target.getZ() - this.getZ();
        double horizontal = Math.sqrt(dx * dx + dz * dz);
        if (warrior != null && warrior.style == WarriorType.Style.MAGIC) {
            ThrownPotion potion = new ThrownPotion(this.level(), this);
            potion.setItem(PotionUtils.setPotion(new ItemStack(Items.SPLASH_POTION), potionOf(warrior.potion)));
            potion.setXRot(potion.getXRot() + 20.0F);
            double dy = target.getEyeY() - 1.1D - potion.getY();
            potion.shoot(dx, dy + horizontal * 0.2D, dz, 0.75F, 8.0F);
            this.playSound(SoundEvents.WITCH_THROW, 1.0F, 0.8F + this.random.nextFloat() * 0.4F);
            this.level().addFreshEntity(potion);
        } else {
            AbstractArrow arrow = ProjectileUtil.getMobArrow(this, new ItemStack(Items.ARROW), power);
            double dy = target.getY(0.3333D) - arrow.getY();
            arrow.shoot(dx, dy + horizontal * 0.2D, dz, 1.6F, 14 - this.level().getDifficulty().getId() * 4);
            this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.random.nextFloat() * 0.4F + 0.8F));
            this.level().addFreshEntity(arrow);
        }
        this.swing(InteractionHand.MAIN_HAND);
    }

    private static Potion potionOf(String name) {
        return switch (name) {
            case "harming" -> Potions.HARMING;
            case "weakness" -> Potions.WEAKNESS;
            case "slowness" -> Potions.SLOWNESS;
            default -> Potions.POISON;
        };
    }

    // ------------------------------------------------------------------ patrulha
    private boolean patrulha = false;
    @Nullable
    private UUID lider;

    /** lider nulo: este guerreiro e quem guia. */
    public void entrarNaPatrulha(@Nullable RaceWarrior lider) {
        this.patrulha = true;
        this.lider = lider == null ? null : lider.getUUID();
    }

    public boolean emPatrulha() {
        return patrulha;
    }

    /** Quem ele segue, ou nulo se ele mesmo guia (ou se o lider morreu). */
    @Nullable
    public LivingEntity lider() {
        return lider != null && this.level() instanceof ServerLevel s && s.getEntity(lider) instanceof LivingEntity l && l.isAlive() ? l : null;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (patrulha) tag.putBoolean("Patrulha", true);
        if (lider != null) tag.putUUID("Lider", lider);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        patrulha = tag.getBoolean("Patrulha");
        lider = tag.hasUUID("Lider") ? tag.getUUID("Lider") : null;
    }

    /** Montado, senta com o quadril na sela. */
    @Override
    public double getMyRidingOffset() {
        return -0.6D;
    }

    // ------------------------------------------------------------------ outros
    @Override
    public boolean removeWhenFarAway(double distanciaAoQuadrado) {
        return patrulha && distanciaAoQuadrado > PatrulhaOrc.LONGE * PatrulhaOrc.LONGE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.VILLAGER_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (warrior == null ? 1.0F : warrior.race.voicePitch);
    }

    // ------------------------------------------------------------------ animacao
    private final Movimento movimento = new Movimento();

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) golpeNoCliente();
    }

    /** Comeca a animacao e, para os magos, solta as faiscas da cor da pocao na ponta do cajado. */
    private void golpeNoCliente() {
        movimento.golpear(this.tickCount);
        if (warrior == null || warrior.style != WarriorType.Style.MAGIC) return;
        int cor = PotionUtils.getColor(potionOf(warrior.potion));
        double giro = Math.toRadians(this.yBodyRot);
        double frente = this.getBbWidth() * 0.9D, lado = this.getBbWidth() * 0.6D;
        double x = this.getX() - Math.sin(giro) * frente - Math.cos(giro) * lado;
        double z = this.getZ() + Math.cos(giro) * frente - Math.sin(giro) * lado;
        for (int i = 0; i < 14; i++) {
            this.level().addParticle(ParticleTypes.ENTITY_EFFECT, x + this.random.nextGaussian() * 0.15D,
                    this.getY(1.05D) + this.random.nextGaussian() * 0.15D, z + this.random.nextGaussian() * 0.15D,
                    (cor >> 16 & 255) / 255.0D, (cor >> 8 & 255) / 255.0D, (cor & 255) / 255.0D);
        }
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ESPECIAL) movimento.especial(this.tickCount);
        else super.handleEntityEvent(evento);
    }
}
