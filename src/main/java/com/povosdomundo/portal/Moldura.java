package com.povosdomundo.portal;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Moldura do portal: em pe, 10 blocos, sem os cantos. Um Emblema usado em qualquer bloco dela acende o portal.
 * Vista por tras ela fica espelhada, por isso as duas ordens valem.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Moldura {

    /** lado: 0 a 3, da esquerda para a direita; altura: 0 (chao) a 4 (topo). */
    public record Lugar(int lado, int altura) {}

    public static final Map<Lugar, Supplier<Block>> DESENHO = new LinkedHashMap<>();

    static {
        DESENHO.put(new Lugar(1, 4), Portal.PEDRAS.get(Race.ELFO));
        DESENHO.put(new Lugar(2, 4), Portal.PEDRAS.get(Race.EXILADO));
        DESENHO.put(new Lugar(0, 3), Portal.PEDRAS.get(Race.ANAO));
        DESENHO.put(new Lugar(0, 2), Portal.PEDRAS.get(Race.LIZARDFOLK));
        DESENHO.put(new Lugar(0, 1), Portal.PEDRAS.get(Race.GOBLIN));
        DESENHO.put(new Lugar(3, 3), Portal.PEDRAS.get(Race.MORTO));
        DESENHO.put(new Lugar(3, 2), Portal.PEDRAS.get(Race.ORC));
        DESENHO.put(new Lugar(3, 1), Portal.PEDRAS.get(Race.KOBOLD));
        DESENHO.put(new Lugar(1, 0), Portal.JURAMENTO);
        DESENHO.put(new Lugar(2, 0), Portal.PRANTO);
    }

    /** O que ficava embaixo antes de existirem os blocos proprios: os portais ja montados continuam valendo. */
    private static final Map<Lugar, Block> ANTIGOS = Map.of(new Lugar(1, 0), Blocks.NETHERITE_BLOCK, new Lugar(2, 0), Blocks.CRYING_OBSIDIAN);

    private static boolean serve(BlockState estado, Lugar lugar) {
        Block antigo = ANTIGOS.get(lugar);
        return estado.is(DESENHO.get(lugar).get()) || antigo != null && estado.is(antigo);
    }

    /** Uma moldura possivel no mundo e quantos dos 10 blocos dela estao no lugar. */
    public record Achado(BlockPos canto, Direction lado, int certos) {
        public BlockPos em(int lado, int altura) {
            return canto.relative(this.lado, lado).above(altura);
        }

        public boolean completa() {
            return certos == DESENHO.size();
        }
    }

    public static boolean faz(BlockState estado) {
        return DESENHO.keySet().stream().anyMatch(lugar -> serve(estado, lugar));
    }

    /** A moldura mais completa que passa por este bloco. */
    public static Achado procurar(LevelAccessor mundo, BlockPos pos) {
        Achado melhor = new Achado(pos, Direction.EAST, 0);
        BlockState clicado = mundo.getBlockState(pos);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            for (Lugar aqui : DESENHO.keySet()) {
                if (!serve(clicado, aqui)) continue;
                BlockPos canto = pos.relative(d, -aqui.lado()).below(aqui.altura());
                Achado vazio = new Achado(canto, d, 0);
                int certos = 0;
                for (Lugar outro : DESENHO.keySet()) {
                    if (serve(mundo.getBlockState(vazio.em(outro.lado(), outro.altura())), outro)) certos++;
                }
                if (certos > melhor.certos()) melhor = new Achado(canto, d, certos);
            }
        }
        return melhor;
    }

    private static boolean livre(LevelAccessor mundo, Achado m) {
        for (int a = 1; a <= 2; a++) {
            for (int y = 1; y <= 3; y++) {
                BlockState s = mundo.getBlockState(m.em(a, y));
                if (!s.isAir() && !s.is(Portal.PORTAL.get())) return false;
            }
        }
        return true;
    }

    /** Tenta acender e devolve o aviso para o jogador. */
    public static Component acender(ServerLevel mundo, BlockPos pos) {
        Achado m = procurar(mundo, pos);
        if (!m.completa()) return Component.translatable("portal.povosdomundo.incompleta", m.certos());
        if (!livre(mundo, m)) return Component.translatable("portal.povosdomundo.obstruida");
        BlockState portal = Portal.PORTAL.get().defaultBlockState().setValue(PortalPovosBlock.AXIS, m.lado().getAxis());
        for (int a = 1; a <= 2; a++) {
            // sem avisar os vizinhos: a folha incompleta se apagaria
            for (int y = 1; y <= 3; y++) mundo.setBlock(m.em(a, y), portal, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        BlockPos meio = m.em(1, 2);
        mundo.playSound(null, meio, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.7F, 1.2F);
        mundo.sendParticles(ParticleTypes.END_ROD, meio.getX() + 0.5D, meio.getY() + 0.5D, meio.getZ() + 0.5D, 80, 0.9D, 1.4D, 0.9D, 0.08D);
        return Component.translatable("portal.povosdomundo.aceso");
    }

    public static boolean ehEmblema(ItemStack item) {
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(item.getItem());
        return id != null && id.getNamespace().equals(PovosDoMundo.MOD_ID) && id.getPath().startsWith("emblema_");
    }

    @SubscribeEvent
    public static void aoUsarEmblema(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND || !ehEmblema(event.getItemStack())
                || !faz(event.getLevel().getBlockState(event.getPos()))) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        if (event.getLevel() instanceof ServerLevel mundo) event.getEntity().displayClientMessage(acender(mundo, event.getPos()), true);
    }

    private Moldura() {}
}
