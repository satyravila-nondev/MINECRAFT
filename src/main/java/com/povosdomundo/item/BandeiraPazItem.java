package com.povosdomundo.item;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.reputacao.ReputacaoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** Gasta ao usar: por alguns segundos os guerreiros dos povos nao atacam. Nao segura mortos-vivos, invasores, monstros nem bosses. */
public class BandeiraPazItem extends Item {

    public BandeiraPazItem() {
        super(new Properties().stacksTo(16).rarity(Rarity.UNCOMMON));
    }

    /** O efeito serve de aviso: o proprio jogo mostra o tempo que falta. */
    public static class Tregua extends MobEffect {
        public Tregua() {
            super(MobEffectCategory.BENEFICIAL, 0xF4F0E0);
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player quem, InteractionHand mao) {
        ItemStack bandeira = quem.getItemInHand(mao);
        if (!(quem instanceof ServerPlayer p)) return InteractionResultHolder.success(bandeira);
        for (Race r : Race.values()) {
            if (r.hostil() || !Reputacao.brigou(p, r)) continue;
            p.displayClientMessage(Reputacao.texto("bandeira.recusada", Ataque.povo(r)).withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(bandeira);
        }
        int dura = ReputacaoConfig.BANDEIRA_SEGUNDOS.get() * 20;
        p.addEffect(new MobEffectInstance(ModItems.TREGUA.get(), dura, 0, false, false, true));
        p.getCooldowns().addCooldown(this, dura);
        p.displayClientMessage(Reputacao.texto("bandeira.comecou", ReputacaoConfig.BANDEIRA_SEGUNDOS.get()).withStyle(ChatFormatting.GREEN), true);
        p.serverLevel().sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY(1.0D), p.getZ(), 20, 0.4D, 0.7D, 0.4D, 0.04D);
        level.playSound(null, p.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 1.2F, 1.3F);
        if (!p.getAbilities().instabuild) bandeira.shrink(1);
        return InteractionResultHolder.consume(bandeira);
    }
}
