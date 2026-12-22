package com.povosdomundo.item;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.boss.FlechaLunar;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;

/** Arco da Lua: a flecha comum vira Flecha Lunar, que doi mais de longe. As de pocao e as espectrais continuam sendo elas mesmas. */
public class ArcoLunarItem extends BowItem {

    private static final double DANO_EXTRA = 1.0D;

    public ArcoLunarItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public AbstractArrow customArrow(AbstractArrow flecha) {
        if (flecha instanceof Arrow comum && comum.getColor() == -1 && comum.getOwner() instanceof LivingEntity dono) flecha = new FlechaLunar(dono.level(), dono);
        flecha.setBaseDamage(flecha.getBaseDamage() + DANO_EXTRA);
        return flecha;
    }

    @Override
    public boolean isValidRepairItem(ItemStack arco, ItemStack material) {
        return material.is(ModItems.FRAGMENTO_LUNAR.get());
    }
}
