package com.povosdomundo.devorador;

import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Bucho sem Fundo: engole a comida da mochila (menos a da barra) e alimenta o dono sozinho quando a fome aperta. */
public class BuchoItem extends Item {

    private static final String CHEIO = "Cheio";

    public BuchoItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    public static int cheio(ItemStack bucho) {
        return bucho.hasTag() ? bucho.getTag().getInt(CHEIO) : 0;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player p, InteractionHand mao) {
        ItemStack bucho = p.getItemInHand(mao);
        if (mundo.isClientSide) return InteractionResultHolder.success(bucho);
        int antes = cheio(bucho), cabe = DevoradorConfig.BUCHO.get(), agora = antes;
        for (int i = 9; i < 36; i++) {
            ItemStack item = p.getInventory().getItem(i);
            FoodProperties comida = item.isEmpty() || item.getRarity() != Rarity.COMMON || item.hasCraftingRemainingItem() ? null : item.getFoodProperties(p);
            if (comida == null || comida.getNutrition() <= 0) continue;
            int n = Math.min(item.getCount(), (cabe - agora) / comida.getNutrition());
            agora += n * comida.getNutrition();
            item.shrink(n);
        }
        if (agora > antes) {
            bucho.getOrCreateTag().putInt(CHEIO, agora);
            mundo.playSound(null, p.blockPosition(), Sons.DEVORADOR_COME.get(), SoundSource.PLAYERS, 0.7F, 1.4F);
        }
        p.displayClientMessage(Devoradores.texto(agora > antes ? "bucho.comeu" : antes >= cabe - 1 ? "bucho.cheio" : "bucho.nada", agora, cabe).withStyle(agora > antes ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        return InteractionResultHolder.consume(bucho);
    }

    @Override
    public void inventoryTick(ItemStack bucho, Level mundo, Entity dono, int casa, boolean escolhido) {
        if (mundo.isClientSide || dono.tickCount % 40 != 0 || !(dono instanceof Player p) || p.getFoodData().getFoodLevel() > 14) return;
        int tem = cheio(bucho), da = Math.min(6, tem);
        if (da == 0) return;
        bucho.getOrCreateTag().putInt(CHEIO, tem - da);
        p.getFoodData().eat(da, 0.6F);
    }

    @Override public boolean isBarVisible(ItemStack bucho) { return cheio(bucho) > 0; }
    @Override public int getBarWidth(ItemStack bucho) { return Math.min(13, Math.round(13.0F * cheio(bucho) / DevoradorConfig.BUCHO.get())); }
    @Override public int getBarColor(ItemStack bucho) { return 0xC04A50; }
    @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean trocou) { return trocou || a.getItem() != b.getItem(); }

    @Override
    public void appendHoverText(ItemStack bucho, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        linhas.add(Devoradores.texto("bucho.tem", cheio(bucho), DevoradorConfig.BUCHO.get()).withStyle(ChatFormatting.DARK_GREEN));
    }
}
