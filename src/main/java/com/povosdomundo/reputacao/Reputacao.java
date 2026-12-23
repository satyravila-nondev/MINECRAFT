package com.povosdomundo.reputacao;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Ataque;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;

/**
 * A reputacao do jogador com cada povo. Fica gravada no proprio jogador e sobrevive a morte.
 * Os mortos-vivos ficam de fora: sao inimigos de todos.
 */
public final class Reputacao {

    public static final int MINIMO = -100, MAXIMO = 100;
    private static final String PONTOS = "PovosReputacao", HOJE = "PovosReputacaoHoje", BRIGA = "PovosBriga";
    /** Por quanto tempo o povo nao aceita tregua depois de apanhar; se apanhou durante uma, bem mais. */
    private static final int LEMBRA = 1200, LEMBRA_TRAICAO = 6000;

    /** Uma caixa de dados do jogador que sobrevive a morte. */
    public static CompoundTag caixa(Player p, String nome) {
        CompoundTag dados = p.getPersistentData();
        if (!dados.contains(Player.PERSISTED_NBT_TAG, Tag.TAG_COMPOUND)) dados.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag salvos = dados.getCompound(Player.PERSISTED_NBT_TAG);
        if (!salvos.contains(nome, Tag.TAG_COMPOUND)) salvos.put(nome, new CompoundTag());
        return salvos.getCompound(nome);
    }

    static String chave(Race povo) {
        return povo.name().toLowerCase(Locale.ROOT);
    }

    public static int pontos(Player p, Race povo) {
        return caixa(p, PONTOS).getInt(chave(povo));
    }

    /** So no servidor. */
    public static Nivel nivel(Player p, Race povo) {
        return povo.hostil() ? Nivel.INIMIGO : nivel(pontos(p, povo));
    }

    public static Nivel nivel(int pontos) {
        return Nivel.de(pontos, ReputacaoConfig.INIMIGO.get(), ReputacaoConfig.AMIGO.get(), ReputacaoConfig.ALIADO.get());
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("reputacao.povosdomundo." + chave, partes);
    }

    // ------------------------------------------------------------------ mudar
    /** Soma (ou tira) pontos e mostra a barra. espalhar: os amigos do povo tambem gostam, e os inimigos nao. */
    public static void mudar(ServerPlayer p, Race povo, int quanto, boolean espalhar) {
        if (povo.hostil() || quanto == 0) return;
        gravar(p, povo, pontos(p, povo) + quanto, true);
        if (espalhar && quanto > 0) {
            int ganho = Math.round(quanto * ReputacaoConfig.PARTE_AMIGOS.get() / 100.0F), perda = Math.round(quanto * ReputacaoConfig.PARTE_INIMIGOS.get() / 100.0F);
            int limite = Math.min(0, ReputacaoConfig.INIMIGO.get() + 10);
            for (Race r : Race.values()) {
                if (r.hostil() || r == povo) continue;
                int antes = pontos(p, r);
                if (Aliancas.amigos(povo, r)) gravar(p, r, antes + ganho, false);
                else if (Aliancas.inimigos(povo, r)) gravar(p, r, Math.max(Math.min(antes, limite), antes - perda), false);
            }
        }
        Rede.estado(p);
    }

    public static void gravar(ServerPlayer p, Race povo, int pontos, boolean mostrar) {
        int antes = pontos(p, povo), agora = Mth.clamp(pontos, MINIMO, MAXIMO);
        if (antes == agora) return;
        caixa(p, PONTOS).putInt(chave(povo), agora);
        if (mostrar) Rede.mudou(p, povo, antes, agora);
        Nivel velho = nivel(antes), novo = nivel(agora);
        if (velho == novo) return;
        boolean subiu = novo.ordinal() > velho.ordinal();
        p.displayClientMessage(texto(subiu ? "subiu" : "desceu", Ataque.povo(povo), novo.nome().copy().withStyle(s -> s.withColor(novo.cor)))
                .append(" ").append(texto("nivel." + novo.name().toLowerCase(Locale.ROOT) + ".explica").withStyle(ChatFormatting.GRAY)), false);
        if (novo.ordinal() >= Nivel.AMIGO.ordinal()) com.povosdomundo.ferramentas.Aprendizado.ensinar(p, povo);
        p.level().playSound(null, p.blockPosition(), subiu ? SoundEvents.PLAYER_LEVELUP : SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.8F, subiu ? 1.2F : 0.6F);
    }

    // ------------------------------------------------------------------ limites por dia
    static long dia(Player p) {
        return p.level().getDayTime() / 24000L;
    }

    /** Verdadeiro, e gasta uma vez, se isto ainda conta hoje. */
    public static boolean cota(Player p, String oque, int porDia) {
        CompoundTag hoje = caixa(p, HOJE);
        if (hoje.getLong("Dia") != dia(p)) {
            for (String k : java.util.List.copyOf(hoje.getAllKeys())) hoje.remove(k);
            hoje.putLong("Dia", dia(p));
        }
        int usado = hoje.getInt(oque);
        if (usado >= porDia) return false;
        hoje.putInt(oque, usado + 1);
        return true;
    }

    public static boolean contarTroca(Player p, Race povo) {
        return !povo.hostil() && cota(p, "troca_" + chave(povo), ReputacaoConfig.TROCAS_DIA.get());
    }

    // ------------------------------------------------------------------ paz e briga
    /** O jogador bateu em alguem do povo: acaba qualquer tregua com ele. */
    static void brigar(ServerPlayer p, Race povo) {
        boolean traicao = p.hasEffect(ModItems.TREGUA.get());
        if (traicao) {
            p.removeEffect(ModItems.TREGUA.get());
            p.displayClientMessage(texto("bandeira.quebrada").withStyle(ChatFormatting.RED), true);
        }
        CompoundTag brigas = caixa(p, BRIGA);
        brigas.putLong(chave(povo), Math.max(brigas.getLong(chave(povo)), p.level().getGameTime() + (traicao ? LEMBRA_TRAICAO : LEMBRA)));
    }

    /** O povo ainda esta com raiva por ter apanhado ha pouco. */
    public static boolean brigou(Player p, Race povo) {
        return caixa(p, BRIGA).getLong(chave(povo)) > p.level().getGameTime();
    }

    /** Ninguem deste povo ataca o jogador agora: tregua da bandeira ou area neutra do quadro de recompensas. */
    public static boolean emPaz(Player p, Race povo) {
        return (p.hasEffect(ModItems.TREGUA.get()) || Quadros.areaNeutra(p)) && !brigou(p, povo);
    }

    private Reputacao() {}
}
