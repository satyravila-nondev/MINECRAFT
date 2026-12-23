package com.povosdomundo.covil;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Valores do Guardiao da Caverna, na secao "guardiao" da config. A distancia entre covis fica em worldgen/structure_set/covil_guardiao.json. */
public final class CovilConfig {

    public static IntValue RENASCE_MINUTOS, VIDA, DANO, MAIS_FORTE_ATE;
    public static DoubleValue VIDA_POR_VITORIA, DANO_POR_VITORIA;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Guardiao da Caverna").push("guardiao");
        RENASCE_MINUTOS = b.comment("Quantos minutos de mundo aberto ele leva para renascer. Com o mundo fechado, o tempo para").defineInRange("renasce_minutos", 120, 1, 100000);
        VIDA = b.comment("Vida e dano na primeira vez").defineInRange("vida", 300, 10, 5000);
        DANO = b.defineInRange("dano", 14, 1, 200);
        VIDA_POR_VITORIA = b.comment("Quanto ele cresce a cada vez que cai, em qualquer covil do mundo (0.15 = 15%)").defineInRange("vida_por_vitoria", 0.15D, 0.0D, 5.0D);
        DANO_POR_VITORIA = b.defineInRange("dano_por_vitoria", 0.07D, 0.0D, 5.0D);
        MAIS_FORTE_ATE = b.comment("Depois de quantas vitorias ele para de crescer").defineInRange("mais_forte_ate", 10, 0, 1000);
        b.pop();
    }

    private CovilConfig() {}
}
