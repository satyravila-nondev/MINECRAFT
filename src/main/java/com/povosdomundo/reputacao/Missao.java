package com.povosdomundo.reputacao;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.contrato.CartazItem;
import com.povosdomundo.contrato.Contrato;
import com.povosdomundo.contrato.ContratoConfig;
import com.povosdomundo.contrato.Contratos;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.guerra.Aliancas;
import com.povosdomundo.guerra.Ataque;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Uma missao do quadro de recompensas. Cada quadro tem tres por dia, iguais para todos os jogadores: entrega comum, caca e entrega rara.
 * alvo: o item pedido, a criatura cacada ou "povo:goblin" para qualquer guerreiro de um povo.
 */
public record Missao(Race povo, long dia, int vaga, boolean caca, String alvo, int quantos, int pontos, int moedas, int feito) {

    public static final int POR_DIA = 3, MAXIMO_ACEITAS = 6, VAGA_CONTRATO = 3;
    private static final String ACEITAS = "PovosMissoes", LISTA = "Lista", FEITAS = "PovosMissoesFeitas", POVO = "povo:", CONTRATO = "contrato:";

    private record Pedido(String alvo, int quantos) {
        static Pedido de(ItemLike item, int quantos) {
            return new Pedido(String.valueOf(ForgeRegistries.ITEMS.getKey(item.asItem())), quantos);
        }
    }

    // ------------------------------------------------------------------ sorteio
    /** As missoes de hoje deste povo. */
    public static List<Missao> doDia(Race povo, long dia, long semente) {
        RandomSource sorte = RandomSource.create(semente ^ dia * 341873128712L ^ (povo.ordinal() + 1) * 132897987541L);
        sorte.nextInt();
        Pedido comum = um(sorte, comuns(povo)), caca = um(sorte, cacas(povo)), raro = um(sorte, raros(povo));
        return List.of(new Missao(povo, dia, 0, false, comum.alvo, comum.quantos, ReputacaoConfig.MISSAO_ENTREGA.get(), 4, 0),
                new Missao(povo, dia, 1, true, caca.alvo, caca.quantos, ReputacaoConfig.MISSAO_CACA.get(), 6, 0),
                new Missao(povo, dia, 2, false, raro.alvo, raro.quantos, ReputacaoConfig.MISSAO_RARA.get(), 9, 0));
    }

    /** O cartaz especial: uma fera com nome, trocada a cada poucos dias. O dia guardado e o do comeco do periodo. */
    public static Missao contratoDe(Race povo, long dia, long semente) {
        long periodo = dia / ContratoConfig.DIAS.get();
        Contrato c = Contrato.sortear(povo.ordinal(), periodo, semente);
        return new Missao(povo, periodo * ContratoConfig.DIAS.get(), VAGA_CONTRATO, true, CONTRATO + c.id, 1, ContratoConfig.REPUTACAO.get(), ContratoConfig.VINTENS.get(), 0);
    }

    /** A fera deste cartaz, ou nulo se for uma missao comum. */
    @Nullable
    public Contrato contrato() {
        return alvo.startsWith(CONTRATO) ? Contrato.de(alvo.substring(CONTRATO.length())) : null;
    }

    private static Pedido um(RandomSource sorte, List<Pedido> lista) {
        return lista.get(sorte.nextInt(lista.size()));
    }

    private static List<Pedido> comuns(Race povo) {
        return switch (povo) {
            case GOBLIN -> List.of(Pedido.de(Items.BREAD, 8), Pedido.de(Items.COOKED_CHICKEN, 6), Pedido.de(Items.COPPER_INGOT, 12), Pedido.de(Items.GUNPOWDER, 5));
            case KOBOLD -> List.of(Pedido.de(Items.COAL, 24), Pedido.de(Items.REDSTONE, 16), Pedido.de(Items.BAKED_POTATO, 10), Pedido.de(Items.COPPER_INGOT, 16));
            case LIZARDFOLK -> List.of(Pedido.de(Items.COOKED_COD, 8), Pedido.de(Items.CLAY_BALL, 24), Pedido.de(Items.MELON_SLICE, 16), Pedido.de(Items.IRON_INGOT, 6));
            case ANAO -> List.of(Pedido.de(Items.IRON_INGOT, 10), Pedido.de(Items.COAL, 24), Pedido.de(Items.COOKED_BEEF, 8), Pedido.de(Items.BREAD, 12));
            case ELFO -> List.of(Pedido.de(Items.APPLE, 8), Pedido.de(Items.SWEET_BERRIES, 16), Pedido.de(Items.OAK_SAPLING, 12), Pedido.de(Items.LAPIS_LAZULI, 12));
            case ORC -> List.of(Pedido.de(Items.COOKED_PORKCHOP, 8), Pedido.de(Items.IRON_INGOT, 10), Pedido.de(Items.LEATHER, 8), Pedido.de(Items.CARROT, 16));
            default -> List.of(Pedido.de(Items.REDSTONE, 24), Pedido.de(Items.COOKED_MUTTON, 6), Pedido.de(Items.GLASS, 16), Pedido.de(Items.IRON_INGOT, 12));
        };
    }

    private static List<Pedido> cacas(Race povo) {
        List<Pedido> l = new ArrayList<>(List.of(new Pedido("minecraft:zombie", 8), new Pedido("minecraft:skeleton", 6), new Pedido("minecraft:spider", 5),
                new Pedido("minecraft:creeper", 4), new Pedido(POVO + "morto", 5)));
        String praga = switch (povo) {
            case GOBLIN, ORC -> "javali";
            case KOBOLD, EXILADO -> "aranha_cristal";
            case LIZARDFOLK -> "crocodilo";
            case ANAO -> "troll";
            default -> "ent";
        };
        Pedido daRegiao = new Pedido(PovosDoMundo.MOD_ID + ":" + praga, povo == Race.ANAO || povo == Race.ELFO ? 2 : 4);
        l.add(daRegiao);
        l.add(daRegiao);
        for (Race r : Aliancas.inimigosDe(povo)) if (!r.hostil()) l.add(new Pedido(POVO + Reputacao.chave(r), 3));
        return l;
    }

    /** Coisas mais dificeis, quase sempre o material de outro povo. */
    private static List<Pedido> raros(Race povo) {
        List<Pedido> l = new ArrayList<>(List.of(Pedido.de(Items.GOLD_INGOT, 6), Pedido.de(Items.DIAMOND, 2), Pedido.de(Items.ENDER_PEARL, 2),
                Pedido.de(ModItems.MATERIAIS.get(Race.MORTO).get(), 3)));
        for (Race r : Race.values()) if (r != povo && !r.hostil() && Aliancas.amigos(povo, r)) l.add(Pedido.de(ModItems.MATERIAIS.get(r).get(), 3));
        return l;
    }

    // ------------------------------------------------------------------ textos e desenho
    private Item item() {
        return ForgeRegistries.ITEMS.getValue(new ResourceLocation(alvo));
    }

    public Component nomeDoAlvo() {
        if (!caca) return new ItemStack(item()).getHoverName();
        if (contrato() != null) return contrato().nome();
        if (alvo.startsWith(POVO)) return Component.translatable("missao.povosdomundo.guerreiros", Ataque.povo(povoCacado()));
        var tipo = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(alvo));
        return tipo == null ? Component.literal(alvo) : tipo.getDescription();
    }

    public Component titulo() {
        if (contrato() != null) return Contratos.texto("titulo", contrato().nome());
        return Component.translatable("missao.povosdomundo." + (caca ? "caca" : "entrega"), quantos, nomeDoAlvo());
    }

    private Race povoCacado() {
        return Race.valueOf(alvo.substring(POVO.length()).toUpperCase(Locale.ROOT));
    }

    public ItemStack icone() {
        if (!caca) return new ItemStack(item());
        if (contrato() != null) return CartazItem.de(contrato());
        if (alvo.startsWith(POVO)) return new ItemStack(ModItems.MATERIAIS.get(povoCacado()).get());
        var tipo = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(alvo));
        SpawnEggItem ovo = tipo == null ? null : ForgeSpawnEggItem.fromEntityType(tipo);
        return ovo == null ? new ItemStack(Items.IRON_SWORD) : new ItemStack(ovo);
    }

    // ------------------------------------------------------------------ andamento
    boolean mesma(Missao m) {
        return povo == m.povo && dia == m.dia && vaga == m.vaga;
    }

    private Missao comFeito(int novo) {
        return new Missao(povo, dia, vaga, caca, alvo, quantos, pontos, moedas, novo);
    }

    /** Quanto ja foi cacado ou, nas entregas, quanto esta na mochila. */
    public int andamento(Player p) {
        if (caca) return feito;
        int tem = 0;
        for (ItemStack s : p.getInventory().items) if (serve(s)) tem += s.getCount();
        return Math.min(tem, quantos);
    }

    private boolean serve(ItemStack s) {
        return s.is(item()) && !s.hasTag();                 // item com nome ou encantamento nao e entregue sem querer
    }

    boolean pronta(Player p) {
        return andamento(p) >= quantos;
    }

    void recolher(Player p) {
        if (caca) return;
        int falta = quantos;
        for (ItemStack s : p.getInventory().items) {
            if (falta <= 0 || !serve(s)) continue;
            int tira = Math.min(falta, s.getCount());
            s.shrink(tira);
            falta -= tira;
        }
    }

    private boolean conta(LivingEntity morto) {
        if (!caca) return false;
        if (contrato() != null) return morto.getPersistentData().getString(Contratos.FERA).equals(contrato().id);
        if (alvo.startsWith(POVO)) return morto instanceof RaceWarrior w && w.povo() == povoCacado() && w.dono() == null;
        return alvo.equals(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(morto.getType())));
    }

    // ------------------------------------------------------------------ guardadas no jogador
    public static List<Missao> aceitas(Player p) {
        List<Missao> l = new ArrayList<>();
        for (Tag t : Reputacao.caixa(p, ACEITAS).getList(LISTA, Tag.TAG_COMPOUND)) l.add(ler((CompoundTag) t));
        return l;
    }

    static void guardar(Player p, List<Missao> aceitas) {
        Reputacao.caixa(p, ACEITAS).put(LISTA, escrever(aceitas));
    }

    private String idDoDia() {
        return Reputacao.chave(povo) + vaga;
    }

    static boolean jaFez(Player p, Missao m) {
        return Reputacao.caixa(p, FEITAS).getLong(m.idDoDia()) == m.dia + 1L;       // mais um: zero quer dizer nunca
    }

    static void marcarFeita(Player p, Missao m) {
        Reputacao.caixa(p, FEITAS).putLong(m.idDoDia(), m.dia + 1L);
    }

    /** Conta a caca nas missoes aceitas e devolve as que andaram. */
    static List<Missao> contarCaca(Player p, LivingEntity morto) {
        List<Missao> todas = aceitas(p), andaram = new ArrayList<>();
        for (int i = 0; i < todas.size(); i++) {
            Missao m = todas.get(i);
            if (m.feito >= m.quantos || !m.conta(morto)) continue;
            todas.set(i, m.comFeito(m.feito + 1));
            andaram.add(todas.get(i));
        }
        if (!andaram.isEmpty()) guardar(p, todas);
        return andaram;
    }

    /** Bicho entregue vivo conta como cacado nas missoes aceitas. */
    public static void entregouVivo(net.minecraft.server.level.ServerPlayer p, LivingEntity bicho) {
        if (!contarCaca(p, bicho).isEmpty()) Rede.estado(p);
    }

    static ListTag escrever(List<Missao> lista) {
        ListTag l = new ListTag();
        for (Missao m : lista) l.add(m.escrever());
        return l;
    }

    CompoundTag escrever() {
        CompoundTag t = new CompoundTag();
        t.putString("Povo", povo.name());
        t.putLong("Dia", dia);
        t.putInt("Vaga", vaga);
        t.putBoolean("Caca", caca);
        t.putString("Alvo", alvo);
        t.putInt("Quantos", quantos);
        t.putInt("Pontos", pontos);
        t.putInt("Moedas", moedas);
        t.putInt("Feito", feito);
        return t;
    }

    public static Missao ler(CompoundTag t) {
        return new Missao(Race.valueOf(t.getString("Povo")), t.getLong("Dia"), t.getInt("Vaga"), t.getBoolean("Caca"), t.getString("Alvo"),
                t.getInt("Quantos"), t.getInt("Pontos"), t.getInt(t.contains("Moedas") ? "Moedas" : "Esmeraldas"), t.getInt("Feito"));
    }

    /** O alvo existe mesmo? */
    public boolean valida() {
        if (!caca) return item() != null && item() != Items.AIR;
        if (alvo.startsWith(CONTRATO)) return contrato() != null;
        return alvo.startsWith(POVO) ? povoCacado() != povo : ForgeRegistries.ENTITY_TYPES.containsKey(new ResourceLocation(alvo));
    }
}
