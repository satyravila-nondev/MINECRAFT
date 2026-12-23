package com.povosdomundo.fera;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.mata.Caca;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Parrot;
import net.minecraft.world.entity.animal.Turtle;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

/** Caca com capricho: faca que tira pele melhor de quem mata com poucos golpes, laco que prende vivo, e o quanto cada coisa vale no quadro. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Feras {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TIPOS = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> LACO = BLOCOS.register("laco", LacoBlock::new);
    public static final RegistryObject<BlockEntityType<LacoBlock.Laco>> TIPO_LACO = TIPOS.register("laco", () -> BlockEntityType.Builder.of(LacoBlock.Laco::new, LACO.get()).build(null));

    public static final RegistryObject<Item> FACA = ITENS.register("faca_esfolar", FacaItem::new);
    public static final RegistryObject<Item> LACO_ITEM = ITENS.register("laco", () -> new BlockItem(LACO.get(), new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> PRESA = ITENS.register("fera_presa", FeraPresaItem::new);
    /** Da pior para a melhor. */
    public static final List<RegistryObject<Item>> PELES = List.of(ITENS.register("pele_comum", () -> new PeleItem(Rarity.COMMON)), ITENS.register("pele_boa", () -> new PeleItem(Rarity.UNCOMMON)),
            ITENS.register("pele_perfeita", () -> new PeleItem(Rarity.RARE)));
    public static final RegistryObject<Item> COURO = ITENS.register("couro_auroque", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TROMPA = ITENS.register("trompa_auroque", TrompaAuroqueItem::new);
    public static final RegistryObject<Item> PE = ITENS.register("pe_lebre", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)) {
        @Override
        public void inventoryTick(ItemStack item, Level mundo, Entity dono, int casa, boolean escolhido) {
            if (!mundo.isClientSide && dono.tickCount % 40 == 0 && dono instanceof Player p) p.addEffect(new MobEffectInstance(MobEffects.LUCK, 100, 0, true, false, false));
        }
    });
    public static final RegistryObject<Item> OVO_AUROQUE = ITENS.register("ovo_auroque", () -> new ForgeSpawnEggItem(ModEntities.AUROQUE, 0x311D12, 0xB4936A, new Item.Properties()));
    public static final RegistryObject<Item> OVO_LEBRE = ITENS.register("ovo_lebre_galhada", () -> new ForgeSpawnEggItem(ModEntities.LEBRE_GALHADA, 0x5E442C, 0xE2C89E, new Item.Properties()));
    public static final RegistryObject<Item> OVO_CAPIVARA = ITENS.register("ovo_capivara", () -> new ForgeSpawnEggItem(ModEntities.CAPIVARA, 0x61452A, 0x529F3A, new Item.Properties()));

    private static final String GOLPES = "povos_golpes";

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("feras.povosdomundo." + chave, partes);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        BLOCOS.register(modBus);
        TIPOS.register(modBus);
    }

    // ------------------------------------------------------------------ quanto vale
    /** Valor de base de um bicho, em esmeraldas. */
    public static double valor(LivingEntity e) {
        if (e instanceof LebreGalhada) return 6.0D;
        return Mth.clamp(e.getType() == ModEntities.AUROQUE.get() ? 5.0D : e.getMaxHealth() / 12.0D, 0.5D, 10.0D) * Alfas.tamanho(e);
    }

    /** Bicho que da para prender: solto, sem dono e sem nome dado por alguem. */
    public static boolean prende(Mob m) {
        if (!m.isAlive() || m.isPassenger() || m.isVehicle() || m instanceof Capivara) return false;
        if (m instanceof Animal a && Caca.selvagem(a)) return true;
        return Alfas.especie(m) && (Alfas.alfa(m) || !m.hasCustomName()) && !(m instanceof com.povosdomundo.entity.montaria.Montaria c && c.isTamed());
    }

    // ------------------------------------------------------------------ esfolar
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoFerir(LivingHurtEvent event) {
        if (event.getAmount() > 0.0F && event.getSource().getEntity() instanceof Player && event.getEntity() instanceof Mob m && temPele(m)) {
            m.getPersistentData().putInt(GOLPES, m.getPersistentData().getInt(GOLPES) + 1);
        }
    }

    public static boolean temPele(Mob m) {
        if (m instanceof Animal) return !(m instanceof Chicken || m instanceof Parrot || m instanceof Turtle || m instanceof Frog || m instanceof Capivara || m instanceof com.povosdomundo.bicho.Bichinho b && !b.temPelo() || m.isBaby());
        return m instanceof com.povosdomundo.entity.monster.Javali || m instanceof com.povosdomundo.entity.monster.Crocodilo;
    }

    /** 0 comum, 1 boa, 2 perfeita. Bicho maior aguenta mais golpes sem estragar; fogo estraga sempre. */
    public static int nota(Mob m) {
        int golpes = m.getPersistentData().getInt(GOLPES), limite = 1 + Mth.ceil(m.getMaxHealth() / 15.0F);
        return m.isOnFire() || golpes > limite * 2 ? 0 : golpes > limite ? 1 : 2;
    }

    @SubscribeEvent
    public static void aoLargar(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof Mob m) || !(event.getSource().getEntity() instanceof ServerPlayer p) || !temPele(m)) return;
        InteractionHand mao = p.getMainHandItem().is(FACA.get()) ? InteractionHand.MAIN_HAND : p.getOffhandItem().is(FACA.get()) ? InteractionHand.OFF_HAND : null;
        if (mao == null) return;
        int nota = nota(m);
        ItemStack pele = PeleItem.de(m, nota);
        event.getDrops().add(new ItemEntity(m.level(), m.getX(), m.getY() + 0.4D, m.getZ(), pele));
        p.getItemInHand(mao).hurtAndBreak(1, p, e -> e.broadcastBreakEvent(mao));
        m.level().playSound(null, m.blockPosition(), Sons.ESFOLAR.get(), SoundSource.PLAYERS, 0.9F, 1.0F);
        p.displayClientMessage(pele.getHoverName().copy().withStyle(pele.getRarity().color), true);
    }

    /** O Pe de Lebre na mochila de quem matou. */
    public static double sorteDeCarta(LivingEntity morto) {
        return morto.getKillCredit() instanceof Player p && p.getInventory().contains(new ItemStack(PE.get())) ? FerasConfig.PE_SORTE.get() : 1.0D;
    }

    // ------------------------------------------------------------------ vender no quadro
    /** Pele ou bicho vivo na mao, entregue no quadro ou na caixa. Falso se nao era nada disso. */
    public static boolean vender(ServerPlayer p, InteractionHand mao, Race povo) {
        ItemStack item = p.getItemInHand(mao);
        double base;
        int nota = -1;
        if (item.getItem() instanceof PeleItem) {
            nota = item.is(PELES.get(2).get()) ? 2 : item.is(PELES.get(1).get()) ? 1 : 0;
            base = PeleItem.valor(item) * (nota == 2 ? 2.0D : nota == 1 ? 1.0D : 0.5D) * item.getCount();
        } else if (item.is(PRESA.get())) {
            CompoundTag fera = FeraPresaItem.fera(item);
            Entity e = fera == null ? null : EntityType.create(fera, p.level()).orElse(null);
            if (!(e instanceof Mob m)) return false;
            double um = valor(m);
            base = um * FerasConfig.VIVO_VEZES.get();
            if (um >= 2.0D) Reputacao.mudar(p, povo, FerasConfig.VIVO_REPUTACAO.get(), true);
            Missao.entregouVivo(p, m);
        } else {
            return false;
        }
        int paga = (int) Math.floor(base + 0.001D);
        if (paga <= 0) {
            p.displayClientMessage(texto("quadro.nada", item.getHoverName()).withStyle(ChatFormatting.GRAY), true);
            return true;
        }
        Component nome = item.getHoverName();
        p.setItemInHand(mao, ItemStack.EMPTY);
        for (int falta = paga; falta > 0; falta -= 64) p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, Math.min(64, falta)));
        p.level().playSound(null, p.blockPosition(), SoundEvents.VILLAGER_YES, SoundSource.BLOCKS, 0.8F, 1.0F);
        p.displayClientMessage(texto(nota < 0 ? "quadro.vivo" : "quadro.pele", Ataque.povo(povo), paga, nome).withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    // ------------------------------------------------------------------ paz da capivara
    @SubscribeEvent
    public static void aoMirar(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof Player p && event.getEntity() instanceof Mob m && Capivara.acalma(m) && Capivara.protege(p)) event.setCanceled(true);
    }

    private Feras() {}
}
