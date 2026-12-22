package com.povosdomundo;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/**
 * Materiais das armas. O dano final de cada arma e definido em ModItems.
 * level: 2 = minera como ferro, 3 = minera como diamante.
 */
public enum ModTiers implements Tier {
    GOBLIN(2, 400, 6.0F, 0.0F, 14, () -> Ingredient.of(Items.IRON_INGOT)),
    KOBOLD(2, 600, 7.0F, 0.0F, 12, () -> Ingredient.of(Items.AMETHYST_SHARD)),
    LIZARDFOLK(2, 750, 6.5F, 0.0F, 14, () -> Ingredient.of(Items.SLIME_BALL)),
    ANAO(3, 1100, 8.0F, 0.0F, 10, () -> Ingredient.of(Items.GOLD_INGOT)),
    ELFO(3, 1300, 8.0F, 0.0F, 18, () -> Ingredient.of(Items.EMERALD)),
    ORC(3, 1450, 8.5F, 0.0F, 12, () -> Ingredient.of(Items.IRON_BLOCK)),
    MORTO(3, 1550, 8.5F, 0.0F, 15, () -> Ingredient.of(Items.BONE_BLOCK)),
    EXILADO(3, 1700, 9.0F, 0.0F, 20, () -> Ingredient.of(Items.AMETHYST_BLOCK)),
    BOSS(3, 2200, 9.5F, 0.0F, 20, () -> Ingredient.of(ModItems.ELO_MALDITO.get(), ModItems.LASCA_RUBRA.get(), ModItems.FRAGMENTO_LUNAR.get(), ModItems.GARRA_ANCESTRAL.get(), ModItems.CORACAO_GELIDO.get(), ModItems.ORBE_WEX.get()));

    private final int level;
    private final int uses;
    private final float speed;
    private final float damage;
    private final int enchantability;
    private final Supplier<Ingredient> repair;

    ModTiers(int level, int uses, float speed, float damage, int enchantability, Supplier<Ingredient> repair) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.damage = damage;
        this.enchantability = enchantability;
        this.repair = repair;
    }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return damage; }
    @Override public int getLevel() { return level; }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
}
