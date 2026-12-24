package com.povosdomundo.cartas;

import net.minecraftforge.common.ForgeConfigSpec;

/** Chances do sistema de cartas. Arquivo no jogo: config/povosdomundo-cartas.toml (1.0 = 100%). */
public final class CartasConfig {

    public static final ForgeConfigSpec SPEC;

    public static final ForgeConfigSpec.DoubleValue DROP_COMUM;
    public static final ForgeConfigSpec.DoubleValue DROP_MEDIA;
    public static final ForgeConfigSpec.DoubleValue DROP_RARA;
    public static final ForgeConfigSpec.DoubleValue DROP_LENDARIA;
    public static final ForgeConfigSpec.DoubleValue DROP_CAMPEAO;
    public static final ForgeConfigSpec.DoubleValue PRAGA;

    public static final ForgeConfigSpec.DoubleValue GUERREIRO_RARA;
    public static final ForgeConfigSpec.DoubleValue GUERREIRO_EPICA;
    public static final ForgeConfigSpec.DoubleValue GUERREIRO_LENDARIA;
    public static final ForgeConfigSpec.DoubleValue CAMPEAO_EPICA;
    public static final ForgeConfigSpec.DoubleValue CAMPEAO_LENDARIA;

    public static final ForgeConfigSpec.DoubleValue PECA_GUERREIRO;
    public static final ForgeConfigSpec.DoubleValue PECA_CAMPEAO;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
        b.comment("Chance de cair uma carta ao derrotar a criatura").push("drop_de_cartas");
        DROP_COMUM = chance(b, "comum", 0.01D);
        DROP_MEDIA = chance(b, "media", 0.002D);
        DROP_RARA = chance(b, "rara", 0.0004D);
        DROP_LENDARIA = chance(b, "lendaria", 0.0001D);
        DROP_CAMPEAO = chance(b, "campeao", 0.10D);
        PRAGA = b.comment("Quantas vezes mais as cartas da ratazana e do escorpiao caem").defineInRange("vezes_nas_pragas", 3.0D, 0.0D, 100.0D);
        b.pop();
        b.comment("Raridade da arma dos guerreiros. O que sobrar e comum").push("arma_do_guerreiro");
        GUERREIRO_RARA = chance(b, "rara", 0.25D);
        GUERREIRO_EPICA = chance(b, "epica", 0.05D);
        GUERREIRO_LENDARIA = chance(b, "lendaria", 0.01D);
        b.pop();
        b.comment("Raridade da arma dos Campeoes. O que sobrar e rara").push("arma_do_campeao");
        CAMPEAO_EPICA = chance(b, "epica", 0.35D);
        CAMPEAO_LENDARIA = chance(b, "lendaria", 0.15D);
        b.pop();
        b.comment("Chance de cair a armadura (ou o escudo) do povo. A raridade segue as tabelas acima").push("peca_do_povo");
        PECA_GUERREIRO = chance(b, "guerreiro", 0.03D);
        PECA_CAMPEAO = chance(b, "campeao", 0.35D);
        b.pop();
        SPEC = b.build();
    }

    private static ForgeConfigSpec.DoubleValue chance(ForgeConfigSpec.Builder b, String nome, double padrao) {
        return b.defineInRange(nome, padrao, 0.0D, 1.0D);
    }

    private CartasConfig() {}
}
