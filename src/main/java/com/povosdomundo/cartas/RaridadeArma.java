package com.povosdomundo.cartas;

import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;

/** Raridade da arma: a posicao no enum e o numero de encaixes (0 a 3). */
public enum RaridadeArma {
    COMUM("comum", ChatFormatting.WHITE),
    RARA("rara", ChatFormatting.AQUA),
    EPICA("epica", ChatFormatting.LIGHT_PURPLE),
    LENDARIA("lendaria", ChatFormatting.GOLD);

    public final String id;
    public final ChatFormatting cor;

    RaridadeArma(String id, ChatFormatting cor) {
        this.id = id;
        this.cor = cor;
    }

    public int encaixes() {
        return ordinal();
    }

    /** Sorteia a raridade da arma de um guerreiro ou, com chances melhores, de um Campeao. */
    public static RaridadeArma sortear(RandomSource random, boolean campeao) {
        double r = random.nextDouble();
        double lendaria = (campeao ? CartasConfig.CAMPEAO_LENDARIA : CartasConfig.GUERREIRO_LENDARIA).get();
        double epica = (campeao ? CartasConfig.CAMPEAO_EPICA : CartasConfig.GUERREIRO_EPICA).get();
        double rara = campeao ? 1.0D : CartasConfig.GUERREIRO_RARA.get();
        if (r < lendaria) return LENDARIA;
        if (r < lendaria + epica) return EPICA;
        if (r < lendaria + epica + rara) return RARA;
        return COMUM;
    }
}
