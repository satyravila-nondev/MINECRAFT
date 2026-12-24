package com.povosdomundo.vila;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Nomes;
import com.povosdomundo.entity.Race;
import com.povosdomundo.moeda.Moedas;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntUnaryOperator;

/** As vilas dos jogadores, gravadas com o mundo. Cada jogador tem uma, ou divide a de alguem. */
public final class Vilas extends SavedData {

    private static final String ARQUIVO = PovosDoMundo.MOD_ID + "_vilas";
    private static final double CONVIDAR = 16.0D;

    public static final class Vila {
        public final UUID dono;
        String nome;
        BlockPos marco;
        boolean dePe = true;
        final Map<UUID, String> membros = new LinkedHashMap<>();
        final List<Obra> obras = new ArrayList<>();
        /** O construtor de cada povo e sempre o mesmo: aqui fica o nome dele. */
        final Map<Race, String> construtores = new EnumMap<>(Race.class);
        /** O esquadro do construtor de cada povo. Quem nao esta aqui tem o de ferro. */
        final Map<Race, Esquadro> esquadros = new EnumMap<>(Race.class);

        public Esquadro esquadro(Race povo) {
            return esquadros.getOrDefault(povo, Esquadro.FERRO);
        }

        Vila(UUID dono, String nome, BlockPos marco) {
            this.dono = dono;
            this.nome = nome;
            this.marco = marco.immutable();
        }

        public boolean participa(Player p) {
            return dono.equals(p.getUUID()) || membros.containsKey(p.getUUID());
        }

        public BlockPos marco() {
            return marco;
        }

        public List<Obra> obras() {
            return obras;
        }

        /** A obra em andamento, ou nulo. So ha uma por vez. */
        @Nullable
        public Obra atual() {
            for (Obra o : obras) if (!o.pronta) return o;
            return null;
        }

        public List<BoundingBox> caixas() {
            return obras.stream().map(Obra::caixa).toList();
        }
    }

    private final Map<UUID, Vila> vilas = new LinkedHashMap<>();

    public static Vilas de(MinecraftServer servidor) {
        return servidor.overworld().getDataStorage().computeIfAbsent(Vilas::ler, Vilas::new, ARQUIVO);
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("vila.povosdomundo." + chave, partes);
    }

    public Collection<Vila> todas() {
        return vilas.values();
    }

    /** Os nomes de todos os moradores e construtores. */
    public List<String> nomes() {
        List<String> l = new ArrayList<>();
        for (Vila v : vilas.values()) {
            l.addAll(v.construtores.values());
            for (Obra o : v.obras) if (o.morador != null && o.nomeDoMorador != null) l.add(o.nomeDoMorador);
        }
        return l;
    }

    public String nomeDoConstrutor(ServerLevel mundo, Vila v, Race povo) {
        String nome = v.construtores.get(povo);
        if (nome == null) {
            nome = Nomes.sortear(mundo.getServer(), povo, mundo.random);
            v.construtores.put(povo, nome);
            setDirty();
        }
        return nome;
    }

    /** A vila do jogador, dele ou dividida. */
    @Nullable
    public Vila doJogador(Player p) {
        Vila propria = vilas.get(p.getUUID());
        return propria != null ? propria : vilas.values().stream().filter(v -> v.participa(p)).findFirst().orElse(null);
    }

    @Nullable
    public Vila no(BlockPos marco) {
        return vilas.values().stream().filter(v -> v.dePe && v.marco.equals(marco)).findFirst().orElse(null);
    }

    // ------------------------------------------------------------------ o Marco
    /** Nulo se o jogador pode por o Marco aqui; senao, o motivo. */
    @Nullable
    public Component recusa(Player p, BlockPos onde) {
        int raio = VilaConfig.RAIO.get();
        Vila minha = doJogador(p);
        if (minha != null && !minha.dono.equals(p.getUUID())) return texto("ja_divide", minha.nome);
        if (minha != null && minha.dePe) return texto("ja_tem", minha.marco.getX(), minha.marco.getY(), minha.marco.getZ());
        for (Vila v : vilas.values()) if (v != minha && v.dePe && longe(v.marco, onde) < raio * 2) return texto("perto_de_outra", v.nome);
        if (minha != null && !minha.obras.isEmpty() && !p.isSecondaryUseActive() && longe(minha.marco, onde) > raio) return texto("longe", minha.marco.getX(), minha.marco.getY(), minha.marco.getZ());
        return null;
    }

    private static int longe(BlockPos a, BlockPos b) {
        return Math.max(Math.abs(a.getX() - b.getX()), Math.abs(a.getZ() - b.getZ()));
    }

    public void fundar(Player p, BlockPos onde) {
        Vila v = vilas.get(p.getUUID());
        boolean volta = v != null && longe(v.marco, onde) <= VilaConfig.RAIO.get();
        if (!volta) {
            Vila nova = new Vila(p.getUUID(), p.getGameProfile().getName(), onde);
            if (v != null) {
                nova.membros.putAll(v.membros);
                nova.construtores.putAll(v.construtores);
                nova.esquadros.putAll(v.esquadros);
            }
            vilas.put(p.getUUID(), nova);
        } else {
            v.marco = onde.immutable();
            v.dePe = true;
        }
        setDirty();
        p.displayClientMessage((volta && !v.obras.isEmpty() ? texto("de_volta") : texto("fundada", VilaConfig.RAIO.get())).withStyle(ChatFormatting.GOLD), false);
    }

    void tirouMarco(BlockPos onde) {
        Vila v = no(onde);
        if (v == null) return;
        v.dePe = false;
        setDirty();
    }

    // ------------------------------------------------------------------ dividir com a dupla
    @Nullable
    ServerPlayer porPerto(Vila v, ServerPlayer dono) {
        if (v.membros.size() >= VilaConfig.MEMBROS.get()) return null;
        ServerPlayer melhor = null;
        for (ServerPlayer o : dono.serverLevel().players()) {
            if (o == dono || o.isSpectator() || o.distanceToSqr(dono) > CONVIDAR * CONVIDAR || doJogador(o) != null) continue;
            if (melhor == null || o.distanceToSqr(dono) < melhor.distanceToSqr(dono)) melhor = o;
        }
        return melhor;
    }

    /** O botao do canto: o dono chama quem esta perto, ou tira o ultimo que chamou; quem divide sai. */
    void dividir(Vila v, ServerPlayer p) {
        if (!v.dono.equals(p.getUUID())) {
            v.membros.remove(p.getUUID());
            avisar(p.server, v, texto("saiu", p.getGameProfile().getName()));
            p.displayClientMessage(texto("saiu", p.getGameProfile().getName()), false);
        } else {
            ServerPlayer novo = porPerto(v, p);
            if (novo != null) {
                v.membros.put(novo.getUUID(), novo.getGameProfile().getName());
                avisar(p.server, v, texto("entrou", novo.getGameProfile().getName(), v.nome).withStyle(ChatFormatting.GREEN));
            } else if (!v.membros.isEmpty()) {
                UUID ultimo = new ArrayList<>(v.membros.keySet()).get(v.membros.size() - 1);
                avisar(p.server, v, texto("saiu", v.membros.get(ultimo)));
                v.membros.remove(ultimo);
            }
        }
        setDirty();
    }

    static void avisar(MinecraftServer s, Vila v, Component texto) {
        for (ServerPlayer p : s.getPlayerList().getPlayers()) if (v.participa(p)) p.displayClientMessage(texto, false);
    }

    static void avisarPerto(ServerLevel mundo, Vila v, Obra o, Component texto) {
        for (ServerPlayer p : mundo.players()) if (v.participa(p) && p.distanceToSqr(o.caixa().getCenter().getCenter()) < 1024.0D) p.displayClientMessage(texto, true);
    }

    // ------------------------------------------------------------------ a obra
    /** Contrata: confere tudo de novo, cobra a mao de obra e marca o lugar. */
    public boolean contratar(ServerPlayer p, Vila v, Construcao c, BlockPos canto, int giro) {
        Component nao = null;
        int preco = c.tamanho.preco();
        boolean criativo = p.getAbilities().instabuild;
        if (v.atual() != null) nao = texto("uma_por_vez");
        else if (Reputacao.nivel(p, c.povo) != Nivel.ALIADO) nao = texto("so_aliado", Reputacao.pontos(p, c.povo), com.povosdomundo.reputacao.ReputacaoConfig.ALIADO.get());
        else if (!v.esquadro(c.povo).faz(c)) nao = texto("so_esquadro", Esquadro.para(c).nome());
        else if (!criativo && p.getInventory().countItem(Moedas.DOBRAO.get()) < preco) nao = texto("sem_dinheiro", preco);
        else {
            Planta planta = Planta.de(c, giro);
            BoundingBox caixa = planta.caixa(canto);
            if (longe(canto, v.marco) > VilaConfig.RAIO.get() || !p.level().hasChunksAt(caixa.minX(), caixa.minZ(), caixa.maxX(), caixa.maxZ())) nao = texto("fora");
            else {
                Terreno.Exame exame = Terreno.examinar(p.level(), planta, canto, v.marco, VilaConfig.RAIO.get(), v.caixas());
                if (!exame.serve()) nao = exame.texto();
            }
        }
        if (nao != null) {
            p.displayClientMessage(nao.copy().withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!criativo) p.getInventory().clearOrCountMatchingItems(s -> s.is(Moedas.DOBRAO.get()), preco, p.inventoryMenu.getCraftSlots());
        v.obras.add(new Obra(c, canto, giro, Planta.de(c, giro).materiais(), criativo ? 0 : preco));
        setDirty();
        p.displayClientMessage(texto("combinado", c.nome(), preco).withStyle(ChatFormatting.GOLD), false);
        som(p, SoundEvents.VILLAGER_WORK_CARTOGRAPHER);
        return true;
    }

    /** Troca o esquadro do construtor de um povo pelo proximo. Vale para a vila toda, ate com obra em andamento. */
    public boolean subir(ServerPlayer p, Vila v, Race povo) {
        Esquadro atual = v.esquadro(povo), novo = atual.proximo();
        if (povo.hostil() || atual.ultimo()) return false;
        Component nao = null;
        boolean criativo = p.getAbilities().instabuild;
        if (Reputacao.nivel(p, povo) != Nivel.ALIADO) nao = texto("so_aliado", Reputacao.pontos(p, povo), com.povosdomundo.reputacao.ReputacaoConfig.ALIADO.get());
        else if (!criativo && p.getInventory().countItem(Moedas.DOBRAO.get()) < novo.preco()) nao = texto("sem_esquadro", novo.preco());
        if (nao != null) {
            p.displayClientMessage(nao.copy().withStyle(ChatFormatting.RED), true);
            return false;
        }
        if (!criativo && novo.preco() > 0) p.getInventory().clearOrCountMatchingItems(s -> s.is(Moedas.DOBRAO.get()), novo.preco(), p.inventoryMenu.getCraftSlots());
        v.esquadros.put(povo, novo);
        setDirty();
        avisar(p.server, v, texto("subiu", nomeDoConstrutor(p.serverLevel(), v, povo), Component.translatable("entity.povosdomundo." + povo.name().toLowerCase(java.util.Locale.ROOT)), novo.nome()).withStyle(ChatFormatting.GOLD));
        som(p, SoundEvents.SMITHING_TABLE_USE);
        return true;
    }

    /** Recolhe da mochila e dos baus encostados no Marco o que ainda falta. Devolve quanto entrou. */
    public int entregar(ServerPlayer p, Vila v) {
        Obra o = v.atual();
        if (o == null || o.completa()) return 0;
        int entrou = 0;
        if (p.getAbilities().instabuild) {
            System.arraycopy(o.precisa, 0, o.tem, 0, o.tem.length);
            entrou = 1;
        } else {
            for (Material m : Material.values()) {
                int i = m.ordinal();
                for (ItemStack s : p.getInventory().items) entrou += recolher(o, m, s, n -> {
                    s.shrink(n);
                    return n;
                });
                for (Direction d : Direction.values()) {
                    if (o.tem[i] >= o.precisa[i]) break;
                    var bau = p.level().getBlockEntity(v.marco.relative(d));
                    IItemHandler h = bau == null ? null : bau.getCapability(ForgeCapabilities.ITEM_HANDLER, d.getOpposite()).orElse(null);
                    for (int k = 0; h != null && k < h.getSlots(); k++) {
                        int vaga = k;
                        entrou += recolher(o, m, h.getStackInSlot(k).copy(), n -> h.extractItem(vaga, n, false).getCount());
                    }
                }
            }
        }
        if (entrou > 0) setDirty();
        som(p, entrou > 0 ? SoundEvents.ARMOR_EQUIP_LEATHER : SoundEvents.VILLAGER_NO);
        if (o.completa()) avisar(p.server, v, texto("comecou").withStyle(ChatFormatting.GREEN));
        else p.displayClientMessage((entrou > 0 ? texto("recebido", entrou).withStyle(ChatFormatting.GREEN) : texto("nada").withStyle(ChatFormatting.GRAY)), true);
        return entrou;
    }

    private static int recolher(Obra o, Material m, ItemStack s, IntUnaryOperator tirar) {
        int i = m.ordinal(), valor = m.valor(s), falta = o.precisa[i] - o.tem[i];
        if (valor == 0 || falta <= 0) return 0;
        var item = s.getItem();
        int n = tirar.applyAsInt(Math.min(s.getCount(), (falta + valor - 1) / valor));
        if (n <= 0) return 0;
        o.tem[i] = Math.min(o.precisa[i], o.tem[i] + n * valor);
        o.entregues.merge(item, n, Integer::sum);
        return n;
    }

    /** So antes de comecar: devolve a mao de obra e os materiais. */
    public boolean cancelar(ServerPlayer p, Vila v) {
        Obra o = v.atual();
        if (o == null || o.completa()) return false;
        v.obras.remove(o);
        o.entregues.forEach((item, n) -> {
            for (int falta = n; falta > 0; falta -= item.getMaxStackSize()) p.getInventory().placeItemBackInInventory(new ItemStack(item, Math.min(falta, item.getMaxStackSize())));
        });
        Moedas.pagar(p, o.pago);
        setDirty();
        p.displayClientMessage(texto("devolvido"), false);
        return true;
    }

    private static void som(ServerPlayer p, SoundEvent qual) {
        p.level().playSound(null, p.blockPosition(), qual, SoundSource.BLOCKS, 0.9F, 1.0F);
    }

    // ------------------------------------------------------------------ gravar
    public static Vilas ler(CompoundTag tag) {
        Vilas r = new Vilas();
        for (Tag t : tag.getList("Vilas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            Vila v = new Vila(c.getUUID("Dono"), c.getString("Nome"), NbtUtils.readBlockPos(c.getCompound("Marco")));
            v.dePe = c.getBoolean("DePe");
            for (Tag m : c.getList("Membros", Tag.TAG_COMPOUND)) v.membros.put(((CompoundTag) m).getUUID("Id"), ((CompoundTag) m).getString("Nome"));
            CompoundTag nomes = c.getCompound("Construtores");
            for (Race povo : Race.values()) if (nomes.contains(povo.name())) v.construtores.put(povo, nomes.getString(povo.name()));
            CompoundTag esquadros = c.getCompound("Esquadros");
            for (Race povo : Race.values()) if (esquadros.contains(povo.name())) v.esquadros.put(povo, Esquadro.ler(esquadros.getString(povo.name())));
            for (Tag o : c.getList("Obras", Tag.TAG_COMPOUND)) {
                try {
                    v.obras.add(Obra.ler((CompoundTag) o));
                } catch (IllegalArgumentException e) {      // construcao que saiu do mod: o predio fica, so a anotacao some
                    com.mojang.logging.LogUtils.getLogger().warn("Obra desconhecida na vila de {}", v.nome);
                }
            }
            r.vilas.put(v.dono, v);
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (Vila v : vilas.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Dono", v.dono);
            c.putString("Nome", v.nome);
            c.put("Marco", NbtUtils.writeBlockPos(v.marco));
            c.putBoolean("DePe", v.dePe);
            ListTag membros = new ListTag(), obras = new ListTag();
            v.membros.forEach((id, nome) -> {
                CompoundTag m = new CompoundTag();
                m.putUUID("Id", id);
                m.putString("Nome", nome);
                membros.add(m);
            });
            for (Obra o : v.obras) obras.add(o.gravar());
            CompoundTag nomes = new CompoundTag();
            v.construtores.forEach((povo, nome) -> nomes.putString(povo.name(), nome));
            c.put("Construtores", nomes);
            CompoundTag esquadros = new CompoundTag();
            v.esquadros.forEach((povo, e) -> esquadros.putString(povo.name(), e.name()));
            c.put("Esquadros", esquadros);
            c.put("Membros", membros);
            c.put("Obras", obras);
            l.add(c);
        }
        tag.put("Vilas", l);
        return tag;
    }

    /** Para os testes. */
    public void esquecer(UUID dono) {
        vilas.remove(dono);
        setDirty();
    }
}
