package com.povosdomundo.vila;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.reputacao.ReputacaoConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

/** A tela do Marco e os pedidos que ela faz. O servidor confere tudo de novo. */
public final class RedeVila {

    private static final String VERSAO = "3";
    private static final SimpleChannel CANAL = NetworkRegistry.newSimpleChannel(new ResourceLocation(PovosDoMundo.MOD_ID, "vila"), () -> VERSAO, VERSAO::equals, VERSAO::equals);
    private static final double ALCANCE = 8.0D;

    public enum Acao { ENTREGAR, CANCELAR, DIVIDIR, OLHAR }

    /** Abre, ou atualiza, a tela do Marco. */
    public record Tela(CompoundTag dados) {}

    public record Botao(BlockPos marco, Acao acao) {}

    /** O lugar escolhido para a construcao. */
    public record Lugar(BlockPos marco, Construcao oque, BlockPos canto, int giro) {}

    /** Chamar um morador para a casa, ou mandar embora o que esta nela. */
    public record Casa(BlockPos marco, int obra, Race povo, boolean chamar) {}

    /** Trocar o esquadro do construtor deste povo pelo proximo. */
    public record Subir(BlockPos marco, Race povo) {}

    static void iniciar() {
        CANAL.registerMessage(0, Tela.class, (m, b) -> b.writeNbt(m.dados), b -> new Tela(b.readNbt()),
                (m, c) -> tratar(c, () -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.vila.cliente.VilaScreen.receber(m.dados))), Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CANAL.registerMessage(1, Botao.class, (m, b) -> b.writeBlockPos(m.marco).writeEnum(m.acao), b -> new Botao(b.readBlockPos(), b.readEnum(Acao.class)),
                (m, c) -> tratar(c, () -> apertou(c.get().getSender(), m)), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CANAL.registerMessage(2, Lugar.class, (m, b) -> b.writeBlockPos(m.marco).writeEnum(m.oque).writeBlockPos(m.canto).writeVarInt(m.giro),
                b -> new Lugar(b.readBlockPos(), b.readEnum(Construcao.class), b.readBlockPos(), b.readVarInt()),
                (m, c) -> tratar(c, () -> escolheu(c.get().getSender(), m)), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CANAL.registerMessage(3, Casa.class, (m, b) -> b.writeBlockPos(m.marco).writeVarInt(m.obra).writeEnum(m.povo).writeBoolean(m.chamar),
                b -> new Casa(b.readBlockPos(), b.readVarInt(), b.readEnum(Race.class), b.readBoolean()),
                (m, c) -> tratar(c, () -> morar(c.get().getSender(), m)), Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CANAL.registerMessage(4, Subir.class, (m, b) -> b.writeBlockPos(m.marco).writeEnum(m.povo), b -> new Subir(b.readBlockPos(), b.readEnum(Race.class)),
                (m, c) -> tratar(c, () -> subir(c.get().getSender(), m)), Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    private static void tratar(Supplier<NetworkEvent.Context> c, Runnable oque) {
        c.get().enqueueWork(oque);
        c.get().setPacketHandled(true);
    }

    public static void mandar(Object m) {
        CANAL.sendToServer(m);
    }

    // ------------------------------------------------------------------ o que o servidor faz
    @Nullable
    private static Vilas.Vila vila(@Nullable ServerPlayer p, BlockPos marco) {
        if (p == null || !p.isAlive() || p.isSpectator() || p.level().dimension() != net.minecraft.world.level.Level.OVERWORLD) return null;
        Vilas.Vila v = Vilas.de(p.server).no(marco);
        return v != null && v.participa(p) ? v : null;
    }

    private static void apertou(ServerPlayer p, Botao b) {
        Vilas.Vila v = vila(p, b.marco);
        if (v == null || p.distanceToSqr(b.marco.getCenter()) > ALCANCE * ALCANCE) return;
        Vilas vilas = Vilas.de(p.server);
        switch (b.acao) {
            case ENTREGAR -> vilas.entregar(p, v);
            case CANCELAR -> vilas.cancelar(p, v);
            case DIVIDIR -> vilas.dividir(v, p);
            default -> { }
        }
        if (v.participa(p)) abrir(p, v);
    }

    private static void escolheu(ServerPlayer p, Lugar l) {
        Vilas.Vila v = vila(p, l.marco);
        if (v != null) Vilas.de(p.server).contratar(p, v, l.oque, l.canto, l.giro);
    }

    private static void subir(ServerPlayer p, Subir m) {
        Vilas.Vila v = vila(p, m.marco);
        if (v == null || p.distanceToSqr(m.marco.getCenter()) > ALCANCE * ALCANCE) return;
        Vilas.de(p.server).subir(p, v, m.povo);
        abrir(p, v);
    }

    private static void morar(ServerPlayer p, Casa m) {
        Vilas.Vila v = vila(p, m.marco);
        if (v == null || p.distanceToSqr(m.marco.getCenter()) > ALCANCE * ALCANCE || m.obra < 0 || m.obra >= v.obras().size()) return;
        if (m.chamar) Moradores.chamar(p, v, v.obras().get(m.obra), m.povo);
        else Moradores.dispensar(p.serverLevel(), v.obras().get(m.obra));
        abrir(p, v);
    }

    // ------------------------------------------------------------------ o que a tela mostra
    public static void abrir(ServerPlayer p, Vilas.Vila v) {
        if (!(p instanceof FakePlayer) && p.connection != null) CANAL.send(PacketDistributor.PLAYER.with(() -> p), new Tela(escrever(p, v)));
    }

    static CompoundTag escrever(ServerPlayer p, Vilas.Vila v) {
        CompoundTag t = new CompoundTag();
        t.put("Marco", NbtUtils.writeBlockPos(v.marco()));
        t.putString("Nome", v.nome);
        boolean dono = v.dono.equals(p.getUUID());
        ServerPlayer perto = dono ? Vilas.de(p.server).porPerto(v, p) : null;
        String ultimo = v.membros.isEmpty() ? "" : List.copyOf(v.membros.values()).get(v.membros.size() - 1);
        t.putString("Dividir", !dono ? "sair" : perto != null ? "dividir" : ultimo.isEmpty() ? "" : "tirar");
        t.putString("Quem", !dono ? "" : perto != null ? perto.getGameProfile().getName() : ultimo);
        t.putInt("Raio", VilaConfig.RAIO.get());
        t.putInt("Perto", VilaConfig.PERTO.get());
        t.putInt("Aliado", ReputacaoConfig.ALIADO.get());
        t.putInt("Prontas", (int) v.obras().stream().filter(Obra::pronta).count());
        int[] pontos = new int[Race.values().length], precos = new int[Construcao.Tamanho.values().length];
        for (Race r : Race.values()) pontos[r.ordinal()] = r.hostil() ? 0 : Reputacao.pontos(p, r);
        for (Construcao.Tamanho q : Construcao.Tamanho.values()) precos[q.ordinal()] = q.preco();
        t.putIntArray("Pontos", pontos);
        t.putIntArray("Precos", precos);
        int[] esquadros = new int[Race.values().length], porEsquadro = new int[Esquadro.values().length], blocos = new int[Esquadro.values().length];
        for (Race r : Race.values()) esquadros[r.ordinal()] = v.esquadro(r).ordinal();
        for (Esquadro e : Esquadro.values()) {
            porEsquadro[e.ordinal()] = e.preco();
            blocos[e.ordinal()] = e.blocosPorSegundo();
        }
        t.putIntArray("Esquadros", esquadros);
        t.putIntArray("PrecosDoEsquadro", porEsquadro);
        t.putIntArray("Blocos", blocos);
        CompoundTag materiais = new CompoundTag();
        for (Construcao c : Construcao.values()) materiais.putIntArray(c.id(), Planta.de(c, 0).materiais());
        t.put("Materiais", materiais);
        List<BoundingBox> caixas = v.caixas();
        int[] cantos = new int[caixas.size() * 6];
        for (int i = 0; i < caixas.size(); i++) {
            BoundingBox c = caixas.get(i);
            int[] seis = {c.minX(), c.minY(), c.minZ(), c.maxX(), c.maxY(), c.maxZ()};
            System.arraycopy(seis, 0, cantos, i * 6, 6);
        }
        t.putIntArray("Caixas", cantos);
        t.putInt("PrecoMorador", VilaConfig.MORADOR.get());
        t.putInt("Maxima", VilaConfig.MORADOR_REPUTACAO.get());
        ListTag casas = new ListTag();
        for (int i = 0; i < v.obras().size(); i++) {
            Obra c = v.obras().get(i);
            if (!c.oque.casa || !c.pronta()) continue;
            CompoundTag q = new CompoundTag();
            q.putInt("Obra", i);
            q.putString("Oque", c.oque.id());
            q.putString("Povo", c.povoDoMorador() == null ? "" : c.povoDoMorador().name());
            q.putString("Nome", Moradores.nome(p.serverLevel(), c));
            casas.add(q);
        }
        t.put("Casas", casas);
        Obra o = v.atual();
        if (o != null) {
            CompoundTag q = new CompoundTag();
            q.putString("Oque", o.oque.id());
            q.putIntArray("Precisa", o.precisa);
            q.putIntArray("Tem", o.tem);
            q.putInt("Porcento", o.porcento());
            q.putBoolean("Completa", o.completa());
            t.put("Obra", q);
        }
        return t;
    }

    private RedeVila() {}
}
