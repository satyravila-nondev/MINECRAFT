package com.povosdomundo.contrato;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.mata.Caca;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A cacada de uma fera com nome. Pegou o cartaz: a charada diz o que fazer. Feito isso, ela aparece ali mesmo ou deixa um rastro de tres pistas ate a toca.
 * O couro dela segura boa parte do dano, menos o da fraqueza, que esta no livro.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Contratos {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    public static final RegistryObject<Item> CARTAZ = ITENS.register("cartaz_contrato", CartazItem::new);

    public static final String FERA = "povos_contrato";
    private static final String CAIXA = "PovosContratos", CONTA = "Conta", ULTIMO = "Ultimo", PASSO = "Passo", RUMO = "Rumo", AVISOU = "povos_contrato_fraco";
    private static final int PISTAS = 3, SURGE = 4;
    private static final double ENTRE_PISTAS = 34.0D;
    private static final Map<UUID, ServerBossEvent> BARRAS = new HashMap<>();

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("contrato.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
    }

    // ------------------------------------------------------------------ andamento da charada
    private static CompoundTag dados(Player p, Contrato c) {
        CompoundTag todos = Reputacao.caixa(p, CAIXA);
        if (!todos.contains(c.id)) todos.put(c.id, new CompoundTag());
        return todos.getCompound(c.id);
    }

    /** O contrato aceito, ainda por cumprir, que espera por este gatilho. */
    @Nullable
    private static Contrato espera(Player p, Contrato.Gatilho g) {
        for (Missao m : Missao.aceitas(p)) {
            Contrato c = m.contrato();
            if (c != null && c.gatilho == g && m.feito() == 0 && dados(p, c).getInt(PASSO) == 0) return c;
        }
        return null;
    }

    public static int conta(Player p, Contrato c) {
        return dados(p, c).getInt(CONTA);
    }

    public static int passo(Player p, Contrato c) {
        return dados(p, c).getInt(PASSO);
    }

    public static void esquecer(Player p, Contrato c) {
        Reputacao.caixa(p, CAIXA).remove(c.id);
    }

    /** Mais um. Se o que se repete mudou (outro bicho, outro dia), a conta recomeca. */
    public static void contar(ServerPlayer p, Contrato.Gatilho g, String repetido, BlockPos onde) {
        if (p.level().dimension() != Level.OVERWORLD) return;
        Contrato c = espera(p, g);
        if (c == null) return;
        CompoundTag d = dados(p, c);
        int n = d.getString(ULTIMO).equals(repetido) ? d.getInt(CONTA) + 1 : 1;
        d.putString(ULTIMO, repetido);
        d.putInt(CONTA, n);
        if (n >= c.vezes) {
            d.putInt(CONTA, 0);
            despertar(p, c, onde);
        } else if (n * 2 == c.vezes || n * 2 == c.vezes + 1) {
            p.displayClientMessage(texto("metade").withStyle(ChatFormatting.GRAY), true);
        }
    }

    /** A charada foi resolvida. */
    public static void despertar(ServerPlayer p, Contrato c, BlockPos onde) {
        CompoundTag d = dados(p, c);
        d.putFloat(RUMO, p.getRandom().nextFloat() * 360.0F);
        d.putInt(PASSO, c.rastro ? 1 : SURGE);
        guardar(d, onde);
        if (c.rastro) avancar(p, d);
        p.level().playSound(null, p.blockPosition(), Sons.ALFA_RUGE.get(), SoundSource.HOSTILE, 0.7F, 0.6F);
        p.displayClientMessage(texto(c.id + ".acordou").withStyle(ChatFormatting.GOLD), false);
    }

    private static void guardar(CompoundTag d, BlockPos b) {
        d.putInt("X", b.getX());
        d.putInt("Y", b.getY());
        d.putInt("Z", b.getZ());
    }

    private static BlockPos lugar(CompoundTag d) {
        return new BlockPos(d.getInt("X"), d.getInt("Y"), d.getInt("Z"));
    }

    /** Marca a proxima pista, mais ou menos no mesmo rumo. */
    private static void avancar(ServerPlayer p, CompoundTag d) {
        ServerLevel mundo = p.serverLevel();
        BlockPos melhor = null;
        for (int i = 0; i < 12; i++) {
            float rumo = d.getFloat(RUMO) + (p.getRandom().nextFloat() - 0.5F) * (50.0F + i * 25.0F);
            BlockPos b = BlockPos.containing(p.position().add(Vec3.directionFromRotation(0.0F, rumo).scale(ENTRE_PISTAS)));
            if (!mundo.isLoaded(b)) continue;
            b = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, b);
            boolean seco = mundo.getFluidState(b.below()).isEmpty();
            if (melhor == null || seco) {
                melhor = b;
                if (seco) d.putFloat(RUMO, rumo);
            }
            if (seco && Math.abs(b.getY() - p.getY()) < 14.0D) break;
        }
        guardar(d, melhor == null ? p.blockPosition() : melhor);
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p) || p.tickCount % 10 != 0 || !p.isAlive() || p.isSpectator()) return;
        for (Missao m : Missao.aceitas(p)) {
            Contrato c = m.contrato();
            if (c != null && m.feito() == 0) seguir(p, c);
        }
    }

    /** O rastro anda com o jogador: pegadas a frente dele, e uma pista em cada parada. */
    public static void seguir(ServerPlayer p, Contrato c) {
        CompoundTag d = dados(p, c);
        int passo = d.getInt(PASSO);
        ServerLevel mundo = p.serverLevel();
        if (mundo.dimension() != Level.OVERWORLD) return;
        if (passo == 0) {
            if (c.gatilho == Contrato.Gatilho.CAVERNA && d.getInt(CONTA) > 0 && mundo.canSeeSky(p.blockPosition())) {
                d.putInt(CONTA, 0);
                p.displayClientMessage(texto("ceu").withStyle(ChatFormatting.GRAY), true);
            }
            return;
        }
        BlockPos alvo = lugar(d);
        if (passo == SURGE) {
            if (surgir(p, c, c.rastro ? alvo : alvo.distSqr(p.blockPosition()) < 1600.0D ? alvo : p.blockPosition()) != null) d.putInt(PASSO, SURGE + 1);
            return;
        }
        if (passo > SURGE) return;
        double dx = alvo.getX() + 0.5D - p.getX(), dz = alvo.getZ() + 0.5D - p.getZ(), longe = Math.sqrt(dx * dx + dz * dz);
        if (longe < 7.0D) {
            p.displayClientMessage(texto("pista." + passo).withStyle(ChatFormatting.GOLD), false);
            mundo.playSound(null, alvo, Sons.ALFA_RUGE.get(), SoundSource.HOSTILE, 0.3F + passo * 0.35F, 0.55F + passo * 0.1F);
            mundo.sendParticles(ParticleTypes.SMOKE, alvo.getX() + 0.5D, alvo.getY() + 0.3D, alvo.getZ() + 0.5D, 20, 0.6D, 0.2D, 0.6D, 0.01D);
            avancar(p, d);
            d.putInt(PASSO, passo + 1);
            return;
        }
        float rumo = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90.0F;
        for (int i = 0; i < 5; i++) {
            double r = 2.5D + i * 1.5D + (p.tickCount / 10 % 3) * 0.5D, lado = i % 2 == 0 ? 0.3D : -0.3D;
            if (r > longe) break;
            Caca.pegada(mundo, p.getX() + dx / longe * r - dz / longe * lado, p.getBlockY(), p.getZ() + dz / longe * r + dx / longe * lado, rumo);
        }
    }

    /** O que o cartaz responde. */
    public static Component situacao(ServerPlayer p, Contrato c) {
        boolean aceito = Missao.aceitas(p).stream().anyMatch(m -> m.contrato() == c), morta = Missao.aceitas(p).stream().anyMatch(m -> m.contrato() == c && m.feito() > 0);
        if (morta) return texto("situacao.morta", c.nome()).withStyle(ChatFormatting.GREEN);
        if (!aceito) return texto("situacao.nada").withStyle(ChatFormatting.GRAY);
        int passo = passo(p, c);
        if (passo == 0) return c.charada().copy().withStyle(ChatFormatting.GOLD);
        if (passo > SURGE) {
            if (vivas(p.serverLevel(), c).isEmpty()) {      // sumiu, ou outro a matou: a charada vale de novo
                esquecer(p, c);
                return texto("situacao.sumiu", c.nome()).withStyle(ChatFormatting.GRAY);
            }
            return texto("situacao.solta", c.nome()).withStyle(ChatFormatting.RED);
        }
        BlockPos b = lugar(dados(p, c));
        double dx = b.getX() - p.getX(), dz = b.getZ() - p.getZ();
        String[] pontos = {"sul", "sudoeste", "oeste", "noroeste", "norte", "nordeste", "leste", "sudeste"};
        int qual = Math.floorMod(Math.round((float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0D) / 45.0F), 8);
        return texto("situacao.rastro", texto("rumo." + pontos[qual]), (int) Math.sqrt(dx * dx + dz * dz)).withStyle(ChatFormatting.GOLD);
    }

    // ------------------------------------------------------------------ a fera
    private static List<? extends Mob> vivas(ServerLevel mundo, Contrato c) {
        return mundo.getEntities(c.tipo(), e -> e.isAlive() && e.getPersistentData().getString(FERA).equals(c.id));
    }

    @Nullable
    public static Mob surgir(ServerPlayer p, Contrato c, BlockPos perto) {
        ServerLevel mundo = p.serverLevel();
        Mob m = c.tipo().create(mundo);
        if (m == null) return null;
        float k = (float) c.tamanho, l = m.getType().getDimensions().width * k, a = m.getType().getDimensions().height * k;
        for (int i = 0; i < 60; i++) {
            double x = perto.getX() + 0.5D + (i == 0 ? 0 : mundo.random.nextInt(2 * Math.min(14, 2 + i / 3) + 1) - Math.min(14, 2 + i / 3)), z = perto.getZ() + 0.5D + (i == 0 ? 0 : mundo.random.nextInt(2 * Math.min(14, 2 + i / 3) + 1) - Math.min(14, 2 + i / 3));
            for (int y = perto.getY() + 3; y >= perto.getY() - 4; y--) {
                BlockPos b = BlockPos.containing(x, y, z);
                boolean agua = !mundo.getFluidState(b).isEmpty();
                if (!agua && mundo.getBlockState(b.below()).getCollisionShape(mundo, b.below()).isEmpty()) continue;
                AABB corpo = new AABB(x - l / 2.0D, y + 0.05D, z - l / 2.0D, x + l / 2.0D, y + a, z + l / 2.0D);
                if (!mundo.noCollision(m, corpo) || p.distanceToSqr(x, y, z) < 9.0D) continue;
                float giro = (float) Math.toDegrees(Math.atan2(p.getZ() - z, p.getX() - x)) - 90.0F;
                m.moveTo(x, y, z, giro, 0.0F);
                m.setYBodyRot(giro);
                m.setYHeadRot(giro);
                m.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(b), MobSpawnType.EVENT, null, null);
                Alfas.tornar(m, k);
                m.setCustomName(c.nome().copy().withStyle(ChatFormatting.RED));
                m.getPersistentData().putString(FERA, c.id);
                m.setPersistenceRequired();
                mundo.addFreshEntity(m);
                m.setTarget(p);
                mundo.playSound(null, b, Sons.ALFA_RUGE.get(), SoundSource.HOSTILE, 2.5F, 0.7F);
                mundo.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.4D, z, 30, l * 0.5D, 0.3D, l * 0.5D, 0.02D);
                p.displayClientMessage(texto("apareceu", c.nome()).withStyle(ChatFormatting.RED), false);
                return m;
            }
        }
        return null;
    }

    @Nullable
    private static Contrato fera(LivingEntity e) {
        return e instanceof Mob && e.getPersistentData().contains(FERA) ? Contrato.de(e.getPersistentData().getString(FERA)) : null;
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        Contrato c = fera(event.getEntity());
        if (c == null) return;
        boolean fraco = c.fraco(event.getEntity(), event.getSource());
        event.setAmount((float) (event.getAmount() * (fraco ? ContratoConfig.FRAQUEZA : ContratoConfig.COURACA).get()));
        CompoundTag d = event.getEntity().getPersistentData();
        if (event.getSource().getEntity() instanceof ServerPlayer p && d.getInt(AVISOU) < 1 + (fraco ? 1 : 0)) {
            d.putInt(AVISOU, fraco ? 2 : 1);
            p.displayClientMessage(texto(fraco ? "fraco" : "duro", c.nome()).withStyle(fraco ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        }
    }

    /** A barra de vida, para quem esta por perto. */
    @SubscribeEvent
    public static void aoViver(LivingEvent.LivingTickEvent event) {
        if (event.getEntity().tickCount % 10 != 0 || !(event.getEntity().level() instanceof ServerLevel mundo)) return;
        Contrato c = fera(event.getEntity());
        if (c == null) return;
        LivingEntity m = event.getEntity();
        ServerBossEvent barra = BARRAS.computeIfAbsent(m.getUUID(), u -> new ServerBossEvent(c.nome(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10));
        barra.setProgress(Mth.clamp(m.getHealth() / m.getMaxHealth(), 0.0F, 1.0F));
        for (ServerPlayer p : mundo.players()) {
            if (p.distanceToSqr(m) < 1600.0D) barra.addPlayer(p);
            else barra.removePlayer(p);
        }
    }

    @SubscribeEvent
    public static void aoTickServidor(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BARRAS.isEmpty() || event.getServer().getTickCount() % 20 != 0) return;
        for (Iterator<Map.Entry<UUID, ServerBossEvent>> i = BARRAS.entrySet().iterator(); i.hasNext(); ) {
            var b = i.next();
            boolean viva = false;
            for (ServerLevel w : event.getServer().getAllLevels()) viva |= w.getEntity(b.getKey()) instanceof LivingEntity e && e.isAlive();
            if (viva) continue;
            b.getValue().removeAllPlayers();
            i.remove();
        }
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        BARRAS.clear();
    }

    /** Carta garantida da especie, em nivel raro. */
    @SubscribeEvent
    public static void aoCair(LivingDropsEvent event) {
        Contrato c = fera(event.getEntity());
        if (c == null || !event.isRecentlyHit()) return;
        LivingEntity m = event.getEntity();
        event.getDrops().add(new ItemEntity(m.level(), m.getX(), m.getY() + 0.5D, m.getZ(), new ItemStack(Cartas.item(c.carta, NivelCarta.RARA))));
    }

    // ------------------------------------------------------------------ os gatilhos
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void aoMorrer(LivingDeathEvent event) {
        LivingEntity morto = event.getEntity();
        if (!(morto.level() instanceof ServerLevel mundo)) return;
        Contrato c = fera(morto);
        if (c != null) {      // quem estava junto e tem o mesmo cartaz tambem cumpriu
            for (ServerPlayer p : mundo.players()) {
                if (p != event.getSource().getEntity() && p.distanceToSqr(morto) < 2304.0D) Missao.entregouVivo(p, morto);
            }
            return;
        }
        if (!(event.getSource().getEntity() instanceof ServerPlayer p)) return;
        if (morto instanceof Animal) contar(p, Contrato.Gatilho.REBANHO, String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(morto.getType())), p.blockPosition());
        if (morto instanceof Enemy && p.getY() < mundo.getSeaLevel() && !mundo.canSeeSky(p.blockPosition())) contar(p, Contrato.Gatilho.CAVERNA, "", p.blockPosition());
    }

    @SubscribeEvent
    public static void aoPescar(ItemFishedEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && p.level().isNight()) contar(p, Contrato.Gatilho.PESCA, noite(p), event.getHookEntity().blockPosition());
    }

    @SubscribeEvent
    public static void aoQuebrar(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer p)) return;
        if (event.getState().getBlock() instanceof CropBlock planta && planta.isMaxAge(event.getState())) contar(p, Contrato.Gatilho.COLHEITA, "", p.blockPosition());
        else if (event.getState().is(BlockTags.LOGS) && p.level().isNight()) contar(p, Contrato.Gatilho.LENHA, noite(p), p.blockPosition());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoTocarSino(PlayerInteractEvent.RightClickBlock event) {
        long hora = event.getLevel().getDayTime() % 24000L;
        if (event.getEntity() instanceof ServerPlayer p && hora >= 17000L && hora <= 19000L && event.getLevel().getBlockState(event.getPos()).getBlock() instanceof BellBlock) contar(p, Contrato.Gatilho.SINO, "", event.getPos());
    }

    private static String noite(Player p) {
        return "noite" + p.level().getDayTime() / 24000L;
    }

    // ------------------------------------------------------------------ pegar e entregar
    public static void pegou(ServerPlayer p, Contrato c) {
        esquecer(p, c);
        p.getInventory().placeItemBackInInventory(CartazItem.de(c));
    }

    public static void entregou(ServerPlayer p, Contrato c) {
        esquecer(p, c);
        for (ItemStack i : p.getInventory().items) if (CartazItem.contrato(i) == c) i.setCount(0);
        Advancement a = p.server.getAdvancements().getAdvancement(new ResourceLocation(PovosDoMundo.MOD_ID, "contrato"));
        if (a != null) p.getAdvancements().award(a, "cumpriu");
    }

    // ------------------------------------------------------------------ comando de teste
    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("povos").requires(c -> c.hasPermission(2)).then(Commands.literal("contrato")
                .then(Commands.argument("fera", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Contrato.values()).map(x -> x.id), b)).executes(c -> {
                    Contrato qual = Contrato.de(StringArgumentType.getString(c, "fera"));
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    BlockPos b = BlockPos.containing(p.position().add(Vec3.directionFromRotation(0.0F, p.getYRot()).scale(10.0D)));
                    return qual != null && surgir(p, qual, b) != null ? 1 : 0;
                }))));
    }

    private Contratos() {}
}
