package com.povosdomundo.item;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;

/** Machado do Redemoinho: o botao direito gira o machado e fere todos em volta. */
public class MachadoRedemoinhoItem extends SwordItem {

    public static final double RAIO = 4.0D;
    /** Parte do dano da arma que o giro causa em cada um. */
    private static final float PARTE = 0.7F;
    private static final int ESPERA = 100;

    public MachadoRedemoinhoItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack arma = jogador.getItemInHand(mao);
        if (mao != InteractionHand.MAIN_HAND) return InteractionResultHolder.pass(arma);      // o dano vem da mao principal
        if (mundo instanceof ServerLevel servidor) {
            float dano = (float) jogador.getAttributeValue(Attributes.ATTACK_DAMAGE) * PARTE;
            for (LivingEntity e : servidor.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(RAIO, 1.0D, RAIO), e -> alcanca(jogador, e))) {
                if (e.hurt(jogador.damageSources().playerAttack(jogador), dano)) e.knockback(0.6D, jogador.getX() - e.getX(), jogador.getZ() - e.getZ());
            }
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * 0.2D * i;
                servidor.sendParticles(ParticleTypes.SWEEP_ATTACK, jogador.getX() + Math.cos(a) * 2.4D, jogador.getY() + 1.0D, jogador.getZ() + Math.sin(a) * 2.4D, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.4F, 0.6F);
            arma.hurtAndBreak(2, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
        }
        jogador.swing(mao);
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(arma, mundo.isClientSide);
    }

    /** Todos em volta, menos os bichos do jogador, a montaria e quem ele nao pode ferir. */
    private static boolean alcanca(Player jogador, LivingEntity e) {
        if (e == jogador || !e.isAlive() || e.isAlliedTo(jogador) || e.isPassengerOfSameVehicle(jogador)) return false;
        if (e instanceof OwnableEntity o && jogador.getUUID().equals(o.getOwnerUUID())) return false;
        if (e instanceof Player p && !jogador.canHarmPlayer(p)) return false;
        double r = RAIO + e.getBbWidth() * 0.5D, dx = e.getX() - jogador.getX(), dz = e.getZ() - jogador.getZ();
        return dx * dx + dz * dz <= r * r && jogador.hasLineOfSight(e);
    }
}
