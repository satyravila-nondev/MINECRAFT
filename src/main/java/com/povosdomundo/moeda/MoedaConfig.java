package com.povosdomundo.moeda;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** De onde sai o Dobrao, na secao "moeda" da config. */
public final class MoedaConfig {

    public static DoubleValue CHANCE_JOGO, CHANCE_MOD;
    public static IntValue POR_DIA, COMPRAS_DIA;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Dobrao, a moeda dos povos").push("moeda");
        CHANCE_JOGO = b.comment("Chance de um monstro do proprio jogo deixar um dobrao. Os que saem de gerador nunca deixam").defineInRange("chance_em_monstro_do_jogo", 0.25D, 0.0D, 1.0D);
        CHANCE_MOD = b.comment("Chance de um guerreiro ou monstro do mod deixar dobroes").defineInRange("chance_monstro_do_mod", 0.40D, 0.0D, 1.0D);
        POR_DIA = b.comment("Quantos inimigos comuns por dia do jogo deixam moeda para cada jogador. Alfas, Campeoes e bosses nao contam").defineInRange("quedas_por_dia", 24, 0, 10000);
        COMPRAS_DIA = b.comment("Quantas vezes por dia cada morador compra a mesma coisa do jogador").defineInRange("compras_por_dia", 3, 1, 64);
        b.pop();
    }

    private MoedaConfig() {}
}
