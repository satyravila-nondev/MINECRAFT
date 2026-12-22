package com.povosdomundo.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Garras do Urso: rapidas, e o botao direito da a furia do urso por 8 segundos: mais forca e mais velocidade. */
public class GarrasUrsoItem extends SwordItem {

    private static final int DURACAO = 160, ESPERA = 500;

    public GarrasUrsoItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack garras = jogador.getItemInHand(mao);
        if (mundo instanceof ServerLevel s) {
            jogador.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, DURACAO, 0));
            jogador.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, DURACAO, 1));
            s.sendParticles(ParticleTypes.HAPPY_VILLAGER, jogador.getX(), jogador.getY() + 1.0D, jogador.getZ(), 20, 0.5D, 0.7D, 0.5D, 0.0D);
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.POLAR_BEAR_WARNING, SoundSource.PLAYERS, 1.2F, 0.8F);
            garras.hurtAndBreak(1, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(garras, mundo.isClientSide);
    }
}
