package com.povosdomundo.reputacao.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.PovosDoMundo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** A tabua de madeira em que ficam a lista de reputacao e o quadro de recompensas. */
public abstract class PainelScreen extends Screen {

    protected static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/quadro_recompensas.png");
    protected static final int L = 276, A = 206, FOLHA_L = 244, FOLHA_A = 46, FOLHA_V = 208;
    protected static final int CLARO = 0xFFF0DFB8, FRACO = 0xFFB49C74, TINTA = 0xFF3A2A1C;

    protected float escala = 1.0F;
    protected int x, y;

    protected PainelScreen(Component titulo) {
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

    protected void botao(GuiGraphics g, Component t, int bx, int by, int larg, int alt, boolean ativo, int mx, int my) {
        boolean sobre = ativo && dentro(mx, my, bx, by, larg, alt);
        g.fill(bx - 1, by - 1, bx + larg + 1, by + alt + 1, 0xFF20140C);
        g.fill(bx, by, bx + larg, by + alt, ativo ? sobre ? 0xFF9A6A2C : 0xFF6E4A22 : 0xFF6A5E4C);
        g.fill(bx, by, bx + larg, by + 1, ativo ? 0xFFC89A54 : 0xFF82765F);
        float k = Math.min(0.9F, (larg - 6) / (float) Math.max(1, font.width(t)));
        letra(g, t, bx + (int) ((larg - font.width(t) * k) / 2.0F), by + 3, larg - 4, ativo ? CLARO : 0xFFA89C84, 0.9F, ativo);
    }

    protected static boolean dentro(int mx, int my, int bx, int by, int larg, int alt) {
        return mx >= bx && mx < bx + larg && my >= by && my < by + alt;
    }

    protected static void clique() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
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
