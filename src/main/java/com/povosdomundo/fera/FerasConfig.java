package com.povosdomundo.fera;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Caca, peles e laco, na secao "feras" da config. */
public final class FerasConfig {

    public static IntValue TROMPA_SEGUNDOS, TROMPA_DESCANSO, CAPIVARA_RAIO, LACO_RAIO, VIVO_VEZES, VIVO_REPUTACAO;
    public static DoubleValue LACO_VIDA, PE_SORTE;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Bichos de caca e de amizade").push("feras");
        TROMPA_SEGUNDOS = b.comment("Trompa de Auroque: por quanto tempo a manada segue quem tocou").defineInRange("trompa_segundos", 60, 5, 3600);
        TROMPA_DESCANSO = b.comment("Segundos ate poder tocar de novo").defineInRange("trompa_descanso", 30, 0, 3600);
        CAPIVARA_RAIO = b.comment("Perto de uma Capivara nenhum monstro comum ataca. Distancia em blocos").defineInRange("capivara_raio", 5, 1, 32);
        PE_SORTE = b.comment("Pe de Lebre na mochila: quantas vezes maior fica a chance de carta").defineInRange("pe_sorte", 1.25D, 1.0D, 10.0D);
        LACO_VIDA = b.comment("Parte da vida abaixo da qual o laco segura um bicho. Bicho com ate 12 de vida e sempre preso").defineInRange("laco_vida", 0.4D, 0.0D, 1.0D);
        LACO_RAIO = b.comment("De quao longe a isca do laco chama").defineInRange("laco_raio", 14, 2, 48);
        VIVO_VEZES = b.comment("Quantas vezes um bicho vivo vale mais que a pele boa dele, no quadro").defineInRange("vivo_vezes", 3, 1, 100);
        VIVO_REPUTACAO = b.comment("Reputacao por entregar vivo um bicho grande").defineInRange("vivo_reputacao", 2, 0, 1000);
        b.pop();
    }

    private FerasConfig() {}
}
