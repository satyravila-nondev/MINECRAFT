package com.povosdomundo.fera;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.List;

/** O bicho amarrado que saiu do laco. Vale mais vivo no quadro; no chao, volta a ser bicho. */
public class FeraPresaItem extends Item {

    private static final String FERA = "Fera";

    public FeraPresaItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    public static ItemStack prender(Mob m) {
        CompoundTag t = new CompoundTag();
        m.saveWithoutId(t);
        t.putString("id", String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(m.getType())));
        t.remove("Leash");
        ItemStack item = new ItemStack(Feras.PRESA.get());
        item.getOrCreateTag().put(FERA, t);
        return item;
    }

    @Nullable
    public static CompoundTag fera(ItemStack item) {
        return item.hasTag() && item.getTag().contains(FERA) ? item.getTag().getCompound(FERA) : null;
    }

    @Override
    public Component getName(ItemStack item) {
        CompoundTag t = fera(item);
        EntityType<?> tipo = t == null ? null : ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(t.getString("id")));
        return tipo == null ? super.getName(item) : Component.translatable(this.getDescriptionId() + ".de", tipo.getDescription());
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        CompoundTag t = fera(c.getItemInHand());
        if (t == null || c.getPlayer() == null) return InteractionResult.PASS;
        if (c.getLevel() instanceof ServerLevel mundo) {
            BlockPos onde = c.getClickedPos().relative(c.getClickedFace());
            var e = EntityType.create(t, mundo).orElse(null);
            if (e == null) return InteractionResult.FAIL;
            e.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, c.getRotation() + 180.0F, 0.0F);
            if (!mundo.noCollision(e)) {
                c.getPlayer().displayClientMessage(Feras.texto("presa.aperto").withStyle(ChatFormatting.GRAY), true);
                return InteractionResult.FAIL;
            }
            if (!mundo.tryAddFreshEntityWithPassengers(e)) {      // copia do criativo: outro bicho igual, com outro numero
                e.setUUID(java.util.UUID.randomUUID());
                mundo.addFreshEntity(e);
            }
            c.getItemInHand().shrink(1);
            mundo.playSound(null, onde, SoundEvents.LEASH_KNOT_BREAK, SoundSource.NEUTRAL, 1.0F, 0.8F);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack item, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
        linhas.add(Feras.texto("quadro.leve").withStyle(ChatFormatting.DARK_GREEN));
    }
}
