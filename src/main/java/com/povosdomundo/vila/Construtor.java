package com.povosdomundo.vila;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceVillager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Quem ergue a obra. O trabalho e uma fila de passos numerados: tirar mato e morro de cima para baixo, firmar a base e por os blocos, um por um.
 * So o numero do passo e gravado; o morador que aparece trabalhando e refeito sempre que alguem chega perto.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class Construtor {

    private enum Fez { BLOCO, NADA, ESPERA }

    private static final int SEM_VIZINHOS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final Map<UUID, RaceVillager> TRABALHANDO = new HashMap<>();

    static int limpeza(Planta p) {
        return p.colunas.size() * p.altura;
    }

    static int base(Planta p) {
        return p.colunas.size() * Terreno.FUNDACAO;
    }

    // ------------------------------------------------------------------ a cada tick
    @SubscribeEvent
    public static void aoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel mundo) || mundo.dimension() != Level.OVERWORLD) return;
        long agora = mundo.getGameTime();
        Vilas vilas = Vilas.de(mundo.getServer());
        for (Vilas.Vila v : vilas.todas()) {
            Obra o = v.atual();
            if (o == null) continue;
            if (!alguemPerto(mundo, v, o)) {
                dispensar(v.dono);
                continue;
            }
            if (!o.completa()) {
                if (agora % 20 == 0) cantos(mundo, o);
                continue;
            }
            RaceVillager quem = chamar(mundo, v, o);
            if (quem != null && !quem.getOffhandItem().is(v.esquadro(o.oque.povo).pilha().getItem())) quem.setItemSlot(EquipmentSlot.OFFHAND, v.esquadro(o.oque.povo).pilha());
            // tirar mato vai mais rapido que construir
            int porSegundo = v.esquadro(o.oque.povo).blocosPorSegundo() * (o.passo < limpeza(o.planta()) + base(o.planta()) ? 4 : 1);
            int agoraMesmo = (int) ((agora + 1) * porSegundo / 20 - agora * porSegundo / 20);
            if (agoraMesmo > 0) trabalhar(mundo, v, o, agoraMesmo, quem);
            if (!o.pronta) acompanhar(mundo, o, quem, agora);
            if (agora % 20 == 0 && quem != null && quem.hasCustomName()) v.construtores.put(quem.race(), quem.getCustomName().getString());      // alguem pode ter usado uma etiqueta
            vilas.setDirty();
        }
    }

    private static boolean alguemPerto(ServerLevel mundo, Vilas.Vila v, Obra o) {
        BoundingBox c = o.caixa();
        if (!mundo.hasChunksAt(c.minX(), c.minZ(), c.maxX(), c.maxZ())) return false;
        double raio = VilaConfig.PERTO.get();
        for (ServerPlayer p : mundo.players()) {
            if (!p.isSpectator() && v.participa(p) && p.distanceToSqr(c.getCenter().getX(), p.getY(), c.getCenter().getZ()) <= raio * raio) return true;
        }
        return false;
    }

    /** Enquanto os materiais nao chegam, quatro faiscas mostram onde vai ser. */
    private static void cantos(ServerLevel mundo, Obra o) {
        BoundingBox c = o.caixa();
        for (int i = 0; i < 4; i++) {
            mundo.sendParticles(ParticleTypes.END_ROD, (i & 1) == 0 ? c.minX() : c.maxX() + 1, c.minY() + 1.4D, (i & 2) == 0 ? c.minZ() : c.maxZ() + 1, 3, 0.05D, 0.4D, 0.05D, 0.0D);
        }
    }

    // ------------------------------------------------------------------ os passos
    /** Faz ate tantos blocos, pulando de uma vez os passos em que nao ha nada a fazer. quem pode ser nulo. */
    public static void trabalhar(ServerLevel mundo, Vilas.Vila v, Obra o, int quantos, RaceVillager quem) {
        Planta p = o.planta();
        int total = limpeza(p) + base(p) + p.blocos.size();
        for (int olhou = 0; quantos > 0 && o.passo < total && olhou < 4000; olhou++) {
            Fez fez = passo(mundo, o, p, o.passo);
            if (fez == Fez.ESPERA) {
                Vilas.avisarPerto(mundo, v, o, Vilas.texto("licenca").withStyle(ChatFormatting.YELLOW));
                return;
            }
            o.passo++;
            if (fez == Fez.BLOCO) {
                quantos--;
                if (quem != null) quem.swing(InteractionHand.MAIN_HAND, true);
            }
        }
        if (o.passo < total) return;
        o.pronta = true;
        o.entregues.clear();
        BlockPos meio = o.caixa().getCenter();
        mundo.playSound(null, meio, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 1.0F, 0.8F);
        mundo.sendParticles(ParticleTypes.HAPPY_VILLAGER, meio.getX() + 0.5D, meio.getY() + 1.0D, meio.getZ() + 0.5D, 80, p.largura / 2.5D, p.altura / 3.0D, p.fundo / 2.5D, 0.0D);
        Vilas.avisar(mundo.getServer(), v, Vilas.texto("pronta", o.oque.nome()).withStyle(ChatFormatting.GOLD));
        dispensar(v.dono);
    }

    /** Onde o passo acontece: o construtor anda ate la. */
    private static BlockPos lugar(Obra o, Planta p, int passo) {
        int colunas = p.colunas.size(), limpar = limpeza(p), base = base(p);
        if (passo < limpar + base) {
            int[] c = p.colunas.get(passo % colunas);
            return o.canto.offset(c[0], passo < limpar ? p.altura - passo / colunas : -1 - (passo - limpar) / colunas, c[1]);
        }
        Planta.Bloco b = p.blocos.get(Math.min(p.blocos.size() - 1, passo - limpar - base));
        return o.canto.offset(b.x(), b.y(), b.z());
    }

    private static Fez passo(ServerLevel mundo, Obra o, Planta p, int passo) {
        BlockPos onde = lugar(o, p, passo);
        BlockState ha = mundo.getBlockState(onde);
        int limpar = limpeza(p), base = base(p);
        if (passo < limpar) {
            if (ha.isAir() || !Terreno.mato(ha) && !Terreno.natural(ha) && !ha.is(BlockTags.LOGS)) return Fez.NADA;
            for (BlockPos q = onde.above(); onde.getY() == o.canto.getY() + p.altura && arvore(mundo.getBlockState(q)); q = q.above()) mundo.setBlock(q, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            mundo.setBlock(onde, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            poeira(mundo, onde, ha);
            return Fez.BLOCO;
        }
        if (passo < limpar + base) {
            // so onde o chao sumiu depois do combinado: embaixo de chao firme pode haver um porao
            if (!Terreno.livre(mundo.getBlockState(onde.atY(o.canto.getY())))) return Fez.NADA;
            boolean continua = passo - limpar < p.colunas.size() || mundo.getBlockState(onde.above()).is(Blocks.COBBLESTONE);
            if (!continua || !Terreno.livre(ha)) return Fez.NADA;
            mundo.setBlock(onde, Blocks.COBBLESTONE.defaultBlockState(), SEM_VIZINHOS);
            return Fez.BLOCO;
        }
        Planta.Bloco b = p.blocos.get(passo - limpar - base);
        if (ha == b.estado() || b.terra() && !Terreno.livre(ha) || !Terreno.livre(ha) && !Terreno.natural(ha) && !(b.y() == 0 && ha.is(BlockTags.LOGS))) return Fez.NADA;
        var forma = b.estado().getCollisionShape(mundo, onde);
        if (!forma.isEmpty()) {
            AABB corpo = forma.bounds().move(onde).deflate(0.01D);
            for (Player j : mundo.players()) if (!j.isSpectator() && j.getBoundingBox().intersects(corpo)) return Fez.ESPERA;
        }
        mundo.setBlock(onde, b.estado(), SEM_VIZINHOS);
        var som = b.estado().getSoundType(mundo, onde, null);
        mundo.playSound(null, onde, som.getPlaceSound(), SoundSource.BLOCKS, (som.getVolume() + 1.0F) / 2.5F, som.getPitch() * 0.85F);
        poeira(mundo, onde, b.estado());
        return Fez.BLOCO;
    }

    private static boolean arvore(BlockState b) {
        return b.is(BlockTags.LOGS) || b.is(BlockTags.LEAVES);
    }

    private static void poeira(ServerLevel mundo, BlockPos onde, BlockState b) {
        mundo.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, b), onde.getX() + 0.5D, onde.getY() + 0.5D, onde.getZ() + 0.5D, 6, 0.3D, 0.3D, 0.3D, 0.05D);
    }

    /** Ergue tudo de uma vez, sem vila nem conferencia. Para as fotos e os testes. */
    public static void erguerJa(ServerLevel mundo, Construcao c, BlockPos canto, int giro) {
        Obra o = new Obra(c, canto, giro, Planta.de(c, giro).materiais(), 0);
        Planta p = o.planta();
        for (int i = 0; i < limpeza(p) + base(p) + p.blocos.size(); i++) passo(mundo, o, p, i);
    }

    /** Uma construcao ja pronta na vila. Para as fotos. */
    public static Obra ergueNaVila(ServerLevel mundo, Vilas.Vila v, Construcao c, BlockPos canto, int giro) {
        erguerJa(mundo, c, canto, giro);
        Obra o = new Obra(c, canto, giro, Planta.de(c, giro).materiais(), 0);
        o.pronta = true;
        v.obras.add(o);
        return o;
    }

    // ------------------------------------------------------------------ o morador
    /** O morador de cada povo tem o id do proprio povo. */
    static RaceVillager criar(ServerLevel mundo, Race povo) {
        var tipo = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(PovosDoMundo.MOD_ID, povo.name().toLowerCase(Locale.ROOT)));
        return tipo != null && tipo.create(mundo) instanceof RaceVillager r ? r : null;
    }

    private static RaceVillager chamar(ServerLevel mundo, Vilas.Vila v, Obra o) {
        RaceVillager quem = TRABALHANDO.get(v.dono);
        if (quem != null && !quem.isRemoved() && quem.level() == mundo && quem.race() == o.oque.povo) return quem;
        dispensar(v.dono);
        quem = criar(mundo, o.oque.povo);
        if (quem == null) return null;
        quem.virarConstrutor(() -> Vilas.texto("andamento", o.oque.nome(), o.porcento()));
        quem.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(o.oque.povo == Race.ANAO || o.oque.povo == Race.KOBOLD || o.oque.povo == Race.EXILADO ? Items.IRON_PICKAXE : Items.IRON_AXE));
        quem.setCustomName(Component.literal(Vilas.de(mundo.getServer()).nomeDoConstrutor(mundo, v, o.oque.povo)));
        quem.moveTo(beirada(mundo, o, lugar(o, o.planta(), o.passo)));
        mundo.addFreshEntity(quem);
        TRABALHANDO.put(v.dono, quem);
        return quem;
    }

    /** O chao do lado de fora mais perto deste ponto. */
    private static net.minecraft.world.phys.Vec3 beirada(ServerLevel mundo, Obra o, BlockPos alvo) {
        BoundingBox c = o.caixa();
        int oeste = alvo.getX() - c.minX(), leste = c.maxX() - alvo.getX(), norte = alvo.getZ() - c.minZ(), sul = c.maxZ() - alvo.getZ(), menor = Math.min(Math.min(oeste, leste), Math.min(norte, sul));
        int x = menor == oeste ? c.minX() - 1 : menor == leste ? c.maxX() + 1 : alvo.getX(), z = menor == oeste || menor == leste ? alvo.getZ() : menor == norte ? c.minZ() - 1 : c.maxZ() + 1;
        return net.minecraft.world.phys.Vec3.atBottomCenterOf(mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)));
    }

    private static void acompanhar(ServerLevel mundo, Obra o, RaceVillager quem, long agora) {
        if (quem == null) return;
        BlockPos alvo = lugar(o, o.planta(), o.passo);
        quem.getLookControl().setLookAt(alvo.getX() + 0.5D, alvo.getY() + 0.5D, alvo.getZ() + 0.5D, 30.0F, 60.0F);
        double dx = quem.getX() - alvo.getX() - 0.5D, dz = quem.getZ() - alvo.getZ() - 0.5D, longe = dx * dx + dz * dz;
        if (agora % 10 == 0) {
            if (longe > 9.0D) {
                var beira = beirada(mundo, o, alvo);
                if (!quem.getNavigation().moveTo(alvo.getX() + 0.5D, o.canto.getY() + 1.0D, alvo.getZ() + 0.5D, 0.7D)) quem.getNavigation().moveTo(beira.x, beira.y, beira.z, 0.7D);
            } else if (longe < 2.0D) {      // da licenca para o bloco
                var beira = beirada(mundo, o, alvo);
                quem.getNavigation().moveTo(beira.x, beira.y, beira.z, 0.7D);
            }
        }
        if (agora % 40 == 0 && (quem.isInWall() || longe > 144.0D || quem.getY() < o.canto.getY() - 6)) quem.moveTo(beirada(mundo, o, alvo));
    }

    static void dispensar(UUID dono) {
        RaceVillager quem = TRABALHANDO.remove(dono);
        if (quem != null) quem.discard();
    }

    @SubscribeEvent
    public static void aoFechar(ServerStoppedEvent event) {
        TRABALHANDO.clear();
    }

    private Construtor() {}
}
