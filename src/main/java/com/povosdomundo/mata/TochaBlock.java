package com.povosdomundo.mata;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

/** Tocha com fogo de Boitata: queima ate debaixo da agua. */
public class TochaBlock extends Block implements SimpleWaterloggedBlock {

    /** Para onde a tocha se afasta do bloco que a segura: cima no chao, um lado na parede. */
    public static final DirectionProperty FACE = DirectionProperty.create("face", d -> d != Direction.DOWN);
    public static final BooleanProperty AGUA = BlockStateProperties.WATERLOGGED;
    private static final VoxelShape EM_PE = Block.box(6, 0, 6, 10, 13, 10), NORTE = Block.box(5.5D, 3, 9, 10.5D, 16, 16), SUL = Block.box(5.5D, 3, 0, 10.5D, 16, 7),
            OESTE = Block.box(9, 3, 5.5D, 16, 16, 10.5D), LESTE = Block.box(0, 3, 5.5D, 7, 16, 10.5D);

    public TochaBlock() {
        super(BlockBehaviour.Properties.of().noCollission().instabreak().lightLevel(e -> 15).sound(SoundType.BONE_BLOCK).pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(FACE, Direction.UP).setValue(AGUA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACE, AGUA);
    }

    @Override
    public VoxelShape getShape(BlockState e, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return switch (e.getValue(FACE)) {
            case NORTH -> NORTE;
            case SOUTH -> SUL;
            case WEST -> OESTE;
            case EAST -> LESTE;
            default -> EM_PE;
        };
    }

    @Override
    public boolean canSurvive(BlockState e, LevelReader mundo, BlockPos pos) {
        Direction face = e.getValue(FACE);
        BlockPos apoio = pos.relative(face.getOpposite());
        return face == Direction.UP ? canSupportCenter(mundo, apoio, face) : mundo.getBlockState(apoio).isFaceSturdy(mundo, apoio, face);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        BlockState e = defaultBlockState().setValue(AGUA, c.getLevel().getFluidState(c.getClickedPos()).getType() == Fluids.WATER);
        Direction clicada = c.getClickedFace();
        if (clicada != Direction.DOWN && e.setValue(FACE, clicada).canSurvive(c.getLevel(), c.getClickedPos())) return e.setValue(FACE, clicada);
        for (Direction d : c.getNearestLookingDirections()) {
            Direction face = d.getOpposite();
            if (face != Direction.DOWN && e.setValue(FACE, face).canSurvive(c.getLevel(), c.getClickedPos())) return e.setValue(FACE, face);
        }
        return null;
    }

    @Override
    public BlockState updateShape(BlockState e, Direction lado, BlockState vizinho, LevelAccessor mundo, BlockPos pos, BlockPos outro) {
        if (e.getValue(AGUA)) mundo.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(mundo));
        if (lado == e.getValue(FACE).getOpposite() && !e.canSurvive(mundo, pos)) return (e.getValue(AGUA) ? Blocks.WATER : Blocks.AIR).defaultBlockState();
        return super.updateShape(e, lado, vizinho, mundo, pos, outro);
    }

    @Override
    public FluidState getFluidState(BlockState e) {
        return e.getValue(AGUA) ? Fluids.WATER.getSource(false) : super.getFluidState(e);
    }

    @Override
    public void animateTick(BlockState e, Level mundo, BlockPos pos, RandomSource sorte) {
        Direction f = e.getValue(FACE);
        double x = pos.getX() + 0.5D - f.getStepX() * 0.12D, y = pos.getY() + (f == Direction.UP ? 0.92D : 1.02D), z = pos.getZ() + 0.5D - f.getStepZ() * 0.12D;
        if (e.getValue(AGUA)) {
            mundo.addParticle(ParticleTypes.BUBBLE_COLUMN_UP, x, y, z, 0.0D, 0.04D, 0.0D);
        } else {
            mundo.addParticle(ParticleTypes.FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
            if (sorte.nextInt(3) == 0) mundo.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.01D, 0.0D);
        }
    }
}
