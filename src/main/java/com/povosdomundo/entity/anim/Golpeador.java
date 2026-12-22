package com.povosdomundo.entity.anim;

/** Mob com golpes animados. O modelo le o {@link Movimento} para saber em que ponto do golpe ele esta. */
public interface Golpeador {

    /** Evento de entidade (servidor para cliente) que comeca o golpe especial: terremoto, raizes, investida. */
    byte EVENTO_ESPECIAL = 100;
    /** Ticks entre o aviso (bracos no alto) e o impacto do golpe especial. */
    int PREPARO = 12;

    Movimento movimento();
}
