package com.povosdomundo.cartas;

import net.minecraft.ChatFormatting;

/** Niveis das cartas. 3 iguais viram 1 do nivel seguinte ate LENDARIA; CAMPEAO e BOSS nao se fundem. */
public enum NivelCarta {
    COMUM("comum", ChatFormatting.WHITE),
    MEDIA("media", ChatFormatting.GREEN),
    RARA("rara", ChatFormatting.AQUA),
    LENDARIA("lendaria", ChatFormatting.GOLD),
    CAMPEAO("campeao", ChatFormatting.LIGHT_PURPLE),
    BOSS("boss", ChatFormatting.RED);

    public final String id;
    public final ChatFormatting cor;

    NivelCarta(String id, ChatFormatting cor) {
        this.id = id;
        this.cor = cor;
    }
}
