package com.povosdomundo.cartas.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.BancadaCartasMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Tela da Bancada de Cartas (textura gerada por tools/arte/cartas.py). */
public class BancadaCartasScreen extends AbstractContainerScreen<BancadaCartasMenu> {

    private static final ResourceLocation FUNDO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/bancada_cartas.png");

    public BancadaCartasScreen(BancadaCartasMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        this.imageHeight = 180;
        this.titleLabelY = 8;
        this.inventoryLabelY = 88;
    }

    @Override
    protected void renderBg(GuiGraphics g, float parcial, int mouseX, int mouseY) {
        g.blit(FUNDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        super.renderLabels(g, mouseX, mouseY);
        int postas = 0;
        for (int i = 0; i < BancadaCartasMenu.FUSAO; i++) {
            if (menu.getSlot(i).hasItem()) postas++;
        }
        String conta = postas + "/" + BancadaCartasMenu.FUSAO;
        g.drawString(font, conta, 13, 22, 0xFFFFFF, false);
        Component arma = Component.translatable("carta.povosdomundo.bancada.retirar");
        g.drawString(font, arma, 140 - font.width(arma) / 2, 34, 0x404040, false);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, parcial);
        renderTooltip(g, mouseX, mouseY);
    }
}
