package com.povosdomundo.cartas.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Locale;

/** Carta em tela cheia, no estilo dos jogos de cartas: criatura viva em 3D, atributos, efeito e nivel. */
public class CartaScreen extends Screen {

    private static final String TXT = "carta.povosdomundo.";
    private static final int L = 150, A = 218;            // tamanho da carta
    // por nivel: borda, brilho, papel de cima, papel de baixo, ceu da ilustracao
    private static final int[][] CORES = {
            {0xFF8A8A86, 0xFFD8D8D0, 0xFFE6DFC8, 0xFFC9BFA2, 0xFF8FA6B8},
            {0xFF3F8A42, 0xFF9CE08C, 0xFFE2EDCB, 0xFFB4CB98, 0xFF7FB08A},
            {0xFF2F74BC, 0xFF9ED8FF, 0xFFDDEAF5, 0xFFA3C2DC, 0xFF5F8FC4},
            {0xFFD09018, 0xFFFFE890, 0xFFFBEDC4, 0xFFE2BE74, 0xFFC98A3C},
            {0xFF8A30BC, 0xFFF0A8FF, 0xFFF0DCF7, 0xFFC79AD8, 0xFF6A3A92}};
    private static final int TEXTO = 0xFF2A2420, FRACO = 0xFF6E6458;

    private final CartaItem carta;
    @Nullable
    private LivingEntity criatura;

    public CartaScreen(CartaItem carta) {
        super(new ItemStack(carta).getHoverName());
        this.carta = carta;
    }

    public static void abrir(CartaItem carta) {
        Minecraft.getInstance().setScreen(new CartaScreen(carta));
    }

    @Override
    protected void init() {
        if (criatura == null) criatura = CriaturaNaTela.criar(carta.tipo().id);
    }

    @Override
    public void tick() {
        if (criatura != null) criatura.tickCount++;       // mantem a animacao de respirar, cauda e orelhas
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        renderBackground(g);
        float escala = Math.max(1.0F, Math.min(2.0F, (height - 16) / (float) A));
        int x = Math.round((width / escala - L) / 2.0F), y = Math.round((height / escala - A) / 2.0F);
        g.pose().pushPose();
        g.pose().scale(escala, escala, 1.0F);
        int[] cor = CORES[carta.nivel().ordinal()];

        // moldura e papel
        g.fill(x + 2, y, x + L - 2, y + A, 0xFF1C1814);
        g.fill(x, y + 2, x + L, y + A - 2, 0xFF1C1814);
        g.fillGradient(x + 2, y + 2, x + L - 2, y + A - 2, cor[1], cor[0]);
        g.fillGradient(x + 7, y + 7, x + L - 7, y + A - 7, cor[2], cor[3]);

        // cabecalho: nome e vida
        Component nome = Component.translatable("entity." + PovosDoMundo.MOD_ID + "." + carta.tipo().id);
        Component vida = Component.translatable(TXT + "tela.vida", CriaturaNaTela.atributo(criatura, Attributes.MAX_HEALTH));
        ajustado(g, nome, x + 11, y + 11, L - 28 - font.width(vida), TEXTO);
        g.drawString(font, vida, x + L - 11 - font.width(vida), y + 11, 0xFFB02A22, false);

        // ilustracao
        int ix0 = x + 11, iy0 = y + 23, ix1 = x + L - 11, iy1 = y + 109;
        g.fill(ix0 - 1, iy0 - 1, ix1 + 1, iy1 + 1, cor[0]);
        g.fillGradient(ix0, iy0, ix1, iy1, cor[4], 0xFF2A2A36);
        g.fillGradient(ix0, iy1 - 16, ix1, iy1, 0xFF4E6A3A, 0xFF2E4026);

        // faixa: tipo e raridade
        Component faixa = Component.translatable(TXT + "nivel." + carta.nivel().id);
        g.fill(x + 11, y + 113, x + L - 11, y + 124, cor[0]);
        g.drawString(font, faixa, x + 14, y + 115, 0xFFFFFFFF, true);
        String estrelas = "\u2605".repeat(carta.nivel().ordinal() + 1);
        g.drawString(font, estrelas, x + L - 14 - font.width(estrelas), y + 115, 0xFFFFE070, true);

        // atributos da criatura
        MutableComponent linha = Component.translatable(TXT + "tela.criatura", CriaturaNaTela.atributo(criatura, Attributes.ATTACK_DAMAGE), CriaturaNaTela.atributo(criatura, Attributes.ARMOR));
        ajustado(g, linha, x + 12, y + 128, L - 24, FRACO);

        // efeito e tabela de niveis
        g.fill(x + 11, y + 139, x + L - 11, y + 140, cor[0]);
        ajustado(g, Component.translatable(TXT + "tela." + carta.local().name().toLowerCase(Locale.ROOT)).append(" ").append(carta.efeito()), x + 12, y + 144, L - 24, 0xFF1E4E9A);
        if (!carta.tipo().campeao()) {
            int larg = (L - 24) / 4;
            for (int n = 0; n < 4; n++) {
                NivelCarta nivel = NivelCarta.values()[n];
                boolean atual = nivel == carta.nivel();
                int cx = x + 12 + n * larg;
                g.fill(cx, y + 156, cx + larg - 2, y + 169, atual ? cor[0] : 0x30000000);
                Component t = Component.literal("+" + carta.tipo().atributo.numero(nivel) + carta.tipo().atributo.unidade);
                int lt = Math.min(font.width(t), larg - 4);
                ajustado(g, t, cx + (larg - 2 - lt) / 2, y + 159, larg - 4, atual ? 0xFFFFFFFF : FRACO);
            }
        }

        // descricao e rodape
        int ty = y + (carta.tipo().campeao() ? 158 : 173);
        g.pose().pushPose();
        float mini = 0.75F;
        g.pose().translate(x + 12, ty, 0);
        g.pose().scale(mini, mini, 1.0F);
        int l = 0;
        for (FormattedCharSequence s : font.split(Component.translatable("tooltip.povosdomundo.ovo_" + carta.tipo().id), (int) ((L - 24) / mini))) {
            g.drawString(font, s, 0, l * 9, TEXTO, false);
            if (++l == 3) break;
        }
        g.pose().popPose();
        String num = String.format("%02d/%d", carta.tipo().ordinal() + 1, TipoCarta.values().length);
        g.drawString(font, num, x + L - 11 - font.width(num), y + A - 17, FRACO, false);
        g.drawString(font, "Povos do Mundo", x + 12, y + A - 17, FRACO, false);
        g.pose().popPose();

        // criatura viva, recortada pela janela da ilustracao
        if (criatura != null) {
            CriaturaNaTela.desenhar(g, criatura, ix0, iy0, ix1, iy1, escala, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, parcial);
    }

    /** Escreve em uma linha, encolhendo o texto se nao couber. */
    private void ajustado(GuiGraphics g, Component texto, int x, int y, int largura, int cor) {
        float k = Math.min(1.0F, largura / (float) Math.max(1, font.width(texto)));
        g.pose().pushPose();
        g.pose().translate(x, y + (1.0F - k) * 4.0F, 0);
        g.pose().scale(k, k, 1.0F);
        g.drawString(font, texto, 0, 0, cor, false);
        g.pose().popPose();
    }
}
