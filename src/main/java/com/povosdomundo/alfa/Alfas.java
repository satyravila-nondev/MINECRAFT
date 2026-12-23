package com.povosdomundo.alfa;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.montaria.Montaria;
import com.povosdomundo.reputacao.Rede;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.Advancement;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Alfas: criaturas do mod que nascem gigantes. O tamanho e um atributo do jogo, entao vai para o cliente e fica gravado sozinho.
 * Hitbox, olhos, voz, desenho e assento seguem esse numero. A parte de montar no Alfa cansado fica em {@link Montada}.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Alfas {

    private static final DeferredRegister<Attribute> ATRIBUTOS = DeferredRegister.create(ForgeRegistries.ATTRIBUTES, PovosDoMundo.MOD_ID);
    public static final RegistryObject<Attribute> TAMANHO = ATRIBUTOS.register("tamanho",
            () -> new RangedAttribute("attribute.name.povosdomundo.tamanho", 1.0D, 1.0D, 4.0D).setSyncable(true));

    private static final UUID EXTRA = UUID.fromString("6f0b3d52-2f0e-4c0a-9a57-1f2f0d6c31a1");
    private static final String RECORDES = "PovosAlfas", NOVO = "povos_alfa_novo", VISTO = "povos_alfa_visto";
    private static final double AVISA = 26.0D;

    /** Hora em que passa o efeito do Fruto do Colosso no companheiro. */
    public static final String ENCOLHE = "povos_fruto_ate";
    private static java.util.Set<EntityType<?>> tipos;

    /** Quem pode nascer gigante, na ordem em que aparece no livro. */
    public static Map<String, EntityType<? extends Mob>> especies() {
        Map<String, EntityType<? extends Mob>> m = new LinkedHashMap<>();
        for (EntityType<? extends Mob> t : List.<EntityType<? extends Mob>>of(ModEntities.JAVALI.get(), ModEntities.ARANHA_CRISTAL.get(), ModEntities.CROCODILO.get(), ModEntities.TROLL.get(), ModEntities.ENT.get(),
                ModEntities.LOBO_GIGANTE.get(), ModEntities.CERVO_REAL.get(), ModEntities.CROCODILO_GIGANTE.get(), ModEntities.JAVALI_GUERRA.get(), ModEntities.CORCEL_OSSUDO.get(), ModEntities.DRAGONETE.get())) {
            m.put(ForgeRegistries.ENTITY_TYPES.getKey(t).getPath(), t);
        }
        return m;
    }

    /** Guerreiros tambem tem tamanho, mas so crescem com o Fruto do Colosso. */
    public static boolean especie(LivingEntity e) {
        if (tipos == null) tipos = java.util.Set.copyOf(especies().values());
        return tipos.contains(e.getType());
    }

    public static void iniciar(IEventBus modBus) {
        ATRIBUTOS.register(modBus);
        modBus.addListener(Alfas::aoDarAtributos);
        TrofeuBlock.iniciar(modBus);
    }

    private static void aoDarAtributos(EntityAttributeModificationEvent event) {
        especies().values().forEach(t -> event.add(t, TAMANHO.get()));
        for (var c : com.povosdomundo.contrato.Contrato.values()) event.add(c.tipo(), TAMANHO.get());
        ModEntities.WARRIORS.values().forEach(t -> event.add(t.get(), TAMANHO.get()));
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("alfa.povosdomundo." + chave, partes);
    }

    /** "2,3": o tamanho com uma casa. */
    public static String numero(double tamanho) {
        return String.format(Locale.ROOT, "%.1f", tamanho).replace('.', ',');
    }

    // ------------------------------------------------------------------ tamanho
    /** Quantas vezes maior que o normal. 1 para todo o resto. */
    public static float tamanho(LivingEntity e) {
        if (e.getAttributes() == null) return 1.0F;      // a hitbox e pedida antes de a criatura ter atributos
        AttributeInstance a = TAMANHO.isPresent() ? e.getAttribute(TAMANHO.get()) : null;
        return a == null ? 1.0F : (float) a.getValue();
    }

    public static boolean alfa(LivingEntity e) {
        return tamanho(e) > 1.01F;
    }

    /** Quanto a voz engrossa. */
    public static float voz(LivingEntity e) {
        return 1.0F / Mth.sqrt(tamanho(e));
    }

    /** Quantas vezes maior e a chance da carta. */
    public static double sorteDeCarta(LivingEntity morto) {
        return alfa(morto) ? AlfaConfig.CARTA.get() : 1.0D;
    }

    /** Transforma a criatura em Alfa deste tamanho. */
    public static void tornar(Mob m, double tamanho) {
        if (m.getAttribute(TAMANHO.get()) == null) return;
        crescer(m, tamanho);
        m.setCustomName(texto("nome", m.getType().getDescription()).withStyle(ChatFormatting.GOLD));
        m.getPersistentData().putBoolean(NOVO, true);
    }

    /** So o tamanho e a forca que vem com ele. */
    public static void crescer(Mob m, double tamanho) {
        AttributeInstance a = m.getAttribute(TAMANHO.get());
        if (a == null) return;
        a.setBaseValue(tamanho);
        double extra = a.getValue() - 1.0D;
        somar(m, Attributes.MAX_HEALTH, extra * AlfaConfig.VIDA.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        somar(m, Attributes.ATTACK_DAMAGE, extra * AlfaConfig.DANO.get(), AttributeModifier.Operation.MULTIPLY_BASE);
        somar(m, Attributes.ATTACK_KNOCKBACK, extra * AlfaConfig.EMPURRAO.get(), AttributeModifier.Operation.ADDITION);
        somar(m, Attributes.KNOCKBACK_RESISTANCE, 0.5D, AttributeModifier.Operation.ADDITION);
        m.setHealth(m.getMaxHealth());
        m.refreshDimensions();
    }

    public static void encolher(Mob m) {
        m.getPersistentData().remove(ENCOLHE);
        AttributeInstance t = m.getAttribute(TAMANHO.get());
        if (t == null) return;
        t.setBaseValue(1.0D);
        for (Attribute qual : List.of(Attributes.MAX_HEALTH, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_KNOCKBACK, Attributes.KNOCKBACK_RESISTANCE)) {
            AttributeInstance a = m.getAttribute(qual);
            if (a != null) a.removeModifier(EXTRA);
        }
        m.setHealth(Math.min(m.getHealth(), m.getMaxHealth()));
        m.refreshDimensions();
    }

    private static void somar(Mob m, Attribute qual, double quanto, AttributeModifier.Operation como) {
        AttributeInstance a = m.getAttribute(qual);
        if (a == null) return;
        a.removeModifier(EXTRA);
        a.addPermanentModifier(new AttributeModifier(EXTRA, "povosdomundo:alfa", quanto, como));
    }

    @SubscribeEvent
    public static void aoMedir(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Mob m)) return;
        float k = tamanho(m);
        if (k > 1.0F) event.setNewSize(event.getNewSize().scale(k), true);
    }

    // ------------------------------------------------------------------ nascer
    /** So quem nasce solto no mundo; ovos, estruturas, patrulhas e filhotes nao. */
    @SubscribeEvent
    public static void aoNascer(MobSpawnEvent.FinalizeSpawn event) {
        Mob m = event.getEntity();
        MobSpawnType como = event.getSpawnType();
        if (como != MobSpawnType.NATURAL && como != MobSpawnType.CHUNK_GENERATION || !especie(m)) return;
        RandomSource sorte = event.getLevel().getRandom();
        int umEm = AlfaConfig.UM_EM.get();
        if (umEm == 0 || sorte.nextInt(umEm) != 0 || m.isBaby()) return;
        double k = sortear(m, sorte);
        EntityDimensions d = m.getType().getDimensions().scale((float) k);
        if (event.getLevel().noCollision(m, d.makeBoundingBox(event.getX(), event.getY() + 0.05D, event.getZ()))) tornar(m, k);
    }

    static double sortear(Mob m, RandomSource sorte) {
        boolean montaria = m instanceof Montaria;
        double a = (montaria ? AlfaConfig.MONTARIA_MENOR : AlfaConfig.MENOR).get(), b = (montaria ? AlfaConfig.MONTARIA_MAIOR : AlfaConfig.MAIOR).get();
        double r = Math.min(sorte.nextDouble(), sorte.nextDouble());      // os maiores sao mais raros
        return Math.round(Mth.lerp(r, Math.min(a, b), Math.max(a, b)) * 10.0D) / 10.0D;
    }

    // ------------------------------------------------------------------ viver
    @SubscribeEvent
    public static void aoTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof Mob m) || m.getAttribute(TAMANHO.get()) == null) return;
        float k = tamanho(m);
        if (Math.abs(m.getBbWidth() - m.getDimensions(m.getPose()).width * k) > 0.01F) m.refreshDimensions();
        if (k <= 1.01F) return;
        if (m.maxUpStep() < 1.1F) m.setMaxUpStep(1.1F);
        if (!(m.level() instanceof ServerLevel mundo) || !m.isAlive()) return;
        CompoundTag dados = m.getPersistentData();
        if (dados.contains(ENCOLHE) && mundo.getGameTime() >= dados.getLong(ENCOLHE)) {
            encolher(m);
            return;
        }
        if (dados.getBoolean(NOVO)) {      // a cria sorteia a vida normal depois de virar Alfa
            dados.remove(NOVO);
            if (m instanceof AgeableMob a && a.isBaby()) a.setAge(0);
            m.setHealth(m.getMaxHealth());
        }
        Montada.tick(mundo, m);
        if (m.tickCount % 10 == 0 && m.horizontalCollision) abrirCaminho(mundo, m);
        if (m.tickCount % 20 == 0 && especie(m) && !dados.getBoolean(VISTO)) avisar(mundo, m);
    }

    /** Grande demais para a mata: derruba as folhas no caminho. */
    private static void abrirCaminho(ServerLevel mundo, Mob m) {
        if (!net.minecraftforge.event.ForgeEventFactory.getMobGriefingEvent(mundo, m)) return;
        AABB b = m.getBoundingBox().inflate(0.4D, 0.0D, 0.4D);
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ))) {
            BlockState s = mundo.getBlockState(p);
            if (s.is(BlockTags.LEAVES)) mundo.destroyBlock(p, false, m);
        }
    }

    /** Na primeira vez que alguem o ve, ele ruge. */
    private static void avisar(ServerLevel mundo, Mob m) {
        if (!(mundo.getNearestPlayer(m, AVISA) instanceof ServerPlayer p) || p.isSpectator() || !m.hasLineOfSight(p) || m instanceof Montaria x && x.isTamed()) return;
        m.getPersistentData().putBoolean(VISTO, true);
        m.setPersistenceRequired();      // quem ja o viu pode ir buscar ajuda
        rugir(mundo, m);
        p.displayClientMessage(texto("apareceu", m.getType().getDescription(), numero(tamanho(m))).withStyle(ChatFormatting.GOLD), true);
    }

    static void rugir(ServerLevel mundo, Mob m) {
        mundo.playSound(null, m.blockPosition(), Sons.ALFA_RUGE.get(), SoundSource.HOSTILE, 1.6F, 1.25F * voz(m));
    }

    // ------------------------------------------------------------------ vencer
    private static boolean conta(LivingEntity morto) {
        return alfa(morto) && !(morto instanceof Montaria m && m.isTamed());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrer(LivingDeathEvent event) {
        if (!conta(event.getEntity()) || !especie(event.getEntity()) || !(event.getEntity().getKillCredit() instanceof ServerPlayer p)) return;
        anotar(p, ForgeRegistries.ENTITY_TYPES.getKey(event.getEntity().getType()).getPath(), tamanho(event.getEntity()));
    }

    /** Antes das cartas (prioridade normal), para nao multiplica-las. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void aoCairItens(LivingDropsEvent event) {
        LivingEntity morto = event.getEntity();
        if (!conta(morto) || !event.isRecentlyHit() || !morto.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        float k = tamanho(morto);
        for (ItemEntity i : event.getDrops()) {
            ItemStack s = i.getItem();
            if (s.isStackable()) s.setCount(Math.min(s.getMaxStackSize(), Math.round(s.getCount() * k)));
        }
        if (!especie(morto)) return;
        String quem = morto.getKillCredit() instanceof Player p ? p.getGameProfile().getName() : "";
        ItemStack trofeu = TrofeuBlock.de(ForgeRegistries.ENTITY_TYPES.getKey(morto.getType()).getPath(), k, quem);
        event.getDrops().add(new ItemEntity(morto.level(), morto.getX(), morto.getY() + 0.5D, morto.getZ(), trofeu));
    }

    @SubscribeEvent
    public static void aoCairExperiencia(LivingExperienceDropEvent event) {
        if (conta(event.getEntity())) event.setDroppedExperience(Math.round(event.getDroppedExperience() * 2.0F * tamanho(event.getEntity())));
    }

    // ------------------------------------------------------------------ recordes
    /** O maior de cada especie que o jogador venceu. */
    public static CompoundTag recordes(Player p) {
        return Reputacao.caixa(p, RECORDES);
    }

    static void anotar(ServerPlayer p, String especie, float tamanho) {
        CompoundTag r = recordes(p);
        float antes = r.getFloat(especie);
        if (tamanho > antes + 0.01F) {
            r.putFloat(especie, tamanho);
            Component nome = Component.translatable("entity.povosdomundo." + especie);
            p.displayClientMessage((antes == 0.0F ? texto("primeiro", nome, numero(tamanho)) : texto("recorde", nome, numero(tamanho), numero(antes))).withStyle(ChatFormatting.GOLD), false);
            Rede.estado(p);
        }
        Advancement a = p.server.getAdvancements().getAdvancement(new ResourceLocation(PovosDoMundo.MOD_ID, "alfa"));
        if (a != null) p.getAdvancements().award(a, "venceu");
    }

    // ------------------------------------------------------------------ comando de teste
    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("povos").requires(c -> c.hasPermission(2)).then(Commands.literal("alfa")
                .then(Commands.argument("criatura", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(especies().keySet(), b))
                        .executes(c -> chamar(c, 0.0D))
                        .then(Commands.argument("tamanho", DoubleArgumentType.doubleArg(1.1D, 4.0D)).executes(c -> chamar(c, DoubleArgumentType.getDouble(c, "tamanho")))))));
    }

    private static int chamar(CommandContext<CommandSourceStack> c, double tamanho) {
        EntityType<? extends Mob> tipo = especies().get(StringArgumentType.getString(c, "criatura"));
        ServerLevel mundo = c.getSource().getLevel();
        Mob m = tipo == null ? null : tipo.create(mundo);
        if (m == null) {
            c.getSource().sendFailure(texto("comando"));
            return 0;
        }
        var onde = c.getSource().getPosition().add(net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, c.getSource().getRotation().y).scale(8.0D));
        BlockPos chao = mundo.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(onde));
        m.moveTo(onde.x, chao.getY() > onde.y + 12.0D ? onde.y : chao.getY(), onde.z, c.getSource().getRotation().y + 180.0F, 0.0F);
        m.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.COMMAND, null, null);
        tornar(m, tamanho > 0.0D ? tamanho : sortear(m, mundo.random));
        mundo.addFreshEntity(m);
        return 1;
    }

    private Alfas() {}
}
