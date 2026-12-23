package com.povosdomundo.rival;

import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** O que sobra do rival, com o nome dele. O quadro de quem nao e amigo do povo dele paga caro. */
public class InsigniaItem extends Item {

    public InsigniaItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    static ItemStack de(CompoundTag rival) {
        ItemStack item = new ItemStack(Rivais.INSIGNIA.get());
        CompoundTag t = item.getOrCreateTag();
        t.putString("Quem", Component.Serializer.toJson(Rivais.nome(rival)));
        t.putInt("Patente", rival.getInt("Patente"));
        t.putInt("Mortes", rival.getInt("Mortes"));
        t.putString("Povo", Rivais.guerreiro(rival).race.name());
        return item;
    }

    /** Falso se o item na mao nao e uma insignia. */
    public static boolean vender(ServerPlayer p, InteractionHand mao, Race quadro) {
        ItemStack item = p.getItemInHand(mao);
        if (!(item.getItem() instanceof InsigniaItem) || !item.hasTag()) return false;
        Race dele = Race.valueOf(item.getTag().getString("Povo"));
        if (dele == quadro || Aliancas.amigos(dele, quadro)) {
            p.displayClientMessage(Rivais.texto("insignia.amigo", Ataque.povo(quadro)).withStyle(ChatFormatting.GRAY), true);
            return true;
        }
        int patente = item.getTag().getInt("Patente");
        p.setItemInHand(mao, ItemStack.EMPTY);
        p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, Math.min(64, 10 * patente)));
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 0.8F, 0.9F);
        Reputacao.mudar(p, quadro, 8 * patente, true);
        return true;
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        if (!item.hasTag()) return;
        Component quem = Component.Serializer.fromJson(item.getTag().getString("Quem"));
        if (quem != null) linhas.add(quem.copy().withStyle(ChatFormatting.RED));
        linhas.add(Rivais.texto("insignia.mortes", item.getTag().getInt("Mortes")).withStyle(ChatFormatting.GRAY));
        linhas.add(Rivais.texto("insignia.quadro").withStyle(ChatFormatting.DARK_GREEN));
    }
}
