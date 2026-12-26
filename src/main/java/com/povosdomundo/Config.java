package com.povosdomundo;

import com.povosdomundo.guerra.Aliancas;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * Valores ajustaveis sem recompilar.
 * Arquivo gerado no jogo: config/povosdomundo-common.toml
 */
public final class Config {

    public static final ForgeConfigSpec SPEC;

    // Bonus de set
    public static final ForgeConfigSpec.IntValue SET2_REGEN_INTERVAL_TICKS;
    public static final ForgeConfigSpec.IntValue SET2_OUT_OF_COMBAT_TICKS;
    public static final ForgeConfigSpec.DoubleValue SET3_EXTRA_HEALTH;
    public static final ForgeConfigSpec.DoubleValue SET4_EXTRA_TOUGHNESS;
    public static final ForgeConfigSpec.DoubleValue SET5_PROC_CHANCE;
    public static final ForgeConfigSpec.IntValue SET5_EFFECT_TICKS;

    // Pecas
    public static final ForgeConfigSpec.DoubleValue SHIELD_REFLECT_RATIO;
    public static final ForgeConfigSpec.DoubleValue KOBOLD_BOOTS_SPEED;

    // Armas
    public static final ForgeConfigSpec.DoubleValue DAGGER_BACKSTAB_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue HAMMER_STUN_CHANCE;
    public static final ForgeConfigSpec.IntValue HAMMER_STUN_TICKS;
    public static final ForgeConfigSpec.DoubleValue SPEAR_EXTRA_REACH;
    public static final ForgeConfigSpec.IntValue SPEAR_POISON_TICKS;
    public static final ForgeConfigSpec.DoubleValue AXE_ARMOR_PIERCE_RATIO;
    public static final ForgeConfigSpec.DoubleValue AXE_ARMOR_PIERCE_MAX;
    public static final ForgeConfigSpec.IntValue BOW_PIERCE_LEVEL;

    // Lutas
    public static final ForgeConfigSpec.DoubleValue HEALTH_PER_EXTRA_PLAYER;

    // Guerreiros
    public static final ForgeConfigSpec.BooleanValue WARRIORS_ATTACK_PLAYERS;

    public static final ForgeConfigSpec.IntValue ORC_PATROL_MINUTES;

    // Aliancas, invasoes e hordas
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ALLIES;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> ENEMIES;
    public static final ForgeConfigSpec.IntValue INVASION_MINUTES;
    public static final ForgeConfigSpec.IntValue INVASION_WAVES;
    public static final ForgeConfigSpec.IntValue HORDE_MINUTES;
    public static final ForgeConfigSpec.BooleanValue WAR_NEEDS_CHAMPION;

    // Guia e missoes
    public static final ForgeConfigSpec.BooleanValue GUIDE_ON_FIRST_JOIN;
    public static final ForgeConfigSpec.BooleanValue FTB_QUESTS_CHAPTER;

    // Tela inicial
    public static final ForgeConfigSpec.BooleanValue TITLE_SCREEN;

    static {
        ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();

        b.push("bonus_de_set");
        SET2_REGEN_INTERVAL_TICKS = b.comment("2 racas: intervalo (ticks) entre cada meio coracao regenerado. 20 ticks = 1 s")
                .defineInRange("regen_intervalo_ticks", 100, 20, 1200);
        SET2_OUT_OF_COMBAT_TICKS = b.comment("2 racas: tempo sem levar dano (ticks) para comecar a regenerar")
                .defineInRange("fora_de_combate_ticks", 200, 0, 2400);
        SET3_EXTRA_HEALTH = b.comment("3 racas: vida maxima extra (2.0 = 1 coracao)")
                .defineInRange("vida_extra", 4.0, 0.0, 40.0);
        SET4_EXTRA_TOUGHNESS = b.comment("4 racas: resistencia da armadura (toughness) extra")
                .defineInRange("toughness_extra", 2.0, 0.0, 20.0);
        SET5_PROC_CHANCE = b.comment("5 racas: chance (0-1) de aplicar um efeito de raca ao atacar")
                .defineInRange("bencao_chance", 0.10, 0.0, 1.0);
        SET5_EFFECT_TICKS = b.comment("5 racas: duracao do efeito aplicado (ticks)")
                .defineInRange("bencao_duracao_ticks", 60, 1, 1200);
        b.pop();

        b.push("pecas");
        SHIELD_REFLECT_RATIO = b.comment("Escudo Goblin: fracao do dano bloqueado devolvida ao atacante corpo a corpo")
                .defineInRange("escudo_reflexo", 0.25, 0.0, 2.0);
        KOBOLD_BOOTS_SPEED = b.comment("Botas Kobold: bonus de velocidade (0.10 = +10%)")
                .defineInRange("botas_velocidade", 0.10, 0.0, 1.0);
        b.pop();

        b.push("armas");
        DAGGER_BACKSTAB_MULTIPLIER = b.comment("Adaga Goblin: multiplicador de dano ao atacar pelas costas")
                .defineInRange("adaga_multiplicador_costas", 1.5, 1.0, 5.0);
        HAMMER_STUN_CHANCE = b.comment("Martelo-picareta Kobold: chance de atordoar")
                .defineInRange("martelo_chance_atordoar", 0.20, 0.0, 1.0);
        HAMMER_STUN_TICKS = b.comment("Martelo-picareta Kobold: duracao do atordoamento (ticks)")
                .defineInRange("martelo_atordoar_ticks", 20, 1, 200);
        SPEAR_EXTRA_REACH = b.comment("Lanca Lizardfolk: alcance extra (blocos)")
                .defineInRange("lanca_alcance_extra", 1.0, 0.0, 5.0);
        SPEAR_POISON_TICKS = b.comment("Lanca Lizardfolk: duracao do veneno no alvo (ticks)")
                .defineInRange("lanca_veneno_ticks", 60, 0, 600);
        AXE_ARMOR_PIERCE_RATIO = b.comment("Machado runico Anao: dano extra por ponto de armadura do alvo")
                .defineInRange("machado_perfuracao_por_armadura", 0.15, 0.0, 1.0);
        AXE_ARMOR_PIERCE_MAX = b.comment("Machado runico Anao: limite do dano extra")
                .defineInRange("machado_perfuracao_max", 3.0, 0.0, 20.0);
        BOW_PIERCE_LEVEL = b.comment("Arco elfico: quantos inimigos extras a flecha atravessa")
                .defineInRange("arco_perfuracao", 2, 0, 10);
        b.pop();

        b.push("guerreiros");
        WARRIORS_ATTACK_PLAYERS = b.comment("Se true, os guerreiros das racas atacam jogadores. Padrao: so defendem e revidam")
                .define("guerreiros_atacam_jogador", false);
        ORC_PATROL_MINUTES = b.comment("Patrulhas de orcs montados: em media, uma a cada tantos minutos na savana e nas badlands. 0 = nenhuma")
                .defineInRange("patrulha_orc_minutos", 6, 0, 1000);
        b.pop();

        b.push("lutas");
        HEALTH_PER_EXTRA_PLAYER = b.comment("Quanto a vida de Campeoes e bosses aumenta para cada jogador alem do primeiro na luta. 0.6 = 60% a mais com dois. 0 = nada")
                .defineInRange("vida_por_jogador_a_mais", 0.6D, 0.0D, 5.0D);
        b.pop();

        b.push("guerra");
        ALLIES = b.comment("Povos amigos, em pares. Ajudam uns aos outros nas brigas e mandam reforco nas invasoes.",
                        "Nomes: goblin, kobold, lizardfolk, anao, elfo, orc, exilado. Os mortos-vivos sao inimigos de todos")
                .defineList("amigos", Aliancas.AMIGOS, par -> Aliancas.ler(par) != null);
        ENEMIES = b.comment("Povos inimigos, em pares. Os guerreiros se atacam ao se ver e um povo invade a cidade do outro")
                .defineList("inimigos", Aliancas.INIMIGOS, par -> Aliancas.ler(par) != null);
        INVASION_MINUTES = b.comment("Invasoes: em media, uma a cada tantos minutos dentro de uma cidade. 0 = nenhuma")
                .defineInRange("invasao_minutos", 40, 0, 10000);
        INVASION_WAVES = b.comment("Quantas ondas tem uma invasao. A ultima vem com um capitao")
                .defineInRange("invasao_ondas", 3, 1, 10);
        HORDE_MINUTES = b.comment("Hordas de mortos-vivos: em media, uma a cada tantos minutos na superficie e longe das cidades, sempre a noite. 0 = nenhuma")
                .defineInRange("horda_minutos", 30, 0, 10000);
        WAR_NEEDS_CHAMPION = b.comment("Invasoes e hordas so acontecem com quem ja venceu algum Campeao")
                .define("so_depois_do_primeiro_campeao", true);
        b.pop();

        com.povosdomundo.reputacao.ReputacaoConfig.definir(b);
        com.povosdomundo.reputacao.ContratadosConfig.definir(b);
        com.povosdomundo.vila.VilaConfig.definir(b);
        com.povosdomundo.assobio.AssobioConfig.definir(b);
        com.povosdomundo.alfa.AlfaConfig.definir(b);
        com.povosdomundo.covil.CovilConfig.definir(b);
        com.povosdomundo.ferramentas.FerramentasConfig.definir(b);
        com.povosdomundo.mata.MataConfig.definir(b);
        com.povosdomundo.fera.FerasConfig.definir(b);
        com.povosdomundo.bicho.BichosConfig.definir(b);
        com.povosdomundo.moeda.MoedaConfig.definir(b);
        com.povosdomundo.devorador.DevoradorConfig.definir(b);
        com.povosdomundo.contrato.ContratoConfig.definir(b);
        com.povosdomundo.rival.RivalConfig.definir(b);

        b.push("guia");
        GUIDE_ON_FIRST_JOIN = b.comment("Entregar o Livro dos Povos na primeira vez que o jogador entra no mundo")
                .define("entregar_livro_ao_entrar", true);
        FTB_QUESTS_CHAPTER = b.comment("Se o FTB Quests estiver instalado, adicionar o capitulo de missoes do mod (uma unica vez)")
                .define("adicionar_missoes_ftb_quests", true);
        b.pop();

        b.push("inicio");
        TITLE_SCREEN = b.comment("Tela inicial com o fundo e o letreiro do mod. false = a do Minecraft")
                .define("tela_do_mod", true);
        b.pop();

        SPEC = b.build();
    }

    private Config() {}
}
