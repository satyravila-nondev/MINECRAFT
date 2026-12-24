package com.povosdomundo.cartas;

import javax.annotation.Nullable;

/** Uma carta por criatura. O id e o mesmo da entidade. Campeoes tem efeito unico (ver CartasEventos). */
public enum TipoCarta {
    // monstros selvagens e a montaria dos orcs
    JAVALI(Atributo.DANO),
    ARANHA_CRISTAL(Atributo.CRITICO),
    CROCODILO(Atributo.RESPIRACAO),
    TROLL(Atributo.REGENERACAO),
    ENT(Atributo.ESPINHOS),
    JAVALI_GUERRA(Atributo.FIRMEZA),
    // guerreiros
    GOBLIN_SAQUEADOR(Atributo.PILHAGEM),
    GOBLIN_ARQUEIRO(Atributo.DANO),
    GOBLIN_XAMA(Atributo.RAPTO),
    GOBLIN_BRUTO(Atributo.VIDA),
    KOBOLD_LANCEIRO(Atributo.ARMADURA),
    KOBOLD_SAPADOR(Atributo.DANO),
    KOBOLD_XAMA(Atributo.PILHAGEM),
    KOBOLD_BATEDOR(Atributo.VELOCIDADE),
    LIZARDFOLK_LANCEIRO(Atributo.PERFURACAO),
    LIZARDFOLK_CACADOR(Atributo.VELOCIDADE),
    LIZARDFOLK_XAMA(Atributo.ROUBO_VIDA),
    LIZARDFOLK_ESCUDEIRO(Atributo.ARMADURA),
    ANAO_GUERREIRO(Atributo.DANO),
    ANAO_BESTEIRO(Atributo.PERFURACAO),
    ANAO_FERREIRO(Atributo.ESPINHOS),
    ANAO_GUARDA(Atributo.ARMADURA),
    ELFO_ARQUEIRO(Atributo.CRITICO),
    ELFO_DUELISTA(Atributo.VELOCIDADE_ATAQUE),
    ELFO_GUARDIAO(Atributo.VIDA),
    ELFO_MAGO(Atributo.REGENERACAO),
    ORC_GUERREIRO(Atributo.DANO_CRITICO),
    ORC_BERSERKER(Atributo.VELOCIDADE_ATAQUE),
    ORC_CACADOR(Atributo.ARQUEIRO),
    ORC_XAMA(Atributo.PROTECAO_MAGIA),
    MORTO_CAVALEIRO(Atributo.PROTECAO_FLECHAS),
    MORTO_CARNICAL(Atributo.QUEDA_LEVE),
    MORTO_ARQUEIRO(Atributo.CACADOR),
    MORTO_NECROMANTE(Atributo.SABEDORIA),
    EXILADO_VINDICANTE(Atributo.MINERACAO),
    EXILADO_SENTINELA(Atributo.ALCANCE),
    EXILADO_CACADOR(Atributo.COLECIONADOR),
    EXILADO_CURANDEIRO(Atributo.REGENERACAO),
    // pragas: ajudam quem vive na mina
    RATAZANA(Atributo.VEIO),
    ESCORPIAO(Atributo.FARO),
    // campeoes (atributo nulo = efeito unico)
    CAMPEAO_GOBLIN(null),
    CAMPEAO_KOBOLD(null),
    CAMPEAO_LIZARDFOLK(null),
    CAMPEAO_ANAO(null),
    CAMPEAO_ELFO(null),
    CAMPEAO_ORC(null),
    CAMPEAO_MORTO(null),
    CAMPEAO_EXILADO(null),
    // bosses da arena (tambem efeito unico; caem sempre, pela tabela de itens deles)
    PUDGE(null),
    AXE(null),
    MIRANA(null),
    LONE_DRUID(null),
    LICH(null),
    /** O Ender Dragon do jogo; a carta sai em jakiro/Jakiro. */
    JAKIRO(null),
    /** O boss final, chamado no altar. */
    INVOCADOR(null);

    public final String id;
    @Nullable
    public final Atributo atributo;

    TipoCarta(@Nullable Atributo atributo) {
        this.id = name().toLowerCase(java.util.Locale.ROOT);
        this.atributo = atributo;
    }

    /** Efeito unico: Campeoes e bosses. */
    public boolean campeao() {
        return atributo == null;
    }

    public boolean boss() {
        return campeao() && !id.startsWith("campeao_");
    }

    /** Bicho fraco: a carta dele cai mais. */
    public boolean praga() {
        return this == RATAZANA || this == ESCORPIAO;
    }

    /** O unico nivel das cartas de efeito unico. */
    public NivelCarta nivelUnico() {
        return boss() ? NivelCarta.BOSS : NivelCarta.CAMPEAO;
    }

    /** Duas cartas com a mesma chave nao ficam juntas no mesmo equipamento. */
    public String chave() {
        return campeao() ? id : atributo.name();
    }

    /** Cenario atras da criatura (textures/gui/carta/cenario_*.png): o do povo dela ou do povo de quem e inimiga (ou montaria). */
    public String cenario() {
        return switch (this) {
            case JAVALI -> "goblin";
            case ARANHA_CRISTAL -> "kobold";
            case CROCODILO -> "lizardfolk";
            case TROLL -> "anao";
            case ENT -> "elfo";
            case JAVALI_GUERRA, ESCORPIAO -> "orc";
            case RATAZANA -> "kobold";
            default -> campeao() ? id : id.substring(0, id.indexOf('_'));
        };
    }

    @Nullable
    public static TipoCarta daEntidade(String id) {
        for (TipoCarta t : values()) {
            if (t.id.equals(id)) return t;
        }
        return null;
    }
}
