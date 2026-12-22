package com.povosdomundo.entity.anim;

/** Mob com golpes animados. O modelo le o {@link Movimento} para saber em que ponto do golpe ele esta. */
public interface Golpeador {

    /** Evento de entidade (servidor para cliente) que comeca o golpe especial: terremoto, raizes, investida. */
    byte EVENTO_ESPECIAL = 100;
    /** Outros golpes especiais: grito de provocacao e giro com a arma. */
    byte EVENTO_PROVOCAR = 101, EVENTO_GIRO = 102;
    /** Ticks entre o aviso (bracos no alto) e o impacto do golpe especial. */
    int PREPARO = 12;

    Movimento movimento();
}
