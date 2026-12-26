package com.povosdomundo.integracao;

import com.mojang.logging.LogUtils;
import com.povosdomundo.Config;
import com.povosdomundo.PovosDoMundo;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Capitulo de missoes para o FTB Quests (opcional; o mod funciona sem ele).
 * O FTB Quests so le missoes da pasta config, entao o capitulo e copiado para la. Depois disso o arquivo e do jogador:
 * nada nele e trocado ou recriado. Versoes novas do mod so acrescentam as missoes que ainda nao foram entregues,
 * e o progresso continua, porque os numeros das missoes antigas nao mudam.
 * Excecoes: o titulo do capitulo, que segue o nome novo do mod, e a missao da Bancada de Cartas, que perdeu a receita
 * e passa a pedir a bussola do Colecionador.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MissoesFtb {

    private static final Logger LOG = LogUtils.getLogger();
    private static final String ORIGEM = "/ftbquests/povosdomundo.snbt";
    private static final String ENTREGUES = "entregues: ";
    /** As versoes 0.9 e 0.10 nao anotavam as missoes entregues; elas tinham as de numero ate este. */
    private static final String ULTIMA_SEM_ANOTACAO = "50564D000000005A";
    /** Cada missao no nosso arquivo: um bloco com dois tabs, que comeca pelo id. */
    private static final Pattern MISSAO = Pattern.compile("(?ms)^\t\t\\{\\R\t\t\tid: \"([0-9A-F]{16})\".*?^\t\t}\\R");
    private static final Pattern LISTA = Pattern.compile("(?m)^\\s*quests:\\s*\\[");

    /** Antes do FTB Quests carregar as missoes, que ele faz neste mesmo evento. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoIniciarServidor(ServerAboutToStartEvent event) {
        if (!ModList.get().isLoaded("ftbquests") || !Config.FTB_QUESTS_CHAPTER.get()) return;
        try {
            if (instalar(FMLPaths.CONFIGDIR.get())) LOG.info("Missoes do Cronicas de Octaria adicionadas ao FTB Quests");
        } catch (IOException e) {
            LOG.error("Nao foi possivel adicionar o capitulo ao FTB Quests", e);
        }
    }

    /** Copia o capitulo na primeira vez; depois, acrescenta so as missoes novas. Devolve true se mudou algo. */
    public static boolean instalar(Path config) throws IOException {
        Path marca = config.resolve("povosdomundo-missoes-instaladas.txt");
        Path destino = config.resolve("ftbquests/quests/chapters/povosdomundo.snbt");
        boolean jaInstalado = Files.exists(marca);
        if (jaInstalado != Files.exists(destino)) return false;      // apagado pelo jogador, ou um arquivo que nao e nosso
        String original;
        try (InputStream in = MissoesFtb.class.getResourceAsStream(ORIGEM)) {
            if (in == null) throw new IOException("faltou " + ORIGEM + " no jar");
            original = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, String> missoes = new LinkedHashMap<>();
        Matcher m = MISSAO.matcher(original);
        while (m.find()) missoes.put(m.group(1), m.group());

        if (!jaInstalado) {
            Files.createDirectories(destino.getParent());
            Files.writeString(destino, original);
        } else {
            Set<String> entregues = entregues(marca, missoes.keySet());
            String antes = Files.readString(destino), atual = atualizado(antes);
            StringBuilder novas = new StringBuilder();
            missoes.forEach((id, bloco) -> {
                if (!entregues.contains(id) && !atual.contains(id)) novas.append(bloco);
            });
            Matcher lista = LISTA.matcher(atual);
            if (novas.isEmpty() || !lista.find()) {
                if (!atual.equals(antes)) Files.writeString(destino, atual);
                return !atual.equals(antes);
            }
            Files.writeString(destino, atual.substring(0, lista.end()) + "\n" + novas + atual.substring(lista.end()));
        }
        Files.writeString(marca, "O capitulo de missoes ja foi copiado para ftbquests/quests/chapters/povosdomundo.snbt.\n"
                + "Apague este arquivo e o capitulo para receber de novo a versao original.\n"
                + ENTREGUES + String.join(" ", missoes.keySet()) + "\n");
        return true;
    }

    /** So troca o que ainda esta como o mod escreveu. */
    private static String atualizado(String capitulo) {
        return capitulo.replace("title: \"Povos do Mundo\"", "title: \"Crônicas de Octária\"")
                .replace("\"povosdomundo:bancada_cartas\"", "\"povosdomundo:bussola_colecionador\"")
                .replace("\"Bancada de Cartas\"", "\"O Colecionador\"")
                .replace("Na bancada, 3 cartas iguais viram 1 mais forte.", "Na casa do Colecionador, 3 cartas iguais viram 1 mais forte. A bússola dele mostra o caminho.");
    }

    private static Set<String> entregues(Path marca, Set<String> todas) throws IOException {
        for (String linha : Files.readAllLines(marca)) {
            if (linha.startsWith(ENTREGUES)) return new HashSet<>(Arrays.asList(linha.substring(ENTREGUES.length()).trim().split(" ")));
        }
        Set<String> antigas = new HashSet<>(todas);
        antigas.removeIf(id -> id.compareTo(ULTIMA_SEM_ANOTACAO) > 0);
        return antigas;
    }

    private MissoesFtb() {}
}
