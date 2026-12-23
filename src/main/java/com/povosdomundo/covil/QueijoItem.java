package com.povosdomundo.covil;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Queijo do Guardiao: uma mordida rapida devolve a vida inteira. */
public class QueijoItem extends Item {

    public QueijoItem() {
        super(new Properties().stacksTo(16).rarity(Rarity.RARE).food(new FoodProperties.Builder().nutrition(20).saturationMod(1.0F).alwaysEat().build()));
    }

    @Override
    public int getUseDuration(ItemStack item) {
        return 10;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level mundo, LivingEntity quem) {
        if (!mundo.isClientSide) quem.setHealth(quem.getMaxHealth());
        return super.finishUsingItem(item, mundo, quem);
    }
}
