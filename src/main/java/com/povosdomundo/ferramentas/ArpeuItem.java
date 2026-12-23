package com.povosdomundo.ferramentas;

import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** Arpeu de Prisma dos exilados: segure o botao direito para ser puxado e ficar pendurado; solte para cair ou saltar adiante. */
public class ArpeuItem extends Item {

    private static final int ESPERA = 12;

    public ArpeuItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack arpeu = quem.getItemInHand(mao);
        quem.startUsingItem(mao);
        if (!mundo.isClientSide) {
            Corda.de(quem).forEach(Corda::discard);
            Corda.lancar(quem, true);
            arpeu.hurtAndBreak(1, quem, p -> p.broadcastBreakEvent(mao));
            quem.awardStat(Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.consume(arpeu);
    }

    @Override
    public void releaseUsing(ItemStack arpeu, Level mundo, LivingEntity quem, int resta) {
        if (quem instanceof Player p) p.getCooldowns().addCooldown(this, ESPERA);      // a corda some sozinha quando o botao e solto
    }

    @Override
    public int getUseDuration(ItemStack arpeu) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack arpeu) {
        return UseAnim.BOW;
    }

    @Override
    public boolean isValidRepairItem(ItemStack arpeu, ItemStack remendo) {
        return remendo.is(com.povosdomundo.ModItems.MATERIAIS.get(com.povosdomundo.entity.Race.EXILADO).get());
    }
}
