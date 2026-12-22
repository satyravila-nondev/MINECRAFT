package com.povosdomundo.cartas;

import com.povosdomundo.PovosDoMundo;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import javax.annotation.Nullable;
import java.util.List;

/** Carta de criatura. No inventario, segure a carta e clique com o botao direito na arma ou armadura para encaixar. */
public class CartaItem extends Item {

    private static final String TXT = "carta." + PovosDoMundo.MOD_ID + ".";

    private final TipoCarta tipo;
    private final NivelCarta nivel;

    public CartaItem(TipoCarta tipo, NivelCarta nivel) {
        super(new Item.Properties().stacksTo(64));
        this.tipo = tipo;
        this.nivel = nivel;
    }

    public TipoCarta tipo() {
        return tipo;
    }

    public NivelCarta nivel() {
        return nivel;
    }

    /** Valor como aparece na carta: 6 = 6% nos atributos em porcentagem. */
    public double valor() {
        return tipo.campeao() ? 0.0D : tipo.atributo.valor(nivel);
    }

    /** Efeitos dos Campeoes so valem em armas. */
    public Atributo.Local local() {
        return tipo.campeao() ? Atributo.Local.ARMA : tipo.atributo.local;
    }

    public MutableComponent textoDoLocal() {
        return Component.translatable(TXT + "local." + local().name().toLowerCase(java.util.Locale.ROOT));
    }

    /** Texto do efeito, por exemplo "+1.5 de dano" ou "+3% de velocidade". */
    public MutableComponent efeito() {
        if (tipo.campeao()) {
            return Component.translatable(TXT + "efeito." + tipo.id);
        }
        return Component.translatable(TXT + "atributo." + tipo.atributo.id(), tipo.atributo.numero(nivel));
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(TXT + "nome", Component.translatable("entity." + PovosDoMundo.MOD_ID + "." + tipo.id),
                Component.translatable(TXT + "nivel." + nivel.id)).withStyle(nivel.cor);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return nivel.ordinal() >= NivelCarta.LENDARIA.ordinal();
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> linhas, TooltipFlag flag) {
        linhas.add(efeito().withStyle(ChatFormatting.BLUE));
        linhas.add(textoDoLocal().withStyle(ChatFormatting.GRAY));
        linhas.add(Component.translatable(TXT + "como_encaixar").withStyle(ChatFormatting.GRAY));
        linhas.add(Component.translatable(TXT + "como_ver").withStyle(ChatFormatting.GRAY));
        if (nivel.ordinal() < NivelCarta.LENDARIA.ordinal()) {
            linhas.add(Component.translatable(TXT + "como_fundir").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** Botao direito com a carta na mao abre a carta em tela cheia. */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.povosdomundo.cartas.cliente.CartaScreen.abrir(this));
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack carta, Slot slot, ClickAction acao, Player player) {
        ItemStack arma = slot.getItem();
        if (acao != ClickAction.SECONDARY || !Encaixes.aceitaCartas(arma) || !slot.allowModification(player)) {
            return false;
        }
        Encaixes.Resultado r = Encaixes.encaixar(arma, this);
        if (!r.aceita()) {
            player.playSound(SoundEvents.VILLAGER_NO, 0.6F, 1.2F);
            return true;                       // evita trocar a carta de lugar com a arma sem querer
        }
        carta.shrink(1);
        slot.setChanged();
        if (!r.devolvida().isEmpty() && !player.level().isClientSide) {
            player.getInventory().placeItemBackInInventory(r.devolvida());
        }
        player.playSound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.0F + nivel.ordinal() * 0.1F);
        return true;
    }
}
