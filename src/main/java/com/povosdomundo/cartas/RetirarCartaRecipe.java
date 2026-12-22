package com.povosdomundo.cartas;

import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

/** Arma com cartas + tesoura = devolve a ultima carta. A arma e a tesoura continuam na bancada. */
public class RetirarCartaRecipe extends CustomRecipe {

    public RetirarCartaRecipe(ResourceLocation id, CraftingBookCategory category) {
        super(id, category);
    }

    @Override
    public boolean matches(CraftingContainer grade, Level level) {
        int armas = 0, tesouras = 0;
        for (int i = 0; i < grade.getContainerSize(); i++) {
            ItemStack s = grade.getItem(i);
            if (s.isEmpty()) continue;
            if (s.is(Items.SHEARS)) tesouras++;
            else if (Encaixes.aceitaCartas(s) && !Encaixes.cartas(s).isEmpty()) armas++;
            else return false;
        }
        return armas == 1 && tesouras == 1;
    }

    @Override
    public ItemStack assemble(CraftingContainer grade, RegistryAccess access) {
        for (int i = 0; i < grade.getContainerSize(); i++) {
            ItemStack s = grade.getItem(i);
            if (Encaixes.aceitaCartas(s)) return Encaixes.retirarUltima(s.copy());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer grade) {
        NonNullList<ItemStack> sobra = NonNullList.withSize(grade.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < sobra.size(); i++) {
            ItemStack s = grade.getItem(i).copy();
            if (s.is(Items.SHEARS)) {
                if (!s.hurt(1, RandomSource.create(), null)) sobra.set(i, s);
            } else if (Encaixes.aceitaCartas(s)) {
                Encaixes.retirarUltima(s);
                sobra.set(i, s);
            }
        }
        return sobra;
    }

    @Override
    public boolean canCraftInDimensions(int largura, int altura) {
        return largura * altura >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Cartas.RETIRAR_CARTA.get();
    }
}
