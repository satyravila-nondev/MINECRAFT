package com.povosdomundo.vila;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;

/** O Marco da Vila. Marca o centro da vila do jogador e abre a conversa com o construtor. So o dono tira. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class MarcoBlock extends Block {

    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> MARCO = BLOCOS.register("marco_vila", () -> new MarcoBlock(BlockBehaviour.Properties.of().mapColor(MapColor.STONE).strength(3.0F, 3600000.0F)
            .sound(SoundType.STONE).lightLevel(s -> 7).noOcclusion().pushReaction(PushReaction.BLOCK)));

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(3, 4, 3, 13, 16, 13), Block.box(6, 16, 6, 10, 31, 10));

    public static void iniciar(IEventBus modBus) {
        ITENS.register("marco_vila", () -> new Colocavel(MARCO.get(), new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(1)));
        Esquadro.registrar();
        BLOCOS.register(modBus);
        ITENS.register(modBus);
        RedeVila.iniciar();
    }

    private MarcoBlock(Properties p) {
        super(p);
    }

    /** O item confere antes se este jogador pode ter uma vila aqui. */
    private static final class Colocavel extends BlockItem {
        private Colocavel(Block bloco, Item.Properties p) {
            super(bloco, p);
        }

        @Override
        public InteractionResult place(BlockPlaceContext c) {
            if (c.getLevel() instanceof ServerLevel mundo && c.getPlayer() != null) {
                Component nao = mundo.dimension() != Level.OVERWORLD ? Vilas.texto("overworld") : Vilas.de(mundo.getServer()).recusa(c.getPlayer(), c.getClickedPos());
                if (nao != null) {
                    c.getPlayer().displayClientMessage(nao.copy().withStyle(ChatFormatting.RED), true);
                    if (c.getPlayer() instanceof ServerPlayer p && p.connection != null) p.inventoryMenu.sendAllDataToRemote();
                    return InteractionResult.FAIL;
                }
            } else if (c.getPlayer() == null) return InteractionResult.FAIL;
            return super.place(c);
        }

        @Override
        protected boolean placeBlock(BlockPlaceContext c, BlockState estado) {
            if (!super.placeBlock(c, estado)) return false;
            if (c.getLevel() instanceof ServerLevel mundo && c.getPlayer() != null) Vilas.de(mundo.getServer()).fundar(c.getPlayer(), c.getClickedPos());
            return true;
        }

        @Override
        public void appendHoverText(ItemStack s, @Nullable Level level, List<Component> linhas, TooltipFlag f) {
            linhas.add(Component.translatable("tooltip.povosdomundo.marco_vila").withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer p && hand == InteractionHand.MAIN_HAND) {
            Vilas.Vila v = Vilas.de(p.server).no(pos);
            if (v == null) p.displayClientMessage(Vilas.texto("de_outro", "?"), true);
            else if (!v.participa(p)) p.displayClientMessage(Vilas.texto("de_outro", v.nome), true);
            else RedeVila.abrir(p, v);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState novo, boolean mexendo) {
        if (level instanceof ServerLevel mundo && !novo.is(this)) Vilas.de(mundo.getServer()).tirouMarco(pos);
        super.onRemove(state, level, pos, novo, mexendo);
    }

    @SubscribeEvent
    public static void aoQuebrar(BlockEvent.BreakEvent event) {
        if (!event.getState().is(MARCO.get()) || !(event.getPlayer() instanceof ServerPlayer p)) return;
        Vilas.Vila v = Vilas.de(p.server).no(event.getPos());
        if (v == null) return;
        boolean dono = v.dono.equals(p.getUUID());
        if (dono && v.atual() == null) return;
        event.setCanceled(true);
        p.displayClientMessage((dono ? Vilas.texto("em_obra") : Vilas.texto("nao_dono", v.nome)).withStyle(ChatFormatting.RED), true);
    }
}
