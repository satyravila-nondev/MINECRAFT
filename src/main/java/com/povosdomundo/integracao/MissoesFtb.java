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
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/**
 * Capitulo de missoes para o FTB Quests (opcional; o mod funciona sem ele).
 * O FTB Quests so le missoes da pasta config, entao o capitulo e copiado para la.
 * Enquanto ninguem mexe no arquivo, versoes novas do mod o atualizam (os numeros das missoes antigas nao mudam, e o progresso fica).
 * Se foi editado ou apagado, passa a ser do jogador: nunca e sobrescrito nem recriado.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MissoesFtb {

    private static final Logger LOG = LogUtils.getLogger();
    private static final String ORIGEM = "/ftbquests/povosdomundo.snbt";
    private static final String RESUMO = "original: ";
    /** Capitulo das versoes 0.9 e 0.10, que nao anotavam o resumo. */
    private static final String SEM_ANOTACAO = "ab614fede4fa446423e5275be0490dcd123efbc390986948ca43fb1782250d9c";

    /** Antes do FTB Quests carregar as missoes, que ele faz neste mesmo evento. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoIniciarServidor(ServerAboutToStartEvent event) {
        if (!ModList.get().isLoaded("ftbquests") || !Config.FTB_QUESTS_CHAPTER.get()) return;
        try {
            if (instalar(FMLPaths.CONFIGDIR.get())) LOG.info("Capitulo Povos do Mundo copiado para o FTB Quests");
        } catch (IOException e) {
            LOG.error("Nao foi possivel adicionar o capitulo ao FTB Quests", e);
        }
    }

    /** Copia o capitulo se ele nunca foi instalado nesta pasta config, ou se o instalado e um original antigo sem edicao. Devolve true se copiou. */
    public static boolean instalar(Path config) throws IOException {
        Path marca = config.resolve("povosdomundo-missoes-instaladas.txt");
        Path destino = config.resolve("ftbquests/quests/chapters/povosdomundo.snbt");
        byte[] novo;
        try (InputStream in = MissoesFtb.class.getResourceAsStream(ORIGEM)) {
            if (in == null) throw new IOException("faltou " + ORIGEM + " no jar");
            novo = in.readAllBytes();
        }
        if (Files.exists(destino)) {
            String atual = resumo(Files.readAllBytes(destino));
            if (!Files.exists(marca) || atual.equals(resumo(novo)) || !atual.equals(anotado(marca))) return false;
        } else if (Files.exists(marca)) {
            return false;
        }
        Files.createDirectories(destino.getParent());
        Files.write(destino, novo);
        Files.writeString(marca, "O capitulo de missoes ja foi copiado para ftbquests/quests/chapters/povosdomundo.snbt.\n"
                + "Apague este arquivo e o capitulo para receber de novo a versao original.\n" + RESUMO + resumo(novo) + "\n");
        return true;
    }

    private static String anotado(Path marca) throws IOException {
        for (String linha : Files.readAllLines(marca)) {
            if (linha.startsWith(RESUMO)) return linha.substring(RESUMO.length()).trim();
        }
        return SEM_ANOTACAO;
    }

    private static String resumo(byte[] dados) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(dados));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private MissoesFtb() {}
}
