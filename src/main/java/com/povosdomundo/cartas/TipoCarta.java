package com.povosdomundo.cartas;

import javax.annotation.Nullable;

/** Uma carta por criatura. O id e o mesmo da entidade. Campeoes tem efeito unico (ver CartasEventos). */
public enum TipoCarta {
    // monstros selvagens
    JAVALI(Atributo.DANO),
    ARANHA_CRISTAL(Atributo.VELOCIDADE),
    CROCODILO(Atributo.DANO),
    TROLL(Atributo.ARMADURA),
    ENT(Atributo.ARMADURA),
    // guerreiros
    GOBLIN_SAQUEADOR(Atributo.VELOCIDADE),
    GOBLIN_ARQUEIRO(Atributo.DANO),
    GOBLIN_XAMA(Atributo.DANO),
    GOBLIN_BRUTO(Atributo.ARMADURA),
    KOBOLD_LANCEIRO(Atributo.ARMADURA),
    KOBOLD_SAPADOR(Atributo.DANO),
    KOBOLD_XAMA(Atributo.VELOCIDADE),
    KOBOLD_BATEDOR(Atributo.VELOCIDADE),
    LIZARDFOLK_LANCEIRO(Atributo.DANO),
    LIZARDFOLK_CACADOR(Atributo.VELOCIDADE),
    LIZARDFOLK_XAMA(Atributo.DANO),
    LIZARDFOLK_ESCUDEIRO(Atributo.ARMADURA),
    ANAO_GUERREIRO(Atributo.DANO),
    ANAO_BESTEIRO(Atributo.DANO),
    ANAO_FERREIRO(Atributo.ARMADURA),
    ANAO_GUARDA(Atributo.ARMADURA),
    ELFO_ARQUEIRO(Atributo.DANO),
    ELFO_DUELISTA(Atributo.VELOCIDADE),
    ELFO_GUARDIAO(Atributo.ARMADURA),
    ELFO_MAGO(Atributo.VELOCIDADE),
    // campeoes (atributo nulo = efeito unico)
    CAMPEAO_GOBLIN(null),
    CAMPEAO_KOBOLD(null),
    CAMPEAO_LIZARDFOLK(null),
    CAMPEAO_ANAO(null),
    CAMPEAO_ELFO(null);

    public final String id;
    @Nullable
    public final Atributo atributo;

    TipoCarta(@Nullable Atributo atributo) {
        this.id = name().toLowerCase(java.util.Locale.ROOT);
        this.atributo = atributo;
    }

    public boolean campeao() {
        return atributo == null;
    }

    /** Duas cartas com a mesma chave nao ficam juntas na mesma arma. */
    public String chave() {
        return campeao() ? id : atributo.name();
    }

    @Nullable
    public static TipoCarta daEntidade(String id) {
        for (TipoCarta t : values()) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }
}
