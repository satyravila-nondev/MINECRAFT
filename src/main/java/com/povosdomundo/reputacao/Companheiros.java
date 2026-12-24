package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Nomes;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.portal.Arena;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * O guerreiro que anda com um aliado do povo. Um por jogador, chamado pela trompa. Segue, defende e ataca quem o jogador atacar.
 * Vai embora se o jogador sair do mundo, trocar de dimensao ou deixar de ser aliado.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Companheiros {

    private static final String ESPERA = "PovosCompanheiroEspera", ATE = "Ate";
    private static final double VIDA = 1.5D, LONGE = 22.0D;
    private static final int SEM_DONO = 100;
    private static final Map<UUID, RaceWarrior> ATIVOS = new HashMap<>();

    @Nullable
    public static RaceWarrior de(ServerPlayer p) {
        RaceWarrior w = ATIVOS.get(p.getUUID());
        return w != null && w.isAlive() && !w.isRemoved() ? w : null;
    }

    /** Toque da trompa: chama, ou traz para perto quem ja esta por ai. Devolve se deu certo. */
    public static boolean chamar(ServerPlayer p, Race povo) {
        if (Reputacao.nivel(p, povo) != Nivel.ALIADO) return recusar(p, "trompa.nao_aliado", Ataque.povo(povo));
        if (p.level().dimension() == Arena.DIMENSAO) return recusar(p, "trompa.arena");
        RaceWarrior atual = de(p);
        if (atual != null && atual.level() == p.level() && atual.povo() == povo) {
            return trazer(atual, p) || recusar(p, "trompa.sem_lugar");
        }
        long falta = Reputacao.caixa(p, ESPERA).getLong(ATE) - p.level().getGameTime();
        if (falta > 0) return recusar(p, "trompa.espera", (falta + 1199) / 1200);
        List<WarriorType> classes = new ArrayList<>();
        for (WarriorType w : WarriorType.values()) if (w.race == povo && w.style != WarriorType.Style.MAGIC) classes.add(w);      // frasco de magia acerta o dono tambem
        ServerLevel mundo = p.serverLevel();
        RaceWarrior novo = ModEntities.WARRIORS.get(classes.get(mundo.random.nextInt(classes.size()))).get().create(mundo);
        if (novo == null || !trazer(novo, p)) return recusar(p, "trompa.sem_lugar");
        if (atual != null) dispensar(atual);
        novo.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(p.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        novo.acompanhar(p.getUUID());
        novo.setPersistenceRequired();
        novo.getPersistentData().putBoolean(RaceWarrior.NBT_ERGUIDO, true);          // nao deixa itens nem experiencia
        novo.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        AttributeInstance vida = novo.getAttribute(Attributes.MAX_HEALTH);
        if (vida != null) vida.setBaseValue(vida.getBaseValue() * VIDA);
        novo.setHealth(novo.getMaxHealth());
        novo.setCustomName(Component.literal(Nomes.sortear(p.server, povo, mundo.random)).withStyle(ChatFormatting.GREEN));
        mundo.addFreshEntity(novo);
        ATIVOS.put(p.getUUID(), novo);
        mundo.playSound(null, p.blockPosition(), Sons.TROMPA_INVASAO.get(), SoundSource.PLAYERS, 1.0F, 1.35F);
        mundo.sendParticles(ParticleTypes.CLOUD, novo.getX(), novo.getY(0.3D), novo.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.02D);
        return true;
    }

    private static boolean recusar(ServerPlayer p, String motivo, Object... partes) {
        p.displayClientMessage(Reputacao.texto(motivo, partes).withStyle(ChatFormatting.RED), true);
        return false;
    }

    public static void dispensar(RaceWarrior w) {
        if (w.level() instanceof ServerLevel mundo) mundo.sendParticles(ParticleTypes.POOF, w.getX(), w.getY(0.5D), w.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        ATIVOS.values().remove(w);
        w.discard();
    }

    /** Coloca o companheiro no chao firme mais perto do dono. */
    static boolean trazer(RaceWarrior w, ServerPlayer p) {
        ServerLevel mundo = p.serverLevel();
        for (int i = 0; i < 40; i++) {
            BlockPos pos = BlockPos.containing(p.getX(), p.getY(), p.getZ()).offset(mundo.random.nextInt(7) - 3, mundo.random.nextInt(4) - 2, mundo.random.nextInt(7) - 3);
            if (!mundo.getBlockState(pos.below()).isSolid() || !mundo.getFluidState(pos).isEmpty() || pos.closerToCenterThan(p.position(), 1.3D)
                    || !mundo.noCollision(w.getType().getAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D))) continue;
            w.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, p.getYRot(), 0.0F);
            w.getNavigation().stop();
            return true;
        }
        return false;
    }

    /** Chamado pelo proprio guerreiro, a cada tick no servidor. */
    public static void acompanhar(RaceWarrior w) {
        if (w.tickCount % 10 != 0) return;
        ServerPlayer dono = w.level().getPlayerByUUID(w.dono()) instanceof ServerPlayer p ? p : null;
        if (dono == null) {
            if (w.semDono(10) > SEM_DONO) dispensar(w);
            return;
        }
        w.semDono(0);
        RaceWarrior outro = ATIVOS.putIfAbsent(dono.getUUID(), w);
        if (outro != null && outro != w) {
            if (de(dono) != null) {
                dispensar(w);
                return;
            }
            ATIVOS.put(dono.getUUID(), w);
        }
        if (w.tickCount % 100 == 0 && Reputacao.nivel(dono, w.povo()) != Nivel.ALIADO) {
            dono.displayClientMessage(Reputacao.texto("companheiro.foi_embora").withStyle(ChatFormatting.GRAY), false);
            dispensar(w);
            return;
        }
        if (w.distanceToSqr(dono) > LONGE * LONGE && dono.onGround() && trazer(w, dono)) w.setTarget(null);
        if (w.getTarget() == null && w.tickCount % 40 == 0 && w.getHealth() < w.getMaxHealth()) w.heal(1.0F);
    }

    static void morreu(RaceWarrior w, ServerLevel mundo) {
        ATIVOS.values().remove(w);
        if (!(mundo.getPlayerByUUID(w.dono()) instanceof ServerPlayer dono)) return;
        Reputacao.caixa(dono, ESPERA).putLong(ATE, mundo.getGameTime() + ReputacaoConfig.COMPANHEIRO_MINUTOS.get() * 1200L);
        dono.displayClientMessage(Reputacao.texto("companheiro.morreu", w.getDisplayName(), ReputacaoConfig.COMPANHEIRO_MINUTOS.get()).withStyle(ChatFormatting.RED), false);
    }

    static void atacar(ServerPlayer dono, LivingEntity alvo) {
        Contratados.atacar(dono, alvo);
        RaceWarrior w = de(dono);
        if (w != null && alvo != w && alvo.isAlive() && w.level() == alvo.level() && w.getTarget() == null && w.canAttack(alvo)) w.setTarget(alvo);
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ATIVOS.clear();
    }

    private Companheiros() {}
}
