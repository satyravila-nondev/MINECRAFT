package com.povosdomundo;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/**
 * Materiais de armadura. Cada raca so fornece UMA peca, mas o material
 * define valores para todos os slots por exigencia da interface.
 *
 * Curva (teto ~diamante, ver documento de design):
 *  Botas Kobold 2 | Calcas Lizardfolk 5 | Peitoral Anao 7 (+1 toughness) | Capacete Elfo 3 (+2 toughness)
 *  Total 17 de armadura (diamante = 20).
 */
public enum ModArmorMaterials implements ArmorMaterial {
    // nome, multiplicador de durabilidade, defesa [botas, calcas, peitoral, capacete], encant., som, toughness, knockback, reparo
    KOBOLD("kobold", 18, new int[]{2, 4, 5, 2}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            () -> Ingredient.of(Items.AMETHYST_SHARD)),
    LIZARDFOLK("lizardfolk", 22, new int[]{2, 5, 6, 2}, 14, SoundEvents.ARMOR_EQUIP_TURTLE, 0.0F, 0.0F,
            () -> Ingredient.of(Items.SLIME_BALL)),
    ANAO("anao", 28, new int[]{3, 6, 7, 3}, 10, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.05F,
            () -> Ingredient.of(Items.GOLD_INGOT)),
    ELFO("elfo", 33, new int[]{3, 6, 7, 3}, 18, SoundEvents.ARMOR_EQUIP_CHAIN, 2.0F, 0.0F,
            () -> Ingredient.of(Items.EMERALD));

    private static final int[] BASE_DURABILITY = {13, 15, 16, 11}; // botas, calcas, peitoral, capacete

    private final String name;
    private final int durabilityMultiplier;
    private final int[] defense;
    private final int enchantability;
    private final SoundEvent sound;
    private final float toughness;
    private final float knockbackResistance;
    private final Supplier<Ingredient> repair;

    ModArmorMaterials(String name, int durabilityMultiplier, int[] defense, int enchantability, SoundEvent sound,
                      float toughness, float knockbackResistance, Supplier<Ingredient> repair) {
        this.name = name;
        this.durabilityMultiplier = durabilityMultiplier;
        this.defense = defense;
        this.enchantability = enchantability;
        this.sound = sound;
        this.toughness = toughness;
        this.knockbackResistance = knockbackResistance;
        this.repair = repair;
    }

    private static int index(ArmorItem.Type type) {
        return switch (type) {
            case BOOTS -> 0;
            case LEGGINGS -> 1;
            case CHESTPLATE -> 2;
            case HELMET -> 3;
        };
    }

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE_DURABILITY[index(type)] * durabilityMultiplier; }
    @Override public int getDefenseForType(ArmorItem.Type type) { return defense[index(type)]; }
    @Override public int getEnchantmentValue() { return enchantability; }
    @Override public SoundEvent getEquipSound() { return sound; }
    @Override public Ingredient getRepairIngredient() { return repair.get(); }
    @Override public String getName() { return PovosDoMundo.MOD_ID + ":" + name; }
    @Override public float getToughness() { return toughness; }
    @Override public float getKnockbackResistance() { return knockbackResistance; }
}
