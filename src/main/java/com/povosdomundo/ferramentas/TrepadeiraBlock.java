package com.povosdomundo.ferramentas;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A trepadeira dos elfos: cresce um bloco de cada vez, aguenta o tempo da config, seca e some sem deixar nada. */
public class TrepadeiraBlock extends Block {

    /** Na parede, onde ela se agarra; na ponte, para onde cresce. */
    public static final DirectionProperty RUMO = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty PONTE = BooleanProperty.create("ponte");
    /** Quantos blocos ainda faltam crescer a partir deste. */
    public static final IntegerProperty RESTA = IntegerProperty.create("resta", 0, 11);
    /** 0 brotando, 1 firme, 2 secando. */
    public static final IntegerProperty FASE = IntegerProperty.create("fase", 0, 2);

    private static final int RITMO = 2, SECANDO = 160;
    private static final VoxelShape TABUA = Block.box(0, 12, 0, 16, 16, 16);

    TrepadeiraBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).strength(0.3F).sound(SoundType.VINE).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY));
        registerDefaultState(stateDefinition.any().setValue(RUMO, Direction.NORTH).setValue(PONTE, false).setValue(FASE, 0).setValue(RESTA, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(RUMO, PONTE, FASE, RESTA);
    }

    /** Lugar vazio e, na parede, um bloco firme atras. */
    static boolean cabe(Level mundo, BlockPos pos, BlockState muda) {
        if (!mundo.isInWorldBounds(pos) || !mundo.isEmptyBlock(pos)) return false;
        Direction rumo = muda.getValue(RUMO);
        return muda.getValue(PONTE) || mundo.getBlockState(pos.relative(rumo)).isFaceSturdy(mundo, pos.relative(rumo), rumo.getOpposite());
    }

    @Override
    public void onPlace(BlockState estado, Level mundo, BlockPos pos, BlockState antes, boolean movido) {
        if (!antes.is(this)) mundo.scheduleTick(pos, this, RITMO);
    }

    @Override
    public void tick(BlockState estado, ServerLevel mundo, BlockPos pos, RandomSource sorte) {
        if (estado.getValue(FASE) == 0) {
            int resta = estado.getValue(RESTA);
            if (resta > 0) {
                BlockPos adiante = estado.getValue(PONTE) ? pos.relative(estado.getValue(RUMO)) : pos.above();
                BlockState muda = estado.setValue(RESTA, resta - 1);
                if (cabe(mundo, adiante, muda)) mundo.setBlock(adiante, muda, 3);
            }
            mundo.setBlock(pos, estado.setValue(RESTA, 0).setValue(FASE, 1), 2);
            mundo.scheduleTick(pos, this, Math.max(20, FerramentasConfig.TREPADEIRA_SEGUNDOS.get() * 20 - SECANDO));
        } else if (estado.getValue(FASE) == 1) {
            mundo.setBlock(pos, estado.setValue(FASE, 2), 2);
            mundo.scheduleTick(pos, this, SECANDO + sorte.nextInt(20));
        } else {
            mundo.destroyBlock(pos, false);
        }
    }

    @Override
    public VoxelShape getShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        if (estado.getValue(PONTE)) return TABUA;
        return switch (estado.getValue(RUMO)) {
            case NORTH -> Block.box(0, 0, 0, 16, 16, 3);
            case SOUTH -> Block.box(0, 0, 13, 16, 16, 16);
            case WEST -> Block.box(0, 0, 0, 3, 16, 16);
            default -> Block.box(13, 0, 0, 16, 16, 16);
        };
    }

    @Override
    public VoxelShape getCollisionShape(BlockState estado, BlockGetter mundo, BlockPos pos, CollisionContext c) {
        return estado.getValue(PONTE) ? TABUA : Shapes.empty();
    }

    @Override
    public boolean isLadder(BlockState estado, LevelReader mundo, BlockPos pos, LivingEntity quem) {
        return !estado.getValue(PONTE);
    }
}
