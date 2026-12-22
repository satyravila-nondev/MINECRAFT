package com.povosdomundo.forja;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;

/** Item, minerio e apoio de um lado; do outro, o mesmo item um nivel acima. Nada e gasto ate o jogador pegar o resultado. */
public class ForjaMenu extends AbstractContainerMenu {

    public static final int SLOT_ITEM = 0, SLOT_MINERIO = 1, SLOT_APOIO = 2, SLOT_PRONTO = 3;
    private static final int INVENTARIO = 4;
    /** Posicoes na tela, iguais as de tools/arte/forja.py. */
    public static final int[][] POS = {{26, 38}, {62, 38}, {90, 38}, {138, 38}};

    private final ContainerLevelAccess acesso;
    private final Container entrada = new SimpleContainer(3) {
        @Override public void setChanged() {
            super.setChanged();
            ForjaMenu.this.slotsChanged(this);
        }
    };
    private final Container pronto = new SimpleContainer(1);

    public ForjaMenu(int id, Inventory inv) {
        this(id, inv, ContainerLevelAccess.NULL);
    }

    public ForjaMenu(int id, Inventory inv, ContainerLevelAccess acesso) {
        super(Forja.MENU.get(), id);
        this.acesso = acesso;
        addSlot(new Slot(entrada, SLOT_ITEM, POS[SLOT_ITEM][0], POS[SLOT_ITEM][1]) {
            @Override public boolean mayPlace(ItemStack s) { return Melhoria.aceita(s); }
            @Override public int getMaxStackSize() { return 1; }
        });
        for (int i = SLOT_MINERIO; i <= SLOT_APOIO; i++) {
            int lugar = i;
            addSlot(new Slot(entrada, i, POS[i][0], POS[i][1]) {
                @Override public boolean mayPlace(ItemStack s) { return serve(lugar, s); }
            });
        }
        addSlot(new Slot(pronto, 0, POS[SLOT_PRONTO][0], POS[SLOT_PRONTO][1]) {
            @Override public boolean mayPlace(ItemStack s) { return false; }
            @Override public void onTake(Player p, ItemStack s) {
                Melhoria.Nivel n = proximo();
                if (n != null) {
                    entrada.removeItem(SLOT_MINERIO, n.quantos());
                    entrada.removeItem(SLOT_APOIO, n.quantosApoio());
                    entrada.setItem(SLOT_ITEM, ItemStack.EMPTY);
                }
                ForjaMenu.this.acesso.execute((level, pos) -> level.playSound(null, pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 1.0F, 0.9F));
                super.onTake(p, s);
            }
        });
        for (int l = 0; l < 3; l++) {
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + l * 9 + 9, 8 + c * 18, 98 + l * 18));
        }
        for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 156));
    }

    /** O passo do item que esta na forja; nulo sem item ou no nivel maximo. */
    @Nullable
    public Melhoria.Nivel proximo() {
        return Melhoria.proximo(entrada.getItem(SLOT_ITEM));
    }

    /** Com um item na forja, so entra o que ele pede; sem item, qualquer material de algum nivel. */
    private boolean serve(int lugar, ItemStack s) {
        Melhoria.Nivel n = proximo();
        return n != null ? s.is(pedido(n, lugar)) : entrada.getItem(SLOT_ITEM).isEmpty() && Melhoria.NIVEIS.stream().anyMatch(q -> s.is(pedido(q, lugar)));
    }

    public static Item pedido(Melhoria.Nivel n, int lugar) {
        return lugar == SLOT_MINERIO ? n.minerio() : n.apoio();
    }

    public static int quantos(Melhoria.Nivel n, int lugar) {
        return lugar == SLOT_MINERIO ? n.quantos() : n.quantosApoio();
    }

    /** O material neste lugar basta para o proximo nivel? */
    public boolean pago(int lugar) {
        Melhoria.Nivel n = proximo();
        ItemStack s = entrada.getItem(lugar);
        return n != null && s.is(pedido(n, lugar)) && s.getCount() >= quantos(n, lugar);
    }

    @Override
    public void slotsChanged(Container c) {
        super.slotsChanged(c);
        Melhoria.Nivel n = proximo();
        pronto.setItem(0, n != null && pago(SLOT_MINERIO) && pago(SLOT_APOIO) ? Melhoria.comNivel(entrada.getItem(SLOT_ITEM).copy(), n.numero()) : ItemStack.EMPTY);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int indice) {
        Slot slot = slots.get(indice);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem(), antes = s.copy();
        if (indice == SLOT_PRONTO) {
            if (!moveItemStackTo(s, INVENTARIO, slots.size(), true)) return ItemStack.EMPTY;
            slot.onQuickCraft(s, antes);
        } else if (indice < INVENTARIO) {
            if (!moveItemStackTo(s, INVENTARIO, slots.size(), false)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(s, SLOT_ITEM, SLOT_PRONTO, false)) {
            return ItemStack.EMPTY;
        }
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        if (s.getCount() == antes.getCount()) return ItemStack.EMPTY;
        slot.onTake(player, s);
        return antes;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack s, Slot slot) {
        return slot.container != pronto && super.canTakeItemForPickAll(s, slot);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        acesso.execute((level, pos) -> clearContainer(player, entrada));
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(acesso, player, Forja.BLOCO.get());
    }
}
