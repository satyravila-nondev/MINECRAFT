package com.povosdomundo.taverna;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.Structure;

import javax.annotation.Nullable;
import java.util.List;

/**
 * As cinco tavernas de mercenarios e quem se contrata em cada uma. Nenhuma junta povos inimigos.
 * Os predios saem de tools/arte/tavernas.py, com os mesmos povos.
 */
public enum Taverna {
    CANECA_RACHADA("caneca_rachada", Race.ORC, Race.GOBLIN, Race.ELFO),
    BRASA_BREJO("brasa_brejo", Race.KOBOLD, Race.LIZARDFOLK, Race.ELFO),
    ULTIMA_ESTRELA("ultima_estrela", Race.ANAO, Race.EXILADO, Race.ELFO),
    PRESA_ESCAMA("presa_escama", Race.ORC, Race.LIZARDFOLK, Race.ANAO),
    SEM_BANDEIRA("sem_bandeira", Race.GOBLIN, Race.KOBOLD, Race.EXILADO);

    public final String id;
    public final List<Race> povos;

    Taverna(String id, Race... povos) {
        this.id = id;
        this.povos = List.of(povos);
    }

    @Nullable
    public static Taverna de(String id) {
        for (Taverna t : values()) if (t.id.equals(id)) return t;
        return null;
    }

    public Component nome() {
        return Lugar.titulo(Lugar.Tipo.TAVERNA, ordinal());
    }

    @Nullable
    public Structure estrutura(ServerLevel mundo) {
        return mundo.registryAccess().registryOrThrow(Registries.STRUCTURE).get(new ResourceLocation(PovosDoMundo.MOD_ID, "taverna_" + id));
    }
}
