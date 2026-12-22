package com.povosdomundo.forja;

import com.povosdomundo.cartas.Encaixes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;

import javax.annotation.Nullable;
import java.util.List;

/** Niveis de melhoria das armas e pecas do mod: 1 (como foi feita) a 5. O nivel fica no NBT, ao lado das cartas, e nada se perde ao subir. */
public final class Melhoria {

    public static final int MAXIMO = 5;
    static final String NBT_NIVEL = "PovosNivel";

    /** Um passo: quanto custa chegar a este nivel e o total que ele da. escudo = durabilidade a mais. */
    public record Nivel(int numero, Item minerio, int quantos, Item apoio, int quantosApoio, double dano, double armadura, double escudo) {}

    public static final List<Nivel> NIVEIS = List.of(
            new Nivel(2, Items.IRON_INGOT, 5, Items.COAL, 5, 0.10D, 0.5D, 0.25D),
            new Nivel(3, Items.GOLD_INGOT, 5, Items.REDSTONE, 10, 0.20D, 1.0D, 0.50D),
            new Nivel(4, Items.DIAMOND, 5, Items.LAPIS_LAZULI, 10, 0.35D, 1.5D, 0.75D),
            new Nivel(5, Items.NETHERITE_INGOT, 1, Items.DIAMOND, 5, 0.50D, 2.0D, 1.00D));

    public static boolean aceita(ItemStack item) {
        return Encaixes.aceitaCartas(item);
    }

    public static int nivel(ItemStack item) {
        CompoundTag tag = item.getTag();
        return tag == null ? 1 : Math.max(1, Math.min(MAXIMO, tag.getInt(NBT_NIVEL)));
    }

    public static ItemStack comNivel(ItemStack item, int nivel) {
        item.getOrCreateTag().putInt(NBT_NIVEL, nivel);
        return item;
    }

    /** O que o item ja ganhou, ou nulo no nivel 1. */
    @Nullable
    public static Nivel atual(ItemStack item) {
        int n = nivel(item);
        return n == 1 ? null : NIVEIS.get(n - 2);
    }

    /** O passo seguinte, ou nulo se o item nao melhora mais. */
    @Nullable
    public static Nivel proximo(ItemStack item) {
        int n = nivel(item);
        return !aceita(item) || n == MAXIMO ? null : NIVEIS.get(n - 1);
    }

    /** Por quanto multiplicar o dano desta arma: 1 no nivel 1, 1,5 no nivel 5. */
    public static double fatorDeDano(ItemStack arma) {
        Nivel n = atual(arma);
        return n == null || Encaixes.ehPeca(arma) ? 1.0D : 1.0D + n.dano();
    }

    public static boolean escudo(ItemStack item) {
        return item.getItem() instanceof ShieldItem;
    }

    private Melhoria() {}
}
