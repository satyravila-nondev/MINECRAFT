package com.povosdomundo.reputacao;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Todos os valores da reputacao, na secao "reputacao" da config. A reputacao com cada povo vai de -100 a 100. */
public final class ReputacaoConfig {

    public static IntValue INIMIGO, AMIGO, ALIADO;
    public static IntValue DEFESA, MISSAO_ENTREGA, MISSAO_CACA, MISSAO_RARA, PRESENTE, PRESENTES_DIA, TROCA, TROCAS_DIA, MONSTRO, MONSTROS_DIA, MEDIACAO, MEDIACAO_PRECO;
    public static IntValue FERIR_GUERREIRO, MATAR_GUERREIRO, FERIR_MORADOR, MATAR_MORADOR;
    public static IntValue PARTE_AMIGOS, PARTE_INIMIGOS;
    public static IntValue DESCONTO_AMIGO, DESCONTO_ALIADO, BANDEIRA_SEGUNDOS, AREA_NEUTRA, COMPANHEIRO_MINUTOS;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Reputacao do jogador com cada povo, de -100 a 100").push("reputacao");
        INIMIGO = b.comment("Deste valor para baixo o povo e inimigo: os guerreiros atacam e ninguem negocia").defineInRange("nivel_inimigo", -30, -99, -1);
        AMIGO = b.comment("Deste valor para cima: desconto, e os guardas defendem o jogador").defineInRange("nivel_amigo", 30, 1, 98);
        ALIADO = b.comment("Deste valor para cima: mais desconto, itens exclusivos e companheiro").defineInRange("nivel_aliado", 70, 2, 100);

        DEFESA = pontos(b, "defender_cidade", 25, "Ajudar a defender a cidade ate o fim da invasao");
        MISSAO_ENTREGA = pontos(b, "missao_entrega", 5, "Missao do quadro: entregar itens comuns");
        MISSAO_CACA = pontos(b, "missao_caca", 6, "Missao do quadro: cacar");
        MISSAO_RARA = pontos(b, "missao_rara", 8, "Missao do quadro: entregar itens raros ou de outro povo");
        PRESENTE = pontos(b, "presente", 3, "Presente dado a um morador. Vale o dobro enquanto a reputacao for negativa");
        PRESENTES_DIA = pontos(b, "presentes_por_dia", 3, "Quantos presentes por dia contam, em cada povo");
        TROCA = pontos(b, "troca", 1, "Cada troca com um morador");
        TROCAS_DIA = pontos(b, "trocas_por_dia", 5, "Quantas trocas por dia contam, em cada povo");
        MONSTRO = pontos(b, "monstro_na_cidade", 1, "Matar um monstro ou inimigo do povo dentro da cidade");
        MONSTROS_DIA = pontos(b, "monstros_por_dia", 10, "Quantos monstros por dia contam, em cada povo");
        MEDIACAO = pontos(b, "mediacao", 10, "Pedir a um povo amigo que fale com um povo com quem a reputacao e negativa, uma vez por dia");
        MEDIACAO_PRECO = b.comment("Esmeraldas pedidas pela mediacao").defineInRange("mediacao_esmeraldas", 12, 1, 64);

        FERIR_GUERREIRO = pontos(b, "perde_ferir_guerreiro", 1, "Comecar briga com um guerreiro. Bater mais vezes na mesma briga nao conta de novo");
        MATAR_GUERREIRO = pontos(b, "perde_matar_guerreiro", 5, "Matar um guerreiro. Campeoes nao contam: e um duelo de honra");
        FERIR_MORADOR = pontos(b, "perde_ferir_morador", 5, "Bater em um morador");
        MATAR_MORADOR = pontos(b, "perde_matar_morador", 20, "Matar um morador");
        PARTE_AMIGOS = b.comment("Defesa e missoes: quanto por cento os amigos do povo tambem dao").defineInRange("amigos_por_cento", 25, 0, 100);
        PARTE_INIMIGOS = b.comment("Defesa e missoes: quanto por cento os inimigos do povo tiram. Isto nunca torna um povo inimigo sozinho").defineInRange("inimigos_por_cento", 20, 0, 100);

        DESCONTO_AMIGO = b.comment("Desconto dos moradores, em por cento").defineInRange("desconto_amigo", 20, 0, 90);
        DESCONTO_ALIADO = b.defineInRange("desconto_aliado", 30, 0, 90);
        BANDEIRA_SEGUNDOS = b.comment("Quanto dura a tregua da Bandeira de Paz").defineInRange("bandeira_segundos", 15, 1, 600);
        AREA_NEUTRA = b.comment("Raio, em blocos, da area neutra em volta do quadro de recompensas").defineInRange("area_neutra", 16, 0, 64);
        COMPANHEIRO_MINUTOS = b.comment("Quanto esperar para chamar outro companheiro depois que um morre").defineInRange("companheiro_espera_minutos", 10, 0, 600);
        b.pop();
    }

    private static IntValue pontos(ForgeConfigSpec.Builder b, String nome, int padrao, String explica) {
        return b.comment(explica).defineInRange(nome, padrao, 0, 100);
    }

    private ReputacaoConfig() {}
}
