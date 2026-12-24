package com.povosdomundo.entity;

// ARQUIVO GERADO por tools/arte/gerar_arte.py (fichas em tools/arte/classes.py)

/** Classes de guerreiros: atributos, tamanho e cores do ovo. */
public enum WarriorType {
    GOBLIN_SAQUEADOR("goblin_saqueador", Race.GOBLIN, 20.0D, 3.0D, 0.36D, 1.0D, 0.5F, 1.3F, 0.78F, 0x578533, 0xA23032, "povosdomundo:adaga_serrilhada", Style.MELEE, ""),
    GOBLIN_ARQUEIRO("goblin_arqueiro", Race.GOBLIN, 18.0D, 3.0D, 0.33D, 0.0D, 0.5F, 1.3F, 0.78F, 0x578533, 0x204426, "povosdomundo:arco_goblin", Style.BOW, ""),
    GOBLIN_XAMA("goblin_xama", Race.GOBLIN, 22.0D, 5.0D, 0.28D, 1.0D, 0.5F, 1.3F, 0.78F, 0x578533, 0xEBE5C8, "povosdomundo:cajado_osso", Style.MAGIC, "poison"),
    GOBLIN_BRUTO("goblin_bruto", Race.GOBLIN, 40.0D, 6.0D, 0.25D, 6.0D, 0.7F, 1.5F, 0.98F, 0x578533, 0x687867, "povosdomundo:clava_sucata", Style.MELEE, ""),
    KOBOLD_LANCEIRO("kobold_lanceiro", Race.KOBOLD, 22.0D, 2.0D, 0.3D, 3.0D, 0.5F, 1.2F, 0.8F, 0x714D78, 0xC66B2C, "povosdomundo:lanca_cobre", Style.MELEE, ""),
    KOBOLD_SAPADOR("kobold_sapador", Race.KOBOLD, 18.0D, 4.0D, 0.32D, 1.0D, 0.5F, 1.2F, 0.8F, 0x3D5A82, 0xC24646, "povosdomundo:martelo_kobold", Style.MAGIC, "harming"),
    KOBOLD_XAMA("kobold_xama", Race.KOBOLD, 20.0D, 5.0D, 0.28D, 1.0D, 0.5F, 1.2F, 0.8F, 0x714D78, 0xCFB0F4, "povosdomundo:cajado_cristal", Style.MAGIC, "weakness"),
    KOBOLD_BATEDOR("kobold_batedor", Race.KOBOLD, 16.0D, 2.0D, 0.4D, 0.0D, 0.5F, 1.2F, 0.8F, 0x86452A, 0xA23032, "povosdomundo:adaga_kobold", Style.MELEE, ""),
    LIZARDFOLK_LANCEIRO("lizardfolk_lanceiro", Race.LIZARDFOLK, 30.0D, 4.0D, 0.3D, 4.0D, 0.7F, 1.95F, 0.95F, 0x357561, 0xCBC29E, "povosdomundo:lanca_lizardfolk", Style.MELEE, ""),
    LIZARDFOLK_CACADOR("lizardfolk_cacador", Race.LIZARDFOLK, 24.0D, 4.0D, 0.33D, 1.0D, 0.7F, 1.95F, 0.95F, 0x357561, 0x306C22, "povosdomundo:zarabatana", Style.BOW, ""),
    LIZARDFOLK_XAMA("lizardfolk_xama", Race.LIZARDFOLK, 26.0D, 5.0D, 0.28D, 2.0D, 0.7F, 1.95F, 0.95F, 0x357561, 0xC8402A, "povosdomundo:cajado_totem", Style.MAGIC, "poison"),
    LIZARDFOLK_ESCUDEIRO("lizardfolk_escudeiro", Race.LIZARDFOLK, 36.0D, 3.0D, 0.26D, 8.0D, 0.7F, 1.95F, 0.95F, 0x357561, 0x2B7B69, "povosdomundo:maca_casco", Style.MELEE, ""),
    ANAO_GUERREIRO("anao_guerreiro", Race.ANAO, 40.0D, 5.0D, 0.24D, 8.0D, 0.7F, 1.4F, 0.88F, 0xA23032, 0x9AA3B0, "povosdomundo:machado_anao", Style.MELEE, ""),
    ANAO_BESTEIRO("anao_besteiro", Race.ANAO, 28.0D, 5.0D, 0.27D, 3.0D, 0.7F, 1.4F, 0.88F, 0x50925E, 0x62421F, "povosdomundo:besta_ana", Style.BOW, ""),
    ANAO_FERREIRO("anao_ferreiro", Race.ANAO, 34.0D, 4.0D, 0.25D, 4.0D, 0.7F, 1.4F, 0.88F, 0xA23032, 0xE08E43, "povosdomundo:martelo_forja", Style.MELEE, ""),
    ANAO_GUARDA("anao_guarda", Race.ANAO, 38.0D, 4.0D, 0.25D, 7.0D, 0.7F, 1.4F, 0.88F, 0x3D5A82, 0xEEC54C, "povosdomundo:martelo_guerra", Style.MELEE, ""),
    ELFO_ARQUEIRO("elfo_arqueiro", Race.ELFO, 24.0D, 4.0D, 0.32D, 2.0D, 0.55F, 1.95F, 0.95F, 0x50925E, 0x2C5A32, "povosdomundo:arco_elfo", Style.BOW, ""),
    ELFO_DUELISTA("elfo_duelista", Race.ELFO, 22.0D, 4.0D, 0.38D, 1.0D, 0.55F, 1.95F, 0.95F, 0x583484, 0x1E1030, "povosdomundo:adaga_elfica", Style.MELEE, ""),
    ELFO_GUARDIAO("elfo_guardiao", Race.ELFO, 34.0D, 4.0D, 0.3D, 7.0D, 0.55F, 1.95F, 0.95F, 0x50925E, 0xBAC3CB, "povosdomundo:espada_elfica", Style.MELEE, ""),
    ELFO_MAGO("elfo_mago", Race.ELFO, 22.0D, 6.0D, 0.28D, 1.0D, 0.55F, 1.95F, 0.95F, 0x583484, 0xEEC54C, "povosdomundo:cajado_mago", Style.MAGIC, "slowness"),
    ORC_GUERREIRO("orc_guerreiro", Race.ORC, 44.0D, 8.0D, 0.27D, 8.0D, 0.8F, 2.0F, 1.02F, 0x566B49, 0x604A40, "povosdomundo:machado_orc", Style.MELEE, ""),
    ORC_BERSERKER("orc_berserker", Race.ORC, 40.0D, 9.0D, 0.33D, 2.0D, 0.85F, 2.1F, 1.06F, 0x566B49, 0xA23032, "povosdomundo:machado_duplo", Style.MELEE, ""),
    ORC_CACADOR("orc_cacador", Race.ORC, 30.0D, 5.0D, 0.32D, 3.0D, 0.8F, 2.0F, 1.02F, 0x566B49, 0x62421F, "povosdomundo:arco_orc", Style.BOW, ""),
    ORC_XAMA("orc_xama", Race.ORC, 32.0D, 6.0D, 0.28D, 2.0D, 0.8F, 2.0F, 1.02F, 0x566B49, 0x35BDD2, "povosdomundo:cajado_presas", Style.MAGIC, "harming"),
    MORTO_CAVALEIRO("morto_cavaleiro", Race.MORTO, 40.0D, 7.0D, 0.24D, 11.0D, 0.65F, 2.05F, 1.05F, 0x355148, 0x45CDB0, "povosdomundo:espada_tumba", Style.MELEE, ""),
    MORTO_CARNICAL("morto_carnical", Race.MORTO, 24.0D, 5.0D, 0.36D, 0.0D, 0.6F, 1.8F, 0.95F, 0x5C6B62, 0x7E2224, "povosdomundo:cutelo_cripta", Style.MELEE, ""),
    MORTO_ARQUEIRO("morto_arqueiro", Race.MORTO, 24.0D, 5.0D, 0.29D, 2.0D, 0.6F, 1.95F, 1.0F, 0xC9C2A6, 0x352E44, "povosdomundo:arco_ossos", Style.BOW, ""),
    MORTO_NECROMANTE("morto_necromante", Race.MORTO, 34.0D, 6.0D, 0.27D, 3.0D, 0.6F, 1.95F, 1.0F, 0x352E44, 0x8DF2D3, "povosdomundo:cajado_almas", Style.MAGIC, "harming"),
    EXILADO_VINDICANTE("exilado_vindicante", Race.EXILADO, 60.0D, 10.0D, 0.25D, 12.0D, 0.85F, 2.25F, 1.12F, 0x5A6DB0, 0xEEC54C, "povosdomundo:martelo_prisma", Style.MELEE, ""),
    EXILADO_SENTINELA("exilado_sentinela", Race.EXILADO, 46.0D, 8.0D, 0.3D, 8.0D, 0.75F, 2.15F, 1.08F, 0x98AECB, 0xD48CFF, "povosdomundo:lanca_prisma", Style.MELEE, ""),
    EXILADO_CACADOR("exilado_cacador", Race.EXILADO, 38.0D, 8.0D, 0.31D, 4.0D, 0.75F, 2.15F, 1.08F, 0x33548E, 0xE6E4DE, "povosdomundo:arco_prisma", Style.BOW, ""),
    EXILADO_CURANDEIRO("exilado_curandeiro", Race.EXILADO, 42.0D, 7.0D, 0.28D, 5.0D, 0.75F, 2.15F, 1.08F, 0xE6E4DE, 0xFFD65A, "povosdomundo:cajado_luz", Style.MAGIC, "weakness");

    public final String id;
    public final Race race;
    public final double health, damage, speed, armor;
    public final float width, height, scale;
    public final int eggBase, eggSpots;
    public final String weapon;
    public final Style style;
    public final String potion;

    public enum Style { MELEE, BOW, MAGIC }

    WarriorType(String id, Race race, double health, double damage, double speed, double armor,
                float width, float height, float scale, int eggBase, int eggSpots,
                String weapon, Style style, String potion) {
        this.weapon = weapon;
        this.style = style;
        this.potion = potion;
        this.id = id;
        this.race = race;
        this.health = health;
        this.damage = damage;
        this.speed = speed;
        this.armor = armor;
        this.width = width;
        this.height = height;
        this.scale = scale;
        this.eggBase = eggBase;
        this.eggSpots = eggSpots;
    }
}
