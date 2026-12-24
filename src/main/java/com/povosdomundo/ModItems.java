package com.povosdomundo;

import com.povosdomundo.item.ArcoLunarItem;
import com.povosdomundo.item.BandeiraPazItem;
import com.povosdomundo.item.BussolaItem;
import com.povosdomundo.item.TrompaPovoItem;
import net.minecraft.world.effect.MobEffect;
import com.povosdomundo.item.CajadoInvernoItem;
import com.povosdomundo.item.CajadoInvocadorItem;
import com.povosdomundo.item.CajadoUrsoItem;
import com.povosdomundo.item.ElvenBowItem;
import com.povosdomundo.item.GanchoItem;
import com.povosdomundo.item.FoiceGeadaItem;
import com.povosdomundo.item.GarrasUrsoItem;
import com.povosdomundo.item.GoblinShieldItem;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.item.LancaLuarItem;
import com.povosdomundo.item.LizardSpearItem;
import com.povosdomundo.item.MachadinhaProvocadorItem;
import com.povosdomundo.item.MachadoRedemoinhoItem;
import com.povosdomundo.item.RaceArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.SwordItem;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Registro de todos os itens.
 * Dano exibido no jogo = 1 + valor de dano abaixo. Velocidade exibida = 4 + valor de velocidade.
 */
public final class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    // ---------- Livro guia ----------
    public static final RegistryObject<Item> LIVRO_DOS_POVOS = ITEMS.register("livro_dos_povos", com.povosdomundo.guia.GuiaItem::new);

    // ---------- Emblemas (so os Campeoes deixam) ----------
    public static final RegistryObject<Item> EMBLEMA_GOBLIN = emblem("emblema_goblin");
    public static final RegistryObject<Item> EMBLEMA_KOBOLD = emblem("emblema_kobold");
    public static final RegistryObject<Item> EMBLEMA_LIZARDFOLK = emblem("emblema_lizardfolk");
    public static final RegistryObject<Item> EMBLEMA_ANAO = emblem("emblema_anao");
    public static final RegistryObject<Item> EMBLEMA_ELFO = emblem("emblema_elfo");
    public static final RegistryObject<Item> EMBLEMA_ORC = emblem("emblema_orc");
    public static final RegistryObject<Item> EMBLEMA_MORTO = emblem("emblema_morto");
    public static final RegistryObject<Item> EMBLEMA_EXILADO = emblem("emblema_exilado");

    // ---------- Tier 1: Goblins ----------
    public static final RegistryObject<Item> ESCUDO_GOBLIN = ITEMS.register("escudo_goblin",
            () -> new GoblinShieldItem(new Item.Properties().durability(400)));
    // Dano 6 | Velocidade 2.0
    public static final RegistryObject<Item> ADAGA_GOBLIN = ITEMS.register("adaga_goblin",
            () -> new SwordItem(ModTiers.GOBLIN, 5, -2.0F, new Item.Properties()));

    // ---------- Tier 2: Kobolds ----------
    public static final RegistryObject<Item> BOTAS_KOBOLD = ITEMS.register("botas_kobold",
            () -> new RaceArmorItem(ModArmorMaterials.KOBOLD, ArmorItem.Type.BOOTS, new Item.Properties(), "botas_kobold"));
    // Dano 8 | Velocidade 1.2
    public static final RegistryObject<Item> MARTELO_KOBOLD = ITEMS.register("martelo_kobold",
            () -> new PickaxeItem(ModTiers.KOBOLD, 7, -2.8F, new Item.Properties()));

    // ---------- Tier 3: Lizardfolk ----------
    public static final RegistryObject<Item> CALCAS_LIZARDFOLK = ITEMS.register("calcas_lizardfolk",
            () -> new RaceArmorItem(ModArmorMaterials.LIZARDFOLK, ArmorItem.Type.LEGGINGS, new Item.Properties(), "calcas_lizardfolk"));
    // Dano 8 | Velocidade 1.4
    public static final RegistryObject<Item> LANCA_LIZARDFOLK = ITEMS.register("lanca_lizardfolk",
            () -> new LizardSpearItem(ModTiers.LIZARDFOLK, 7, -2.6F, new Item.Properties()));

    // ---------- Tier 4: Anoes ----------
    public static final RegistryObject<Item> PEITORAL_ANAO = ITEMS.register("peitoral_anao",
            () -> new RaceArmorItem(ModArmorMaterials.ANAO, ArmorItem.Type.CHESTPLATE, new Item.Properties(), "peitoral_anao"));
    // Dano 9 | Velocidade 1.0
    public static final RegistryObject<Item> MACHADO_ANAO = ITEMS.register("machado_anao",
            () -> new AxeItem(ModTiers.ANAO, 8.0F, -3.0F, new Item.Properties()));

    // ---------- Tier 5: Elfos ----------
    public static final RegistryObject<Item> CAPACETE_ELFO = ITEMS.register("capacete_elfo",
            () -> new RaceArmorItem(ModArmorMaterials.ELFO, ArmorItem.Type.HELMET, new Item.Properties(), "capacete_elfo"));
    public static final RegistryObject<Item> ARCO_ELFO = ITEMS.register("arco_elfo",
            () -> new ElvenBowItem(new Item.Properties().durability(500)));

    // ---------- Armas das classes de guerreiros (tambem caem dos guerreiros) ----------
    public static final RegistryObject<Item> ADAGA_SERRILHADA = sword("adaga_serrilhada", ModTiers.GOBLIN, 4, -1.8F);
    public static final RegistryObject<Item> CLAVA_SUCATA = sword("clava_sucata", ModTiers.GOBLIN, 6, -3.0F);
    public static final RegistryObject<Item> CAJADO_OSSO = sword("cajado_osso", ModTiers.GOBLIN, 2, -2.4F);
    public static final RegistryObject<Item> ARCO_GOBLIN = bow("arco_goblin", 300);
    public static final RegistryObject<Item> LANCA_COBRE = ITEMS.register("lanca_cobre",
            () -> new LizardSpearItem(ModTiers.KOBOLD, 6, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> CAJADO_CRISTAL = sword("cajado_cristal", ModTiers.KOBOLD, 2, -2.4F);
    public static final RegistryObject<Item> ADAGA_KOBOLD = sword("adaga_kobold", ModTiers.KOBOLD, 4, -1.8F);
    public static final RegistryObject<Item> ZARABATANA = bow("zarabatana", 250);
    public static final RegistryObject<Item> CAJADO_TOTEM = sword("cajado_totem", ModTiers.LIZARDFOLK, 2, -2.4F);
    public static final RegistryObject<Item> MACA_CASCO = sword("maca_casco", ModTiers.LIZARDFOLK, 7, -3.0F);
    public static final RegistryObject<Item> BESTA_ANA = bow("besta_ana", 465);
    public static final RegistryObject<Item> MARTELO_FORJA = sword("martelo_forja", ModTiers.ANAO, 7, -3.0F);
    public static final RegistryObject<Item> MARTELO_GUERRA = sword("martelo_guerra", ModTiers.ANAO, 9, -3.2F);
    public static final RegistryObject<Item> ADAGA_ELFICA = sword("adaga_elfica", ModTiers.ELFO, 5, -1.8F);
    public static final RegistryObject<Item> ESPADA_ELFICA = sword("espada_elfica", ModTiers.ELFO, 7, -2.4F);
    public static final RegistryObject<Item> CAJADO_MAGO = sword("cajado_mago", ModTiers.ELFO, 2, -2.4F);

    // Tier 6: Orcs. Machado Orc: dano 9 | velocidade 0.95. Machado Duplo: dano 11 | velocidade 0.8
    public static final RegistryObject<Item> MACHADO_ORC = ITEMS.register("machado_orc",
            () -> new AxeItem(ModTiers.ORC, 8.0F, -3.05F, new Item.Properties()));
    public static final RegistryObject<Item> MACHADO_DUPLO = sword("machado_duplo", ModTiers.ORC, 10, -3.2F);
    public static final RegistryObject<Item> ARCO_ORC = bow("arco_orc", 600);
    public static final RegistryObject<Item> CAJADO_PRESAS = sword("cajado_presas", ModTiers.ORC, 3, -2.4F);

    // Tier 7: Mortos-vivos. Montante da Tumba: dano 11 | velocidade 1.1. Cutelo da Cripta: dano 7 | velocidade 2.0
    public static final RegistryObject<Item> ESPADA_TUMBA = sword("espada_tumba", ModTiers.MORTO, 10, -2.9F);
    public static final RegistryObject<Item> CUTELO_CRIPTA = sword("cutelo_cripta", ModTiers.MORTO, 6, -2.0F);
    public static final RegistryObject<Item> ARCO_OSSOS = bow("arco_ossos", 650);
    public static final RegistryObject<Item> CAJADO_ALMAS = sword("cajado_almas", ModTiers.MORTO, 3, -2.4F);

    // Tier 8: Exilados. Martelo de Prisma: dano 12 | velocidade 0.8. Lanca de Prisma: dano 9 | velocidade 1.4
    public static final RegistryObject<Item> MARTELO_PRISMA = sword("martelo_prisma", ModTiers.EXILADO, 11, -3.2F);
    public static final RegistryObject<Item> LANCA_PRISMA = ITEMS.register("lanca_prisma",
            () -> new LizardSpearItem(ModTiers.EXILADO, 8, -2.6F, new Item.Properties()));
    public static final RegistryObject<Item> ARCO_PRISMA = bow("arco_prisma", 750);
    public static final RegistryObject<Item> CAJADO_LUZ = sword("cajado_luz", ModTiers.EXILADO, 4, -2.4F);

    // ---------- Bosses da arena: material e armas ----------
    public static final RegistryObject<Item> ELO_MALDITO = ITEMS.register("elo_maldito",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    // Cutelo: dano 14 | velocidade 1.1. Gancho: dano 10 | velocidade 1.4, e o botao direito puxa o alvo
    public static final RegistryObject<Item> CUTELO_ACOUGUEIRO = ITEMS.register("cutelo_acougueiro",
            () -> new SwordItem(ModTiers.BOSS, 13, -2.9F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> GANCHO_ACOUGUEIRO = ITEMS.register("gancho_acougueiro",
            () -> new GanchoItem(ModTiers.BOSS, 9, -2.6F, new Item.Properties().fireResistant()));

    public static final RegistryObject<Item> LASCA_RUBRA = ITEMS.register("lasca_rubra",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    // Machado do Redemoinho: dano 16 | velocidade 0.9, botao direito gira. Machadinha: dano 11 | velocidade 1.6, botao direito provoca
    public static final RegistryObject<Item> MACHADO_REDEMOINHO = ITEMS.register("machado_redemoinho",
            () -> new MachadoRedemoinhoItem(ModTiers.BOSS, 15, -3.1F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> MACHADINHA_PROVOCADOR = ITEMS.register("machadinha_provocador",
            () -> new MachadinhaProvocadorItem(ModTiers.BOSS, 10, -2.4F, new Item.Properties().fireResistant()));

    public static final RegistryObject<Item> FRAGMENTO_LUNAR = ITEMS.register("fragmento_lunar",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    // Arco da Lua: a flecha doi mais quanto mais longe voa. Lanca do Luar: dano 12 | velocidade 1.4, botao direito salta
    public static final RegistryObject<Item> ARCO_LUNAR = ITEMS.register("arco_lunar",
            () -> new ArcoLunarItem(new Item.Properties().durability(1100).fireResistant()));
    public static final RegistryObject<Item> LANCA_LUAR = ITEMS.register("lanca_luar",
            () -> new LancaLuarItem(ModTiers.BOSS, 11, -2.6F, new Item.Properties().fireResistant()));

    public static final RegistryObject<Item> GARRA_ANCESTRAL = ITEMS.register("garra_ancestral",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE).fireResistant()));
    // Cajado do Urso: dano 9 | velocidade 1.6, botao direito chama um urso. Garras: dano 10 | velocidade 2.2, botao direito da furia
    public static final RegistryObject<Item> CAJADO_URSO = ITEMS.register("cajado_urso",
            () -> new CajadoUrsoItem(ModTiers.BOSS, 8, -2.4F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> GARRAS_URSO = ITEMS.register("garras_urso",
            () -> new GarrasUrsoItem(ModTiers.BOSS, 9, -1.8F, new Item.Properties().fireResistant()));

    public static final RegistryObject<Item> CORACAO_GELIDO = ITEMS.register("coracao_gelido",
            () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    // Cajado do Inverno: dano 11 | velocidade 1.6, botao direito lanca a esfera. Foice: dano 18 | velocidade 1.0, botao direito congela em volta
    public static final RegistryObject<Item> CAJADO_INVERNO = ITEMS.register("cajado_inverno",
            () -> new CajadoInvernoItem(ModTiers.BOSS, 10, -2.4F, new Item.Properties().fireResistant()));
    public static final RegistryObject<Item> FOICE_GEADA = ITEMS.register("foice_geada",
            () -> new FoiceGeadaItem(ModTiers.BOSS, 17, -3.0F, new Item.Properties().fireResistant()));

    // ---------- O Invoker ----------
    public static final RegistryObject<Item> TESTEMUNHO_LICH = ITEMS.register("testemunho_lich", com.povosdomundo.invocador.TestemunhoItem::new);
    public static final RegistryObject<Item> ORBE_QUAS = orbe("orbe_quas"), ORBE_WEX = orbe("orbe_wex"), ORBE_EXORT = orbe("orbe_exort");
    // Dano 13 | velocidade 1.6, botao direito solta a magia da orbe acesa
    public static final RegistryObject<Item> CAJADO_INVOCADOR = ITEMS.register("cajado_invocador",
            () -> new CajadoInvocadorItem(ModTiers.BOSS, 12, -2.4F, new Item.Properties().rarity(Rarity.EPIC).fireResistant()));

    // ---------- Material de cada povo, armaduras completas e bussolas ----------
    /** Cai dos guerreiros, e vendido pelos moradores e entra, junto com itens do jogo, em tudo o que se faz do povo. */
    public static final Map<Race, RegistryObject<Item>> MATERIAIS = new EnumMap<>(Race.class);
    /** As quatro pecas de cada povo. */
    public static final Map<Race, Map<ArmorItem.Type, RegistryObject<Item>>> PECAS = new EnumMap<>(Race.class);
    /** Aponta para a cidade mais proxima do povo. */
    public static final Map<Race, RegistryObject<Item>> BUSSOLAS = new EnumMap<>(Race.class);

    /** Vendida so a aliados do povo: chama um guerreiro para andar junto. Os mortos-vivos nao tem. */
    public static final Map<Race, RegistryObject<Item>> TROMPAS = new EnumMap<>(Race.class);
    public static final RegistryObject<Item> BANDEIRA_PAZ = ITEMS.register("bandeira_paz", BandeiraPazItem::new);
    public static final DeferredRegister<MobEffect> EFEITOS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, PovosDoMundo.MOD_ID);
    public static final RegistryObject<MobEffect> TREGUA = EFEITOS.register("tregua", BandeiraPazItem.Tregua::new);

    static {
        String[] materiais = {"sucata_torta", "escama_mina", "couro_escamado", "lingote_runico", "seda_elfica", "presa_guerra", "osso_maldito", "lasca_prisma"};
        for (Race r : Race.values()) {
            MATERIAIS.put(r, ITEMS.register(materiais[r.ordinal()], () -> new Item(new Item.Properties())));
        }
        Map<String, RegistryObject<Item>> antigas = Map.of("botas_kobold", BOTAS_KOBOLD, "calcas_lizardfolk", CALCAS_LIZARDFOLK,
                "peitoral_anao", PEITORAL_ANAO, "capacete_elfo", CAPACETE_ELFO);
        for (Race r : Race.values()) {
            Map<ArmorItem.Type, RegistryObject<Item>> conjunto = new EnumMap<>(ArmorItem.Type.class);
            for (ArmorItem.Type t : ArmorItem.Type.values()) {
                String id = switch (t) {
                    case HELMET -> "capacete_";
                    case CHESTPLATE -> "peitoral_";
                    case LEGGINGS -> "calcas_";
                    case BOOTS -> "botas_";
                } + r.name().toLowerCase(Locale.ROOT);
                conjunto.put(t, antigas.containsKey(id) ? antigas.get(id)
                        : ITEMS.register(id, () -> new RaceArmorItem(ModArmorMaterials.de(r), t, new Item.Properties(), id)));
            }
            PECAS.put(r, conjunto);
        }
        for (Race r : Race.values()) {
            BUSSOLAS.put(r, ITEMS.register("bussola_" + r.name().toLowerCase(Locale.ROOT), () -> new BussolaItem(r)));
        }
        for (Race r : Race.values()) {
            if (!r.hostil()) TROMPAS.put(r, ITEMS.register("trompa_" + r.name().toLowerCase(Locale.ROOT), () -> new TrompaPovoItem(r)));
        }
    }

    /** Arcos com animacao de puxar (registrados em ClientSetup). */
    public static final java.util.List<RegistryObject<Item>> BOWS = java.util.List.of(ARCO_GOBLIN, ZARABATANA, BESTA_ANA, ARCO_ORC, ARCO_OSSOS, ARCO_PRISMA, ARCO_LUNAR);

    // ---------- Ovos geradores dos moradores ----------
    public static final RegistryObject<Item> OVO_GOBLIN = ITEMS.register("ovo_goblin",
            () -> new ForgeSpawnEggItem(ModEntities.GOBLIN, 0x4E8A2E, 0x8B5A2B, new Item.Properties()));
    public static final RegistryObject<Item> OVO_KOBOLD = ITEMS.register("ovo_kobold",
            () -> new ForgeSpawnEggItem(ModEntities.KOBOLD, 0x714D78, 0xC66B2C, new Item.Properties()));
    public static final RegistryObject<Item> OVO_LIZARDFOLK = ITEMS.register("ovo_lizardfolk",
            () -> new ForgeSpawnEggItem(ModEntities.LIZARDFOLK, 0x357561, 0xDE7230, new Item.Properties()));
    public static final RegistryObject<Item> OVO_ANAO = ITEMS.register("ovo_anao",
            () -> new ForgeSpawnEggItem(ModEntities.ANAO, 0xA23032, 0xA2441E, new Item.Properties()));
    public static final RegistryObject<Item> OVO_ELFO = ITEMS.register("ovo_elfo",
            () -> new ForgeSpawnEggItem(ModEntities.ELFO, 0x50925E, 0xDCD2A8, new Item.Properties()));
    public static final RegistryObject<Item> OVO_ORC = ITEMS.register("ovo_orc",
            () -> new ForgeSpawnEggItem(ModEntities.ORC, 0x566B49, 0x7E2224, new Item.Properties()));

    public static final RegistryObject<Item> OVO_MORTO = ITEMS.register("ovo_morto",
            () -> new ForgeSpawnEggItem(ModEntities.MORTO, 0x7E8C7A, 0x3A2E4A, new Item.Properties()));

    public static final RegistryObject<Item> OVO_EXILADO = ITEMS.register("ovo_exilado",
            () -> new ForgeSpawnEggItem(ModEntities.EXILADO, 0x40508E, 0xD48CFF, new Item.Properties()));

    // Ovos dos guerreiros (um por classe)
    static {
        for (WarriorType w : WarriorType.values()) {
            ITEMS.register("ovo_" + w.id, () -> new ForgeSpawnEggItem(ModEntities.WARRIORS.get(w), w.eggBase, w.eggSpots,
                    new Item.Properties()));
        }
    }

    // Ovos dos campeoes
    static {
        for (com.povosdomundo.entity.ChampionType c : com.povosdomundo.entity.ChampionType.values()) {
            ITEMS.register("ovo_" + c.id, () -> new ForgeSpawnEggItem(ModEntities.CHAMPIONS.get(c), c.eggBase, c.eggSpots,
                    new Item.Properties()));
        }
    }

    // Ovos dos monstros selvagens
    public static final RegistryObject<Item> OVO_JAVALI = ITEMS.register("ovo_javali",
            () -> new ForgeSpawnEggItem(ModEntities.JAVALI, 0x5A3A22, 0xD8D0B8, new Item.Properties()));
    public static final RegistryObject<Item> OVO_ARANHA_CRISTAL = ITEMS.register("ovo_aranha_cristal",
            () -> new ForgeSpawnEggItem(ModEntities.ARANHA_CRISTAL, 0x3A3F4A, 0xB07CE8, new Item.Properties()));
    public static final RegistryObject<Item> OVO_CROCODILO = ITEMS.register("ovo_crocodilo",
            () -> new ForgeSpawnEggItem(ModEntities.CROCODILO, 0x2F6B4A, 0xD8C690, new Item.Properties()));
    public static final RegistryObject<Item> OVO_TROLL = ITEMS.register("ovo_troll",
            () -> new ForgeSpawnEggItem(ModEntities.TROLL, 0x3E5A8C, 0x4E8A2E, new Item.Properties()));
    public static final RegistryObject<Item> OVO_ENT = ITEMS.register("ovo_ent",
            () -> new ForgeSpawnEggItem(ModEntities.ENT, 0x4A3220, 0x8E5AC8, new Item.Properties()));

    public static final RegistryObject<Item> OVO_PUDGE = ITEMS.register("ovo_pudge",
            () -> new ForgeSpawnEggItem(ModEntities.PUDGE, 0x878C62, 0x942A34, new Item.Properties()));

    public static final RegistryObject<Item> OVO_AXE = ITEMS.register("ovo_axe",
            () -> new ForgeSpawnEggItem(ModEntities.AXE, 0xA53227, 0x181518, new Item.Properties()));

    public static final RegistryObject<Item> OVO_MIRANA = ITEMS.register("ovo_mirana",
            () -> new ForgeSpawnEggItem(ModEntities.MIRANA, 0xBECCE0, 0x40589A, new Item.Properties()));

    public static final RegistryObject<Item> OVO_LONE_DRUID = ITEMS.register("ovo_lone_druid",
            () -> new ForgeSpawnEggItem(ModEntities.LONE_DRUID, 0x4A2E1C, 0x3E7A3A, new Item.Properties()));

    public static final RegistryObject<Item> OVO_LICH = ITEMS.register("ovo_lich",
            () -> new ForgeSpawnEggItem(ModEntities.LICH, 0x241A4A, 0x7CCCE8, new Item.Properties()));

    public static final RegistryObject<Item> OVO_INVOCADOR = ITEMS.register("ovo_invocador",
            () -> new ForgeSpawnEggItem(ModEntities.INVOCADOR, 0xE8E4F0, 0x8A3AC8, new Item.Properties()));

    public static final RegistryObject<Item> OVO_JAVALI_GUERRA = ITEMS.register("ovo_javali_guerra",
            () -> new ForgeSpawnEggItem(ModEntities.JAVALI_GUERRA, 0x342822, 0xA23032, new Item.Properties()));

    public static final RegistryObject<Item> OVO_LOBO_GIGANTE = ITEMS.register("ovo_lobo_gigante",
            () -> new ForgeSpawnEggItem(ModEntities.LOBO_GIGANTE, 0x7A7A80, 0x204426, new Item.Properties()));

    public static final RegistryObject<Item> OVO_CERVO_REAL = ITEMS.register("ovo_cervo_real",
            () -> new ForgeSpawnEggItem(ModEntities.CERVO_REAL, 0x62421F, 0xCBC29E, new Item.Properties()));

    public static final RegistryObject<Item> OVO_CORCEL_OSSUDO = ITEMS.register("ovo_corcel_ossudo",
            () -> new ForgeSpawnEggItem(ModEntities.CORCEL_OSSUDO, 0xCBC29E, 0x1F9684, new Item.Properties()));

    public static final RegistryObject<Item> OVO_CROCODILO_GIGANTE = ITEMS.register("ovo_crocodilo_gigante",
            () -> new ForgeSpawnEggItem(ModEntities.CROCODILO_GIGANTE, 0x275A49, 0xDE7230, new Item.Properties()));

    public static final RegistryObject<Item> OVO_DRAGONETE = ITEMS.register("ovo_dragonete",
            () -> new ForgeSpawnEggItem(ModEntities.DRAGONETE, 0x68301E, 0xF29A50, new Item.Properties()));

    /** O ovo de verdade, que se acha e se choca; o de cima e o gerador do modo criativo. */
    public static final RegistryObject<Item> OVO_DE_DRAGONETE = ITEMS.register("ovo_de_dragonete",
            () -> new com.povosdomundo.item.OvoDragoneteItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    private static RegistryObject<Item> sword(String name, ModTiers tier, int damage, float speed) {
        return ITEMS.register(name, () -> new SwordItem(tier, damage, speed, new Item.Properties()));
    }

    private static RegistryObject<Item> bow(String name, int durability) {
        return ITEMS.register(name, () -> new BowItem(new Item.Properties().durability(durability)));
    }

    private static RegistryObject<Item> orbe(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties().rarity(Rarity.EPIC).fireResistant()));
    }

    private static RegistryObject<Item> emblem(String name) {
        return ITEMS.register(name, () -> new com.povosdomundo.item.EmblemaItem(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)));
    }

    private ModItems() {}
}
