package com.povosdomundo.ferramentas;

import com.povosdomundo.Sons;
import com.povosdomundo.cartas.Atributo;
import com.povosdomundo.cartas.Encaixes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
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
    private static final int ALCANCE_MAXIMO = 24;

    public PicaretaEcoItem(Tier tier, int dano, float velocidade, Properties p) {
        super(tier, dano, velocidade, p);
    }

    /** Ate quantos blocos o eco responde, com as cartas de faro vestidas. */
    public static int raio(LivingEntity quem) {
        return Math.min(ALCANCE_MAXIMO, FerramentasConfig.ECO_RAIO.get() + (int) Math.round(Encaixes.somaVestida(quem, Atributo.FARO)));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack picareta = quem.getItemInHand(mao);
        if (mundo.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.ferramentas.cliente.EcoCliente.ecoar(quem));
        } else {
            mundo.playSound(null, quem.blockPosition(), Sons.ECO.get(), SoundSource.PLAYERS, 1.2F, 1.0F);
            picareta.hurtAndBreak(GASTO, quem, p -> p.broadcastBreakEvent(mao));
        }
        quem.getCooldowns().addCooldown(this, FerramentasConfig.ECO_ESPERA.get() * 20);
        return InteractionResultHolder.sidedSuccess(picareta, mundo.isClientSide);
    }
}
