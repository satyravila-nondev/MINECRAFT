package com.povosdomundo.item;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.montaria.Dragonete;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;

/** Ovo de Dragonete: usado em cima de um bloco de magma, choca e o filhote ja nasce de quem o chocou. */
public class OvoDragoneteItem extends Item {

    /** O que os pais passaram; ovo achado por ai nao tem e sai com a sorte. */
    public static final String GENES = "Genes";

    public OvoDragoneteItem(Properties propriedades) {
        super(propriedades);
    }

    @Override
    public InteractionResult useOn(UseOnContext uso) {
        if (!(uso.getLevel() instanceof ServerLevel mundo)) return InteractionResult.SUCCESS;
        Player p = uso.getPlayer();
        BlockPos chao = uso.getClickedPos(), cima = chao.above();
        if (!mundo.getBlockState(chao).is(Blocks.MAGMA_BLOCK) || uso.getClickedFace() != Direction.UP && !mundo.getBlockState(cima).isAir()) {
            if (p != null) p.displayClientMessage(Component.translatable("montaria.povosdomundo.ovo_frio"), true);
            return InteractionResult.CONSUME;
        }
        Dragonete d = chocar(mundo, cima, uso.getItemInHand(), p);
        if (d == null) return InteractionResult.FAIL;
        uso.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }

    public static Dragonete chocar(ServerLevel mundo, BlockPos pos, ItemStack ovo, Player dono) {
        Dragonete d = ModEntities.DRAGONETE.get().create(mundo);
        if (d == null) return null;
        d.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, mundo.random.nextFloat() * 360.0F, 0.0F);
        if (ovo.getTag() != null && ovo.getTag().contains(GENES, Tag.TAG_COMPOUND)) d.genes(ovo.getTag().getCompound(GENES));
        else d.sortear(mundo.random);
        d.setAge(AgeableMob.BABY_START_AGE);
        if (dono instanceof ServerPlayer) d.tameWithName(dono);
        mundo.addFreshEntity(d);
        mundo.sendParticles(ParticleTypes.FLAME, d.getX(), d.getY() + 0.4D, d.getZ(), 24, 0.3D, 0.3D, 0.3D, 0.04D);
        mundo.playSound(null, pos, SoundEvents.TURTLE_EGG_HATCH, SoundSource.NEUTRAL, 1.2F, 0.7F);
        return d;
    }
}
