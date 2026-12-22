package com.povosdomundo.item;

import com.povosdomundo.entity.boss.UrsoEspiritual;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Cajado do Urso: o botao direito chama um urso que luta ao lado do jogador por 30 segundos. Um urso por vez. */
public class CajadoUrsoItem extends SwordItem {

    private static final int DURACAO = 600, ESPERA = 1800;

    public CajadoUrsoItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack cajado = jogador.getItemInHand(mao);
        if (!mundo.isClientSide) {
            if (UrsoEspiritual.jaTem(jogador) || UrsoEspiritual.doJogador(jogador, DURACAO) == null) return InteractionResultHolder.fail(cajado);
            cajado.hurtAndBreak(3, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
            jogador.getCooldowns().addCooldown(this, ESPERA);      // o servidor avisa o cliente
        }
        return InteractionResultHolder.sidedSuccess(cajado, mundo.isClientSide);
    }
}
