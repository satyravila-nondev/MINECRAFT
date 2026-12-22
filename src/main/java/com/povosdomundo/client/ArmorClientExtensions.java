package com.povosdomundo.client;

import com.povosdomundo.client.model.GeneratedModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

/** Entrega ao jogo o modelo 3D da peca de armadura (somente cliente). */
public class ArmorClientExtensions implements IClientItemExtensions {

    private final String piece;
    private HumanoidModel<LivingEntity> model;

    public ArmorClientExtensions(String piece) {
        this.piece = piece;
    }

    @Override
    public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                                                  HumanoidModel<?> original) {
        if (model == null) {
            model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels()
                    .bakeLayer(GeneratedModels.armorLayer(piece)));
        }
        return model;
    }
}
