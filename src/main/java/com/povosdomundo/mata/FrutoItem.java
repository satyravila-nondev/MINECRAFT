package com.povosdomundo.mata;

import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;

/** Faz crescer quem o come: a montaria para sempre, o companheiro por um minuto, e o inimigo com o premio junto. */
public class FrutoItem extends Item {

    public FrutoItem() {
        super(new Properties().stacksTo(16).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack fruto, Player p, LivingEntity alvo, InteractionHand mao) {
        if (!(alvo instanceof Mob m) || !m.isAlive()) return InteractionResult.PASS;
        if (!(p.level() instanceof ServerLevel mundo)) return InteractionResult.SUCCESS;
        Component resposta = dar(mundo, p, m);
        boolean comeu = resposta.getStyle().getColor() != null && resposta.getStyle().getColor().getValue() == ChatFormatting.GREEN.getColor();
        p.displayClientMessage(resposta, true);
        if (comeu) {
            if (!p.getAbilities().instabuild) fruto.shrink(1);
            mundo.playSound(null, m.blockPosition(), SoundEvents.GENERIC_EAT, m.getSoundSource(), 1.2F, 0.6F);
            mundo.playSound(null, m.blockPosition(), com.povosdomundo.Sons.FRUTO_CRESCE.get(), m.getSoundSource(), 1.4F, 1.0F);
            mundo.sendParticles(ParticleTypes.HAPPY_VILLAGER, m.getX(), m.getY(0.6D), m.getZ(), 40, m.getBbWidth() * 0.6D, m.getBbHeight() * 0.4D, m.getBbWidth() * 0.6D, 0.1D);
        }
        return InteractionResult.CONSUME;
    }

    /** Tenta dar o fruto. A resposta vem em verde quando ele comeu. */
    public static Component dar(ServerLevel mundo, Player p, Mob m) {
        if (m instanceof Montaria montaria) {
            if (!montaria.isTamed() || montaria.isBaby()) return nao("fruto.nao");
            if (!p.getUUID().equals(montaria.getOwnerUUID())) return nao("fruto.dono");
            if (montaria.temBagagem()) return nao("fruto.ja");
            Alfas.crescer(montaria, Math.max(Alfas.tamanho(montaria), MataConfig.FRUTO_MONTARIA.get()));
            montaria.darBagagem();
            return sim("fruto.montaria", m.getDisplayName());
        }
        if (Alfas.alfa(m)) return nao("fruto.ja");
        if (m instanceof RaceWarrior w && w.dono() != null) {
            int segundos = MataConfig.FRUTO_SEGUNDOS.get();
            Alfas.crescer(m, MataConfig.FRUTO_COMPANHEIRO.get());
            m.getPersistentData().putLong(Alfas.ENCOLHE, mundo.getGameTime() + segundos * 20L);
            return sim("fruto.companheiro", m.getDisplayName(), segundos);
        }
        double k = MataConfig.FRUTO_INIMIGO.get();
        if (Alfas.especie(m)) {
            Alfas.tornar(m, k);
        } else if (m instanceof RaceWarrior w && !(w instanceof com.povosdomundo.entity.RaceChampion) && (w.hostil() || w.canAttack(p))) {
            Alfas.crescer(m, k);
            m.setCustomName(Mata.texto("gigante", m.getType().getDescription()).withStyle(ChatFormatting.GOLD));
        } else {
            return nao("fruto.nao");
        }
        m.setPersistenceRequired();
        if (m.canAttack(p) && !p.getAbilities().invulnerable) m.setTarget(p);
        return sim("fruto.inimigo", m.getDisplayName());
    }

    private static Component sim(String chave, Object... partes) {
        return Mata.texto(chave, partes).withStyle(ChatFormatting.GREEN);
    }

    private static Component nao(String chave) {
        return Mata.texto(chave).withStyle(ChatFormatting.RED);
    }
}
