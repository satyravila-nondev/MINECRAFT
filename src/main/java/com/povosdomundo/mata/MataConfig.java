package com.povosdomundo.mata;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Os valores dos guardioes da mata, na secao "mata" da config. */
public final class MataConfig {

    public static DoubleValue ILHA_VELOCIDADE, ILHA_PACIENCIA, FRUTO_MONTARIA, FRUTO_COMPANHEIRO, FRUTO_INIMIGO;
    public static IntValue ILHA_ALCANCE, FRUTO_DIAS, FRUTO_SEGUNDOS;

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
        b.pop();
    }

    private MataConfig() {}
}
