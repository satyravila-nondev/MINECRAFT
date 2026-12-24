package com.povosdomundo.reputacao;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.contrato.Contratos;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.guerra.Ataque;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.List;

/**
 * O quadro de recompensas e a caixa de entrega ao lado dele. No quadro se pega e se entrega; a caixa recebe de uma vez tudo o que estiver pronto.
 * Ficam fora da cidade, numa area neutra, e nao quebram.
 */
public class QuadroBlock extends HorizontalDirectionalBlock {

    public static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final EnumProperty<Race> POVO = EnumProperty.create("povo", Race.class, r -> !r.hostil());

    public static final RegistryObject<Block> QUADRO = BLOCOS.register("quadro_recompensas", () -> new QuadroBlock(false));
    public static final RegistryObject<Block> CAIXA = BLOCOS.register("caixa_entrega", () -> new QuadroBlock(true));

    private static final VoxelShape FORMA_X = Block.box(5, 0, -4, 11, 29, 20), FORMA_Z = Block.box(-4, 0, 5, 20, 29, 11), FORMA_CAIXA = Block.box(2, 0, 2, 14, 16, 14);
    private static final double ALCANCE = 8.0D;

    private final boolean caixa;

    private QuadroBlock(boolean caixa) {
        super(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(-1.0F, 3600000.0F).noLootTable().sound(SoundType.WOOD).noOcclusion().pushReaction(PushReaction.BLOCK));
        this.caixa = caixa;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POVO, Race.GOBLIN));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING, POVO);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return caixa ? FORMA_CAIXA : state.getValue(FACING).getAxis() == Direction.Axis.X ? FORMA_X : FORMA_Z;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player instanceof ServerPlayer p) {
            if (com.povosdomundo.fera.Feras.vender(p, hand, state.getValue(POVO))) return InteractionResult.CONSUME;
            if (com.povosdomundo.rival.InsigniaItem.vender(p, hand, state.getValue(POVO))) return InteractionResult.CONSUME;
            if (caixa) entregarTudo(p, state.getValue(POVO));
            else abrir(p, pos, state.getValue(POVO));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    // ------------------------------------------------------------------ o que aparece
    /** As missoes de hoje e as antigas deste povo que o jogador ainda carrega. */
    public static List<Missao> lista(ServerPlayer p, Race povo) {
        List<Missao> l = new ArrayList<>(), aceitas = Missao.aceitas(p);
        List<Missao> hoje = new ArrayList<>(List.of(Missao.contratoDe(povo, Reputacao.dia(p), p.serverLevel().getSeed())));
        hoje.addAll(Missao.doDia(povo, Reputacao.dia(p), p.serverLevel().getSeed()));
        for (Missao m : hoje) l.add(aceitas.stream().filter(m::mesma).findFirst().orElse(m));
        for (Missao a : aceitas) if (a.povo() == povo && l.stream().noneMatch(a::mesma)) l.add(a);
        return l;
    }

    public static void abrir(ServerPlayer p, BlockPos pos, Race povo) {
        List<Missao> aceitas = Missao.aceitas(p);
        ListTag linhas = new ListTag();
        for (Missao m : lista(p, povo)) {
            CompoundTag t = m.escrever();
            t.putBoolean("Aceita", aceitas.stream().anyMatch(m::mesma));
            t.putBoolean("Entregue", Missao.jaFez(p, m));
            linhas.add(t);
        }
        CompoundTag t = new CompoundTag();
        t.put("Linhas", linhas);
        t.putString("Povo", povo.name());
        t.put("Guerreiros", Contratados.escrever(p, povo, pos));
        t.put("Quadro", NbtUtils.writeBlockPos(pos));
        t.putLong("Dia", Reputacao.dia(p));
        Rede.estado(p);
        Rede.quadro(p, t);
    }

    // ------------------------------------------------------------------ o que acontece
    public static void apertou(ServerPlayer p, Rede.Botao b) {
        if (p == null || !p.isAlive() || p.isSpectator() || p.distanceToSqr(b.quadro().getCenter()) > ALCANCE * ALCANCE || !p.level().isLoaded(b.quadro())) return;
        BlockState estado = p.level().getBlockState(b.quadro());
        if (!estado.is(QUADRO.get())) {      // numa taverna, quem atende e um mercenario
            if (b.acao() == Rede.Acao.CONTRATAR && b.vaga() >= 0 && b.vaga() < WarriorType.values().length) com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.values()[b.vaga()]);
            return;
        }
        Race povo = estado.getValue(POVO);
        if (b.acao() == Rede.Acao.CONTRATAR) {
            if (b.vaga() >= 0 && b.vaga() < WarriorType.values().length) Contratados.contratarNaCidade(p, povo, WarriorType.values()[b.vaga()]);
            abrir(p, b.quadro(), povo);
            return;
        }
        lista(p, povo).stream().filter(m -> m.dia() == b.dia() && m.vaga() == b.vaga()).findFirst().ifPresent(m -> {
            switch (b.acao()) {
                case PEGAR -> pegar(p, m);
                case ENTREGAR -> entregar(p, m);
                case LARGAR -> largar(p, m);
                default -> { }
            }
        });
        abrir(p, b.quadro(), povo);
    }

    public static boolean pegar(ServerPlayer p, Missao m) {
        List<Missao> aceitas = Missao.aceitas(p);
        if (Missao.jaFez(p, m) || aceitas.stream().anyMatch(m::mesma)) return false;
        if (aceitas.size() >= Missao.MAXIMO_ACEITAS) {
            p.displayClientMessage(Reputacao.texto("quadro.cheio", Missao.MAXIMO_ACEITAS).withStyle(ChatFormatting.RED), true);
            return false;
        }
        aceitas.add(m);
        Missao.guardar(p, aceitas);
        if (m.contrato() != null) Contratos.pegou(p, m.contrato());
        som(p, SoundEvents.BOOK_PAGE_TURN, 1.0F);
        return true;
    }

    private static void largar(ServerPlayer p, Missao m) {
        List<Missao> aceitas = Missao.aceitas(p);
        if (aceitas.removeIf(m::mesma)) {
            Missao.guardar(p, aceitas);
            som(p, SoundEvents.BOOK_PAGE_TURN, 0.7F);
        }
    }

    public static boolean entregar(ServerPlayer p, Missao m) {
        List<Missao> aceitas = Missao.aceitas(p);
        Missao minha = aceitas.stream().filter(m::mesma).findFirst().orElse(null);
        if (minha == null || !minha.pronta(p)) return false;
        minha.recolher(p);
        aceitas.remove(minha);
        Missao.guardar(p, aceitas);
        Missao.marcarFeita(p, minha);
        com.povosdomundo.moeda.Moedas.pagar(p, minha.moedas());
        p.giveExperiencePoints(minha.contrato() != null ? 150 : 15 + 5 * minha.vaga());
        if (minha.contrato() != null) Contratos.entregou(p, minha.contrato());
        som(p, SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 1.0F);
        Reputacao.mudar(p, minha.povo(), minha.pontos(), true);
        return true;
    }

    public static int entregarTudo(ServerPlayer p, Race povo) {
        int quantas = 0;
        for (Missao m : Missao.aceitas(p)) if (m.povo() == povo && entregar(p, m)) quantas++;
        p.displayClientMessage((quantas == 0 ? Reputacao.texto("caixa.nada", Ataque.povo(povo)) : Reputacao.texto("caixa.entregou", quantas)).withStyle(quantas == 0 ? ChatFormatting.GRAY : ChatFormatting.GREEN), true);
        return quantas;
    }

    private static void som(ServerPlayer p, net.minecraft.sounds.SoundEvent qual, float tom) {
        p.level().playSound(null, p.blockPosition(), qual, SoundSource.BLOCKS, 0.9F, tom);
    }
}
