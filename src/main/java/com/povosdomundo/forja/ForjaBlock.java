package com.povosdomundo.forja;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Forja dos Povos: melhora armas e pecas do mod com minerios. */
public class ForjaBlock extends Block {

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 2, 16), Block.box(0.4, 2, 0.4, 15.6, 12.4, 15.6), Block.box(10.6, 12, 10.6, 15, 20, 15));

    public ForjaBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide) player.openMenu(state.getMenuProvider(level, pos));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return new SimpleMenuProvider((id, inv, player) -> new ForjaMenu(id, inv, ContainerLevelAccess.create(level, pos)), Component.translatable("block.povosdomundo.forja_povos"));
    }

    /** Brasas subindo de vez em quando. */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource sorte) {
        if (sorte.nextInt(5) == 0) level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.8D, pos.getY() + 1.3D, pos.getZ() + 0.8D, 0.0D, 0.03D, 0.0D);
        if (sorte.nextInt(3) != 0) return;
        double x = pos.getX() + 0.25D + sorte.nextDouble() * 0.5D, z = pos.getZ() + 0.25D + sorte.nextDouble() * 0.5D;
        level.addParticle(sorte.nextInt(4) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMALL_FLAME, x, pos.getY() + 0.86D, z, 0.0D, 0.02D, 0.0D);
    }
}
