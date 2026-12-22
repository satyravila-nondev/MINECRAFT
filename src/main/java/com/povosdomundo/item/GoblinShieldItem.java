package com.povosdomundo.item;

import com.povosdomundo.forja.Melhoria;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

/** Escudo Goblin (tier 1). O reflexo de dano fica em event/CombatEvents. */
public class GoblinShieldItem extends ShieldItem {

    public GoblinShieldItem(Properties properties) {
        super(properties);
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        // Ignora o sufixo de cor de estandarte do escudo vanilla
        return this.getDescriptionId();
    }

    /** Melhorado na Forja dos Povos, aguenta mais golpes. */
    @Override
    public int getMaxDamage(ItemStack stack) {
        Melhoria.Nivel n = Melhoria.atual(stack);
        int base = super.getMaxDamage(stack);
        return n == null ? base : (int) Math.round(base * (1.0D + n.escudo()));
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return repair.is(Items.IRON_INGOT);
    }
}
