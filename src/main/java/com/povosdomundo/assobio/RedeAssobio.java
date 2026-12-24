package com.povosdomundo.assobio;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

/** A tecla e a lista de montarias. O cliente so pede; o servidor confere tudo. */
public final class RedeAssobio {

    private static final String VERSAO = "1";
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(new ResourceLocation(PovosDoMundo.MOD_ID, "assobio"), () -> VERSAO, VERSAO::equals, VERSAO::equals);

    /** Vazio chama a ultima montada. */
    public record Chamar(Optional<UUID> qual) {}

    public record Pedir() {}

    public record Lista(CompoundTag dados) {}

    public static void iniciar() {
        CANAL.registerMessage(0, Chamar.class, (m, b) -> b.writeOptional(m.qual, (x, id) -> x.writeUUID(id)), b -> new Chamar(b.readOptional(x -> x.readUUID())),
                (m, c) -> tratar(c, () -> {
                    ServerPlayer p = c.get().getSender();
                    if (p != null) Estabulo.de(p.server).assobiar(p, m.qual.orElse(null));
                }), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CANAL.registerMessage(1, Pedir.class, (m, b) -> { }, b -> new Pedir(),
                (m, c) -> tratar(c, () -> {
                    if (c.get().getSender() != null) mostrar(c.get().getSender());
                }), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CANAL.registerMessage(2, Lista.class, (m, b) -> b.writeNbt(m.dados), b -> new Lista(b.readNbt()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.assobio.cliente.MontariasScreen.receber(m.dados))), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    private static void tratar(Supplier<NetworkEvent.Context> c, Runnable oque) {
        c.get().enqueueWork(oque);
        c.get().setPacketHandled(true);
    }

    public static void mostrar(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        t.put("Montarias", Estabulo.de(p.server).listar(p));
        CANAL.send(PacketDistributor.PLAYER.with(() -> p), new Lista(t));
    }

    public static void mandar(Object m) {
        CANAL.sendToServer(m);
    }

    private RedeAssobio() {}
}
