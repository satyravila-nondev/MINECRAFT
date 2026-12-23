package com.povosdomundo.ferramentas;

import com.povosdomundo.Sons;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/** Picareta do Eco: o botao direito bate na pedra e os minerios em volta respondem com luz. */
public class PicaretaEcoItem extends PickaxeItem {

    private static final int GASTO = 3;

    public PicaretaEcoItem(Tier tier, int dano, float velocidade, Properties p) {
        super(tier, dano, velocidade, p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack picareta = quem.getItemInHand(mao);
        if (mundo.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.ferramentas.cliente.EcoCliente.ecoar(quem.blockPosition()));
        } else {
            mundo.playSound(null, quem.blockPosition(), Sons.ECO.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
            picareta.hurtAndBreak(GASTO, quem, p -> p.broadcastBreakEvent(mao));
        }
        quem.getCooldowns().addCooldown(this, FerramentasConfig.ECO_ESPERA.get() * 20);
        return InteractionResultHolder.sidedSuccess(picareta, mundo.isClientSide);
    }
}
