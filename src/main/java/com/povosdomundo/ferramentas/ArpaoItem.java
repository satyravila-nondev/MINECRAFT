package com.povosdomundo.ferramentas;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Arpao de Corda dos lizardfolk. Usar de novo com a corda esticada solta ela. */
public class ArpaoItem extends Item {

    private static final int ESPERA = 25;

    public ArpaoItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack arpao = quem.getItemInHand(mao);
        if (!mundo.isClientSide) {
            var cordas = Corda.de(quem);
            if (!cordas.isEmpty()) {
                cordas.forEach(Corda::discard);
            } else {
                Corda.lancar(quem, false);
                arpao.hurtAndBreak(1, quem, p -> p.broadcastBreakEvent(mao));
                quem.awardStat(Stats.ITEM_USED.get(this));
                quem.getCooldowns().addCooldown(this, ESPERA);
            }
        }
        return InteractionResultHolder.sidedSuccess(arpao, mundo.isClientSide);
    }

    @Override
    public boolean isValidRepairItem(ItemStack arpao, ItemStack remendo) {
        return remendo.is(com.povosdomundo.ModItems.MATERIAIS.get(com.povosdomundo.entity.Race.LIZARDFOLK).get());
    }
}
