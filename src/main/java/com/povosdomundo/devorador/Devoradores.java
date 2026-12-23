package com.povosdomundo.devorador;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

/** De onde o Devorador vem, o que ele deixa e os itens feitos dele. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Devoradores {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    public static final RegistryObject<Item> DENTE = ITENS.register("dente_devorador", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> BUCHO = ITENS.register("bucho_devorador", BuchoItem::new);
    public static final RegistryObject<Item> MACA = ITENS.register("maca_dentes", MacaDentesItem::new);
    public static final RegistryObject<Item> OVO = ITENS.register("ovo_devorador", () -> new ForgeSpawnEggItem(ModEntities.DEVORADOR, 0x2D2030, 0x942A34, new Item.Properties()));

    /** O que faz ele engasgar. */
    public static final TagKey<Item> INDIGESTO = TagKey.create(Registries.ITEM, new ResourceLocation(PovosDoMundo.MOD_ID, "indigesto"));
    private static final ResourceLocation BARRIGA = new ResourceLocation(PovosDoMundo.MOD_ID, "gameplay/barriga_devorador");
    private static final int[] DENTES = {0, 0, 1, 3, 7}, ACHADOS = {0, 0, 1, 3, 8};

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("devorador.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
    }

    // ------------------------------------------------------------------ aparecer
    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        int minutos = DevoradorConfig.APARECE_MINUTOS.get();
        if (event.phase != TickEvent.Phase.END || minutos == 0 || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD || mundo.players().isEmpty()) return;
        // sem rebanho por perto, tenta outra vez a cada meio minuto ate a proxima hora marcada
        long hora = mundo.getGameTime() % (minutos * 1200L);
        if (mundo.getGameTime() < minutos * 1200L || hora >= Math.min(6000L, minutos * 1200L) || hora % 600L != 0L) return;
        if (!mundo.getEntities(ModEntities.DEVORADOR.get(), LivingEntity::isAlive).isEmpty()) return;
        surgir(mundo, mundo.players().get(mundo.random.nextInt(mundo.players().size())));
    }

    /** Um filhote perto de um rebanho, longe da vista do jogador. */
    @Nullable
    public static Devorador surgir(ServerLevel mundo, ServerPlayer p) {
        if (p.isSpectator()) return null;
        for (int i = 0; i < 12; i++) {
            Vec3 v = Vec3.directionFromRotation(0.0F, mundo.random.nextFloat() * 360.0F).scale(44.0D + mundo.random.nextInt(28)).add(p.position());
            BlockPos pos = BlockPos.containing(v);
            if (!mundo.isLoaded(pos)) continue;
            pos = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
            if (!mundo.getFluidState(pos.below()).isEmpty() || !mundo.getBlockState(pos.below()).isSolid()) continue;
            if (mundo.getEntitiesOfClass(Animal.class, new AABB(pos).inflate(32.0D, 12.0D, 32.0D)).size() < 4) continue;
            Devorador d = ModEntities.DEVORADOR.get().create(mundo);
            d.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, mundo.random.nextFloat() * 360.0F, 0.0F);
            mundo.addFreshEntity(d);
            return d;
        }
        return null;
    }

    // ------------------------------------------------------------------ premio
    /** Quanto maior, melhor: dentes, o que ele engoliu pelo caminho e, no adulto, o bucho. */
    static void premio(Devorador d, int pilhagem) {
        ServerLevel mundo = (ServerLevel) d.level();
        int i = d.estagio() - 1;
        d.spawnAtLocation(new ItemStack(net.minecraft.world.item.Items.BONE, 1 + i * 2));
        if (DENTES[i] > 0) d.spawnAtLocation(new ItemStack(DENTE.get(), DENTES[i] + mundo.random.nextInt(pilhagem + 1)));
        var tabela = mundo.getServer().getLootData().getLootTable(BARRIGA);
        for (int n = 0; n < ACHADOS[i]; n++) {
            var dados = new LootParams.Builder(mundo).withParameter(LootContextParams.ORIGIN, d.position()).create(LootContextParamSets.CHEST);
            tabela.getRandomItems(dados).forEach(d::spawnAtLocation);
        }
        if (i == 4) d.spawnAtLocation(new ItemStack(BUCHO.get()));
    }

    @SubscribeEvent
    public static void aoMorrer(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer p && event.getSource().getDirectEntity() == p && p.getMainHandItem().getItem() instanceof MacaDentesItem) MacaDentesItem.comeu(p, p.getMainHandItem());
    }

    // ------------------------------------------------------------------ comando de teste
    @SubscribeEvent
    public static void comandos(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("povos").requires(c -> c.hasPermission(2)).then(Commands.literal("devorador")
                .executes(c -> chamar(c.getSource(), 1)).then(Commands.argument("estagio", IntegerArgumentType.integer(1, Devorador.MAIOR)).executes(c -> chamar(c.getSource(), IntegerArgumentType.getInteger(c, "estagio"))))));
    }

    private static int chamar(CommandSourceStack c, int estagio) {
        ServerLevel mundo = c.getLevel();
        Vec3 onde = c.getPosition().add(Vec3.directionFromRotation(0.0F, c.getRotation().y).scale(10.0D));
        Devorador d = ModEntities.DEVORADOR.get().create(mundo);
        d.estagio(estagio);
        BlockPos chao = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(onde));
        d.moveTo(onde.x, chao.getY() > onde.y + 12.0D ? onde.y : chao.getY(), onde.z, c.getRotation().y + 180.0F, 0.0F);
        mundo.addFreshEntity(d);
        return 1;
    }

    private Devoradores() {}
}
