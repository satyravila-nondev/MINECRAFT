package com.povosdomundo.rival;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** O guerreiro que matou voce e volta, na secao "rival" da config. */
public final class RivalConfig {

    public static BooleanValue LIGADO;
    public static IntValue VOLTA_MINUTOS, FUGAS, FUGA_SEGUNDOS;
    public static DoubleValue VIDA, DANO, CICATRIZ;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Rival: o guerreiro que mata um jogador ganha nome, sobe de patente e volta").push("rival");
        LIGADO = b.define("ligado", true);
        VOLTA_MINUTOS = b.comment("Minutos de mundo aberto ate ele voltar").defineInRange("volta_minutos", 25, 1, 100000);
        VIDA = b.comment("Quanto a vida cresce por patente (0.5 = metade da vida de base)").defineInRange("vida", 0.5D, 0.0D, 10.0D);
        DANO = b.comment("Quanto o dano cresce por patente").defineInRange("dano", 0.12D, 0.0D, 10.0D);
        FUGAS = b.comment("Quantas vezes ele consegue fugir antes da luta final").defineInRange("fugas", 2, 0, 10);
        FUGA_SEGUNDOS = b.comment("Quanto tempo voce tem para acabar com ele depois que ele corre").defineInRange("fuga_segundos", 8, 1, 120);
        CICATRIZ = b.comment("Quanto passa do tipo de dano que deixou cicatriz nele").defineInRange("cicatriz", 0.5D, 0.0D, 1.0D);
        b.pop();
    }

    private RivalConfig() {}
}
