package com.povosdomundo.reputacao.cliente;

import com.povosdomundo.ModItems;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Todos os povos com a barra de cada um e, embaixo, as missoes em andamento. */
public class ReputacaoScreen extends PainelScreen {

    private static final int LINHA = 17, TOPO = 30;

    public ReputacaoScreen() {
        super(Reputacao.texto("tela"));
    }

    @Override
    protected void desenhar(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, x + (L - font.width(title)) / 2, y + 14, CLARO, true);
        int ly = y + TOPO;
        Race sobre = null;
        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            Nivel n = ReputacaoCliente.nivel(r);
            int pontos = ReputacaoCliente.pontos(r);
            if (mx >= x + 14 && mx < x + L - 14 && my >= ly - 2 && my < ly + LINHA - 2) {
                g.fill(x + 14, ly - 2, x + L - 14, ly + LINHA - 3, 0x30FFE0A0);
                sobre = r;
            }
            g.pose().pushPose();
            g.pose().translate(x + 18, ly - 1, 0);
            g.pose().scale(0.8F, 0.8F, 1.0F);
            g.renderItem(new ItemStack(ModItems.MATERIAIS.get(r).get()), 0, 0);
            g.pose().popPose();
            letra(g, Ataque.povo(r), x + 36, ly + 1, 62, CLARO, 1.0F, true);
            ReputacaoCliente.barra(g, pontos, x + 102, ly + 2, 84, 7, 1.0F);
            letra(g, n.nome(), x + 192, ly + 1, 36, 0xFF000000 | n.cor, 1.0F, true);
            letra(g, Component.literal(ReputacaoCliente.conta(pontos)), x + 231, ly + 1, 30, FRACO, 0.8F, true);
            ly += LINHA;
        }
        g.fill(x + 16, ly, x + L - 16, ly + 1, 0x60F0DFB8);
        ly += 5;
        List<Missao> missoes = ReputacaoCliente.missoes();
        if (sobre != null) {                                       // o que este nivel da
            Nivel n = ReputacaoCliente.nivel(sobre);
            Component explica = Reputacao.texto("nivel." + n.name().toLowerCase(java.util.Locale.ROOT) + ".explica");
            int i = 0;
            for (var linha : font.split(explica, (int) ((L - 36) / 0.85F))) {
                g.pose().pushPose();
                g.pose().translate(x + 18, ly + i++ * 9, 0);
                g.pose().scale(0.85F, 0.85F, 1.0F);
                g.drawString(font, linha, 0, 0, CLARO, true);
                g.pose().popPose();
            }
        } else if (missoes.isEmpty()) {
            letra(g, Reputacao.texto("tela.sem_missoes"), x + 18, ly, L - 36, FRACO, 0.85F, true);
        } else {
            for (int i = 0; i < missoes.size(); i++) {             // duas colunas de tres
                Missao m = missoes.get(i);
                int cx = x + 18 + (i % 2) * 122, cy = ly + (i / 2) * 14, feito = minecraft.player == null ? 0 : m.andamento(minecraft.player);
                g.pose().pushPose();
                g.pose().translate(cx, cy - 1, 0);
                g.pose().scale(0.65F, 0.65F, 1.0F);
                g.renderItem(m.icone(), 0, 0);
                g.pose().popPose();
                letra(g, Component.literal(feito + "/" + m.quantos() + " ").append(m.nomeDoAlvo()), cx + 13, cy, 104, feito >= m.quantos() ? 0xFF8CF07A : CLARO, 0.8F, true);
            }
        }
    }
}
