package com.povosdomundo.vila;

import com.povosdomundo.entity.Race;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** O que o construtor de cada povo sabe erguer. Os modelos sao os predios das cidades deles. casa: serve de lar para um morador. */
public enum Construcao {
    TOCA(Race.GOBLIN, Tamanho.PEQUENA, true), CABANA_LAMA(Race.GOBLIN, Tamanho.PEQUENA, true), PALAFITA_TOSCA(Race.GOBLIN, Tamanho.PEQUENA, true),
    TENDA_XAMA(Race.GOBLIN, Tamanho.MEDIA, false), DEPOSITO_SAQUE(Race.GOBLIN, Tamanho.MEDIA, false), TORRE_VIGIA(Race.GOBLIN, Tamanho.MEDIA, false), ACAMPAMENTO(Race.GOBLIN, Tamanho.MEDIA, false),

    CASA_ENCOSTA(Race.KOBOLD, Tamanho.PEQUENA, true), POCO_MINA(Race.KOBOLD, Tamanho.PEQUENA, false), DEPOSITO_MINERIO(Race.KOBOLD, Tamanho.MEDIA, false),
    FORJA_CRISTAL(Race.KOBOLD, Tamanho.MEDIA, false), TORRE_LANTERNA(Race.KOBOLD, Tamanho.MEDIA, false), ENTRADA_MINA(Race.KOBOLD, Tamanho.GRANDE, false),

    CABANA_JUNCO(Race.LIZARDFOLK, Tamanho.PEQUENA, true), DEFUMADOURO(Race.LIZARDFOLK, Tamanho.PEQUENA, false), NINHAL(Race.LIZARDFOLK, Tamanho.PEQUENA, false),
    ALTAR_TOTEM(Race.LIZARDFOLK, Tamanho.MEDIA, false), PALAFITA_GRANDE(Race.LIZARDFOLK, Tamanho.GRANDE, true),

    CASA_PEDRA(Race.ANAO, Tamanho.PEQUENA, true), CERVEJARIA(Race.ANAO, Tamanho.MEDIA, false), OFICINA_PEDREIRO(Race.ANAO, Tamanho.MEDIA, false),
    TORRE_GUARDA(Race.ANAO, Tamanho.MEDIA, false), FORJA_GRANDE(Race.ANAO, Tamanho.GRANDE, false), SALAO_REI(Race.ANAO, Tamanho.GRANDE, false),

    CASA_1(Race.ELFO, Tamanho.PEQUENA, true), CASA_2(Race.ELFO, Tamanho.MEDIA, true), CASA_3(Race.ELFO, Tamanho.MEDIA, true), ARQUEARIA(Race.ELFO, Tamanho.MEDIA, false),
    MERCADO(Race.ELFO, Tamanho.MEDIA, false), SANTUARIO(Race.ELFO, Tamanho.MEDIA, false), SALAO_CONSELHO(Race.ELFO, Tamanho.GRANDE, false),

    TENDA_FAMILIA(Race.ORC, Tamanho.PEQUENA, true), TENDA_CACADORES(Race.ORC, Tamanho.PEQUENA, true), TOTEM_ORC(Race.ORC, Tamanho.PEQUENA, false),
    POSTO_VIGIA_ORC(Race.ORC, Tamanho.PEQUENA, false), TENDA_GUERREIROS(Race.ORC, Tamanho.MEDIA, true),

    ABRIGO_PRISMA(Race.EXILADO, Tamanho.PEQUENA, true), FAROL_PRISMA(Race.EXILADO, Tamanho.MEDIA, false), ESTUFA_CRISTAL(Race.EXILADO, Tamanho.MEDIA, false),
    OBSERVATORIO(Race.EXILADO, Tamanho.GRANDE, false);

    public enum Tamanho {
        PEQUENA, MEDIA, GRANDE;

        /** Mao de obra em Dobroes. */
        public int preco() {
            return (this == PEQUENA ? VilaConfig.PEQUENA : this == MEDIA ? VilaConfig.MEDIA : VilaConfig.GRANDE).get();
        }

        public Component nome() {
            return Vilas.texto("tamanho." + name().substring(0, 1).toLowerCase(Locale.ROOT));
        }
    }

    public final Race povo;
    public final Tamanho tamanho;
    public final boolean casa;

    Construcao(Race povo, Tamanho tamanho, boolean casa) {
        this.povo = povo;
        this.tamanho = tamanho;
        this.casa = casa;
    }

    /** Para onde a entrada olha no modelo. Os predios das cidades foram desenhados com a frente para o norte, menos estes. */
    Direction frente() {
        return this == MERCADO ? Direction.SOUTH : this == ARQUEARIA || this == ALTAR_TOTEM ? Direction.WEST : Direction.NORTH;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component nome() {
        return Component.translatable("construcao.povosdomundo." + id());
    }

    String arquivo() {
        return "/data/povosdomundo/structures/" + (povo == Race.ELFO ? "elfos" : povo.name().toLowerCase(Locale.ROOT)) + "/" + id() + ".nbt";
    }

    public static List<Construcao> de(Race povo) {
        return Arrays.stream(values()).filter(c -> c.povo == povo).toList();
    }
}
