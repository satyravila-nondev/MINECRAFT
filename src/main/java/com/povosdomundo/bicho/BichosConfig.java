package com.povosdomundo.bicho;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Os bichos pequenos de habitat, na secao "bichos" da config. */
public final class BichosConfig {

    public static BooleanValue NASCEM, PRAGAS;
    public static IntValue ENFEITES, VISUAIS;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Bichos pequenos que so combinam com o lugar onde vivem").push("bichos");
        NASCEM = b.comment("Caranguejo, tatu-bola, marreco, esquilo e pinguim nascem no mundo").define("nascem", true);
        PRAGAS = b.comment("Escorpiao e ratazana nascem no escuro").define("pragas", true);
        ENFEITES = b.comment("Quantos passarinhos, corujas, gaivotas e cogumelos vivos cabem em volta de um jogador. Zero desliga").defineInRange("enfeites", 8, 0, 12);
        VISUAIS = b.comment("Borboletas, vaga-lumes, libelulas e bandos no ceu, que sao so efeito visual, em %. Zero desliga. Vale para o computador de quem joga").defineInRange("visuais", 100, 0, 200);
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

    public static int numero(IntValue v, int cedo) {
        try {
            return v.get();
        } catch (IllegalStateException aindaNao) {
            return cedo;
        }
    }

    private BichosConfig() {}
}
