package com.povosdomundo.item;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.povosdomundo.Config;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraftforge.common.ForgeMod;

import java.util.UUID;

/** Lanca Lizardfolk (tier 3): alcance maior. O veneno fica em event/CombatEvents. */
public class LizardSpearItem extends SwordItem {

    private static final UUID REACH_UUID = UUID.fromString("6c1f5e1a-3b7d-4d8e-9a51-2f0c7e4b9a13");

    public LizardSpearItem(Tier tier, int attackDamage, float attackSpeed, Properties properties) {
        super(tier, attackDamage, attackSpeed, properties);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot slot, ItemStack stack) {
        Multimap<Attribute, AttributeModifier> base = super.getAttributeModifiers(slot, stack);
        if (slot != EquipmentSlot.MAINHAND) {
            return base;
        }
        ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
        builder.putAll(base);
        builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(REACH_UUID, "Lanca alcance",
                reach(), AttributeModifier.Operation.ADDITION));
        return builder.build();
    }

    private static double reach() {
        try {
            return Config.SPEAR_EXTRA_REACH.get();
        } catch (IllegalStateException configNotLoaded) {
            return 1.0D; // valor padrao enquanto a config ainda nao carregou
        }
    }
}
