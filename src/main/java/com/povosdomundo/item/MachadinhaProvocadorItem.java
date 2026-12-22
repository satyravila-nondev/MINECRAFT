package com.povosdomundo.item;

import com.povosdomundo.entity.RaceWarrior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Machadinha do Provocador: o botao direito chama os monstros para o jogador, que fica mais resistente por uns segundos. */
public class MachadinhaProvocadorItem extends SwordItem {

    public static final double RAIO = 12.0D;
    private static final int RESISTE = 120, ESPERA = 300;

    public MachadinhaProvocadorItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack arma = jogador.getItemInHand(mao);
        if (mundo instanceof ServerLevel servidor) {
            for (Mob m : servidor.getEntitiesOfClass(Mob.class, jogador.getBoundingBox().inflate(RAIO, 4.0D, RAIO), m -> provocavel(m) && m.canAttack(jogador))) {
                m.setTarget(jogador);
                servidor.sendParticles(ParticleTypes.ANGRY_VILLAGER, m.getX(), m.getY() + m.getBbHeight() + 0.3D, m.getZ(), 2, 0.2D, 0.1D, 0.2D, 0.0D);
            }
            jogador.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, RESISTE, 1));
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.0F, 1.2F);
            arma.hurtAndBreak(1, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(arma, mundo.isClientSide);
    }

    /** So quem ja e inimigo: gritar perto de uma cidade nao pode virar os guardas contra o jogador. */
    private static boolean provocavel(Mob m) {
        if (m instanceof RaceWarrior w) return w.hostil();
        return m instanceof Enemy && !(m instanceof NeutralMob);
    }
}
