package com.povosdomundo.fera;

import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.entity.monster.Investida;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Auroque das Brumas: boi do frio que anda em manada. Mexeu com um, mexeu com todos:
 * havendo bezerro, os adultos fecham um circulo em volta dele e so o maior investe; sem bezerro, investem todos.
 * Quem toca a trompa leva a manada junto.
 */
public class Auroque extends Animal implements Golpeador {

    private static final double MANADA = 24.0D;
    private static final int ALARME = 400;

    private final Investida investida = new Investida(this, 10.0F, () -> Sons.Voz.AUROQUE.dor());
    @Nullable
    private LivingEntity ameaca;
    @Nullable
    private UUID pastor;
    private int alarme = 0, segue = 0;

    public Auroque(EntityType<? extends Auroque> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 8;
        this.setMaxUpStep(1.0F);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Animal.createMobAttributes().add(Attributes.MAX_HEALTH, 60.0D).add(Attributes.ATTACK_DAMAGE, 8.0D).add(Attributes.MOVEMENT_SPEED, 0.24D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8D).add(Attributes.ARMOR, 4.0D).add(Attributes.FOLLOW_RANGE, 32.0D).add(Attributes.ATTACK_KNOCKBACK, 1.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.35D, true));
        this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.1D, Ingredient.of(Items.WHEAT), false));
        this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.2D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D) {
            @Override
            public boolean canUse() {
                return alarme == 0 && segue == 0 && super.canUse();
            }
        });
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor mundo, DifficultyInstance d, MobSpawnType como, @Nullable SpawnGroupData grupo, @Nullable CompoundTag tag) {
        this.getAttribute(Attributes.MAX_HEALTH).setBaseValue(50.0D + this.random.nextInt(26));      // quem tem mais vida e o maior
        this.setHealth(this.getMaxHealth());
        return super.finalizeSpawn(mundo, d, como, grupo == null ? new AgeableMob.AgeableMobGroupData(0.3F) : grupo, tag);
    }

    /** Tamanho no desenho, conforme a vida de nascenca. */
    public float porte() {
        return 0.92F + Mth.clamp((this.getMaxHealth() - 50.0F) / 25.0F, 0.0F, 1.0F) * 0.23F;
    }

    // ------------------------------------------------------------------ manada
    private List<Auroque> manada() {
        return this.level().getEntitiesOfClass(Auroque.class, this.getBoundingBox().inflate(MANADA, 10.0D, MANADA), Auroque::isAlive);
    }

    @Nullable
    private static Auroque maior(List<Auroque> todos) {
        return todos.stream().filter(a -> !a.isBaby()).max(Comparator.comparingDouble(Auroque::getMaxHealth).thenComparingInt(Auroque::getId)).orElse(null);
    }

    @Override
    public boolean hurt(DamageSource fonte, float quanto) {
        boolean feriu = super.hurt(fonte, quanto);
        if (feriu && !this.level().isClientSide && fonte.getEntity() instanceof LivingEntity e && !(e instanceof Auroque) && this.canAttack(e)) {
            for (Auroque a : manada()) a.alarmar(e);
        }
        return feriu;
    }

    private void alarmar(LivingEntity e) {
        ameaca = e;
        alarme = ALARME;
        if (e.getUUID().equals(pastor)) segue = 0;
    }

    /** Em guarda em volta dos bezerros, sem atacar. */
    public boolean guardando() {
        return alarme > 0 && this.getTarget() == null;
    }

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (!this.isBaby()) investida.tick();
        if (alarme > 0) defender();
        else if (segue > 0) seguir();
    }

    private void defender() {
        if (--alarme == 0 || ameaca == null || !ameaca.isAlive() || ameaca.distanceToSqr(this) > 36.0D * 36.0D || !this.canAttack(ameaca)) {
            alarme = 0;
            ameaca = null;
            this.setTarget(null);
            return;
        }
        if (this.tickCount % 10 != 0) return;
        List<Auroque> todos = manada();
        List<Auroque> bezerros = todos.stream().filter(Auroque::isBaby).toList();
        if (this.isBaby()) {      // para o meio
            Vec3 m = meio(bezerros);
            this.getNavigation().moveTo(m.x, m.y, m.z, 1.3D);
            return;
        }
        Auroque chefe = maior(todos);
        if (bezerros.isEmpty() || this == chefe || this.distanceToSqr(ameaca) < 16.0D) {
            this.setTarget(ameaca);
            return;
        }
        this.setTarget(null);
        List<Auroque> guardas = todos.stream().filter(a -> !a.isBaby() && a != chefe).sorted(Comparator.comparingInt(Auroque::getId)).toList();
        Vec3 m = meio(bezerros);
        double a = Math.atan2(ameaca.getZ() - m.z, ameaca.getX() - m.x) + Math.PI * 2.0D * guardas.indexOf(this) / guardas.size();
        Vec3 posto = m.add(Math.cos(a) * 3.6D, 0.0D, Math.sin(a) * 3.6D);
        if (this.position().subtract(posto).horizontalDistanceSqr() > 2.0D) this.getNavigation().moveTo(posto.x, posto.y, posto.z, 1.3D);
        else {
            this.getNavigation().stop();
            this.getLookControl().setLookAt(ameaca, 30.0F, 30.0F);
        }
    }

    private Vec3 meio(List<Auroque> quem) {
        Vec3 m = Vec3.ZERO;
        for (Auroque a : quem) m = m.add(a.position());
        return quem.isEmpty() ? this.position() : m.scale(1.0D / quem.size());
    }

    // ------------------------------------------------------------------ trompa
    /** A manada em volta passa a seguir quem tocou. Devolve quantos vieram. */
    public static int chamar(ServerPlayer p) {
        int n = 0;
        for (Auroque a : p.serverLevel().getEntitiesOfClass(Auroque.class, p.getBoundingBox().inflate(40.0D, 16.0D, 40.0D), Auroque::isAlive)) {
            if (a.alarme > 0 && a.ameaca == p) continue;
            a.pastor = p.getUUID();
            a.segue = FerasConfig.TROMPA_SEGUNDOS.get() * 20;
            n++;
        }
        return n;
    }

    public boolean seguindo() {
        return segue > 0;
    }

    private void seguir() {
        segue--;
        Player p = pastor == null ? null : this.level().getPlayerByUUID(pastor);
        if (p == null || !p.isAlive() || segue == 0) {
            segue = 0;
            this.setTarget(null);
            return;
        }
        if (this.isBaby() || this.tickCount % 10 != 0) return;
        LivingEntity alvo = p.getLastHurtMob();
        boolean briga = alvo != null && alvo.isAlive() && !(alvo instanceof Auroque) && p.tickCount - p.getLastHurtMobTimestamp() < 200 && this.canAttack(alvo) && this.distanceToSqr(alvo) < 900.0D;
        this.setTarget(briga ? alvo : null);
        if (!briga && this.distanceToSqr(p) > 49.0D) this.getNavigation().moveTo(p, 1.35D);
        else if (!briga && this.distanceToSqr(p) < 20.0D) this.getNavigation().stop();
    }

    // ------------------------------------------------------------------ o resto
    @Override
    public void aiStep() {
        super.aiStep();
        if (this.level().isClientSide && this.random.nextInt(50) == 0) {      // bafo no frio
            Vec3 f = Vec3.directionFromRotation(0.0F, this.yHeadRot).scale(this.getBbWidth() * 0.95D);
            for (int i = 0; i < 4; i++) this.level().addParticle(ParticleTypes.CLOUD, this.getX() + f.x, this.getY() + this.getBbHeight() * 0.6D, this.getZ() + f.z, f.x * 0.03D, 0.01D, f.z * 0.03D);
        }
    }

    @Override
    public boolean isFood(ItemStack item) {
        return item.is(Items.WHEAT);
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob outro) {
        Auroque b = ModEntities.AUROQUE.get().create(mundo);
        if (b != null) b.getAttribute(Attributes.MAX_HEALTH).setBaseValue((this.getAttributeBaseValue(Attributes.MAX_HEALTH) + outro.getAttributeBaseValue(Attributes.MAX_HEALTH)) / 2.0D);
        return b;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState bloco) {
        this.playSound(net.minecraft.sounds.SoundEvents.RAVAGER_STEP, 0.25F, 0.9F);
    }

    @Override public float getVoicePitch() { return super.getVoicePitch() * (this.isBaby() ? 1.0F : 1.0F / this.porte()); }
    @Override protected SoundEvent getAmbientSound() { return Sons.Voz.AUROQUE.ambiente(); }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return Sons.Voz.AUROQUE.dor(); }
    @Override protected SoundEvent getDeathSound() { return Sons.Voz.AUROQUE.morte(); }

    // ------------------------------------------------------------------ animacao
    private final Movimento movimento = new Movimento();

    @Override
    public Movimento movimento() {
        return movimento;
    }

    @Override
    public void swing(InteractionHand mao, boolean avisar) {
        super.swing(mao, avisar);
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ESPECIAL) movimento.especial(this.tickCount);
        else super.handleEntityEvent(evento);
    }
}
