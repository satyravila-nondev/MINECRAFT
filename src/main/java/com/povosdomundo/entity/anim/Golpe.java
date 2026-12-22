package com.povosdomundo.entity.anim;

import com.povosdomundo.entity.WarriorType;

/** Jeito de lutar, escolhido pela arma. A duracao e em ticks (20 por segundo). */
public enum Golpe {
    ESPADA(11), ADAGA(8), PESADA(16), LANCA(12), CAJADO(18), ARREMESSO(14), ARCO(8), BESTA(8), SOPRO(8), ACOUGUE(16), MAOS(16);

    /** Duracao do golpe especial, com o impacto na metade. */
    public static final int DURACAO_ESPECIAL = Golpeador.PREPARO * 2;

    public final int duracao;

    Golpe(int duracao) {
        this.duracao = duracao;
    }

    public boolean aDistancia() {
        return this == ARCO || this == BESTA || this == SOPRO;
    }

    public static Golpe de(WarriorType w) {
        String arma = w.weapon.substring(w.weapon.indexOf(':') + 1);
        if (w.style == WarriorType.Style.MAGIC) return arma.startsWith("cajado") ? CAJADO : ARREMESSO;
        if (arma.startsWith("adaga") || arma.startsWith("cutelo")) return ADAGA;
        if (arma.startsWith("espada")) return ESPADA;
        if (arma.startsWith("lanca")) return LANCA;
        if (arma.startsWith("besta")) return BESTA;
        if (arma.startsWith("zarabatana")) return SOPRO;
        if (arma.startsWith("arco")) return ARCO;
        if (arma.startsWith("martelo") || arma.startsWith("machado") || arma.startsWith("clava") || arma.startsWith("maca")) return PESADA;
        return MAOS;
    }
}
