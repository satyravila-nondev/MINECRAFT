package com.povosdomundo.cozinha;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Mesa posta: oito porcoes, para quem estiver junto. Cada uma mata a fome e deixa mais forte e mais duro de derrubar. */
public class BanqueteBlock extends Block {

    public static final IntegerProperty PORCOES = IntegerProperty.create("porcoes", 1, 8);
    private static final VoxelShape FORMA = Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D);

    public BanqueteBlock() {
        super(BlockBehaviour.Properties.copy(Blocks.OAK_PLANKS).strength(0.6F).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> s.getValue(PORCOES) > 6 ? 7 : 0));
        this.registerDefaultState(this.stateDefinition.any().setValue(PORCOES, 8));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(PORCOES);
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState s, Level mundo, BlockPos pos, Player p, InteractionHand mao, BlockHitResult onde) {
        if (mundo.isClientSide) return InteractionResult.SUCCESS;
        if (!p.canEat(false) && p.hasEffect(MobEffects.ABSORPTION)) {      // satisfeito e ja com o bonus: nao gasta porcao a toa
            p.displayClientMessage(Cozinha.texto("cheio").withStyle(ChatFormatting.GRAY), true);
            return InteractionResult.CONSUME;
        }
        p.getFoodData().eat(10, 0.9F);
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 3600, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 3600, 0));
        mundo.playSound(null, pos, SoundEvents.PLAYER_BURP, SoundSource.PLAYERS, 0.6F, 0.9F + mundo.random.nextFloat() * 0.2F);
        ((ServerLevel) mundo).sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Cozinha.AUROQUE_ASSADA.get())), pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, 10, 0.2D, 0.1D, 0.2D, 0.05D);
        int tem = s.getValue(PORCOES);
        if (tem > 1) mundo.setBlock(pos, s.setValue(PORCOES, tem - 1), 3);
        else mundo.removeBlock(pos, false);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean canSurvive(BlockState s, LevelReader mundo, BlockPos pos) {
        return mundo.getBlockState(pos.below()).isSolid();
    }

    @Override
    public BlockState updateShape(BlockState s, Direction lado, BlockState vizinho, LevelAccessor mundo, BlockPos pos, BlockPos outro) {
        return lado == Direction.DOWN && !canSurvive(s, mundo, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(s, lado, vizinho, mundo, pos, outro);
    }

    @Override
    public boolean hasAnalogOutputSignal(BlockState s) {
        return true;
    }

    @Override
    public int getAnalogOutputSignal(BlockState s, Level mundo, BlockPos pos) {
        return s.getValue(PORCOES) * 2 - 1;
    }
}
