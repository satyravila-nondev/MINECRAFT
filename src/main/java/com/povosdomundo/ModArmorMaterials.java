package com.povosdomundo;

import com.povosdomundo.entity.Race;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

/**
 * Materiais de armadura, um por povo (mesmo nome do {@link Race}), na ordem da jornada.
 * Armadura das quatro pecas: goblin 12, kobold 13, lizardfolk 15 (ferro = 15), anao e elfo 19, orc, morto e exilado 20 (diamante = 20).
 * O conserto aceita o material do povo ou um item do jogo.
 */
public enum ModArmorMaterials implements ArmorMaterial {
    // nome, multiplicador de durabilidade, defesa [botas, calcas, peitoral, capacete], encant., som, toughness, knockback, reparo
    GOBLIN("goblin", 14, new int[]{1, 4, 5, 2}, 11, SoundEvents.ARMOR_EQUIP_CHAIN, 0.0F, 0.0F,
            () -> conserto(Race.GOBLIN, Items.IRON_INGOT)),
    KOBOLD("kobold", 18, new int[]{2, 4, 5, 2}, 12, SoundEvents.ARMOR_EQUIP_IRON, 0.0F, 0.0F,
            () -> conserto(Race.KOBOLD, Items.AMETHYST_SHARD)),
    LIZARDFOLK("lizardfolk", 22, new int[]{2, 5, 6, 2}, 14, SoundEvents.ARMOR_EQUIP_TURTLE, 0.0F, 0.0F,
            () -> conserto(Race.LIZARDFOLK, Items.SLIME_BALL)),
    ANAO("anao", 28, new int[]{3, 6, 7, 3}, 10, SoundEvents.ARMOR_EQUIP_IRON, 1.0F, 0.05F,
            () -> conserto(Race.ANAO, Items.GOLD_INGOT)),
    ELFO("elfo", 33, new int[]{3, 6, 7, 3}, 18, SoundEvents.ARMOR_EQUIP_CHAIN, 2.0F, 0.0F,
            () -> conserto(Race.ELFO, Items.EMERALD)),
    ORC("orc", 35, new int[]{3, 6, 8, 3}, 9, SoundEvents.ARMOR_EQUIP_NETHERITE, 2.0F, 0.05F,
            () -> conserto(Race.ORC, Items.IRON_INGOT)),
    MORTO("morto", 36, new int[]{3, 6, 8, 3}, 16, SoundEvents.ARMOR_EQUIP_CHAIN, 2.5F, 0.0F,
            () -> conserto(Race.MORTO, Items.BONE_BLOCK)),
    EXILADO("exilado", 38, new int[]{3, 6, 8, 3}, 20, SoundEvents.ARMOR_EQUIP_NETHERITE, 3.0F, 0.05F,
            () -> conserto(Race.EXILADO, Items.AMETHYST_BLOCK));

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

    private static Ingredient conserto(Race povo, Item doJogo) {
        return Ingredient.of(ModItems.MATERIAIS.get(povo).get(), doJogo);
    }

    public static ModArmorMaterials de(Race povo) {
        return valueOf(povo.name());
    }

    public Race povo() {
        return Race.valueOf(this.name());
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
