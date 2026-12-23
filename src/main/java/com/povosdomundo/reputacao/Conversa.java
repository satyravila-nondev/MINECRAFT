package com.povosdomundo.reputacao;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Ataque;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** Falar agachado com um morador: dar presente, pedir mediacao ou so perguntar. E o que os amigos e aliados ganham nas trocas. */
public final class Conversa {

    /** O presente de que cada povo gosta. */
    public static ItemStack presente(Race povo) {
        return switch (povo) {
            case GOBLIN -> new ItemStack(Items.GOLD_INGOT, 2);
            case KOBOLD -> new ItemStack(Items.LAPIS_LAZULI, 6);
            case LIZARDFOLK -> new ItemStack(Items.COOKED_SALMON, 3);
            case ANAO -> new ItemStack(Items.HONEY_BOTTLE);
            case ELFO -> new ItemStack(Items.GLOW_BERRIES, 4);
            case ORC -> new ItemStack(Items.COOKED_BEEF, 4);
            default -> new ItemStack(Items.QUARTZ, 6);
        };
    }

    public static void falar(RaceVillager morador, ServerPlayer p, ItemStack naMao) {
        Race povo = morador.race();
        ItemStack gosta = presente(povo);
        if (naMao.is(gosta.getItem())) presentear(morador, p, naMao, gosta.getCount());
        else if (naMao.is(com.povosdomundo.moeda.Moedas.VINTEM.get())) mediar(morador, p, naMao);
        else explicar(p, povo, gosta);
    }

    private static void presentear(RaceVillager morador, ServerPlayer p, ItemStack naMao, int quantos) {
        Race povo = morador.race();
        if (naMao.getCount() < quantos) {
            dizer(p, "presente.pouco", ChatFormatting.GRAY, quantos, naMao.getHoverName());
            return;
        }
        if (!Reputacao.cota(p, "presente_" + Reputacao.chave(povo), ReputacaoConfig.PRESENTES_DIA.get())) {
            dizer(p, "presente.chega", ChatFormatting.GRAY, Ataque.povo(povo));
            return;
        }
        naMao.shrink(quantos);
        int vale = ReputacaoConfig.PRESENTE.get() * (Reputacao.pontos(p, povo) < 0 ? 2 : 1);
        p.serverLevel().sendParticles(ParticleTypes.HEART, morador.getX(), morador.getY(1.1D), morador.getZ(), 5, 0.4D, 0.3D, 0.4D, 0.0D);
        morador.playSound(morador.getNotifyTradeSound(), 1.0F, morador.getVoicePitch());
        dizer(p, "presente.obrigado", ChatFormatting.GREEN, Ataque.povo(povo));
        Reputacao.mudar(p, povo, vale, false);
    }

    /** O povo por quem este pode falar: amigo dele, e o que pior pensa do jogador. */
    @Nullable
    public static Race brigado(ServerPlayer p, Race mediador) {
        Race pior = null;
        for (Race r : Aliancas.amigosDe(mediador)) {
            if (Reputacao.pontos(p, r) < 0 && (pior == null || Reputacao.pontos(p, r) < Reputacao.pontos(p, pior))) pior = r;
        }
        return pior;
    }

    private static void mediar(RaceVillager morador, ServerPlayer p, ItemStack naMao) {
        Race povo = morador.race(), outro = brigado(p, povo);
        int preco = ReputacaoConfig.MEDIACAO_PRECO.get();
        if (Reputacao.nivel(p, povo) == Nivel.INIMIGO) dizer(p, "mediacao.inimigo", ChatFormatting.RED);
        else if (outro == null) dizer(p, "mediacao.ninguem", ChatFormatting.GRAY);
        else if (naMao.getCount() < preco) dizer(p, "mediacao.pouco", ChatFormatting.GRAY, preco, Ataque.povo(outro));
        else if (!Reputacao.cota(p, "mediacao_" + Reputacao.chave(outro), 1)) dizer(p, "mediacao.chega", ChatFormatting.GRAY, Ataque.povo(outro));
        else {
            naMao.shrink(preco);
            morador.playSound(morador.getNotifyTradeSound(), 1.0F, morador.getVoicePitch());
            dizer(p, "mediacao.feita", ChatFormatting.GREEN, Ataque.povo(povo), Ataque.povo(outro));
            Reputacao.mudar(p, outro, ReputacaoConfig.MEDIACAO.get(), false);
        }
    }

    private static void explicar(ServerPlayer p, Race povo, ItemStack gosta) {
        Nivel nivel = Reputacao.nivel(p, povo);
        p.displayClientMessage(Reputacao.texto("fala.nivel", Ataque.povo(povo), nivel.nome().copy().withStyle(s -> s.withColor(nivel.cor)), Reputacao.pontos(p, povo)), false);
        dizer(p, "fala.presente", ChatFormatting.GRAY, gosta.getCount(), gosta.getHoverName());
        Race outro = brigado(p, povo);
        if (outro != null && nivel != Nivel.INIMIGO) dizer(p, "fala.mediacao", ChatFormatting.GRAY, ReputacaoConfig.MEDIACAO_PRECO.get(), Ataque.povo(outro));
    }

    private static void dizer(ServerPlayer p, String chave, ChatFormatting cor, Object... partes) {
        p.displayClientMessage(Reputacao.texto(chave, partes).withStyle(cor), false);
    }

    // ------------------------------------------------------------------ trocas
    /** O preco cai para amigos e aliados. Vale so enquanto a tela de trocas deste jogador esta aberta. */
    public static void descontar(MerchantOffers ofertas, ServerPlayer p, Race povo) {
        int desconto = switch (Reputacao.nivel(p, povo)) {
            case ALIADO -> ReputacaoConfig.DESCONTO_ALIADO.get();
            case AMIGO -> ReputacaoConfig.DESCONTO_AMIGO.get();
            default -> 0;
        };
        for (MerchantOffer o : ofertas) o.setSpecialPriceDiff(povo.hostil() ? 0 : -Math.round(o.getBaseCostA().getCount() * desconto / 100.0F));
    }

    /** So para aliados: a trompa que chama um companheiro e as armaduras prontas do povo. */
    public static List<MerchantOffer> exclusivas(Player p, Race povo) {
        List<MerchantOffer> l = new ArrayList<>();
        if (povo.hostil() || Reputacao.nivel(p, povo) != Nivel.ALIADO) return l;
        ItemStack material = new ItemStack(ModItems.MATERIAIS.get(povo).get(), 4);
        l.add(new MerchantOffer(com.povosdomundo.moeda.Moedas.vintens(24), material.copy(), new ItemStack(ModItems.TROMPAS.get(povo).get()), 1, 10, 0.0F));
        ModItems.PECAS.get(povo).forEach((tipo, peca) -> l.add(new MerchantOffer(com.povosdomundo.moeda.Moedas.vintens(28), material.copy(), new ItemStack(peca.get()), 1, 10, 0.0F)));
        return l;
    }

    private Conversa() {}
}
