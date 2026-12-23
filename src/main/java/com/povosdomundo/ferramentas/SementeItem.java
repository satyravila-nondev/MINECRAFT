package com.povosdomundo.ferramentas;

import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Semente Trepadeira: numa parede sobe como escada; no chao, na beira de um buraco, cresce para a frente como ponte. */
public class SementeItem extends Item {

    public SementeItem() {
        super(new Properties());
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level mundo = c.getLevel();
        Direction lado = c.getClickedFace();
        Player quem = c.getPlayer();
        if (lado == Direction.DOWN) return InteractionResult.PASS;
        boolean ponte = lado == Direction.UP;
        Direction rumo = ponte ? c.getHorizontalDirection() : lado.getOpposite();
        BlockPos inicio = c.getClickedPos().relative(ponte ? rumo : lado);
        BlockState muda = Ferramentas.TREPADEIRA.get().defaultBlockState().setValue(TrepadeiraBlock.RUMO, rumo).setValue(TrepadeiraBlock.PONTE, ponte)
                .setValue(TrepadeiraBlock.RESTA, FerramentasConfig.TREPADEIRA_TAMANHO.get() - 1);
        if (!TrepadeiraBlock.cabe(mundo, inicio, muda) || quem != null && !mundo.mayInteract(quem, inicio)) {
            if (quem != null && !mundo.isClientSide) quem.displayClientMessage(Ferramentas.texto(ponte ? "semente.sem_buraco" : "semente.sem_parede").withStyle(ChatFormatting.RED), true);
            return InteractionResult.FAIL;
        }
        if (!mundo.isClientSide) {
            mundo.setBlock(inicio, muda, 3);
            mundo.playSound(null, inicio, Sons.CRESCE.get(), SoundSource.BLOCKS, 1.2F, 1.0F);
            if (quem == null || !quem.getAbilities().instabuild) c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(mundo.isClientSide);
    }
}
