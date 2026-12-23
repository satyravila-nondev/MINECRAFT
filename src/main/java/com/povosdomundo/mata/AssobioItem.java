package com.povosdomundo.mata;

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

/** Chama o Curupira para lutar ao lado de quem o ganhou. So dentro da mata, e so para quem anda na linha. */
public class AssobioItem extends Item {

    public AssobioItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player p, InteractionHand mao) {
        ItemStack item = p.getItemInHand(mao);
        if (p instanceof ServerPlayer s) {
            mundo.playSound(null, p.getX(), p.getEyeY(), p.getZ(), Sons.ASSOBIO_MATA.get(), SoundSource.PLAYERS, 1.6F, 1.1F);
            s.getCooldowns().addCooldown(this, chamar(s) ? MataConfig.ASSOBIO_DESCANSO.get() * 20 : 60);
        }
        return InteractionResultHolder.sidedSuccess(item, mundo.isClientSide);
    }

    private static boolean chamar(ServerPlayer p) {
        String nao = !Caca.mata(p.level(), p.blockPosition()) ? "assobio.longe" : Caca.conta(p.serverLevel(), p.getUUID(), p.blockPosition()).estagio() > 0 ? "assobio.bravo" : Curupira.ajudar(p) == null ? "assobio.aperto" : null;
        p.displayClientMessage(Mata.texto(nao == null ? "assobio.veio" : nao).withStyle(nao == null ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        return nao == null;
    }
}
