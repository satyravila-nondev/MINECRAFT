package com.povosdomundo.invocador;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;

/** Altar dos Povos: com o Testemunho do Lich na mao e os 8 Emblemas na mochila, chama o Invocador. Nada e gasto: da para enfrenta-lo de novo. */
public class AltarPovosBlock extends Block {

    private static final VoxelShape FORMA = Shapes.or(Block.box(0, 0, 0, 16, 4, 16), Block.box(3, 4, 3, 13, 11, 13), Block.box(1, 11, 1, 15, 15, 15));
    private static final double DISTANCIA = 9.0D;

    public AltarPovosBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return FORMA;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (level instanceof ServerLevel mundo) player.displayClientMessage(tocar(mundo, pos, player, player.getItemInHand(hand)), true);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Responde ao toque e, se tudo estiver certo, comeca o ritual. */
    public static Component tocar(ServerLevel mundo, BlockPos pos, Player jogador, ItemStack naMao) {
        if (!naMao.is(ModItems.TESTEMUNHO_LICH.get())) return texto("testemunho");
        List<Item> faltam = emblemas().stream().filter(e -> !jogador.getInventory().hasAnyMatching(s -> s.is(e))).toList();
        if (!faltam.isEmpty()) {
            MutableComponent lista = Component.empty();
            for (int i = 0; i < faltam.size(); i++) lista.append(i == 0 ? "" : ", ").append(faltam.get(i).getDescription());
            return Component.translatable("altar.povosdomundo.faltam", lista);
        }
        if (mundo.dimension() != Level.OVERWORLD) return texto("overworld");
        if (mundo.getHeight(Heightmap.Types.MOTION_BLOCKING, pos.getX(), pos.getZ()) > pos.getY() + 1) return texto("ceu");
        if (mundo.getDifficulty() == Difficulty.PEACEFUL) return texto("pacifico");
        if (ocupado(mundo, pos)) return texto("ocupado");
        Vec3 meio = Vec3.atBottomCenterOf(pos).add(0.0D, 1.0D, 0.0D);
        Vec3 direcao = new Vec3(meio.x - jogador.getX(), 0.0D, meio.z - jogador.getZ());
        Magia.ritual(mundo, meio, direcao.lengthSqr() < 0.01D ? new Vec3(0.0D, 0.0D, 1.0D) : direcao.normalize());
        return texto("comecou");
    }

    private static boolean ocupado(ServerLevel mundo, BlockPos pos) {
        return !mundo.getEntitiesOfClass(Invocador.class, new AABB(pos).inflate(128.0D), Invocador::isAlive).isEmpty()
                || !mundo.getEntitiesOfClass(Magia.class, new AABB(pos).inflate(64.0D), m -> m.tipo() == Magia.Tipo.RITUAL).isEmpty();
    }

    public static List<Item> emblemas() {
        List<Item> r = new ArrayList<>();
        for (Race povo : Race.values()) r.add(ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(com.povosdomundo.PovosDoMundo.MOD_ID, "emblema_" + povo.name().toLowerCase(java.util.Locale.ROOT))));
        return r;
    }

    private static Component texto(String chave) {
        return Component.translatable("altar.povosdomundo." + chave);
    }

    /** So clarao e barulho: nao queima nem fere. */
    static void relampago(ServerLevel mundo, Vec3 onde) {
        LightningBolt raio = EntityType.LIGHTNING_BOLT.create(mundo);
        if (raio == null) return;
        raio.moveTo(Magia.piso(mundo, onde));
        raio.setVisualOnly(true);
        mundo.addFreshEntity(raio);
    }

    /** Fim do ritual: ele aparece do outro lado do altar, de frente para quem o chamou. */
    static void chegar(ServerLevel mundo, Vec3 altar, Vec3 direcao) {
        Invocador boss = ModEntities.INVOCADOR.get().create(mundo);
        if (boss == null) return;
        Vec3 onde = altar;
        for (float giro : new float[]{0.0F, 0.6F, -0.6F, 1.2F, -1.2F, 2.0F, -2.0F, 3.14F}) {      // o primeiro lado com espaco para ele
            Vec3 p = Magia.piso(mundo, altar.add(direcao.scale(DISTANCIA).yRot(giro)));
            boss.setPos(p);
            if (!mundo.noCollision(boss)) continue;
            onde = p;
            break;
        }
        float giro = (float) Math.toDegrees(Math.atan2(onde.x - altar.x, altar.z - onde.z));
        boss.moveTo(onde.x, onde.y, onde.z, giro, 0.0F);
        boss.setYBodyRot(giro);
        boss.setYHeadRot(giro);
        boss.finalizeSpawn(mundo, mundo.getCurrentDifficultyAt(BlockPos.containing(onde)), MobSpawnType.TRIGGERED, null, null);
        boss.nascerNoAltar(BlockPos.containing(altar.subtract(0.0D, 0.5D, 0.0D)));
        boss.despertar();
        mundo.addFreshEntity(boss);
        relampago(mundo, onde);
        mundo.playSound(null, onde.x, onde.y, onde.z, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 2.0F, 1.3F);
        mundo.sendParticles(ParticleTypes.REVERSE_PORTAL, onde.x, onde.y + 1.4D, onde.z, 160, 0.8D, 1.4D, 0.8D, 0.12D);
        for (Player p : mundo.players()) if (p.distanceToSqr(onde) < 96.0D * 96.0D) p.displayClientMessage(texto("chegou"), true);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource sorte) {
        double a = sorte.nextDouble() * Math.PI * 2.0D;
        level.addParticle(Orbe.de(sorte.nextInt(3)).particula, pos.getX() + 0.5D + Math.cos(a) * 0.6D, pos.getY() + 1.05D, pos.getZ() + 0.5D + Math.sin(a) * 0.6D, 0.0D, 0.02D, 0.0D);
    }
}
