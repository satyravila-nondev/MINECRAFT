package com.povosdomundo.reputacao;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** Os guerreiros que se contratam no quadro e nas tavernas, na secao "contratados" da config. */
public final class ContratadosConfig {

    public static IntValue PRECO_COMUM, PRECO_ELITE, MINUTOS, SOZINHO, EM_GRUPO;
    public static DoubleValue VIDA_COMUM, VIDA_ELITE, PUXA;

    public static void definir(ForgeConfigSpec.Builder b) {
        b.comment("Guerreiros pagos com Dobroes no quadro das cidades (comuns) e nas tavernas (elite)").push("contratados");
        PRECO_COMUM = b.comment("Dobroes por um guerreiro comum. So para Amigos do povo").defineInRange("preco_comum", 10, 0, 640);
        PRECO_ELITE = b.comment("Dobroes por um guerreiro de elite. So para Aliados do povo").defineInRange("preco_elite", 20, 0, 640);
        MINUTOS = b.comment("Quanto dura o contrato, em minutos de jogo com o dono conectado").defineInRange("minutos", 60, 1, 6000);
        SOZINHO = b.comment("Quantos por jogador, com um jogador so no mundo").defineInRange("limite_sozinho", 2, 0, 8);
        EM_GRUPO = b.comment("Quantos por jogador, com dois ou mais no mundo").defineInRange("limite_em_grupo", 1, 0, 8);
        VIDA_COMUM = b.comment("Vida do contratado comum, em vezes a de um guerreiro da mesma classe").defineInRange("vida_comum", 1.5D, 0.1D, 20.0D);
        VIDA_ELITE = b.defineInRange("vida_elite", 2.0D, 0.1D, 20.0D);
        PUXA = b.comment("Chance de um golpe do contratado fazer o Campeao ou boss virar para ele").defineInRange("chance_de_chamar_o_chefe", 0.35D, 0.0D, 1.0D);
        b.pop();
    }

    private ContratadosConfig() {}
}
