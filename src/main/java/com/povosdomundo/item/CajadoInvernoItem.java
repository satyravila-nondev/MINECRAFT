package com.povosdomundo.item;

import com.povosdomundo.entity.boss.EsferaGelo;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;

/** Cajado do Inverno: o botao direito lanca a esfera do Lich no monstro para onde o jogador olha; ela ricocheteia em ate 5 inimigos. */
public class CajadoInvernoItem extends SwordItem {

    private static final double ALCANCE = 24.0D;
    private static final int RICOCHETES = 4, ESPERA = 240;
    private static final float DANO = 12.0F;

    public CajadoInvernoItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack cajado = jogador.getItemInHand(mao);
        if (!mundo.isClientSide) {
            LivingEntity alvo = naMira(mundo, jogador);
            if (alvo == null) return InteractionResultHolder.fail(cajado);      // sem inimigo na mira, nao gasta a espera
            Vec3 olhar = jogador.getLookAngle();
            EsferaGelo.perseguir(jogador, jogador.getEyePosition().add(olhar.scale(1.0D)), alvo, RICOCHETES, DANO, 0.8D);
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.SNOW_GOLEM_SHOOT, SoundSource.PLAYERS, 1.2F, 0.6F);
            cajado.hurtAndBreak(2, jogador, p -> p.broadcastBreakEvent(mao));
            jogador.awardStat(Stats.ITEM_USED.get(this));
            jogador.getCooldowns().addCooldown(this, ESPERA);      // o servidor avisa o cliente
        }
        return InteractionResultHolder.sidedSuccess(cajado, mundo.isClientSide);
    }

    /** O inimigo mais perto do centro da mira, com folga de uns 15 graus. */
    @Nullable
    public static LivingEntity naMira(Level mundo, Player jogador) {
        Vec3 olho = jogador.getEyePosition(), olhar = jogador.getLookAngle();
        LivingEntity melhor = null;
        double nota = 0.965D;
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, jogador.getBoundingBox().inflate(ALCANCE), e -> inimigo(jogador, e))) {
            Vec3 ate = e.getBoundingBox().getCenter().subtract(olho);
            double alinhado = ate.normalize().dot(olhar);
            if (ate.length() > ALCANCE || alinhado < nota || !jogador.hasLineOfSight(e)) continue;
            nota = alinhado;
            melhor = e;
        }
        return melhor;
    }

    /** Monstros, e quem estiver brigando com o jogador. */
    static boolean inimigo(Player jogador, LivingEntity e) {
        if (e == jogador || !e.isAlive() || !jogador.canAttack(e)) return false;
        if (e instanceof OwnableEntity o && jogador.getUUID().equals(o.getOwnerUUID())) return false;
        return e instanceof Enemy;
    }
}
