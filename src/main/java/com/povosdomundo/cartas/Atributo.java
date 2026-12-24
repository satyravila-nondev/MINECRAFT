package com.povosdomundo.cartas;

import java.util.Locale;

/**
 * O que uma carta comum melhora e em que tipo de equipamento ela entra.
 * Valores por nivel: comum, media, rara, lendaria. A conta de cada um fica em CartasEventos.
 */
public enum Atributo {
    DANO(Local.ARMA, "", 1.0D, 1.5D, 2.0D, 3.0D),
    ARMADURA(Local.AMBOS, "", 1.0D, 1.5D, 2.0D, 3.0D),
    VELOCIDADE(Local.AMBOS, "%", 2.0D, 3.0D, 4.0D, 6.0D),
    /** Parte da armadura do alvo que o golpe ignora. */
    PERFURACAO(Local.ARMA, "%", 4.0D, 6.0D, 9.0D, 14.0D),
    /** So em armas corpo a corpo. */
    VELOCIDADE_ATAQUE(Local.CORPO_A_CORPO, "%", 3.0D, 5.0D, 7.0D, 10.0D),
    CRITICO(Local.ARMA, "%", 3.0D, 5.0D, 7.0D, 10.0D),
    ROUBO_VIDA(Local.ARMA, "%", 1.0D, 2.0D, 3.0D, 5.0D),
    /** Chance de o saque contar como dois niveis a mais de Pilhagem. */
    PILHAGEM(Local.ARMA, "%", 3.0D, 5.0D, 8.0D, 12.0D),
    /** Chance de cair o ovo gerador da criatura derrotada. */
    RAPTO(Local.ARMA, "%", 0.05D, 0.1D, 0.2D, 0.5D),
    /** Vida maxima: 2 = 1 coracao. */
    VIDA(Local.PECA, "", 1.0D, 2.0D, 3.0D, 4.0D),
    /** Vida por minuto fora de combate. */
    REGENERACAO(Local.PECA, "", 5.0D, 7.0D, 10.0D, 15.0D),
    ESPINHOS(Local.PECA, "%", 3.0D, 5.0D, 8.0D, 12.0D),
    /** Segundos a mais de folego. */
    RESPIRACAO(Local.PECA, "s", 10.0D, 20.0D, 40.0D, 90.0D),
    /** Soma no multiplicador do critico, seja do pulo ou da carta de critico. */
    DANO_CRITICO(Local.ARMA, "%", 5.0D, 8.0D, 12.0D, 18.0D),
    /** Velocidade da flecha, que tambem aumenta o dano dela. */
    ARQUEIRO(Local.A_DISTANCIA, "%", 4.0D, 6.0D, 9.0D, 14.0D),
    /** Resistencia a empurrao. */
    FIRMEZA(Local.PECA, "%", 5.0D, 8.0D, 12.0D, 20.0D),
    PROTECAO_MAGIA(Local.PECA, "%", 2.0D, 3.0D, 5.0D, 8.0D),
    /** Dano extra contra mortos-vivos, do mod e do jogo. */
    CACADOR(Local.ARMA, "%", 5.0D, 8.0D, 12.0D, 18.0D),
    /** Experiencia a mais por criatura derrotada. */
    SABEDORIA(Local.AMBOS, "%", 5.0D, 8.0D, 12.0D, 20.0D),
    PROTECAO_FLECHAS(Local.PECA, "%", 2.0D, 3.0D, 5.0D, 8.0D),
    QUEDA_LEVE(Local.PECA, "%", 8.0D, 12.0D, 20.0D, 35.0D),
    /** Blocos a mais no alcance do golpe. */
    ALCANCE(Local.CORPO_A_CORPO, "", 0.1D, 0.2D, 0.3D, 0.5D),
    /** Aumenta a chance de cair carta: 60 = 1,6 vez a chance normal. */
    COLECIONADOR(Local.ARMA, "%", 10.0D, 20.0D, 35.0D, 60.0D),
    MINERACAO(Local.CORPO_A_CORPO, "%", 5.0D, 8.0D, 12.0D, 20.0D),
    /** Chance de o minerio render em dobro. As pecas somam ate 100%. */
    VEIO(Local.PECA, "%", 10.0D, 16.0D, 25.0D, 40.0D),
    /** Blocos a mais no alcance da Picareta do Eco. */
    FARO(Local.PECA, "", 2.0D, 3.0D, 4.0D, 6.0D);

    /** Onde a carta entra. PECA = armadura ou escudo. */
    public enum Local { ARMA, CORPO_A_CORPO, A_DISTANCIA, PECA, AMBOS }

    public final Local local;
    public final String unidade;
    private final double[] valores;

    Atributo(Local local, String unidade, double... valores) {
        this.local = local;
        this.unidade = unidade;
        this.valores = valores;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Valor como aparece na carta (porcentagem ja em pontos: 6 = 6%). */
    public double valor(NivelCarta nivel) {
        return nivel.ordinal() > NivelCarta.LENDARIA.ordinal() ? 0.0D : valores[nivel.ordinal()];
    }

    public String numero(NivelCarta nivel) {
        double v = valor(nivel);
        return Math.abs(v - Math.rint(v)) < 1.0E-6D ? String.valueOf(Math.round(v)) : String.valueOf(v);
    }
}
