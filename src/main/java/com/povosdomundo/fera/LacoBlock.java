package com.povosdomundo.fera;

import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** Armadilha de Laco: com isca, chama os bichos em volta; segura vivo quem esta fraco ou e pequeno. Quem esta forte arrebenta a corda. */
public class LacoBlock extends BaseEntityBlock {

    public static final BooleanProperty ARMADO = BooleanProperty.create("armado");
    private static final VoxelShape FORMA = Block.box(1, 0, 1, 15, 4, 15);

    public LacoBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(0.5F).sound(SoundType.WOOL).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(ARMADO, true));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(ARMADO);
    }

    @Override
    public VoxelShape getShape(BlockState e, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    public RenderShape getRenderShape(BlockState e) {
        return RenderShape.MODEL;
    }

    @Override
    public boolean canSurvive(BlockState e, LevelReader mundo, BlockPos pos) {
        return canSupportRigidBlock(mundo, pos.below());
    }

    @Override
    public BlockState updateShape(BlockState e, Direction lado, BlockState vizinho, LevelAccessor mundo, BlockPos pos, BlockPos outro) {
        return lado == Direction.DOWN && !e.canSurvive(mundo, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(e, lado, vizinho, mundo, pos, outro);
    }

    /** Vazio na mao: arma de novo ou tira a isca. Comida na mao: poe de isca. */
    @Override
    public InteractionResult use(BlockState e, Level mundo, BlockPos pos, Player p, InteractionHand mao, BlockHitResult hit) {
        if (!(mundo.getBlockEntity(pos) instanceof Laco l)) return InteractionResult.PASS;
        ItemStack item = p.getItemInHand(mao);
        if (!e.getValue(ARMADO)) {
            if (!mundo.isClientSide) {
                mundo.setBlock(pos, e.setValue(ARMADO, true), 3);
                mundo.playSound(null, pos, SoundEvents.CROSSBOW_LOADING_END, SoundSource.BLOCKS, 0.8F, 0.8F);
            }
            return InteractionResult.sidedSuccess(mundo.isClientSide);
        }
        if (!l.isca.isEmpty()) {
            if (!item.isEmpty()) return InteractionResult.PASS;
            if (!mundo.isClientSide) p.getInventory().placeItemBackInInventory(l.trocar(ItemStack.EMPTY));
            return InteractionResult.sidedSuccess(mundo.isClientSide);
        }
        if (item.isEmpty() || !(item.isEdible() || item.is(net.minecraft.world.item.Items.WHEAT) || item.is(net.minecraft.tags.ItemTags.create(new net.minecraft.resources.ResourceLocation("forge", "seeds"))))) return InteractionResult.PASS;
        if (!mundo.isClientSide) {
            l.trocar(item.copyWithCount(1));
            if (!p.getAbilities().instabuild) item.shrink(1);
            mundo.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 0.8F, 1.0F);
        }
        return InteractionResult.sidedSuccess(mundo.isClientSide);
    }

    @Override
    public void onRemove(BlockState e, Level mundo, BlockPos pos, BlockState novo, boolean movido) {
        if (!e.is(novo.getBlock()) && mundo.getBlockEntity(pos) instanceof Laco l && !l.isca.isEmpty()) Containers.dropItemStack(mundo, pos.getX(), pos.getY(), pos.getZ(), l.isca);
        super.onRemove(e, mundo, pos, novo, movido);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState e) {
        return new Laco(pos, e);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level mundo, BlockState e, BlockEntityType<T> tipo) {
        return mundo.isClientSide ? null : createTickerHelper(tipo, Feras.TIPO_LACO.get(), (m, p, b, l) -> l.vigiar((ServerLevel) m));
    }

    // ------------------------------------------------------------------
    public static final class Laco extends BlockEntity {
        private ItemStack isca = ItemStack.EMPTY;
        private int relogio = 0;

        public Laco(BlockPos pos, BlockState e) {
            super(Feras.TIPO_LACO.get(), pos, e);
        }

        public ItemStack isca() {
            return isca;
        }

        public ItemStack trocar(ItemStack nova) {
            ItemStack antes = isca;
            isca = nova;
            setChanged();
            if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
            return antes;
        }

        /** O que cada bicho gosta de comer; fera do mod gosta de carne. */
        public static boolean gosta(Mob m, ItemStack isca) {
            if (isca.isEmpty()) return false;
            if (m instanceof Animal a && a.isFood(isca)) return true;
            var comida = isca.getFoodProperties(m);
            return !(m instanceof Animal) && comida != null && comida.isMeat();
        }

        private void vigiar(ServerLevel mundo) {
            if (++relogio % 5 != 0 || !getBlockState().getValue(ARMADO)) return;
            for (Mob m : mundo.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(0.15D, 0.2D, 0.15D), Feras::prende)) {
                pisou(mundo, m);
                return;
            }
            if (relogio % 10 != 0 || isca.isEmpty()) return;
            for (Player p : mundo.players()) if (!p.isSpectator() && p.distanceToSqr(worldPosition.getCenter()) < (p.isCrouching() ? 16.0D : 64.0D)) return;      // com gente por perto ninguem chega
            int r = FerasConfig.LACO_RAIO.get();
            for (Mob m : mundo.getEntitiesOfClass(Mob.class, new AABB(worldPosition).inflate(r, 5.0D, r), m -> Feras.prende(m) && gosta(m, isca) && m.getTarget() == null)) {
                m.getNavigation().moveTo(m.getNavigation().createPath(worldPosition, 0), 1.0D);      // ate pisar em cima, e nao ate o bloco vizinho
            }
        }

        /** Fecha o laco. */
        public void pisou(ServerLevel mundo, Mob m) {
            boolean segura = m.getMaxHealth() <= 12.0F || m.getHealth() <= m.getMaxHealth() * FerasConfig.LACO_VIDA.get();
            mundo.setBlock(worldPosition, getBlockState().setValue(ARMADO, false), 3);
            mundo.playSound(null, worldPosition, Sons.LACO_FECHA.get(), SoundSource.BLOCKS, 1.3F, segura ? 1.0F : 0.7F);
            if (!isca.isEmpty()) trocar(ItemStack.EMPTY);
            Player perto = mundo.getNearestPlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 48.0D, false);
            if (perto != null) perto.displayClientMessage(Feras.texto(segura ? "laco.pegou" : "laco.fugiu", m.getType().getDescription()).withStyle(segura ? ChatFormatting.GREEN : ChatFormatting.GOLD), true);
            if (!segura) {
                m.setDeltaMovement(m.getDeltaMovement().add(0.0D, 0.35D, 0.0D));
                return;
            }
            ItemEntity i = new ItemEntity(mundo, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.4D, worldPosition.getZ() + 0.5D, FeraPresaItem.prender(m));
            i.setUnlimitedLifetime();
            m.discard();
            mundo.addFreshEntity(i);
        }

        @Override
        protected void saveAdditional(CompoundTag tag) {
            super.saveAdditional(tag);
            if (!isca.isEmpty()) tag.put("Isca", isca.save(new CompoundTag()));
        }

        @Override
        public void load(CompoundTag tag) {
            super.load(tag);
            isca = ItemStack.of(tag.getCompound("Isca"));
        }

        @Override
        public CompoundTag getUpdateTag() {
            return saveWithoutMetadata();
        }

        @Override
        public Packet<ClientGamePacketListener> getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }
}
