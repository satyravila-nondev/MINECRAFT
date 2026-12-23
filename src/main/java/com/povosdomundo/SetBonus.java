package com.povosdomundo;

import com.povosdomundo.entity.Race;
import com.povosdomundo.item.RaceArmorItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.EnumSet;
import java.util.Set;

/** O que o jogador veste: pecas de povos diferentes (4 slots de armadura + escudo goblin) ou as quatro do mesmo povo. */
public final class SetBonus {

    /** Quantos povos diferentes ha no corpo. */
    public static int countRaces(Player player) {
        Set<Race> povos = EnumSet.noneOf(Race.class);
        for (ItemStack peca : player.getArmorSlots()) {
            if (peca.getItem() instanceof RaceArmorItem a) povos.add(a.povo());
        }
        if (is(player, EquipmentSlot.OFFHAND, ModItems.ESCUDO_GOBLIN.get())
                || is(player, EquipmentSlot.MAINHAND, ModItems.ESCUDO_GOBLIN.get())) povos.add(Race.GOBLIN);
        return povos.size();
    }

    /** Quantas pecas da armadura deste povo o jogador veste. */
    public static int pecas(Player player, Race povo) {
        int n = 0;
        for (ItemStack peca : player.getArmorSlots()) {
            if (peca.getItem() instanceof RaceArmorItem a && a.povo() == povo) n++;
        }
        return n;
    }

    public static boolean completo(Player player, Race povo) {
        return pecas(player, povo) == 4;
    }

    public static boolean is(Player player, EquipmentSlot slot, Item item) {
        return player.getItemBySlot(slot).is(item);
    }

    private SetBonus() {}
}
