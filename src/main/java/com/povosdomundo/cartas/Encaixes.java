package com.povosdomundo.cartas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Le e grava, no NBT da arma, a raridade e as cartas encaixadas. */
public final class Encaixes {

    /** Armas que aceitam cartas (data/povosdomundo/tags/items/armas_com_encaixe.json). */
    public static final TagKey<Item> ARMAS = ItemTags.create(new ResourceLocation(PovosDoMundo.MOD_ID, "armas_com_encaixe"));

    static final String NBT_RARIDADE = "PovosRaridade";
    static final String NBT_CARTAS = "PovosCartas";

    /** aceita = a carta entrou; devolvida = carta mais fraca que estava no lugar (ou vazio). */
    public record Resultado(boolean aceita, ItemStack devolvida) {
        static final Resultado RECUSADA = new Resultado(false, ItemStack.EMPTY);
    }

    public static boolean aceitaCartas(ItemStack arma) {
        return !arma.isEmpty() && arma.is(ARMAS);
    }

    public static RaridadeArma raridade(ItemStack arma) {
        CompoundTag tag = arma.getTag();
        int r = tag == null ? 0 : tag.getInt(NBT_RARIDADE);
        return RaridadeArma.values()[Math.max(0, Math.min(r, RaridadeArma.values().length - 1))];
    }

    public static ItemStack comRaridade(ItemStack arma, RaridadeArma raridade) {
        if (raridade != RaridadeArma.COMUM) {
            arma.getOrCreateTag().putInt(NBT_RARIDADE, raridade.ordinal());
        }
        return arma;
    }

    public static List<CartaItem> cartas(ItemStack arma) {
        CompoundTag tag = arma.getTag();
        return tag == null || !tag.contains(NBT_CARTAS, Tag.TAG_LIST) ? List.of() : ler(tag.getList(NBT_CARTAS, Tag.TAG_STRING));
    }

    static List<CartaItem> ler(ListTag lista) {
        List<CartaItem> cartas = new ArrayList<>();
        for (int i = 0; i < lista.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(lista.getString(i));
            if (id != null && ForgeRegistries.ITEMS.getValue(id) instanceof CartaItem carta) {
                cartas.add(carta);
            }
        }
        return cartas;
    }

    static ListTag gravar(List<CartaItem> cartas) {
        ListTag lista = new ListTag();
        for (CartaItem c : cartas) {
            lista.add(StringTag.valueOf(String.valueOf(ForgeRegistries.ITEMS.getKey(c))));
        }
        return lista;
    }

    /**
     * Encaixa uma carta. Se ja houver outra do mesmo atributo, so troca por uma de nivel maior
     * e devolve a antiga; caso contrario precisa de um encaixe vazio.
     */
    public static Resultado encaixar(ItemStack arma, CartaItem nova) {
        if (!aceitaCartas(arma)) return Resultado.RECUSADA;
        List<CartaItem> cartas = new ArrayList<>(cartas(arma));
        for (int i = 0; i < cartas.size(); i++) {
            CartaItem atual = cartas.get(i);
            if (atual.tipo().chave().equals(nova.tipo().chave())) {
                if (nova.nivel().ordinal() <= atual.nivel().ordinal()) return Resultado.RECUSADA;
                cartas.set(i, nova);
                arma.getOrCreateTag().put(NBT_CARTAS, gravar(cartas));
                return new Resultado(true, new ItemStack(atual));
            }
        }
        if (cartas.size() >= raridade(arma).encaixes()) return Resultado.RECUSADA;
        cartas.add(nova);
        arma.getOrCreateTag().put(NBT_CARTAS, gravar(cartas));
        return new Resultado(true, ItemStack.EMPTY);
    }

    /** Remove da arma a ultima carta encaixada e a devolve. */
    public static ItemStack retirarUltima(ItemStack arma) {
        List<CartaItem> cartas = new ArrayList<>(cartas(arma));
        if (cartas.isEmpty()) return ItemStack.EMPTY;
        CartaItem ultima = cartas.remove(cartas.size() - 1);
        if (cartas.isEmpty()) {
            arma.removeTagKey(NBT_CARTAS);
        } else {
            arma.getOrCreateTag().put(NBT_CARTAS, gravar(cartas));
        }
        return new ItemStack(ultima);
    }

    private Encaixes() {}
}
