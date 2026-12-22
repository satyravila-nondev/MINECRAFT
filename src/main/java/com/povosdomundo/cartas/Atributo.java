package com.povosdomundo.cartas;

/** O que uma carta comum melhora. Valores por nivel: comum, media, rara, lendaria. */
public enum Atributo {
    DANO(1.0D, 1.5D, 2.0D, 3.0D),
    ARMADURA(1.0D, 1.5D, 2.0D, 3.0D),
    VELOCIDADE(0.02D, 0.03D, 0.04D, 0.06D);

    private final double[] valores;

    Atributo(double... valores) {
        this.valores = valores;
    }

    public double valor(NivelCarta nivel) {
        return nivel == NivelCarta.CAMPEAO ? 0.0D : valores[nivel.ordinal()];
    }
}
