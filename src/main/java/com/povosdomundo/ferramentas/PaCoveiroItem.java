package com.povosdomundo.ferramentas;

import net.minecraft.ChatFormatting;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Pa do Coveiro: aponta para onde voce morreu e e a unica que abre as covas dos Mapas-Charada. */
public class PaCoveiroItem extends ShovelItem {

    public PaCoveiroItem(Tier tier, float dano, float velocidade, Properties p) {
        super(tier, dano, velocidade, p);
    }

    /** Botao direito para o ar. No chao de terra ela continua fazendo caminho, como qualquer pa. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack pa = quem.getItemInHand(mao);
        if (mundo instanceof ServerLevel s) {
            GlobalPos cova = quem.getLastDeathLocation().orElse(null);
            if (cova == null) {
                quem.displayClientMessage(Ferramentas.texto("pa.nunca").withStyle(ChatFormatting.GRAY), true);
            } else if (cova.dimension() != mundo.dimension()) {
                quem.displayClientMessage(Ferramentas.texto("pa.outro_mundo").withStyle(ChatFormatting.DARK_AQUA), true);
            } else {
                Vec3 ate = cova.pos().getCenter().subtract(quem.getEyePosition());
                quem.displayClientMessage(Ferramentas.texto("pa.aponta", (int) ate.horizontalDistance(), Ferramentas.texto("direcao." + Ferramentas.direcao(ate.x, ate.z)), cova.pos().getY()).withStyle(ChatFormatting.AQUA), true);
                Vec3 rumo = ate.normalize();
                for (double d = 1.5D; quem instanceof ServerPlayer p && d < Math.min(14.0D, ate.length()); d += 0.6D) {
                    Vec3 onde = quem.getEyePosition().add(0.0D, -0.5D, 0.0D).add(rumo.scale(d));
                    s.sendParticles(p, ParticleTypes.SOUL_FIRE_FLAME, false, onde.x, onde.y, onde.z, 1, 0.03D, 0.03D, 0.03D, 0.0D);
                }
                s.playSound(null, quem.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 2.0F, 0.8F);
            }
        }
        quem.getCooldowns().addCooldown(this, 40);
        return InteractionResultHolder.sidedSuccess(pa, mundo.isClientSide);
    }
}
