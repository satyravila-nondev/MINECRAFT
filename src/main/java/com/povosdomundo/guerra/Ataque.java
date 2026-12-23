package com.povosdomundo.guerra;

import com.povosdomundo.Sons;
import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * Um ataque em andamento: invasao (ondas contra uma cidade, com capitao na ultima e reforco dos aliados) ou horda (um bando de mortos-vivos atras de um jogador).
 * Nada e destruido, e nada disto e gravado: se o mundo fechar no meio, os atacantes que sobrarem somem.
 */
public final class Ataque {

    private static final int DESCANSO = 100, ONDA_MAXIMA = 1800, DURACAO_MAXIMA = 12000, ABANDONO = 600;
    private static final double RAIO = 72.0D;
    private static final int PERTO = 18, LONGE = 36;

    public final ServerLevel mundo;
    /** A cidade atacada, ou nulo na horda. */
    @Nullable
    public final Lugar cidade;
    public final Race atacante;
    public final int ondas;
    private final BlockPos centro;
    private final ServerBossEvent barra;
    private final List<RaceWarrior> vivos = new ArrayList<>();
    private final List<RaceWarrior> reforcos = new ArrayList<>();
    private final Set<UUID> ajudaram = new HashSet<>();
    private int onda, tamanho, espera = DESCANSO, idade, naOnda, sozinho;
    private boolean fim;

    Ataque(ServerLevel mundo, @Nullable Lugar cidade, Race atacante, BlockPos centro, int ondas) {
        this.mundo = mundo;
        this.cidade = cidade;
        this.atacante = atacante;
        this.centro = centro;
        this.ondas = ondas;
        this.barra = new ServerBossEvent(titulo(), cidade == null ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        barra.setProgress(0.0F);
        for (ServerPlayer p : jogadores()) {
            barra.addPlayer(p);
            p.displayClientMessage(cidade == null ? texto("horda.comeca") : texto("invasao.comeca", povo(atacante), Lugar.titulo(cidade.tipo(), cidade.nome())), false);
        }
        tocar(cidade == null ? Sons.HORDA.get() : Sons.TROMPA_INVASAO.get(), 8.0F, 1.0F);
    }

    // ------------------------------------------------------------------ textos
    static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("guerra." + PovosDoMundo.MOD_ID + "." + chave, partes).withStyle(ChatFormatting.GOLD);
    }

    public static Component povo(Race r) {
        return Component.translatable("guia." + PovosDoMundo.MOD_ID + ".capitulo." + r.name().toLowerCase(Locale.ROOT));
    }

    private Component titulo() {
        return cidade == null ? Component.translatable("guerra.povosdomundo.horda.barra")
                : Component.translatable("guerra.povosdomundo.invasao.barra", povo(atacante), Math.max(1, onda), ondas);
    }

    // ------------------------------------------------------------------ andamento
    public boolean acabou() {
        return fim;
    }

    public int onda() {
        return onda;
    }

    public List<RaceWarrior> atacantes() {
        return vivos;
    }

    public List<RaceWarrior> reforcos() {
        return reforcos;
    }

    public boolean perto(BlockPos pos) {
        return pos.distSqr(centro) < RAIO * RAIO * 2.0D;
    }

    /** Quem fere um atacante ajudou na defesa. */
    void ajudou(ServerPlayer p) {
        ajudaram.add(p.getUUID());
    }

    private List<ServerPlayer> jogadores() {
        return mundo.getPlayers(p -> !p.isSpectator() && p.isAlive() && p.blockPosition().distSqr(centro) < RAIO * RAIO);
    }

    void tick() {
        if (fim || ++idade % 10 != 0) return;
        List<ServerPlayer> aqui = jogadores();
        for (ServerPlayer p : List.copyOf(barra.getPlayers())) if (!aqui.contains(p)) barra.removePlayer(p);
        aqui.forEach(barra::addPlayer);
        sozinho = aqui.isEmpty() ? sozinho + 10 : 0;
        if (sozinho > ABANDONO || idade > DURACAO_MAXIMA) {
            encerrar();
            return;
        }
        vivos.removeIf(w -> !w.isAlive() || w.isRemoved());
        reforcos.removeIf(w -> !w.isAlive() || w.isRemoved());
        naOnda += 10;
        if (onda > 0) barra.setProgress(tamanho == 0 ? 0.0F : Math.min(1.0F, vivos.size() / (float) tamanho));
        if (onda > 0 && cidade != null && idade % 100 == 0 && moradores().isEmpty()) {
            aqui.forEach(p -> p.displayClientMessage(texto("invasao.derrota", povo(atacante)), false));
            encerrar();
            return;
        }
        if (vivos.isEmpty() || naOnda > ONDA_MAXIMA && onda < ondas) {
            if (onda >= ondas) {
                vencer(aqui);
                return;
            }
            if ((espera -= 10) <= 0) proximaOnda(aqui);
        } else if (vivos.size() <= 2 && naOnda > 400) {
            vivos.forEach(w -> w.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, false, false)));      // para ninguem ficar procurando o ultimo
        }
        if (idade % 20 == 0) {
            for (RaceWarrior w : vivos) if (w.getTarget() == null || !w.getTarget().isAlive()) w.setTarget(alvoPara(w, aqui));
            for (RaceWarrior w : reforcos) if (w.getTarget() == null || !w.getTarget().isAlive()) w.setTarget(maisPerto(w, vivos));
        }
    }

    /** Comeca a onda seguinte. */
    void proximaOnda(List<ServerPlayer> aqui) {
        onda++;
        naOnda = 0;
        espera = DESCANSO;
        BlockPos alvo = aqui.isEmpty() ? centro : aqui.get(mundo.random.nextInt(aqui.size())).blockPosition();
        int quantos = cidade == null ? 5 + Math.min(3, Guerras.campeoesVencidos(aqui)) + 2 * Math.max(0, aqui.size() - 1)
                : 2 + onda + 2 * Math.max(0, aqui.size() - 1);
        List<RaceWarrior> novos = trazer(atacante, Math.min(14, quantos), alvo, true);
        if (cidade != null && onda == ondas && !novos.isEmpty()) promover(novos.get(0));
        vivos.addAll(novos);
        tamanho = vivos.size();
        barra.setName(titulo());
        if (onda == ondas && novos.isEmpty() && vivos.isEmpty()) {       // nao ha por onde chegar aqui
            encerrar();
            return;
        }
        if (cidade != null) {
            aqui.forEach(p -> p.displayClientMessage(texto(onda == ondas ? "invasao.capitao" : "invasao.onda", onda, ondas), true));
            if (onda > 1) tocar(Sons.TROMPA_INVASAO.get(), 8.0F, 1.1F);
            if (onda == 2) pedirReforco(aqui, alvo);
            for (RaceWarrior guarda : guardas()) if (guarda.getTarget() == null) guarda.setTarget(maisPerto(guarda, vivos));
        }
        for (RaceWarrior w : novos) w.setTarget(alvoPara(w, aqui));
    }

    private void pedirReforco(List<ServerPlayer> aqui, BlockPos alvo) {
        List<Race> amigos = Aliancas.amigosDe(povoDaCidade());
        amigos.removeIf(r -> r == atacante || Aliancas.amigos(r, atacante));      // quem e amigo dos dois fica de fora
        if (amigos.isEmpty()) return;
        Race amigo = amigos.get(mundo.random.nextInt(amigos.size()));
        List<RaceWarrior> vieram = trazer(amigo, 3, alvo, false);
        if (vieram.isEmpty()) return;
        vieram.forEach(w -> w.entrarNaPatrulha(null));                  // vao embora sozinhos quando todos se afastam
        reforcos.addAll(vieram);
        aqui.forEach(p -> p.displayClientMessage(texto("invasao.reforco", povo(amigo)), false));
    }

    private Race povoDaCidade() {
        return Race.valueOf(cidade.tipo().name());
    }

    private void vencer(List<ServerPlayer> aqui) {
        for (ServerPlayer p : aqui) {
            if (cidade == null) {
                p.displayClientMessage(texto("horda.venceu"), false);
                p.giveExperiencePoints(60);
            } else if (ajudaram.contains(p.getUUID())) {
                Race povo = povoDaCidade();
                p.displayClientMessage(texto("invasao.venceu", povo(povo)), false);
                p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, 6 + 2 * povo.ordinal()));
                p.getInventory().placeItemBackInInventory(new ItemStack(ModItems.MATERIAIS.get(povo).get(), 4 + mundo.random.nextInt(3)));
                p.giveExperiencePoints(120);
                com.povosdomundo.reputacao.Reputacao.mudar(p, povo, com.povosdomundo.reputacao.ReputacaoConfig.DEFESA.get(), true);
            } else {
                p.displayClientMessage(texto("invasao.venceu_sem_voce"), false);
            }
        }
        tocar(SoundEvents.PLAYER_LEVELUP, 1.5F, 0.8F);
        encerrar();
    }

    /** Termina sem premio: quem sobrou vai embora. */
    void encerrar() {
        fim = true;
        barra.removeAllPlayers();
        for (RaceWarrior w : vivos) {
            if (!w.isAlive()) continue;
            mundo.sendParticles(ParticleTypes.POOF, w.getX(), w.getY(0.5D), w.getZ(), 12, 0.3D, 0.6D, 0.3D, 0.02D);
            w.discard();
        }
        vivos.clear();
    }

    private void tocar(SoundEvent som, float volume, float tom) {
        mundo.playSound(null, centro, som, SoundSource.HOSTILE, volume, tom);
    }

    // ------------------------------------------------------------------ quem luta
    private AABB zona() {
        return cidade == null ? new AABB(centro).inflate(48.0D) : AABB.of(cidade.area()).inflate(24.0D, 16.0D, 24.0D);
    }

    private List<RaceVillager> moradores() {
        Race povo = povoDaCidade();
        return mundo.getEntitiesOfClass(RaceVillager.class, zona(), v -> v.isAlive() && v.race() == povo);
    }

    private List<RaceWarrior> guardas() {
        Race povo = povoDaCidade();
        return mundo.getEntitiesOfClass(RaceWarrior.class, zona(), w -> w.isAlive() && w.povo() == povo && !w.invasor());
    }

    /** O mais perto entre jogadores, guardas, reforcos e moradores. */
    @Nullable
    private LivingEntity alvoPara(RaceWarrior quem, List<ServerPlayer> aqui) {
        List<LivingEntity> todos = new ArrayList<>(reforcos);
        aqui.stream().filter(p -> !p.isCreative()).forEach(todos::add);
        if (cidade != null) {
            todos.addAll(guardas());
            todos.addAll(moradores());
        }
        return maisPerto(quem, todos);
    }

    @Nullable
    private static <T extends LivingEntity> T maisPerto(RaceWarrior quem, List<T> alvos) {
        return alvos.stream().filter(a -> a.isAlive() && quem.canAttack(a)).min(Comparator.comparingDouble(quem::distanceToSqr)).orElse(null);
    }

    /** Traz guerreiros ate perto do alvo, em lugares de onde se chega andando ate ele. */
    private List<RaceWarrior> trazer(Race povo, int quantos, BlockPos alvo, boolean invasores) {
        List<WarriorType> classes = new ArrayList<>();
        for (WarriorType w : WarriorType.values()) if (w.race == povo) classes.add(w);
        List<RaceWarrior> grupo = new ArrayList<>();
        BlockPos porta = null;
        for (int i = 0; i < quantos * 3 && grupo.size() < quantos; i++) {
            WarriorType classe = classes.get(povo == Race.MORTO && i % 2 == 0 ? classes.indexOf(WarriorType.MORTO_CARNICAL) : mundo.random.nextInt(classes.size()));
            RaceWarrior w = ModEntities.WARRIORS.get(classe).get().create(mundo);
            if (w == null) break;
            AttributeInstance visao = w.getAttribute(Attributes.FOLLOW_RANGE);
            if (visao != null) visao.setBaseValue(56.0D);
            if (porta == null && (porta = entrada(w, alvo)) == null) return grupo;
            BlockPos pos = chao(porta.offset(mundo.random.nextInt(7) - 3, 0, mundo.random.nextInt(7) - 3));
            if (Math.abs(pos.getY() - porta.getY()) > 3 || !cabe(w, pos)) {
                if (!grupo.isEmpty() || i < quantos) continue;
                pos = porta;
            }
            w.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, mundo.random.nextFloat() * 360.0F, 0.0F);
            w.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(pos), MobSpawnType.EVENT, null, null);
            if (invasores) w.invadir();
            mundo.addFreshEntity(w);
            mundo.sendParticles(povo.hostil() ? ParticleTypes.SOUL : ParticleTypes.CLOUD, w.getX(), w.getY(0.3D), w.getZ(), 14, 0.4D, 0.4D, 0.4D, 0.02D);
            grupo.add(w);
        }
        return grupo;
    }

    /** Um ponto da superficie a alguns passos do alvo, com caminho aberto ate ele. */
    @Nullable
    private BlockPos entrada(RaceWarrior quem, BlockPos alvo) {
        RandomSource random = mundo.random;
        for (int i = 0, caminhos = 0; i < 64 && caminhos < 14; i++) {
            double giro = random.nextDouble() * Math.PI * 2.0D, longe = PERTO + random.nextDouble() * (LONGE - PERTO);
            BlockPos pos = alvo.offset((int) (Math.cos(giro) * longe), 0, (int) (Math.sin(giro) * longe));
            if (!mundo.isPositionEntityTicking(pos)) continue;
            pos = chao(pos);
            if (Math.abs(pos.getY() - alvo.getY()) > 10 || !cabe(quem, pos)) continue;
            caminhos++;
            quem.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            quem.setOnGround(true);                                     // sem isto o jogo acha que ele esta caindo e nem procura caminho
            Path caminho = quem.getNavigation().createPath(alvo, 2);
            if (caminho != null && caminho.canReach()) return pos;
        }
        return null;
    }

    private BlockPos chao(BlockPos pos) {
        return mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
    }

    private boolean cabe(RaceWarrior w, BlockPos pos) {
        return mundo.getBlockState(pos.below()).isSolid() && mundo.getFluidState(pos).isEmpty()
                && mundo.noCollision(w.getType().getAABB(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D));
    }

    private void promover(RaceWarrior w) {
        w.setCustomName(Component.translatable("guerra.povosdomundo.capitao", w.getType().getDescription()).withStyle(ChatFormatting.GOLD));
        w.setCustomNameVisible(true);
        multiplicar(w, Attributes.MAX_HEALTH, 2.5D);
        multiplicar(w, Attributes.ATTACK_DAMAGE, 1.3D);
        w.setHealth(w.getMaxHealth());
        w.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
    }

    private static void multiplicar(RaceWarrior w, net.minecraft.world.entity.ai.attributes.Attribute qual, double vezes) {
        AttributeInstance a = w.getAttribute(qual);
        if (a != null) a.setBaseValue(a.getBaseValue() * vezes);
    }
}
