package com.povosdomundo.colecionador;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.AbstractGlassBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

/** Vidro da colecao: dura como a rocha-matriz. So o modo criativo o tira do lugar. */
public class VitrineBlock extends AbstractGlassBlock {

    public VitrineBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.NONE).strength(-1.0F, 3600000.0F).sound(SoundType.GLASS).noLootTable().noOcclusion()
                .pushReaction(PushReaction.BLOCK).isValidSpawn((s, m, p, t) -> false).isRedstoneConductor((s, m, p) -> false)
                .isSuffocating((s, m, p) -> false).isViewBlocking((s, m, p) -> false));
    }

    @Override
    public boolean canEntityDestroy(BlockState estado, BlockGetter mundo, BlockPos pos, Entity quem) {
        return false;
    }
}
