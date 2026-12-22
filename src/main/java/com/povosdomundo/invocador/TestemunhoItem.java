package com.povosdomundo.invocador;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** O que o Lich conta ao ser vencido. Botao direito: abre a pagina dele no livro. No altar, chama o Invocador. */
public class TestemunhoItem extends Item {

    public TestemunhoItem() {
        super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        if (mundo.isClientSide) DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.guia.cliente.GuiaScreen.abrirEm("testemunho"));
        return InteractionResultHolder.sidedSuccess(jogador.getItemInHand(mao), mundo.isClientSide);
    }
}
