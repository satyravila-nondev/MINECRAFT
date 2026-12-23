package com.povosdomundo.mata;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Na mao, principal ou esquerda, deixa ver no escuro. O Boitata reconhece a propria luz e nao se ofende. */
public class LanternaItem extends Item {

    public LanternaItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON).fireResistant());
    }

    @Override
    public void inventoryTick(ItemStack item, Level mundo, Entity dono, int casa, boolean escolhido) {
        if (mundo.isClientSide || dono.tickCount % 20 != 0 || !(dono instanceof Player p) || p.getMainHandItem() != item && p.getOffhandItem() != item) return;
        p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));      // abaixo de 200 a tela pisca
    }
}
