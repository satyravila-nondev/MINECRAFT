package com.povosdomundo.covil;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.boss.Guardiao;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * O ninho no meio do covil. Quando alguem chega perto e o tempo ja passou, o Guardiao sai dele.
 * Enquanto ele nao volta, a brasa do ninho cresce aos poucos e uma barra na tela mostra quanto falta.
 */
public class NinhoBlock extends BaseEntityBlock {

    public static final IntegerProperty BRASA = IntegerProperty.create("brasa", 0, 4);
    private static final VoxelShape FORMA = Block.box(0, 0, 0, 16, 10, 16);

    NinhoBlock() {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.BASALT).noOcclusion()
                .pushReaction(PushReaction.BLOCK).lightLevel(s -> 3 + s.getValue(BRASA) * 3));
        registerDefaultState(stateDefinition.any().setValue(BRASA, 4));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(BRASA);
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
        return new Ninho(pos, estado);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level mundo, BlockState estado, BlockEntityType<T> tipo) {
        return mundo.isClientSide ? null : createTickerHelper(tipo, Covil.TIPO_NINHO.get(), Ninho::tick);
    }

    @Override
    public InteractionResult use(BlockState estado, Level mundo, BlockPos pos, Player p, InteractionHand mao, BlockHitResult onde) {
        if (mundo instanceof ServerLevel s) {
            long falta = Covis.de(s).falta(s, pos);
            p.displayClientMessage(falta > 0L ? Covis.texto("renasce", Covis.tempo(falta)) : Covis.texto("pronto"), true);
        }
        return InteractionResult.sidedSuccess(mundo.isClientSide);
    }

    @Override
    public void animateTick(BlockState estado, Level mundo, BlockPos pos, RandomSource sorte) {
        int brasa = estado.getValue(BRASA);
        if (sorte.nextInt(6) > brasa) return;
        mundo.addParticle(sorte.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, pos.getX() + 0.2D + sorte.nextDouble() * 0.6D, pos.getY() + 0.7D, pos.getZ() + 0.2D + sorte.nextDouble() * 0.6D, 0.0D, 0.02D, 0.0D);
    }

    public static class Ninho extends BlockEntity {

        private static final double PERTO = 26.0D, ACORDA = 18.0D;

        private final ServerBossEvent barra = new ServerBossEvent(Covis.texto("covil"), BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.PROGRESS);
        private final Set<UUID> dentro = new HashSet<>();

        public Ninho(BlockPos pos, BlockState estado) {
            super(Covil.TIPO_NINHO.get(), pos, estado);
        }

        private static void tick(Level mundo, BlockPos pos, BlockState estado, Ninho n) {
            if (mundo instanceof ServerLevel s && s.getGameTime() % 20L == 0L) {
                n.cuidar(s, s.getPlayers(p -> !p.isSpectator() && p.isAlive() && Math.abs(p.getY() - pos.getY()) < 20.0D && p.distanceToSqr(pos.getCenter()) < PERTO * PERTO));
            }
        }

        /** Uma vez por segundo: a brasa, a barra e o Guardiao. */
        public void cuidar(ServerLevel mundo, List<ServerPlayer> perto) {
            BlockPos pos = this.getBlockPos();
            long falta = Covis.de(mundo).falta(mundo, pos);
            int brasa = falta == 0L ? 4 : Mth.clamp((int) (4.0D * (1.0D - (double) falta / Covis.espera())), 0, 3);
            BlockState estado = this.getBlockState();
            if (estado.getValue(BRASA) != brasa) mundo.setBlock(pos, estado.setValue(BRASA, brasa), 3);

            for (ServerPlayer p : perto) if (!dentro.contains(p.getUUID())) titulo(p, falta);
            dentro.clear();
            perto.forEach(p -> dentro.add(p.getUUID()));

            for (ServerPlayer p : List.copyOf(barra.getPlayers())) if (falta == 0L || !perto.contains(p)) barra.removePlayer(p);
            if (falta > 0L) {
                barra.setName(Covis.texto("renasce", Covis.tempo(falta)));
                barra.setProgress(Mth.clamp(1.0F - (float) falta / Covis.espera(), 0.0F, 1.0F));
                perto.forEach(barra::addPlayer);
                return;
            }
            if (mundo.getDifficulty() == Difficulty.PEACEFUL || perto.stream().noneMatch(p -> p.distanceToSqr(pos.getCenter()) < ACORDA * ACORDA)) return;
            if (!mundo.getEntitiesOfClass(Guardiao.class, new AABB(pos).inflate(64.0D), g -> g.isAlive() && pos.equals(g.ninho())).isEmpty()) return;
            nascer(mundo);
        }

        public Guardiao nascer(ServerLevel mundo) {
            BlockPos pos = this.getBlockPos();
            Guardiao g = ModEntities.GUARDIAO_CAVERNA.get().create(mundo);
            g.moveTo(pos.getX() + 0.5D, pos.getY() + 0.7D, pos.getZ() + 0.5D, mundo.random.nextFloat() * 360.0F, 0.0F);
            g.nascerEm(pos, Covis.de(mundo).vitorias());
            g.despertar();
            mundo.addFreshEntity(g);
            return g;
        }

        private static void titulo(ServerPlayer p, long falta) {
            if (p.connection == null) return;
            p.connection.send(new ClientboundSetTitlesAnimationPacket(10, 50, 15));
            p.connection.send(new ClientboundSetSubtitleTextPacket(falta > 0L ? Covis.texto("renasce", Covis.tempo(falta)) : Covis.texto("covil.sub")));
            p.connection.send(new ClientboundSetTitleTextPacket(Covis.texto("covil").withStyle(s -> s.withColor(0xFF8A3A))));
        }

        @Override
        public void setRemoved() {
            super.setRemoved();
            barra.removeAllPlayers();
        }
    }
}
