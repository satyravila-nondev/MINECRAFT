package com.povosdomundo.event;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.SetBonus;
import com.povosdomundo.entity.Race;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingVisibilityEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.UUID;

/** O bonus de vestir as quatro pecas do mesmo povo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Conjuntos {

    /** Goblin: agachado, quase o dobro da velocidade, e os monstros so percebem de perto. */
    private static final double GOBLIN_AGACHADO = 0.9D, GOBLIN_VISTO = 0.35D;
    private static final double LAGARTO_NADO = 0.6D;
    private static final double ANAO_FIRME = 0.7D;
    private static final double ELFO_FLECHA = 1.25D;
    /** Orc: com menos da metade da vida, dano a mais. */
    private static final double ORC_VIDA = 0.5D, ORC_DANO = 0.35D;
    private static final float MORTO_CURA = 4.0F;
    /** Exilado: com menos de um terco da vida, 8 pontos de escudo por 10 s, uma vez por minuto. */
    private static final double EXILADO_VIDA = 0.35D;
    private static final int EXILADO_DURA = 200, EXILADO_ESPERA = 1200;
    private static final String NBT_ESCUDO = "povos_escudo_de_luz";

    private static final UUID AGACHADO = UUID.fromString("5a1d9c02-41b7-4e55-9a3c-0f2be6a7d101");
    private static final UUID NADO = UUID.fromString("5a1d9c02-41b7-4e55-9a3c-0f2be6a7d102");
    private static final UUID FIRME = UUID.fromString("5a1d9c02-41b7-4e55-9a3c-0f2be6a7d103");
    private static final UUID FURIA = UUID.fromString("5a1d9c02-41b7-4e55-9a3c-0f2be6a7d104");

    /** Chamado por ArmorEvents, no servidor. */
    static void aoTick(Player p) {
        ArmorEvents.setModifier(p, Attributes.MOVEMENT_SPEED, AGACHADO, "Conjunto goblin", GOBLIN_AGACHADO, Operation.MULTIPLY_TOTAL,
                p.isCrouching() && SetBonus.completo(p, Race.GOBLIN));
        boolean lagarto = SetBonus.completo(p, Race.LIZARDFOLK);
        ArmorEvents.setModifier(p, ForgeMod.SWIM_SPEED.get(), NADO, "Conjunto lizardfolk", LAGARTO_NADO, Operation.MULTIPLY_BASE, lagarto);
        if (lagarto && p.isUnderWater()) p.setAirSupply(p.getMaxAirSupply());
        ArmorEvents.setModifier(p, Attributes.KNOCKBACK_RESISTANCE, FIRME, "Conjunto anao", ANAO_FIRME, Operation.ADDITION, SetBonus.completo(p, Race.ANAO));
        ArmorEvents.setModifier(p, Attributes.ATTACK_DAMAGE, FURIA, "Conjunto orc", ORC_DANO, Operation.MULTIPLY_TOTAL,
                p.getHealth() < p.getMaxHealth() * ORC_VIDA && SetBonus.completo(p, Race.ORC));
        if (p.isAlive() && p.getHealth() < p.getMaxHealth() * EXILADO_VIDA && SetBonus.completo(p, Race.EXILADO)) escudoDeLuz(p);
    }

    private static void escudoDeLuz(Player p) {
        long agora = p.level().getGameTime(), antes = p.getPersistentData().getLong(NBT_ESCUDO);
        if (antes != 0L && agora >= antes && agora - antes < EXILADO_ESPERA) return;
        p.getPersistentData().putLong(NBT_ESCUDO, Math.max(1L, agora));
        p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, EXILADO_DURA, 1, false, false, true));
        if (p.level() instanceof ServerLevel nivel) {
            nivel.sendParticles(ParticleTypes.END_ROD, p.getX(), p.getY(0.5D), p.getZ(), 40, 0.5D, 0.8D, 0.5D, 0.06D);
            nivel.playSound(null, p.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 2.0F, 0.7F);
        }
    }

    /** Kobold: enxerga no escuro debaixo da terra, longe da luz do ceu. */
    static boolean enxergaNaMina(Player p) {
        return p.getY() < p.level().getSeaLevel() && !p.level().canSeeSky(p.blockPosition()) && SetBonus.completo(p, Race.KOBOLD);
    }

    @SubscribeEvent
    public static void aoSerProcurado(LivingVisibilityEvent event) {
        if (event.getEntity() instanceof Player p && p.isCrouching() && SetBonus.completo(p, Race.GOBLIN)) event.modifyVisibility(GOBLIN_VISTO);
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        if (event.getSource().getDirectEntity() instanceof AbstractArrow && event.getSource().getEntity() instanceof Player p
                && SetBonus.completo(p, Race.ELFO)) event.setAmount((float) (event.getAmount() * ELFO_FLECHA));
    }

    @SubscribeEvent
    public static void aoMatar(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof Player p && !p.level().isClientSide && p != event.getEntity() && p.isAlive()
                && SetBonus.completo(p, Race.MORTO)) p.heal(MORTO_CURA);
    }

    private Conjuntos() {}
}
