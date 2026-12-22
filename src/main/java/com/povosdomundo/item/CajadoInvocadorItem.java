package com.povosdomundo.item;

import com.povosdomundo.forja.Melhoria;
import com.povosdomundo.invocador.Magia;
import com.povosdomundo.invocador.Orbe;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/** Cajado das Tres Orbes: botao direito solta a magia da orbe acesa; agachado, troca de orbe. Quas: Muralha de Gelo. Wex: Tornado. Exort: Meteoro. */
public class CajadoInvocadorItem extends SwordItem {

    private static final String NBT_ORBE = "PovosOrbe";
    private static final double ALCANCE = 24.0D;
    private static final int ESPERA = 140;

    public CajadoInvocadorItem(Tier tier, int dano, float velocidade, Properties propriedades) {
        super(tier, dano, velocidade, propriedades);
    }

    public static Orbe orbe(ItemStack cajado) {
        return Orbe.de(cajado.getTag() == null ? 0 : cajado.getTag().getInt(NBT_ORBE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level mundo, Player jogador, InteractionHand mao) {
        ItemStack cajado = jogador.getItemInHand(mao);
        if (mundo.isClientSide) return InteractionResultHolder.sidedSuccess(cajado, true);
        if (jogador.isSecondaryUseActive()) {
            cajado.getOrCreateTag().putInt(NBT_ORBE, (orbe(cajado).ordinal() + 1) % 3);
            jogador.displayClientMessage(nome(orbe(cajado)), true);
            mundo.playSound(null, jogador.getX(), jogador.getY(), jogador.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.5F, 0.8F + orbe(cajado).ordinal() * 0.3F);
            return InteractionResultHolder.sidedSuccess(cajado, false);
        }
        Vec3 olho = jogador.getEyePosition(), olhar = jogador.getLookAngle();
        Vec3 ponto = mundo.clip(new ClipContext(olho, olho.add(olhar.scale(ALCANCE)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, jogador)).getLocation();
        float forca = (float) Melhoria.fatorDeDano(cajado);
        switch (orbe(cajado)) {
            case QUAS -> {
                Vec3 perto = ponto.distanceTo(olho) > 8.0D ? olho.add(olhar.scale(8.0D)) : ponto;
                Magia.soltar(jogador, Magia.Tipo.MURALHA, Orbe.QUAS, Magia.piso(mundo, perto), olhar, forca);
            }
            case WEX -> Magia.soltar(jogador, Magia.Tipo.TORNADO, Orbe.WEX, Magia.piso(mundo, new Vec3(olho.x, jogador.getY(), olho.z).add(olhar.multiply(1.5D, 0.0D, 1.5D))), olhar, forca);
            case EXORT -> Magia.soltar(jogador, Magia.Tipo.METEORO, Orbe.EXORT, Magia.piso(mundo, ponto), olhar, forca);
        }
        cajado.hurtAndBreak(2, jogador, p -> p.broadcastBreakEvent(mao));
        jogador.awardStat(Stats.ITEM_USED.get(this));
        jogador.getCooldowns().addCooldown(this, ESPERA);
        return InteractionResultHolder.sidedSuccess(cajado, false);
    }

    private static Component nome(Orbe o) {
        return Component.translatable("orbe.povosdomundo." + o.name().toLowerCase(Locale.ROOT)).withStyle(e -> e.withColor(o.cor));
    }

    @Override
    public void appendHoverText(ItemStack cajado, @Nullable Level mundo, List<Component> linhas, TooltipFlag modo) {
        super.appendHoverText(cajado, mundo, linhas, modo);
        linhas.add(Component.translatable("orbe.povosdomundo.acesa").append(" ").append(nome(orbe(cajado))).withStyle(ChatFormatting.GRAY));
    }
}
