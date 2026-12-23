package com.povosdomundo.covil;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Quando cada Guardiao volta, quem espera por ele e quantas vezes ele ja caiu neste mundo.
 * Conta pelo relogio do jogo, que so anda com o mundo aberto.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Covis extends SavedData {

    private static final String ARQUIVO = PovosDoMundo.MOD_ID + "_covis";

    /** volta: relogio do jogo em que ele renasce. avisar: quem lutou e ainda nao soube que ele voltou. */
    private static final class Espera {
        private long volta;
        private final Set<UUID> avisar = new HashSet<>();
    }

    private final Map<BlockPos, Espera> covis = new HashMap<>();
    private int vitorias = 0;

    public static Covis de(ServerLevel mundo) {
        return mundo.getDataStorage().computeIfAbsent(Covis::ler, Covis::new, ARQUIVO);
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("covil.povosdomundo." + chave, partes);
    }

    // ------------------------------------------------------------------ relogio
    public static long espera() {
        return CovilConfig.RENASCE_MINUTOS.get() * 1200L;
    }

    /** Ticks que faltam para ele renascer neste covil; zero se ja pode. */
    public long falta(ServerLevel mundo, BlockPos ninho) {
        Espera c = covis.get(ninho);
        return c == null ? 0L : Math.max(0L, c.volta - mundo.getGameTime());
    }

    public int vitorias() {
        return vitorias;
    }

    /** Caiu: comeca a contagem, e quem lutou sera avisado no fim dela. */
    public void caiu(ServerLevel mundo, BlockPos ninho, List<ServerPlayer> quem) {
        Espera c = covis.computeIfAbsent(ninho.immutable(), k -> new Espera());
        c.volta = mundo.getGameTime() + espera();
        c.avisar.clear();
        for (ServerPlayer p : quem) {
            c.avisar.add(p.getUUID());
            p.sendSystemMessage(texto("caiu", tempo(espera())).withStyle(ChatFormatting.GOLD));
        }
        vitorias++;
        setDirty();
    }

    /** Encurta a espera deste covil. */
    public void adiantar(BlockPos ninho, long ticks) {
        Espera c = covis.get(ninho);
        if (c == null) return;
        c.volta -= ticks;
        setDirty();
    }

    /** "1 h 20 min", "12 min" ou "40 s". */
    public static String tempo(long ticks) {
        long s = (ticks + 19L) / 20L, min = (s + 59L) / 60L;
        if (s < 60L) return s + " s";
        if (min < 60L) return min + " min";
        return min % 60L == 0L ? min / 60L + " h" : min / 60L + " h " + min % 60L + " min";
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD || mundo.getGameTime() % 40L != 0L) return;
        de(mundo).avisar(mundo);
    }

    /** Quem estiver fora do jogo recebe o aviso quando voltar. */
    private void avisar(ServerLevel mundo) {
        covis.forEach((ninho, c) -> {
            if (c.avisar.isEmpty() || c.volta > mundo.getGameTime()) return;
            for (ServerPlayer p : mundo.getServer().getPlayerList().getPlayers()) {
                if (!c.avisar.remove(p.getUUID())) continue;
                setDirty();
                p.sendSystemMessage(texto("voltou", ninho.getX(), ninho.getY(), ninho.getZ()).withStyle(ChatFormatting.GOLD));
                p.displayClientMessage(texto("voltou.curto").withStyle(ChatFormatting.GOLD), true);
                p.playNotifySound(Sons.Voz.GUARDIAO.ambiente(), SoundSource.HOSTILE, 0.7F, 0.7F);
            }
        });
    }

    // ------------------------------------------------------------------ gravacao
    private static Covis ler(CompoundTag t) {
        Covis r = new Covis();
        r.vitorias = t.getInt("Vitorias");
        for (Tag x : t.getList("Covis", Tag.TAG_COMPOUND)) {
            CompoundTag n = (CompoundTag) x;
            Espera c = new Espera();
            c.volta = n.getLong("Volta");
            for (Tag u : n.getList("Avisar", Tag.TAG_INT_ARRAY)) c.avisar.add(NbtUtils.loadUUID(u));
            r.covis.put(NbtUtils.readBlockPos(n.getCompound("Ninho")), c);
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag t) {
        t.putInt("Vitorias", vitorias);
        ListTag l = new ListTag();
        covis.forEach((ninho, c) -> {
            CompoundTag n = new CompoundTag();
            n.put("Ninho", NbtUtils.writeBlockPos(ninho));
            n.putLong("Volta", c.volta);
            ListTag quem = new ListTag();
            c.avisar.forEach(u -> quem.add(NbtUtils.createUUID(u)));
            n.put("Avisar", quem);
            l.add(n);
        });
        t.put("Covis", l);
        return t;
    }
}
