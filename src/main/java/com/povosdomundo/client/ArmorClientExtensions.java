package com.povosdomundo.client;

import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.item.RaceArmorItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.HashMap;
import java.util.Map;

/**
 * Entrega ao jogo o modelo 3D da peca de armadura (somente cliente).
 * A peca e descoberta pelo item na hora de desenhar: initializeClient roda dentro do
 * construtor do Item, antes de os campos do RaceArmorItem existirem.
 */
public class ArmorClientExtensions implements IClientItemExtensions {

    private static final Map<String, HumanoidModel<LivingEntity>> MODELS = new HashMap<>();

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (!(stack.getItem() instanceof RaceArmorItem item) || item.piece() == null) {
            return original;
        }
        return MODELS.computeIfAbsent(item.piece(), piece -> new HumanoidModel<>(
                Minecraft.getInstance().getEntityModels().bakeLayer(GeneratedModels.armorLayer(piece))));
    }
}
