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
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.PatrulhaOrc;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.guia.cliente.GuiaScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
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
    /** gradlew runClient -Pcapturas=so:montaria: so as telas cujo nome comeca assim, sem o filme dos golpes. */
    private static final String SO = System.getProperty("povos.capturas.tela", "").startsWith("so:") ? System.getProperty("povos.capturas.tela").substring(3) : "";
    private static int t = 0;
    private static CenaGolpes filme;

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        if (!LIGADO || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) passarAviso(mc);
        if ("arte".equals(System.getProperty("povos.capturas.tela"))) {      // fotos para o fundo da tela inicial
            CenaArte.tick(mc);
            return;
        }
        if ("inicio".equals(System.getProperty("povos.capturas.tela"))) {
            CenaInicio.tick(mc);
            return;
        }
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
        if (SO.equals("enfeites") || SO.equals("terra") || SO.equals("mar") || SO.equals("nether")) {      // filme e medicao dos bichos de enfeite; filme dos de terra firme
            if (t < 60) return;
            if (filme != null && filme.terminou()) mc.stop();
            else if (filme == null && (SO.equals("terra") ? CenaEnfeites.terra(mc, CapturasCliente::servidor) : SO.equals("mar") ? CenaEnfeites.mar(mc, CapturasCliente::servidor) : SO.equals("nether") ? CenaEnfeites.fora(mc, CapturasCliente::servidor) : CenaEnfeites.tick(mc, CapturasCliente::servidor))) mc.setScreen(filme = new CenaGolpes(SO));
            return;
        }
        if (t == 20) servidor(p -> p.setGameMode(net.minecraft.world.level.GameType.CREATIVE));     // sobraram monstros dos testes neste mundo
        if (t == 60) servidor(CapturasCliente::abrirBancada);
        if (t == 90) foto("bancada");
        fotografarGancho(mc);
        fotografarAxe(mc);
        fotografarMirana(mc);
        fotografarDruida(mc);
        fotografarLich(mc);
        CenaInvoker.fotografar(mc);
        if (CenaAssobio.quadro()) foto("assobio_filme_" + CenaAssobio.numero());
        int passo = (t - 95) / 25, resto = (t - 95) % 25;
        if (t < 95) return;
        if (passo >= TELAS.size()) {
            boolean bichos = SO.startsWith("filme");
            if (!SO.isEmpty() && !bichos) mc.stop();
            else if (filme == null) mc.setScreen(filme = new CenaGolpes(bichos ? "bichos" : ""));
            else if (filme.terminou()) mc.stop();
        } else if (resto == 0) {
            TELAS.get(passo).abrir().run();
        } else if (resto == 20) {
            foto(TELAS.get(passo).nome());
        }
    }

    /** Mundo com dimensao nova pede confirmacao ao abrir ("configuracoes experimentais"); aqui nao ha ninguem para clicar. */
    private static void passarAviso(Minecraft mc) {
        int botao = mc.screen instanceof net.minecraft.client.gui.screens.BackupConfirmScreen ? 1
                : mc.screen instanceof net.minecraft.client.gui.screens.ConfirmScreen ? 0 : -1;
        if (botao < 0) return;
        var botoes = mc.screen.children().stream().filter(b -> b instanceof net.minecraft.client.gui.components.Button)
                .map(b -> (net.minecraft.client.gui.components.Button) b).toList();
        com.mojang.logging.LogUtils.getLogger().info("Aviso ao abrir o mundo: {} / {}", mc.screen.getTitle().getString(), botoes.get(botao).getMessage().getString());
        botoes.get(botao).onPress();
    }

    @SubscribeEvent
    public static void aoQuadro(TickEvent.RenderTickEvent event) {
        if (LIGADO && event.phase == TickEvent.Phase.END) CenaEnfeites.quadro();
    }

    private record Tela(String nome, Runnable abrir) {}

    private static net.minecraft.world.item.ItemStack item(String id) {
        return new net.minecraft.world.item.ItemStack(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(com.povosdomundo.PovosDoMundo.MOD_ID, id)));
    }

    /** As dicas dos itens, uma embaixo da outra, como aparecem na mochila. */
    private static final class Dicas extends net.minecraft.client.gui.screens.Screen {
        private final net.minecraft.world.item.ItemStack[] itens;

        private Dicas(net.minecraft.world.item.ItemStack... itens) {
            super(net.minecraft.network.chat.Component.empty());
            this.itens = itens;
        }

        @Override
        public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float parte) {
            renderBackground(g);
            for (int i = 0; i < itens.length; i++) {
                g.renderItem(itens[i], 16, 26 + i * 112);
                g.renderTooltip(font, itens[i], 34, 36 + i * 112);
            }
        }
    }

    private static final java.util.List<Tela> TODAS = java.util.List.of(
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
            new Tela("livro_atributos", () -> GuiaScreen.abrir(10, 3)),
            new Tela("livro_jornada", () -> GuiaScreen.abrir(0, 1)),
            new Tela("livro_orc", () -> GuiaScreen.abrir(6, 0)),
            new Tela("livro_javali_guerra", () -> GuiaScreen.abrir(6, 5)),
            new Tela("livro_campeao_orc", () -> GuiaScreen.abrir(6, 6)),
            new Tela("carta_orc", () -> CartaScreen.abrir(Cartas.item(TipoCarta.ORC_BERSERKER, NivelCarta.LENDARIA))),
            new Tela("carta_javali_guerra", () -> CartaScreen.abrir(Cartas.item(TipoCarta.JAVALI_GUERRA, NivelCarta.RARA))),
            new Tela("carta_campeao_orc", () -> CartaScreen.abrir(Cartas.item(TipoCarta.CAMPEAO_ORC, NivelCarta.CAMPEAO))),
            new Tela("mao_machado_orc", () -> naMao(ModItems.MACHADO_ORC.get())),
            new Tela("mao_machado_duplo", () -> naMao(ModItems.MACHADO_DUPLO.get())),
            new Tela("mao_cajado_presas", () -> naMao(ModItems.CAJADO_PRESAS.get())),
            new Tela("mao_espada_tumba", () -> naMao(ModItems.ESPADA_TUMBA.get())),
            new Tela("mao_cutelo", () -> naMao(ModItems.CUTELO_CRIPTA.get())),
            new Tela("mao_cajado_almas", () -> naMao(ModItems.CAJADO_ALMAS.get())),
            new Tela("mao_arco_ossos", () -> naMao(ModItems.ARCO_OSSOS.get())),
            new Tela("mao_martelo_prisma", () -> naMao(ModItems.MARTELO_PRISMA.get())),
            new Tela("mao_lanca_prisma", () -> naMao(ModItems.LANCA_PRISMA.get())),
            new Tela("mao_arco_prisma", () -> naMao(ModItems.ARCO_PRISMA.get())),
            new Tela("mao_cajado_luz", () -> naMao(ModItems.CAJADO_LUZ.get())),
            new Tela("mao_cutelo_acougueiro", () -> naMao(ModItems.CUTELO_ACOUGUEIRO.get())),
            new Tela("mao_gancho_acougueiro", () -> naMao(ModItems.GANCHO_ACOUGUEIRO.get())),
            new Tela("mao_cajado_urso", () -> naMao(ModItems.CAJADO_URSO.get())),
            new Tela("mao_garras_urso", () -> naMao(ModItems.GARRAS_URSO.get())),
            new Tela("mao_arco_lunar", () -> naMao(ModItems.ARCO_LUNAR.get())),
            new Tela("mao_lanca_luar", () -> naMao(ModItems.LANCA_LUAR.get())),
            new Tela("mao_machado_redemoinho", () -> naMao(ModItems.MACHADO_REDEMOINHO.get())),
            new Tela("mao_machadinha_provocador", () -> naMao(ModItems.MACHADINHA_PROVOCADOR.get())),
            new Tela("mao_lasca", () -> naMao(ModItems.LASCA_RUBRA.get())),
            new Tela("mao_elo", () -> naMao(ModItems.ELO_MALDITO.get())),
            new Tela("livro_exilado", () -> GuiaScreen.abrir(8, 0)),
            new Tela("livro_curandeiro", () -> GuiaScreen.abrir(8, 4)),
            new Tela("livro_campeao_exilado", () -> GuiaScreen.abrir(8, 5)),
            new Tela("carta_vindicante", () -> CartaScreen.abrir(Cartas.item(TipoCarta.EXILADO_VINDICANTE, NivelCarta.LENDARIA))),
            new Tela("carta_sentinela", () -> CartaScreen.abrir(Cartas.item(TipoCarta.EXILADO_SENTINELA, NivelCarta.LENDARIA))),
            new Tela("carta_cacador_exilado", () -> CartaScreen.abrir(Cartas.item(TipoCarta.EXILADO_CACADOR, NivelCarta.RARA))),
            new Tela("carta_curandeiro", () -> CartaScreen.abrir(Cartas.item(TipoCarta.EXILADO_CURANDEIRO, NivelCarta.MEDIA))),
            new Tela("carta_campeao_exilado", () -> CartaScreen.abrir(Cartas.item(TipoCarta.CAMPEAO_EXILADO, NivelCarta.CAMPEAO))),
            new Tela("patrulha_1", () -> servidor(CapturasCliente::patrulha)),
            new Tela("patrulha_2", CapturasCliente::virarPatrulha),
            new Tela("patrulha_3", () -> { }),
            new Tela("acampamento_0", () -> servidor(CapturasCliente::acampamento)),
            new Tela("acampamento_1", () -> { }),
            new Tela("acampamento_alto", () -> servidor(p -> camera(p, 0, 46, -52, 0, 42))),
            new Tela("acampamento_arena", () -> servidor(p -> camera(p, 9, 5, -12, 37, 18))),
            new Tela("acampamento_chao", () -> servidor(p -> camera(p, 0, 4, 16, 200, 8))),
            new Tela("lugar_orc", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.ORC, 1))),
            new Tela("lugar_lizardfolk", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.LIZARDFOLK, 9))),
            new Tela("lugar_goblin", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.GOBLIN, 1))),
            new Tela("lugar_kobold", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.KOBOLD, 3))),
            new Tela("livro_atributos_peca", () -> GuiaScreen.abrir(10, 4)),
            new Tela("livro_cartas_campeao", () -> GuiaScreen.abrir(10, 5)),
            new Tela("livro_morto", () -> GuiaScreen.abrir(7, 0)),
            new Tela("livro_necromante", () -> GuiaScreen.abrir(7, 4)),
            new Tela("livro_campeao_morto", () -> GuiaScreen.abrir(7, 5)),
            new Tela("carta_carnical", () -> CartaScreen.abrir(Cartas.item(TipoCarta.MORTO_CARNICAL, NivelCarta.RARA))),
            new Tela("carta_arqueiro_ossudo", () -> CartaScreen.abrir(Cartas.item(TipoCarta.MORTO_ARQUEIRO, NivelCarta.LENDARIA))),
            new Tela("carta_necromante", () -> CartaScreen.abrir(Cartas.item(TipoCarta.MORTO_NECROMANTE, NivelCarta.LENDARIA))),
            new Tela("carta_campeao_morto", () -> CartaScreen.abrir(Cartas.item(TipoCarta.CAMPEAO_MORTO, NivelCarta.CAMPEAO))),
            new Tela("cripta_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CapturasCliente::cripta);
            }),
            new Tela("cripta_1", () -> { }),
            new Tela("cripta_2", () -> { }),
            new Tela("cripta_fora", () -> servidor(p -> naCripta(p, 36, 9, 8, -10, 22, false))),
            new Tela("cripta_alto", () -> servidor(p -> naCripta(p, 62, 24, 16, 50, 42, false))),
            new Tela("lugar_morto", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.MORTO, 6))),
            new Tela("lugar_elfo", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.ELFO, 7))),
            new Tela("lugar_anao", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.ANAO, 4))),
            new Tela("lugar_exilado", () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(new com.povosdomundo.lugares.Chegada.Aviso(com.povosdomundo.lugares.Lugar.Tipo.EXILADO, 1))),
            new Tela("cripta_nave", () -> servidor(p -> naCripta(p, 39, 3, 32, 0, 14, false))),
            new Tela("cripta_capela", () -> servidor(p -> naCripta(p, 60, -9, 47, 270, 14, true))),
            new Tela("cripta_sarcofagos", () -> servidor(p -> naCripta(p, 27, -9, 41, 0, 16, true))),
            new Tela("cripta_ossario", () -> servidor(p -> naCripta(p, 60, -9, 17, 180, 14, true))),
            new Tela("cripta_oficina", () -> servidor(p -> naCripta(p, 54, -9, 36, 135, 14, true))),
            new Tela("cripta_cadeia", () -> servidor(p -> naCripta(p, 44, -9, 11, 90, 12, true))),
            new Tela("cripta_biblioteca", () -> servidor(p -> naCripta(p, 40, -21, 61, 135, 14, true))),
            new Tela("cripta_almas", () -> servidor(p -> naCripta(p, 62, -20, 33, 135, 18, true))),
            new Tela("cripta_trono", () -> servidor(p -> naCripta(p, 15, -19, 53, 180, 10, true))),
            new Tela("cripta_trono_real", () -> servidor(p -> naCripta(p, 15, -20, 53, 180, 8, false))),
            new Tela("cripta_rei", () -> servidor(p -> naCripta(p, 15, -21, 40, 180, -4, true))),
            new Tela("nave_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CapturasCliente::nave);
            }),
            new Tela("nave_1", () -> { }),
            new Tela("nave_2", () -> { }),
            new Tela("nave_frente", () -> servidor(p -> naCripta(p, 30, 4, -8, 0, 4, false))),
            new Tela("nave_alto", () -> servidor(p -> naCripta(p, 66, 34, 2, 50, 38, false))),
            new Tela("nave_lado", () -> servidor(p -> naCripta(p, 72, 8, 42, 90, 8, false))),
            new Tela("nave_atras", () -> servidor(p -> naCripta(p, 4, 20, 82, 215, 24, false))),
            new Tela("nave_porao", () -> servidor(p -> naCripta(p, 30, 3, 16, 0, 12, true))),
            new Tela("nave_enfermaria", () -> servidor(p -> naCripta(p, 30, 2, 26, 0, 14, true))),
            new Tela("nave_motor", () -> servidor(p -> naCripta(p, 25, 2, 38, -40, 10, true))),
            new Tela("nave_ponte", () -> servidor(p -> naCripta(p, 30, -1, 51, 0, 12, true))),
            new Tela("nave_comandante", () -> servidor(p -> naCripta(p, 30, -3, 60, 180, -2, true))),
            new Tela("nave_prisao", () -> servidor(p -> naCripta(p, 42, 3, 20, -50, 8, false))),
            new Tela("nave_oficina", () -> servidor(p -> naCripta(p, 22, 3, 7, 60, 8, false))),
            new Tela("livro_portal", () -> GuiaScreen.abrir(0, 4)),
            new Tela("livro_arena", () -> GuiaScreen.abrir(9, 0)),
            new Tela("livro_pudge", () -> GuiaScreen.abrir(9, 1)),
            new Tela("livro_lich", () -> GuiaScreen.abrir(9, 5)),
            new Tela("carta_lich", () -> CartaScreen.abrir(Cartas.item(TipoCarta.LICH, NivelCarta.BOSS))),
            new Tela("forja_vazia", () -> servidor(p -> abrirForja(p, null, 0))),
            new Tela("forja_falta", () -> servidor(p -> abrirForja(p, lendaria(ModItems.ESPADA_ELFICA.get()), 1))),
            new Tela("forja_pronta", () -> servidor(p -> abrirForja(p, com.povosdomundo.forja.Melhoria.comNivel(lendaria(ModItems.FOICE_GEADA.get()), 4), 2))),
            new Tela("forja_peca", () -> servidor(p -> abrirForja(p, com.povosdomundo.forja.Melhoria.comNivel(lendaria(ModItems.PEITORAL_ANAO.get()), 2), 2))),
            new Tela("forja_maximo", () -> servidor(p -> abrirForja(p, com.povosdomundo.forja.Melhoria.comNivel(lendaria(ModItems.ADAGA_SERRILHADA.get()), 5), 0))),
            new Tela("livro_forja", () -> GuiaScreen.abrir(0, 5)),
            new Tela("livro_jakiro", () -> GuiaScreen.abrir(9, 6)),
            new Tela("carta_jakiro", () -> CartaScreen.abrir(Cartas.item(TipoCarta.JAKIRO, NivelCarta.BOSS))),
            new Tela("livro_druida", () -> GuiaScreen.abrir(9, 4)),
            new Tela("carta_druida", () -> CartaScreen.abrir(Cartas.item(TipoCarta.LONE_DRUID, NivelCarta.BOSS))),
            new Tela("livro_mirana", () -> GuiaScreen.abrir(9, 3)),
            new Tela("carta_mirana", () -> CartaScreen.abrir(Cartas.item(TipoCarta.MIRANA, NivelCarta.BOSS))),
            new Tela("livro_axe", () -> GuiaScreen.abrir(9, 2)),
            new Tela("carta_axe", () -> CartaScreen.abrir(Cartas.item(TipoCarta.AXE, NivelCarta.BOSS))),
            new Tela("carta_pudge", () -> CartaScreen.abrir(Cartas.item(TipoCarta.PUDGE, NivelCarta.BOSS))),
            new Tela("livro_testemunho", () -> GuiaScreen.abrir(11, 0)),
            new Tela("livro_altar", () -> GuiaScreen.abrir(11, 1)),
            new Tela("livro_invoker", () -> GuiaScreen.abrir(11, 2)),
            new Tela("livro_magias", () -> GuiaScreen.abrir(11, 3)),
            new Tela("carta_invoker", () -> CartaScreen.abrir(Cartas.item(TipoCarta.INVOCADOR, NivelCarta.BOSS))),
            new Tela("invoker_altar_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaInvoker::altar);
            }),
            new Tela("invoker_altar_1", () -> { }),
            new Tela("invoker_altar_2", () -> servidor(CenaInvoker::ritual)),
            new Tela("invoker_ritual_0", () -> { }),
            new Tela("invoker_ritual_1", () -> { }),
            new Tela("invoker_ritual_2", () -> { }),
            new Tela("invoker_ritual_3", () -> { }),
            new Tela("invoker_chegou", () -> { }),
            new Tela("invoker_frente", () -> servidor(CenaInvoker::frente)),
            new Tela("invoker_frente_1", () -> { }),
            new Tela("invoker_estalo_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.ESTALO))),
            new Tela("invoker_estalo_b", () -> { }),
            new Tela("invoker_estalo_c", () -> { }),
            new Tela("invoker_estalo_d", () -> { }),
            new Tela("invoker_fantasma_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.FANTASMA))),
            new Tela("invoker_fantasma_b", () -> { }),
            new Tela("invoker_fantasma_c", () -> { }),
            new Tela("invoker_fantasma_d", () -> { }),
            new Tela("invoker_muralha_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.MURALHA))),
            new Tela("invoker_muralha_b", () -> { }),
            new Tela("invoker_muralha_c", () -> { }),
            new Tela("invoker_muralha_d", () -> { }),
            new Tela("invoker_pulso_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.PULSO))),
            new Tela("invoker_pulso_b", () -> { }),
            new Tela("invoker_pulso_c", () -> { }),
            new Tela("invoker_pulso_d", () -> { }),
            new Tela("invoker_tornado_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.TORNADO))),
            new Tela("invoker_tornado_b", () -> { }),
            new Tela("invoker_tornado_c", () -> { }),
            new Tela("invoker_tornado_d", () -> { }),
            new Tela("invoker_prontidao_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.PRONTIDAO))),
            new Tela("invoker_prontidao_b", () -> { }),
            new Tela("invoker_prontidao_c", () -> { }),
            new Tela("invoker_prontidao_d", () -> { }),
            new Tela("invoker_raio_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.RAIO))),
            new Tela("invoker_raio_b", () -> { }),
            new Tela("invoker_raio_c", () -> { }),
            new Tela("invoker_raio_d", () -> { }),
            new Tela("invoker_forjados_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.FORJADOS))),
            new Tela("invoker_forjados_b", () -> { }),
            new Tela("invoker_forjados_c", () -> { }),
            new Tela("invoker_forjados_d", () -> { }),
            new Tela("invoker_meteoro_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.METEORO))),
            new Tela("invoker_meteoro_b", () -> { }),
            new Tela("invoker_meteoro_c", () -> { }),
            new Tela("invoker_meteoro_d", () -> { }),
            new Tela("invoker_explosao_a", () -> servidor(p -> CenaInvoker.magia(p, com.povosdomundo.invocador.Feitico.EXPLOSAO))),
            new Tela("invoker_explosao_b", () -> { }),
            new Tela("invoker_explosao_c", () -> { }),
            new Tela("invoker_explosao_d", () -> { }),
            new Tela("invoker_cajado", () -> servidor(CenaInvoker::cajado)),
            new Tela("invoker_fim", () -> servidor(CenaInvoker::fim)),
            new Tela("livro_indice_montarias", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("livro_montarias", () -> GuiaScreen.abrir(12, 0)),
            new Tela("livro_lobo", () -> GuiaScreen.abrir(12, 1)),
            new Tela("livro_cervo", () -> GuiaScreen.abrir(12, 2)),
            new Tela("livro_corcel", () -> GuiaScreen.abrir(12, 3)),
            new Tela("livro_dragonete", () -> GuiaScreen.abrir(12, 5)),
            new Tela("livro_crocodilo_gigante", () -> GuiaScreen.abrir(12, 4)),
            new Tela("visual_blocos_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::blocos);
            }),
            new Tela("visual_blocos", () -> { }),
            new Tela("visual_terra_0", () -> servidor(p -> {
                CenaVisual.semBlocos(p);
                CenaVisual.bichos(p, 5000L, CenaVisual.terra());
            })),
            new Tela("visual_terra", () -> { }),
            new Tela("visual_raros_0", () -> servidor(p -> CenaVisual.bichos(p, 5000L, CenaVisual.raros()))),
            new Tela("visual_raros", () -> { }),
            new Tela("visual_selvagens_0", () -> servidor(p -> CenaVisual.bichos(p, 5000L, CenaVisual.selvagens()))),
            new Tela("visual_selvagens", () -> { }),
            new Tela("visual_noite_0", () -> servidor(p -> CenaVisual.bichos(p, 18000L, CenaVisual.raros()))),
            new Tela("visual_noite", () -> { }),
            new Tela("visual_noite_terra_0", () -> servidor(p -> CenaVisual.bichos(p, 18000L, CenaVisual.terra()))),
            new Tela("visual_noite_terra", () -> { }),
            new Tela("visual_bancada", () -> {
                Minecraft.getInstance().options.hideGui = false;
                servidor(p -> p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, quem) -> new com.povosdomundo.cartas.BancadaCartasMenu(id, inv),
                        com.povosdomundo.colecionador.Colecoes.texto("tela"))));
            }),
            new Tela("visual_livro", () -> GuiaScreen.abrir(12, 5)),
            new Tela("visual_livro_guerreiro", () -> GuiaScreen.abrir(6, 2)),
            new Tela("visual_mao_adaga", () -> naMao(ModItems.ADAGA_SERRILHADA.get())),
            new Tela("visual_mao_cajado", () -> naMao(ModItems.CAJADO_TOTEM.get())),
            new Tela("visual_mao_clava", () -> naMao(ModItems.CLAVA_SUCATA.get())),
            new Tela("conjunto_frente_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(p -> CenaVisual.armaduras(p, false));
            }),
            new Tela("conjunto_frente", () -> { }),
            new Tela("conjunto_costas_0", () -> servidor(p -> CenaVisual.armaduras(p, true))),
            new Tela("conjunto_costas", () -> { }),
            new Tela("conjunto_bau", () -> {
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::bau);
            }),
            new Tela("conjunto_livro_materiais", () -> GuiaScreen.abrir(13, 0)),
            new Tela("conjunto_livro_armaduras", () -> GuiaScreen.abrir(13, 1)),
            new Tela("conjunto_livro_bussolas", () -> GuiaScreen.abrir(13, 2)),
            new Tela("conjunto_livro_indice", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("conjunto_guerra_livro_aliancas", () -> GuiaScreen.abrir(14, 4)),
            new Tela("conjunto_guerra_livro_invasoes", () -> GuiaScreen.abrir(14, 5)),
            new Tela("conjunto_guerra_livro_hordas", () -> GuiaScreen.abrir(14, 6)),
            new Tela("conjunto_guerra_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::guerra);
            }),
            new Tela("conjunto_guerra_1", () -> { }),
            new Tela("conjunto_guerra_2", () -> { }),
            new Tela("conjunto_guerra_3", () -> { }),
            new Tela("conjunto_guerra_4", () -> { }),
            new Tela("conjunto_guerra_horda_0", () -> servidor(CenaVisual::horda)),
            new Tela("conjunto_guerra_horda_1", () -> { }),
            new Tela("conjunto_guerra_horda_2", () -> { }),
            new Tela("conjunto_guerra_horda_3", () -> { }),
            new Tela("conjunto_guerra_horda_4", () -> { }),
            new Tela("conjunto_inventario_0", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                CenaVisual.vestir(p, com.povosdomundo.entity.Race.ORC);
            })),
            new Tela("conjunto_inventario", () -> Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player))),
            new Tela("repu_quadros_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::quadros);
            }),
            new Tela("repu_quadros", () -> { }),
            new Tela("repu_barra", () -> {
                Minecraft.getInstance().options.hideGui = false;
                servidor(p -> {
                    CenaVisual.reputacoes(p);
                    com.povosdomundo.reputacao.Reputacao.mudar(p, com.povosdomundo.entity.Race.ORC, 8, false);
                });
            }),
            new Tela("repu_tela", () -> Minecraft.getInstance().setScreen(new com.povosdomundo.reputacao.cliente.ReputacaoScreen())),
            new Tela("repu_quadro_aberto", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::abrirQuadro);
            }),
            new Tela("repu_livro_reputacao", () -> GuiaScreen.abrir(14, 0)),
            new Tela("repu_livro_quadro", () -> GuiaScreen.abrir(14, 1)),
            new Tela("repu_livro_falar", () -> GuiaScreen.abrir(14, 2)),
            new Tela("repu_livro_companheiro", () -> GuiaScreen.abrir(14, 3)),
            new Tela("repu_itens", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::novidadesDaReputacao);
            }),
            new Tela("repu_companheiro_0", () -> servidor(CenaVisual::companheiro)),
            new Tela("repu_companheiro", () -> { }),
            new Tela("alfa_dia_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(p -> CenaVisual.alfas(p, 5000L, false));
            }),
            new Tela("alfa_dia", () -> { }),
            new Tela("alfa_altos_0", () -> servidor(p -> CenaVisual.alfas(p, 5000L, true))),
            new Tela("alfa_altos", () -> { }),
            new Tela("alfa_noite_0", () -> servidor(p -> CenaVisual.alfas(p, 18000L, false))),
            new Tela("alfa_noite", () -> { }),
            new Tela("alfa_trofeus_0", () -> servidor(CenaVisual::trofeus)),
            new Tela("alfa_trofeus", () -> { }),
            new Tela("alfa_montado_0", () -> {
                Minecraft.getInstance().options.hideGui = false;
                Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
                servidor(CenaVisual::montarAlfa);
            }),
            new Tela("alfa_montado", () -> { }),
            new Tela("alfa_montado_costas", () -> Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)),
            new Tela("alfa_livro", () -> {
                Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                GuiaScreen.abrir(15, 0);
            }),
            new Tela("alfa_livro_montar", () -> GuiaScreen.abrir(15, 1)),
            new Tela("alfa_livro_indice", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("colecionador_frente_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(p -> CenaVisual.casaDoColecionador(p, 8.5D, 4.0D, -11.5D, 0.0F, 2.0F));
            }),
            new Tela("colecionador_frente_1", () -> { }),
            new Tela("colecionador_frente_2", () -> { }),
            new Tela("colecionador_frente", () -> { }),
            new Tela("colecionador_lado_0", () -> servidor(p -> CenaVisual.verCasa(p, -8.0D, 9.0D, -9.0D, -42.0F, 14.0F))),
            new Tela("colecionador_lado", () -> { }),
            new Tela("colecionador_dentro_0", () -> servidor(p -> CenaVisual.verCasa(p, 8.5D, 1.4D, 3.6D, 0.0F, 4.0F))),
            new Tela("colecionador_dentro", () -> { }),
            new Tela("colecionador_ele_0", () -> servidor(p -> CenaVisual.verCasa(p, 8.5D, 1.0D, 7.6D, 0.0F, 0.0F))),
            new Tela("colecionador_ele", () -> { }),
            new Tela("colecionador_cartas_0", () -> servidor(p -> CenaVisual.verCasa(p, 6.8D, 1.2D, 7.0D, 90.0F, 2.0F))),
            new Tela("colecionador_cartas", () -> { }),
            new Tela("colecionador_armas_0", () -> servidor(p -> CenaVisual.verCasa(p, 10.2D, 1.2D, 7.0D, -90.0F, 2.0F))),
            new Tela("colecionador_armas", () -> { }),
            new Tela("colecionador_manequim_0", () -> servidor(p -> CenaVisual.verCasa(p, 6.0D, 1.2D, 8.0D, 45.0F, 6.0F))),
            new Tela("colecionador_manequim", () -> { }),
            new Tela("colecionador_tela", () -> {
                Minecraft.getInstance().options.hideGui = false;
                servidor(CapturasCliente::abrirBancada);
            }),
            new Tela("colecionador_livro", () -> GuiaScreen.abrir(10, 2)),
            new Tela("colecionador_bussola", () -> servidor(p -> {
                p.closeContainer();
                p.getInventory().clearContent();
                p.getInventory().setItem(4, new ItemStack(com.povosdomundo.colecionador.Colecoes.BUSSOLA.get()));
                p.getInventory().setItem(5, new ItemStack(com.povosdomundo.colecionador.Colecoes.OVO.get()));
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            })),
            new Tela("covil_dentro_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::covil);
            }),
            new Tela("covil_dentro_1", () -> { }),
            new Tela("covil_dentro", () -> { }),
            new Tela("covil_guardiao_0", () -> servidor(p -> CenaVisual.guardiao(p, false))),
            new Tela("covil_guardiao", () -> { }),
            new Tela("covil_perto_0", () -> servidor(p -> CenaVisual.guardiao(p, true))),
            new Tela("covil_perto", () -> { }),
            new Tela("covil_espera_0", () -> {
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::covilVazio);
            }),
            new Tela("covil_espera", () -> { }),
            new Tela("covil_livro", () -> GuiaScreen.abrir(15, 2)),
            new Tela("covil_livro_guardiao", () -> GuiaScreen.abrir(15, 3)),
            new Tela("covil_livro_aegis", () -> GuiaScreen.abrir(15, 4)),
            new Tela("covil_itens", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::itensDoCovil);
            }),
            new Tela("ferr_quadros_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::ferramentas);
            }),
            new Tela("ferr_quadros", () -> { }),
            new Tela("ferr_boneco_0", () -> servidor(CenaVisual::boneco)),
            new Tela("ferr_boneco", () -> { }),
            new Tela("ferr_trepadeira_0", () -> servidor(CenaVisual::trepadeira)),
            new Tela("ferr_trepadeira", () -> { }),
            new Tela("ferr_eco_0", () -> servidor(CenaVisual::parede)),
            new Tela("ferr_eco_1", () -> { }),
            new Tela("ferr_eco", () -> com.povosdomundo.ferramentas.cliente.EcoCliente.ecoar(Minecraft.getInstance().player)),
            new Tela("ferr_corda_0", () -> {
                Minecraft.getInstance().player.getInventory().selected = 0;
                servidor(CenaVisual::corda);
            }),
            new Tela("ferr_corda", () -> Minecraft.getInstance().options.keyUse.setDown(true)),      // o clique de verdade: soltar o botao recolhe a corda
            new Tela("ferr_corda_costas", () -> Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK)),
            new Tela("ferr_livro", () -> {
                Minecraft.getInstance().options.keyUse.setDown(false);
                Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                GuiaScreen.abrir(13, 3);
            }),
            new Tela("ferr_livro_2", () -> GuiaScreen.abrir(13, 4)),
            new Tela("ferr_livro_3", () -> GuiaScreen.abrir(13, 5)),
            new Tela("ferr_itens", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::itensDasFerramentas);
            }),
            new Tela("ilha_fora_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::ilha);
            }),
            new Tela("ilha_fora", () -> { }),
            new Tela("ilha_cara_0", () -> servidor(CenaVisual::ilhaDeFrente)),
            new Tela("ilha_cara", () -> { }),
            new Tela("ilha_sobe_0", () -> servidor(CenaVisual::ilhaSubir)),
            new Tela("ilha_sobe_1", () -> {      // sobe andando para a frente, com a tecla de verdade
                Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                Minecraft.getInstance().options.keyUp.setDown(true);
            }),
            new Tela("ilha_sobe", () -> CenaVisual.medir("subindo")),
            new Tela("ilha_sobe_2", () -> CenaVisual.medir("subindo 2")),
            new Tela("ilha_sobe_3", () -> CenaVisual.medir("subindo mais")),
            new Tela("ilha_sobe_4", () -> CenaVisual.medir("subindo 4")),
            new Tela("ilha_alto", () -> {
                Minecraft.getInstance().options.keyUp.setDown(false);
                CenaVisual.medir("no alto");
            }),
            new Tela("ilha_alto_1", () -> {
                Minecraft.getInstance().options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                servidor(CenaVisual::ilhaAlto);
            }),
            new Tela("ilha_alto_2", () -> CenaVisual.medir("no alto, um pouco depois")),
            new Tela("ilha_mapa", () -> {
                Minecraft.getInstance().options.hideGui = false;
                var p = Minecraft.getInstance().player;
                p.setXRot(65.0F);
                for (int i = 0; i < 9; i++) if (p.getInventory().getItem(i).is(net.minecraft.world.item.Items.FILLED_MAP)) p.getInventory().selected = i;
            }),
            new Tela("ilha_grande_0", () -> {
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::montariaGrande);
            }),
            new Tela("ilha_grande", () -> { }),
            new Tela("ilha_livro", () -> GuiaScreen.abrir(16, 0)),
            new Tela("ilha_livro_2", () -> GuiaScreen.abrir(16, 1)),
            new Tela("ilha_livro_3", () -> GuiaScreen.abrir(16, 2)),
            new Tela("lenda_curupira_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::curupira);
            }),
            new Tela("lenda_curupira", () -> { }),
            new Tela("lenda_costas", () -> servidor(CenaVisual::curupiraCostas)),
            new Tela("lenda_costas_2", () -> { }),
            new Tela("lenda_boitata_0", () -> servidor(CenaVisual::boitata)),
            new Tela("lenda_boitata_1", () -> { }),
            new Tela("lenda_boitata_2", () -> { }),
            new Tela("lenda_boitata_3", () -> servidor(CenaVisual::boitataDePerto)),
            new Tela("lenda_longe", () -> servidor(CenaVisual::boitataDeLonge)),
            new Tela("lenda_tocha_0", () -> servidor(CenaVisual::tochas)),
            new Tela("lenda_tocha", () -> { }),
            new Tela("lenda_livro_1", () -> GuiaScreen.abrir(16, 3)),
            new Tela("lenda_livro_2", () -> GuiaScreen.abrir(16, 4)),
            new Tela("lenda_livro_3", () -> GuiaScreen.abrir(16, 5)),
            new Tela("lenda_livro_4", () -> GuiaScreen.abrir(16, 6)),
            new Tela("fera_manada_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::manada);
            }),
            new Tela("fera_manada", () -> { }),
            new Tela("fera_manada_2", () -> { }),
            new Tela("fera_lebre_0", () -> servidor(CenaVisual::lebres)),
            new Tela("fera_lebre", () -> { }),
            new Tela("fera_capivara_0", () -> servidor(CenaVisual::capivaras)),
            new Tela("fera_capivara", () -> { }),
            new Tela("fera_laco_0", () -> servidor(CenaVisual::lacos)),
            new Tela("fera_laco", () -> { }),
            new Tela("fera_mochila_0", () -> servidor(CenaVisual::mochilaDeCaca)),
            new Tela("fera_mochila", () -> Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player))),
            new Tela("fera_livro_0", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("fera_livro_1", () -> GuiaScreen.abrir(17, 0)),
            new Tela("fera_livro_2", () -> GuiaScreen.abrir(17, 1)),
            new Tela("fera_livro_3", () -> GuiaScreen.abrir(17, 2)),
            new Tela("fera_livro_4", () -> GuiaScreen.abrir(17, 3)),
            new Tela("fera_livro_5", () -> GuiaScreen.abrir(17, 4)),
            new Tela("devora_estagios_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = true;
                servidor(CenaVisual::devoradores);
            }),
            new Tela("devora_estagios", () -> { }),
            new Tela("devora_estagios_2", () -> { }),
            new Tela("devora_suga_0", () -> servidor(CenaVisual::devoradorSuga)),
            new Tela("devora_suga", () -> servidor(CenaVisual::devoradorSuga)),
            new Tela("devora_suga_2", () -> { }),
            new Tela("devora_livro_1", () -> GuiaScreen.abrir(17, 5)),
            new Tela("devora_livro_2", () -> GuiaScreen.abrir(17, 6)),
            new Tela("contrato_fera_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::feraDeContrato);
            }),
            new Tela("contrato_fera", () -> { }),
            new Tela("contrato_fera_2", () -> { }),
            new Tela("contrato_dia_rasga_monte_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.RASGA_MONTE))),
            new Tela("contrato_dia_rasga_monte", () -> { }),
            new Tela("contrato_dia_viuva_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.VIUVA))),
            new Tela("contrato_dia_viuva", () -> { }),
            new Tela("contrato_dia_mordida_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.MORDIDA))),
            new Tela("contrato_dia_mordida", () -> { }),
            new Tela("contrato_dia_quebra_cerca_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.QUEBRA_CERCA))),
            new Tela("contrato_dia_quebra_cerca", () -> { }),
            new Tela("contrato_dia_raiz_negra_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.RAIZ_NEGRA))),
            new Tela("contrato_dia_raiz_negra", () -> { }),
            new Tela("contrato_dia_conde_0", () -> servidor(p -> CenaVisual.feraDeDia(p, com.povosdomundo.contrato.Contrato.CONDE))),
            new Tela("contrato_dia_conde", () -> { }),
            new Tela("contrato_noite_viuva_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.VIUVA, 18000L, 190.0F))),
            new Tela("contrato_noite_viuva", () -> { }),
            new Tela("contrato_noite_raiz_negra_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.RAIZ_NEGRA, 18000L, 190.0F))),
            new Tela("contrato_noite_raiz_negra", () -> { }),
            new Tela("contrato_noite_conde_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.CONDE, 18000L, 190.0F))),
            new Tela("contrato_noite_conde", () -> { }),
            new Tela("contrato_noite_quebra_cerca_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.QUEBRA_CERCA, 18000L, 190.0F))),
            new Tela("contrato_noite_quebra_cerca", () -> { }),
            new Tela("contrato_noite_mordida_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.MORDIDA, 18000L, 190.0F))),
            new Tela("contrato_noite_mordida", () -> { }),
            new Tela("contrato_lado_quebra_cerca_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.QUEBRA_CERCA, 6000L, 80.0F))),
            new Tela("contrato_lado_quebra_cerca", () -> { }),
            new Tela("contrato_lado_mordida_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.MORDIDA, 6000L, 80.0F))),
            new Tela("contrato_lado_mordida", () -> { }),
            new Tela("contrato_lado_viuva_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.VIUVA, 6000L, 80.0F))),
            new Tela("contrato_lado_viuva", () -> { }),
            new Tela("contrato_costas_conde_0", () -> servidor(p -> CenaVisual.fera(p, com.povosdomundo.contrato.Contrato.CONDE, 18000L, 20.0F))),
            new Tela("contrato_costas_conde", () -> { }),
            new Tela("contrato_quadro", () -> servidor(CenaVisual::abrirQuadro)),
            new Tela("contrato_quadro_2", () -> { }),
            new Tela("contrato_livro", () -> GuiaScreen.abrir(17, 7)),
            new Tela("idioma_itens", () -> Minecraft.getInstance().setScreen(new Dicas(
                    com.povosdomundo.contrato.CartazItem.de(com.povosdomundo.contrato.Contrato.VIUVA), item("picareta_eco"), item("botas_kobold")))),
            new Tela("idioma_carta", () -> CartaScreen.abrir(Cartas.item(TipoCarta.PUDGE, NivelCarta.BOSS))),
            new Tela("idioma_livro", () -> GuiaScreen.abrir(17, 7)),
            new Tela("contrato_mochila_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::cartazes);
            }),
            new Tela("contrato_mochila", () -> { }),
            new Tela("rival_volta_0", () -> {
                Minecraft.getInstance().setScreen(null);
                Minecraft.getInstance().options.hideGui = false;
                servidor(CenaVisual::rivalVolta);
            }),
            new Tela("rival_volta", () -> { }),
            new Tela("rival_marcas_0", () -> servidor(CenaVisual::rivalMarcas)),
            new Tela("rival_marcas", () -> servidor(CenaVisual::rivalPintar)),
            new Tela("rival_marcas_2", () -> { }),
            new Tela("rival_livro", () -> GuiaScreen.abrir(14, 7)),
            new Tela("cozinha_mesa_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::cozinha);
            }),
            new Tela("cozinha_mesa", () -> { }),
            new Tela("cozinha_mochila", () -> Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player))),
            new Tela("cozinha_livro", () -> GuiaScreen.abrir(18, 1)),
            new Tela("cozinha_indice", () -> GuiaScreen.abrir(-1, 0)),
            new Tela("assobio_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaAssobio::preparar);
            }),
            new Tela("assobio_1", () -> { }),
            new Tela("assobio_casa", () -> { }),
            new Tela("assobio_longe_0", () -> servidor(CenaAssobio::irParaLonge)),
            new Tela("assobio_longe_1", () -> { }),
            new Tela("assobio_lista", () -> servidor(com.povosdomundo.assobio.RedeAssobio::mostrar)),
            new Tela("assobio_corre_0", () -> {
                Minecraft.getInstance().setScreen(null);
                CenaAssobio.filmar();
                com.povosdomundo.assobio.RedeAssobio.mandar(new com.povosdomundo.assobio.RedeAssobio.Chamar(java.util.Optional.empty()));
            }),
            new Tela("assobio_corre_1", () -> { }),
            new Tela("assobio_corre_2", () -> { }),
            new Tela("assobio_corre_3", () -> { }),
            new Tela("assobio_corre_4", () -> { }),
            new Tela("assobio_livro", () -> GuiaScreen.abrir(12, 1)),
            new Tela("filme_bichos_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::bichosSoltos);
            }),
            new Tela("filme_bichos_1", () -> { }),
            new Tela("filme_bichos_2", () -> { }),
            new Tela("filme_bichos_3", () -> { }),
            new Tela("filme_bichos_4", () -> { }),
            new Tela("filme_bichos_5", () -> { }),
            new Tela("bichos_todos_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::bichos);
            }),
            new Tela("bichos_todos", () -> { }),
            new Tela("bichos_esquerda_0", () -> servidor(p -> CenaVisual.bichosDePerto(p, 2.8D))),
            new Tela("bichos_esquerda", () -> { }),
            new Tela("bichos_direita_0", () -> servidor(p -> CenaVisual.bichosDePerto(p, -2.4D))),
            new Tela("bichos_direita", () -> { }),
            new Tela("bichos_todos_1", () -> servidor(p -> p.teleportTo(p.serverLevel(), p.getX() + 2.6D, p.getY() + 0.4D, p.getZ() - 2.2D, 0.0F, 18.0F))),
            new Tela("bichos_todos_2", () -> { }),
            new Tela("bichos_bola_0", () -> servidor(p -> CenaVisual.bichosDePerto(p, 2.8D))),
            new Tela("bichos_bola_1", () -> servidor(CenaVisual::tatuBola)),
            new Tela("bichos_livro_1", () -> GuiaScreen.abrir(18, 3)),
            new Tela("bichos_livro_2", () -> GuiaScreen.abrir(18, 7)),
            new Tela("bichos_livro_3", () -> GuiaScreen.abrir(18, 4)),
            new Tela("moeda_chao_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::moeda);
            }),
            new Tela("moeda_chao", () -> { }),
            new Tela("moeda_loja", () -> servidor(CenaVisual::moedaLoja)),
            new Tela("moeda_loja_2", () -> { }),
            new Tela("moeda_quadro", () -> servidor(CenaVisual::abrirQuadro)),
            new Tela("moeda_mochila", () -> Minecraft.getInstance().setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(Minecraft.getInstance().player))),
            new Tela("moeda_livro", () -> GuiaScreen.abrir(13, 1)),
            new Tela("contratar_quadros_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaVisual::quadros);
            }),
            new Tela("contratar_0", () -> servidor(p -> CenaVisual.quadroDeGuerreiros(p, 45))),
            new Tela("contratar_missoes", () -> { }),
            new Tela("contratar_amigo", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.reputacao.cliente.QuadroScreen q) q.aba(true); }),
            new Tela("contratar_1", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.quadroDeGuerreiros(p, 90)); }),
            new Tela("contratar_aliado", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.reputacao.cliente.QuadroScreen q) q.aba(true); }),
            new Tela("contratar_2", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::contratados); }),
            new Tela("contratar_dupla", () -> { }),
            new Tela("contratar_livro", () -> GuiaScreen.abrir(13, 7)),
            new Tela("vila_0", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::marcoDaVila); }),
            new Tela("vila_marco", () -> { }),
            new Tela("vila_catalogo", () -> servidor(CenaVisual::abrirMarco)),
            new Tela("vila_salao", () -> verNoMarco(com.povosdomundo.vila.Construcao.SALAO_REI)),
            new Tela("vila_copa", () -> verNoMarco(com.povosdomundo.vila.Construcao.CASA_2)),
            new Tela("vila_orc", () -> verNoMarco(com.povosdomundo.vila.Construcao.TENDA_FAMILIA)),
            new Tela("vila_observatorio", () -> verNoMarco(com.povosdomundo.vila.Construcao.OBSERVATORIO)),
            new Tela("vila_sombra", () -> {
                verNoMarco(com.povosdomundo.vila.Construcao.TORRE_GUARDA);
                if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.noChao();
                servidor(CenaVisual::olharOTerreno);
            }),
            new Tela("vila_materiais", () -> servidor(CenaVisual::contratarObra)),
            new Tela("vila_obra_0", () -> servidor(CenaVisual::adiantarObra)),
            new Tela("vila_obra", () -> { }),
            new Tela("vila_erguendo", () -> servidor(CenaVisual::abrirMarco)),
            new Tela("vila_goblin_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.GOBLIN)); }),
            new Tela("vila_goblin_1", () -> { }),
            new Tela("vila_goblin_2", () -> { }),
            new Tela("vila_kobold_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.KOBOLD)); }),
            new Tela("vila_kobold_1", () -> { }),
            new Tela("vila_kobold_2", () -> { }),
            new Tela("vila_lizardfolk_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.LIZARDFOLK)); }),
            new Tela("vila_lizardfolk_1", () -> { }),
            new Tela("vila_lizardfolk_2", () -> { }),
            new Tela("vila_anao_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.ANAO)); }),
            new Tela("vila_anao_1", () -> { }),
            new Tela("vila_anao_2", () -> { }),
            new Tela("vila_elfo_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.ELFO)); }),
            new Tela("vila_elfo_1", () -> { }),
            new Tela("vila_elfo_2", () -> { }),
            new Tela("vila_orc_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.ORC)); }),
            new Tela("vila_orc_1", () -> { }),
            new Tela("vila_orc_2", () -> { }),
            new Tela("vila_exilado_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.galeria(p, com.povosdomundo.entity.Race.EXILADO)); }),
            new Tela("vila_exilado_1", () -> { }),
            new Tela("vila_exilado_2", () -> { }),
            new Tela("vila_livro", () -> GuiaScreen.abrir(19, 0)),
            new Tela("vila_livro_2", () -> GuiaScreen.abrir(19, 1)),
            new Tela("vila_livro_3", () -> GuiaScreen.abrir(19, 2)),
            new Tela("vila_livro_4", () -> GuiaScreen.abrir(19, 3)),
            new Tela("terreno_0", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::marcoDaVila); }),
            new Tela("terreno_marco", () -> servidor(CenaVisual::abrirMarco)),
            new Tela("terreno_trancada", () -> verNoMarco(com.povosdomundo.vila.Construcao.TORRE_GUARDA)),
            new Tela("terreno_morro", () -> servidor(CenaVisual::terrenoTorto)),
            new Tela("terreno_vermelho", () -> {
                verNoMarco(com.povosdomundo.vila.Construcao.CASA_PEDRA);
                if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.noChao();
            }),
            new Tela("terreno_vermelho_1", () -> { }),
            new Tela("terreno_nivelar_0", com.povosdomundo.vila.cliente.SombraCliente::usar),
            new Tela("terreno_nivelar", () -> { }),
            new Tela("terreno_plano_0", () -> servidor(CenaVisual::terrenoPlano)),
            new Tela("terreno_plano", () -> { }),
            new Tela("terreno_giro_0", () -> {
                servidor(CenaVisual::abrirMarco);
            }),
            new Tela("terreno_giro_1", () -> {
                verNoMarco(com.povosdomundo.vila.Construcao.CASA_PEDRA);
                if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.noChao();
                com.povosdomundo.vila.cliente.SombraCliente.girar();
            }),
            new Tela("terreno_giro", () -> { }),
            new Tela("terreno_ouro_0", () -> servidor(CenaVisual::melhorarAnao)),
            new Tela("terreno_ouro", () -> verNoMarco(com.povosdomundo.vila.Construcao.TORRE_GUARDA)),
            new Tela("terreno_obra_0", () -> servidor(CenaVisual::obraComEsquadro)),
            new Tela("terreno_obra", () -> { }),
            new Tela("terreno_construtor_0", () -> servidor(CenaVisual::verConstrutor)),
            new Tela("terreno_construtor", () -> { }),
            new Tela("terreno_obra_tela", () -> servidor(CenaVisual::abrirMarco)),
            new Tela("terreno_livro", () -> GuiaScreen.abrir(19, 1)),
            new Tela("terreno_livro_2", () -> GuiaScreen.abrir(19, 2)),
            new Tela("morador_0", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::vilaComMoradores); }),
            new Tela("morador_1", () -> { }),
            new Tela("morador_vila", () -> { }),
            new Tela("morador_tela_0", () -> servidor(CenaVisual::abrirMarco)),
            new Tela("morador_tela", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.verMoradores(2, com.povosdomundo.entity.Race.ORC); }),
            new Tela("morador_vazia", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.verMoradores(4, com.povosdomundo.entity.Race.ELFO); }),
            new Tela("morador_sem_nome", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.verMoradores(4, com.povosdomundo.entity.Race.KOBOLD); }),
            new Tela("morador_livro", () -> GuiaScreen.abrir(19, 4)),
            new Tela("taverna_caneca_rachada_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.CANECA_RACHADA, false)); }),
            new Tela("taverna_caneca_rachada_1", () -> { }),
            new Tela("taverna_caneca_rachada_fora", () -> { }),
            new Tela("taverna_caneca_rachada_2", () -> servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.CANECA_RACHADA, true))),
            new Tela("taverna_caneca_rachada_dentro", () -> { }),
            new Tela("taverna_brasa_brejo_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.BRASA_BREJO, false)); }),
            new Tela("taverna_brasa_brejo_1", () -> { }),
            new Tela("taverna_brasa_brejo_fora", () -> { }),
            new Tela("taverna_brasa_brejo_2", () -> servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.BRASA_BREJO, true))),
            new Tela("taverna_brasa_brejo_dentro", () -> { }),
            new Tela("taverna_ultima_estrela_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.ULTIMA_ESTRELA, false)); }),
            new Tela("taverna_ultima_estrela_1", () -> { }),
            new Tela("taverna_ultima_estrela_fora", () -> { }),
            new Tela("taverna_ultima_estrela_2", () -> servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.ULTIMA_ESTRELA, true))),
            new Tela("taverna_ultima_estrela_dentro", () -> { }),
            new Tela("taverna_presa_escama_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.PRESA_ESCAMA, false)); }),
            new Tela("taverna_presa_escama_1", () -> { }),
            new Tela("taverna_presa_escama_fora", () -> { }),
            new Tela("taverna_presa_escama_2", () -> servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.PRESA_ESCAMA, true))),
            new Tela("taverna_presa_escama_dentro", () -> { }),
            new Tela("taverna_sem_bandeira_0", () -> { Minecraft.getInstance().setScreen(null); servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.SEM_BANDEIRA, false)); }),
            new Tela("taverna_sem_bandeira_1", () -> { }),
            new Tela("taverna_sem_bandeira_fora", () -> { }),
            new Tela("taverna_sem_bandeira_2", () -> servidor(p -> CenaVisual.taverna(p, com.povosdomundo.taverna.Taverna.SEM_BANDEIRA, true))),
            new Tela("taverna_sem_bandeira_dentro", () -> { }),
            new Tela("taverna_tela_0", () -> servidor(p -> CenaVisual.telaDaTaverna(p, com.povosdomundo.taverna.Taverna.SEM_BANDEIRA))),
            new Tela("taverna_tela", () -> { }),
            new Tela("taverna_quadro_0", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::quadroComCaminho); }),
            new Tela("taverna_quadro", () -> { if (Minecraft.getInstance().screen instanceof com.povosdomundo.reputacao.cliente.QuadroScreen q) q.aba(true); }),
            new Tela("taverna_livro", () -> GuiaScreen.abrir(13, 8)),
            new Tela("taverna_livro_contratar", () -> GuiaScreen.abrir(13, 7)),
            new Tela("mina_0", () -> { Minecraft.getInstance().setScreen(null); servidor(CenaVisual::mina); }),
            new Tela("mina_1", () -> { }),
            new Tela("mina_eco_0", () -> com.povosdomundo.ferramentas.cliente.EcoCliente.ecoar(Minecraft.getInstance().player)),
            new Tela("mina_eco", () -> com.povosdomundo.ferramentas.cliente.EcoCliente.ecoar(Minecraft.getInstance().player)),
            new Tela("mina_carta_ratazana", () -> CartaScreen.abrir(Cartas.item(TipoCarta.RATAZANA, NivelCarta.RARA))),
            new Tela("mina_carta_escorpiao", () -> CartaScreen.abrir(Cartas.item(TipoCarta.ESCORPIAO, NivelCarta.LENDARIA))),
            new Tela("mina_livro", () -> GuiaScreen.abrir(0, 6)),
            new Tela("mina_livro_pecas", () -> GuiaScreen.abrir(10, 4)),
            new Tela("montaria_familia_0", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(CenaMontaria::familia);
            }),
            new Tela("montaria_familia", () -> { }),
            new Tela("montaria_cores_0", () -> servidor(CenaMontaria::cores)),
            new Tela("montaria_cores", () -> { }),
            new Tela("montaria_lobo_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 0));
            }),
            new Tela("montaria_lobo", CenaMontaria::lado),
            new Tela("montaria_javali_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 1));
            }),
            new Tela("montaria_javali", CenaMontaria::lado),
            new Tela("montaria_cervo_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 2));
            }),
            new Tela("montaria_cervo", CenaMontaria::lado),
            new Tela("montaria_corcel_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 3));
            }),
            new Tela("montaria_corcel", CenaMontaria::lado),
            new Tela("montaria_dragonete_chao_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 5));
            }),
            new Tela("montaria_dragonete_chao", CenaMontaria::lado),
            new Tela("montaria_dragonete_0", () -> {
                CenaMontaria.olhos();
                servidor(CenaMontaria::voar);
            }),
            new Tela("montaria_dragonete", CenaMontaria::lado),
            new Tela("montaria_crocodilo_0", () -> {
                CenaMontaria.olhos();
                servidor(CenaMontaria::nadar);
            }),
            new Tela("montaria_crocodilo", CenaMontaria::lado),
            new Tela("montaria_passeio_0", () -> {
                CenaMontaria.olhos();
                servidor(p -> CenaMontaria.montar(p, 0));
            }),
            new Tela("montaria_passeio_lobo", () -> CenaMontaria.andar(0.0F)),
            new Tela("montaria_passeio_lobo_1", CenaMontaria::pular),
            new Tela("montaria_passeio_lobo_2", () -> {
                CenaMontaria.parar();
                servidor(p -> CenaMontaria.montar(p, 2));
            }),
            new Tela("montaria_passeio_cervo", CenaMontaria::pular),
            new Tela("montaria_passeio_cervo_1", () -> {
                CenaMontaria.parar();
                servidor(CenaMontaria::nadar);
            }),
            new Tela("montaria_passeio_crocodilo", () -> CenaMontaria.andar(0.0F)),
            new Tela("montaria_passeio_crocodilo_1", () -> {
                CenaMontaria.parar();
                servidor(p -> CenaMontaria.montar(p, 5));
            }),
            new Tela("montaria_passeio_dragonete", () -> {
                CenaMontaria.andar(-20.0F);
                CenaMontaria.pular();
            }),
            new Tela("montaria_passeio_dragonete_1", () -> CenaMontaria.anotar("voando")),
            new Tela("montaria_passeio_dragonete_2", () -> CenaMontaria.anotar("voando")),
            new Tela("montaria_voo", () -> CenaMontaria.camera(net.minecraft.client.CameraType.THIRD_PERSON_FRONT)),
            new Tela("montaria_voo_costas", () -> CenaMontaria.camera(net.minecraft.client.CameraType.THIRD_PERSON_BACK)),
            new Tela("montaria_passeio_fim", () -> {
                CenaMontaria.olhos();
                CenaMontaria.andar(40.0F);
            }),
            new Tela("montaria_passeio_pouso", () -> CenaMontaria.anotar("descendo")),
            new Tela("montaria_passeio_pouso_1", () -> CenaMontaria.anotar("no chao")),
            new Tela("montaria_costas_0", () -> {
                CenaMontaria.olhos();
                CenaMontaria.camera(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                CenaMontaria.parar();
                servidor(CenaMontaria::voar);
            }),
            new Tela("montaria_costas", () -> { }),
            new Tela("montaria_primeira_pessoa_0", () -> CenaMontaria.camera(net.minecraft.client.CameraType.FIRST_PERSON)),
            new Tela("montaria_primeira_pessoa", () -> { }),
            new Tela("montaria_bagagem", () -> servidor(CenaMontaria::bagagem)),
            new Tela("montaria_fim", () -> servidor(CenaMontaria::fim)),
            new Tela("portal_apagado", () -> {
                Minecraft.getInstance().setScreen(null);
                servidor(p -> portal(p, false));
            }),
            new Tela("portal_aceso", () -> servidor(p -> portal(p, true))),
            new Tela("arena_0", () -> servidor(CapturasCliente::atravessar)),
            new Tela("arena_1", () -> { }),
            new Tela("arena_chegada", () -> { }),
            new Tela("arena_alto", () -> servidor(p -> naArena(p, 44, 44, 46, 135, 38))),
            new Tela("arena_norte", () -> servidor(p -> naArena(p, 0, 2, -4, 180, -4))),
            new Tela("arena_p1", () -> servidor(p -> naArena(p, 0, 3, -19, 180, -8))),
            new Tela("arena_p2", () -> servidor(p -> naArena(p, 18, 3, -6, 252, -8))),
            new Tela("arena_p3", () -> servidor(p -> naArena(p, 11, 3, 15, 324, -8))),
            new Tela("arena_p4", () -> servidor(p -> naArena(p, -11, 3, 15, 36, -8))),
            new Tela("arena_p5", () -> servidor(p -> naArena(p, -18, 3, -6, 108, -8))),
            new Tela("arena_volta", () -> servidor(p -> naArena(p, 1, 2, 17, 0, -2))),
            new Tela("arena_baixo", () -> servidor(p -> naArena(p, 50, -14, -50, 45, -14))),
            new Tela("pudge_acorda", () -> servidor(CapturasCliente::acordarPudge)),
            new Tela("pudge_acordou", () -> { }),
            new Tela("pudge_perto", () -> servidor(p -> naArena(p, 0, 2, -14, 180, -2))),
            new Tela("pudge_luta_0", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_1", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_2", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_3", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_4", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_5", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_luta_6", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_furia_0", () -> servidor(p -> {
                CapturasCliente.boss.setHealth(200.0F);
                rival(p);
            })),
            new Tela("pudge_furia_1", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_furia_2", () -> servidor(CapturasCliente::rival)),
            new Tela("pudge_vencido", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CapturasCliente.boss.invulnerableTime = 0;
                CapturasCliente.boss.hurt(p.damageSources().playerAttack(p), 100000.0F);
            })),
            new Tela("pudge_premios", () -> { }),
            new Tela("gancho_na_mao", () -> servidor(CapturasCliente::lancarGancho)),
            new Tela("axe_acorda", () -> servidor(CapturasCliente::acordarAxe)),
            new Tela("axe_acordou", () -> { }),
            new Tela("axe_perto", () -> servidor(p -> naArena(p, 14, 2, -4, 252, -3))),
            new Tela("axe_luta_0", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_1", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_2", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_3", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_4", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_5", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_6", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_7", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_8", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_luta_9", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_execucao_0", () -> servidor(p -> {
                CapturasCliente.rival.setHealth(250.0F);
                rival(p);
            })),
            new Tela("axe_execucao_1", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_execucao_2", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_execucao_3", () -> servidor(CapturasCliente::rival)),
            new Tela("axe_furia", () -> servidor(p -> {
                CapturasCliente.boss.setHealth(250.0F);
                rival(p);
            })),
            new Tela("axe_vencido", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CapturasCliente.boss.invulnerableTime = 0;
                CapturasCliente.boss.hurt(p.damageSources().playerAttack(p), 100000.0F);
            })),
            new Tela("mirana_acorda", () -> servidor(CapturasCliente::acordarMirana)),
            new Tela("mirana_acordou", () -> { }),
            new Tela("mirana_perto", () -> servidor(p -> naArena(p, 8, 2, 11, 326, -4))),
            new Tela("mirana_luta_0", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_1", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_2", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_3", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_4", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_5", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_6", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_luta_7", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_longe_0", () -> servidor(CapturasCliente::deLonge)),
            new Tela("mirana_longe_1", () -> { }),
            new Tela("mirana_longe_2", () -> { }),
            new Tela("mirana_longe_3", () -> { }),
            new Tela("mirana_longe_4", () -> { }),
            new Tela("mirana_longe_5", () -> { }),
            new Tela("mirana_longe_6", () -> { }),
            new Tela("mirana_longe_7", () -> { }),
            new Tela("mirana_longe_8", () -> { }),
            new Tela("mirana_longe_9", () -> { }),
            new Tela("mirana_longe_10", () -> { }),
            new Tela("mirana_furia_0", () -> servidor(p -> {
                CapturasCliente.rival.setNoAi(false);
                CapturasCliente.boss.setHealth(300.0F);
                rival(p);
            })),
            new Tela("mirana_furia_1", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_furia_2", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_furia_3", () -> servidor(CapturasCliente::rival)),
            new Tela("mirana_vencida", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CapturasCliente.boss.invulnerableTime = 0;
                CapturasCliente.boss.hurt(p.damageSources().playerAttack(p), 100000.0F);
            })),
            new Tela("druida_acorda", () -> servidor(CapturasCliente::acordarDruida)),
            new Tela("druida_acordou", () -> { }),
            new Tela("druida_perto", () -> servidor(p -> naArena(p, -8, 2, 11, 36, -4))),
            new Tela("druida_luta_0", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_1", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_2", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_3", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_4", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_5", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_6", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_7", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_8", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_luta_9", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_0", () -> servidor(p -> {
                CapturasCliente.boss.setHealth(350.0F);
                rival(p);
            })),
            new Tela("druida_vira_1", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_2", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_3", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_4", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_5", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_6", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_7", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vira_8", () -> servidor(CapturasCliente::rival)),
            new Tela("druida_vencido", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CapturasCliente.boss.invulnerableTime = 0;
                CapturasCliente.boss.hurt(p.damageSources().playerAttack(p), 100000.0F);
            })),
            new Tela("lich_acorda", () -> servidor(CapturasCliente::acordarLich)),
            new Tela("lich_acordou", () -> { }),
            new Tela("lich_perto", () -> { }),
            new Tela("lich_luta_0", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_1", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_2", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_3", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_4", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_5", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_6", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_7", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_8", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_9", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_10", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_luta_11", () -> servidor(CapturasCliente::meiaDistancia)),
            new Tela("lich_furia_0", () -> servidor(p -> {
                CapturasCliente.boss.setHealth(430.0F);
                rival(p);
            })),
            new Tela("lich_furia_1", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_2", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_3", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_4", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_5", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_6", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_7", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_furia_8", () -> servidor(CapturasCliente::rival)),
            new Tela("lich_vencido", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                CapturasCliente.boss.invulnerableTime = 0;
                CapturasCliente.boss.hurt(p.damageSources().playerAttack(p), 100000.0F);
            })),
            new Tela("volta_0", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
                naArena(p, 1, 1, 24, 0, 0);
            })),
            new Tela("volta_1", () -> { }),
            new Tela("volta_2", () -> { }),
            new Tela("jakiro_fim", () -> servidor(p -> {
                p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
                p.teleportTo(p.server.getLevel(net.minecraft.world.level.Level.END), 0.5D, 90.0D, 40.5D, 180.0F, 10.0F);
            })),
            new Tela("jakiro_chega", () -> { }),
            new Tela("jakiro_voo_0", () -> servidor(p -> jakiro(p, 24, 6, 180))),
            new Tela("jakiro_voo_1", () -> servidor(p -> jakiro(p, 24, 4, 140))),
            new Tela("jakiro_voo_2", () -> servidor(p -> jakiro(p, 22, 2, 90))),
            new Tela("jakiro_voo_3", () -> servidor(p -> jakiro(p, 24, 10, 20))),
            new Tela("jakiro_bola_0", () -> servidor(CapturasCliente::bolasDoJakiro)),
            new Tela("jakiro_bola_1", () -> { }),
            new Tela("jakiro_pouso_0", () -> servidor(CapturasCliente::pousarJakiro)),
            new Tela("jakiro_pouso_1", () -> { }),
            new Tela("jakiro_pouso_2", () -> { }),
            new Tela("jakiro_pouso_3", () -> { }),
            new Tela("jakiro_pouso_4", () -> servidor(CapturasCliente::pousarJakiro)),
            new Tela("jakiro_pouso_5", () -> { }),
            new Tela("jakiro_pouso_6", () -> { }),
            new Tela("jakiro_pouso_7", () -> { }),
            new Tela("jakiro_morte_0", () -> servidor(p -> {
                var d = dragao(p);
                d.setHealth(0.0F);
                d.dragonDeathTime = 110;
            })),
            new Tela("jakiro_morte_1", () -> { }),
            new Tela("jakiro_morte_2", () -> { }),
            new Tela("jakiro_morte_3", () -> { }),
            new Tela("jakiro_carta", () -> servidor(p -> p.teleportTo(p.serverLevel(), 0.5D, p.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 9) + 1.0D, 12.5D, 180.0F, 20.0F))));

    private static final java.util.List<Tela> TELAS = TODAS.stream().filter(x -> x.nome().startsWith(SO)).toList();

    // ------------------------------------------------------------------ Jakiro
    /** O dragao da luta de verdade do Fim; se ela ainda nao comecou, um solto no mesmo lugar. */
    private static net.minecraft.world.entity.boss.enderdragon.EnderDragon dragao(ServerPlayer p) {
        ServerLevel fim = p.serverLevel();
        if (!fim.getDragons().isEmpty()) return fim.getDragons().get(0);
        com.mojang.logging.LogUtils.getLogger().info("A luta do Fim ainda nao comecou: dragao solto");
        var d = net.minecraft.world.entity.EntityType.ENDER_DRAGON.create(fim);
        d.moveTo(0.5D, 92.0D, 0.5D, 0.0F, 0.0F);
        fim.addFreshEntity(d);
        return d;
    }

    /** A camera a esta distancia dele, girada em volta: 180 = de frente. */
    private static void jakiro(ServerPlayer p, double longe, double acima, float lado) {
        var d = dragao(p);
        d.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.HOVERING);
        d.setHealth(d.getMaxHealth());
        olhar(p, d, longe, acima, lado);
    }

    private static void olhar(ServerPlayer p, net.minecraft.world.entity.boss.enderdragon.EnderDragon d, double longe, double acima, float lado) {
        double a = Math.toRadians(d.getYRot() + lado);
        var de = new net.minecraft.world.phys.Vec3(d.getX() - Math.sin(a) * longe, d.getY() + 2.0D + acima, d.getZ() + Math.cos(a) * longe);
        var rumo = d.position().add(0.0D, 2.0D, 0.0D).subtract(de);
        p.teleportTo(p.serverLevel(), de.x, de.y, de.z, (float) Math.toDegrees(Math.atan2(-rumo.x, rumo.z)), (float) -Math.toDegrees(Math.atan2(rumo.y, rumo.horizontalDistance())));
    }

    /** Uma bola de cada elemento, voando devagar na frente da camera. */
    private static void bolasDoJakiro(ServerPlayer p) {
        ServerLevel fim = p.serverLevel();
        var d = dragao(p);
        p.teleportTo(fim, 0.5D, 80.0D, 30.5D, 180.0F, 10.0F);
        for (int i = 0; i < 2; i++) {
            var bola = new net.minecraft.world.entity.projectile.DragonFireball(fim, d, 0.0D, 0.0D, 0.0D);
            bola.moveTo(-1.5D + i * 4.0D, 79.5D, 24.5D, 0.0F, 0.0F);
            fim.addFreshEntity(bola);
        }
    }

    /** No chao, soprando, com a camera de frente. */
    private static void pousarJakiro(ServerPlayer p) {
        ServerLevel fim = p.serverLevel();
        var d = dragao(p);
        double y = fim.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, 0, 0);
        d.moveTo(0.5D, y, 0.5D, 180.0F, 0.0F);
        d.getPhaseManager().setPhase(net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase.SITTING_FLAMING);
        p.teleportTo(fim, 6.5D, y + 5.0D, 21.5D, 164.0F, 10.0F);
    }


    // ------------------------------------------------------------------ bosses
    private static com.povosdomundo.entity.boss.BossDaArena boss;
    private static Mob rival;
    /** Ganchos ja fotografados, para nao repetir a mesma cena a cada lancamento. */
    private static int ganchos = 0;

    /** Toca o selo de verdade, com o Emblema na mao. */
    private static void acordarPudge(ServerPlayer p) {
        naArena(p, 5, 3, -12, 150, 6);
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.getInventory().clearContent();
        p.displayClientMessage(com.povosdomundo.portal.Chamado.tocar(p.serverLevel(), 1, p, new ItemStack(ModItems.EMBLEMA_GOBLIN.get())), true);
        boss = com.povosdomundo.portal.Chamado.acordado(p.serverLevel());
    }

    /** O selo 2 so responde porque o jogador venceu o Pudge na cena anterior. */
    private static void acordarAxe(ServerPlayer p) {
        rival.discard();
        rival = null;
        naArena(p, 9, 3, -11, 300, 6);
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.getInventory().clearContent();
        p.displayClientMessage(com.povosdomundo.portal.Chamado.tocar(p.serverLevel(), 2, p, new ItemStack(ModItems.EMBLEMA_ORC.get())), true);
        boss = com.povosdomundo.portal.Chamado.acordado(p.serverLevel());
    }

    /** Os especiais do Axe, nos quadros que contam: aviso, meio e impacto. Os dois primeiros de cada tipo. */
    private static final java.util.Map<Integer, Integer> ESPECIAIS = new java.util.HashMap<>();

    private static void fotografarAxe(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof com.povosdomundo.entity.boss.Axe axe)) continue;
            var mov = axe.movimento();
            int passo = Math.round(mov.faseEspecial(axe.tickCount, 24) * 24.0F), tipo = mov.tipoEspecial();
            if (passo == 1) ESPECIAIS.merge(tipo, 1, Integer::sum);
            int vez = ESPECIAIS.getOrDefault(tipo, 0);
            if (vez >= 1 && vez <= 2 && (passo == 6 || passo == 9 || passo == 13)) foto("axe_especial_" + tipo + "_" + vez + "_" + passo);
        }
    }

    /** O selo 3 so responde porque o jogador venceu o Axe na cena anterior. */
    private static void acordarMirana(ServerPlayer p) {
        rival.discard();
        rival = null;
        naArena(p, 3, 3, 10, 306, 4);
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.getInventory().clearContent();
        p.displayClientMessage(com.povosdomundo.portal.Chamado.tocar(p.serverLevel(), 3, p, new ItemStack(ModItems.EMBLEMA_ELFO.get())), true);
        boss = com.povosdomundo.portal.Chamado.acordado(p.serverLevel());
    }

    /** O rival fica parado longe dela, para ela ter espaco de mirar a flecha da lua. */
    private static void deLonge(ServerPlayer p) {
        BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
        rival.setNoAi(true);
        rival.teleportTo(c.getX() + 9.5D, c.getY() + 1.0D, c.getZ() + 0.5D);
        boss.teleportTo(c.getX() - 8.5D, c.getY() + 1.0D, c.getZ() + 0.5D);
        boss.setTarget(rival);
        p.teleportTo(p.serverLevel(), c.getX() + 0.5D, c.getY() + 6.0D, c.getZ() + 15.0D, 180.0F, 16.0F);
    }

    /** Dois saltos inteiros e as duas primeiras flechas da lua no ar. */
    private static int saltos = 0;
    private static final java.util.Set<Integer> FLECHAS = new java.util.HashSet<>();

    private static void fotografarMirana(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            if (e instanceof com.povosdomundo.entity.boss.FlechaLunar f && f.grande() && FLECHAS.size() < 3 && f.tickCount <= 6 && FLECHAS.add(f.getId())) foto("mirana_flecha_" + FLECHAS.size());
            if (!(e instanceof com.povosdomundo.entity.boss.Mirana m)) continue;
            if (boss instanceof com.povosdomundo.entity.boss.Mirana dela && dela.mirando() && FLECHAS.isEmpty() && t % 4 == 0) foto("mirana_mira_" + t);
            int passo = Math.round(m.movimento().faseEspecial(m.tickCount, 24) * 24.0F);
            if (passo == 1) saltos++;
            if (saltos >= 1 && saltos <= 2 && (passo == 5 || passo == 9 || passo == 14 || passo == 19)) foto("mirana_salto_" + saltos + "_" + passo);
        }
    }

    /** O selo 4 so responde porque o jogador venceu a Mirana na cena anterior. */
    private static void acordarDruida(ServerPlayer p) {
        rival.discard();
        rival = null;
        naArena(p, -3, 3, 10, 52, 4);
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.getInventory().clearContent();
        p.displayClientMessage(com.povosdomundo.portal.Chamado.tocar(p.serverLevel(), 4, p, new ItemStack(ModItems.EMBLEMA_ANAO.get())), true);
        boss = com.povosdomundo.portal.Chamado.acordado(p.serverLevel());
    }

    /** As raizes e as investidas, nos quadros que contam. */
    private static final java.util.Map<String, Integer> INVESTIDAS = new java.util.HashMap<>();

    private static void fotografarDruida(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            boolean druida = e instanceof com.povosdomundo.entity.boss.LoneDruid;
            if (!druida && !(e instanceof com.povosdomundo.entity.boss.UrsoEspiritual)) continue;
            String nome = !druida ? "urso" : ((com.povosdomundo.entity.boss.LoneDruid) e).virouUrso() ? "forma" : "raizes";
            int passo = Math.round(((com.povosdomundo.entity.anim.Golpeador) e).movimento().faseEspecial(e.tickCount, 24) * 24.0F);
            if (passo == 1) INVESTIDAS.merge(nome, 1, Integer::sum);
            int vez = INVESTIDAS.getOrDefault(nome, 0);
            if (vez >= 1 && vez <= 2 && (passo == 7 || passo == 14 || passo == 20)) foto("druida_" + nome + "_" + vez + "_" + passo);
        }
    }

    /** O selo 5 so responde porque o jogador venceu o Lone Druid na cena anterior. */
    private static void acordarLich(ServerPlayer p) {
        rival.discard();
        rival = null;
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        p.getInventory().clearContent();
        p.displayClientMessage(com.povosdomundo.portal.Chamado.tocar(p.serverLevel(), 5, p, new ItemStack(ModItems.EMBLEMA_MORTO.get())), true);
        boss = com.povosdomundo.portal.Chamado.acordado(p.serverLevel());
        BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
        double dx = c.getX() + 0.5D - boss.getX(), dz = c.getZ() + 0.5D - boss.getZ(), d = Math.max(0.1D, Math.sqrt(dx * dx + dz * dz));
        p.teleportTo(p.serverLevel(), boss.getX() + dx / d * 7.0D, boss.getY() + 1.5D, boss.getZ() + dz / d * 7.0D, (float) Math.toDegrees(Math.atan2(dx, -dz)), 2.0F);
    }

    /** O rival parado a uns dez blocos, para ele usar o tiro, o chao gelado e a esfera; a camera ve os dois de lado. */
    private static void meiaDistancia(ServerPlayer p) {
        if (rival == null) {
            rival(p);
            rival.setNoAi(true);
            BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
            rival.teleportTo(c.getX() + 5.5D, c.getY() + 1.0D, c.getZ() + 0.5D);
            boss.teleportTo(c.getX() - 4.5D, c.getY() + 1.0D, c.getZ() + 0.5D);
        }
        boss.setTarget(rival);
        double x = (boss.getX() + rival.getX()) * 0.5D, z = (boss.getZ() + rival.getZ()) * 0.5D;
        p.teleportTo(p.serverLevel(), x, rival.getY() + 4.5D, z + 11.0D, 180.0F, 18.0F);
    }

    /** As esferas no ar e os primeiros circulos de gelo. */
    private static int geladas = 0;

    private static void fotografarLich(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            if (e instanceof com.povosdomundo.entity.boss.EsferaGelo f && f.grande() && f.tickCount % 9 == 4 && geladas < 8) foto("lich_esfera_" + geladas++);
            if (!(e instanceof com.povosdomundo.entity.boss.Lich l)) continue;
            var mov = l.movimento();
            int passo = Math.round(mov.faseEspecial(l.tickCount, 24) * 24.0F), tipo = mov.tipoEspecial();
            if (passo == 1) LICHES.merge(tipo, 1, Integer::sum);
            int vez = LICHES.getOrDefault(tipo, 0);
            if (vez >= 1 && vez <= 2 && (passo == 8 || passo == 16 || passo == 22)) foto("lich_especial_" + tipo + "_" + vez + "_" + passo);
        }
    }

    private static final java.util.Map<Integer, Integer> LICHES = new java.util.HashMap<>();

    /** Um brutamontes com muita vida para apanhar no lugar do jogador; a camera olha de lado. */
    private static void rival(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
        if (rival == null) {
            naArena(p, 10, 5, -2, 132, 16);
            rival = ModEntities.WARRIORS.get(com.povosdomundo.entity.WarriorType.ORC_BERSERKER).get().create(level);
            rival.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            rival.setHealth(1000.0F);
            rival.moveTo(c.getX() + 0.5D, c.getY() + 1.0D, c.getZ() + 1.5D, 180.0F, 0.0F);
            level.addFreshEntity(rival);
        }
        if (!(boss instanceof com.povosdomundo.entity.boss.Pudge)) {      // a luta anda pela praca: a camera vai junto
            p.teleportTo(level, boss.getX() - 1.0D, boss.getY() + 2.6D, boss.getZ() + 8.0D, 187.0F, 9.0F);
        }
        rival.setTarget(boss);
        boss.setTarget(rival);
    }

    /** O jogador lanca o gancho no rival que sobrou. */
    private static void lancarGancho(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
        rival.removeFreeWill();
        rival.setTarget(null);
        rival.teleportTo(c.getX() + 0.5D, c.getY() + 1.0D, c.getZ() - 8.0D);
        p.teleportTo(level, c.getX() + 0.5D, c.getY() + 1.0D, c.getZ() + 4.5D, 180.0F, 2.0F);
        p.setYBodyRot(180.0F);
        ItemStack gancho = new ItemStack(ModItems.GANCHO_ACOUGUEIRO.get());
        p.getInventory().selected = 0;
        p.getInventory().setItem(0, gancho);
        gancho.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
    }

    /** O gancho passa rapido demais para as fotos marcadas: fotografa quando ele aparece. */
    private static void fotografarGancho(Minecraft mc) {
        for (var e : mc.level.entitiesForRendering()) {
            if (!(e instanceof com.povosdomundo.entity.boss.Gancho g) || g.tickCount != 6 && g.tickCount != 14) continue;
            if (g.tickCount == 6) ganchos++;
            if (ganchos <= 4 || g.getOwner() == mc.player) foto("gancho_" + ganchos + "_" + g.tickCount);
        }
    }

    private static void naMao(net.minecraft.world.item.Item item) {
        Minecraft.getInstance().setScreen(null);
        servidor(p -> {
            p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
            p.serverLevel().setDayTime(5000);
            p.getInventory().selected = 0;
            p.getInventory().setItem(0, new ItemStack(item));
        });
    }

    /** Patrulha montada na frente do jogador. */
    private static void patrulha(ServerPlayer p) {
        p.getInventory().clearContent();
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        ServerLevel level = p.serverLevel();
        level.setDayTime(3000);
        p.teleportTo(level, p.getX(), p.getY() + 1.0D, p.getZ() - 40.0D, 0.0F, 14.0F);
        PatrulhaOrc.montar(level, p.blockPosition().offset(-2, 0, 5), 4).forEach(orc -> {
            for (Mob m : new Mob[]{orc, (Mob) orc.getVehicle()}) {      // parados, virados para a foto
                m.setNoAi(true);
                m.setYRot(205.0F);
                m.setYBodyRot(205.0F);
                m.setYHeadRot(190.0F);
            }
        });
    }

    /** Parado, o corpo nao acompanha a cabeca no lado do cliente. */
    private static void virarPatrulha() {
        for (var e : Minecraft.getInstance().level.entitiesForRendering()) {
            if (e instanceof Mob m && m.isNoAi()) {
                m.yBodyRot = m.yBodyRotO = 215.0F;
                m.yHeadRot = m.yHeadRotO = 195.0F;
            }
        }
    }

    private static BlockPos arena = BlockPos.ZERO;

    private static void acampamento(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        BlockPos pos = p.blockPosition().offset(0, 0, -70);
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4),
                "place structure povosdomundo:cidade_orc " + pos.getX() + " ~ " + pos.getZ());
        for (var c : level.getEntitiesOfClass(RaceChampion.class, new AABB(pos).inflate(160.0D))) {
            if (c.getType() == ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ORC).get()) arena = c.blockPosition();
        }
        camera(p, 0, 46, -52, 0, 42);
    }

    /** Camera em relacao ao centro da arena do acampamento. */
    private static void camera(ServerPlayer p, int x, int y, int z, float giro, float inclinacao) {
        p.teleportTo(p.serverLevel(), arena.getX() + x + 0.5D, arena.getY() + y, arena.getZ() + z + 0.5D, giro, inclinacao);
    }

    /** Morro com as catacumbas dentro, sem giro, para a camera saber onde fica cada sala. */
    private static void cripta(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        p.getInventory().clearContent();
        p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        level.setDayTime(12600);
        int x = p.blockPosition().getX(), z = p.blockPosition().getZ() + 260, fundo = -60;
        p.teleportTo(level, x, fundo + 45, z - 40, 0.0F, 30.0F);
        morro(level, x, z, 50, fundo, fundo + 30, net.minecraft.world.level.block.Blocks.GRASS_BLOCK);
        origem = new BlockPos(x - 39, fundo + 30, z - 39);
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4),
                "place template povosdomundo:morto/cidade " + (origem.getX() + 5) + " " + (origem.getY() - 25) + " " + (origem.getZ() + 5));
    }

    private static void morro(ServerLevel level, int cx, int cz, int raio, int de, int ate, net.minecraft.world.level.block.Block topo) {
        var pedra = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        var chao = topo.defaultBlockState();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = cx - raio; x <= cx + raio; x++) {
            for (int z = cz - raio; z <= cz + raio; z++) {
                for (int y = de; y <= ate; y++) level.setBlock(p.set(x, y, z), y == ate ? chao : pedra, 2 | 16);
            }
        }
    }

    /** Moldura em um campo, de frente para o jogador. */
    private static void portal(ServerPlayer p, boolean aceso) {
        ServerLevel level = p.serverLevel();
        if (!aceso) {
            p.removeAllEffects();
            p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
            level.setDayTime(12400);
            origem = new BlockPos(p.blockPosition().getX() + 120, level.getMinBuildHeight() + 4, p.blockPosition().getZ());
            level.getChunk(origem);
            PovosGameTests.moldura(level, origem, net.minecraft.core.Direction.EAST);
            p.teleportTo(level, origem.getX() + 2.0D, origem.getY() + 1.0D, origem.getZ() + 6.5D, 180.0F, 2.0F);
        } else {
            com.povosdomundo.portal.Moldura.acender(level, origem.east());
        }
    }

    /** Encosta no portal de verdade: quem leva para a arena e o bloco. */
    private static void atravessar(ServerPlayer p) {
        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        p.teleportTo(p.serverLevel(), origem.getX() + 2.0D, origem.getY() + 1.0D, origem.getZ() + 0.5D, 180.0F, 0.0F);
    }

    /** Camera em relacao ao centro da praca. */
    private static void naArena(ServerPlayer p, int x, int y, int z, float giro, float inclinacao) {
        if (p.level().dimension() != com.povosdomundo.portal.Arena.DIMENSAO) {
            com.mojang.logging.LogUtils.getLogger().error("O jogador nao esta na arena");
            return;
        }
        if (z != 24) p.setGameMode(net.minecraft.world.level.GameType.SPECTATOR);
        BlockPos c = com.povosdomundo.portal.Arena.CENTRO;
        p.teleportTo(p.serverLevel(), c.getX() + x + 0.5D, c.getY() + y, c.getZ() + z + 0.5D, giro, inclinacao);
    }

    /** Campo de neve com a nave caida, sem giro. */
    private static void nave(ServerPlayer p) {
        ServerLevel level = p.serverLevel();
        level.setDayTime(2500);
        int x = p.blockPosition().getX(), z = origem.getZ() + 39 + 260, fundo = -60;
        p.teleportTo(level, x, fundo + 40, z - 45, 0.0F, 30.0F);
        morro(level, x, z, 60, fundo, fundo + 10, net.minecraft.world.level.block.Blocks.SNOW_BLOCK);
        origem = new BlockPos(x - 32, fundo + 10, z - 39);
        level.getServer().getCommands().performPrefixedCommand(p.createCommandSourceStack().withPermission(4),
                "place template povosdomundo:exilado/cidade " + (origem.getX() + 4) + " " + (origem.getY() - 8) + " " + (origem.getZ() + 4));
    }

    private static BlockPos origem = BlockPos.ZERO;

    /** Camera nas coordenadas da planta (tools/arte/catacumbas_mortos.py e nave_exilados.py). */
    private static void naCripta(ServerPlayer p, int x, int y, int z, float giro, float inclinacao, boolean visao) {
        p.removeAllEffects();
        if (visao) p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 2000));
        p.teleportTo(p.serverLevel(), origem.getX() + x + 0.5D, origem.getY() + y, origem.getZ() + z + 0.5D, giro, inclinacao);
    }

    /** Todas as armas e pecas no inventario, para conferir os icones. */
    private static void abrirArmas(ServerPlayer p) {
        p.getInventory().clearContent();
        int k = 9;
        for (var item : net.minecraftforge.registries.ForgeRegistries.ITEMS.getValues()) {
            ItemStack s = new ItemStack(item);
            if (Encaixes.aceitaCartas(s) && k < 36) p.getInventory().setItem(k++, s);
        }
        abrirCartas(p);
    }

    /** Tela do FTB Quests, sem depender dele para compilar. */
    private static void abrirMissoes() {
        try {
            Class.forName("dev.ftb.mods.ftbquests.client.ClientQuestFile").getMethod("openGui").invoke(null);
        } catch (ReflectiveOperationException e) {
            com.mojang.logging.LogUtils.getLogger().error("FTB Quests nao abriu", e);
        }
    }

    private static void verNoMarco(com.povosdomundo.vila.Construcao c) {
        if (Minecraft.getInstance().screen instanceof com.povosdomundo.vila.cliente.VilaScreen v) v.ver(c);
    }

    private static void servidor(java.util.function.Consumer<ServerPlayer> acao) {
        Minecraft mc = Minecraft.getInstance();
        var id = mc.player.getUUID();
        mc.getSingleplayerServer().execute(() -> acao.accept(mc.getSingleplayerServer().getPlayerList().getPlayer(id)));
    }

    private static ItemStack lendaria(net.minecraft.world.item.Item item) {
        return com.povosdomundo.cartas.Encaixes.comRaridade(new ItemStack(item), com.povosdomundo.cartas.RaridadeArma.LENDARIA);
    }

    /** materiais: 0 nenhum, 1 so parte do minerio, 2 tudo. O bloco fica ao lado do jogador, para aparecer nas outras fotos. */
    private static void abrirForja(ServerPlayer p, @javax.annotation.Nullable ItemStack item, int materiais) {
        BlockPos pos = p.blockPosition().offset(2, 0, 0);
        p.level().setBlockAndUpdate(pos, com.povosdomundo.forja.Forja.BLOCO.get().defaultBlockState());
        p.openMenu(com.povosdomundo.forja.Forja.BLOCO.get().defaultBlockState().getMenuProvider(p.level(), pos));
        if (item == null || !(p.containerMenu instanceof com.povosdomundo.forja.ForjaMenu menu)) return;
        menu.getSlot(0).set(item);
        var n = menu.proximo();
        if (n == null || materiais == 0) return;
        menu.getSlot(1).set(new ItemStack(n.minerio(), materiais == 1 ? 3 : n.quantos()));
        if (materiais == 2) menu.getSlot(2).set(new ItemStack(n.apoio(), n.quantosApoio()));
    }

    private static void abrirCartas(ServerPlayer p) {
        p.openMenu(new net.minecraft.world.SimpleMenuProvider((id, inv, quem) -> new BancadaCartasMenu(id, inv), com.povosdomundo.colecionador.Colecoes.texto("tela")));
    }

    private static void abrirBancada(ServerPlayer p) {
        abrirCartas(p);
        if (!(p.containerMenu instanceof BancadaCartasMenu m)) return;
        for (int i = 0; i < BancadaCartasMenu.FUSAO; i++) m.getSlot(i).set(new ItemStack(Cartas.item(TipoCarta.TROLL, NivelCarta.COMUM)));
        ItemStack arma = Encaixes.comRaridade(new ItemStack(ModItems.PEITORAL_ANAO.get()), RaridadeArma.LENDARIA);
        Encaixes.encaixar(arma, Cartas.item(TipoCarta.GOBLIN_BRUTO, NivelCarta.RARA));
        m.getSlot(BancadaCartasMenu.SLOT_ARMA).set(arma);
        int k = 9;
        for (TipoCarta tipo : TipoCarta.values()) {
            if (k < 36) p.getInventory().setItem(k++, new ItemStack(Cartas.item(tipo, tipo.campeao() ? NivelCarta.CAMPEAO : NivelCarta.values()[k % 4]), 3));
        }
    }

    static void foto(String nome) {
        Minecraft mc = Minecraft.getInstance();
        Screenshot.grab(mc.gameDirectory, nome + ".png", mc.getMainRenderTarget(), c -> {});
    }

    private CapturasCliente() {}
}
