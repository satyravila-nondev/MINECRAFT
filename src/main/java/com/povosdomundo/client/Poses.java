package com.povosdomundo.client;

import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.anim.Golpeador;

/**
 * Poses dos golpes, em quadros-chave. Cada pose tem, nesta ordem (radianos):
 * tronco x y z | braco direito x y z | braco esquerdo x y z | cabeca x | perna direita, perna esquerda | avanco do braco direito (pixels).
 * Braco: x negativo levanta para a frente (-1.57 = na horizontal, -3.1 = acima da cabeca).
 * Tronco: x positivo inclina para a frente; y positivo recolhe o ombro direito, negativo o joga para a frente.
 */
final class Poses {

    static final int TRONCO = 0, DIREITO = 3, ESQUERDO = 6, CABECA = 9, PERNA_D = 10, PERNA_E = 11, AVANCO = 12, TAMANHO = 13;

    /** Quadros de um golpe. Comeca e termina na guarda da arma. */
    record Movimento(float[] tempos, float[][] poses) {}

    private static float[] p(double... v) {
        float[] r = new float[TAMANHO];
        for (int i = 0; i < v.length; i++) r[i] = (float) v[i];
        return r;
    }

    // ------------------------------------------------------------------ guardas
    private static final float[] G_ESPADA = p(0.06, 0.30, 0, -1.15, -0.10, 0.15, -0.75, 0.55, 0, 0, 0.18, -0.18);
    private static final float[] G_ADAGA = p(0.22, 0.20, 0, -1.00, -0.25, 0.10, -1.05, 0.45, 0, -0.10, 0.22, -0.22);
    private static final float[] G_PESADA = p(0.05, 0.25, 0, -1.75, -0.35, 0.10, -1.45, 0.65, 0, 0, 0.16, -0.16);
    private static final float[] G_LANCA = p(0.15, 0.55, 0, -0.15, 0.00, 0.12, -0.85, 0.75, 0, 0, 0.28, -0.28);
    private static final float[] G_CAJADO = p(0.00, 0.15, 0, -1.25, 0.10, 0.12, -0.55, 0.30, -0.15);
    private static final float[] G_ARREMESSO = p(0.05, -0.20, 0, -1.60, 0.10, 0.25, -0.90, 0.10, -0.15, 0, -0.15, 0.15);
    private static final float[] G_MAOS = p(0.20, 0.00, 0, -0.70, -0.25, 0.25, -0.70, 0.25, -0.25, -0.12, 0.12, -0.12);

    /** Cutelo erguido na direita e o gancho pendurado na esquerda. */
    private static final float[] G_ACOUGUE = p(0.08, 0.20, 0, -1.05, -0.10, 0.25, -0.40, 0.10, -0.25, -0.05, 0.14, -0.14);

    // ------------------------------------------------------------------ golpes
    /** Corte de cima para baixo e corte na horizontal, alternados. */
    private static final Movimento[] ESPADA = {
            mov(G_ESPADA, new float[]{0.18F, 0.42F, 0.62F},
                    p(-0.12, 0.60, 0, -2.75, 0.10, 0.10, -0.90, 0.40, 0, 0, 0.25, -0.25),
                    p(0.42, -0.45, 0, -0.45, -0.25, 0, 0.35, 0.10, -0.25, -0.20, -0.35, 0.35),
                    p(0.36, -0.55, 0, -0.30, -0.40, 0, 0.40, 0.10, -0.25, -0.20, -0.30, 0.30)),
            mov(G_ESPADA, new float[]{0.20F, 0.48F, 0.66F},
                    p(0.05, 0.95, 0, -1.45, 0.25, -1.05, -0.60, 0.50, -0.20, 0, 0.30, -0.30),
                    p(0.18, -0.85, 0, -1.45, -0.25, -1.05, 0.30, 0.00, -0.50, -0.05, -0.30, 0.30),
                    p(0.18, -1.00, 0, -1.35, -0.30, -1.00, 0.35, 0.00, -0.45, -0.05, -0.28, 0.28))};

    /** Duas estocadas: uma por baixo e uma cruzada, bem rapidas. */
    private static final Movimento[] ADAGA = {
            mov(G_ADAGA, new float[]{0.15F, 0.42F, 0.60F},
                    p(0.20, 0.65, 0, 0.25, 0.00, 0.15, -1.20, 0.35, 0, -0.10, 0.35, -0.35),
                    p(0.42, -0.60, 0, -1.10, -0.10, 0, 0.35, 0.00, -0.25, -0.25, -0.50, 0.50, 2.0),
                    p(0.40, -0.55, 0, -1.00, -0.10, 0, 0.30, 0.00, -0.25, -0.25, -0.45, 0.45, 1.5)),
            mov(G_ADAGA, new float[]{0.18F, 0.45F, 0.62F},
                    p(0.15, -0.70, 0, -1.40, -0.85, -0.50, -0.80, 0.30, 0, -0.10, -0.25, 0.25),
                    p(0.32, 0.55, 0, -1.30, 0.60, -0.90, -0.50, 0.40, -0.35, -0.15, 0.40, -0.40, 1.0),
                    p(0.30, 0.65, 0, -1.15, 0.70, -0.85, -0.50, 0.40, -0.35, -0.15, 0.35, -0.35))};

    /** Pancada com as duas maos por cima e varrida larga. */
    private static final Movimento[] PESADA = {
            mov(G_PESADA, new float[]{0.24F, 0.45F, 0.68F},
                    p(-0.28, 0.15, 0, -2.95, -0.30, 0, -2.80, 0.45, 0, 0.10, 0.20, -0.20),
                    p(0.55, -0.10, 0, -1.00, -0.35, 0, -0.95, 0.50, 0, -0.35, -0.30, 0.30),
                    p(0.58, -0.12, 0, -0.92, -0.35, 0, -0.88, 0.50, 0, -0.35, -0.28, 0.28)),
            mov(G_PESADA, new float[]{0.28F, 0.52F, 0.72F},
                    p(0.05, 1.10, 0, -1.35, -0.20, -0.90, -1.35, 0.80, -0.40, 0, 0.35, -0.35),
                    p(0.22, -0.95, 0, -1.35, -0.35, -0.90, -1.20, 0.60, -0.40, -0.05, -0.35, 0.35),
                    p(0.22, -1.10, 0, -1.25, -0.35, -0.85, -1.10, 0.60, -0.40, -0.05, -0.32, 0.32))};

    /** Recolhe a lanca e estoca com o corpo inteiro. */
    private static final Movimento[] LANCA = {
            mov(G_LANCA, new float[]{0.18F, 0.40F, 0.60F},
                    p(0.05, 0.85, 0, 0.45, 0.00, 0.12, -1.00, 0.80, 0, 0, 0.40, -0.35, -1.0),
                    p(0.38, -0.50, 0, -0.75, -0.10, 0, -0.45, 0.70, 0, -0.22, -0.60, 0.55, 3.0),
                    p(0.36, -0.45, 0, -0.70, -0.10, 0, -0.45, 0.70, 0, -0.22, -0.55, 0.50, 2.5)),
            mov(G_LANCA, new float[]{0.22F, 0.48F, 0.66F},
                    p(0.05, 0.95, 0, -1.10, 0.20, -0.80, -1.10, 0.80, -0.30, 0, 0.35, -0.35),
                    p(0.22, -0.85, 0, -1.10, -0.20, -0.80, -0.80, 0.60, -0.30, -0.05, -0.35, 0.35, 1.0),
                    p(0.20, -0.95, 0, -1.00, -0.20, -0.75, -0.80, 0.60, -0.30, -0.05, -0.30, 0.30, 1.0))};

    /** Ergue o cajado, reune a magia e a lanca com a mao livre. */
    private static final Movimento[] CAJADO = {
            mov(G_CAJADO, new float[]{0.22F, 0.40F, 0.62F},
                    p(-0.18, 0.35, 0, -2.30, 0.10, 0.25, -2.10, 0.20, -0.45, -0.25, 0.10, -0.10),
                    p(0.28, 0.45, 0, -1.40, 0.30, 0.10, -1.65, -0.10, 0, -0.10, 0.25, -0.30),
                    p(0.24, 0.45, 0, -1.45, 0.30, 0.10, -1.60, -0.10, 0, -0.10, 0.22, -0.26))};

    /** A arma descansa no ombro e a mao livre arremessa a pocao. */
    private static final Movimento[] ARREMESSO = {
            mov(G_ARREMESSO, new float[]{0.18F, 0.40F, 0.62F},
                    p(-0.20, -0.65, 0, -1.50, 0.10, 0.30, -2.90, 0.00, -0.15, 0, -0.20, 0.25),
                    p(0.40, 0.55, 0, -1.20, 0.10, 0.35, -0.65, 0.20, 0, -0.20, 0.35, -0.40),
                    p(0.36, 0.60, 0, -1.10, 0.10, 0.35, -0.40, 0.30, 0, -0.20, 0.32, -0.36))};

    /** Cutelada de cima para baixo e de lado, com o peso do corpo. */
    private static final Movimento[] ACOUGUE = {
            mov(G_ACOUGUE, new float[]{0.26F, 0.46F, 0.66F},
                    p(-0.22, 0.55, 0, -2.90, 0.05, 0.10, -0.20, 0.10, -0.45, 0.10, 0.22, -0.22),
                    p(0.48, -0.45, 0, -0.70, -0.30, 0, 0.45, 0.10, -0.35, -0.25, -0.30, 0.30),
                    p(0.46, -0.52, 0, -0.55, -0.35, 0, 0.45, 0.10, -0.35, -0.25, -0.26, 0.26)),
            mov(G_ACOUGUE, new float[]{0.28F, 0.52F, 0.70F},
                    p(0.05, 0.95, 0, -1.40, 0.30, -1.00, -0.30, 0.20, -0.30, 0, 0.28, -0.28),
                    p(0.20, -0.90, 0, -1.35, -0.30, -0.95, 0.30, 0.00, -0.50, -0.05, -0.28, 0.28),
                    p(0.20, -1.05, 0, -1.25, -0.35, -0.90, 0.35, 0.00, -0.45, -0.05, -0.26, 0.26))};

    /** Gancho do Pudge: leva o braco esquerdo para tras, gira por cima e lanca na metade do tempo. */
    private static final Movimento LANCAR_GANCHO = mov(G_ACOUGUE, new float[]{0.18F, 0.40F, 0.52F, 0.80F},
            p(-0.05, -0.75, 0, -0.85, -0.10, 0.30, 0.95, 0.10, -0.40, 0, -0.25, 0.25),
            p(-0.22, -0.60, 0, -0.90, -0.10, 0.35, -3.00, 0.10, -0.25, 0.05, -0.20, 0.20),
            p(0.30, 0.65, 0, -0.40, -0.10, 0.45, -1.45, 0.15, 0, -0.20, 0.35, -0.35),
            p(0.24, 0.55, 0, -0.45, -0.10, 0.45, -1.50, 0.15, 0, -0.15, 0.32, -0.32));

    /** Troll e Ent: gancho de direita e gancho de esquerda. */
    private static final Movimento[] MAOS = {
            mov(G_MAOS, new float[]{0.24F, 0.46F, 0.66F},
                    p(-0.05, 0.80, 0, -1.90, 0.55, 0.60, -0.90, 0.35, -0.15, 0, 0.30, -0.30),
                    p(0.42, -0.70, 0, -1.10, -0.65, 0, 0.30, 0.00, -0.40, -0.25, -0.30, 0.30),
                    p(0.40, -0.80, 0, -0.90, -0.75, 0, 0.35, 0.00, -0.40, -0.25, -0.28, 0.28)),
            mov(G_MAOS, new float[]{0.24F, 0.46F, 0.66F},
                    p(-0.05, -0.80, 0, -0.90, -0.35, 0.15, -1.90, -0.55, -0.60, 0, -0.30, 0.30),
                    p(0.42, 0.70, 0, 0.30, 0.00, 0.40, -1.10, 0.65, 0, -0.25, 0.30, -0.30),
                    p(0.40, 0.80, 0, 0.35, 0.00, 0.40, -0.90, 0.75, 0, -0.25, 0.28, -0.28))};

    /** Terremoto e raizes: bracos no alto avisando, impacto no chao na metade do tempo. */
    private static final float[] BRACOS_NO_ALTO = p(-0.38, 0, 0, -3.00, -0.15, 0.15, -3.00, 0.15, -0.15, 0.20, 0.15, -0.15);
    private static final float[] NO_CHAO = p(0.85, 0, 0, -0.95, -0.25, 0, -0.95, 0.25, 0, -0.50, -0.25, 0.25);

    /** Martelos e machados sao compridos: a mao para mais alto, senao a cabeca da arma some no chao. */
    private static final float[] ARMA_NO_CHAO = p(0.72, 0, 0, -1.25, -0.30, 0, -1.20, 0.40, 0, -0.45, -0.25, 0.25);

    /** Provocacao: recolhe os bracos, abre tudo com o peito estufado e grita. */
    private static final float[] RECOLHIDO = p(0.35, 0, 0, -1.30, -0.70, 0.20, -1.30, 0.70, -0.20, 0.35, 0.15, -0.15);
    private static final float[] GRITO = p(-0.32, 0, 0, -0.55, 0.35, 1.45, -0.55, -0.35, -1.45, -0.45, 0.25, -0.25);
    /** Giro: machado esticado para o lado, na horizontal; o corpo inteiro gira no RaceRenderer. */
    private static final float[] ARMAR_GIRO = p(0.18, 0.90, 0, -1.20, 0.30, 0.90, -1.00, 0.60, -0.10, 0, 0.35, -0.35);
    private static final float[] GIRO = p(0.12, 0, 0, -0.30, 0.00, 1.50, -0.30, 0.00, -1.20, 0, 0.30, -0.30);

    static float[] guarda(Golpe g) {
        return switch (g) {
            case ESPADA -> G_ESPADA;
            case ADAGA -> G_ADAGA;
            case PESADA -> G_PESADA;
            case LANCA -> G_LANCA;
            case CAJADO -> G_CAJADO;
            case ARREMESSO -> G_ARREMESSO;
            case ACOUGUE -> G_ACOUGUE;
            default -> G_MAOS;
        };
    }

    static float[] golpe(Golpe g, int numero, float fase) {
        Movimento[] opcoes = switch (g) {
            case ESPADA -> ESPADA;
            case ADAGA -> ADAGA;
            case PESADA -> PESADA;
            case LANCA -> LANCA;
            case CAJADO -> CAJADO;
            case ARREMESSO -> ARREMESSO;
            case ACOUGUE -> ACOUGUE;
            default -> MAOS;
        };
        return em(opcoes[Math.floorMod(numero, opcoes.length)], fase);
    }

    static float[] especial(Golpe g, byte tipo, float[] guarda, float fase) {
        if (tipo == Golpeador.EVENTO_PROVOCAR) return em(mov(guarda, new float[]{0.26F, 0.46F, 0.84F}, RECOLHIDO, GRITO, GRITO), fase);
        if (tipo == Golpeador.EVENTO_GIRO) return em(mov(guarda, new float[]{0.18F, 0.30F, 0.78F}, ARMAR_GIRO, GIRO, GIRO), fase);
        if (g == Golpe.ACOUGUE) return em(LANCAR_GANCHO, fase);
        float[] impacto = g == Golpe.PESADA ? ARMA_NO_CHAO : NO_CHAO;
        return em(mov(guarda, new float[]{0.28F, 0.42F, 0.50F, 0.74F}, BRACOS_NO_ALTO, BRACOS_NO_ALTO, impacto, impacto), fase);
    }

    // ------------------------------------------------------------------ contas
    private static Movimento mov(float[] guarda, float[] tempos, float[]... poses) {
        float[] t = new float[tempos.length + 2];
        float[][] q = new float[t.length][];
        q[0] = guarda;
        for (int i = 0; i < tempos.length; i++) {
            t[i + 1] = tempos[i];
            q[i + 1] = poses[i];
        }
        t[t.length - 1] = 1.0F;
        q[t.length - 1] = guarda;
        return new Movimento(t, q);
    }

    private static float[] em(Movimento m, float fase) {
        int i = 0;
        while (i < m.tempos.length - 2 && fase >= m.tempos[i + 1]) i++;
        float k = (fase - m.tempos[i]) / (m.tempos[i + 1] - m.tempos[i]);
        return misturar(m.poses[i], m.poses[i + 1], k * k * (3.0F - 2.0F * k));
    }

    static float[] misturar(float[] a, float[] b, float k) {
        float[] r = new float[TAMANHO];
        for (int i = 0; i < TAMANHO; i++) r[i] = a[i] + (b[i] - a[i]) * k;
        return r;
    }

    private Poses() {}
}
