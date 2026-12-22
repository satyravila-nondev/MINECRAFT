package com.povosdomundo.invocador;

import static com.povosdomundo.invocador.Orbe.EXORT;
import static com.povosdomundo.invocador.Orbe.QUAS;
import static com.povosdomundo.invocador.Orbe.WEX;

/** As dez magias, cada uma com a sua combinacao de tres orbes. E a combinacao que avisa o jogador do que vem. */
public enum Feitico {
    ESTALO(QUAS, QUAS, QUAS), FANTASMA(QUAS, QUAS, WEX), MURALHA(QUAS, QUAS, EXORT),
    PULSO(WEX, WEX, WEX), TORNADO(WEX, WEX, QUAS), PRONTIDAO(WEX, WEX, EXORT),
    RAIO(EXORT, EXORT, EXORT), FORJADOS(EXORT, EXORT, QUAS), METEORO(EXORT, EXORT, WEX),
    EXPLOSAO(QUAS, WEX, EXORT);

    private final Orbe[] orbes;

    Feitico(Orbe... orbes) {
        this.orbes = orbes;
    }

    public Orbe orbe(int i) {
        return orbes[i];
    }

    /** Um elemento so: as unicas que ele usa com a vida cheia. */
    public boolean puro() {
        return orbes[0] == orbes[1] && orbes[1] == orbes[2];
    }

    /** As tres orbes em um numero, para viajar pela rede. */
    public int codigo() {
        return orbes[0].ordinal() * 9 + orbes[1].ordinal() * 3 + orbes[2].ordinal();
    }

    public static Orbe orbe(int codigo, int i) {
        return Orbe.de(i == 0 ? codigo / 9 : i == 1 ? codigo / 3 : codigo);
    }
}
