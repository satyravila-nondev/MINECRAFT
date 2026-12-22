package com.povosdomundo.forja.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.forja.ForjaMenu;
import com.povosdomundo.forja.Melhoria;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Tela da Forja dos Povos (textura gerada por tools/arte/forja.py). */
public class ForjaScreen extends AbstractContainerScreen<ForjaMenu> {

    private static final ResourceLocation FUNDO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/forja_povos.png");
    private static final int CLARO = 0xF4E2BE, FALTA = 0xFF7A60, PAGO = 0x9BE87A;

    public ForjaScreen(ForjaMenu menu, Inventory inv, Component titulo) {
        super(menu, inv, titulo);
        this.imageHeight = 180;
        this.titleLabelY = 9;
        this.inventoryLabelY = 88;
    }

    @Override
    protected void renderBg(GuiGraphics g, float parcial, int mouseX, int mouseY) {
        g.blit(FUNDO, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        Melhoria.Nivel n = menu.proximo();
        if (n == null) return;
        for (int i = ForjaMenu.SLOT_MINERIO; i <= ForjaMenu.SLOT_APOIO; i++) {      // o que falta aparece apagado no lugar
            if (menu.getSlot(i).hasItem()) continue;
            int x = leftPos + ForjaMenu.POS[i][0], y = topPos + ForjaMenu.POS[i][1];
            g.renderFakeItem(new ItemStack(ForjaMenu.pedido(n, i)), x, y);
            g.pose().pushPose();
            g.pose().translate(0.0F, 0.0F, 200.0F);
            g.fill(x, y, x + 16, y + 16, 0x90342A24);
            g.pose().popPose();
        }
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, CLARO, true);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, CLARO, true);
        ItemStack item = menu.getSlot(ForjaMenu.SLOT_ITEM).getItem();
        Melhoria.Nivel n = menu.proximo();
        if (item.isEmpty()) {
            centro(g, Component.translatable("forja.povosdomundo.vazia"), 88, 70, CLARO);
            return;
        }
        centro(g, Component.translatable("forja.povosdomundo.nivel", Melhoria.nivel(item)), ForjaMenu.POS[ForjaMenu.SLOT_ITEM][0] + 8, 58, CLARO);
        if (n == null) {
            centro(g, Component.translatable("forja.povosdomundo.maximo"), 88, 72, 0xFFD24A);
            return;
        }
        for (int i = ForjaMenu.SLOT_MINERIO; i <= ForjaMenu.SLOT_APOIO; i++) {
            centro(g, Component.literal(menu.getSlot(i).getItem().getCount() + "/" + ForjaMenu.quantos(n, i)), ForjaMenu.POS[i][0] + 8, 58, menu.pago(i) ? PAGO : FALTA);
        }
        centro(g, Component.translatable("forja.povosdomundo.nivel", n.numero()), ForjaMenu.POS[ForjaMenu.SLOT_PRONTO][0] + 8, 58, 0xFFD24A);
        centro(g, ganho(item, n), 88, 72, CLARO);
    }

    /** O total do nivel, ja contando os anteriores. */
    public static Component ganho(ItemStack item, Melhoria.Nivel n) {
        if (Melhoria.escudo(item)) return Component.translatable("forja.povosdomundo.escudo", Math.round(n.escudo() * 100.0D));
        if (Encaixes.ehPeca(item)) return Component.translatable("forja.povosdomundo.armadura", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(n.armadura()));
        return Component.translatable("forja.povosdomundo.dano", Math.round(n.dano() * 100.0D));
    }

    private void centro(GuiGraphics g, Component texto, int x, int y, int cor) {
        g.drawString(font, texto, x - font.width(texto) / 2, y, cor, true);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, parcial);
        renderTooltip(g, mouseX, mouseY);
    }
}
