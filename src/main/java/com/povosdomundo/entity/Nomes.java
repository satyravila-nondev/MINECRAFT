package com.povosdomundo.entity;

import com.povosdomundo.reputacao.Companheiros;
import com.povosdomundo.reputacao.Contratados;
import com.povosdomundo.vila.Vilas;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Nome proprio de quem anda com o jogador ou vive na vila dele. Aparece como o de uma etiqueta, e uma etiqueta troca.
 * Nenhum repete os nomes dos rivais (rival.povosdomundo.nome), para nao confundir amigo com inimigo.
 */
public final class Nomes {

    /** Os nomes de um povo. Mortos-vivos nao se aliam a ninguem: nao tem. */
    public static List<String> de(Race povo) {
        return switch (povo) {
            case GOBLIN -> List.of("Nizgo", "Pikka", "Rubnik", "Fozza", "Grubba", "Skeeba", "Tazgo", "Miznik", "Bixo", "Zagga", "Nobrak", "Kliska",
                    "Vozgo", "Druzza", "Hobnik", "Jixa", "Mogrin", "Pezko", "Razzi", "Splugo", "Tugga", "Wizka", "Yagnik", "Zimbo");
            case KOBOLD -> List.of("Arrik", "Binko", "Chirra", "Dakki", "Eekra", "Fennik", "Girro", "Hikki", "Irrak", "Jikko", "Kibra", "Lurrik",
                    "Mirko", "Nikra", "Okkin", "Pirrik", "Quikka", "Rikko", "Skirra", "Tikko", "Urrik", "Wikka", "Xirro", "Zikra");
            case LIZARDFOLK -> List.of("Assiku", "Chazka", "Essira", "Hiztal", "Issok", "Kossa", "Lessik", "Mazatl", "Nessuk", "Ossira", "Quetza", "Rassik",
                    "Sheshka", "Sissal", "Tezzok", "Tlaxa", "Usska", "Vissra", "Xossik", "Yaztek", "Zassul", "Zikta", "Itzara", "Croxik");
            case ANAO -> List.of("Borin", "Dagna", "Eldrun", "Farrik", "Gudrun", "Hodvar", "Ingra", "Jorvik", "Kelda", "Lodin", "Magna", "Norrik",
                    "Orsik", "Ragna", "Sigrun", "Torvin", "Ulfgar", "Vigdis", "Yngvar", "Bruni", "Dorrik", "Hilda", "Skadi", "Grimnar");
            case ELFO -> List.of("Amariel", "Belwen", "Caladis", "Daeris", "Elorin", "Faenya", "Galadon", "Haleth", "Ilyana", "Jhaeros", "Kaelis", "Lirael",
                    "Maelis", "Nimue", "Orophin", "Quelana", "Rhovan", "Saelind", "Thalion", "Uriel", "Vanya", "Wynora", "Yllana", "Zephyr");
            case ORC -> List.of("Azgar", "Brugha", "Drogash", "Gorbag", "Hargha", "Jurog", "Kromka", "Lurtok", "Mazoga", "Nargul", "Orgha", "Prakka",
                    "Rokgar", "Sharga", "Torgul", "Ugrash", "Vorgha", "Yazgar", "Zugrim", "Bashka", "Dushga", "Gulmak", "Krazga", "Murzok");
            case EXILADO -> List.of("Aluun", "Bereen", "Caduun", "Daelaan", "Elunaa", "Feraan", "Haluun", "Izaara", "Jovaan", "Kaluun", "Lunaraa", "Meruun",
                    "Nuraan", "Ozaara", "Phaedaan", "Raluun", "Sharaan", "Taluun", "Uraan", "Vidaraa", "Xaluun", "Yraan", "Zevaan", "Zoraa");
            case MORTO -> List.of();
        };
    }

    /** Um nome do povo que ninguem esteja usando. Se todos estiverem, vem um segundo do mesmo nome. */
    public static String sortear(MinecraftServer servidor, Race povo, RandomSource sorte) {
        return sortear(povo, sorte, usados(servidor));
    }

    public static String sortear(Race povo, RandomSource sorte, Set<String> usados) {
        List<String> todos = de(povo);
        if (todos.isEmpty()) throw new IllegalArgumentException("Povo sem nomes: " + povo);
        for (int vez = 1; ; vez++) {
            String fim = vez == 1 ? "" : vez <= 3 ? " " + "I".repeat(vez) : " " + vez;
            List<String> livres = todos.stream().map(n -> n + fim).filter(n -> !usados.contains(n)).toList();
            if (!livres.isEmpty()) return livres.get(sorte.nextInt(livres.size()));
        }
    }

    private static Set<String> usados(MinecraftServer servidor) {
        Set<String> s = new HashSet<>(Vilas.de(servidor).nomes());
        for (ServerPlayer p : servidor.getPlayerList().getPlayers()) {
            s.addAll(Contratados.nomes(p));
            RaceWarrior w = Companheiros.de(p);
            if (w != null) s.add(w.getName().getString());
        }
        return s;
    }

    private Nomes() {}
}
