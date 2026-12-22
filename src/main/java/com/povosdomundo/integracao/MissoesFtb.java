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

/**
 * Capitulo de missoes para o FTB Quests (opcional; o mod funciona sem ele).
 * O FTB Quests so le missoes da pasta config, entao o capitulo e copiado para la uma unica vez.
 * Depois disso o arquivo e do jogador: nunca e sobrescrito nem recriado, mesmo se for editado ou apagado.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MissoesFtb {

    private static final Logger LOG = LogUtils.getLogger();
    private static final String ORIGEM = "/ftbquests/povosdomundo.snbt";

    /** Antes do FTB Quests carregar as missoes, que ele faz neste mesmo evento. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoIniciarServidor(ServerAboutToStartEvent event) {
        if (!ModList.get().isLoaded("ftbquests") || !Config.FTB_QUESTS_CHAPTER.get()) return;
        try {
            if (instalar(FMLPaths.CONFIGDIR.get())) LOG.info("Capitulo Povos do Mundo adicionado ao FTB Quests");
        } catch (IOException e) {
            LOG.error("Nao foi possivel adicionar o capitulo ao FTB Quests", e);
        }
    }

    /** Copia o capitulo se ele nunca foi instalado nesta pasta config. Devolve true se copiou. */
    public static boolean instalar(Path config) throws IOException {
        Path marca = config.resolve("povosdomundo-missoes-instaladas.txt");
        Path destino = config.resolve("ftbquests/quests/chapters/povosdomundo.snbt");
        if (Files.exists(marca) || Files.exists(destino)) return false;
        try (InputStream in = MissoesFtb.class.getResourceAsStream(ORIGEM)) {
            if (in == null) throw new IOException("faltou " + ORIGEM + " no jar");
            Files.createDirectories(destino.getParent());
            Files.copy(in, destino);
        }
        Files.writeString(marca, "O capitulo de missoes ja foi copiado para ftbquests/quests/chapters/povosdomundo.snbt.\n"
                + "Apague este arquivo e o capitulo para receber de novo a versao original.\n");
        return true;
    }

    private MissoesFtb() {}
}
