package com.povosdomundo.entity;

/**
 * Campeoes: chefes de cada cidade. Usam o visual de uma classe de guerreiro, maiores,
 * com barra de chefe, golpe sismico e o Emblema da raca como drop garantido.
 * Vida cresce com o tier (T1 goblin ... T8 exilado) para manter a progressao.
 */
public enum ChampionType {
    CAMPEAO_GOBLIN("campeao_goblin", WarriorType.GOBLIN_BRUTO, 1, 120.0D, 9.0D, 6.0D, 0x4E8A2E, 0xC9A227),
    CAMPEAO_KOBOLD("campeao_kobold", WarriorType.KOBOLD_LANCEIRO, 2, 150.0D, 10.0D, 8.0D, 0x714D78, 0xC9A227),
    CAMPEAO_LIZARDFOLK("campeao_lizardfolk", WarriorType.LIZARDFOLK_ESCUDEIRO, 3, 190.0D, 12.0D, 10.0D, 0x357561, 0xC9A227),
    CAMPEAO_ANAO("campeao_anao", WarriorType.ANAO_GUERREIRO, 4, 230.0D, 14.0D, 14.0D, 0xA23032, 0xC9A227),
    CAMPEAO_ELFO("campeao_elfo", WarriorType.ELFO_GUARDIAO, 5, 260.0D, 15.0D, 12.0D, 0x50925E, 0xC9A227),
    CAMPEAO_ORC("campeao_orc", WarriorType.ORC_BERSERKER, 6, 300.0D, 17.0D, 10.0D, 0x566B49, 0xC9A227),
    CAMPEAO_MORTO("campeao_morto", WarriorType.MORTO_CAVALEIRO, 7, 340.0D, 18.0D, 12.0D, 0x4A5A58, 0xC9A227),
    CAMPEAO_EXILADO("campeao_exilado", WarriorType.EXILADO_VINDICANTE, 8, 400.0D, 20.0D, 14.0D, 0x5A6DB0, 0xC9A227);

    public static final float SCALE = 1.35F;

    public final String id;
    public final WarriorType base;
    public final int tier;
    public final double health, damage, armor;
    public final int eggBase, eggSpots;

    ChampionType(String id, WarriorType base, int tier, double health, double damage, double armor, int eggBase, int eggSpots) {
        this.id = id;
        this.base = base;
        this.tier = tier;
        this.health = health;
        this.damage = damage;
        this.armor = armor;
        this.eggBase = eggBase;
        this.eggSpots = eggSpots;
    }
}
