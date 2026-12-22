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
    private static int t = 0;

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        if (!LIGADO || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.getSingleplayerServer() == null) return;
        t++;
        switch (t) {
            case 60 -> servidor(CapturasCliente::abrirBancada);
            case 90 -> foto("bancada");
            case 95 -> CartaScreen.abrir(Cartas.item(TipoCarta.TROLL, NivelCarta.RARA));
            case 115 -> foto("carta_troll");
            case 120 -> CartaScreen.abrir(Cartas.item(TipoCarta.CAMPEAO_ANAO, NivelCarta.CAMPEAO));
            case 140 -> foto("carta_campeao");
            case 145 -> CartaScreen.abrir(Cartas.item(TipoCarta.GOBLIN_SAQUEADOR, NivelCarta.LENDARIA));
            case 165 -> foto("carta_goblin");
            case 180 -> mc.stop();
            default -> { }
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
        ItemStack arma = Encaixes.comRaridade(new ItemStack(ModItems.ESPADA_ELFICA.get()), RaridadeArma.LENDARIA);
        Encaixes.encaixar(arma, Cartas.item(TipoCarta.JAVALI, NivelCarta.RARA));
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
