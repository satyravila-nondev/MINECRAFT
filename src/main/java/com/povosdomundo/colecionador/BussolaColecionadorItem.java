package com.povosdomundo.colecionador;

import com.povosdomundo.item.BussolaItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/** Aponta para a casa do Colecionador mais proxima. */
public class BussolaColecionadorItem extends Item {

    public BussolaColecionadorItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player quem, InteractionHand mao) {
        ItemStack bussola = quem.getItemInHand(mao);
        if (!(level instanceof ServerLevel mundo)) return InteractionResultHolder.success(bussola);
        quem.getCooldowns().addCooldown(this, 60);
        BlockPos casa = Colecoes.procurar(mundo, quem.blockPosition());
        if (casa == null) {
            quem.displayClientMessage(Colecoes.texto("bussola.nada").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(bussola);
        }
        BussolaItem.apontar(bussola, casa, 0);
        quem.displayClientMessage(Colecoes.caminho("bussola.achou", quem.blockPosition(), casa).withStyle(ChatFormatting.GOLD), true);
        mundo.playSound(null, quem.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.2F);
        return InteractionResultHolder.consume(bussola);
    }

    @Override
    public void appendHoverText(ItemStack bussola, @Nullable Level level, List<Component> linhas, TooltipFlag modo) {
        if (BussolaItem.alvo(bussola) != null) linhas.add(Colecoes.texto("bussola.aponta").withStyle(ChatFormatting.GOLD));
    }
}
