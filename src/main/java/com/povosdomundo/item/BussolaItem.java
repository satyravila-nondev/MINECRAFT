package com.povosdomundo.item;

import com.povosdomundo.entity.Race;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import javax.annotation.Nullable;
import java.util.List;

/** Com o botao direito, acha a cidade mais proxima do povo e guarda o lugar; daqui em diante a agulha aponta para ela. */
public class BussolaItem extends Item {

    private static final String NBT_ALVO = "Alvo", NBT_NOME = "Nome";
    /** Em celulas da grade de cidades (48 a 64 chunks cada). */
    private static final int ALCANCE = 24;
    private static final int ESPERA = 60;

    private final Race povo;

    public BussolaItem(Race povo) {
        super(new Properties().stacksTo(1));
        this.povo = povo;
    }

    private Lugar.Tipo tipo() {
        return Lugar.Tipo.valueOf(povo.name());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player quem, InteractionHand mao) {
        ItemStack bussola = quem.getItemInHand(mao);
        if (!(level instanceof ServerLevel mundo)) return InteractionResultHolder.success(bussola);
        quem.getCooldowns().addCooldown(this, ESPERA);
        BlockPos cidade = mundo.dimension() == Level.OVERWORLD ? procurar(mundo, tipo(), quem.blockPosition()) : null;
        if (cidade == null) {
            quem.displayClientMessage(Component.translatable("bussola.povosdomundo." + (mundo.dimension() == Level.OVERWORLD ? "nada" : "longe")).withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(bussola);
        }
        int nome = Lugar.nome(mundo.getSeed(), new ChunkPos(cidade));
        apontar(bussola, cidade, nome);
        int blocos = (int) Math.sqrt(quem.blockPosition().atY(0).distSqr(cidade.atY(0)));
        quem.displayClientMessage(Component.translatable("bussola.povosdomundo.achou", Lugar.titulo(tipo(), nome), blocos).withStyle(ChatFormatting.GOLD), true);
        mundo.playSound(null, quem.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 1.0F);
        return InteractionResultHolder.consume(bussola);
    }

    @Nullable
    public static BlockPos procurar(ServerLevel mundo, Lugar.Tipo tipo, BlockPos daqui) {
        return procurar(mundo, tipo, daqui, ALCANCE);
    }

    @Nullable
    public static BlockPos procurar(ServerLevel mundo, Lugar.Tipo tipo, BlockPos daqui, int alcance) {
        Structure estrutura = tipo.estrutura(mundo);
        if (estrutura == null) return null;
        var achado = mundo.getChunkSource().getGenerator().findNearestMapStructure(mundo,
                HolderSet.direct(mundo.registryAccess().registryOrThrow(Registries.STRUCTURE).wrapAsHolder(estrutura)), daqui, alcance, false);
        return achado == null ? null : achado.getFirst();
    }

    public static void apontar(ItemStack bussola, BlockPos cidade, int nome) {
        CompoundTag tag = bussola.getOrCreateTag();
        tag.put(NBT_ALVO, NbtUtils.writeBlockPos(cidade));
        tag.putInt(NBT_NOME, nome);
    }

    /** Para onde a agulha aponta; sem nada guardado, ela gira a toa. */
    @Nullable
    public static GlobalPos alvo(ItemStack bussola) {
        CompoundTag tag = bussola.getTag();
        return tag == null || !tag.contains(NBT_ALVO, Tag.TAG_COMPOUND) ? null : GlobalPos.of(Level.OVERWORLD, NbtUtils.readBlockPos(tag.getCompound(NBT_ALVO)));
    }

    @Override
    public void appendHoverText(ItemStack bussola, @Nullable Level level, List<Component> linhas, TooltipFlag modo) {
        if (alvo(bussola) != null) {
            linhas.add(Component.translatable("bussola.povosdomundo.aponta", Lugar.titulo(tipo(), bussola.getOrCreateTag().getInt(NBT_NOME))).withStyle(ChatFormatting.GOLD));
        }
    }
}
