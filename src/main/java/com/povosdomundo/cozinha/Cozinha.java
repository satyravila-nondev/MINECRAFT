package com.povosdomundo.cozinha;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Comida: carnes que os bichos do mod deixam, pratos que misturam essas carnes com ingredientes do jogo e dao um bonus,
 * e o Banquete dos Povos, para comer junto. As receitas e os despojos saem de tools/arte/cozinha.py.
 */
public final class Cozinha {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);

    // ------------------------------------------------------------------ carnes: cruas e assadas
    public static final RegistryObject<Item> AUROQUE = carne("carne_auroque", comida(4, 0.3F)), AUROQUE_ASSADA = carne("carne_auroque_assada", comida(10, 0.8F));
    public static final RegistryObject<Item> JAVALI = carne("carne_javali", comida(3, 0.3F)), JAVALI_ASSADA = carne("carne_javali_assada", comida(8, 0.8F));
    public static final RegistryObject<Item> CROCODILO = carne("cauda_crocodilo", comida(2, 0.3F)), CROCODILO_ASSADA = carne("cauda_crocodilo_assada", comida(7, 0.7F));
    public static final RegistryObject<Item> ARANHA = carne("perna_aranha", com(comida(2, 0.2F), MobEffects.POISON, 5, 0)), ARANHA_ASSADA = carne("perna_aranha_assada", com(comida(5, 0.6F), MobEffects.NIGHT_VISION, 30, 0));
    public static final RegistryObject<Item> TROLL = carne("carne_troll", com(com(comida(3, 0.1F), MobEffects.CONFUSION, 8, 0), MobEffects.HUNGER, 20, 0)),
            TROLL_ASSADA = carne("carne_troll_assada", com(comida(6, 0.6F), MobEffects.REGENERATION, 5, 0));

    public static final RegistryObject<Item> CARANGUEJO = carne("pata_caranguejo", comida(1, 0.3F)), CARANGUEJO_ASSADA = carne("pata_caranguejo_assada", comida(5, 0.7F));

    // ------------------------------------------------------------------ pratos: matam a fome e dao um bonus
    public static final RegistryObject<Item> ENSOPADO = ITENS.register("ensopado_acampamento", () -> new PratoItem(com(comida(12, 0.8F), MobEffects.DAMAGE_BOOST, 120, 0), 32, true));
    public static final RegistryObject<Item> MOQUECA = ITENS.register("moqueca_brejo", () -> new PratoItem(com(com(comida(10, 0.8F), MobEffects.WATER_BREATHING, 240, 0), MobEffects.DOLPHINS_GRACE, 60, 0), 32, true));
    public static final RegistryObject<Item> CALDO = ITENS.register("caldo_cristal", () -> new PratoItem(com(com(comida(9, 0.8F), MobEffects.NIGHT_VISION, 480, 0), MobEffects.LUCK, 240, 0), 32, true));
    public static final RegistryObject<Item> ESPETINHO = ITENS.register("espetinho_goblin", () -> new PratoItem(com(comida(5, 0.6F), MobEffects.MOVEMENT_SPEED, 20, 0), 14, false));
    public static final RegistryObject<Item> TORTA = ITENS.register("torta_ana", () -> new PratoItem(com(comida(10, 0.7F), MobEffects.DIG_SPEED, 240, 0), 32, false));
    public static final RegistryObject<Item> PAO = ITENS.register("pao_viagem", () -> new PratoItem(com(comida(8, 1.2F), MobEffects.MOVEMENT_SPEED, 180, 0), 32, false));
    public static final RegistryObject<Item> ASSADO = ITENS.register("assado_troll", () -> new PratoItem(com(com(comida(12, 0.9F), MobEffects.REGENERATION, 20, 0), MobEffects.ABSORPTION, 120, 0), 32, false));

    public static final RegistryObject<Block> BANQUETE = BLOCOS.register("banquete", BanqueteBlock::new);
    public static final RegistryObject<Item> BANQUETE_ITEM = ITENS.register("banquete", () -> new BlockItem(BANQUETE.get(), new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    private static FoodProperties.Builder comida(int fome, float saciedade) {
        return new FoodProperties.Builder().nutrition(fome).saturationMod(saciedade);
    }

    private static FoodProperties.Builder com(FoodProperties.Builder b, MobEffect efeito, int segundos, int forca) {
        return b.effect(() -> new MobEffectInstance(efeito, segundos * 20, forca), 1.0F);
    }

    /** Lobo tambem come. */
    private static RegistryObject<Item> carne(String nome, FoodProperties.Builder b) {
        FoodProperties f = b.meat().build();
        return ITENS.register(nome, () -> new Item(new Item.Properties().food(f)));
    }

    public static MutableComponent texto(String chave) {
        return Component.translatable("cozinha.povosdomundo." + chave);
    }

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
        BLOCOS.register(modBus);
    }

    private Cozinha() {}
}
