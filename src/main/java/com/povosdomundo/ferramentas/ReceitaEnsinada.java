package com.povosdomundo.ferramentas;

import com.google.gson.JsonObject;
import com.povosdomundo.entity.Race;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.Locale;

/** Receita comum de bancada, mas que so da certo na mao de quem aprendeu com o povo. */
public class ReceitaEnsinada extends ShapedRecipe {

    private final Race povo;

    private ReceitaEnsinada(ShapedRecipe r, Race povo) {
        super(r.getId(), r.getGroup(), r.category(), r.getWidth(), r.getHeight(), r.getIngredients(), r.getResultItem(RegistryAccess.EMPTY), r.showNotification());
        this.povo = povo;
    }

    public Race povo() {
        return povo;
    }

    @Override
    public boolean matches(CraftingContainer grade, Level mundo) {
        if (!super.matches(grade, mundo)) return false;
        if (mundo.isClientSide || !FerramentasConfig.PRECISA_APRENDER.get()) return true;
        Player quem = dono(grade, mundo);
        return quem == null || Aprendizado.sabe(quem, povo);
    }

    /** De quem e a grade. Nulo para maquinas, que nao tem a quem ensinar. */
    @Nullable
    private static Player dono(CraftingContainer grade, Level mundo) {
        for (Player p : mundo.players()) if (usa(p.containerMenu, grade) || usa(p.inventoryMenu, grade)) return p;
        return null;
    }

    private static boolean usa(AbstractContainerMenu menu, CraftingContainer grade) {
        for (Slot s : menu.slots) if (s.container == grade) return true;
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return Ferramentas.ENSINADA.get();
    }

    /** O formato da receita comum, com o campo "povo" a mais. */
    public static class Leitor implements RecipeSerializer<ReceitaEnsinada> {
        @Override
        public ReceitaEnsinada fromJson(ResourceLocation id, JsonObject json) {
            return new ReceitaEnsinada(RecipeSerializer.SHAPED_RECIPE.fromJson(id, json), Race.valueOf(GsonHelper.getAsString(json, "povo").toUpperCase(Locale.ROOT)));
        }

        @Nullable
        @Override
        public ReceitaEnsinada fromNetwork(ResourceLocation id, FriendlyByteBuf b) {
            Race povo = b.readEnum(Race.class);
            ShapedRecipe r = RecipeSerializer.SHAPED_RECIPE.fromNetwork(id, b);
            return r == null ? null : new ReceitaEnsinada(r, povo);
        }

        @Override
        public void toNetwork(FriendlyByteBuf b, ReceitaEnsinada r) {
            b.writeEnum(r.povo);
            RecipeSerializer.SHAPED_RECIPE.toNetwork(b, r);
        }
    }
}
