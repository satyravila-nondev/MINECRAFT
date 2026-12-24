package com.povosdomundo.lugares;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Percebe quando um jogador chega a um lugar com nome e manda a tela dele mostrar o titulo. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Chegada {

    private static final String VERSAO = "1";
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(new ResourceLocation(PovosDoMundo.MOD_ID, "lugares"), () -> VERSAO, VERSAO::equals, VERSAO::equals);
    private static final int INTERVALO = 20;
    private static final Map<UUID, Lugar> ONDE = new HashMap<>();

    /** O que vai pela rede: qual povo e qual dos nomes. */
    public record Aviso(Lugar.Tipo tipo, int nome) {
        void escrever(FriendlyByteBuf buf) {
            buf.writeEnum(tipo);
            buf.writeByte(nome);
        }

        static Aviso ler(FriendlyByteBuf buf) {
            return new Aviso(buf.readEnum(Lugar.Tipo.class), buf.readByte());
        }
    }

    public static void iniciar() {
        CANAL.registerMessage(0, Aviso.class, Aviso::escrever, Aviso::ler, (aviso, contexto) -> {
            contexto.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.lugares.cliente.TituloDoLugar.mostrar(aviso)));
            contexto.get().setPacketHandled(true);
        }, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || (p.tickCount + p.getId()) % INTERVALO != 0) return;
        Lugar novo = conferir(p);
        if (novo != null) CANAL.send(PacketDistributor.PLAYER.with(() -> p), new Aviso(novo.tipo(), novo.nome()));
    }

    /** O lugar a que o jogador acabou de chegar, ou nulo se nada mudou. */
    public static Lugar conferir(ServerPlayer p) {
        ServerLevel mundo = p.serverLevel();
        BlockPos aqui = BlockPos.containing(p.getX(), p.getY(), p.getZ());      // o jogador falso dos testes responde sempre zero em blockPosition()
        Lugar antes = ONDE.get(p.getUUID());
        Lugar agora = Lugar.em(mundo, aqui);
        if (agora == null) agora = com.povosdomundo.taverna.Tavernas.em(mundo, aqui);
        if (agora == null) {
            if (antes != null && !antes.aindaEm(mundo, aqui)) ONDE.remove(p.getUUID());
            return null;
        }
        ONDE.put(p.getUUID(), agora);
        return agora.equals(antes) ? null : agora;
    }

    @SubscribeEvent
    public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
        ONDE.remove(event.getEntity().getUUID());
    }

    private Chegada() {}
}
