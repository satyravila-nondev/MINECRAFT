package com.povosdomundo.ferramentas;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Mapa-Charada: em vez de um X, tres versos dizem como e o lugar, para que lado e quantos passos.
 * O tesouro e sorteado ao abrir o mapa, em terreno que pode nem existir ainda; a cova aparece quando o dono do mapa chega perto.
 */
public class MapaCharadaItem extends Item {

    private static final String X = "CovaX", Z = "CovaZ", Y = "CovaY", LUGAR = "Lugar", DIRECAO = "Direcao", PASSOS = "Passos";
    private static final int PERTO = 40, CHEGOU = 12;

    public MapaCharadaItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player quem, InteractionHand mao) {
        ItemStack mapa = quem.getItemInHand(mao);
        if (!(mundo instanceof ServerLevel s)) return InteractionResultHolder.success(mapa);
        if (!aberto(mapa)) {
            if (mundo.dimension() != Level.OVERWORLD) {
                quem.displayClientMessage(Ferramentas.texto("mapa.so_na_superficie").withStyle(ChatFormatting.GRAY), true);
                return InteractionResultHolder.fail(mapa);
            }
            sortear(mapa, s, quem.blockPosition(), quem.getRandom());
            mundo.playSound(null, quem.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.7F);
        }
        versos(mapa).forEach(v -> quem.sendSystemMessage(v.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)));
        if (mapa.getTag().contains(Y) && longe(mapa, quem) < CHEGOU) quem.displayClientMessage(Ferramentas.texto("mapa.aqui").withStyle(ChatFormatting.GREEN), true);
        return InteractionResultHolder.consume(mapa);
    }

    public static boolean aberto(ItemStack mapa) {
        return mapa.hasTag() && mapa.getTag().contains(X);
    }

    /** Escolhe um lugar em terra firme, sem gerar o terreno: o mundo sabe o bioma de antemao. */
    public static void sortear(ItemStack mapa, ServerLevel mundo, BlockPos daqui, RandomSource sorte) {
        int menos = FerramentasConfig.MAPA_MINIMO.get(), mais = Math.max(menos + 1, FerramentasConfig.MAPA_MAXIMO.get());
        BlockPos onde = daqui;
        Holder<Biome> bioma = null;
        for (int i = 0; i < 60; i++) {
            double giro = sorte.nextDouble() * Math.PI * 2.0D, d = menos + sorte.nextDouble() * (mais - menos);
            onde = daqui.offset((int) (Math.cos(giro) * d), 0, (int) (Math.sin(giro) * d));
            bioma = mundo.getUncachedNoiseBiome(onde.getX() >> 2, 72 >> 2, onde.getZ() >> 2);
            if (!bioma.is(BiomeTags.IS_OCEAN) && !bioma.is(BiomeTags.IS_RIVER) && mundo.getWorldBorder().isWithinBounds(onde)) break;
        }
        CompoundTag t = mapa.getOrCreateTag();
        t.putInt(X, onde.getX());
        t.putInt(Z, onde.getZ());
        t.putString(LUGAR, lugar(bioma));
        t.putString(DIRECAO, Ferramentas.direcao(onde.getX() - daqui.getX(), onde.getZ() - daqui.getZ()));
        t.putInt(PASSOS, (int) Math.round(Math.sqrt(onde.atY(0).distSqr(daqui.atY(0))) / 10.0D) * 10);
    }

    private static String lugar(Holder<Biome> b) {
        if (b.is(Tags.Biomes.IS_SNOWY)) return "neve";
        if (b.is(BiomeTags.IS_BADLANDS)) return "barro";
        if (b.is(Tags.Biomes.IS_DESERT)) return "deserto";
        if (b.is(BiomeTags.IS_JUNGLE)) return "selva";
        if (b.is(Tags.Biomes.IS_SWAMP)) return "pantano";
        if (b.is(BiomeTags.IS_SAVANNA)) return "savana";
        if (b.is(BiomeTags.IS_TAIGA)) return "pinheiros";
        if (b.is(BiomeTags.IS_FOREST)) return "floresta";
        if (b.is(BiomeTags.IS_BEACH)) return "praia";
        if (b.is(BiomeTags.IS_MOUNTAIN)) return "montanha";
        return "campo";
    }

    public static List<Component> versos(ItemStack mapa) {
        CompoundTag t = mapa.getTag();
        return List.of(Ferramentas.texto("charada." + t.getString(LUGAR)), Ferramentas.texto("rumo." + t.getString(DIRECAO)), Ferramentas.texto("passos", t.getInt(PASSOS)));
    }

    private static double longe(ItemStack mapa, Entity quem) {
        CompoundTag t = mapa.getTag();
        return Math.hypot(quem.getX() - t.getInt(X) - 0.5D, quem.getZ() - t.getInt(Z) - 0.5D);
    }

    @Override
    public void inventoryTick(ItemStack mapa, Level mundo, Entity quem, int vaga, boolean naMao) {
        if (mundo.getGameTime() % 20L != 0L || !(mundo instanceof ServerLevel s) || mundo.dimension() != Level.OVERWORLD || !aberto(mapa)) return;
        CompoundTag t = mapa.getTag();
        if (longe(mapa, quem) > PERTO) return;
        if (!t.contains(Y)) {
            BlockPos cova = enterrar(s, new BlockPos(t.getInt(X), 0, t.getInt(Z)));
            if (cova == null) return;
            t.putInt(X, cova.getX());
            t.putInt(Y, cova.getY());
            t.putInt(Z, cova.getZ());
        }
        BlockPos cova = new BlockPos(t.getInt(X), t.getInt(Y), t.getInt(Z));
        if (mundo.isLoaded(cova) && mundo.getBlockState(cova).is(Ferramentas.COVA.get())) {
            s.sendParticles(ParticleTypes.SOUL, cova.getX() + 0.5D, cova.getY() + 0.6D, cova.getZ() + 0.5D, 2, 0.3D, 0.1D, 0.3D, 0.02D);
        }
    }

    /** Procura chao seco em volta do ponto sorteado. Nulo enquanto o terreno nao carregou. */
    @Nullable
    static BlockPos enterrar(ServerLevel mundo, BlockPos meio) {
        for (BlockPos q : BlockPos.spiralAround(meio, 10, net.minecraft.core.Direction.EAST, net.minecraft.core.Direction.SOUTH)) {
            if (!mundo.hasChunkAt(q)) continue;
            BlockPos alto = mundo.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q);
            BlockState chao = mundo.getBlockState(alto.below()), aqui = mundo.getBlockState(alto);
            if (!aqui.canBeReplaced() || !aqui.getFluidState().isEmpty() || !chao.isFaceSturdy(mundo, alto.below(), net.minecraft.core.Direction.UP) || chao.hasBlockEntity()) continue;
            mundo.setBlock(alto, Ferramentas.COVA.get().defaultBlockState(), 3);
            return alto.immutable();
        }
        return null;
    }

    /** Aberta a cova, o mapa dela se desfaz. */
    static void gastar(Player quem, BlockPos cova) {
        for (int i = 0; i < quem.getInventory().getContainerSize(); i++) {
            ItemStack m = quem.getInventory().getItem(i);
            if (m.getItem() instanceof MapaCharadaItem && aberto(m) && m.getTag().contains(Y)
                    && cova.equals(new BlockPos(m.getTag().getInt(X), m.getTag().getInt(Y), m.getTag().getInt(Z)))) {
                m.shrink(1);
                return;
            }
        }
    }

    @Override
    public boolean isFoil(ItemStack mapa) {
        return mapa.hasTag() && mapa.getTag().contains(Y);
    }

    @Override
    public void appendHoverText(ItemStack mapa, @Nullable Level mundo, List<Component> linhas, TooltipFlag modo) {
        if (aberto(mapa)) versos(mapa).forEach(v -> linhas.add(v.copy().withStyle(ChatFormatting.GOLD, ChatFormatting.ITALIC)));
        else linhas.add(Ferramentas.texto("mapa.abra").withStyle(ChatFormatting.DARK_GRAY));
    }
}
