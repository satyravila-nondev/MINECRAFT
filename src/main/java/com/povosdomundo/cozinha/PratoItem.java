package com.povosdomundo.cozinha;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Prato pronto: da para comer de barriga cheia, por causa do bonus, que aparece no texto do item. Os de caldo devolvem a tigela. */
public class PratoItem extends Item {

    private final int tempo;
    private final boolean tigela;

    public PratoItem(FoodProperties.Builder comida, int tempo, boolean tigela) {
        super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON).food(comida.alwaysEat().build()));
        this.tempo = tempo;
        this.tigela = tigela;
    }

    @Override
    public int getUseDuration(ItemStack item) {
        return tempo;
    }

    @Override
    public ItemStack finishUsingItem(ItemStack item, Level mundo, LivingEntity quem) {
        ItemStack resto = super.finishUsingItem(item, mundo, quem);
        if (!tigela || !(quem instanceof Player p) || p.getAbilities().instabuild) return resto;
        ItemStack vazia = new ItemStack(Items.BOWL);
        if (resto.isEmpty()) return vazia;
        if (!mundo.isClientSide) p.getInventory().placeItemBackInInventory(vazia);
        return resto;
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        FoodProperties comida = item.getFoodProperties(null);
        if (comida == null) return;
        List<MobEffectInstance> bonus = new ArrayList<>();
        comida.getEffects().forEach(e -> bonus.add(e.getFirst()));
        PotionUtils.addPotionTooltip(bonus, linhas, 1.0F);
    }
}
