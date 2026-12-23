package com.povosdomundo.ferramentas;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Os valores das ferramentas dos povos, na secao "ferramentas" da config. */
public final class FerramentasConfig {

    public static BooleanValue PRECISA_APRENDER;
    public static IntValue BONECO_SEGUNDOS, BONECO_RAIO, ECO_RAIO, ECO_SEGUNDOS, ECO_ESPERA, CORDA_ALCANCE, TREPADEIRA_TAMANHO, TREPADEIRA_SEGUNDOS, BOLEADEIRA_SEGUNDOS, MAPA_MINIMO, MAPA_MAXIMO;
    public static DoubleValue BONECO_EXPLOSAO, MARRETA_VELOCIDADE, MAPA_CHANCE;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Uma ferramenta por povo").push("ferramentas");
        PRECISA_APRENDER = b.comment("So quem e Amigo do povo consegue montar a ferramenta dele. A Pa do Coveiro se aprende negociando com um coveiro").define("precisa_aprender", true);
        BONECO_SEGUNDOS = b.comment("Boneco de Sucata: quanto dura, chamando os monstros").defineInRange("boneco_segundos", 45, 5, 600);
        BONECO_RAIO = b.comment("De quantos blocos os monstros o escutam").defineInRange("boneco_raio", 18, 4, 48);
        BONECO_EXPLOSAO = b.comment("Forca da explosao quando ele quebra. Um creeper tem 3. Nunca quebra blocos").defineInRange("boneco_explosao", 2.5D, 0.0D, 8.0D);
        ECO_RAIO = b.comment("Picareta do Eco: ate quantos blocos ela mostra minerios").defineInRange("eco_raio", 10, 2, 24);
        ECO_SEGUNDOS = b.comment("Por quanto tempo eles brilham").defineInRange("eco_segundos", 5, 1, 60);
        ECO_ESPERA = b.comment("Segundos ate poder usar de novo").defineInRange("eco_espera", 15, 0, 600);
        CORDA_ALCANCE = b.comment("Arpao de Corda e Arpeu de Prisma: comprimento da corda").defineInRange("corda_alcance", 24, 6, 48);
        MARRETA_VELOCIDADE = b.comment("Marreta de Tunel: velocidade ao cavar 3x3, comparada com uma picareta comum").defineInRange("marreta_velocidade", 0.4D, 0.05D, 1.0D);
        TREPADEIRA_TAMANHO = b.comment("Semente Trepadeira: quantos blocos ela cresce").defineInRange("trepadeira_tamanho", 12, 2, 12);
        TREPADEIRA_SEGUNDOS = b.comment("Quanto dura antes de murchar").defineInRange("trepadeira_segundos", 60, 5, 3600);
        BOLEADEIRA_SEGUNDOS = b.comment("Boleadeira: por quanto tempo prende as pernas do alvo").defineInRange("boleadeira_segundos", 5, 1, 60);
        MAPA_CHANCE = b.comment("Chance de um guerreiro morto-vivo deixar um Mapa-Charada").defineInRange("mapa_chance", 0.05D, 0.0D, 1.0D);
        MAPA_MINIMO = b.comment("A que distancia de onde o mapa foi aberto fica o tesouro, em blocos").defineInRange("mapa_distancia_minima", 150, 32, 5000);
        MAPA_MAXIMO = b.defineInRange("mapa_distancia_maxima", 450, 64, 10000);
        b.pop();
    }

    private FerramentasConfig() {}
}
