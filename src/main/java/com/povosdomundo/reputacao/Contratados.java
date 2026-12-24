package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Nomes;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.moeda.Moedas;
import com.povosdomundo.taverna.Taverna;
import com.povosdomundo.taverna.Tavernas;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Guerreiros pagos: os comuns no quadro das cidades, os de elite nas tavernas. O contrato fica gravado no jogador; o guerreiro nao se grava no mundo,
 * e refeito ao lado do dono sempre que ele entra no jogo ou muda de dimensao, com a vida que tinha.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Contratados {

    private static final String CAIXA = "PovosContratados", LISTA = "Lista", ID = "Id", QUEM = "Quem", RESTA = "Resta", VIDA = "Vida", PARADO = "Parado", NOME = "Nome";
    private static final double LONGE = 22.0D, QUEDA = 12.0D;
    private static final int AVISO = 300;
    private static final Map<UUID, RaceWarrior> ATIVOS = new HashMap<>();

    // ------------------------------------------------------------------ quem se contrata
    /** Magos ficam de fora: o frasco deles acerta o dono tambem. */
    public static List<WarriorType> classes(Race povo) {
        List<WarriorType> l = new ArrayList<>();
        if (povo.hostil()) return l;
        for (WarriorType w : WarriorType.values()) if (w.race == povo && w.style != WarriorType.Style.MAGIC && !elite(w)) l.add(w);
        for (WarriorType w : WarriorType.values()) if (w.race == povo && elite(w)) l.add(w);
        return l;
    }

    /** De elite e a classe de onde sai o Campeao do povo. */
    public static boolean elite(WarriorType w) {
        for (ChampionType c : ChampionType.values()) if (c.base == w) return true;
        return false;
    }

    public static int preco(WarriorType w) {
        return (elite(w) ? ContratadosConfig.PRECO_ELITE : ContratadosConfig.PRECO_COMUM).get();
    }

    public static Nivel precisa(WarriorType w) {
        return elite(w) ? Nivel.ALIADO : Nivel.AMIGO;
    }

    public static double vida(WarriorType w) {
        return Math.rint(w.health * (elite(w) ? ContratadosConfig.VIDA_ELITE : ContratadosConfig.VIDA_COMUM).get());
    }

    public static int limite(MinecraftServer servidor) {
        long jogando = servidor.getPlayerList().getPlayers().stream().filter(p -> !p.isSpectator()).count();
        return (jogando > 1 ? ContratadosConfig.EM_GRUPO : ContratadosConfig.SOZINHO).get();
    }

    // ------------------------------------------------------------------ contratos do jogador
    /** A lista gravada no jogador: mexer nela ja grava. */
    private static ListTag lista(Player p) {
        CompoundTag c = Reputacao.caixa(p, CAIXA);
        if (!c.contains(LISTA, Tag.TAG_LIST)) c.put(LISTA, new ListTag());
        return c.getList(LISTA, Tag.TAG_COMPOUND);
    }

    public static int quantos(Player p) {
        return lista(p).size();
    }

    @Nullable
    private static WarriorType quem(CompoundTag contrato) {
        for (WarriorType w : WarriorType.values()) if (w.id.equals(contrato.getString(QUEM))) return w;
        return null;
    }

    @Nullable
    private static RaceWarrior ativo(CompoundTag contrato) {
        RaceWarrior w = ATIVOS.get(contrato.getUUID(ID));
        return w != null && w.isAlive() && !w.isRemoved() ? w : null;
    }

    /** Os que estao com o jogador agora. */
    public static List<RaceWarrior> de(Player p) {
        List<RaceWarrior> l = new ArrayList<>();
        for (Tag t : lista(p)) {
            RaceWarrior w = ativo((CompoundTag) t);
            if (w != null) l.add(w);
        }
        return l;
    }

    /** O nome proprio, que e o mesmo ate o contrato acabar. Contrato de antes dos nomes ganha o seu aqui. */
    private static MutableComponent nome(CompoundTag contrato, WarriorType quem, ServerPlayer dono) {
        if (!contrato.contains(NOME)) contrato.putString(NOME, Nomes.sortear(dono.server, quem.race, dono.getRandom()));
        return Component.literal(contrato.getString(NOME));
    }

    /** Os nomes de quem tem contrato com o jogador, esteja ao lado dele ou nao. */
    public static List<String> nomes(Player p) {
        List<String> l = new ArrayList<>();
        for (Tag t : lista(p)) if (((CompoundTag) t).contains(NOME)) l.add(((CompoundTag) t).getString(NOME));
        return l;
    }

    private static int dobroes(Player p) {
        return p.getInventory().countItem(Moedas.DOBRAO.get());
    }

    /** No quadro da cidade so se contratam os comuns: os de elite ficam nas tavernas. */
    public static boolean contratarNaCidade(ServerPlayer p, Race povo, WarriorType quem) {
        return elite(quem) ? avisar(p, Tavernas.texto("so_la"), ChatFormatting.RED) : contratar(p, povo, quem);
    }

    public static boolean contratar(ServerPlayer p, Race povo, WarriorType quem) {
        if (!classes(povo).contains(quem)) return false;
        if (Reputacao.nivel(p, povo).ordinal() < precisa(quem).ordinal()) return avisar(p, texto(elite(quem) ? "so_aliado" : "so_amigo", Ataque.povo(povo)), ChatFormatting.RED);
        int limite = limite(p.server), preco = preco(quem);
        if (quantos(p) >= limite) return avisar(p, texto("cheio", limite), ChatFormatting.RED);
        if (!p.getAbilities().instabuild) {
            if (dobroes(p) < preco) return avisar(p, texto("caro", preco), ChatFormatting.RED);
            p.getInventory().clearOrCountMatchingItems(i -> i.is(Moedas.DOBRAO.get()), preco, p.inventoryMenu.getCraftSlots());
            p.inventoryMenu.broadcastChanges();
        }
        CompoundTag c = new CompoundTag();
        c.putUUID(ID, UUID.randomUUID());
        c.putString(QUEM, quem.id);
        c.putInt(RESTA, ContratadosConfig.MINUTOS.get() * 60);
        c.putFloat(VIDA, 1.0F);
        lista(p).add(c);
        p.level().playSound(null, p.blockPosition(), Sons.MOEDAS.get(), SoundSource.PLAYERS, 0.8F, 0.9F);
        p.level().playSound(null, p.blockPosition(), Sons.TROMPA_INVASAO.get(), SoundSource.PLAYERS, 0.8F, 1.35F);
        chegar(p, c);
        avisar(p, texto("contratou", nome(c, quem, p), ModEntities.WARRIORS.get(quem).get().getDescription(), ContratadosConfig.MINUTOS.get()), ChatFormatting.GREEN);
        return true;
    }

    static MutableComponent texto(String chave, Object... partes) {
        return Reputacao.texto("contratado." + chave, partes);
    }

    private static boolean avisar(ServerPlayer p, MutableComponent oque, ChatFormatting cor) {
        p.displayClientMessage(oque.withStyle(cor), true);
        return false;
    }

    // ------------------------------------------------------------------ andamento
    @SubscribeEvent
    public static void aoTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer p && p.tickCount % 20 == 0) segundo(p, limite(p.server));
    }

    /** Uma vez por segundo de jogo do dono. Quem passa do limite espera, sem gastar o tempo dele. */
    public static void segundo(ServerPlayer p, int limite) {
        ListTag l = lista(p);
        if (l.isEmpty() || !p.isAlive() || p.isSpectator()) return;
        int andando = 0;
        for (int i = 0; i < l.size(); i++) {
            CompoundTag c = l.getCompound(i);
            WarriorType quem = quem(c);
            RaceWarrior w = ativo(c);
            if (quem == null) {
                l.remove(i--);
                continue;
            }
            if (andando >= limite) {
                if (w != null) sair(w);
                if (!c.getBoolean(PARADO)) p.displayClientMessage(texto("parado", nome(c, quem, p)).withStyle(ChatFormatting.GRAY), false);
                c.putBoolean(PARADO, true);
                continue;
            }
            andando++;
            c.remove(PARADO);
            int resta = c.getInt(RESTA) - 1;
            c.putInt(RESTA, resta);
            if (resta <= 0) {
                if (w != null) {
                    w.playSound(Sons.de(quem.race).ambiente(), 1.0F, 1.0F);
                    sair(w);
                }
                l.remove(i--);
                andando--;
                p.displayClientMessage(texto("acabou", nome(c, quem, p)).withStyle(ChatFormatting.GRAY), false);
                continue;
            }
            if (resta == AVISO) p.displayClientMessage(texto("aviso", nome(c, quem, p), AVISO / 60).withStyle(ChatFormatting.GOLD), false);
            if (w == null || w.level() != p.level()) {
                if (w != null) sair(w);
                chegar(p, c);
                continue;
            }
            c.putFloat(VIDA, w.getHealth() / w.getMaxHealth());
            if (w.hasCustomName()) c.putString(NOME, w.getCustomName().getString());      // o dono pode ter usado uma etiqueta
            boolean caiu = w.getY() < p.getY() - QUEDA && p.onGround();
            if ((caiu || w.distanceToSqr(p) > LONGE * LONGE && p.onGround()) && Companheiros.trazer(w, p)) {
                w.setTarget(null);
                w.fallDistance = 0.0F;
            }
        }
    }

    /** Aparece ao lado do dono. Sem lugar agora, tenta de novo no proximo segundo. */
    private static void chegar(ServerPlayer p, CompoundTag contrato) {
        WarriorType quem = quem(contrato);
        ServerLevel mundo = p.serverLevel();
        RaceWarrior w = quem == null ? null : ModEntities.WARRIORS.get(quem).get().create(mundo);
        if (w == null || !Companheiros.trazer(w, p)) return;
        w.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(p.blockPosition()), MobSpawnType.MOB_SUMMONED, null, null);
        w.acompanhar(p.getUUID());
        w.contratar(contrato.getUUID(ID));
        w.setPersistenceRequired();
        w.getPersistentData().putBoolean(RaceWarrior.NBT_ERGUIDO, true);          // nao deixa itens nem experiencia
        w.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
        AttributeInstance vida = w.getAttribute(Attributes.MAX_HEALTH);
        if (vida != null) vida.setBaseValue(vida(quem));
        w.setHealth(Math.max(1.0F, w.getMaxHealth() * contrato.getFloat(VIDA)));
        w.setCustomName(nome(contrato, quem, p).withStyle(elite(quem) ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        ATIVOS.put(contrato.getUUID(ID), w);
        mundo.addFreshEntity(w);
        mundo.sendParticles(ParticleTypes.CLOUD, w.getX(), w.getY(0.3D), w.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.02D);
    }

    private static void sair(RaceWarrior w) {
        ATIVOS.values().remove(w);
        if (w.level() instanceof ServerLevel mundo) mundo.sendParticles(ParticleTypes.POOF, w.getX(), w.getY(0.5D), w.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
        w.discard();
    }

    /** Chamado pelo guerreiro a cada tick: quem nao esta mais em nenhum contrato some. */
    public static void conferir(RaceWarrior w) {
        if (w.tickCount % 20 == 0 && ATIVOS.get(w.contrato()) != w) w.discard();
    }

    static void morreu(RaceWarrior w, ServerLevel mundo) {
        ATIVOS.values().remove(w);
        ServerPlayer dono = w.dono() == null ? null : mundo.getServer().getPlayerList().getPlayer(w.dono());
        if (dono == null && w.dono() != null && mundo.getPlayerByUUID(w.dono()) instanceof ServerPlayer aqui) dono = aqui;
        if (dono != null) encerrar(dono, w);
    }

    public static void encerrar(ServerPlayer dono, RaceWarrior w) {
        ATIVOS.values().remove(w);
        lista(dono).removeIf(t -> ((CompoundTag) t).getUUID(ID).equals(w.contrato()));
        dono.displayClientMessage(texto("morreu", w.getDisplayName()).withStyle(ChatFormatting.RED), false);
    }

    @SubscribeEvent
    public static void aoSair(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer p) for (RaceWarrior w : de(p)) {
            for (Tag t : lista(p)) if (((CompoundTag) t).getUUID(ID).equals(w.contrato())) ((CompoundTag) t).putFloat(VIDA, w.getHealth() / w.getMaxHealth());
            sair(w);
        }
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        ATIVOS.clear();
    }

    // ------------------------------------------------------------------ luta e cuidado
    static void atacar(ServerPlayer dono, LivingEntity alvo) {
        for (RaceWarrior w : de(dono)) if (alvo != w && alvo.isAlive() && w.level() == alvo.level() && w.getTarget() == null && w.canAttack(alvo)) w.setTarget(alvo);
    }

    /** Os golpes disputam a atencao do Campeao ou boss: a do contratado puxa mais, para dar folga ao dono. */
    static void chamarAtencao(LivingEntity chefe, LivingEntity quem) {
        if (!(chefe instanceof Mob m) || !(chefe instanceof RaceChampion || chefe instanceof BossDaArena) || m.getTarget() == quem || !m.canAttack(quem)) return;
        boolean contratado = quem instanceof RaceWarrior w && w.contrato() != null;
        if (!contratado && !(quem instanceof Player && m.getTarget() instanceof RaceWarrior c && c.contrato() != null)) return;
        if (m.getRandom().nextDouble() < ContratadosConfig.PUXA.get() * (contratado ? 1.0D : 0.45D)) m.setTarget(quem);
    }

    /** Comida cura; de mao vazia, ele diz quanto falta do contrato. Devolve se a mao fez alguma coisa. */
    public static boolean cuidar(RaceWarrior w, ServerPlayer p, InteractionHand mao) {
        ItemStack i = p.getItemInHand(mao);
        FoodProperties comida = i.getFoodProperties(w);
        if (comida != null) {
            if (w.getHealth() >= w.getMaxHealth()) {
                avisar(p, texto("inteiro", w.getDisplayName()), ChatFormatting.GRAY);
                return true;
            }
            w.heal(comida.getNutrition() * 2.0F);
            w.playSound(SoundEvents.GENERIC_EAT, 0.9F, w.getVoicePitch());
            p.serverLevel().sendParticles(ParticleTypes.HEART, w.getX(), w.getY(1.0D), w.getZ(), 5, 0.4D, 0.3D, 0.4D, 0.0D);
            if (!p.getAbilities().instabuild) {
                ItemStack resto = i.getCraftingRemainingItem();
                i.shrink(1);
                if (!resto.isEmpty()) p.getInventory().placeItemBackInInventory(resto);
            }
        } else if (!i.isEmpty() || mao != InteractionHand.MAIN_HAND) return false;
        int resta = 0;
        Player dono = w.dono() == null ? null : w.level().getPlayerByUUID(w.dono());
        if (dono != null) for (Tag t : lista(dono)) if (((CompoundTag) t).getUUID(ID).equals(w.contrato())) resta = ((CompoundTag) t).getInt(RESTA);
        avisar(p, texto("resta", w.getDisplayName(), Math.round(w.getHealth()), Math.round(w.getMaxHealth()), (resta + 59) / 60), ChatFormatting.GREEN);
        return true;
    }

    // ------------------------------------------------------------------ o que o quadro e as tavernas mostram
    /** Na cidade: os comuns para contratar e, no de elite, onde fica a taverna dele. */
    static CompoundTag escrever(ServerPlayer p, Race povo, BlockPos quadro) {
        ListTag l = new ListTag();
        for (WarriorType w : classes(povo)) {
            CompoundTag c = ficha(p, w);
            if (elite(w)) c.put("Onde", Tavernas.indicar(p, povo, quadro));
            l.add(c);
        }
        return folha(p, l);
    }

    /** Na taverna: o de elite de cada povo da casa. */
    public static CompoundTag escrever(ServerPlayer p, Taverna taverna) {
        ListTag l = new ListTag();
        for (Race povo : taverna.povos) for (WarriorType w : classes(povo)) if (elite(w)) l.add(ficha(p, w));
        return folha(p, l);
    }

    private static CompoundTag ficha(ServerPlayer p, WarriorType w) {
        CompoundTag c = new CompoundTag();
        c.putInt("Classe", w.ordinal());
        c.putInt("Preco", preco(w));
        c.putInt("Vida", (int) vida(w));
        c.putBoolean("Elite", elite(w));
        c.putBoolean("Pode", Reputacao.nivel(p, w.race).ordinal() >= precisa(w).ordinal());
        return c;
    }

    private static CompoundTag folha(ServerPlayer p, ListTag classes) {
        CompoundTag t = new CompoundTag();
        t.put("Classes", classes);
        t.putInt("Tem", quantos(p));
        t.putInt("Limite", limite(p.server));
        t.putInt("Minutos", ContratadosConfig.MINUTOS.get());
        return t;
    }

    private Contratados() {}
}
