package com.povosdomundo.vila;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

import java.util.Locale;

/** O nivel do construtor de cada povo. Cada esquadro abre o tamanho de obra de mesma ordem e soma uma vez a velocidade. O item so existe na mao dele. */
public enum Esquadro {
    FERRO, OURO, DIAMANTE;

    private RegistryObject<Item> item;

    static void registrar() {
        for (Esquadro e : values()) e.item = MarcoBlock.ITENS.register("esquadro_" + e.id(), () -> new Item(new Item.Properties().stacksTo(1)));
    }

    private String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public ItemStack pilha() {
        return new ItemStack(item.get());
    }

    public Component nome() {
        return Component.translatable("item.povosdomundo.esquadro_" + id());
    }

    public boolean faz(Construcao c) {
        return c.tamanho.ordinal() <= ordinal();
    }

    /** O primeiro que faz esta obra. */
    public static Esquadro para(Construcao c) {
        return values()[c.tamanho.ordinal()];
    }

    public boolean ultimo() {
        return this == DIAMANTE;
    }

    public Esquadro proximo() {
        return ultimo() ? this : values()[ordinal() + 1];
    }

    /** Dobroes para chegar a este, vindo do anterior. */
    public int preco() {
        return this == FERRO ? 0 : (this == OURO ? VilaConfig.OURO : VilaConfig.DIAMANTE).get();
    }

    public int blocosPorSegundo() {
        return VilaConfig.BLOCOS_POR_SEGUNDO.get() * (ordinal() + 1);
    }

    static Esquadro ler(String nome) {
        for (Esquadro e : values()) if (e.name().equals(nome)) return e;
        return FERRO;
    }
}
