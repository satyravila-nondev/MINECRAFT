package com.povosdomundo.devorador;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.povosdomundo.ModTiers;
import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Maca de Dentes: continua com fome. Cada tantas mortes com ela, ganha 1 de dano, ate um limite. */
public class MacaDentesItem extends SwordItem {

    private static final String MORTES = "Mortes";

    public MacaDentesItem() {
        super(ModTiers.ORC, 8, -3.0F, new Item.Properties().rarity(Rarity.RARE));
    }

    public static int mortes(ItemStack item) {
        return item.hasTag() ? item.getTag().getInt(MORTES) : 0;
    }

    public static int bonus(ItemStack item) {
        return Math.min(DevoradorConfig.MACA_BONUS.get(), mortes(item) / DevoradorConfig.MACA_MORTES.get());
    }

    static void comeu(ServerPlayer p, ItemStack item) {
        int antes = bonus(item);
        item.getOrCreateTag().putInt(MORTES, mortes(item) + 1);
        if (bonus(item) == antes) return;
        p.level().playSound(null, p.blockPosition(), Sons.DEVORADOR_COME.get(), SoundSource.PLAYERS, 1.0F, 0.8F);
        p.displayClientMessage(Devoradores.texto("maca.cresceu", bonus(item)).withStyle(ChatFormatting.RED), true);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(EquipmentSlot casa, ItemStack item) {
        Multimap<Attribute, AttributeModifier> normal = super.getAttributeModifiers(casa, item);
        int mais = bonus(item);
        if (casa != EquipmentSlot.MAINHAND || mais == 0) return normal;
        var m = ImmutableMultimap.<Attribute, AttributeModifier>builder();
        normal.forEach((a, v) -> m.put(a, a == Attributes.ATTACK_DAMAGE && v.getId().equals(BASE_ATTACK_DAMAGE_UUID) ? new AttributeModifier(v.getId(), v.getName(), v.getAmount() + mais, v.getOperation()) : v));
        return m.build();
    }

    @Override
    public boolean isValidRepairItem(ItemStack item, ItemStack com) {
        return Ingredient.of(Devoradores.DENTE.get()).test(com);
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        super.appendHoverText(item, mundo, linhas, f);
        int maximo = DevoradorConfig.MACA_BONUS.get(), passo = DevoradorConfig.MACA_MORTES.get();
        linhas.add((bonus(item) >= maximo ? Devoradores.texto("maca.cheia", maximo) : Devoradores.texto("maca.conta", bonus(item), mortes(item) % passo, passo)).withStyle(ChatFormatting.DARK_RED));
    }
}
