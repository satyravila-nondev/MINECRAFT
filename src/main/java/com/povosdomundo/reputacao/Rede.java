package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

/** O que a tela do jogador precisa saber, e os botoes do quadro. */
public final class Rede {

    private static final String VERSAO = "4";
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(new ResourceLocation(PovosDoMundo.MOD_ID, "reputacao"), () -> VERSAO, VERSAO::equals, VERSAO::equals);

    /** Pontos com todos os povos, os limites dos niveis e as missoes aceitas. */
    public record Estado(CompoundTag dados) {}

    /** Acabou de mudar: a barra aparece na tela. */
    public record Mudou(Race povo, int antes, int agora) {}

    /** Abre, ou atualiza, a tela do quadro. */
    public record Quadro(CompoundTag dados) {}

    public enum Acao { PEGAR, ENTREGAR, LARGAR, CONTRATAR }

    /** Ao contratar, a vaga e a classe do guerreiro. */
    public record Botao(BlockPos quadro, long dia, int vaga, Acao acao) {}

    /** Um Aegis salvou alguem: a animacao do totem, com o desenho dele. */
    public record Ativou(int quem, net.minecraft.world.item.ItemStack item) {}

    public static void ativou(net.minecraft.world.entity.LivingEntity quem, net.minecraft.world.item.ItemStack item) {
        if (!(quem instanceof FakePlayer)) CANAL.send(PacketDistributor.TRACKING_ENTITY_AND_SELF.with(() -> quem), new Ativou(quem.getId(), item));
    }

    public static void iniciar() {
        CANAL.registerMessage(0, Estado.class, (m, b) -> b.writeNbt(m.dados), b -> new Estado(b.readNbt()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.reputacao.cliente.ReputacaoCliente.receber(m))), paraCliente());
        CANAL.registerMessage(1, Mudou.class, (m, b) -> b.writeEnum(m.povo).writeVarInt(m.antes).writeVarInt(m.agora), b -> new Mudou(b.readEnum(Race.class), b.readVarInt(), b.readVarInt()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.reputacao.cliente.ReputacaoCliente.mudou(m))), paraCliente());
        CANAL.registerMessage(2, Quadro.class, (m, b) -> b.writeNbt(m.dados), b -> new Quadro(b.readNbt()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.reputacao.cliente.QuadroScreen.receber(m.dados))), paraCliente());
        CANAL.registerMessage(4, Ativou.class, (m, b) -> b.writeVarInt(m.quem).writeItem(m.item), b -> new Ativou(b.readVarInt(), b.readItem()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.reputacao.cliente.ReputacaoCliente.ativou(m))), paraCliente());
        CANAL.registerMessage(3, Botao.class, Rede::escrever, b -> new Botao(b.readBlockPos(), b.readVarLong(), b.readVarInt(), b.readEnum(Acao.class)),
                (m, c) -> tratar(c, () -> QuadroBlock.apertou(c.get().getSender(), m)), Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private static void escrever(Botao m, FriendlyByteBuf b) {
        b.writeBlockPos(m.quadro);
        b.writeVarLong(m.dia);
        b.writeVarInt(m.vaga);
        b.writeEnum(m.acao);
    }

    private static Optional<NetworkDirection> paraCliente() {
        return Optional.of(NetworkDirection.PLAY_TO_CLIENT);
    }

    private static void tratar(Supplier<NetworkEvent.Context> c, Runnable oque) {
        c.get().enqueueWork(oque);
        c.get().setPacketHandled(true);
    }

    public static void apertar(Botao b) {
        CANAL.sendToServer(b);
    }

    private static void mandar(ServerPlayer p, Object m) {
        if (!(p instanceof FakePlayer) && p.connection != null) CANAL.send(PacketDistributor.PLAYER.with(() -> p), m);
    }

    public static void estado(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        for (Race r : Race.values()) t.putInt(Reputacao.chave(r), Reputacao.pontos(p, r));
        t.putIntArray("Niveis", new int[]{ReputacaoConfig.INIMIGO.get(), ReputacaoConfig.AMIGO.get(), ReputacaoConfig.ALIADO.get()});
        t.put("Missoes", Missao.escrever(Missao.aceitas(p)));
        t.put("Alfas", com.povosdomundo.alfa.Alfas.recordes(p).copy());
        mandar(p, new Estado(t));
    }

    static void mudou(ServerPlayer p, Race povo, int antes, int agora) {
        mandar(p, new Mudou(povo, antes, agora));
    }

    public static void quadro(ServerPlayer p, CompoundTag dados) {
        mandar(p, new Quadro(dados));
    }

    private Rede() {}
}
