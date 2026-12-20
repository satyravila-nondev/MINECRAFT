package com.povosdomundo;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

/** Conta quantas racas diferentes o jogador esta usando (4 slots de armadura + escudo em qualquer mao). */
public final class SetBonus {

    public static int countRaces(Player player) {
        int count = 0;
        if (is(player, EquipmentSlot.FEET, ModItems.BOTAS_KOBOLD.get())) count++;
        if (is(player, EquipmentSlot.LEGS, ModItems.CALCAS_LIZARDFOLK.get())) count++;
        if (is(player, EquipmentSlot.CHEST, ModItems.PEITORAL_ANAO.get())) count++;
        if (is(player, EquipmentSlot.HEAD, ModItems.CAPACETE_ELFO.get())) count++;
        if (is(player, EquipmentSlot.OFFHAND, ModItems.ESCUDO_GOBLIN.get())
                || is(player, EquipmentSlot.MAINHAND, ModItems.ESCUDO_GOBLIN.get())) count++;
        return count;
    }

    public static boolean is(Player player, EquipmentSlot slot, Item item) {
        return player.getItemBySlot(slot).is(item);
    }

    private SetBonus() {}
}
