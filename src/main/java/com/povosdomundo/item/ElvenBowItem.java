package com.povosdomundo.item;

import com.povosdomundo.Config;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Arco elfico (tier 5): flechas atravessam inimigos e dao um pouco mais de dano. */
public class ElvenBowItem extends BowItem {

    public ElvenBowItem(Properties properties) {
        super(properties);
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow arrow) {
        int pierce = Config.BOW_PIERCE_LEVEL.get();
        if (pierce > 0) {
            arrow.setPierceLevel((byte) pierce);
        }
        arrow.setBaseDamage(arrow.getBaseDamage() + 0.5D);
        return arrow;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.EMERALD);
    }
}
