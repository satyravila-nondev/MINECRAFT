package com.povosdomundo.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;

/** Lacre de um dos 5 portoes. O progresso e de cada jogador, entao o mesmo selo responde diferente a cada um. */
public class SeloPortaoBlock extends Block {

    public static final IntegerProperty NUMERO = IntegerProperty.create("numero", 1, 5);
    /** O bloco do meio, com o numero gravado. */
    public static final BooleanProperty MARCA = BooleanProperty.create("marca");

    public SeloPortaoBlock(Properties propriedades) {
        super(propriedades);
        registerDefaultState(stateDefinition.any().setValue(NUMERO, 1).setValue(MARCA, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(NUMERO, MARCA);
    }

    /** Aviso que o selo da a quem ja venceu esta quantidade de portoes. */
    public static Component aviso(int numero, int vencidos) {
        return Component.translatable("arena.povosdomundo." + (numero <= vencidos + 1 ? "adormecido" : "trancado"), numero);
    }

    @Override
    public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player jogador, InteractionHand mao, BlockHitResult alvo) {
        if (!mundo.isClientSide) {
            jogador.displayClientMessage(aviso(estado.getValue(NUMERO), Arena.vencidos(jogador)), true);
            mundo.playSound(null, pos, SoundEvents.RESPAWN_ANCHOR_AMBIENT, SoundSource.BLOCKS, 0.8F, 0.6F + 0.1F * estado.getValue(NUMERO));
        }
        return InteractionResult.sidedSuccess(mundo.isClientSide);
    }
}
