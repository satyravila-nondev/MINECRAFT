package com.povosdomundo.item;

import com.povosdomundo.entity.boss.Gancho;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Gancho do Acougueiro: o botao direito lanca o gancho e puxa quem ele pegar. */
public class GanchoItem extends SwordItem {

    public static final double ALCANCE = 16.0D;
    private static final float DANO_LANCADO = 4.0F;
    private static final int ESPERA = 120;

    public GanchoItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack arma = jogador.getItemInHand(mao);
        if (!mundo.isClientSide) {
            // mira onde o olhar chega, e nao paralelo a ele: a mao fica ao lado do olho
            var ponto = jogador.getEyePosition().add(jogador.getLookAngle().scale(ALCANCE));
            Gancho.lancar(jogador, ponto.subtract(Gancho.mao(jogador, 1.0F)), ALCANCE, (float) (DANO_LANCADO * com.povosdomundo.forja.Melhoria.fatorDeDano(arma)));
            arma.hurtAndBreak(1, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(arma, mundo.isClientSide);
    }
}
