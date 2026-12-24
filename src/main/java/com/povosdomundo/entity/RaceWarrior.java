package com.povosdomundo.entity;

import com.povosdomundo.Sons;
import com.povosdomundo.Config;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.entity.ai.PatrulharGoal;
import com.povosdomundo.entity.ai.SeguirDonoGoal;
import com.povosdomundo.event.Inimigos;
import com.povosdomundo.reputacao.Companheiros;
import com.povosdomundo.reputacao.Contratados;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Guerras;
import com.povosdomundo.taverna.Taverna;
import com.povosdomundo.taverna.Tavernas;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MobType;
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
import java.util.List;
import java.util.UUID;

/**
 * Guerreiro de uma raca (arqueiro, guarda, xama...).
 * - Neutro por padrao: defende a vila contra monstros e revida se atacado (chama aliados).
 *   Com "guerreiros_atacam_jogador" na config, ataca jogadores tambem.
 * - Nasce com a arma da classe. Arqueiros atiram flechas, xamas e magos lancam pocoes,
 *   os demais lutam corpo a corpo.
 * - Povos hostis (mortos-vivos) atacam jogadores e os outros povos, queimam ao sol e somem de longe como monstros.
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
            escolherAlvos();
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
        this.goalSelector.addGoal(4, new SeguirDonoGoal(this));
        this.goalSelector.addGoal(5, new MoveTowardsRestrictionGoal(this, 0.8D));
        this.goalSelector.addGoal(6, new PatrulharGoal(this));
        this.goalSelector.addGoal(7, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new Revide(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Monster.class, 10, true, false,
                e -> !(e instanceof Creeper) && (dono == null || Inimigos.de(this, e) && pertoDoDono(e))));
        if (hostileToPlayers()) {
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, true));
        }
    }

    /** Fica fora de registerGoals porque la a classe do guerreiro ainda nao foi definida. */
    private void escolherAlvos() {
        if (!hostil()) {
            this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, RaceWarrior.class, 10, true, false, this::inimigoDoPovo));
            this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, this::jogadorInimigo));
            return;
        }
        this.targetSelector.removeAllGoals(g -> true);
        this.targetSelector.addGoal(1, new Revide(this).setAlertOthers());
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, RaceVillager.class, 10, true, false, this::inimigoDoPovo));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, RaceWarrior.class, 10, true, false, this::inimigoDoPovo));
    }

    /** Revida e chama os do proprio povo e os dos povos amigos. */
    private static class Revide extends HurtByTargetGoal {
        Revide(RaceWarrior quem) {
            super(quem);
        }

        @Override
        protected void alertOther(Mob outro, LivingEntity alvo) {
            if (outro instanceof RaceWarrior w && w.aliado(((RaceWarrior) this.mob).povo()) && w.canAttack(alvo)) {      // quem e amigo dos dois lados fica de fora
                super.alertOther(outro, alvo);
            }
        }
    }

    public boolean hostil() {
        return warrior != null && warrior.race.hostil();
    }

    @Nullable
    public Race povo() {
        return warrior == null ? null : warrior.race;
    }

    @Nullable
    private static Race povoDe(LivingEntity e) {
        return e instanceof RaceWarrior w ? w.povo() : e instanceof RaceVillager v ? v.race() : null;
    }

    /** Do mesmo povo ou de um povo amigo. */
    public boolean aliado(@Nullable Race outra) {
        return warrior != null && outra != null && (outra == warrior.race || Aliancas.amigos(outra, warrior.race));
    }

    /** Guerreiros de povos inimigos se atacam assim que se veem. Moradores so correm perigo com os mortos-vivos e com quem veio invadir. */
    protected boolean inimigoDoPovo(LivingEntity e) {
        Race outra = povoDe(e);
        if (warrior == null || outra == null || taverna != null || e instanceof RaceWarrior m && m.taverna != null) return false;
        if (e instanceof RaceVillager) return hostil() && !outra.hostil();       // mercador morto-vivo e pacifico
        if ((dono != null || e instanceof RaceWarrior c && c.dono != null) && !hostil() && !outra.hostil()) return false;      // companheiro nao leva guerra para dentro das cidades
        return Aliancas.inimigos(outra, warrior.race) || e instanceof RaceWarrior w && (w.invasor || invasor) && !aliado(outra);
    }

    /** Quem foi pago enfrenta o Campeao de qualquer povo, menos o do proprio, e o Campeao responde. */
    private boolean parceiro(LivingEntity e) {
        if (taverna != null || e instanceof RaceWarrior m && m.taverna != null) return true;      // na taverna ninguem briga
        Race outra = povoDe(e);
        boolean duelo = e instanceof RaceWarrior w && (isChampion() && w.contrato != null || w.isChampion() && contrato != null);
        return duelo ? outra == povo() : aliado(outra);
    }

    /** Ninguem briga com o proprio povo nem com os amigos dele, nem quando uma flecha erra o alvo. */
    @Override
    public boolean canAttack(LivingEntity alvo) {
        return !parceiro(alvo) && !com.povosdomundo.rival.Rivais.fugindo(this) && super.canAttack(alvo) && !(alvo instanceof Player p && poupa(p));
    }

    // ------------------------------------------------------------------ reputacao
    /** Quem o povo tem como inimigo e atacado assim que e visto. O Campeao espera o duelo. */
    private boolean jogadorInimigo(LivingEntity e) {
        return e instanceof Player p && !isChampion() && dono == null && Reputacao.nivel(p, warrior.race) == Nivel.INIMIGO;
    }

    /** Tregua, area neutra do quadro ou cidade sob invasao. Nada disto segura mortos-vivos nem invasores. */
    private boolean poupa(Player p) {
        if (com.povosdomundo.rival.Rivais.atrasDe(this, p)) return false;
        if (this.level().isClientSide || warrior == null) return false;
        if (dono != null) return true;
        if (hostil() || invasor) return false;
        return Reputacao.emPaz(p, warrior.race) || Guerras.defendendo(this) && this.getLastHurtByMob() != p;
    }

    // ------------------------------------------------------------------ companheiro de um aliado
    @Nullable
    private UUID dono;
    private int semDono;

    @Nullable
    public UUID dono() {
        return dono;
    }

    public void acompanhar(UUID dono) {
        this.dono = dono;
    }

    /** Soma o tempo sem ver o dono; zero recomeca a conta. */
    public int semDono(int mais) {
        return semDono = mais == 0 ? 0 : semDono + mais;
    }

    // ------------------------------------------------------------------ contratado no quadro
    @Nullable
    private UUID contrato;

    @Nullable
    public UUID contrato() {
        return contrato;
    }

    public void contratar(UUID contrato) {
        this.contrato = contrato;
        this.entityData.set(CONTRATADO, true);
    }

    /** Quem guarda o contrato e o jogador: o guerreiro volta a aparecer ao lado dele. */
    @Override
    public boolean shouldBeSaved() {
        return contrato == null && super.shouldBeSaved();
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mao) {
        if (this.entityData.get(MERCENARIO) && this.isAlive()) {
            if (mao == InteractionHand.MAIN_HAND && p instanceof ServerPlayer s) Tavernas.abrir(s, this);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        if (!this.entityData.get(CONTRATADO) || !this.isAlive()) return super.mobInteract(p, mao);
        if (p instanceof ServerPlayer s) return Contratados.cuidar(this, s, mao) ? InteractionResult.CONSUME : super.mobInteract(p, mao);
        ItemStack i = p.getItemInHand(mao);
        return i.isEdible() || i.isEmpty() && mao == InteractionHand.MAIN_HAND ? InteractionResult.SUCCESS : super.mobInteract(p, mao);
    }

    // ------------------------------------------------------------------ mercenario de uma taverna
    @Nullable
    private Taverna taverna;
    @Nullable
    private BlockPos posto;
    private int raio = 3;

    @Nullable
    public Taverna taverna() {
        return taverna;
    }

    /** Fica no salao, nao briga e nao se fere: com ele se contrata a elite da casa. */
    public void empregar(Taverna taverna, int raio) {
        this.taverna = taverna;
        this.raio = Math.max(1, raio);
        this.entityData.set(MERCENARIO, true);
        this.setInvulnerable(true);
        this.setPersistenceRequired();
    }

    /** A estrutura gira ao nascer, entao o lugar dele so se conhece no primeiro tick. */
    private void guardarPosto() {
        if (posto == null) posto = this.blockPosition();
        if (!this.hasRestriction()) this.restrictTo(posto, raio);
    }

    @Override
    public boolean canBeLeashed(Player p) {
        return !this.entityData.get(MERCENARIO) && super.canBeLeashed(p);
    }

    @Override
    protected boolean canRide(net.minecraft.world.entity.Entity em) {
        return taverna == null && super.canRide(em);
    }

    private boolean pertoDoDono(LivingEntity e) {
        Player p = this.level().getPlayerByUUID(dono);
        return p != null && p.distanceToSqr(e) < 144.0D;
    }

    // ------------------------------------------------------------------ invasoes e hordas
    private boolean invasor = false;

    /** Veio num ataque: enfrenta jogadores, guardas e moradores, e some se o ataque acabar. */
    public void invadir() {
        this.invasor = true;
    }

    public boolean invasor() {
        return invasor;
    }

    private static boolean hostileToPlayers() {
        try {
            return Config.WARRIORS_ATTACK_PLAYERS.get();
        } catch (IllegalStateException configNotLoaded) {
            return false;
        }
    }

    // ------------------------------------------------------------------ rival
    private static final net.minecraft.network.syncher.EntityDataAccessor<Integer> MARCAS = net.minecraft.network.syncher.SynchedEntityData.defineId(RaceWarrior.class, net.minecraft.network.syncher.EntityDataSerializers.INT);

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> CONTRATADO = net.minecraft.network.syncher.SynchedEntityData.defineId(RaceWarrior.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    private static final net.minecraft.network.syncher.EntityDataAccessor<Boolean> MERCENARIO = net.minecraft.network.syncher.SynchedEntityData.defineId(RaceWarrior.class, net.minecraft.network.syncher.EntityDataSerializers.BOOLEAN);

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MARCAS, 0);
        this.entityData.define(CONTRATADO, false);
        this.entityData.define(MERCENARIO, false);
    }

    /** As cicatrizes de um rival, um bit para cada. */
    public int marcas() {
        return this.entityData.get(MARCAS);
    }

    public void marcas(int quais) {
        this.entityData.set(MARCAS, quais);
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
        if (!this.level().isClientSide && taverna != null) guardarPosto();
        if (!this.level().isClientSide && invasor && this.tickCount % 100 == 0 && !Guerras.emAtaque(this)) {
            this.discard();           // sobrou de um ataque que ja nao existe
            return;
        }
        if (!this.level().isClientSide) com.povosdomundo.rival.Rivais.tick(this);
        if (this.isRemoved()) return;
        if (!this.level().isClientSide && contrato != null) Contratados.conferir(this);
        else if (!this.level().isClientSide && dono != null) Companheiros.acompanhar(this);
        if (this.isRemoved()) return;
        if (!this.level().isClientSide && this.tickCount % 10 == 0 && this.getTarget() instanceof Player p && !canAttack(p)) this.setTarget(null);
        if (!this.level().isClientSide && this.tickCount == 5) {
            equipWeapon();            // guerreiros colocados por estrutura ou comando tambem recebem a arma
        }
        if (!this.level().isClientSide && hostil() && !isChampion() && this.isAlive()) {
            if (this.isSunBurnTick() && !com.povosdomundo.rival.Rivais.rival(this)) this.setSecondsOnFire(8);
            if (warrior == WarriorType.MORTO_NECROMANTE) erguerMortos();
        }
        if (!this.level().isClientSide && warrior == WarriorType.EXILADO_CURANDEIRO && this.isAlive()) curarAliados();
    }

    // ------------------------------------------------------------------ curandeiro
    private static final double ALCANCE_CURA = 12.0D;
    private static final float CURA = 8.0F;

    /** A cada 8 s, se alguem do povo por perto (ou ele mesmo) perdeu um quarto da vida, ergue o cajado e cura todos os feridos. */
    private void curarAliados() {
        if (ritual > 0) {
            this.getNavigation().stop();
            if (--ritual == 0) feridos().forEach(this::curar);
            return;
        }
        if (esperaRitual > 0) esperaRitual--;
        if (esperaRitual > 0 || this.tickCount % 10 != 0 || feridos().isEmpty()) return;
        esperaRitual = 160;
        ritual = PREPARO;
        this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.8F);
    }

    private List<LivingEntity> feridos() {
        return this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(ALCANCE_CURA, 6.0D, ALCANCE_CURA),
                e -> e.isAlive() && e.getHealth() < e.getMaxHealth() * 0.75F
                        && (e instanceof RaceWarrior w && w.warrior != null && w.warrior.race == warrior.race
                        || e instanceof RaceVillager v && v.race() == warrior.race));
    }

    private void curar(LivingEntity ferido) {
        ferido.heal(CURA);
        if (this.level() instanceof ServerLevel nivel) {
            nivel.sendParticles(ParticleTypes.HEART, ferido.getX(), ferido.getY(1.0D), ferido.getZ(), 4, 0.4D, 0.3D, 0.4D, 0.0D);
            nivel.sendParticles(ParticleTypes.END_ROD, ferido.getX(), ferido.getY(0.5D), ferido.getZ(), 16, 0.4D, 0.7D, 0.4D, 0.03D);
            nivel.playSound(null, ferido.blockPosition(), SoundEvents.AMETHYST_CLUSTER_PLACE, SoundSource.NEUTRAL, 1.2F, 1.3F);
        }
    }

    // ------------------------------------------------------------------ necromante
    /** Marca o Carnical erguido por um Necromante: nao deixa itens, cartas nem experiencia. */
    public static final String NBT_ERGUIDO = "povos_erguido";
    private static final int MAX_ERGUIDOS = 2;
    private int esperaRitual = 60;
    private int ritual = 0;

    /** A cada ~20 s de luta, ergue o cajado e puxa um Carnical do chao, com no maximo dois por perto. */
    private void erguerMortos() {
        LivingEntity alvo = this.getTarget();
        if (ritual > 0) {
            this.getNavigation().stop();
            if (--ritual == 0) erguer(alvo);
            return;
        }
        if (esperaRitual > 0) esperaRitual--;
        if (esperaRitual > 0 || alvo == null || !alvo.isAlive()) return;
        long perto = this.level().getEntitiesOfClass(RaceWarrior.class, this.getBoundingBox().inflate(16.0D),
                w -> w.isAlive() && w.getPersistentData().getBoolean(NBT_ERGUIDO)).size();
        esperaRitual = perto >= MAX_ERGUIDOS ? 100 : 400;
        if (perto >= MAX_ERGUIDOS) return;
        ritual = PREPARO;
        this.level().broadcastEntityEvent(this, EVENTO_ESPECIAL);
        this.playSound(SoundEvents.EVOKER_PREPARE_SUMMON, 0.8F, 0.8F);
    }

    private void erguer(@Nullable LivingEntity alvo) {
        if (!(this.level() instanceof ServerLevel nivel)) return;
        EntityType<RaceWarrior> tipo = ModEntities.WARRIORS.get(WarriorType.MORTO_CARNICAL).get();
        for (int i = 0; i < 16; i++) {
            double giro = this.random.nextDouble() * Math.PI * 2.0D, longe = 1.5D + this.random.nextDouble() * 2.0D;
            BlockPos pos = BlockPos.containing(this.getX() + Math.cos(giro) * longe, this.getY() + 0.5D, this.getZ() + Math.sin(giro) * longe);
            if (!nivel.getBlockState(pos.below()).isSolid() || !nivel.noCollision(tipo.getAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) continue;
            RaceWarrior morto = tipo.create(nivel);
            if (morto == null) return;
            morto.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, this.getYRot(), 0.0F);
            morto.finalizeSpawn(nivel, nivel.getCurrentDifficultyAt(pos), MobSpawnType.MOB_SUMMONED, null, null);
            morto.getPersistentData().putBoolean(NBT_ERGUIDO, true);
            morto.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            morto.setTarget(alvo);
            nivel.addFreshEntity(morto);
            nivel.sendParticles(ParticleTypes.SOUL, morto.getX(), morto.getY(0.4D), morto.getZ(), 24, 0.4D, 0.7D, 0.4D, 0.03D);
            nivel.playSound(null, pos, SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 2.0F, 0.8F);
            return;
        }
    }

    @Override
    public boolean shouldDropExperience() {
        return super.shouldDropExperience() && !this.getPersistentData().getBoolean(NBT_ERGUIDO);
    }

    @Override
    public MobType getMobType() {
        return hostil() ? MobType.UNDEAD : super.getMobType();
    }

    @Override
    protected boolean shouldDespawnInPeaceful() {
        return hostil();
    }

    // ------------------------------------------------------------------ ataque a distancia
    @Override
    public void performRangedAttack(LivingEntity target, float power) {
        if (ritual > 0) return;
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
        if (invasor) tag.putBoolean("Invasor", true);
        if (patrulha) tag.putBoolean("Patrulha", true);
        if (lider != null) tag.putUUID("Lider", lider);
        if (dono != null) tag.putUUID("Dono", dono);
        if (taverna != null) {
            tag.putString("Taverna", taverna.id);
            tag.putInt("Raio", raio);
            if (posto != null) tag.put("Posto", net.minecraft.nbt.NbtUtils.writeBlockPos(posto));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        invasor = tag.getBoolean("Invasor");
        patrulha = tag.getBoolean("Patrulha");
        lider = tag.hasUUID("Lider") ? tag.getUUID("Lider") : null;
        dono = tag.hasUUID("Dono") ? tag.getUUID("Dono") : null;
        Taverna casa = Taverna.de(tag.getString("Taverna"));
        if (casa != null) empregar(casa, tag.getInt("Raio"));
        posto = casa != null && tag.contains("Posto") ? net.minecraft.nbt.NbtUtils.readBlockPos(tag.getCompound("Posto")) : null;
    }

    /** Montado, senta com o quadril na sela. */
    @Override
    public double getMyRidingOffset() {
        return -0.6D;
    }

    // ------------------------------------------------------------------ outros
    @Override
    public boolean removeWhenFarAway(double distanciaAoQuadrado) {
        if (invasor || dono != null) return false;        // quem decide e o ataque, ou o dono
        if (hostil()) return true;
        return patrulha && distanciaAoQuadrado > PatrulhaOrc.LONGE * PatrulhaOrc.LONGE;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return warrior == null ? null : Sons.de(warrior.race).ambiente();
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return warrior == null ? SoundEvents.GENERIC_HURT : Sons.de(warrior.race).dor();
    }

    @Override
    protected SoundEvent getDeathSound() {
        return warrior == null ? SoundEvents.GENERIC_DEATH : Sons.de(warrior.race).morte();
    }

    /** Guerreiro fala mais grosso que morador, e Campeao mais ainda. */
    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * (isChampion() ? 0.76F : 0.92F);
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
