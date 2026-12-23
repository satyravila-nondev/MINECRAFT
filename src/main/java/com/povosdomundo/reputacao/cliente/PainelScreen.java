package com.povosdomundo.reputacao.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.PovosDoMundo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** A tabua de madeira em que ficam a lista de reputacao e o quadro de recompensas. */
abstract class PainelScreen extends Screen {

    static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/quadro_recompensas.png");
    static final int L = 276, A = 206, FOLHA_L = 244, FOLHA_A = 46, FOLHA_V = 208;
    static final int CLARO = 0xFFF0DFB8, FRACO = 0xFFB49C74, TINTA = 0xFF3A2A1C;

    protected float escala = 1.0F;
    protected int x, y;

    PainelScreen(Component titulo) {
        super(titulo);
    }

    @Override
    protected void init() {
        escala = Math.max(0.5F, Math.min(1.5F, Math.min((height - 8) / (float) A, (width - 8) / (float) L)));
        x = Math.round((width / escala - L) / 2.0F);
        y = Math.round((height / escala - A) / 2.0F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        renderBackground(g);
        g.pose().pushPose();
        g.pose().scale(escala, escala, 1.0F);
        g.blit(TEXTURA, x, y, 0, 0, L, A, 512, 256);
        desenhar(g, Math.round(mouseX / escala), Math.round(mouseY / escala));
        g.pose().popPose();
        super.render(g, mouseX, mouseY, parcial);
    }

    /** Em coordenadas do painel ja na escala. */
    protected abstract void desenhar(GuiGraphics g, int mx, int my);

    protected void letra(GuiGraphics g, Component texto, int px, int py, int largura, int cor, float maximo, boolean sombra) {
        float k = Math.min(maximo, largura / (float) Math.max(1, font.width(texto)));
        g.pose().pushPose();
        g.pose().translate(px, py + (1.0F - k) * 4.0F, 0);
        g.pose().scale(k, k, 1.0F);
        g.drawString(font, texto, 0, 0, cor, sombra);
        g.pose().popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        InputConstants.Key qual = InputConstants.getKey(tecla, scan);
        if (Minecraft.getInstance().options.keyInventory.isActiveAndMatches(qual) || ReputacaoCliente.TECLA.isActiveAndMatches(qual)) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }
}
