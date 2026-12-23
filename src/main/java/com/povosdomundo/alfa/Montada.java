package com.povosdomundo.alfa;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * O monstro Alfa cansa quando perde muita vida e para por alguns segundos. E a hora de pular nas costas dele:
 * o jogador o guia por um tempo e pode joga-lo contra paredes e outros monstros, ate ser derrubado.
 * O servidor move a criatura; o cliente so manda as teclas, como em qualquer montaria.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Montada {

    private static final String CANSADO = "povos_alfa_cansado", DESCANSOU = "povos_alfa_descansou", MONTADO = "povos_alfa_montado", BATEU = "povos_alfa_bateu";
    /** Depois de cansar, so cansa de novo passado este tempo. */
    private static final int INTERVALO = 700;
    private static final float PAREDE = 0.12F, TROMBADA = 0.03F;

    public static boolean cansado(Mob m) {
        return m.getPersistentData().getLong(CANSADO) > m.level().getGameTime();
    }

    public static boolean montado(Mob m) {
        return !(m instanceof Montaria) && m.getPersistentData().contains(MONTADO);
    }

    // ------------------------------------------------------------------ cansar
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoCausarDano(LivingDamageEvent event) {
        if (!(event.getEntity() instanceof Mob m) || m instanceof Montaria || !(m.level() instanceof ServerLevel mundo) || !Alfas.alfa(m) || !Alfas.especie(m)) return;
        float resta = m.getHealth() - event.getAmount();
        if (resta <= 0.0F || resta > m.getMaxHealth() * AlfaConfig.CANSA_COM.get() || montado(m) || m.getPersistentData().getLong(DESCANSOU) > mundo.getGameTime()) return;
        cansar(mundo, m);
    }

    static void cansar(ServerLevel mundo, Mob m) {
        long agora = mundo.getGameTime();
        m.getPersistentData().putLong(CANSADO, agora + AlfaConfig.CANSA_SEGUNDOS.get() * 20L);
        m.getPersistentData().putLong(DESCANSOU, agora + INTERVALO);
        m.setTarget(null);
        mundo.playSound(null, m.blockPosition(), Sons.ALFA_CANSA.get(), SoundSource.HOSTILE, 1.4F, 1.2F * Alfas.voz(m));
        for (ServerPlayer p : mundo.getPlayers(p -> p.distanceToSqr(m) < 24.0D * 24.0D)) p.displayClientMessage(Alfas.texto("cansou").withStyle(ChatFormatting.YELLOW), true);
    }

    @SubscribeEvent
    public static void aoEscolherAlvo(LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && event.getEntity() instanceof Mob m && Alfas.alfa(m) && (cansado(m) || montado(m))) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ montar
    @SubscribeEvent
    public static void aoTocar(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Mob m) || !(event.getEntity() instanceof ServerPlayer p) || !Alfas.alfa(m) || m instanceof Montaria) return;
        if (!cansado(m) || m.isVehicle() || p.isPassenger() || p.isShiftKeyDown() || !m.isAlive()) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        subir(p, m);
    }

    public static boolean subir(ServerPlayer p, Mob m) {
        if (!p.startRiding(m)) return false;
        CompoundTag d = m.getPersistentData();
        d.remove(CANSADO);
        d.putLong(MONTADO, m.level().getGameTime() + AlfaConfig.MONTADA_SEGUNDOS.get() * 20L);
        m.setTarget(null);
        Alfas.rugir((ServerLevel) m.level(), m);
        return true;
    }

    static void tick(ServerLevel mundo, Mob m) {
        if (m instanceof Montaria) return;
        if (cansado(m)) {
            m.getNavigation().stop();
            m.setTarget(null);
            m.setDeltaMovement(0.0D, Math.min(0.0D, m.getDeltaMovement().y), 0.0D);
            if (m.tickCount % 8 == 0) mundo.sendParticles(ParticleTypes.SPLASH, m.getX(), m.getY() + m.getBbHeight(), m.getZ(), 8, m.getBbWidth() * 0.3D, 0.1D, m.getBbWidth() * 0.3D, 0.0D);
            if (m.tickCount % 16 == 0) mundo.sendParticles(ParticleTypes.CLOUD, m.getX(), m.getEyeY(), m.getZ(), 3, 0.3D, 0.1D, 0.3D, 0.01D);
            return;
        }
        if (!montado(m)) return;
        long falta = m.getPersistentData().getLong(MONTADO) - mundo.getGameTime();
        if (!(m.getFirstPassenger() instanceof ServerPlayer p) || falta <= 0L) {
            derrubar(m);
            return;
        }
        if (falta % 20L == 0L) p.displayClientMessage(Alfas.texto("segure", falta / 20L).withStyle(falta <= 100L ? ChatFormatting.RED : ChatFormatting.YELLOW), true);
        guiar(mundo, m, p, falta);
    }

    /** A cabeca segue o olhar do jogador, com uns coices no caminho. */
    private static void guiar(ServerLevel mundo, Mob m, ServerPlayer p, long falta) {
        m.setTarget(null);
        m.getNavigation().stop();
        float giro = Mth.approachDegrees(m.getYRot(), p.getYRot() + Mth.sin(falta * 0.35F) * 14.0F, 11.0F);
        m.setYRot(giro);
        m.yBodyRot = m.yHeadRot = giro;
        Vec3 frente = Vec3.directionFromRotation(0.0F, giro), lado = new Vec3(frente.z, 0.0D, -frente.x);
        double k = Alfas.tamanho(m), passo = 0.24D + 0.05D * k;
        Vec3 rumo = frente.scale(p.zza > 0.0F ? passo : p.zza < 0.0F ? -passo * 0.4D : 0.0D).add(lado.scale(Math.signum(p.xxa) * passo * 0.4D));
        double y = m.getDeltaMovement().y;
        if (m.onGround() && falta % 34L == 0L) y = 0.34D;
        m.setDeltaMovement(rumo.x, y, rumo.z);
        p.fallDistance = 0.0F;
        long agora = mundo.getGameTime();
        if (rumo.horizontalDistance() < passo * 0.8D || m.getPersistentData().getLong(BATEU) > agora) return;

        if (m.tickCount % 4 == 0) mundo.sendParticles(ParticleTypes.CLOUD, m.getX(), m.getY() + 0.1D, m.getZ(), 3, m.getBbWidth() * 0.3D, 0.0D, m.getBbWidth() * 0.3D, 0.0D);
        float dano = (float) m.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F;
        for (LivingEntity e : mundo.getEntitiesOfClass(LivingEntity.class, m.getBoundingBox().inflate(0.5D, 0.0D, 0.5D).move(frente.scale(0.6D)), e -> alvo(e, m, p))) {
            if (!e.hurt(m.damageSources().mobAttack(p), dano)) continue;
            e.push(frente.x * 1.6D, 0.5D, frente.z * 1.6D);
            e.hurtMarked = true;
            machucar(m, p, TROMBADA);
        }
        if (m.horizontalCollision) {
            m.getPersistentData().putLong(BATEU, agora + 16L);
            Vec3 bico = m.position().add(frente.scale(m.getBbWidth() * 0.6D));
            mundo.sendParticles(ParticleTypes.EXPLOSION, bico.x, m.getY() + m.getBbHeight() * 0.5D, bico.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            mundo.playSound(null, m.blockPosition(), Sons.PANCADA.get(), SoundSource.HOSTILE, 1.2F, 0.9F);
            m.setDeltaMovement(-frente.x * 0.5D, 0.3D, -frente.z * 0.5D);
            machucar(m, p, PAREDE);
        }
    }

    /** So monstros e quem estiver atacando o jogador: amigos, moradores e animais nao entram na conta. */
    private static boolean alvo(LivingEntity e, Mob m, ServerPlayer p) {
        return e != m && e != p && e.isAlive() && !e.isAlliedTo(p) && e.invulnerableTime <= 10 && (e instanceof Enemy || e instanceof Mob x && x.getTarget() == p);
    }

    /** O proprio Alfa se fere na batida, e a vitoria conta para quem o guia. */
    private static void machucar(Mob m, ServerPlayer p, float parte) {
        m.setLastHurtByPlayer(p);
        m.invulnerableTime = 0;
        m.hurt(m.damageSources().flyIntoWall(), m.getMaxHealth() * parte);
    }

    static void derrubar(Mob m) {
        m.getPersistentData().remove(MONTADO);
        if (!(m.getFirstPassenger() instanceof ServerPlayer p)) return;
        p.stopRiding();
        Vec3 tras = Vec3.directionFromRotation(0.0F, m.getYRot()).scale(-0.7D);
        p.setDeltaMovement(tras.x, 0.55D, tras.z);
        p.fallDistance = 0.0F;
        p.hurtMarked = true;
        p.displayClientMessage(Alfas.texto("derrubou").withStyle(ChatFormatting.RED), true);
        Alfas.rugir((ServerLevel) m.level(), m);
    }

    private Montada() {}
}
