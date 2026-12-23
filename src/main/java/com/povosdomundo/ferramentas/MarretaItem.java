package com.povosdomundo.ferramentas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Marreta de Tunel dos anoes: abre 3x3 na parede que voce esta olhando. Agachado, quebra um bloco so. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MarretaItem extends PickaxeItem {

    /** Ligada enquanto os vizinhos quebram, para um nao chamar os vizinhos dele. So o servidor mexe. */
    private static boolean cavando = false;

    public MarretaItem(Tier tier, int dano, float velocidade, Properties p) {
        super(tier, dano, velocidade, p);
    }

    @Override
    public boolean mineBlock(ItemStack marreta, Level mundo, BlockState estado, BlockPos pos, LivingEntity quem) {
        boolean r = super.mineBlock(marreta, mundo, estado, pos, quem);
        if (cavando || !(quem instanceof ServerPlayer p) || p.isShiftKeyDown() || !estado.is(BlockTags.MINEABLE_WITH_PICKAXE)) return r;
        Direction.Axis eixo = lado(p, pos).getAxis();
        float dureza = estado.getDestroySpeed(mundo, pos);
        cavando = true;
        try {
            for (BlockPos q : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(1, 1, 1))) {
                if (marreta.isEmpty() || q.equals(pos) || eixo.choose(q.getX() - pos.getX(), q.getY() - pos.getY(), q.getZ() - pos.getZ()) != 0) continue;
                if (serve(marreta, mundo, q, dureza)) p.gameMode.destroyBlock(q.immutable());
            }
        } finally {
            cavando = false;
        }
        return r;
    }

    /** So pedra e afins, nada muito mais duro que o bloco batido e nada que guarde coisas dentro. */
    private static boolean serve(ItemStack marreta, Level mundo, BlockPos q, float dureza) {
        BlockState b = mundo.getBlockState(q);
        float d = b.getDestroySpeed(mundo, q);
        return d >= 0.0F && d <= dureza + 2.0F && b.is(BlockTags.MINEABLE_WITH_PICKAXE) && marreta.isCorrectToolForDrops(b) && !b.hasBlockEntity();
    }

    private static Direction lado(ServerPlayer p, BlockPos pos) {
        return p.pick(7.0D, 1.0F, false) instanceof BlockHitResult b && b.getBlockPos().equals(pos) ? b.getDirection() : Direction.orderedByNearest(p)[0];
    }

    /** Nove blocos de uma vez custam mais braco. */
    @SubscribeEvent
    public static void aoCavar(PlayerEvent.BreakSpeed event) {
        Player p = event.getEntity();
        if (p.getMainHandItem().getItem() instanceof MarretaItem && !p.isShiftKeyDown() && event.getState().is(BlockTags.MINEABLE_WITH_PICKAXE)) {
            event.setNewSpeed(event.getNewSpeed() * FerramentasConfig.MARRETA_VELOCIDADE.get().floatValue());
        }
    }
}
