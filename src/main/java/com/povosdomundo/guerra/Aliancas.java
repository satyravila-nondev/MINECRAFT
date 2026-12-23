package com.povosdomundo.guerra;

import com.povosdomundo.Config;
import com.povosdomundo.entity.Race;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Quem se da bem com quem. A tabela vem da config (pares "goblin-orc"), vale nos dois sentidos e pode ser mudada sem recompilar.
 * Os mortos-vivos sao inimigos de todos e nao entram nela.
 */
public final class Aliancas {

    public static final List<String> AMIGOS = List.of("goblin-orc", "goblin-elfo", "kobold-lizardfolk", "kobold-elfo", "lizardfolk-elfo",
            "anao-exilado", "anao-elfo", "elfo-orc", "elfo-exilado");
    public static final List<String> INIMIGOS = List.of("goblin-anao", "goblin-lizardfolk", "kobold-anao", "orc-exilado");

    private static Tabela amigos = new Tabela(null, Map.of()), inimigos = new Tabela(null, Map.of());

    /** lida: a lista da config de que a tabela saiu; quando o arquivo muda, a lista e outra. */
    private record Tabela(Collection<? extends String> lida, Map<Race, Set<Race>> pares) {
        static Tabela de(Collection<? extends String> pares) {
            Map<Race, Set<Race>> t = new EnumMap<>(Race.class);
            for (Race r : Race.values()) t.put(r, EnumSet.noneOf(Race.class));
            for (String par : pares) {
                Race[] dois = ler(par);
                if (dois == null || dois[0].hostil() || dois[1].hostil()) continue;
                t.get(dois[0]).add(dois[1]);
                t.get(dois[1]).add(dois[0]);
            }
            return new Tabela(pares, t);
        }
    }

    /** Os dois povos de "goblin-orc", ou nulo se o texto nao servir. */
    public static Race[] ler(Object par) {
        String[] nomes = String.valueOf(par).trim().toUpperCase(Locale.ROOT).split("-");
        try {
            return nomes.length == 2 && !nomes[0].equals(nomes[1]) ? new Race[]{Race.valueOf(nomes[0]), Race.valueOf(nomes[1])} : null;
        } catch (IllegalArgumentException nomeErrado) {
            return null;
        }
    }

    public static boolean amigos(Race a, Race b) {
        var lista = Config.ALLIES.get();
        if (amigos.lida != lista) amigos = Tabela.de(lista);
        return a != b && amigos.pares.get(a).contains(b);
    }

    public static boolean inimigos(Race a, Race b) {
        if (a == b) return false;
        if (a.hostil() || b.hostil()) return true;
        var lista = Config.ENEMIES.get();
        if (inimigos.lida != lista) inimigos = Tabela.de(lista);
        return inimigos.pares.get(a).contains(b) && !amigos(a, b);
    }

    public static List<Race> amigosDe(Race povo) {
        List<Race> l = new ArrayList<>();
        for (Race r : Race.values()) if (amigos(povo, r)) l.add(r);
        return l;
    }

    public static List<Race> inimigosDe(Race povo) {
        List<Race> l = new ArrayList<>();
        for (Race r : Race.values()) if (inimigos(povo, r)) l.add(r);
        return l;
    }

    private Aliancas() {}
}
