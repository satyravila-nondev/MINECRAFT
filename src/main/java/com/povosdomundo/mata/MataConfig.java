package com.povosdomundo.mata;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Os valores dos guardioes da mata, na secao "mata" da config. */
public final class MataConfig {

    public static DoubleValue ILHA_VELOCIDADE, ILHA_PACIENCIA, CACA_PASSA, CURUPIRA_VIDA, CURUPIRA_DANO, BOITATA_VIDA, BOITATA_DANO, FRUTO_MONTARIA, FRUTO_COMPANHEIRO, FRUTO_INIMIGO;
    public static IntValue ILHA_ALCANCE, CACA_ASSOBIO, CACA_PEGADAS, CACA_SUMIR, CACA_CURUPIRA, CACA_OFERTA, CACA_RESPEITO, ASSOBIO_SEGUNDOS, ASSOBIO_DESCANSO, FRUTO_DIAS, FRUTO_SEGUNDOS;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Guardioes da mata").push("mata");
        ILHA_VELOCIDADE = b.comment("Casco-Ilha: blocos que ela anda por segundo").defineInRange("ilha_velocidade", 0.9D, 0.0D, 4.0D);
        ILHA_PACIENCIA = b.comment("Quanto dano o casco aguenta antes de ela se sacudir e derrubar todo mundo. Picareta conta o triplo").defineInRange("ilha_paciencia", 30.0D, 1.0D, 10000.0D);
        ILHA_ALCANCE = b.comment("Do alto dela, cidades ate esta distancia entram no mapa, em blocos").defineInRange("ilha_alcance", 1500, 100, 6000);
        FRUTO_DIAS = b.comment("Fruto do Colosso: dias do jogo ate nascer outro").defineInRange("fruto_dias", 7, 0, 1000);
        FRUTO_MONTARIA = b.comment("Tamanho a que uma montaria domada chega, para sempre").defineInRange("fruto_montaria", 1.5D, 1.1D, 4.0D);
        FRUTO_COMPANHEIRO = b.comment("Tamanho do guerreiro companheiro").defineInRange("fruto_companheiro", 2.0D, 1.1D, 4.0D);
        FRUTO_SEGUNDOS = b.comment("Por quanto tempo o companheiro fica gigante").defineInRange("fruto_segundos", 60, 5, 3600);
        FRUTO_INIMIGO = b.comment("Tamanho de um inimigo que come o fruto. O premio cresce na mesma medida").defineInRange("fruto_inimigo", 2.0D, 1.1D, 4.0D);
        CACA_ASSOBIO = b.comment("Curupira: bichos mortos na mesma mata (256x256 blocos) ate o primeiro assobio. Filhote vale 2; bicho criado por jogador nao conta").defineInRange("caca_assobio", 5, 1, 1000);
        CACA_PEGADAS = b.comment("... ate as pegadas que enganam").defineInRange("caca_pegadas", 8, 1, 1000);
        CACA_SUMIR = b.comment("... ate os bichos se esconderem").defineInRange("caca_sumir", 11, 1, 1000);
        CACA_CURUPIRA = b.comment("... ate ele aparecer").defineInRange("caca_curupira", 14, 1, 1000);
        CACA_PASSA = b.comment("Quantos pontos a mata esquece por dia do jogo").defineInRange("caca_passa", 6.0D, 0.0D, 1000.0D);
        CACA_OFERTA = b.comment("Quantos pontos uma oferenda apaga").defineInRange("caca_oferta", 7, 1, 1000);
        CACA_RESPEITO = b.comment("Quanto respeito e preciso para ganhar o Assobio. Um dia na mata sem cacar vale 1, cada muda plantada vale 0,2 (ate 5 por dia)").defineInRange("caca_respeito", 4, 1, 1000);
        CURUPIRA_VIDA = b.comment("Vida do Curupira").defineInRange("curupira_vida", 80.0D, 1.0D, 1024.0D);
        CURUPIRA_DANO = b.comment("Dano do Curupira").defineInRange("curupira_dano", 6.0D, 0.0D, 1000.0D);
        ASSOBIO_SEGUNDOS = b.comment("Por quanto tempo ele ajuda quem usa o Assobio").defineInRange("assobio_segundos", 45, 5, 3600);
        ASSOBIO_DESCANSO = b.comment("Segundos ate poder chamar de novo").defineInRange("assobio_descanso", 600, 0, 86400);
        BOITATA_VIDA = b.comment("Vida do Boitata").defineInRange("boitata_vida", 70.0D, 1.0D, 1024.0D);
        BOITATA_DANO = b.comment("Dano do Boitata").defineInRange("boitata_dano", 7.0D, 0.0D, 1000.0D);
        b.pop();
    }

    private MataConfig() {}
}
