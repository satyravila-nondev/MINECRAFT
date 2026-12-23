package com.povosdomundo.fera;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;

/** Faca curta: fere pouco, mas tira a pele do bicho. Vale em qualquer das maos na hora do ultimo golpe. */
public class FacaItem extends SwordItem {

    public FacaItem() {
        super(Tiers.IRON, 1, -1.6F, new Item.Properties());
    }
}
