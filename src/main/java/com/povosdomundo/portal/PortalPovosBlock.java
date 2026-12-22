package com.povosdomundo.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Folha do portal. Leva jogadores para a arena e, dentro dela, de volta. Apaga quando a moldura e quebrada. */
public class PortalPovosBlock extends Block {

    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape NO_X = Block.box(0.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    private static final VoxelShape NO_Z = Block.box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 16.0D);

    public PortalPovosBlock(Properties propriedades) {
        super(propriedades);
        registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.X));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(AXIS);
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext contexto) {
        return estado.getValue(AXIS) == Direction.Axis.Z ? NO_Z : NO_X;
    }

    @Override
    public BlockState updateShape(BlockState estado, Direction para, BlockState vizinho, LevelAccessor mundo, BlockPos pos, BlockPos posVizinho) {
        boolean noPlano = para.getAxis() == Direction.Axis.Y || para.getAxis() == estado.getValue(AXIS);
        return noPlano && !vizinho.is(this) && !Moldura.faz(vizinho) ? Blocks.AIR.defaultBlockState() : estado;
    }

    @Override
    public void entityInside(BlockState estado, Level mundo, BlockPos pos, Entity quem) {
        if (!(quem instanceof ServerPlayer jogador) || jogador.isPassenger() || jogador.isVehicle() || jogador.isSpectator()) return;
        if (jogador.isOnPortalCooldown()) {
            jogador.setPortalCooldown();         // so atravessa de novo depois de sair de dentro
            return;
        }
        Arena.atravessar(jogador);
    }

    @Override
    public BlockState rotate(BlockState estado, Rotation giro) {
        if (giro != Rotation.CLOCKWISE_90 && giro != Rotation.COUNTERCLOCKWISE_90) return estado;
        return estado.setValue(AXIS, estado.getValue(AXIS) == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter mundo, BlockPos pos, BlockState estado) {
        return ItemStack.EMPTY;
    }

    @Override
    public void animateTick(BlockState estado, Level mundo, BlockPos pos, RandomSource random) {
        if (random.nextInt(120) == 0) {
            mundo.playLocalSound(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundEvents.PORTAL_AMBIENT, SoundSource.BLOCKS,
                    0.4F, random.nextFloat() * 0.3F + 1.1F, false);
        }
        boolean noX = estado.getValue(AXIS) == Direction.Axis.X;
        for (int i = 0; i < 2; i++) {
            double fora = (random.nextBoolean() ? 1 : -1) * (0.3D + random.nextDouble() * 0.4D), aoLongo = random.nextDouble();
            mundo.addParticle(ParticleTypes.PORTAL, pos.getX() + (noX ? aoLongo : 0.5D + fora), pos.getY() + random.nextDouble() - 0.5D,
                    pos.getZ() + (noX ? 0.5D + fora : aoLongo), 0.0D, random.nextDouble() * 0.4D, 0.0D);
        }
    }
}
