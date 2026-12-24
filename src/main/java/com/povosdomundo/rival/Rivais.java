package com.povosdomundo.rival;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;

/**
 * Um rival por jogador. Nasce quando um guerreiro dos povos mata o jogador: ganha nome e patente, vai embora e volta mais forte.
 * Ferido, tenta fugir; se consegue, volta com a cicatriz e nao cai no mesmo truque. A memoria dele fica gravada no jogador, nao no mundo.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Rivais {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    public static final RegistryObject<Item> INSIGNIA = ITENS.register("insignia_rival", InsigniaItem::new);

    public static final int PATENTES = 5, NOMES = 8;
    private static final String CAIXA = "PovosRival";
    /** No guerreiro: de quem ele e rival (ou escolta), quanto falta da fuga e o ultimo tipo de golpe. */
    private static final String DE_QUEM = "povos_rival_de", ESCOLTA = "povos_rival_escolta", FUGA = "povos_rival_fuga", FUGIU = "povos_rival_fugiu", GOLPE = "povos_rival_golpe", SAINDO = "povos_rival_saindo", CONHECE = "povos_rival_conhece";

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("rival.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
    }

    // ------------------------------------------------------------------ a memoria
    /** O registro do rival deste jogador; vazio se nao ha nenhum. */
    public static CompoundTag memoria(Player p) {
        return Reputacao.caixa(p, CAIXA);
    }

    public static boolean tem(Player p) {
        return memoria(p).contains("Guerreiro");
    }

    public static WarriorType guerreiro(CompoundTag r) {
        return WarriorType.valueOf(r.getString("Guerreiro"));
    }

    /** "Capitao Grask, o Queimado": patente, nome e a cicatriz mais recente (ou o feito). */
    public static MutableComponent nome(CompoundTag r) {
        String apelido = r.getString("Apelido");
        return texto("nome", texto("patente." + r.getInt("Patente")), texto("nome." + guerreiro(r).race.name().toLowerCase(Locale.ROOT) + "." + r.getInt("Nome")), texto("apelido." + (apelido.isEmpty() ? "matador" : apelido)));
    }

    public static CompoundTag criar(ServerPlayer p, WarriorType tipo, int patente) {
        CompoundTag r = memoria(p);
        for (String k : java.util.List.copyOf(r.getAllKeys())) r.remove(k);
        r.putString("Guerreiro", tipo.name());
        r.putInt("Nome", p.getRandom().nextInt(NOMES));
        r.putInt("Patente", patente);
        return r;
    }

    public static void esquecer(Player p) {
        CompoundTag r = memoria(p);
        for (String k : java.util.List.copyOf(r.getAllKeys())) r.remove(k);
    }

    private static void marcarVolta(ServerPlayer p, CompoundTag r, double parte) {
        r.remove("Campo");
        r.putLong("Volta", p.server.overworld().getGameTime() + (long) (RivalConfig.VOLTA_MINUTOS.get() * 1200L * parte));
    }

    // ------------------------------------------------------------------ quem e ele
    public static boolean rival(LivingEntity e) {
        return e instanceof RaceWarrior && e.getPersistentData().hasUUID(DE_QUEM);
    }

    private static boolean chefe(LivingEntity e) {
        return rival(e) && !e.getPersistentData().getBoolean(ESCOLTA);
    }

    public static boolean fugindo(LivingEntity e) {
        return e.getPersistentData().getInt(FUGA) > 0;
    }

    /** Ele ou a escolta dele, atras deste jogador: nem tregua nem quadro o seguram. */
    public static boolean atrasDe(LivingEntity e, Player p) {
        return rival(e) && e.getPersistentData().getUUID(DE_QUEM).equals(p.getUUID());
    }

    @Nullable
    private static ServerPlayer alvo(RaceWarrior w) {
        UUID quem = w.getPersistentData().getUUID(DE_QUEM);
        if (w.getLastHurtByMob() instanceof ServerPlayer p && p.getUUID().equals(quem)) return p;
        return w.getServer() == null ? null : w.getServer().getPlayerList().getPlayer(quem);
    }

    /** Veste o guerreiro com a patente e as marcas do registro. */
    private static void vestir(RaceWarrior w, ServerPlayer p, CompoundTag r) {
        int patente = r.getInt("Patente");
        w.getPersistentData().putUUID(DE_QUEM, p.getUUID());
        w.marcas(r.getInt("Cicatrizes"));
        Alfas.crescer(w, 1.0D + patente * 0.07D);
        base(w.getAttribute(Attributes.MAX_HEALTH), 1.3D + patente * RivalConfig.VIDA.get());
        base(w.getAttribute(Attributes.ATTACK_DAMAGE), 1.0D + patente * RivalConfig.DANO.get());
        w.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(48.0D);
        w.setHealth(w.getMaxHealth());
        w.setCustomName(nome(r).withStyle(patente >= 4 ? ChatFormatting.DARK_RED : ChatFormatting.RED));
        w.setCustomNameVisible(true);
        w.setPersistenceRequired();
    }

    private static void base(@Nullable AttributeInstance a, double vezes) {
        if (a != null) a.setBaseValue(a.getBaseValue() * vezes);
    }

    private static void falar(ServerPlayer p, CompoundTag r, String chave, Object... partes) {
        p.displayClientMessage(texto("fala", nome(r).withStyle(ChatFormatting.RED), texto(chave, partes).withStyle(ChatFormatting.WHITE)), false);
    }

    // ------------------------------------------------------------------ matar o jogador
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrerJogador(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer p && event.getSource().getEntity() instanceof RaceWarrior w) matou(p, w);
    }

    /** Um guerreiro acabou de matar o jogador. */
    public static void matou(ServerPlayer p, RaceWarrior w) {
        if (!RivalConfig.LIGADO.get() || w instanceof RaceChampion || w.warrior() == null || w.dono() != null || !w.isAlive()) return;
        CompoundTag r = memoria(p);
        if (tem(p)) {
            if (!chefe(w) || !atrasDe(w, p)) return;      // um rival por vez
            r.putInt("Patente", Math.min(PATENTES, r.getInt("Patente") + 1));
        } else {
            if (rival(w) || w.getPersistentData().contains(com.povosdomundo.contrato.Contratos.FERA) || w.getPersistentData().getBoolean(RaceWarrior.NBT_ERGUIDO)) return;
            r = criar(p, w.warrior(), 1);
        }
        r.putInt("Mortes", r.getInt("Mortes") + 1);
        r.putString("Fala", "matou");
        w.getPersistentData().putUUID(DE_QUEM, p.getUUID());
        w.setCustomName(nome(r).withStyle(ChatFormatting.RED));
        w.setCustomNameVisible(true);
        w.setHealth(w.getMaxHealth());
        w.getPersistentData().putInt(SAINDO, 160);      // comemora e vai embora
        w.playSound(Sons.TROMPA_INVASAO.get(), 1.2F, 1.2F);
        marcarVolta(p, r, 1.0D);
        falar(p, r, "venceu." + Math.min(3, r.getInt("Mortes")), r.getInt("Mortes"));
    }

    // ------------------------------------------------------------------ voltar
    @SubscribeEvent
    public static void aoTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.tickCount % 40 != 7 || !(event.player instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator() || p.isCreative() || !tem(p)) return;
        CompoundTag r = memoria(p);
        long agora = p.server.overworld().getGameTime();
        if (r.hasUUID("Campo")) {
            Entity e = p.serverLevel().getEntity(r.getUUID("Campo"));
            if (!(e instanceof RaceWarrior w) || !w.isAlive()) marcarVolta(p, r, 0.4D);      // o jogador foi para longe: ele tenta de novo mais tarde
            return;
        }
        if (agora < r.getLong("Volta") || p.serverLevel().dimension() != Level.OVERWORLD || p.isSleeping() || p.isPassenger() || Lugar.em(p.serverLevel(), p.blockPosition()) != null
                || com.povosdomundo.taverna.Tavernas.em(p.serverLevel(), p.blockPosition()) != null) return;
        if (emboscar(p) == null) r.putLong("Volta", agora + 400L);      // sem espaco aqui: tenta daqui a pouco
    }

    /** Ele aparece por perto, com uma escolta que cresce com a patente. */
    @Nullable
    public static RaceWarrior emboscar(ServerPlayer p) {
        CompoundTag r = memoria(p);
        if (!tem(p)) return null;
        ServerLevel mundo = p.serverLevel();
        WarriorType tipo = guerreiro(r);
        RaceWarrior w = nascer(mundo, p, tipo, p.blockPosition(), 13, 20);
        if (w == null) return null;
        int patente = r.getInt("Patente");
        vestir(w, p, r);
        ItemStack arma = w.getMainHandItem();
        if (!arma.isEmpty()) {
            w.setItemSlot(EquipmentSlot.MAINHAND, Encaixes.comRaridade(new ItemStack(arma.getItem()), RaridadeArma.values()[Math.min(3, 1 + patente / 2)]));
            w.setDropChance(EquipmentSlot.MAINHAND, 2.0F);
        }
        mundo.addFreshEntity(w);
        w.setTarget(p);
        r.putUUID("Campo", w.getUUID());
        WarriorType[] irmaos = Arrays.stream(WarriorType.values()).filter(t -> t.race == tipo.race).toArray(WarriorType[]::new);
        for (int i = 1; i < patente; i++) {
            RaceWarrior e = nascer(mundo, p, irmaos[mundo.random.nextInt(irmaos.length)], w.blockPosition(), 1, 4);
            if (e == null) continue;
            e.getPersistentData().putUUID(DE_QUEM, p.getUUID());
            e.getPersistentData().putBoolean(ESCOLTA, true);
            mundo.addFreshEntity(e);
            e.setTarget(p);
        }
        mundo.playSound(null, w.blockPosition(), Sons.TROMPA_INVASAO.get(), SoundSource.HOSTILE, 2.5F, 1.15F);
        mundo.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, w.getX(), w.getY() + 0.5D, w.getZ(), 16, 0.6D, 0.6D, 0.6D, 0.02D);
        String fala = r.getString("Fala");
        falar(p, r, "volta." + (fala.isEmpty() ? "matou" : fala), r.getInt("Mortes"));
        return w;
    }

    @Nullable
    private static RaceWarrior nascer(ServerLevel mundo, ServerPlayer p, WarriorType tipo, BlockPos centro, int menor, int maior) {
        RaceWarrior w = ModEntities.WARRIORS.get(tipo).get().create(mundo);
        if (w == null) return null;
        for (int i = 0; i < 40; i++) {
            Vec3 v = Vec3.directionFromRotation(0.0F, mundo.random.nextFloat() * 360.0F).scale(menor + mundo.random.nextDouble() * (maior - menor)).add(centro.getCenter());
            for (int y = centro.getY() + 5; y >= centro.getY() - 6; y--) {
                BlockPos b = BlockPos.containing(v.x, y, v.z);
                if (!mundo.isLoaded(b) || !mundo.getFluidState(b).isEmpty() || mundo.getBlockState(b.below()).getCollisionShape(mundo, b.below()).isEmpty()) continue;
                w.moveTo(v.x, y, v.z, 0.0F, 0.0F);
                if (!mundo.noCollision(w, w.getBoundingBox().inflate(0.2D, 0.0D, 0.2D).move(0.0D, 0.05D, 0.0D))) continue;
                w.lookAt(p, 360.0F, 90.0F);
                w.setYBodyRot(w.getYRot());
                w.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(b), MobSpawnType.EVENT, null, null);
                return w;
            }
        }
        return null;
    }

    /** Nem ele nem a escolta ficam gravados no mundo: quem guarda a historia e o jogador. */
    @SubscribeEvent
    public static void aoEntrar(EntityJoinLevelEvent event) {
        if (event.loadedFromDisk() && !event.getLevel().isClientSide && event.getEntity() instanceof RaceWarrior w && rival(w)) event.setCanceled(true);
    }

    // ------------------------------------------------------------------ lutar, fugir
    /** Chamado pelo guerreiro a cada tick, so no servidor. */
    public static void tick(RaceWarrior w) {
        if (!rival(w) || !w.isAlive()) return;
        CompoundTag d = w.getPersistentData();
        ServerLevel mundo = (ServerLevel) w.level();
        if (d.getInt(SAINDO) > 0) {
            w.setTarget(null);
            d.putInt(SAINDO, d.getInt(SAINDO) - 1);
            if (d.getInt(SAINDO) == 0) sumir(mundo, w);
            return;
        }
        ServerPlayer p = alvo(w);
        if (fugindo(w)) {
            correr(mundo, w, p);
            return;
        }
        if (w.tickCount % 10 != 0) return;
        if (p == null || !p.isAlive() || p.level() != mundo || p.distanceToSqr(w) > 4900.0D) {
            sumir(mundo, w);
            return;
        }
        if (w.getTarget() == null && w.canAttack(p)) w.setTarget(p);
        if (chefe(w) && w.getHealth() < w.getMaxHealth() * 0.25F && !d.getBoolean(FUGIU) && memoria(p).getInt("Fugas") < RivalConfig.FUGAS.get()) comecarFuga(w, p);
    }

    public static void comecarFuga(RaceWarrior w, ServerPlayer p) {
        CompoundTag d = w.getPersistentData();
        d.putBoolean(FUGIU, true);
        d.putInt(FUGA, RivalConfig.FUGA_SEGUNDOS.get() * 20);
        w.setTarget(null);
        w.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, RivalConfig.FUGA_SEGUNDOS.get() * 20 + 40, 0, false, false));
        w.playSound(Sons.TROMPA_INVASAO.get(), 1.5F, 1.5F);
        falar(p, memoria(p), "foge");
        p.displayClientMessage(texto("corra").withStyle(ChatFormatting.GOLD), true);
    }

    private static void correr(ServerLevel mundo, RaceWarrior w, @Nullable ServerPlayer p) {
        CompoundTag d = w.getPersistentData();
        int falta = d.getInt(FUGA);
        boolean preso = w.hasEffect(MobEffects.MOVEMENT_SLOWDOWN);      // boleadeira, gelo, pocao: enquanto dura, nao escapa
        if (falta > 1 || !preso) d.putInt(FUGA, --falta);
        w.setTarget(null);
        if (p != null && w.tickCount % 10 == 0) {
            Vec3 longe = DefaultRandomPos.getPosAway(w, 16, 7, p.position());
            if (longe != null) w.getNavigation().moveTo(longe.x, longe.y, longe.z, 1.25D);
        }
        if (w.tickCount % 4 == 0) mundo.sendParticles(ParticleTypes.DAMAGE_INDICATOR, w.getX(), w.getY(0.6D), w.getZ(), 1, 0.2D, 0.2D, 0.2D, 0.0D);
        if (falta > 0) return;
        if (p != null) escapou(w, p);
        sumir(mundo, w);
    }

    /** Volta com a marca do que quase o matou. */
    public static void escapou(RaceWarrior w, ServerPlayer p) {
        CompoundTag r = memoria(p);
        if (!tem(p)) return;
        int golpe = w.getPersistentData().getInt(GOLPE);
        Cicatriz c = golpe == 0 ? Cicatriz.LAMINA : Cicatriz.values()[golpe - 1];
        r.putInt("Cicatrizes", r.getInt("Cicatrizes") | c.bit());
        r.putInt("Fugas", r.getInt("Fugas") + 1);
        r.putString("Apelido", c.id());
        r.putString("Fala", c.id());
        marcarVolta(p, r, 1.0D);
        p.displayClientMessage(texto("escapou", nome(r).withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.GRAY), false);
    }

    private static void sumir(ServerLevel mundo, RaceWarrior w) {
        mundo.sendParticles(ParticleTypes.LARGE_SMOKE, w.getX(), w.getY(0.5D), w.getZ(), 24, 0.4D, 0.8D, 0.4D, 0.02D);
        w.discard();
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof RaceWarrior w) || w.level().isClientSide || !chefe(w)) return;
        Cicatriz c = Cicatriz.de(event.getSource());
        if (c == null) return;
        w.getPersistentData().putInt(GOLPE, c.ordinal() + 1);
        if ((w.marcas() & c.bit()) == 0) return;
        event.setAmount((float) (event.getAmount() * RivalConfig.CICATRIZ.get()));
        ServerPlayer p = alvo(w);
        if (p != null && (w.getPersistentData().getInt(CONHECE) & c.bit()) == 0) {
            w.getPersistentData().putInt(CONHECE, w.getPersistentData().getInt(CONHECE) | c.bit());
            falar(p, memoria(p), "conhece." + c.id());
        }
    }

    // ------------------------------------------------------------------ o fim dele
    @SubscribeEvent
    public static void aoCair(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof RaceWarrior w) || !chefe(w)) return;
        ServerPlayer p = alvo(w);
        if (p == null || !tem(p)) return;
        CompoundTag r = memoria(p);
        int patente = r.getInt("Patente");
        event.getDrops().add(caido(w, InsigniaItem.de(r)));
        event.getDrops().add(caido(w, com.povosdomundo.moeda.Moedas.dobroes(4 * patente)));
        for (TipoCarta t : TipoCarta.values()) if (t.name().equals(w.warrior().name())) event.getDrops().add(caido(w, new ItemStack(Cartas.item(t, patente >= 3 ? NivelCarta.LENDARIA : NivelCarta.RARA))));
    }

    private static ItemEntity caido(RaceWarrior w, ItemStack item) {
        return new ItemEntity(w.level(), w.getX(), w.getY() + 0.5D, w.getZ(), item);
    }

    /** Depois dos despojos, a historia termina: outro guerreiro pode tomar o lugar. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoVencer(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof RaceWarrior w) || w.level().isClientSide || !chefe(w)) return;
        ServerPlayer p = alvo(w);
        if (p == null || !tem(p)) return;
        falar(p, memoria(p), "morre." + (1 + p.getRandom().nextInt(3)));
        p.displayClientMessage(texto("fim", nome(memoria(p)).withStyle(ChatFormatting.RED)).withStyle(ChatFormatting.GREEN), false);
        Advancement a = p.server.getAdvancements().getAdvancement(new ResourceLocation(PovosDoMundo.MOD_ID, "rival"));
        if (a != null) p.getAdvancements().award(a, "venceu");
        p.server.tell(new net.minecraft.server.TickTask(p.server.getTickCount(), () -> esquecer(p)));
    }

    // ------------------------------------------------------------------ comando de teste
    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("povos").requires(c -> c.hasPermission(2)).then(Commands.literal("rival")
                .then(Commands.literal("esquecer").executes(c -> {
                    esquecer(c.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("voltar").executes(c -> emboscar(c.getSource().getPlayerOrException()) == null ? 0 : 1))
                .then(Commands.argument("guerreiro", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(WarriorType.values()).map(t -> t.id), b))
                        .executes(c -> chamar(c.getSource(), StringArgumentType.getString(c, "guerreiro"), 1))
                        .then(Commands.argument("patente", IntegerArgumentType.integer(1, PATENTES)).executes(c -> chamar(c.getSource(), StringArgumentType.getString(c, "guerreiro"), IntegerArgumentType.getInteger(c, "patente")))))));
    }

    private static int chamar(CommandSourceStack c, String quem, int patente) throws CommandSyntaxException {
        ServerPlayer p = c.getPlayerOrException();
        for (WarriorType t : WarriorType.values()) {
            if (!t.id.equals(quem)) continue;
            criar(p, t, patente).putInt("Mortes", patente);
            return emboscar(p) == null ? 0 : 1;
        }
        return 0;
    }

    private Rivais() {}
}
