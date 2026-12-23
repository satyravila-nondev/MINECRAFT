package com.povosdomundo.contrato;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** O cartaz arrancado do quadro: traz a charada e, usado, diz em que pe esta a cacada. */
public class CartazItem extends Item {

    private static final String QUEM = "Contrato";

    public CartazItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static ItemStack de(Contrato c) {
        ItemStack item = new ItemStack(Contratos.CARTAZ.get());
        item.getOrCreateTag().putString(QUEM, c.id);
        return item;
    }

    @Nullable
    public static Contrato contrato(ItemStack item) {
        return item.getItem() instanceof CartazItem && item.hasTag() ? Contrato.de(item.getTag().getString(QUEM)) : null;
    }

    @Override
    public Component getName(ItemStack item) {
        Contrato c = contrato(item);
        return c == null ? super.getName(item) : Contratos.texto("cartaz", c.nome());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player p, InteractionHand mao) {
        Contrato c = contrato(p.getItemInHand(mao));
        if (c == null) return InteractionResultHolder.pass(p.getItemInHand(mao));
        if (p instanceof ServerPlayer s) s.displayClientMessage(Contratos.situacao(s, c), false);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(mao), mundo.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        Contrato c = contrato(item);
        if (c == null) return;
        for (int i = 1; i <= 4; i++) linhas.add(Contratos.texto(c.id + ".verso." + i).withStyle(ChatFormatting.ITALIC, ChatFormatting.GOLD));
        linhas.add(Contratos.texto("cartaz.livro").withStyle(ChatFormatting.DARK_GREEN));
    }
}
