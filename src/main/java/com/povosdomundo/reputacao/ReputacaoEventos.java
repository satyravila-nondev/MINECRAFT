package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Guerras;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** O que o jogador faz e muda a reputacao, e quem corre para ajudar um amigo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ReputacaoEventos {

    private static final String PROVOCADO = "povos_provocado";
    private static final double SOCORRO = 20.0D;

    /** Jogadores e quem luta ao lado deles nao se ferem. */
    @SubscribeEvent
    public static void aoAtacar(LivingAttackEvent event) {
        LivingEntity ferido = event.getEntity();
        if (ferido.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity quem)) return;
        if (acompanha(quem) && (ferido instanceof Player || acompanha(ferido)) || quem instanceof Player && acompanha(ferido)) event.setCanceled(true);
    }

    private static boolean acompanha(LivingEntity e) {
        return e instanceof RaceWarrior w && w.dono() != null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoFerir(LivingHurtEvent event) {
        LivingEntity ferido = event.getEntity();
        if (ferido.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity quem) || quem == ferido) return;
        if (quem instanceof ServerPlayer p && !p.isCreative()) bateu(p, ferido);
        if (ferido instanceof ServerPlayer p && !(quem instanceof Player)) socorrer(p, quem);
        if (quem instanceof RaceWarrior w && w.dono() != null && w.level().getPlayerByUUID(w.dono()) instanceof ServerPlayer dono) ferido.setLastHurtByPlayer(dono);      // a vitoria dele e do dono
        Contratados.chamarAtencao(ferido, quem);
    }

    private static void bateu(ServerPlayer p, LivingEntity ferido) {
        boolean novaBriga = ferido.getLastHurtByMob() != p;
        if (ferido instanceof RaceVillager v) {
            if (v.race().hostil()) return;
            Reputacao.brigar(p, v.race());
            if (novaBriga) Reputacao.mudar(p, v.race(), -ReputacaoConfig.FERIR_MORADOR.get(), false);
            return;
        }
        if (ferido instanceof RaceWarrior w && conta(w)) {
            if (Guerras.defendendo(w)) return;                                 // golpe perdido no meio da defesa da cidade
            Reputacao.brigar(p, w.povo());
            if (novaBriga && !(w instanceof RaceChampion) && w.getTarget() != p) {
                w.getPersistentData().putUUID(PROVOCADO, p.getUUID());
                Reputacao.mudar(p, w.povo(), -ReputacaoConfig.FERIR_GUERREIRO.get(), false);
            }
        }
        if (!(ferido instanceof OwnableEntity dele && p.getUUID().equals(dele.getOwnerUUID()))) Companheiros.atacar(p, ferido);
    }

    /** Guerreiro que representa o povo dele: nao e morto-vivo, invasor nem companheiro. */
    private static boolean conta(RaceWarrior w) {
        return w.povo() != null && !w.povo().hostil() && !w.invasor() && w.dono() == null && !com.povosdomundo.rival.Rivais.rival(w);
    }

    /** Guardas de povos amigos e o companheiro atacam quem feriu o jogador. */
    private static void socorrer(ServerPlayer p, LivingEntity quem) {
        Companheiros.atacar(p, quem);
        for (RaceWarrior w : p.level().getEntitiesOfClass(RaceWarrior.class, p.getBoundingBox().inflate(SOCORRO, 8.0D, SOCORRO), w -> w.isAlive() && w != quem && conta(w))) {
            if (w.getTarget() == null && !(w instanceof RaceChampion) && Reputacao.nivel(p, w.povo()).ordinal() >= Nivel.AMIGO.ordinal() && w.canAttack(quem)) w.setTarget(quem);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrer(LivingDeathEvent event) {
        LivingEntity morto = event.getEntity();
        if (!(morto.level() instanceof ServerLevel mundo)) return;
        if (morto instanceof RaceWarrior w && w.dono() != null) {
            if (w.contrato() != null) Contratados.morreu(w, mundo);
            else Companheiros.morreu(w, mundo);
            return;
        }
        ServerPlayer p = event.getSource().getEntity() instanceof ServerPlayer eu ? eu
                : event.getSource().getEntity() instanceof RaceWarrior c && c.dono() != null && mundo.getPlayerByUUID(c.dono()) instanceof ServerPlayer dono ? dono : null;
        if (p == null || p == morto || p.isCreative()) return;
        for (Missao m : Missao.contarCaca(p, morto)) {
            p.displayClientMessage(Reputacao.texto(m.feito() >= m.quantos() ? "missao.pronta" : "missao.andou", m.nomeDoAlvo(), m.feito(), m.quantos()), true);
            Rede.estado(p);
        }
        if (morto instanceof RaceVillager v) {
            Reputacao.mudar(p, v.race(), -ReputacaoConfig.MATAR_MORADOR.get(), false);
        } else if (morto instanceof RaceWarrior w && conta(w) && !(w instanceof RaceChampion)) {
            // quem ja e inimigo nao afunda mais por se defender
            boolean provocou = w.getPersistentData().hasUUID(PROVOCADO) && w.getPersistentData().getUUID(PROVOCADO).equals(p.getUUID());
            if (provocou || Reputacao.nivel(p, w.povo()) != Nivel.INIMIGO) Reputacao.mudar(p, w.povo(), -ReputacaoConfig.MATAR_GUERREIRO.get(), false);
        }
        limpouCidade(p, morto, mundo);
    }

    private static void limpouCidade(ServerPlayer p, LivingEntity morto, ServerLevel mundo) {
        if (!(morto instanceof Enemy) && !(morto instanceof RaceWarrior)) return;
        Lugar lugar = Lugar.em(mundo, morto.blockPosition());
        if (lugar == null || lugar.tipo() == Lugar.Tipo.ARENA || lugar.tipo() == Lugar.Tipo.MORTO) return;
        Race povo = Race.valueOf(lugar.tipo().name());
        if (morto instanceof RaceWarrior w && !Aliancas.inimigos(w.povo(), povo)) return;
        if (Reputacao.cota(p, "monstro_" + Reputacao.chave(povo), ReputacaoConfig.MONSTROS_DIA.get())) Reputacao.mudar(p, povo, ReputacaoConfig.MONSTRO.get(), false);
    }

    // ------------------------------------------------------------------ manter a tela do jogador em dia
    @SubscribeEvent
    public static void aoEntrar(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Rede.estado(p);
    }

    @SubscribeEvent
    public static void aoRenascer(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) Rede.estado(p);
    }

    private ReputacaoEventos() {}
}
