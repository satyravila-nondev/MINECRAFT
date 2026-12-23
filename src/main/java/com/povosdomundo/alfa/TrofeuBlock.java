package com.povosdomundo.alfa;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;
import java.util.List;

/** Trofeu do Alfa: um pedestal com a miniatura da criatura vencida, o tamanho dela e quem venceu. Guarda tudo ao ser quebrado. */
public class TrofeuBlock extends BaseEntityBlock {

    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<BlockEntityType<?>> TIPOS = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, PovosDoMundo.MOD_ID);

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    private static final VoxelShape FORMA = Block.box(2, 0, 2, 14, 14, 14);

    public static final RegistryObject<Block> BLOCO = BLOCOS.register("trofeu_alfa", TrofeuBlock::new);
    public static final RegistryObject<Item> ITEM = ITENS.register("trofeu_alfa", () -> new TrofeuItem(BLOCO.get()));
    public static final RegistryObject<BlockEntityType<Trofeu>> TIPO = TIPOS.register("trofeu_alfa", () -> BlockEntityType.Builder.of(Trofeu::new, BLOCO.get()).build(null));

    static void iniciar(IEventBus modBus) {
        BLOCOS.register(modBus);
        ITENS.register(modBus);
        TIPOS.register(modBus);
    }

    /** O item com a criatura gravada. */
    public static ItemStack de(String especie, float tamanho, String quem) {
        CompoundTag t = new CompoundTag();
        t.putString("Especie", especie);
        t.putFloat("Tamanho", tamanho);
        t.putString("Quem", quem);
        ItemStack s = new ItemStack(ITEM.get());
        BlockItem.setBlockEntityData(s, TIPO.get(), t);
        return s;
    }

    private TrofeuBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(1.5F, 6.0F).noLootTable().sound(SoundType.WOOD).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    public RenderShape getRenderShape(BlockState estado) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return FORMA;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState estado) {
        return new Trofeu(pos, estado);
    }

    @Override
    public List<ItemStack> getDrops(BlockState estado, LootParams.Builder b) {
        return b.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof Trofeu t ? List.of(de(t.especie, t.tamanho, t.quem)) : List.of();
    }

    @Override
    public ItemStack getCloneItemStack(BlockGetter mundo, BlockPos pos, BlockState estado) {
        return mundo.getBlockEntity(pos) instanceof Trofeu t ? de(t.especie, t.tamanho, t.quem) : super.getCloneItemStack(mundo, pos, estado);
    }

    /** O que esta em cima do pedestal. */
    public static class Trofeu extends BlockEntity {

        public String especie = "javali", quem = "";
        public float tamanho = 1.5F;
        /** Usado so pelo desenho: a miniatura, criada na primeira vez que aparece. */
        @Nullable
        public Object miniatura;

        public Trofeu(BlockPos pos, BlockState estado) {
            super(TIPO.get(), pos, estado);
        }

        @Override
        protected void saveAdditional(CompoundTag t) {
            super.saveAdditional(t);
            t.putString("Especie", especie);
            t.putFloat("Tamanho", tamanho);
            t.putString("Quem", quem);
        }

        @Override
        public void load(CompoundTag t) {
            super.load(t);
            if (t.contains("Especie")) especie = t.getString("Especie");
            if (t.contains("Tamanho")) tamanho = t.getFloat("Tamanho");
            quem = t.getString("Quem");
            miniatura = null;
        }

        @Override
        public CompoundTag getUpdateTag() {
            return saveWithoutMetadata();
        }

        @Override
        public Packet<ClientGamePacketListener> getUpdatePacket() {
            return ClientboundBlockEntityDataPacket.create(this);
        }
    }

    static final class TrofeuItem extends BlockItem {

        TrofeuItem(Block bloco) {
            super(bloco, new Item.Properties().stacksTo(1).rarity(Rarity.RARE));
        }

        @Override
        public Component getName(ItemStack s) {
            CompoundTag t = BlockItem.getBlockEntityData(s);
            return t == null ? super.getName(s) : Alfas.texto("trofeu", Component.translatable("entity.povosdomundo." + t.getString("Especie")));
        }

        @Override
        public void appendHoverText(ItemStack s, @Nullable Level mundo, List<Component> linhas, TooltipFlag f) {
            CompoundTag t = BlockItem.getBlockEntityData(s);
            if (t == null) return;
            linhas.add(Alfas.texto("trofeu.tamanho", Alfas.numero(t.getFloat("Tamanho"))).withStyle(ChatFormatting.GOLD));
            if (!t.getString("Quem").isEmpty()) linhas.add(Alfas.texto("trofeu.quem", t.getString("Quem")).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
