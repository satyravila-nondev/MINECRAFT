package com.povosdomundo.bicho;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;

/** Os bichos pequenos de habitat, na secao "bichos" da config. */
public final class BichosConfig {

    public static BooleanValue NASCEM, PRAGAS;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Bichos pequenos que so combinam com o lugar onde vivem").push("bichos");
        NASCEM = b.comment("Caranguejo, tatu-bola, marreco, esquilo e pinguim nascem no mundo").define("nascem", true);
        PRAGAS = b.comment("Escorpiao e ratazana nascem no escuro").define("pragas", true);
        b.pop();
    }

    /** Vale verdadeiro enquanto a config ainda nao foi lida. */
    static boolean liga(BooleanValue v) {
        try {
            return v.get();
        } catch (IllegalStateException cedo) {
            return true;
        }
    }

    private BichosConfig() {}
}
