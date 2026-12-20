package com.povosdomundo;

import com.povosdomundo.item.ElvenBowItem;
import com.povosdomundo.item.GoblinShieldItem;
import com.povosdomundo.item.LizardSpearItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registro de todos os itens.
 * Dano exibido no jogo = 1 + valor de dano abaixo. Velocidade exibida = 4 + valor de velocidade.
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    // ---------- Emblemas (dropados pelos bosses; receita provisoria nesta versao) ----------
    public static final RegistryObject<Item> EMBLEMA_GOBLIN = emblem("emblema_goblin");
    public static final RegistryObject<Item> EMBLEMA_KOBOLD = emblem("emblema_kobold");
    public static final RegistryObject<Item> EMBLEMA_LIZARDFOLK = emblem("emblema_lizardfolk");
    public static final RegistryObject<Item> EMBLEMA_ANAO = emblem("emblema_anao");
    public static final RegistryObject<Item> EMBLEMA_ELFO = emblem("emblema_elfo");

    // ---------- Tier 1: Goblins ----------
    public static final RegistryObject<Item> ESCUDO_GOBLIN = ITEMS.register("escudo_goblin",
            () -> new GoblinShieldItem(new Item.Properties().durability(400)));
    // Dano 5 | Velocidade 2.0
    public static final RegistryObject<Item> ADAGA_GOBLIN = ITEMS.register("adaga_goblin",
            () -> new SwordItem(ModTiers.GOBLIN, 4, -2.0F, new Item.Properties()));

    // ---------- Tier 2: Kobolds ----------
    public static final RegistryObject<Item> BOTAS_KOBOLD = ITEMS.register("botas_kobold",
            () -> new ArmorItem(ModArmorMaterials.KOBOLD, ArmorItem.Type.BOOTS, new Item.Properties()));
    // Dano 6 | Velocidade 1.2
    public static final RegistryObject<Item> MARTELO_KOBOLD = ITEMS.register("martelo_kobold",
            () -> new PickaxeItem(ModTiers.KOBOLD, 5, -2.8F, new Item.Properties()));

    // ---------- Tier 3: Lizardfolk ----------
    public static final RegistryObject<Item> CALCAS_LIZARDFOLK = ITEMS.register("calcas_lizardfolk",
            () -> new ArmorItem(ModArmorMaterials.LIZARDFOLK, ArmorItem.Type.LEGGINGS, new Item.Properties()));
    // Dano 6 | Velocidade 1.4
    public static final RegistryObject<Item> LANCA_LIZARDFOLK = ITEMS.register("lanca_lizardfolk",
            () -> new LizardSpearItem(ModTiers.LIZARDFOLK, 5, -2.6F, new Item.Properties()));

    // ---------- Tier 4: Anoes ----------
    public static final RegistryObject<Item> PEITORAL_ANAO = ITEMS.register("peitoral_anao",
            () -> new ArmorItem(ModArmorMaterials.ANAO, ArmorItem.Type.CHESTPLATE, new Item.Properties()));
    // Dano 7 | Velocidade 1.0
    public static final RegistryObject<Item> MACHADO_ANAO = ITEMS.register("machado_anao",
            () -> new AxeItem(ModTiers.ANAO, 6.0F, -3.0F, new Item.Properties()));

    // ---------- Tier 5: Elfos ----------
    public static final RegistryObject<Item> CAPACETE_ELFO = ITEMS.register("capacete_elfo",
            () -> new ArmorItem(ModArmorMaterials.ELFO, ArmorItem.Type.HELMET, new Item.Properties()));
    public static final RegistryObject<Item> ARCO_ELFO = ITEMS.register("arco_elfo",
            () -> new ElvenBowItem(new Item.Properties().durability(500)));

    private static RegistryObject<Item> emblem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    }

    private ModItems() {}
}
