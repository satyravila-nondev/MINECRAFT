package com.povosdomundo.fera;

import com.povosdomundo.mata.Caca;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

/** Pele com o nome do bicho de quem saiu. O valor de base vai junto, para o quadro saber quanto pagar. */
public class PeleItem extends Item {

    private static final String BICHO = "Bicho", VALOR = "Valor";

    public PeleItem(Rarity raridade) {
        super(new Properties().rarity(raridade));
    }

    public static ItemStack de(Mob m, int nota) {
        ItemStack item = new ItemStack(Feras.PELES.get(nota).get());
        CompoundTag t = item.getOrCreateTag();
        t.putString(BICHO, String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(m.getType())));
        t.putDouble(VALOR, m instanceof Animal a && !Caca.selvagem(a) ? 0.0D : Math.round(Feras.valor(m) * 10.0D) / 10.0D);      // bicho de criacao nao vale nada no quadro
        return item;
    }

    public static double valor(ItemStack item) {
        return item.hasTag() ? item.getTag().getDouble(VALOR) : 0.8D;
    }

    @Override
    public Component getName(ItemStack item) {
        EntityType<?> tipo = item.hasTag() ? ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(item.getTag().getString(BICHO))) : null;
        return tipo == null ? super.getName(item) : Component.translatable(this.getDescriptionId() + ".de", tipo.getDescription());
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        linhas.add(Feras.texto("quadro.leve").withStyle(ChatFormatting.DARK_GREEN));
    }
}
