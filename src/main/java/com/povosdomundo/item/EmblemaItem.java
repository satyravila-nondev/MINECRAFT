package com.povosdomundo.item;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Emblema de um Campeao: prova a vitoria e nunca se gasta, nem nas receitas. */
public class EmblemaItem extends Item {

    public EmblemaItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public boolean hasCraftingRemainingItem(ItemStack item) {
        return true;
    }

    @Override
    public ItemStack getCraftingRemainingItem(ItemStack item) {
        return item.copyWithCount(1);
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        linhas.add(Component.translatable("tooltip.povosdomundo.emblema_volta").withStyle(ChatFormatting.GOLD));
    }
}
