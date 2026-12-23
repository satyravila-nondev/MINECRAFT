package com.povosdomundo.devorador;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** O bicho que cresce a cada refeicao, na secao "devorador" da config. */
public final class DevoradorConfig {

    public static IntValue APARECE_MINUTOS, REFEICOES, FOME_SEGUNDOS, CIDADE_ALCANCE, CIDADE_MINUTOS, BUCHO, MACA_MORTES, MACA_BONUS;
    public static DoubleValue VIDA, DANO;
    public static BooleanValue QUEBRA;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Devorador: nasce do tamanho de um cachorro e cresce com o que come").push("devorador");
        APARECE_MINUTOS = b.comment("De quantos em quantos minutos de mundo aberto pode surgir um filhote perto de um rebanho. 0 = nunca").defineInRange("aparece_minutos", 40, 0, 100000);
        REFEICOES = b.comment("Quantos bichos ele come para passar de cada estagio").defineInRange("refeicoes", 4, 1, 1000);
        FOME_SEGUNDOS = b.comment("Segundos de descanso entre uma refeicao e outra").defineInRange("fome_segundos", 40, 1, 36000);
        VIDA = b.comment("Multiplica a vida de todos os estagios (18, 45, 100, 200, 380)").defineInRange("vida", 1.0D, 0.1D, 100.0D);
        DANO = b.comment("Multiplica o dano de todos os estagios (3, 6, 9, 13, 18)").defineInRange("dano", 1.0D, 0.0D, 100.0D);
        QUEBRA = b.comment("Do quarto estagio em diante, derruba cercas e folhas no caminho (respeita mobGriefing)").define("quebra_cercas", true);
        CIDADE_ALCANCE = b.comment("Adulto, vai para a cidade mais proxima ate esta distancia. 0 = nao vai").defineInRange("cidade_alcance", 900, 0, 10000);
        CIDADE_MINUTOS = b.comment("Quanto tempo ele come na cidade antes de se fartar e sumir com o premio").defineInRange("cidade_minutos", 5, 1, 1000);
        BUCHO = b.comment("Bucho sem Fundo: quantos pontos de fome cabem").defineInRange("bucho", 600, 1, 100000);
        MACA_MORTES = b.comment("Maca de Dentes: a cada quantas mortes ela ganha 1 de dano").defineInRange("maca_mortes", 30, 1, 100000);
        MACA_BONUS = b.comment("Ate quanto de dano ela pode ganhar").defineInRange("maca_bonus", 4, 0, 100);
        b.pop();
    }

    private DevoradorConfig() {}
}
