package com.povosdomundo.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Lanca do Luar: alcance maior, e o botao direito salta para onde o jogador olha. A queda desse salto nao machuca. */
public class LancaLuarItem extends LizardSpearItem {

    private static final int ESPERA = 100;
    /** Parte da espera em que a queda nao conta: os primeiros 2,5 segundos. */
    private static final float NO_AR = 0.5F;

    public LancaLuarItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack lanca = jogador.getItemInHand(mao);
        if (mao != InteractionHand.MAIN_HAND || jogador.isPassenger() || jogador.isFallFlying()) return InteractionResultHolder.pass(lanca);
        Vec3 olhar = Vec3.directionFromRotation(0.0F, jogador.getYRot());
        jogador.setDeltaMovement(olhar.x * 1.45D, 0.62D, olhar.z * 1.45D);      // nos dois lados: quem move o jogador e o cliente
        jogador.hasImpulse = true;
        jogador.fallDistance = 0.0F;
        if (mundo instanceof ServerLevel s) {
            s.sendParticles(ParticleTypes.END_ROD, jogador.getX(), jogador.getY() + 0.3D, jogador.getZ(), 16, 0.4D, 0.1D, 0.4D, 0.05D);
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.GOAT_LONG_JUMP, SoundSource.PLAYERS, 1.2F, 1.0F);
            lanca.hurtAndBreak(1, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(lanca, mundo.isClientSide);
    }

    @Override
    public void inventoryTick(ItemStack lanca, Level mundo, Entity quem, int espaco, boolean naMao) {
        super.inventoryTick(lanca, mundo, quem, espaco, naMao);
        if (naMao && quem instanceof Player p && p.getCooldowns().getCooldownPercent(this, 0.0F) > NO_AR) p.fallDistance = 0.0F;
    }
}
