package com.povosdomundo.reputacao.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Rede;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.taverna.Taverna;
import com.povosdomundo.taverna.Tavernas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/** O quadro de um povo: numa aba as missoes do dia e as antigas ainda abertas, na outra os guerreiros para contratar. */
public class QuadroScreen extends PainelScreen {

    private static final int TOPO = 44, LINHA = 50, VISIVEIS = 3, BOTAO_L = 54, BOTAO_A = 14;

    private record Linha(Missao missao, boolean aceita, boolean entregue) {}

    private Race povo;
    /** A taverna em que se abriu a tela, ou nulo no quadro de uma cidade. */
    @Nullable
    private Taverna taverna;
    private BlockPos quadro;
    private long dia;
    private final List<Linha> linhas = new ArrayList<>();
    private int primeira = 0;
    private record Vaga(WarriorType quem, int preco, int vida, boolean elite, boolean pode, @Nullable Onde onde, @Nullable LivingEntity figura) {}

    /** Onde se contrata quem nao fica na cidade; sem taverna quando nao ha nenhuma por perto. */
    private record Onde(@Nullable Taverna taverna, int longe, String direcao) {
        static Onde ler(CompoundTag t) {
            return new Onde(t.getInt("Qual") < 0 ? null : Taverna.values()[t.getInt("Qual")], t.getInt("Longe"), t.getString("Direcao"));
        }
    }

    private static final int ABA_L = 74, ABA_A = 13;
    private final List<Vaga> vagas = new ArrayList<>();
    private boolean guerreiros = false;
    private int tem, limite, minutos;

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
        taverna = dados.contains("Taverna") ? Taverna.values()[dados.getInt("Taverna")] : null;
        povo = taverna == null ? Race.valueOf(dados.getString("Povo")) : null;
        if (taverna != null) guerreiros = true;
        quadro = NbtUtils.readBlockPos(dados.getCompound("Quadro"));
        dia = dados.getLong("Dia");
        CompoundTag g = dados.getCompound("Guerreiros");
        tem = g.getInt("Tem");
        limite = g.getInt("Limite");
        minutos = g.getInt("Minutos");
        List<Vaga> antes = List.copyOf(vagas);
        vagas.clear();
        for (Tag t : g.getList("Classes", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            WarriorType quem = WarriorType.values()[c.getInt("Classe")];
            LivingEntity figura = antes.stream().filter(v -> v.quem == quem).map(Vaga::figura).findFirst().orElseGet(() -> CriaturaNaTela.criar(quem.id));
            vagas.add(new Vaga(quem, c.getInt("Preco"), c.getInt("Vida"), c.getBoolean("Elite"), c.getBoolean("Pode"), c.contains("Onde") ? Onde.ler(c.getCompound("Onde")) : null, figura));
        }
        linhas.clear();
        for (Tag t : dados.getList("Linhas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            linhas.add(new Linha(Missao.ler(c), c.getBoolean("Aceita"), c.getBoolean("Entregue")));
        }
        primeira = Math.min(primeira, Math.max(0, total() - VISIVEIS));
    }

    private int total() {
        return guerreiros ? vagas.size() : linhas.size();
    }

    /** Para as fotos dos testes. */
    public void aba(boolean guerreiros) {
        this.guerreiros = guerreiros;
        primeira = 0;
    }

    // ------------------------------------------------------------------ desenho
    @Override
    protected void desenhar(GuiGraphics g, int mx, int my) {
        if (taverna == null) cabecaDaCidade(g, mx, my);
        else {
            letra(g, taverna.nome(), x + 18, y + 12, L - 36, CLARO, 1.0F, true);
            letra(g, Tavernas.texto("explica"), x + 18, y + 26, L - 36, FRACO, 0.9F, true);
        }
        if (total() > VISIVEIS) letra(g, Component.literal((primeira + 1) + "-" + Math.min(total(), primeira + VISIVEIS) + "/" + total()), x + L - 44, y + A - 13, 30, FRACO, 0.75F, true);
        if (guerreiros) {
            for (int i = 0; i < VISIVEIS && primeira + i < vagas.size(); i++) vaga(g, vagas.get(primeira + i), y + TOPO + i * LINHA, mx, my);
            letra(g, Reputacao.texto("contratado.quantos", tem, limite), x + 18, y + A - 13, 180, tem >= limite ? CLARO : FRACO, 0.75F, true);
            return;
        }
        for (int i = 0; i < VISIVEIS && primeira + i < linhas.size(); i++) linha(g, linhas.get(primeira + i), y + TOPO + i * LINHA, mx, my);
        for (int i = 0; i < VISIVEIS && primeira + i < linhas.size(); i++) {      // a charada do cartaz especial
            var c = linhas.get(primeira + i).missao.contrato();
            if (c != null && mx >= x + 16 && mx < x + 190 && my >= y + TOPO + i * LINHA && my < y + TOPO + i * LINHA + FOLHA_A) g.renderTooltip(font, font.split(c.charada(), 170), mx, my);
        }
    }

    private void cabecaDaCidade(GuiGraphics g, int mx, int my) {
        Component nome = Component.empty().append(title).append(": ").append(Ataque.povo(povo));
        letra(g, nome, x + 18, y + 12, L - 44 - ABA_L, CLARO, 1.0F, true);
        aba(g, mx, my);
        int pontos = ReputacaoCliente.pontos(povo);
        Nivel n = ReputacaoCliente.nivel(povo);
        letra(g, n.nome(), x + 18, y + 26, 60, 0xFF000000 | n.cor, 1.0F, true);
        ReputacaoCliente.barra(g, pontos, x + 82, y + 27, 138, 7, 1.0F);
        letra(g, Component.literal(ReputacaoCliente.conta(pontos)), x + 226, y + 26, 34, FRACO, 0.9F, true);
    }

    private int abaX() {
        return x + L - 18 - ABA_L;
    }

    private boolean naAba(int mx, int my) {
        return taverna == null && !vagas.isEmpty() && mx >= abaX() && mx < abaX() + ABA_L && my >= y + 9 && my < y + 9 + ABA_A;
    }

    /** Um botao so, com o nome da outra aba. */
    private void aba(GuiGraphics g, int mx, int my) {
        if (!vagas.isEmpty()) botao(g, guerreiros ? "aba_missoes" : "aba_guerreiros", abaX(), y + 9, ABA_L, ABA_A, true, mx, my);
    }

    private static int dobroes() {
        var p = Minecraft.getInstance().player;
        return p == null ? 0 : p.getAbilities().instabuild ? Integer.MAX_VALUE : p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get());
    }

    private boolean serve(Vaga v) {
        return v.onde == null && v.pode && tem < limite && dobroes() >= v.preco;
    }

    private void vaga(GuiGraphics g, Vaga v, int ly, int mx, int my) {
        int px = x + 16;
        g.blit(TEXTURA, px, ly, 0, FOLHA_V, FOLHA_L, FOLHA_A, 512, 256);
        g.fill(px + 6, ly + 5, px + 40, ly + 41, 0x382A1A0C);
        if (v.figura != null) {      // ela ja converte as medidas para a tela
            g.pose().pushPose();
            g.pose().scale(1.0F / escala, 1.0F / escala, 1.0F);
            CriaturaNaTela.desenhar(g, v.figura, px + 6, ly + 5, px + 40, ly + 43, escala, Math.round(mx * escala), Math.round(my * escala));
            g.pose().popPose();
        }
        letra(g, com.povosdomundo.entity.ModEntities.WARRIORS.get(v.quem).get().getDescription(), px + 46, ly + 7, 132, TINTA, 1.0F, false);
        if (v.elite) letra(g, Reputacao.texto("contratado.elite"), px + 180, ly + 8, 54, Nivel.ALIADO.tinta, 0.85F, false);
        if (v.onde != null) {      // na cidade, o de elite so mostra o caminho
            Taverna la = v.onde.taverna;
            letra(g, la == null ? Tavernas.texto("nenhuma") : Tavernas.texto("onde", la.nome()), px + 46, ly + 19, 188, 0xFF6B5638, 0.9F, false);
            letra(g, la == null ? Tavernas.texto("nenhuma_perto") : Tavernas.texto("longe", v.onde.longe, com.povosdomundo.ferramentas.Ferramentas.texto("direcao." + v.onde.direcao)),
                    px + 46, ly + 30, 188, TINTA, 0.9F, false);
            return;
        }
        if (v.pode) letra(g, Reputacao.texto("contratado.ficha", v.vida, CriaturaNaTela.atributo(v.figura, Attributes.ATTACK_DAMAGE)), px + 46, ly + 18, 130, 0xFF6B5638, 0.8F, false);
        else letra(g, Reputacao.texto("contratado." + (v.elite ? "so_aliado" : "so_amigo"), Ataque.povo(v.quem.race)), px + 46, ly + 18, 130, Nivel.INIMIGO.tinta, 0.8F, false);
        g.pose().pushPose();
        g.pose().translate(px + 46, ly + 28, 0);
        g.pose().scale(0.7F, 0.7F, 1.0F);
        g.renderItem(com.povosdomundo.moeda.Moedas.dobroes(1), 0, 0);
        g.pose().popPose();
        letra(g, Component.literal("x" + v.preco), px + 59, ly + 30, 24, dobroes() >= v.preco ? TINTA : Nivel.INIMIGO.tinta, 0.85F, false);
        letra(g, Reputacao.texto("contratado.dura", minutos), px + 90, ly + 30, 84, TINTA, 0.85F, false);
        botao(g, "contratar", px + 180, ly + 25, serve(v), mx, my);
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
        g.renderItem(com.povosdomundo.moeda.Moedas.dobroes(1), 0, 0);
        g.pose().popPose();
        letra(g, Component.literal("x" + m.moedas()), px + 128, ly + 30, 20, TINTA, 0.85F, false);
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
        botao(g, chave, bx, by, BOTAO_L, BOTAO_A, ativo, mx, my);
    }

    private void botao(GuiGraphics g, String chave, int bx, int by, int larg, int alt, boolean ativo, int mx, int my) {
        botao(g, Reputacao.texto("quadro." + chave), bx, by, larg, alt, ativo, mx, my);
    }

    // ------------------------------------------------------------------ mouse
    private boolean noLargar(int ly, int mx, int my) {
        return mx >= x + 16 + 226 && mx < x + 16 + 240 && my >= ly + 3 && my < ly + 14;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int botao) {
        int mx = (int) Math.round(mouseX / escala), my = (int) Math.round(mouseY / escala);
        if (botao == InputConstants.MOUSE_BUTTON_LEFT && naAba(mx, my)) {
            clique();
            aba(!guerreiros);
            return true;
        }
        if (botao == InputConstants.MOUSE_BUTTON_LEFT && guerreiros) {
            for (int i = 0; i < VISIVEIS && primeira + i < vagas.size(); i++) {
                Vaga v = vagas.get(primeira + i);
                int bx = x + 16 + 180, by = y + TOPO + i * LINHA + 25;
                if (mx < bx || mx >= bx + BOTAO_L || my < by || my >= by + BOTAO_A) continue;
                if (serve(v)) {
                    clique();
                    Rede.apertar(new Rede.Botao(quadro, dia, v.quem.ordinal(), Rede.Acao.CONTRATAR));
                }
                return true;
            }
        } else if (botao == InputConstants.MOUSE_BUTTON_LEFT) {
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
        clique();
        Rede.apertar(new Rede.Botao(quadro, m.dia(), m.vaga(), acao));
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double giro) {
        int nova = Math.max(0, Math.min(total() - VISIVEIS, primeira + (giro < 0 ? 1 : -1)));
        if (total() <= VISIVEIS || nova == primeira) return false;
        primeira = nova;
        return true;
    }
}
