package com.povosdomundo.ferramentas;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Um monte de terra com uma cruz torta. So a Pa do Coveiro abre, e as vezes o dono ainda esta la. */
public class CovaBlock extends Block {

    public static final ResourceLocation TESOURO = new ResourceLocation(PovosDoMundo.MOD_ID, "chests/cova");
    private static final double ACORDA = 0.35D;
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 5, 16);

    CovaBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.DIRT).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.ROOTED_DIRT).noOcclusion().pushReaction(PushReaction.BLOCK));
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player quem, InteractionHand mao, BlockHitResult onde) {
        var pa = quem.getItemInHand(mao);
        if (!pa.is(Ferramentas.PA.get())) {
            if (mao == InteractionHand.MAIN_HAND && !mundo.isClientSide) quem.displayClientMessage(Ferramentas.texto("cova.precisa").withStyle(ChatFormatting.GRAY), true);
            return mao == InteractionHand.MAIN_HAND && quem.getOffhandItem().is(Ferramentas.PA.get()) ? InteractionResult.PASS : InteractionResult.sidedSuccess(mundo.isClientSide);
        }
        if (mundo instanceof ServerLevel s) {
            pa.hurtAndBreak(4, quem, p -> p.broadcastBreakEvent(mao));
            abrir(s, pos, quem);
        }
        return InteractionResult.sidedSuccess(mundo.isClientSide);
    }

    static void abrir(ServerLevel mundo, BlockPos pos, Player quem) {
        mundo.removeBlock(pos, false);
        mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), pos.getX() + 0.5D, pos.getY() + 0.3D, pos.getZ() + 0.5D, 50, 0.4D, 0.3D, 0.4D, 0.1D);
        mundo.playSound(null, pos, SoundEvents.ROOTED_DIRT_BREAK, SoundSource.BLOCKS, 1.4F, 0.6F);
        LootParams p = new LootParams.Builder(mundo).withParameter(LootContextParams.ORIGIN, pos.getCenter()).withOptionalParameter(LootContextParams.THIS_ENTITY, quem).create(LootContextParamSets.CHEST);
        mundo.getServer().getLootData().getLootTable(TESOURO).getRandomItems(p, item -> popResource(mundo, pos, item));
        ExperienceOrb.award(mundo, pos.getCenter(), 40);
        MapaCharadaItem.gastar(quem, pos);
        if (mundo.getDifficulty() == Difficulty.PEACEFUL || mundo.random.nextDouble() >= ACORDA) return;
        var morto = ModEntities.WARRIORS.get(WarriorType.MORTO_CARNICAL).get().create(mundo);
        morto.moveTo(pos.getX() + 0.5D, pos.getY() + 0.1D, pos.getZ() + 0.5D, quem.getYRot() + 180.0F, 0.0F);
        mundo.addFreshEntity(morto);
        quem.displayClientMessage(Ferramentas.texto("cova.acordou").withStyle(ChatFormatting.RED), true);
    }
}
