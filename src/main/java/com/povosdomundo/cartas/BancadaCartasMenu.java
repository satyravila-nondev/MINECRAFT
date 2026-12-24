package com.povosdomundo.cartas;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.function.Predicate;

/**
 * A tela que o Colecionador abre.
 * Esquerda: 3 cartas iguais viram 1 do nivel seguinte.
 * Direita: arma com cartas; a ultima carta aparece ao lado e sai da arma quando o jogador a pega.
 */
public class BancadaCartasMenu extends AbstractContainerMenu {

    public static final int FUSAO = 3;                 // slots 0-2
    public static final int SLOT_FUNDIDA = FUSAO;
    public static final int SLOT_ARMA = FUSAO + 1;
    public static final int SLOT_RETIRADA = FUSAO + 2;
    private static final int INVENTARIO = FUSAO + 3;
    /** Posicoes das cartas, em leque ao redor do resultado. */
    public static final int[][] POS = {{18, 38}, {48, 24}, {78, 38}};

    private final ContainerLevelAccess acesso;
    private final Predicate<Player> perto;
    private final Container cartas = vigiado(FUSAO);
    private final Container arma = vigiado(1);
    private final Container fundida = new SimpleContainer(1);
    private final Container retirada = new SimpleContainer(1);

    public BancadaCartasMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL, p -> true);
    }

    /** Sem um acesso de verdade, o que ficar na tela se perde ao fechar: o servidor sempre passa o dele. */
    public BancadaCartasMenu(int id, Inventory inv, ContainerLevelAccess acesso, Predicate<Player> perto) {
        super(Cartas.BANCADA_MENU.get(), id);
        this.acesso = acesso;
        this.perto = perto;
        for (int i = 0; i < FUSAO; i++) {
            addSlot(new Slot(cartas, i, POS[i][0], POS[i][1]) {
                @Override public boolean mayPlace(ItemStack s) { return s.getItem() instanceof CartaItem c && Cartas.fundir(c) != null; }
                @Override public int getMaxStackSize() { return 1; }
            });
        }
        addSlot(new Saida(fundida, 48, 60) {
            @Override public void onTake(Player p, ItemStack s) {
                for (int i = 0; i < FUSAO; i++) cartas.removeItem(i, 1);
                som(true);
                super.onTake(p, s);
            }
        });
        addSlot(new Slot(arma, 0, 116, 48) {
            @Override public boolean mayPlace(ItemStack s) { return Encaixes.aceitaCartas(s); }
            @Override public int getMaxStackSize() { return 1; }
        });
        addSlot(new Saida(retirada, 148, 48) {
            @Override public void onTake(Player p, ItemStack s) {
                Encaixes.retirarUltima(arma.getItem(0));
                arma.setChanged();
                som(false);
                super.onTake(p, s);
            }
        });
        for (int l = 0; l < 3; l++) {
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 98 + l * 18));
        }
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 156));
    }

    private abstract static class Saida extends Slot {
        Saida(Container c, int x, int y) { super(c, 0, x, y); }
        @Override public boolean mayPlace(ItemStack s) { return false; }
    }

    private Container vigiado(int tamanho) {
        return new SimpleContainer(tamanho) {
            @Override public void setChanged() {
                super.setChanged();
                BancadaCartasMenu.this.slotsChanged(this);
            }
        };
    }

    private void som(boolean fusao) {
        acesso.execute((level, pos) -> level.playSound(null, pos,
                fusao ? SoundEvents.ENCHANTMENT_TABLE_USE : SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.1F));
    }

    @Override
    public void slotsChanged(Container c) {
        super.slotsChanged(c);
        if (c == cartas) fundida.setItem(0, resultadoDaFusao());
        if (c == arma) retirada.setItem(0, Encaixes.retirarUltima(arma.getItem(0).copy()));
    }

    private ItemStack resultadoDaFusao() {
        ItemStack primeira = cartas.getItem(0);
        if (!(primeira.getItem() instanceof CartaItem carta)) return ItemStack.EMPTY;
        for (int i = 1; i < FUSAO; i++) {
            if (!cartas.getItem(i).is(carta)) return ItemStack.EMPTY;
        }
        CartaItem proxima = Cartas.fundir(carta);
        return proxima == null ? ItemStack.EMPTY : new ItemStack(proxima);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem();
        ItemStack antes = s.copy();
        if (indice < INVENTARIO) {
            if (!moveItemStackTo(s, INVENTARIO, slots.size(), true)) return ItemStack.EMPTY;
            slot.onQuickCraft(s, antes);
        } else if (s.getItem() instanceof CartaItem) {
            // cada espaco aceita uma carta: repete ate encher os 3
            while (!s.isEmpty() && moveItemStackTo(s, 0, FUSAO, false)) { }
            if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(s, SLOT_ARMA, SLOT_ARMA + 1, false)) {
            return ItemStack.EMPTY;
        }
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, s);
        return indice < FUSAO || indice >= INVENTARIO ? ItemStack.EMPTY : antes;   // um clique com shift = uma leva de cartas
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack s, Slot slot) {
        return !(slot instanceof Saida) && super.canTakeItemForPickAll(s, slot);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        acesso.execute((level, pos) -> {
            clearContainer(player, cartas);
            clearContainer(player, arma);
        });
    }

    @Override
    public boolean stillValid(Player player) {
        return perto.test(player);
    }
}
