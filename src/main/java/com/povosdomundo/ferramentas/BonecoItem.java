package com.povosdomundo.ferramentas;

import com.povosdomundo.entity.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.AABB;

/** Boneco de Sucata: posto no chao, faz barulho e os monstros esquecem de voce. */
public class BonecoItem extends Item {

    public BonecoItem() {
        super(new Properties().stacksTo(16));
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        BlockPos onde = new BlockPlaceContext(c).getClickedPos();
        var tipo = ModEntities.BONECO_SUCATA.get();
        AABB caixa = tipo.getDimensions().makeBoundingBox(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D);
        if (!c.getLevel().noCollision(caixa)) return InteractionResult.FAIL;
        if (c.getLevel() instanceof ServerLevel mundo) {
            Boneco b = tipo.create(mundo);
            float giro = c.getRotation() + 180.0F;
            b.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, giro, 0.0F);
            b.setYBodyRot(giro);
            b.setYHeadRot(giro);
            mundo.addFreshEntity(b);
            mundo.playSound(null, onde, SoundEvents.ARMOR_STAND_PLACE, SoundSource.PLAYERS, 1.0F, 0.7F);
            if (c.getPlayer() == null || !c.getPlayer().getAbilities().instabuild) c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(c.getLevel().isClientSide);
    }
}
