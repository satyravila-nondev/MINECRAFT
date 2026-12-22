package com.povosdomundo.event;

import com.povosdomundo.Config;
import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.SetBonus;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Habilidades das armas, reflexo do escudo e Bencao dos Povos (set de 5 racas). */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CombatEvents {

    /** Ultimo instante (tempo do mundo) em que cada jogador levou dano. */
    private static final Map<UUID, Long> LAST_HURT = new ConcurrentHashMap<>();

    public static long ticksSinceHurt(Player player) {
        Long last = LAST_HURT.get(player.getUUID());
        return last == null ? Long.MAX_VALUE : player.level().getGameTime() - last;
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_HURT.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLivingHurt(LivingHurtEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide) return;

        if (target instanceof Player hurtPlayer) {
            LAST_HURT.put(hurtPlayer.getUUID(), hurtPlayer.level().getGameTime());
        }

        DamageSource source = event.getSource();
        if (!(source.getEntity() instanceof LivingEntity attacker)) return;

        RandomSource random = attacker.getRandom();
        boolean melee = source.getDirectEntity() == attacker;
        float amount = event.getAmount();

        if (melee) {
            ItemStack weapon = attacker.getMainHandItem();

            // Adaga Goblin: dano extra pelas costas
            if (weapon.is(ModItems.ADAGA_GOBLIN.get()) && isBehind(attacker, target)) {
                amount *= Config.DAGGER_BACKSTAB_MULTIPLIER.get().floatValue();
            }

            // Martelo-picareta Kobold: chance de atordoar
            if (weapon.is(ModItems.MARTELO_KOBOLD.get()) && random.nextDouble() < Config.HAMMER_STUN_CHANCE.get()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Config.HAMMER_STUN_TICKS.get(), 9), attacker);
            }

            // Lanca Lizardfolk: veneno
            if (weapon.is(ModItems.LANCA_LIZARDFOLK.get()) && Config.SPEAR_POISON_TICKS.get() > 0) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, Config.SPEAR_POISON_TICKS.get(), 0), attacker);
            }

            // Machado runico Anao: ignora parte da armadura (dano extra proporcional a armadura do alvo)
            if (weapon.is(ModItems.MACHADO_ANAO.get())) {
                double extra = Math.min(target.getArmorValue() * Config.AXE_ARMOR_PIERCE_RATIO.get(),
                        Config.AXE_ARMOR_PIERCE_MAX.get());
                amount += (float) extra;
            }
        }

        // Bencao dos Povos (5 racas): chance de aplicar um efeito de raca
        if (attacker instanceof Player player && SetBonus.countRaces(player) >= 5
                && random.nextDouble() < Config.SET5_PROC_CHANCE.get()) {
            int ticks = Config.SET5_EFFECT_TICKS.get();
            switch (random.nextInt(5)) {
                case 0 -> target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 1), player); // Goblin
                case 1 -> target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, ticks, 0), player);           // Kobold
                case 2 -> target.addEffect(new MobEffectInstance(MobEffects.POISON, ticks, 0), player);             // Lizardfolk
                case 3 -> target.setSecondsOnFire(Math.max(1, ticks / 20));                                         // Anao
                default -> target.addEffect(new MobEffectInstance(MobEffects.GLOWING, ticks * 2, 0), player);       // Elfo
            }
        }

        event.setAmount(amount);
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        LivingEntity defender = event.getEntity();
        if (defender.level().isClientSide) return;
        if (!defender.getUseItem().is(ModItems.ESCUDO_GOBLIN.get())) return;

        Entity direct = event.getDamageSource().getDirectEntity();
        if (direct instanceof LivingEntity attacker && attacker != defender) {
            float reflected = event.getBlockedDamage() * Config.SHIELD_REFLECT_RATIO.get().floatValue();
            if (reflected > 0.0F) {
                attacker.hurt(defender.damageSources().thorns(defender), reflected);
            }
        }
    }

    /** true se o atacante esta atras do alvo (fora do campo de visao frontal). */
    private static boolean isBehind(LivingEntity attacker, LivingEntity target) {
        Vec3 toAttacker = attacker.position().subtract(target.position()).normalize();
        Vec3 look = target.getViewVector(1.0F).normalize();
        return look.dot(toAttacker) < -0.3D;
    }

    private CombatEvents() {}
}
