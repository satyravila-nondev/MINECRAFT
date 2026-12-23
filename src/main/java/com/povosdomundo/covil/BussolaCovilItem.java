package com.povosdomundo.covil;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.item.BussolaItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

import javax.annotation.Nullable;
import java.util.List;

/** Aponta para o covil mais proximo e diz em que altura cavar. */
public class BussolaCovilItem extends Item {

    /** Em celulas da grade de covis. */
    private static final int ALCANCE = 12;

    public BussolaCovilItem() {
        super(new Properties().stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player quem, InteractionHand mao) {
        ItemStack bussola = quem.getItemInHand(mao);
        if (!(level instanceof ServerLevel mundo)) return InteractionResultHolder.success(bussola);
        quem.getCooldowns().addCooldown(this, 60);
        BlockPos ninho = mundo.dimension() == Level.OVERWORLD ? procurar(mundo, quem.blockPosition()) : null;
        if (ninho == null) {
            quem.displayClientMessage(Covis.texto("bussola.nada").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(bussola);
        }
        BussolaItem.apontar(bussola, ninho, 0);
        int blocos = (int) Math.sqrt(quem.blockPosition().atY(0).distSqr(ninho.atY(0)));
        quem.displayClientMessage(Covis.texto("bussola.achou", blocos, ninho.getY()).withStyle(ChatFormatting.GOLD), true);
        mundo.playSound(null, quem.blockPosition(), SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.PLAYERS, 1.0F, 0.7F);
        return InteractionResultHolder.consume(bussola);
    }

    /** O meio do covil mais proximo, na altura do chao dele. */
    @Nullable
    public static BlockPos procurar(ServerLevel mundo, BlockPos daqui) {
        var todas = mundo.registryAccess().registryOrThrow(Registries.STRUCTURE);
        Structure covil = todas.get(new ResourceLocation(PovosDoMundo.MOD_ID, "covil_guardiao"));
        if (covil == null) return null;
        var achado = mundo.getChunkSource().getGenerator().findNearestMapStructure(mundo, HolderSet.direct(todas.wrapAsHolder(covil)), daqui, ALCANCE, false);
        if (achado == null) return null;
        BlockPos canto = achado.getFirst();
        var inicio = mundo.getChunk(canto.getX() >> 4, canto.getZ() >> 4, net.minecraft.world.level.chunk.ChunkStatus.STRUCTURE_STARTS).getStartForStructure(covil);
        if (inicio == null || !inicio.isValid()) return canto;
        return ninhoDe(inicio.getBoundingBox());
    }

    /** O ninho fica sempre no meio do desenho, tres blocos acima do fundo. */
    public static BlockPos ninhoDe(BoundingBox covil) {
        return covil.getCenter().atY(covil.minY() + 3);
    }

    @Override
    public void appendHoverText(ItemStack bussola, @Nullable Level level, List<Component> linhas, TooltipFlag modo) {
        GlobalPos alvo = BussolaItem.alvo(bussola);
        if (alvo != null) linhas.add(Covis.texto("bussola.aponta", alvo.pos().getY()).withStyle(ChatFormatting.GOLD));
    }
}
