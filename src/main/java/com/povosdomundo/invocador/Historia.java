package com.povosdomundo.invocador;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Falas da historia, uma de cada vez, no chat de quem venceu a luta. Textos: historia.povosdomundo.<quem>.<n>. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Historia {

    private static final int PAUSA = 90, COMECO = 40;
    private static final List<Fala> FALAS = new ArrayList<>();

    private record Fala(int quando, List<UUID> ouvem, Component texto) {}

    public static void contar(String quem, int falas, List<ServerPlayer> ouvintes) {
        if (ouvintes.isEmpty()) return;
        int agora = ouvintes.get(0).server.getTickCount();
        List<UUID> ids = ouvintes.stream().map(ServerPlayer::getUUID).toList();
        for (int i = 0; i < falas; i++) {
            Component nome = Component.translatable("historia.povosdomundo." + quem).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD);
            FALAS.add(new Fala(agora + COMECO + i * PAUSA, ids, Component.empty().append(nome).append(Component.literal(" ")).append(Component.translatable("historia.povosdomundo." + quem + "." + i).withStyle(ChatFormatting.ITALIC))));
        }
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || FALAS.isEmpty()) return;
        MinecraftServer servidor = event.getServer();
        FALAS.removeIf(f -> {
            if (f.quando() > servidor.getTickCount()) return false;
            for (UUID id : f.ouvem()) {
                ServerPlayer p = servidor.getPlayerList().getPlayer(id);
                if (p != null) p.sendSystemMessage(f.texto());
            }
            return true;
        });
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        FALAS.clear();
    }

    private Historia() {}
}
