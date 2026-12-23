package com.povosdomundo.ferramentas;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Boleadeira dos orcs: arremessada, enrola nas pernas de quem foge. */
public class BoleadeiraItem extends Item {

    public BoleadeiraItem() {
        super(new Properties().stacksTo(16));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack item = quem.getItemInHand(mao);
        mundo.playSound(null, quem.blockPosition(), SoundEvents.FISHING_BOBBER_THROW, SoundSource.PLAYERS, 1.0F, 0.6F);
        quem.getCooldowns().addCooldown(this, 20);
        if (!mundo.isClientSide) {
            Boleadeira b = new Boleadeira(mundo, quem);
            b.setItem(item.copyWithCount(1));
            b.shootFromRotation(quem, quem.getXRot(), quem.getYRot(), 0.0F, 1.7F, 0.5F);
            mundo.addFreshEntity(b);
        }
        if (!quem.getAbilities().instabuild) item.shrink(1);
        return InteractionResultHolder.sidedSuccess(item, mundo.isClientSide);
    }
}
