package com.povosdomundo.contrato;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Contratos de fera, na secao "contratos" da config. */
public final class ContratoConfig {

    public static IntValue DIAS, REPUTACAO, ESMERALDAS;
    public static DoubleValue COURACA, FRAQUEZA;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Contratos de fera: o cartaz especial de cada quadro").push("contratos");
        DIAS = b.comment("De quantos em quantos dias do jogo o cartaz troca").defineInRange("dias", 4, 1, 1000);
        REPUTACAO = b.defineInRange("reputacao", 30, 0, 1000);
        ESMERALDAS = b.defineInRange("esmeraldas", 24, 0, 640);
        COURACA = b.comment("Quanto do dano passa quando voce nao usa a fraqueza dela").defineInRange("couraca", 0.6D, 0.0D, 1.0D);
        FRAQUEZA = b.comment("Quanto o dano aumenta quando voce usa").defineInRange("fraqueza", 1.6D, 1.0D, 100.0D);
        b.pop();
    }

    private ContratoConfig() {}
}
