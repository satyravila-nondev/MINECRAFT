package com.povosdomundo.entity.anim;

import net.minecraft.util.Mth;

/** Relogio dos golpes de um mob. So o cliente usa, para desenhar. */
public final class Movimento {

    private static final int NUNCA = -10000;

    private int inicio = NUNCA;
    private int especial = NUNCA;
    private int golpes = 0;
    private float guarda = 0.0F;
    private float ultimaIdade = -1.0F;

    public void golpear(int tick) {
        inicio = tick;
        golpes++;
    }

    public void especial(int tick) {
        especial = tick;
    }

    /** Quantos golpes ja deu: alterna entre os movimentos da mesma arma. */
    public int golpes() {
        return golpes;
    }

    /** Ponto do golpe, de 0 a 1, ou -1 se nao esta golpeando. */
    public float fase(float idade, int duracao) {
        return fase(idade - inicio, (float) duracao);
    }

    public float faseEspecial(float idade, int duracao) {
        return fase(idade - especial, (float) duracao);
    }

    private static float fase(float passou, float duracao) {
        return passou < 0.0F || passou >= duracao ? -1.0F : passou / duracao;
    }

    /** Quanto o arco esta puxado, de 0 a 1. Comeca a puxar um pouco depois do ultimo tiro. */
    public float puxada(float idade) {
        return Mth.clamp((idade - inicio - 8.0F) / 18.0F, 0.0F, 1.0F);
    }

    /** Vai de 0 (relaxado) a 1 (em guarda) aos poucos, para o mob nao trocar de pose de repente. */
    public float guarda(boolean lutando, float idade) {
        float passou = Mth.clamp(idade - ultimaIdade, 0.0F, 5.0F);
        ultimaIdade = idade;
        guarda = Mth.clamp(guarda + (lutando ? passou : -passou) * 0.18F, 0.0F, 1.0F);
        return guarda;
    }
}
