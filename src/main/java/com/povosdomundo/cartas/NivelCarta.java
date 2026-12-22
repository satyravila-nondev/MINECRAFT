package com.povosdomundo.cartas;

import net.minecraft.ChatFormatting;

/** Niveis das cartas. 5 iguais viram 1 do nivel seguinte ate LENDARIA; CAMPEAO so cai dos chefes. */
public enum NivelCarta {
    COMUM("comum", ChatFormatting.WHITE),
    MEDIA("media", ChatFormatting.GREEN),
    RARA("rara", ChatFormatting.AQUA),
    LENDARIA("lendaria", ChatFormatting.GOLD),
    CAMPEAO("campeao", ChatFormatting.LIGHT_PURPLE);

    public final String id;
    public final ChatFormatting cor;

    NivelCarta(String id, ChatFormatting cor) {
        this.id = id;
        this.cor = cor;
    }
}
