package com.povosdomundo.assobio;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.montaria.Montaria;
import com.povosdomundo.portal.Arena;
import com.povosdomundo.vila.VilaConfig;
import com.povosdomundo.vila.Vilas;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Donkey;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Mule;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;

/**
 * As montarias de cada jogador, gravadas com o mundo, e o assobio que as chama de qualquer lugar.
 *
 * <p>Cada montaria tem uma ficha com a ultima foto dela (tudo o que o jogo gravaria: vida, sela, bagagem) e um numero, a vez.
 * Quando ela muda de lugar por aqui, a vez aumenta e ela renasce da foto. Se a copia antiga ainda estiver gravada num pedaco do
 * mundo que nao estava carregado, ela traz uma vez menor e e barrada ao entrar: nunca ha duas, nem itens em dobro.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Estabulo extends SavedData {

    private static final String ARQUIVO = PovosDoMundo.MOD_ID + "_estabulo", VEZ = "povos_vez";
    /** Ate esta distancia ela vem correndo de onde esta, sem sumir. */
    private static final double PERTO = 24.0D;
    private static final int CORRE = 200, FOTO = 5;
    private static final double RITMO = 1.7D;

    private static final class Ficha {
        final UUID id, dono;
        int vez;
        CompoundTag foto = new CompoundTag();
        ResourceKey<Level> mundo = Level.OVERWORLD;
        BlockPos pos = BlockPos.ZERO;
        String nome = "";
        float vida, vidaCheia;
        long montada;
        boolean selada, adulta, presa;
        /** Fora do mundo, esperando o dono chegar em casa ou assobiar. */
        boolean guardada;
        /** O dono a levou para fora de casa: se ele se afastar, ela volta. */
        boolean viajando;
        /** Morreu ou deixou de existir. A ficha fica, para barrar copias antigas. */
        boolean fora;

        Ficha(UUID id, UUID dono) {
            this.id = id;
            this.dono = dono;
        }

        /** O que muda a toda hora e custa pouco. */
        void olhar(AbstractHorse h) {
            mundo = h.level().dimension();
            pos = h.blockPosition();
            vida = h.getHealth();
            vidaCheia = h.getMaxHealth();
            selada = h.isSaddled();
            adulta = !h.isBaby();
            presa = h.isLeashed() || presa && h.tickCount < 20;      // ao carregar, o laco so volta no primeiro tick
            nome = Component.Serializer.toJson(h.getName());
        }

        void fotografar(AbstractHorse h) {
            olhar(h);
            CompoundTag t = h.saveWithoutId(new CompoundTag());
            presa = t.contains("Leash");
            t.remove("Passengers");
            t.remove("Leash");
            t.putString("id", EntityType.getKey(h.getType()).toString());
            foto = t;
        }

        MutableComponent comoSeChama() {
            MutableComponent c = nome.isEmpty() ? null : Component.Serializer.fromJson(nome);
            return c == null ? Component.empty() : c;
        }
    }

    private record Casa(ResourceKey<Level> mundo, BlockPos pos) {
        boolean dentro(ResourceKey<Level> outro, BlockPos onde) {
            return outro == mundo && Math.max(Math.abs(onde.getX() - pos.getX()), Math.abs(onde.getZ() - pos.getZ())) <= VilaConfig.RAIO.get();
        }
    }

    private record Vinda(AbstractHorse quem, UUID paraQuem, int ate) {}

    private final Map<UUID, Ficha> fichas = new LinkedHashMap<>();

    private static final Map<UUID, Vinda> VINDO = new HashMap<>();
    private static final Map<UUID, Integer> ASSOBIOU = new HashMap<>(), LUTOU = new HashMap<>();
    /** Ligado enquanto a propria classe tira uma montaria do mundo, para nao confundir com morte. */
    private static boolean trocando = false;

    public static Estabulo de(MinecraftServer servidor) {
        return servidor.overworld().getDataStorage().computeIfAbsent(Estabulo::ler, Estabulo::new, ARQUIVO);
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("assobio." + PovosDoMundo.MOD_ID + "." + chave, partes);
    }

    /** As montarias do mod, e o cavalo, o burro e a mula do jogo. */
    public static boolean vale(Entity e) {
        return e instanceof Montaria || e instanceof Horse || e instanceof Donkey || e instanceof Mule;
    }

    private static int vez(Entity e) {
        return e.getPersistentData().getInt(VEZ);
    }

    // ------------------------------------------------------------------ fichas
    @Nullable
    private Ficha registrar(AbstractHorse h) {
        if (!h.isTamed() || h.getOwnerUUID() == null || !h.isAlive()) return null;
        Ficha f = fichas.get(h.getUUID());
        if (f == null || !f.dono.equals(h.getOwnerUUID())) {
            Ficha nova = new Ficha(h.getUUID(), h.getOwnerUUID());
            nova.vez = vez(h);
            fichas.put(h.getUUID(), f = nova);
        }
        f.vez = vez(h);
        f.fora = f.guardada = false;
        f.fotografar(h);
        setDirty();
        return f;
    }

    private List<Ficha> doDono(UUID dono) {
        return fichas.values().stream().filter(f -> !f.fora && f.dono.equals(dono)).sorted(Comparator.comparingLong((Ficha f) -> f.montada).reversed()).toList();
    }

    /** A montaria no mundo, se o pedaco em que ela esta estiver carregado. Copia antiga que reapareceu e tirada aqui. */
    @Nullable
    private AbstractHorse achar(MinecraftServer s, Ficha f) {
        for (ServerLevel m : s.getAllLevels()) {
            if (!(m.getEntity(f.id) instanceof AbstractHorse h) || h.isRemoved()) continue;
            if (!f.guardada && vez(h) >= f.vez) return h;
            tirar(h);
        }
        return null;
    }

    private static void tirar(AbstractHorse h) {
        trocando = true;
        try {
            h.ejectPassengers();
            if (h.isLeashed()) h.dropLeash(true, true);
            h.discard();
        } finally {
            trocando = false;
        }
    }

    /** Grava ja: se o jogo cair, o que vale e esta ficha, e nao a copia que ficou no mundo. */
    private void gravar(MinecraftServer s) {
        setDirty();
        s.overworld().getDataStorage().save();
    }

    /** Tira de onde esta, carregada ou nao, e poe no lugar novo. Nulo, sem mudar nada, se nao couber. */
    @Nullable
    private AbstractHorse levar(Ficha f, @Nullable AbstractHorse viva, ServerLevel mundo, Function<AbstractHorse, Vec3> onde) {
        if (viva != null) f.fotografar(viva);
        if (!(EntityType.create(f.foto.copy(), mundo).orElse(null) instanceof AbstractHorse nova)) return null;
        nova.refreshDimensions();
        Vec3 v = onde.apply(nova);
        if (v == null) return null;
        nova.moveTo(v.x, v.y, v.z, nova.getYRot(), 0.0F);
        nova.setDeltaMovement(Vec3.ZERO);
        nova.fallDistance = 0.0F;
        nova.clearFire();
        f.vez++;
        nova.getPersistentData().putInt(VEZ, f.vez);
        f.guardada = false;
        f.fotografar(nova);
        gravar(mundo.getServer());
        if (viva != null) tirar(viva);
        if (mundo.addFreshEntity(nova)) return nova;
        f.guardada = true;      // o mundo recusou: fica na ficha ate a proxima
        gravar(mundo.getServer());
        return null;
    }

    // ------------------------------------------------------------------ casa
    /** O Marco da vila, do jogador ou dividida; sem ele, a cama. */
    @Nullable
    private static Casa casa(ServerPlayer p) {
        Vilas vilas = Vilas.de(p.server);
        Vilas.Vila v = vilas.doJogador(p);
        if (v != null && vilas.no(v.marco()) != null) return new Casa(Level.OVERWORLD, v.marco());
        return p.getRespawnPosition() == null || p.isRespawnForced() ? null : new Casa(p.getRespawnDimension(), p.getRespawnPosition());
    }

    private void recolher(ServerPlayer p, Ficha f, @Nullable AbstractHorse viva, boolean temCasa) {
        if (viva != null) {
            f.fotografar(viva);
            if (viva.level() instanceof ServerLevel m) fumaca(m, viva);
        }
        f.vez++;
        f.guardada = true;
        f.viajando = false;
        gravar(p.server);
        if (viva != null) tirar(viva);
        p.displayClientMessage(texto(temCasa ? "foi_para_casa" : "espera_assobio", f.comoSeChama()).withStyle(ChatFormatting.GRAY), true);
    }

    /** Uma vez por segundo para cada jogador: quem ficou para tras volta, e quem espera em casa aparece quando ele chega. */
    public void cuidar(ServerPlayer p, boolean completo) {
        if (p.level().dimension() == Arena.DIMENSAO) return;      // a luta e curta e ele volta para o mesmo lugar
        Casa casa = casa(p);
        double longe = AssobioConfig.LONGE.get();
        for (Ficha f : doDono(p.getUUID())) {
            AbstractHorse viva = achar(p.server, f);
            if (f.guardada) {
                if (completo && casa != null && p.level().dimension() == casa.mundo && p.blockPosition().distSqr(casa.pos) < longe * longe) {
                    AbstractHorse h = levar(f, null, p.serverLevel(), n -> lugar(p.serverLevel(), n, Vec3.atBottomCenterOf(casa.pos), 3.0D, 14.0D, null, 120));
                    if (h != null) f.viajando = false;
                }
                continue;
            }
            if (viva != null) {
                if (!viva.isAlive()) continue;
                if (completo) f.fotografar(viva);
                else f.olhar(viva);
                setDirty();
            }
            if (casa != null && casa.dentro(f.mundo, f.pos)) {
                f.viajando = false;
                continue;
            }
            if (viva != null && viva.hasPassenger(p)) {
                f.montada = p.server.overworld().getGameTime();
                f.viajando = true;
            }
            if (!f.viajando || f.presa || viva != null && viva.isVehicle()) continue;
            if (f.mundo == p.level().dimension() && f.pos.distSqr(p.blockPosition()) <= longe * longe) continue;
            recolher(p, f, viva, casa != null);
        }
    }

    // ------------------------------------------------------------------ assobiar
    /** Chama a ultima montada, ou a escolhida na lista. Devolve se ela vem. */
    public boolean assobiar(ServerPlayer p, @Nullable UUID qual) {
        if (!p.isAlive() || p.isSpectator()) return false;
        int agora = p.server.getTickCount();
        Integer antes = ASSOBIOU.get(p.getUUID()), luta = LUTOU.get(p.getUUID());
        if (antes != null && antes > agora) return recusar(p, "espera", (antes - agora + 19) / 20);
        if (p.level().dimension() == Arena.DIMENSAO) return recusar(p, "arena");
        if (p.isPassenger()) return recusar(p, "ja_montado");
        if (luta != null && agora - luta < AssobioConfig.LUTA.get() * 20) return recusar(p, "lutando");
        List<Ficha> minhas = doDono(p.getUUID());
        for (Ficha f : minhas) {
            AbstractHorse h = achar(p.server, f);
            if (h != null && h.isAlive()) f.olhar(h);
        }
        if (minhas.isEmpty()) return recusar(p, "nenhuma");
        Ficha f = minhas.stream().filter(x -> qual == null ? x.selada && x.adulta : x.id.equals(qual)).findFirst().orElse(null);
        if (f == null) return recusar(p, qual == null ? "sem_sela" : "nenhuma");
        if (!f.adulta) return recusar(p, "filhote", f.comoSeChama());
        if (!f.selada) return recusar(p, "sem_sela");
        AbstractHorse viva = achar(p.server, f);
        if (viva != null && !viva.isAlive()) return recusar(p, "nenhuma");
        if (viva != null && viva.isVehicle()) return recusar(p, "ocupada", f.comoSeChama());
        ServerLevel mundo = p.serverLevel();
        if (viva == null || viva.level() != mundo || viva.distanceToSqr(p) > PERTO * PERTO) {
            float atras = p.getYRot() + 180.0F;
            AbstractHorse nova = levar(f, viva, mundo, n -> {
                Vec3 v = lugar(mundo, n, p.position(), 10.0D, 15.0D, atras, 50);
                if (v == null) v = lugar(mundo, n, p.position(), 8.0D, 15.0D, null, 50);
                return v != null ? v : lugar(mundo, n, p.position(), 2.0D, 8.0D, null, 80);
            });
            if (nova == null) return recusar(p, "sem_lugar", f.comoSeChama());
            viva = nova;
            fumaca(mundo, viva);
        } else if (viva.isLeashed()) {
            viva.dropLeash(true, true);
        }
        f.viajando = true;      // longe de casa, volta depois; em casa isto se apaga sozinho
        setDirty();
        float giro = (float) (Mth.atan2(p.getZ() - viva.getZ(), p.getX() - viva.getX()) * Mth.RAD_TO_DEG) - 90.0F;
        viva.setYRot(giro);
        viva.setYBodyRot(giro);
        viva.setYHeadRot(giro);
        viva.setTarget(null);
        VINDO.put(viva.getUUID(), new Vinda(viva, p.getUUID(), agora + CORRE));
        ASSOBIOU.put(p.getUUID(), agora + AssobioConfig.ESPERA.get() * 20);
        mundo.playSound(null, p.getX(), p.getEyeY(), p.getZ(), Sons.ASSOBIO_MONTARIA.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
        p.displayClientMessage(texto("vem", f.comoSeChama()).withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    private static boolean recusar(ServerPlayer p, String motivo, Object... partes) {
        p.displayClientMessage(texto(motivo, partes).withStyle(ChatFormatting.RED), true);
        return false;
    }

    /** Ela corre ate o dono; se nao achar caminho a tempo, aparece ao lado. */
    private static void correr(MinecraftServer s) {
        VINDO.values().removeIf(v -> {
            AbstractHorse h = v.quem;
            ServerPlayer p = s.getPlayerList().getPlayer(v.paraQuem);
            if (p == null || h.isRemoved() || !h.isAlive() || h.isVehicle() || p.level() != h.level() || p.isPassenger()) return true;
            double d = h.distanceTo(p) - h.getBbWidth() / 2.0D;
            if (d < 2.6D) {
                h.getNavigation().stop();
                return true;
            }
            if (s.getTickCount() < v.ate) {
                h.getNavigation().moveTo(p, RITMO);
                return false;
            }
            Vec3 perto = d < 6.0D ? null : lugar(p.serverLevel(), h, p.position(), 2.0D, 6.0D, null, 80);
            h.getNavigation().stop();
            if (perto != null) h.teleportTo(perto.x, perto.y, perto.z);
            return true;
        });
    }

    /** Chao firme, seco e com espaco para o corpo inteiro, sem ninguem em cima. */
    @Nullable
    private static Vec3 lugar(ServerLevel m, Entity e, Vec3 centro, double min, double max, @Nullable Float rumo, int vezes) {
        for (int i = 0; i < vezes; i++) {
            double giro = Math.toRadians(rumo != null ? rumo + m.random.nextInt(121) - 60 : m.random.nextInt(360)), d = min + m.random.nextDouble() * (max - min);
            int x = Mth.floor(centro.x - Math.sin(giro) * d), z = Mth.floor(centro.z + Math.cos(giro) * d), y = Mth.floor(centro.y);
            if (!m.hasChunk(x >> 4, z >> 4)) continue;
            for (int k = 0; k < 12; k++) {      // na altura do centro primeiro, depois um pouco abaixo e acima
                BlockPos b = new BlockPos(x, y + (k % 2 == 0 ? -k / 2 : k / 2 + 1), z);
                BlockState chao = m.getBlockState(b.below());
                if (!chao.isFaceSturdy(m, b.below(), net.minecraft.core.Direction.UP) || chao.is(Blocks.MAGMA_BLOCK) || !m.getFluidState(b).isEmpty() || !m.getWorldBorder().isWithinBounds(b)) continue;
                Vec3 v = Vec3.atBottomCenterOf(b);
                AABB corpo = e.getBoundingBox().move(v.subtract(e.position()));      // ja com o tamanho de Alfa
                if (m.noCollision(corpo) && !m.containsAnyLiquid(corpo) && m.getEntitiesOfClass(LivingEntity.class, corpo.inflate(0.3D), o -> o != e).isEmpty()) return v;
            }
        }
        return null;
    }

    private static void fumaca(ServerLevel m, Entity e) {
        m.sendParticles(ParticleTypes.POOF, e.getX(), e.getY(0.4D), e.getZ(), 14, 0.5D, 0.5D, 0.5D, 0.02D);
    }

    // ------------------------------------------------------------------ a lista
    /** O que a tela mostra, a ultima montada primeiro. */
    public ListTag listar(ServerPlayer p) {
        ListTag l = new ListTag();
        Casa casa = casa(p);
        for (Ficha f : doDono(p.getUUID())) {
            AbstractHorse viva = achar(p.server, f);
            if (viva != null && !viva.isAlive()) continue;
            if (viva != null) f.olhar(viva);
            CompoundTag c = new CompoundTag(), corpo = new CompoundTag();
            for (String k : List.of("id", "Cor", "Variant", "Attributes", "Age")) if (f.foto.contains(k)) corpo.put(k, f.foto.get(k).copy());
            c.putUUID("Id", f.id);
            c.put("Corpo", corpo);
            c.putString("Nome", f.nome);
            c.putFloat("Vida", f.vida);
            c.putFloat("Cheia", f.vidaCheia);
            boolean aqui = f.mundo == p.level().dimension();
            int d = (int) Math.sqrt(f.pos.distSqr(p.blockPosition()));
            c.putString("Onde", !f.adulta ? "filhote" : !f.selada ? "sela" : f.guardada ? casa == null ? "guardada" : "casa" : viva != null && viva.isVehicle() ? "ocupada"
                    : aqui && d <= PERTO ? "perto" : casa != null && casa.dentro(f.mundo, f.pos) ? "casa" : aqui ? "longe" : "outro_mundo");
            c.putInt("Blocos", d);
            c.putBoolean("Pode", f.adulta && f.selada);
            l.add(c);
        }
        return l;
    }

    // ------------------------------------------------------------------ o que acontece no mundo
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void aoEntrar(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel m) || !vale(event.getEntity())) return;
        AbstractHorse h = (AbstractHorse) event.getEntity();
        Estabulo e = de(m.getServer());
        Ficha f = e.fichas.get(h.getUUID());
        if (f != null && vez(h) < f.vez) event.setCanceled(true);      // copia antiga: a de verdade ja esta em outro lugar
        else e.registrar(h);
    }

    @SubscribeEvent
    public static void aoSair(EntityLeaveLevelEvent event) {
        if (trocando || !(event.getLevel() instanceof ServerLevel m) || !vale(event.getEntity())) return;
        AbstractHorse h = (AbstractHorse) event.getEntity();
        Estabulo e = de(m.getServer());
        Ficha f = e.fichas.get(h.getUUID());
        Entity.RemovalReason como = h.getRemovalReason();
        if (f == null || f.guardada || vez(h) < f.vez || como == Entity.RemovalReason.CHANGED_DIMENSION) return;
        if (como != null && como.shouldDestroy()) f.fora = true;
        else if (h.getHealth() > 0.0F) f.fotografar(h);      // o pedaco do mundo descarregou
        e.setDirty();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrer(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel m) || !vale(event.getEntity())) return;
        Estabulo e = de(m.getServer());
        Ficha f = e.fichas.get(event.getEntity().getUUID());
        if (f == null || vez(event.getEntity()) < f.vez) return;
        f.fora = true;
        e.setDirty();
    }

    @SubscribeEvent
    public static void aoMontar(EntityMountEvent event) {
        if (!event.isMounting() || !(event.getLevel() instanceof ServerLevel m) || !(event.getEntityMounting() instanceof ServerPlayer p)
                || event.getEntityBeingMounted() == null || !vale(event.getEntityBeingMounted())) return;
        AbstractHorse h = (AbstractHorse) event.getEntityBeingMounted();
        VINDO.remove(h.getUUID());
        if (!p.getUUID().equals(h.getOwnerUUID())) return;
        Ficha f = de(m.getServer()).registrar(h);
        if (f == null) return;
        f.montada = m.getServer().overworld().getGameTime();
        f.viajando = true;
    }

    @SubscribeEvent
    public static void aoFerir(LivingDamageEvent event) {
        if (event.getAmount() <= 0.0F || event.getEntity().level().isClientSide) return;
        Entity quem = event.getSource().getEntity();
        if (quem == null || quem == event.getEntity()) return;
        if (quem instanceof ServerPlayer p) LUTOU.put(p.getUUID(), p.server.getTickCount());
        if (event.getEntity() instanceof ServerPlayer p) LUTOU.put(p.getUUID(), p.server.getTickCount());
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        MinecraftServer s = event.getServer();
        int t = s.getTickCount();
        if (t % 5 == 0 && !VINDO.isEmpty()) correr(s);
        if (t % 20 != 0) return;
        Estabulo e = de(s);
        for (ServerPlayer p : s.getPlayerList().getPlayers()) if (p.isAlive()) e.cuidar(p, t % (20 * FOTO) == 0);
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppingEvent event) {
        Estabulo e = de(event.getServer());
        for (Ficha f : e.fichas.values()) {
            AbstractHorse h = f.fora ? null : e.achar(event.getServer(), f);
            if (h != null && h.isAlive()) f.fotografar(h);
        }
        e.setDirty();
    }

    @SubscribeEvent
    public static void aoFechou(ServerStoppedEvent event) {
        VINDO.clear();
        ASSOBIOU.clear();
        LUTOU.clear();
    }

    // ------------------------------------------------------------------ gravar
    public static Estabulo ler(CompoundTag tag) {
        Estabulo e = new Estabulo();
        for (Tag x : tag.getList("Montarias", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Ficha f = new Ficha(c.getUUID("Id"), c.getUUID("Dono"));
            f.vez = c.getInt("Vez");
            f.foto = c.getCompound("Foto");
            ResourceLocation mundo = ResourceLocation.tryParse(c.getString("Mundo"));
            if (mundo != null) f.mundo = ResourceKey.create(Registries.DIMENSION, mundo);
            f.pos = NbtUtils.readBlockPos(c.getCompound("Pos"));
            f.nome = c.getString("Nome");
            f.vida = c.getFloat("Vida");
            f.vidaCheia = c.getFloat("VidaCheia");
            f.montada = c.getLong("Montada");
            f.selada = c.getBoolean("Selada");
            f.adulta = c.getBoolean("Adulta");
            f.presa = c.getBoolean("Presa");
            f.guardada = c.getBoolean("Guardada");
            f.viajando = c.getBoolean("Viajando");
            f.fora = c.getBoolean("Fora");
            e.fichas.put(f.id, f);
        }
        return e;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag l = new ListTag();
        for (Ficha f : fichas.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", f.id);
            c.putUUID("Dono", f.dono);
            c.putInt("Vez", f.vez);
            c.putBoolean("Fora", f.fora);
            if (!f.fora) {
                c.put("Foto", f.foto);
                c.putString("Mundo", f.mundo.location().toString());
                c.put("Pos", NbtUtils.writeBlockPos(f.pos));
                c.putString("Nome", f.nome);
                c.putFloat("Vida", f.vida);
                c.putFloat("VidaCheia", f.vidaCheia);
                c.putLong("Montada", f.montada);
                c.putBoolean("Selada", f.selada);
                c.putBoolean("Adulta", f.adulta);
                c.putBoolean("Presa", f.presa);
                c.putBoolean("Guardada", f.guardada);
                c.putBoolean("Viajando", f.viajando);
            }
            l.add(c);
        }
        tag.put("Montarias", l);
        return tag;
    }

    /** Para os testes: esquece a espera entre assobios e a ultima luta. */
    public static void descansar(ServerPlayer p) {
        ASSOBIOU.remove(p.getUUID());
        LUTOU.remove(p.getUUID());
    }
}
