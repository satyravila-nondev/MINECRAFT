package com.povosdomundo.colecionador;

import com.povosdomundo.cartas.BancadaCartasMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.fluids.FluidType;

import javax.annotation.Nullable;

/** Funde e retira cartas, como a bancada fazia. Fica sempre atras do balcao: nada o fere, e quem o tira de la o ve voltar. */
public class Colecionador extends Mob {

    private static final String NBT_CASA = "Casa", NBT_FRENTE = "Frente";
    private static final double FOLGA = 1.5D, ALCANCE = 8.0D;

    /** Do balcao ate a porta, para qualquer lado que a casa esteja virada. */
    private static final double RAIO_DA_CASA = 12.0D;
    private static final int CONFERE = 100, ALTURA_DO_MANEQUIM = 3;

    @Nullable
    private BlockPos casa;
    /** Para onde fica o balcao. */
    private float frente;

    public Colecionador(EntityType<? extends Colecionador> tipo, Level mundo) {
        super(tipo, mundo);
        this.setPersistenceRequired();
        this.setNoGravity(true);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 40.0D).add(Attributes.KNOCKBACK_RESISTANCE, 1.0D).add(Attributes.MOVEMENT_SPEED, 0.0D);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 10.0F, 1.0F));
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide || !this.isAlive()) return;
        if (casa == null) {
            casa = this.blockPosition();
            frente = this.getYRot();
        }
        double x = casa.getX() + 0.5D, z = casa.getZ() + 0.5D;
        if (this.distanceToSqr(x, casa.getY(), z) > FOLGA * FOLGA) {
            this.setDeltaMovement(0.0D, 0.0D, 0.0D);
            this.teleportTo(x, casa.getY(), z);
        }
        if (this.tickCount % CONFERE == 20) guardar();
        // sem ninguem por perto, espera virado para o balcao
        if (!this.getLookControl().isLookingAtTarget()) {
            float r = frente * Mth.DEG_TO_RAD;
            this.getLookControl().setLookAt(this.getX() - Mth.sin(r) * 4.0D, this.getEyeY(), this.getZ() + Mth.cos(r) * 4.0D);
        }
    }

    /** Fecha em vitrine toda peca exposta. As casas da 0.52, com vidro comum, ficam protegidas assim que alguem chega perto. */
    public void guardar() {
        if (casa == null) return;
        var area = new AABB(casa).inflate(RAIO_DA_CASA, 4.0D, RAIO_DA_CASA);
        // so as pecas da casa sao fixas e invulneraveis: a moldura de um jogador nunca entra aqui
        for (ItemFrame m : this.level().getEntitiesOfClass(ItemFrame.class, area, m -> m.isInvulnerable() && m.saveWithoutId(new CompoundTag()).getBoolean("Fixed"))) fechar(m.getPos());
        for (ArmorStand m : this.level().getEntitiesOfClass(ArmorStand.class, area, m -> m.isInvulnerable() && m.saveWithoutId(new CompoundTag()).getInt("DisabledSlots") != 0)) {
            BlockPos pe = m.blockPosition();
            if (!m.isNoGravity()) {
                m.setNoGravity(true);
                m.setDeltaMovement(0.0D, 0.0D, 0.0D);
                m.moveTo(pe.getX() + 0.5D, pe.getY(), pe.getZ() + 0.5D, m.getYRot(), 0.0F);
            }
            for (int i = 0; i < ALTURA_DO_MANEQUIM; i++) fechar(pe.above(i));
        }
    }

    /** Troca o vidro comum, o pedestal antigo ou o buraco que ficou. O que um jogador construiu ali nao e tocado. */
    private void fechar(BlockPos p) {
        BlockState s = this.level().getBlockState(p);
        if (s.isAir() || s.is(Blocks.GLASS) || s.is(Blocks.POLISHED_DEEPSLATE_SLAB)) this.level().setBlockAndUpdate(p, Colecoes.VITRINE.get().defaultBlockState());
    }

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mao) {
        if (mao != InteractionHand.MAIN_HAND || !this.isAlive()) return InteractionResult.PASS;
        if (!this.level().isClientSide) {
            abrir(p);
            this.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 0.8F);
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** A tela de sempre. As cartas que sobrarem nela voltam ao jogador quando ela fecha. */
    public void abrir(Player p) {
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> new BancadaCartasMenu(id, inv, ContainerLevelAccess.create(this.level(), this.blockPosition()), this::atende),
                Colecoes.texto("tela")));
    }

    private boolean atende(Player p) {
        return this.isAlive() && p.level() == this.level() && p.distanceToSqr(this) <= ALCANCE * ALCANCE;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        if (casa == null) return;
        nbt.put(NBT_CASA, NbtUtils.writeBlockPos(casa));
        nbt.putFloat(NBT_FRENTE, frente);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        casa = nbt.contains(NBT_CASA, Tag.TAG_COMPOUND) ? NbtUtils.readBlockPos(nbt.getCompound(NBT_CASA)) : null;
        frente = nbt.getFloat(NBT_FRENTE);
        this.setNoGravity(true);
    }

    // ------------------------------------------------------------------ nada o fere nem o leva embora
    /** So o modo criativo, o /kill e o vazio. */
    @Override
    public boolean isInvulnerableTo(DamageSource fonte) {
        return super.isInvulnerableTo(fonte) || !fonte.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !fonte.isCreativePlayer();
    }

    @Override public boolean canBeSeenAsEnemy() { return false; }
    @Override public boolean canBeAffected(MobEffectInstance efeito) { return false; }
    @Override public boolean fireImmune() { return true; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean isPushedByFluid(FluidType tipo) { return false; }
    @Override protected void doPush(Entity e) {}
    @Override public boolean canBeLeashed(Player p) { return false; }
    @Override protected boolean canRide(Entity e) { return false; }
    @Override public boolean canChangeDimensions() { return false; }
    @Override public boolean removeWhenFarAway(double distancia) { return false; }
}
