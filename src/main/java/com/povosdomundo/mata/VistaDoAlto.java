package com.povosdomundo.mata;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.ferramentas.Ferramentas;
import com.povosdomundo.item.BussolaItem;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/** O mapa de quem chega ao alto da Casco-Ilha. Procurar cidades pesa, entao e um povo por tick. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VistaDoAlto {

    private record Achada(Lugar.Tipo tipo, BlockPos onde, int longe) {}

    private static final class Busca {
        final ServerPlayer p;
        final BlockPos daqui;
        final List<Achada> achadas = new ArrayList<>();
        int povo = 0;

        Busca(ServerPlayer p, BlockPos daqui) {
            this.p = p;
            this.daqui = daqui;
        }
    }

    private static final List<Busca> BUSCAS = new ArrayList<>();

    static void comecar(ServerPlayer p, BlockPos daqui) {
        BUSCAS.add(new Busca(p, daqui));
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BUSCAS.isEmpty()) return;
        for (Iterator<Busca> i = BUSCAS.iterator(); i.hasNext(); ) {
            Busca b = i.next();
            if (b.p.isRemoved()) {
                i.remove();
            } else if (b.povo < Lugar.Tipo.values().length) {
                procurar(b, Lugar.Tipo.values()[b.povo++]);
            } else {
                i.remove();
                entregar(b);
            }
        }
    }

    private static void procurar(Busca b, Lugar.Tipo tipo) {
        if (!tipo.povo() || b.p.serverLevel().dimension() != Level.OVERWORLD) return;
        int alcance = MataConfig.ILHA_ALCANCE.get();
        BlockPos onde = BussolaItem.procurar(b.p.serverLevel(), tipo, b.daqui, 1 + alcance / 900);
        if (onde == null) return;
        int longe = (int) Math.sqrt(b.daqui.atY(0).distSqr(onde.atY(0)));
        if (longe <= alcance) b.achadas.add(new Achada(tipo, onde, longe));
    }

    private static void entregar(Busca b) {
        ServerPlayer p = b.p;
        ServerLevel mundo = p.serverLevel();
        b.achadas.sort(Comparator.comparingInt(Achada::longe));
        ItemStack mapa = MapItem.create(mundo, b.daqui.getX(), b.daqui.getZ(), (byte) 4, true, true);
        MapItem.renderBiomePreviewMap(mundo, mapa);
        ListTag linhas = new ListTag();
        for (Achada a : b.achadas) {
            MapItemSavedData.addTargetDecoration(mapa, a.onde, a.tipo.id, bandeira(a.tipo));
            MutableComponent linha = Mata.texto("mapa.cidade", Lugar.titulo(a.tipo, Lugar.nome(mundo.getSeed(), new ChunkPos(a.onde))), a.longe,
                    Ferramentas.texto("direcao." + Ferramentas.direcao(a.onde.getX() - b.daqui.getX(), a.onde.getZ() - b.daqui.getZ())));
            linha.withStyle(s -> s.withItalic(false).withColor(a.tipo.cor));
            linhas.add(StringTag.valueOf(Component.Serializer.toJson(linha)));
            p.displayClientMessage(linha, false);
        }
        CompoundTag tela = mapa.getOrCreateTagElement("display");
        tela.put("Lore", linhas);
        mapa.setHoverName(Mata.texto("mapa").withStyle(s -> s.withItalic(false).withColor(ChatFormatting.GREEN)));
        p.getInventory().placeItemBackInInventory(mapa);
        p.displayClientMessage((b.achadas.isEmpty() ? Mata.texto("topo.nada") : Mata.texto("topo", b.achadas.size())).withStyle(ChatFormatting.GREEN), true);
        mundo.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, SoundSource.PLAYERS, 1.0F, 1.0F);
        var conquista = p.server.getAdvancements().getAdvancement(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, "casco_ilha"));
        if (conquista != null) p.getAdvancements().award(conquista, "subiu");
    }

    private static MapDecoration.Type bandeira(Lugar.Tipo t) {
        return switch (t) {
            case GOBLIN -> MapDecoration.Type.BANNER_LIME;
            case KOBOLD -> MapDecoration.Type.BANNER_PURPLE;
            case LIZARDFOLK -> MapDecoration.Type.BANNER_CYAN;
            case ANAO -> MapDecoration.Type.BANNER_ORANGE;
            case ELFO -> MapDecoration.Type.BANNER_GREEN;
            case ORC -> MapDecoration.Type.BANNER_RED;
            case MORTO -> MapDecoration.Type.BANNER_GRAY;
            default -> MapDecoration.Type.BANNER_BLUE;
        };
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        BUSCAS.clear();
    }

    private VistaDoAlto() {}
}
