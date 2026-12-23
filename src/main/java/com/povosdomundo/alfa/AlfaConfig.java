package com.povosdomundo.alfa;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Valores dos Alfas, na secao "alfas" da config. Tamanho 1,0 e o normal da criatura. */
public final class AlfaConfig {

    public static IntValue UM_EM, CANSA_SEGUNDOS, MONTADA_SEGUNDOS;
    public static DoubleValue MENOR, MAIOR, MONTARIA_MENOR, MONTARIA_MAIOR, VIDA, DANO, EMPURRAO, CARTA, CANSA_COM;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Alfas: criaturas que nascem gigantes").push("alfas");
        UM_EM = b.comment("Uma em cada quantas criaturas nasce Alfa. 0 desliga").defineInRange("um_em", 60, 0, 100000);
        MENOR = b.comment("Tamanho dos monstros Alfa").defineInRange("menor", 1.5D, 1.1D, 4.0D);
        MAIOR = b.defineInRange("maior", 2.5D, 1.1D, 4.0D);
        MONTARIA_MENOR = b.comment("Tamanho das montarias Alfa").defineInRange("montaria_menor", 1.25D, 1.1D, 4.0D);
        MONTARIA_MAIOR = b.defineInRange("montaria_maior", 1.5D, 1.1D, 4.0D);
        VIDA = b.comment("Vida extra por tamanho: com 1.5, um Alfa do dobro do tamanho tem 150% de vida a mais").defineInRange("vida", 1.5D, 0.0D, 20.0D);
        DANO = b.comment("Dano extra por tamanho").defineInRange("dano", 0.5D, 0.0D, 20.0D);
        EMPURRAO = b.comment("Empurrao extra por tamanho").defineInRange("empurrao", 1.2D, 0.0D, 10.0D);
        CARTA = b.comment("Quantas vezes maior e a chance de cair a carta").defineInRange("carta", 4.0D, 1.0D, 100.0D);
        CANSA_COM = b.comment("O Alfa cansa quando a vida chega a esta parte do total").defineInRange("cansa_com", 0.35D, 0.0D, 0.9D);
        CANSA_SEGUNDOS = b.comment("Quanto tempo ele fica parado, cansado").defineInRange("cansado_segundos", 10, 1, 120);
        MONTADA_SEGUNDOS = b.comment("Quanto tempo da para ficar em cima dele").defineInRange("montada_segundos", 20, 1, 600);
        b.pop();
    }

    private AlfaConfig() {}
}
