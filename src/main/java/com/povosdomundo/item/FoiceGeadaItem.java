package com.povosdomundo.item;

import com.povosdomundo.event.Atordoar;
import com.povosdomundo.event.Inimigos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.Tags;

/** Foice da Geada: pesada, e o botao direito congela o chao em volta: os monstros perto ficam presos por 3 segundos. */
public class FoiceGeadaItem extends SwordItem {

    public static final double RAIO = 6.0D;
    private static final int PRESO = 60, ESPERA = 360;

    public FoiceGeadaItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack foice = jogador.getItemInHand(mao);
        if (mundo instanceof ServerLevel s) {
            for (LivingEntity e : s.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(RAIO, 2.0D, RAIO), e -> Inimigos.de(jogador, e) && e.distanceTo(jogador) < RAIO)) {
                if (e.getType().is(Tags.EntityTypes.BOSSES) || e.getType().is(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES)) continue;
                Atordoar.prender(e, PRESO, jogador);
                e.setTicksFrozen(e.getTicksRequiredToFreeze() + PRESO * 2);      // derrete 2 por tick: fica azul enquanto estiver preso
            }
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 0.05D * i, r = RAIO * (0.4D + 0.6D * (i % 3) / 2.0D);
                s.sendParticles(ParticleTypes.SNOWFLAKE, jogador.getX() + Math.cos(a) * r, jogador.getY() + 0.2D, jogador.getZ() + Math.sin(a) * r, 3, 0.2D, 0.1D, 0.2D, 0.02D);
            }
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1.2F, 0.5F);
            foice.hurtAndBreak(2, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.swing(mao);
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(foice, mundo.isClientSide);
    }
}
