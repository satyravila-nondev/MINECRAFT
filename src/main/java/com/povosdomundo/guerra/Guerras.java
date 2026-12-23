package com.povosdomundo.guerra;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.povosdomundo.Config;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/**
 * Sorteia, de minuto em minuto, as invasoes (jogador dentro de uma cidade) e as hordas (jogador na superficie, a noite, longe das cidades).
 * So acontecem com quem ja venceu algum Campeao. Para experimentar: /povos invasao [povo] e /povos horda.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Guerras {

    private static final int MINUTO = 1200;
    private static final String NBT_CAMPEAO = "PovosVenceuCampeao";
    private static final List<Ataque> ATAQUES = new ArrayList<>();

    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD) return;
        for (Ataque a : List.copyOf(ATAQUES)) if (a.mundo == mundo) a.tick();
        ATAQUES.removeIf(Ataque::acabou);
        long agora = mundo.getGameTime();
        if (agora % 200 == 0) Baixas.de(mundo).trazerDeVolta(mundo);
        if (agora % MINUTO != 0 || !mundo.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING) || mundo.getDifficulty() == Difficulty.PEACEFUL) return;
        for (ServerPlayer p : mundo.players()) {
            if (p.isSpectator() || p.isCreative() || Config.WAR_NEEDS_CHAMPION.get() && !venceuCampeao(p)) continue;
            Lugar lugar = Lugar.em(mundo, p.blockPosition());
            if (lugar != null) {
                int minutos = Config.INVASION_MINUTES.get();
                if (minutos > 0 && mundo.random.nextInt(minutos) == 0) invadir(mundo, lugar, p.blockPosition(), null);
            } else if (mundo.isNight() && mundo.canSeeSky(p.blockPosition().above())) {
                int minutos = Config.HORDE_MINUTES.get();                 // a noite e metade do tempo: por isso a chance dobra
                if (minutos > 0 && mundo.random.nextInt(Math.max(1, minutos / 2)) == 0) horda(mundo, p.blockPosition());
            }
        }
    }

    /** Comeca uma invasao; povo nulo sorteia entre os inimigos da cidade. Devolve nulo se nao couber agora. */
    @Nullable
    public static Ataque invadir(ServerLevel mundo, Lugar cidade, BlockPos onde, @Nullable Race povo) {
        if (cidade.tipo() == Lugar.Tipo.ARENA || cidade.tipo() == Lugar.Tipo.MORTO || ocupado(onde)) return null;      // a cripta fica debaixo da terra
        if (povo == null) {
            List<Race> inimigos = Aliancas.inimigosDe(Race.valueOf(cidade.tipo().name()));
            if (!mundo.isNight()) inimigos.removeIf(Race::hostil);       // os mortos queimam ao sol
            if (inimigos.isEmpty()) return null;
            povo = inimigos.get(mundo.random.nextInt(inimigos.size()));
        }
        Ataque a = new Ataque(mundo, cidade, povo, onde, Config.INVASION_WAVES.get());
        ATAQUES.add(a);
        return a;
    }

    @Nullable
    public static Ataque horda(ServerLevel mundo, BlockPos onde) {
        if (ocupado(onde)) return null;
        Ataque a = new Ataque(mundo, null, Race.MORTO, onde, 1);
        ATAQUES.add(a);
        return a;
    }

    private static boolean ocupado(BlockPos onde) {
        return ATAQUES.stream().anyMatch(a -> !a.acabou() && a.perto(onde));
    }

    /** Este atacante ainda faz parte de um ataque? Quem sobrou de um mundo fechado no meio da luta nao faz. */
    public static boolean emAtaque(RaceWarrior w) {
        return ATAQUES.stream().anyMatch(a -> !a.acabou() && a.atacantes().contains(w));
    }

    /** A cidade dele, ou a que ele veio socorrer, esta sendo invadida agora: nao e hora de brigar com o jogador. */
    public static boolean defendendo(RaceWarrior w) {
        for (Ataque a : ATAQUES) {
            if (a.cidade == null || a.acabou() || a.mundo != w.level()) continue;
            if (a.reforcos().contains(w) || w.povo() != null && a.cidade.tipo().name().equals(w.povo().name()) && a.perto(w.blockPosition())) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ quem ja venceu um Campeao
    static boolean venceuCampeao(ServerPlayer p) {
        return p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getBoolean(NBT_CAMPEAO) || vencidos(p) > 0;
    }

    private static long vencidos(ServerPlayer p) {
        return Arrays.stream(ChampionType.values()).filter(c -> p.getStats().getValue(Stats.ENTITY_KILLED.get(ModEntities.CHAMPIONS.get(c).get())) > 0).count();
    }

    /** Quantos Campeoes diferentes o mais experiente do grupo ja venceu. */
    static int campeoesVencidos(List<ServerPlayer> grupo) {
        return (int) grupo.stream().mapToLong(Guerras::vencidos).max().orElse(0L);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrer(LivingDeathEvent event) {
        LivingEntity morto = event.getEntity();
        if (!(morto.level() instanceof ServerLevel mundo)) return;
        if (morto instanceof RaceChampion) {
            for (ServerPlayer p : mundo.getPlayers(p -> p.distanceToSqr(morto) < 48.0D * 48.0D)) {      // vale para o grupo todo
                CompoundTag dados = p.getPersistentData(), salvos = dados.getCompound(Player.PERSISTED_NBT_TAG);
                salvos.putBoolean(NBT_CAMPEAO, true);
                dados.put(Player.PERSISTED_NBT_TAG, salvos);
            }
            return;
        }
        for (Ataque a : ATAQUES) {
            if (a.mundo != mundo || a.cidade == null || a.acabou() || !a.perto(morto.blockPosition())) continue;
            Race daCidade = Race.valueOf(a.cidade.tipo().name());
            boolean guarda = morto instanceof RaceWarrior w && w.povo() == daCidade && !w.invasor() && !w.emPatrulha() && w.dono() == null;
            if (guarda || morto instanceof RaceVillager v && v.race() == daCidade) Baixas.de(mundo).anotar(morto, mundo);
        }
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        if (event.getEntity() instanceof RaceWarrior w && w.invasor() && event.getSource().getEntity() instanceof ServerPlayer p) {
            for (Ataque a : ATAQUES) if (a.atacantes().contains(w)) a.ajudou(p);
        }
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ATAQUES.clear();
    }

    public static void encerrarTudo() {
        ATAQUES.forEach(Ataque::encerrar);
        ATAQUES.clear();
    }

    // ------------------------------------------------------------------ comando
    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("povos").requires(c -> c.hasPermission(2))
                .then(Commands.literal("invasao").executes(c -> comandoInvasao(c, null))
                        .then(Commands.argument("povo", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Race.values()).map(r -> r.name().toLowerCase(Locale.ROOT)), b))
                                .executes(c -> comandoInvasao(c, StringArgumentType.getString(c, "povo")))))
                .then(Commands.literal("reputacao").then(Commands.argument("povo", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Race.values()).filter(r -> !r.hostil()).map(Race::getSerializedName), b))
                        .then(Commands.argument("pontos", IntegerArgumentType.integer(Reputacao.MINIMO, Reputacao.MAXIMO)).executes(Guerras::comandoReputacao))))
                .then(Commands.literal("horda").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    return p.serverLevel().dimension() == Level.OVERWORLD && horda(p.serverLevel(), p.blockPosition()) != null ? 1 : recusar(c, "ocupado");
                })));
    }

    private static int comandoInvasao(CommandContext<CommandSourceStack> c, @Nullable String nome) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        Lugar lugar = Lugar.em(p.serverLevel(), p.blockPosition());
        if (lugar == null) return recusar(c, "fora");
        Race povo = null;
        if (nome != null) {
            povo = Arrays.stream(Race.values()).filter(r -> r.name().equalsIgnoreCase(nome)).findFirst().orElse(null);
            if (povo == null || povo.name().equals(lugar.tipo().name())) return recusar(c, "povo");
        }
        return invadir(p.serverLevel(), lugar, p.blockPosition(), povo) != null ? 1 : recusar(c, "ocupado");
    }

    private static int comandoReputacao(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        String nome = StringArgumentType.getString(c, "povo");
        Race povo = Arrays.stream(Race.values()).filter(r -> !r.hostil() && r.name().equalsIgnoreCase(nome)).findFirst().orElse(null);
        if (povo == null) return recusar(c, "povo");
        Reputacao.mudar(p, povo, IntegerArgumentType.getInteger(c, "pontos") - Reputacao.pontos(p, povo), false);
        return 1;
    }

    private static int recusar(CommandContext<CommandSourceStack> c, String motivo) {
        c.getSource().sendFailure(Ataque.texto("comando." + motivo));
        return 0;
    }

    private Guerras() {}
}
