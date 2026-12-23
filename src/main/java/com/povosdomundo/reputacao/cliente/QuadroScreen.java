package com.povosdomundo.reputacao.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Rede;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** O quadro de um povo: as tres missoes do dia e as antigas que ainda estao abertas. */
public class QuadroScreen extends PainelScreen {

    private static final int TOPO = 44, LINHA = 50, VISIVEIS = 3, BOTAO_L = 54, BOTAO_A = 14;

    private record Linha(Missao missao, boolean aceita, boolean entregue) {}

    private Race povo;
    private BlockPos quadro;
    private long dia;
    private final List<Linha> linhas = new ArrayList<>();
    private int primeira = 0;

    private QuadroScreen(CompoundTag dados) {
        super(Component.translatable("block.povosdomundo.quadro_recompensas"));
        ler(dados);
    }

    public static void receber(CompoundTag dados) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof QuadroScreen aberta) aberta.ler(dados);
        else if (mc.screen == null) mc.setScreen(new QuadroScreen(dados));
    }

    private void ler(CompoundTag dados) {
        povo = Race.valueOf(dados.getString("Povo"));
        quadro = NbtUtils.readBlockPos(dados.getCompound("Quadro"));
        dia = dados.getLong("Dia");
        linhas.clear();
        for (Tag t : dados.getList("Linhas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            linhas.add(new Linha(Missao.ler(c), c.getBoolean("Aceita"), c.getBoolean("Entregue")));
        }
        primeira = Math.min(primeira, Math.max(0, linhas.size() - VISIVEIS));
    }

    // ------------------------------------------------------------------ desenho
    @Override
    protected void desenhar(GuiGraphics g, int mx, int my) {
        Component nome = Component.empty().append(title).append(": ").append(Ataque.povo(povo));
        letra(g, nome, x + 18, y + 12, L - 36, CLARO, 1.0F, true);
        int pontos = ReputacaoCliente.pontos(povo);
        Nivel n = ReputacaoCliente.nivel(povo);
        letra(g, n.nome(), x + 18, y + 26, 60, 0xFF000000 | n.cor, 1.0F, true);
        ReputacaoCliente.barra(g, pontos, x + 82, y + 27, 138, 7, 1.0F);
        letra(g, Component.literal(ReputacaoCliente.conta(pontos)), x + 226, y + 26, 34, FRACO, 0.9F, true);
        for (int i = 0; i < VISIVEIS && primeira + i < linhas.size(); i++) linha(g, linhas.get(primeira + i), y + TOPO + i * LINHA, mx, my);
        for (int i = 0; i < VISIVEIS && primeira + i < linhas.size(); i++) {      // a charada do cartaz especial
            var c = linhas.get(primeira + i).missao.contrato();
            if (c != null && mx >= x + 16 && mx < x + 190 && my >= y + TOPO + i * LINHA && my < y + TOPO + i * LINHA + FOLHA_A) g.renderTooltip(font, font.split(c.charada(), 170), mx, my);
        }
        if (linhas.size() > VISIVEIS) letra(g, Component.literal((primeira + 1) + "-" + Math.min(linhas.size(), primeira + VISIVEIS) + "/" + linhas.size()), x + L - 44, y + A - 13, 30, FRACO, 0.75F, true);
    }

    private void linha(GuiGraphics g, Linha l, int ly, int mx, int my) {
        Missao m = l.missao;
        int px = x + 16;
        g.blit(TEXTURA, px, ly, 0, FOLHA_V, FOLHA_L, FOLHA_A, 512, 256);
        g.pose().pushPose();
        g.pose().translate(px + 10, ly + 8, 0);
        g.pose().scale(1.7F, 1.7F, 1.0F);
        g.renderItem(m.icone(), 0, 0);
        g.pose().popPose();
        letra(g, m.titulo(), px + 44, ly + 7, 178, TINTA, 1.0F, false);
        int feito = Minecraft.getInstance().player == null ? 0 : m.andamento(Minecraft.getInstance().player);
        if (m.contrato() != null && !l.entregue && feito == 0) {
            letra(g, com.povosdomundo.contrato.Contratos.texto(l.aceita ? "quadro.aceito" : "quadro.leia"), px + 44, ly + 18, 134, Nivel.INIMIGO.tinta, 0.8F, false);
        } else if (l.aceita) {
            letra(g, Reputacao.texto("quadro." + (m.caca() ? "cacados" : "na_mochila"), feito, m.quantos()), px + 44, ly + 18, 110, feito >= m.quantos() ? Nivel.AMIGO.tinta : 0xFF6B5638, 0.8F, false);
        } else if (m.contrato() == null && m.dia() != dia) {
            letra(g, Reputacao.texto("quadro.antiga"), px + 44, ly + 18, 110, 0xFF6B5638, 0.8F, false);
        }
        letra(g, Component.literal("+" + m.pontos()).append(" ").append(Reputacao.texto("quadro.reputacao")), px + 44, ly + 30, 70, Nivel.AMIGO.tinta, 0.85F, false);
        g.pose().pushPose();
        g.pose().translate(px + 116, ly + 28, 0);
        g.pose().scale(0.7F, 0.7F, 1.0F);
        g.renderItem(new ItemStack(Items.EMERALD), 0, 0);
        g.pose().popPose();
        letra(g, Component.literal("x" + m.esmeraldas()), px + 128, ly + 30, 20, TINTA, 0.85F, false);
        if (l.entregue) {
            letra(g, Reputacao.texto("quadro.feita"), px + 178, ly + 26, 58, Nivel.AMIGO.tinta, 1.0F, false);
            return;
        }
        if (!l.aceita) {
            botao(g, "pegar", px + 180, ly + 25, true, mx, my);
        } else {
            botao(g, "entregar", px + 180, ly + 25, feito >= m.quantos(), mx, my);
            boolean sobre = noLargar(ly, mx, my);
            letra(g, Component.literal("x"), px + 230, ly + 5, 8, sobre ? Nivel.INIMIGO.tinta : 0xFF8A7458, 1.0F, false);
            if (sobre) letra(g, Reputacao.texto("quadro.largar"), px + 180, ly + 15, 54, Nivel.INIMIGO.tinta, 0.75F, false);
        }
    }

    private void botao(GuiGraphics g, String chave, int bx, int by, boolean ativo, int mx, int my) {
        boolean sobre = ativo && mx >= bx && mx < bx + BOTAO_L && my >= by && my < by + BOTAO_A;
        g.fill(bx - 1, by - 1, bx + BOTAO_L + 1, by + BOTAO_A + 1, 0xFF20140C);
        g.fill(bx, by, bx + BOTAO_L, by + BOTAO_A, ativo ? sobre ? 0xFF9A6A2C : 0xFF6E4A22 : 0xFF6A5E4C);
        g.fill(bx, by, bx + BOTAO_L, by + 1, ativo ? 0xFFC89A54 : 0xFF82765F);
        Component t = Reputacao.texto("quadro." + chave);
        float k = Math.min(0.9F, (BOTAO_L - 6) / (float) font.width(t));
        letra(g, t, bx + (int) ((BOTAO_L - font.width(t) * k) / 2.0F), by + 3, BOTAO_L - 4, ativo ? CLARO : 0xFFA89C84, 0.9F, ativo);
    }

    // ------------------------------------------------------------------ mouse
    private boolean noLargar(int ly, int mx, int my) {
        return mx >= x + 16 + 226 && mx < x + 16 + 240 && my >= ly + 3 && my < ly + 14;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int botao) {
        int mx = (int) Math.round(mouseX / escala), my = (int) Math.round(mouseY / escala);
        if (botao == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = 0; i < VISIVEIS && primeira + i < linhas.size(); i++) {
                Linha l = linhas.get(primeira + i);
                int ly = y + TOPO + i * LINHA, bx = x + 16 + 180, by = ly + 25;
                if (l.entregue) continue;
                if (l.aceita && noLargar(ly, mx, my)) {
                    apertar(l.missao, Rede.Acao.LARGAR);
                    return true;
                }
                if (mx < bx || mx >= bx + BOTAO_L || my < by || my >= by + BOTAO_A) continue;
                if (l.aceita && minecraft.player != null && l.missao.andamento(minecraft.player) < l.missao.quantos()) return true;
                apertar(l.missao, l.aceita ? Rede.Acao.ENTREGAR : Rede.Acao.PEGAR);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, botao);
    }

    private void apertar(Missao m, Rede.Acao acao) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
        Rede.apertar(new Rede.Botao(quadro, m.dia(), m.vaga(), acao));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double giro) {
        int nova = Math.max(0, Math.min(linhas.size() - VISIVEIS, primeira + (giro < 0 ? 1 : -1)));
        if (linhas.size() <= VISIVEIS || nova == primeira) return false;
        primeira = nova;
        return true;
    }
}
