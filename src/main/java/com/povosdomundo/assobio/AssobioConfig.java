package com.povosdomundo.assobio;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** O assobio que chama a montaria, na secao "assobio" da config. */
public final class AssobioConfig {

    public static IntValue ESPERA, LUTA, LONGE;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("O assobio que chama a montaria").push("assobio");
        ESPERA = b.comment("Segundos entre um assobio e outro").defineInRange("espera_segundos", 10, 1, 3600);
        LUTA = b.comment("Quem bateu ou apanhou nos ultimos segundos nao chama a montaria. 0 = chama ate lutando").defineInRange("luta_segundos", 10, 0, 600);
        LONGE = b.comment("A montaria deixada fora de casa volta sozinha quando o dono se afasta mais que isto, em blocos").defineInRange("volta_para_casa_blocos", 64, 24, 1024);
        b.pop();
    }

    private AssobioConfig() {}
}
