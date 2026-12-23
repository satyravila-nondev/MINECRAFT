package com.povosdomundo.event;

import com.povosdomundo.Config;
import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.SetBonus;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/**
 * Efeitos passivos das pecas e bonus de set. Roda no servidor a cada tick do jogador.
 * Usa atributos (sem icones de efeito na tela), exceto a visao noturna, que fica oculta.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArmorEvents {

    private static final UUID BOOTS_SPEED_UUID = UUID.fromString("1f7a2c64-8e3b-4c0d-a9f1-5b6e7d8c9a01");
    private static final UUID SET3_HEALTH_UUID = UUID.fromString("2a8b3d75-9f4c-4d1e-b0a2-6c7f8e9d0b12");
    private static final UUID SET4_TOUGHNESS_UUID = UUID.fromString("3b9c4e86-a05d-4e2f-81b3-7d809fae1c23");

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        if (player.level().isClientSide) return;

        // ---- Pecas individuais ----
        boolean boots = SetBonus.is(player, EquipmentSlot.FEET, ModItems.BOTAS_KOBOLD.get());
        setModifier(player, Attributes.MOVEMENT_SPEED, BOOTS_SPEED_UUID, "Botas Kobold",
                Config.KOBOLD_BOOTS_SPEED.get(), AttributeModifier.Operation.MULTIPLY_BASE, boots);

        if (SetBonus.is(player, EquipmentSlot.LEGS, ModItems.CALCAS_LIZARDFOLK.get())) {
            if (player.isUnderWater()) {
                player.setAirSupply(player.getMaxAirSupply());
            }
            if (player.hasEffect(MobEffects.POISON)) {
                player.removeEffect(MobEffects.POISON);
            }
        }

        Conjuntos.aoTick(player);

        boolean helmet = SetBonus.is(player, EquipmentSlot.HEAD, ModItems.CAPACETE_ELFO.get()) || Conjuntos.enxergaNaMina(player);
        MobEffectInstance nightVision = player.getEffect(MobEffects.NIGHT_VISION);
        boolean ours = nightVision != null && nightVision.isAmbient() && !nightVision.isVisible() && !nightVision.showIcon();
        if (helmet) {
            if (nightVision == null || (ours && nightVision.getDuration() < 220)) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, true, false, false));
            }
        } else if (ours) {
            player.removeEffect(MobEffects.NIGHT_VISION);
        }

        // ---- Bonus de set ----
        int races = SetBonus.countRaces(player);

        // 2 racas: regeneracao lenta fora de combate
        if (races >= 2 && player.getHealth() < player.getMaxHealth()
                && player.tickCount % Config.SET2_REGEN_INTERVAL_TICKS.get() == 0
                && CombatEvents.ticksSinceHurt(player) >= Config.SET2_OUT_OF_COMBAT_TICKS.get()) {
            player.heal(1.0F);
        }

        // 3 racas: vida maxima extra
        setModifier(player, Attributes.MAX_HEALTH, SET3_HEALTH_UUID, "Povos: vida extra",
                Config.SET3_EXTRA_HEALTH.get(), AttributeModifier.Operation.ADDITION, races >= 3);
        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        // 4 racas: toughness extra
        setModifier(player, Attributes.ARMOR_TOUGHNESS, SET4_TOUGHNESS_UUID, "Povos: toughness extra",
                Config.SET4_EXTRA_TOUGHNESS.get(), AttributeModifier.Operation.ADDITION, races >= 4);

        // 5 racas: Bencao dos Povos -> tratado em CombatEvents (ao atacar)
    }

    static void setModifier(Player player, Attribute attribute, UUID uuid, String name,
                                    double amount, AttributeModifier.Operation op, boolean active) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) return;
        AttributeModifier current = instance.getModifier(uuid);
        if (active) {
            if (current == null || current.getAmount() != amount) {
                if (current != null) instance.removeModifier(uuid);
                instance.addTransientModifier(new AttributeModifier(uuid, name, amount, op));
            }
        } else if (current != null) {
            instance.removeModifier(uuid);
        }
    }

    private ArmorEvents() {}
}
