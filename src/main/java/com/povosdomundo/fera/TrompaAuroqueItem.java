package com.povosdomundo.fera;

import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Chama a manada: ela segue quem tocou e investe contra o que ele atacar. */
public class TrompaAuroqueItem extends Item {

    public TrompaAuroqueItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player p, InteractionHand mao) {
        if (p instanceof ServerPlayer s) {
            mundo.playSound(null, p.getX(), p.getEyeY(), p.getZ(), Sons.TROMPA_AUROQUE.get(), SoundSource.PLAYERS, 3.0F, 1.0F);
            int quantos = Auroque.chamar(s);
            s.displayClientMessage((quantos == 0 ? Feras.texto("trompa.ninguem") : Feras.texto("trompa.vieram", quantos)).withStyle(quantos == 0 ? ChatFormatting.GRAY : ChatFormatting.GREEN), true);
            s.getCooldowns().addCooldown(this, quantos == 0 ? 60 : FerasConfig.TROMPA_DESCANSO.get() * 20);
        }
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(mao), mundo.isClientSide);
    }
}
