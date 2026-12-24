package com.povosdomundo.cartas;

import com.povosdomundo.colecionador.Colecoes;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Bancada de Cartas: hoje so enfeita e ensina o caminho. Quem funde e retira cartas e o Colecionador. */
public class BancadaCartasBlock extends Block {

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 11, 0, 16, 14, 16), Block.box(1, 0, 1, 15, 11, 15));
    private static final int ESPERA = 60;

    public BancadaCartasBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        // procurar a casa pesa: um pedido de cada vez
        if (level instanceof ServerLevel mundo && !player.getCooldowns().isOnCooldown(this.asItem())) {
            player.getCooldowns().addCooldown(this.asItem(), ESPERA);
            BlockPos casa = Colecoes.procurar(mundo, pos);
            boolean longe = casa != null && !Colecoes.chegou(pos, casa);
            player.displayClientMessage((longe ? Colecoes.caminho("bancada", pos, casa) : Colecoes.texto("bancada.nada")).withStyle(ChatFormatting.LIGHT_PURPLE), false);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
