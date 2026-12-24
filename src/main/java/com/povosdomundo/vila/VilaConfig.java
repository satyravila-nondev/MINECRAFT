package com.povosdomundo.vila;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** A vila do jogador e o construtor, na secao "vila" da config. */
public final class VilaConfig {

    public static IntValue RAIO, MEMBROS, PEQUENA, MEDIA, GRANDE, BLOCOS_POR_ITEM, BLOCOS_POR_SEGUNDO, PERTO;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("A vila do jogador: o Marco e o construtor").push("vila");
        RAIO = b.comment("Ate quantos blocos do Marco, para cada lado, a vila vai").defineInRange("raio", 48, 16, 128);
        MEMBROS = b.comment("Com quantos jogadores o dono pode dividir a vila").defineInRange("membros", 3, 0, 20);
        PEQUENA = b.comment("Mao de obra, em Dobroes, por tamanho de construcao").defineInRange("mao_de_obra_pequena", 24, 0, 2304);
        MEDIA = b.defineInRange("mao_de_obra_media", 48, 0, 2304);
        GRANDE = b.defineInRange("mao_de_obra_grande", 96, 0, 2304);
        BLOCOS_POR_ITEM = b.comment("Quantos blocos da construcao cada material entregue paga. Maior = mais barato").defineInRange("blocos_por_item", 2, 1, 64);
        BLOCOS_POR_SEGUNDO = b.comment("Velocidade do construtor").defineInRange("blocos_por_segundo", 4, 1, 100);
        PERTO = b.comment("Ele so trabalha com alguem da vila a ate tantos blocos").defineInRange("distancia_para_trabalhar", 64, 16, 256);
        b.pop();
    }

    private VilaConfig() {}
}
