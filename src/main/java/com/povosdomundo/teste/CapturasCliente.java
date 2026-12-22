package com.povosdomundo.teste;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.BancadaCartasMenu;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.cartas.cliente.CartaScreen;
import com.povosdomundo.guia.cliente.GuiaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Fotos automaticas das telas, so quando o jogo abre com -Dpovos.capturas=true (gradlew runClient -Pcapturas).
 * No jogo normal esta classe nao faz nada.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CapturasCliente {

    private static final boolean LIGADO = Boolean.getBoolean("povos.capturas");
    /** gradlew runClient -Pcapturas=missoes -Pftb: fotografa so a tela do FTB Quests. */
    private static final boolean MISSOES = "missoes".equals(System.getProperty("povos.capturas.tela"));
    private static int t = 0;
    private static CenaGolpes filme;

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        if (!LIGADO || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
        t++;
        if (MISSOES) {
            switch (t) {
                case 100 -> abrirMissoes();
                case 150 -> foto("missoes");
                case 170 -> mc.stop();
                default -> { }
            }
            return;
        }
        if (t == 60) servidor(CapturasCliente::abrirBancada);
        if (t == 90) foto("bancada");
        int passo = (t - 95) / 25, resto = (t - 95) % 25;
        if (t < 95) return;
        if (passo >= TELAS.size()) {
            if (filme == null) mc.setScreen(filme = new CenaGolpes());
            else if (filme.terminou()) mc.stop();
        } else if (resto == 0) {
            TELAS.get(passo).abrir().run();
        } else if (resto == 20) {
            foto(TELAS.get(passo).nome());
        }
    }

    private record Tela(String nome, Runnable abrir) {}

    private static final java.util.List<Tela> TELAS = java.util.List.of(
            new Tela("carta_troll", () -> CartaScreen.abrir(Cartas.item(TipoCarta.TROLL, NivelCarta.RARA))),
            new Tela("carta_campeao", () -> CartaScreen.abrir(Cartas.item(TipoCarta.CAMPEAO_ANAO, NivelCarta.CAMPEAO))),
            new Tela("carta_rapto", () -> CartaScreen.abrir(Cartas.item(TipoCarta.GOBLIN_XAMA, NivelCarta.LENDARIA))),
            new Tela("mao_espada", () -> naMao(ModItems.ESPADA_ELFICA.get())),
            new Tela("mao_machado", () -> naMao(ModItems.MACHADO_ANAO.get())),
            new Tela("mao_lanca", () -> naMao(ModItems.LANCA_LIZARDFOLK.get())),
            new Tela("armas", () -> servidor(CapturasCliente::abrirArmas)),
            new Tela("carta_guardiao", () -> CartaScreen.abrir(Cartas.item(TipoCarta.ELFO_GUARDIAO, NivelCarta.LENDARIA))),
            new Tela("carta_mago", () -> CartaScreen.abrir(Cartas.item(TipoCarta.ELFO_MAGO, NivelCarta.MEDIA))),
            new Tela("carta_crocodilo", () -> CartaScreen.abrir(Cartas.item(TipoCarta.CROCODILO, NivelCarta.COMUM))),
            new Tela("carta_kobold", () -> CartaScreen.abrir(Cartas.item(TipoCarta.KOBOLD_XAMA, NivelCarta.RARA))),
            new Tela("livro_indice", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("livro_pacto", () -> GuiaScreen.abrir(0, 0)),
            new Tela("livro_cidades", () -> GuiaScreen.abrir(0, 2)),
            new Tela("livro_kobold", () -> GuiaScreen.abrir(2, 5)),
            new Tela("livro_campeao", () -> GuiaScreen.abrir(4, 6)),
            new Tela("livro_atributos", () -> GuiaScreen.abrir(6, 3)));

    private static void naMao(net.minecraft.world.item.Item item) {
        Minecraft.getInstance().setScreen(null);
        servidor(p -> {
            p.getInventory().selected = 0;
            p.getInventory().setItem(0, new ItemStack(item));
        });
    }

    /** Todas as armas e pecas no inventario, para conferir os icones. */
    private static void abrirArmas(ServerPlayer p) {
        p.getInventory().clearContent();
        int k = 9;
        for (var item : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues()) {
            ItemStack s = new ItemStack(item);
            if (Encaixes.aceitaCartas(s) && k < 36) p.getInventory().setItem(k++, s);
        }
        BlockPos pos = p.blockPosition().offset(1, 0, 1);
        p.openMenu(Cartas.BANCADA.get().defaultBlockState().getMenuProvider(p.level(), pos));
    }

    /** Tela do FTB Quests, sem depender dele para compilar. */
    private static void abrirMissoes() {
        try {
            Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile").getMethod("openGui").invoke(null);
        } catch (ReflectiveOperationException e) {
            com.mojang.logging.LogUtils.getLogger().error("FTB Quests nao abriu", e);
        }
    }

    private static void servidor(java.util.function.Consumer<ServerPlayer> acao) {
        Minecraft mc = Minecraft.getInstance();
        var id = mc.player.getUUID();
        mc.getSingleplayerServer().execute(() -> acao.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id)));
    }

    private static void abrirBancada(ServerPlayer p) {
        BlockPos pos = p.blockPosition().offset(1, 0, 1);
        p.level().setBlockAndUpdate(pos, Cartas.BANCADA.get().defaultBlockState());
        p.openMenu(Cartas.BANCADA.get().defaultBlockState().getMenuProvider(p.level(), pos));
        if (!(p.containerMenu instanceof BancadaCartasMenu m)) return;
        for (int i = 0; i < 5; i++) m.getSlot(i).set(new ItemStack(Cartas.item(TipoCarta.TROLL, NivelCarta.COMUM)));
        ItemStack arma = Encaixes.comRaridade(new ItemStack(ModItems.PEITORAL_ANAO.get()), RaridadeArma.LENDARIA);
        Encaixes.encaixar(arma, Cartas.item(TipoCarta.GOBLIN_BRUTO, NivelCarta.RARA));
        m.getSlot(BancadaCartasMenu.SLOT_ARMA).set(arma);
        int k = 9;
        for (TipoCarta tipo : TipoCarta.values()) {
            if (k < 36) p.getInventory().setItem(k++, new ItemStack(Cartas.item(tipo, tipo.campeao() ? NivelCarta.CAMPEAO : NivelCarta.values()[k % 4]), 3));
        }
    }

    private static void foto(String nome) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, nome + ".png", mc.getMainRenderTarget(), c -> {});
    }

    private CapturasCliente() {}
}
