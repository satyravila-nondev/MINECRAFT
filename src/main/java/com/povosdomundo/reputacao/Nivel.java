package com.povosdomundo.reputacao;

import net.minecraft.network.chat.Component;

import java.util.Locale;

/** O que um povo pensa do jogador. */
public enum Nivel {
    INIMIGO(0xE0523E, 0xFFA02A1C), NEUTRO(0xD9CDB4, 0xFF6B5638), AMIGO(0x7FD65E, 0xFF38752A), ALIADO(0xF5C542, 0xFFA06A08);

    /** cor: sobre fundo escuro. tinta: sobre papel. */
    public final int cor, tinta;

    Nivel(int cor, int tinta) {
        this.cor = cor;
        this.tinta = tinta;
    }

    public Component nome() {
        return Component.translatable("reputacao.povosdomundo.nivel." + name().toLowerCase(Locale.ROOT));
    }

    /** Os limites vem de fora porque, num servidor, valem os da config dele. */
    public static Nivel de(int pontos, int inimigo, int amigo, int aliado) {
        return pontos <= inimigo ? INIMIGO : pontos >= aliado ? ALIADO : pontos >= amigo ? AMIGO : NEUTRO;
    }
}
