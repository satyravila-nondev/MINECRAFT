package com.povosdomundo.entity.montaria;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.ai.goal.BreedGoal;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowParentGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.TemptGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.ForgeEventFactory;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Set;

/**
 * O que toda montaria dos povos tem em comum: doma pela comida favorita, usa a sela do jogo, varia de cor,
 * de velocidade, de vida e de pulo, e o filhote herda tudo isso dos pais.
 * A tecla de pulo faz a habilidade de cada especie.
 */
public abstract class Montaria extends AbstractHorse implements Golpeador {

    private static final EntityDataAccessor<Integer> COR = SynchedEntityData.defineId(Montaria.class, EntityDataSerializers.INT);
    /** Uma em cada tantas comidas doma o animal. */
    private static final int CHANCE_DE_DOMAR = 3;
    private static final float CURA = 6.0F;
    /** Quanto um animal pode fugir da media da especie: na natureza e, no limite, depois de muitas geracoes. */
    private static final double SELVAGEM = 0.10D, PIOR = 0.85D, MELHOR = 1.25D;
    private static final Attribute[] HERANCA = {Attributes.MAX_HEALTH, Attributes.MOVEMENT_SPEED, Attributes.JUMP_STRENGTH};

    /** Quantos ticks a investida machuca quem estiver na frente. */
    private static final int CORRIDA = 14;

    private int recarga = 0, correndo = 0;
    private final Set<Integer> atingidos = new HashSet<>();

    protected Montaria(EntityType<? extends Montaria> tipo, Level mundo) {
        super(tipo, mundo);
        this.xpReward = 5;
    }

    protected static AttributeSupplier.Builder atributos(double vida, double velocidade, double pulo) {
        return AbstractHorse.createBaseHorseAttributes().add(Attributes.MAX_HEALTH, vida).add(Attributes.MOVEMENT_SPEED, velocidade)
                .add(Attributes.JUMP_STRENGTH, pulo).add(Attributes.ATTACK_DAMAGE, 3.0D).add(Attributes.FOLLOW_RANGE, 24.0D);
    }

    // ------------------------------------------------------------------ o que muda em cada especie
    /** Quantas cores de pelo existem; igual ao numero de paletas em tools/arte. */
    public abstract int cores();

    protected abstract Ingredient comida();

    /** Altura do topo da sela, de acordo com o modelo. */
    protected abstract double assento();

    /** Falso para quem nao tem filhotes. */
    public boolean procria() {
        return true;
    }

    /** Ticks de descanso depois da habilidade; 0 para usar sempre que tocar o chao. */
    protected int descanso() {
        return 0;
    }

    /** Inteligencia propria da especie, alem de pastar, seguir a comida, namorar e seguir os pais. */
    protected abstract void instintos();

    /** Dano da investida em quem estiver na frente; 0 para quem nao atropela. */
    protected float trombada() {
        return 0.0F;
    }

    /** Verdadeiro para quem usa a habilidade tambem dentro da agua. */
    protected boolean arrancaNaAgua() {
        return false;
    }

    /** Efeito da habilidade no servidor: som, dano, animacao. */
    protected void habilidade(ServerLevel mundo) {
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        if (procria()) this.goalSelector.addGoal(3, new BreedGoal(this, 1.0D));
        this.goalSelector.addGoal(4, new TemptGoal(this, 1.1D, comida(), false));
        if (procria()) this.goalSelector.addGoal(5, new FollowParentGoal(this, 1.1D));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.7D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));
        instintos();
    }

    // ------------------------------------------------------------------ cor e atributos de nascenca
    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(COR, 0);
    }

    public int cor() {
        return Mth.clamp(this.entityData.get(COR), 0, cores() - 1);
    }

    public void cor(int cor) {
        this.entityData.set(COR, cor);
    }

    @Override
    protected void randomizeAttributes(RandomSource sorte) {
        cor(sorte.nextInt(cores()));
        for (Attribute a : HERANCA) this.getAttribute(a).setBaseValue(padrao(a) * (1.0D + (sorte.nextDouble() * 2.0D - 1.0D) * SELVAGEM));
        this.setHealth(this.getMaxHealth());
    }

    /** Atributos e cor ao acaso, para quem nasce sem passar pela natureza. */
    public final void sortear(RandomSource sorte) {
        randomizeAttributes(sorte);
    }

    /** Valor da especie, o mesmo que o livro mostra. */
    @SuppressWarnings("unchecked")
    public final double padrao(Attribute a) {
        return DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) this.getType()).getBaseValue(a);
    }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor mundo, DifficultyInstance dificuldade, MobSpawnType motivo, @Nullable SpawnGroupData grupo, @Nullable CompoundTag nbt) {
        grupo = super.finalizeSpawn(mundo, dificuldade, motivo, grupo, nbt);
        if (!procria()) this.setAge(0);
        return grupo;
    }

    // ------------------------------------------------------------------ procriacao
    @Override
    public boolean canMate(Animal outro) {
        return outro != this && outro.getClass() == this.getClass() && procria() && this.canParent() && ((Montaria) outro).canParent();
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel mundo, AgeableMob outro) {
        if (!procria() || !(this.getType().create(mundo) instanceof Montaria filhote)) return null;
        Montaria par = outro instanceof Montaria m ? m : this;
        herdar(filhote, this, par, this.random);
        if (this.isTamed()) {
            filhote.setTamed(true);
            filhote.setOwnerUUID(this.getOwnerUUID());
        }
        return filhote;
    }

    /** O que passa de pai para filho, para o ovo guardar. */
    public final CompoundTag genes() {
        CompoundTag g = new CompoundTag();
        for (int i = 0; i < HERANCA.length; i++) g.putDouble("Gene" + i, this.getAttributeBaseValue(HERANCA[i]));
        g.putInt("Cor", cor());
        return g;
    }

    public final void genes(CompoundTag g) {
        for (int i = 0; i < HERANCA.length; i++) {
            double base = padrao(HERANCA[i]);
            if (g.contains("Gene" + i)) this.getAttribute(HERANCA[i]).setBaseValue(Mth.clamp(g.getDouble("Gene" + i), base * PIOR, base * MELHOR));
        }
        this.setHealth(this.getMaxHealth());
        cor(g.getInt("Cor"));
    }

    /** Media dos pais com um pouco de sorte, que puxa de leve para melhor, dentro do limite da especie. */
    public static void herdar(Montaria filhote, Montaria pai, Montaria mae, RandomSource sorte) {
        for (Attribute a : HERANCA) {
            double base = filhote.padrao(a), media = (pai.getAttributeBaseValue(a) + mae.getAttributeBaseValue(a)) / 2.0D;
            double v = media + base * (0.015D + 0.045D * sorte.nextGaussian());
            filhote.getAttribute(a).setBaseValue(Mth.clamp(v, base * PIOR, base * MELHOR));
        }
        filhote.setHealth(filhote.getMaxHealth());
        int s = sorte.nextInt(20);
        filhote.cor(s < 9 ? pai.cor() : s < 18 ? mae.cor() : sorte.nextInt(filhote.cores()));
    }

    // ------------------------------------------------------------------ domar, cuidar e montar
    @Override
    public boolean isFood(ItemStack item) {
        return comida().test(item);
    }

    @Override
    public InteractionResult mobInteract(Player p, InteractionHand mao) {
        ItemStack item = p.getItemInHand(mao);
        boolean servidor = !this.level().isClientSide;
        if (this.isVehicle()) return InteractionResult.PASS;
        if (isFood(item) && !p.isSecondaryUseActive()) {
            if (!this.isTamed()) {
                if (servidor) domar(p, item);
                return InteractionResult.sidedSuccess(!servidor);
            }
            if (this.getHealth() < this.getMaxHealth()) {
                if (servidor) {
                    comer(p, item);
                    this.heal(CURA);
                }
                return InteractionResult.sidedSuccess(!servidor);
            }
            if (this.isBaby()) {
                if (servidor) comer(p, item);
                this.ageUp(getSpeedUpSecondsWhenFeeding(-this.getAge()), true);
                return InteractionResult.sidedSuccess(!servidor);
            }
            if (procria() && this.getAge() == 0 && this.canFallInLove()) {
                if (servidor) {
                    comer(p, item);
                    this.setInLove(p);
                }
                return InteractionResult.sidedSuccess(!servidor);
            }
        }
        if (this.isBaby()) return InteractionResult.PASS;
        if (!item.isEmpty()) {
            InteractionResult uso = item.interactLivingEntity(p, this, mao);      // sela, etiqueta
            if (uso.consumesAction()) return uso;
        }
        if (mao != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (!this.isTamed()) {
            if (servidor) p.displayClientMessage(Component.translatable("montaria." + PovosDoMundo.MOD_ID + ".selvagem." + id()), true);
            return InteractionResult.sidedSuccess(!servidor);
        }
        if (p.isSecondaryUseActive()) {
            if (temBagagem() && this.isSaddled()) abrirBagagem(p);
            else this.openCustomInventoryScreen(p);
            return InteractionResult.sidedSuccess(!servidor);
        }
        if (!this.isSaddled()) {
            if (servidor) p.displayClientMessage(Component.translatable("montaria." + PovosDoMundo.MOD_ID + ".sem_sela"), true);
            return InteractionResult.sidedSuccess(!servidor);
        }
        this.doPlayerRide(p);
        return InteractionResult.sidedSuccess(!servidor);
    }

    // ------------------------------------------------------------------ bagagem de quem comeu o Fruto do Colosso
    private static final int LUGARES = 27;
    @Nullable
    private SimpleContainer bagagem;

    public boolean temBagagem() {
        return bagagem != null || this.getPersistentData().getBoolean("povos_bagagem");
    }

    public void darBagagem() {
        this.getPersistentData().putBoolean("povos_bagagem", true);
        bagagem();
    }

    public SimpleContainer bagagem() {
        if (bagagem == null) {
            bagagem = new SimpleContainer(LUGARES) {
                @Override
                public boolean stillValid(Player p) {
                    return Montaria.this.isAlive() && p.distanceToSqr(Montaria.this) < 64.0D;
                }
            };
        }
        return bagagem;
    }

    private void abrirBagagem(Player p) {
        if (this.level().isClientSide) return;
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> ChestMenu.threeRows(id, inv, bagagem()), Component.translatable("mata." + PovosDoMundo.MOD_ID + ".bagagem", this.getDisplayName())));
    }

    @Override
    protected void dropEquipment() {
        super.dropEquipment();
        if (bagagem != null) Containers.dropContents(this.level(), this, bagagem);
    }

    private String id() {
        return BuiltInRegistries.ENTITY_TYPE.getKey(this.getType()).getPath();
    }

    private void domar(Player p, ItemStack item) {
        comer(p, item);
        if (this.random.nextInt(CHANCE_DE_DOMAR) == 0 && !ForgeEventFactory.onAnimalTame(this, p)) {
            this.navigation.stop();
            this.setTarget(null);
            aoDomar();
            this.tameWithName(p);      // ja avisa o cliente dos coracoes
        } else {
            this.level().broadcastEntityEvent(this, (byte) 6);
        }
    }

    protected void aoDomar() {
    }

    private void comer(Player p, ItemStack item) {
        this.usePlayerItem(p, InteractionHand.MAIN_HAND, item);
        this.playSound(SoundEvents.GENERIC_EAT, 0.8F, 0.8F + this.random.nextFloat() * 0.3F);
        this.gameEvent(GameEvent.EAT);
    }

    /** Domado, nunca ataca o dono. */
    @Override
    public boolean canAttack(LivingEntity alvo) {
        return !(this.isTamed() && alvo.getUUID().equals(this.getOwnerUUID())) && super.canAttack(alvo);
    }

    /** O modelo so mostra a sela de quem esta selado. */
    public boolean mostraSela() {
        return this.isSaddled();
    }

    // ------------------------------------------------------------------ montado
    @Override
    public double getPassengersRidingOffset() {
        return assento() * com.povosdomundo.alfa.Alfas.tamanho(this) - (this.getFirstPassenger() instanceof Player ? 0.24D : 0.0D);      // o jogador senta mais alto que os orcs
    }

    /** Altura do desenho inteiro, com pescoco, chifres e cauda, para caber na pagina do livro. */
    public float alturaNaTela() {
        return this.getBbHeight() * 1.2F;
    }

    @Override
    public int getJumpCooldown() {
        return recarga;
    }

    /** Chega ao servidor quando o jogador solta a tecla de pulo. */
    @Override
    public void handleStartJump(int forca) {
        if (recarga > 0) return;
        super.handleStartJump(forca);
        recarga = Math.max(0, descanso() - 5);      // folga para o atraso da rede
        if (!(this.level() instanceof ServerLevel mundo)) return;
        if (trombada() > 0.0F) {
            correndo = CORRIDA;
            atingidos.clear();
        }
        habilidade(mundo);
    }

    /** Roda em quem controla o movimento, que e o cliente do jogador. */
    @Override
    protected void executeRidersJump(float forca, Vec3 rumo) {
        super.executeRidersJump(forca, rumo);
        recarga = descanso();
    }

    private void atropelar(ServerLevel mundo) {
        correndo--;
        LivingEntity guia = this.getControllingPassenger();
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.getYRot());
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(0.5D, 0.2D, 0.5D).move(frente.scale(0.8D)))) {
            if (e == this || e == guia || !this.canAttack(e) || e.isAlliedTo(this) || e instanceof Montaria m && m.isTamed()) continue;
            if (guia instanceof Player p && e instanceof Player outro && !p.canHarmPlayer(outro) || !atingidos.add(e.getId())) continue;
            e.hurt(guia == null ? this.damageSources().mobAttack(this) : this.damageSources().mobAttack(guia), trombada());
            e.push(frente.x * 1.4D, 0.45D, frente.z * 1.4D);
            e.hurtMarked = true;
        }
        if (correndo % 2 == 0) mundo.sendParticles(this.isInWater() ? ParticleTypes.BUBBLE : ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1D, this.getZ(), 3, 0.4D, 0.0D, 0.4D, 0.0D);
    }

    /** Arrancada para onde o montador olha, rente ao chao. */
    protected final void arrancar(float forca, double impulso) {
        Vec3 frente = Vec3.directionFromRotation(0.0F, this.getYRot());
        this.setDeltaMovement(this.getDeltaMovement().add(frente.x * impulso * forca, 0.32D * forca, frente.z * impulso * forca));
        this.setIsJumping(true);
        this.hasImpulse = true;
        recarga = descanso();
    }

    /** Atravessa rios nadando na superficie em vez de afundar com o montador. */
    @Override
    protected void tickRidden(Player p, Vec3 rumo) {
        if (arrancaNaAgua() && this.isInWater() && this.playerJumpPendingScale > 0.0F && this.isControlledByLocalInstance()) {
            executeRidersJump(this.playerJumpPendingScale, rumo);      // o jogo so pula com os pes no chao
            this.playerJumpPendingScale = 0.0F;
        }
        super.tickRidden(p, rumo);
        if (nada() && this.isControlledByLocalInstance() && this.isInWater() && this.getFluidHeight(net.minecraft.tags.FluidTags.WATER) > this.getFluidJumpThreshold()) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.04D, 0.0D));
        }
    }

    protected boolean nada() {
        return true;
    }

    @Override
    public void tick() {
        super.tick();
        if (recarga > 0) recarga--;
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (correndo > 0 && this.level() instanceof ServerLevel mundo) atropelar(mundo);
        if (!this.level().isClientSide && this.getControllingPassenger() instanceof Player) this.setTarget(null);      // quem manda e o montador
    }

    // ------------------------------------------------------------------ nada de cavalo: nao pasta, nao empina
    @Override
    public boolean canEatGrass() {
        return false;
    }

    @Override
    protected boolean canPerformRearing() {
        return false;
    }

    @Override
    protected void playStepSound(BlockPos pos, BlockState bloco) {
        if (!bloco.liquid()) this.playSound(passo(), 0.3F, 0.9F);
    }

    protected abstract SoundEvent passo();

    @Override
    protected void playJumpSound() {
        this.playSound(passo(), 0.8F, 0.7F);
    }

    @Override
    public float getVoicePitch() {
        return super.getVoicePitch() * com.povosdomundo.alfa.Alfas.voz(this);
    }

    // ------------------------------------------------------------------ gravacao
    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Cor", this.entityData.get(COR));
        if (bagagem != null) {
            NonNullList<ItemStack> itens = NonNullList.withSize(LUGARES, ItemStack.EMPTY);
            for (int i = 0; i < LUGARES; i++) itens.set(i, bagagem.getItem(i));
            tag.put("Bagagem", ContainerHelper.saveAllItems(new CompoundTag(), itens));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("Bagagem")) {
            NonNullList<ItemStack> itens = NonNullList.withSize(LUGARES, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(tag.getCompound("Bagagem"), itens);
            for (int i = 0; i < LUGARES; i++) bagagem().setItem(i, itens.get(i));
        }
        cor(tag.contains("Cor") ? tag.getInt("Cor") : Math.floorMod(this.getUUID().hashCode(), cores()));      // quem nasceu antes das cores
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
        if (this.level().isClientSide) movimento.golpear(this.tickCount);
    }

    @Override
    public void handleEntityEvent(byte evento) {
        if (evento == EVENTO_ESPECIAL) movimento.especial(this.tickCount);
        else super.handleEntityEvent(evento);
    }
}
