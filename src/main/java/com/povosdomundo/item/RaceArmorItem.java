package com.povosdomundo.item;

import com.povosdomundo.ModArmorMaterials;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

/**
 * Peca de armadura com modelo 3D proprio (cubos extras sobre o corpo).
 * Modelo: client/model/GeneratedModels | Textura: textures/models/armor/[peca].png
 */
public class RaceArmorItem extends ArmorItem {

    private final String piece;

    public RaceArmorItem(ArmorMaterial material, Type type, Properties properties, String piece) {
        super(material, type, properties);
        this.piece = piece;
    }

    /** De que povo e a peca. */
    public Race povo() {
        return ((ModArmorMaterials) this.getMaterial()).povo();
    }

    public String piece() {
        return piece;
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        return PovosDoMundo.MOD_ID + ":textures/models/armor/" + piece + ".png";
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new com.povosdomundo.client.ArmorClientExtensions());
    }
}
