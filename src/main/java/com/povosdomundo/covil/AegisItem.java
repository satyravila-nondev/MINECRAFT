package com.povosdomundo.covil;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.reputacao.Rede;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Aegis: na mao, em qualquer uma das duas, segura a morte uma vez, igual ao Totem da Imortalidade. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AegisItem extends Item {

    public AegisItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant());
    }

    /** O jogo so olha para o totem dele, e antes deste evento; com os dois nas maos, o totem gasta primeiro. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoMorrer(LivingDeathEvent event) {
        LivingEntity e = event.getEntity();
        if (e.level().isClientSide || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        for (InteractionHand mao : InteractionHand.values()) {
            ItemStack aegis = e.getItemInHand(mao);
            if (!aegis.is(Covil.AEGIS.get())) continue;
            ItemStack gasto = aegis.copy();
            aegis.shrink(1);
            if (e instanceof ServerPlayer p) {
                p.awardStat(Stats.ITEM_USED.get(gasto.getItem()));
                CriteriaTriggers.USED_TOTEM.trigger(p, gasto);
            }
            e.setHealth(1.0F);
            e.removeAllEffects();
            e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
            e.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
            e.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
            Rede.ativou(e, gasto);
            event.setCanceled(true);
            return;
        }
    }
}
