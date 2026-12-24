package com.povosdomundo.guia.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.guia.GuiaConteudo;
import com.povosdomundo.guia.GuiaConteudo.Capitulo;
import com.povosdomundo.guia.GuiaConteudo.Pagina;
import com.povosdomundo.portal.Moldura;
import com.povosdomundo.reputacao.cliente.ReputacaoCliente;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Livro aberto. A esquerda, a lista (capitulos ou paginas do capitulo); a direita, o conteudo.
 * Lembra onde o jogador parou ate o jogo fechar.
 */
public class GuiaScreen extends Screen {

    private static final ResourceLocation LIVRO = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/livro_dos_povos.png");
    private static final int L = 292, A = 190;                       // tamanho do livro
    private static final int ESQ = 16, DIR = 156, LARG = 120;        // margens e largura de cada pagina
    private static final int LISTA_Y = 34, LINHA = 17, NO_COMECO = 9;
    private static final int TEXTO_Y1 = 164;
    private static final float LETRA = 0.75F;
    private static final int TINTA = 0xFF3A2A1C, FRACO = 0xFF8A7458, TITULO = 0xFF7A2E1E, REALCE = 0x30A06020;

    private static int capituloAberto = -1;                          // -1 = indice
    private static int paginaAberta = 0;

    private final List<Capitulo> livro = GuiaConteudo.capitulos();
    private int folha = 0;                                           // parte do texto, quando nao cabe em uma pagina
    private int folhas = 1;
    @Nullable
    private LivingEntity criatura;
    private float escala = 1.0F;
    private int x, y;

    public GuiaScreen() {
        super(Component.translatable("item.povosdomundo.livro_dos_povos"));
    }

    public static void abrir() {
        Minecraft.getInstance().setScreen(new GuiaScreen());
    }

    /** Abre direto em uma pagina; capitulo -1 e o indice. */
    public static void abrir(int capitulo, int pagina) {
        capituloAberto = capitulo;
        paginaAberta = pagina;
        abrir();
    }

    /** Abre na pagina com este id. */
    public static void abrirEm(String id) {
        List<Capitulo> livro = GuiaConteudo.capitulos();
        for (int c = 0; c < livro.size(); c++) {
            for (int p = 0; p < livro.get(c).paginas().size(); p++) {
                if (livro.get(c).paginas().get(p).id().equals(id)) abrir(c, p);
            }
        }
    }

    @Override
    protected void init() {
        escala = Math.max(1.0F, Math.min(1.75F, Math.min((height - 12) / (float) A, (width - 12) / (float) L)));
        x = Math.round((width / escala - L) / 2.0F);
        y = Math.round((height / escala - A) / 2.0F);
        if (criatura == null) carregar();
    }

    @Nullable
    private Pagina pagina() {
        return capituloAberto < 0 ? null : livro.get(capituloAberto).paginas().get(paginaAberta);
    }

    private void carregar() {
        Pagina p = pagina();
        folha = 0;
        criatura = p == null || p.criatura() == null ? null : CriaturaNaTela.criar(p.criatura());
    }

    private void ir(int capitulo, int pagina) {
        capituloAberto = capitulo;
        paginaAberta = pagina;
        carregar();
        virar();
    }

    private void virar() {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
    }

    @Override
    public void tick() {
        if (criatura != null) criatura.tickCount++;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ desenho
    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        renderBackground(g);
        int mx = Math.round(mouseX / escala), my = Math.round(mouseY / escala);
        g.pose().pushPose();
        g.pose().scale(escala, escala, 1.0F);
        g.blit(LIVRO, x, y, 0, 0, L, A, 512, 256);
        if (capituloAberto < 0) {
            titulo(g, title, ESQ);
            g.drawString(font, Component.translatable(GuiaConteudo.TXT + "indice"), x + DIR, y + 16, TITULO, false);
            g.fill(x + DIR, y + 27, x + DIR + LARG, y + 28, FRACO);
            paragrafos(g, GuiaConteudo.TXT + "abertura", ESQ, LISTA_Y);
            for (int i = 0; i < livro.size(); i++) {
                linha(g, i, livro.get(i).itemDoIcone(), Component.translatable(livro.get(i).titulo()), false, mx, my);
            }
        } else {
            Capitulo c = livro.get(capituloAberto);
            titulo(g, Component.translatable(c.titulo()), ESQ);
            for (int i = 0; i < c.paginas().size(); i++) {
                Pagina p = c.paginas().get(i);
                linha(g, i, p.itemDoIcone(), Component.translatable(p.titulo()), i == paginaAberta, mx, my);
            }
            Component voltar = Component.literal("\u2190 ").append(Component.translatable(GuiaConteudo.TXT + "indice"));
            g.drawString(font, voltar, x + ESQ, y + 168, noBotaoVoltar(mx, my) ? TITULO : FRACO, false);
            conteudo(g, pagina());
            if (folhas > 1) {
                String n = (folha + 1) + "/" + folhas;
                g.drawString(font, n, x + DIR + (LARG - font.width(n)) / 2, y + 168, FRACO, false);
                if (folha > 0) g.drawString(font, "\u2190", x + DIR + 24, y + 168, naSeta(mx, my, false) ? TITULO : FRACO, false);
                if (folha < folhas - 1) g.drawString(font, "\u2192", x + DIR + LARG - 32, y + 168, naSeta(mx, my, true) ? TITULO : FRACO, false);
            }
        }
        g.pose().popPose();
        if (criatura != null && folha == 0) {
            CriaturaNaTela.desenhar(g, criatura, x + DIR + 1, y + 32, x + DIR + 59, y + 94, escala, mouseX, mouseY);
        }
        super.render(g, mouseX, mouseY, parcial);
    }

    private void titulo(GuiGraphics g, Component texto, int col) {
        ajustado(g, texto, x + col, y + 16, col == DIR ? LARG - 16 : LARG, TITULO, 1.0F);      // a direita, para antes da fita
        g.fill(x + col, y + 27, x + col + LARG, y + 28, FRACO);
    }

    // No indice, o comeco e os povos ficam na pagina da esquerda, apertados sob a abertura; os outros capitulos, na da direita.
    private static boolean apertada(int i) {
        return capituloAberto < 0 && i < NO_COMECO;
    }

    /** Com oito paginas a lista aperta um pouco, e com nove fica como a do indice, para nao encostar na volta ao indice. */
    private int linhaDoCapitulo() {
        int paginas = livro.get(capituloAberto).paginas().size();
        return paginas > 8 ? 14 : paginas > 7 ? LINHA - 1 : LINHA;
    }

    private int passo(int i) {
        return capituloAberto >= 0 ? linhaDoCapitulo() : apertada(i) ? 9 : 14;
    }

    private int linhaX(int i) {
        return x + (capituloAberto >= 0 || i < NO_COMECO ? ESQ : DIR);
    }

    private int linhaY(int i) {
        return y + (capituloAberto >= 0 ? LISTA_Y + i * linhaDoCapitulo() : apertada(i) ? 84 + i * 9 : LISTA_Y + (i - NO_COMECO) * 14);
    }

    private void linha(GuiGraphics g, int i, ItemStack icone, Component texto, boolean atual, int mx, int my) {
        int lx = linhaX(i), ly = linhaY(i), passo = passo(i);
        boolean sobre = naLinha(i, mx, my);
        if (atual || sobre) g.fill(lx, ly - 1, lx + LARG, ly + passo - 2, REALCE);
        float k = passo == 9 ? 0.55F : passo == 14 ? 0.75F : 0.875F;
        g.pose().pushPose();
        g.pose().translate(lx + 8 - k * 8.0F, ly + (passo == 9 ? -1 : 0), 0);
        g.pose().scale(k, k, 1.0F);
        g.renderItem(icone, 0, 0);
        g.pose().popPose();
        ajustado(g, texto, lx + 19, ly + (passo - 9) / 2 - (passo >= LINHA - 1 ? 1 : 0), LARG - 21, atual || sobre ? TITULO : TINTA, 0.9F);
    }

    private void conteudo(GuiGraphics g, Pagina p) {
        titulo(g, Component.translatable(p.titulo()), DIR);
        int ty = LISTA_Y - 1;
        if (criatura != null) {
            if (folha == 0) ficha(g, p);
            ty = 100;
        }
        boolean moldura = p.id().equals("portal");
        if (moldura) {
            if (folha == 0) moldura(g);
            ty = 104;
        }
        if (p.id().equals("reputacao")) {
            if (folha == 0) ReputacaoCliente.noLivro(g, font, x + DIR, y + 32);
            ty = 104;
        }
        if (p.id().equals("alfas")) {
            if (folha == 0) ReputacaoCliente.alfasNoLivro(g, font, x + DIR, y + 32);
            ty = 124;
        }
        // a primeira folha de uma criatura tem menos espaco, por causa da ilustracao
        List<FormattedCharSequence> linhas = font.split(Component.translatable(p.texto()), (int) (LARG / LETRA));
        int primeira = (int) ((TEXTO_Y1 - ty) / (9 * LETRA)), demais = (int) ((TEXTO_Y1 - LISTA_Y + 1) / (9 * LETRA));
        folhas = linhas.size() <= primeira ? 1 : 1 + (linhas.size() - primeira + demais - 1) / demais;
        folha = Math.min(folha, folhas - 1);
        int de = folha == 0 ? 0 : primeira + (folha - 1) * demais;
        int ate = Math.min(linhas.size(), de + (folha == 0 ? primeira : demais));
        escrever(g, linhas.subList(de, ate), DIR, folha == 0 ? ty : LISTA_Y - 1);
    }

    /** Desenho da montagem do portal, com os blocos de verdade. */
    private void moldura(GuiGraphics g) {
        final int lado = 13, x0 = x + DIR + (LARG - 4 * lado) / 2, y0 = y + 31;
        g.fill(x0 - 6, y0 - 1, x0 + 4 * lado + 6, y0 + 5 * lado + 3, 0x24A06020);
        g.fill(x0 + lado, y0 + lado, x0 + 3 * lado, y0 + 4 * lado, 0x70904AE0);
        Moldura.DESENHO.forEach((lugar, bloco) -> {
            g.pose().pushPose();
            g.pose().translate(x0 + lugar.lado() * lado - 0.5F, y0 + (4 - lugar.altura()) * lado, 0);
            g.pose().scale(0.95F, 0.95F, 1.0F);
            g.renderItem(new ItemStack(bloco.get()), 0, 0);
            g.pose().popPose();
        });
    }

    /** Moldura da criatura e, ao lado, vida, ataque, defesa e carta. */
    private void ficha(GuiGraphics g, Pagina p) {
        int x0 = x + DIR, y0 = y + 31;
        g.fill(x0, y0, x0 + 60, y0 + 64, 0xFF5A4028);
        TipoCarta tipo = p.carta();
        CriaturaNaTela.cenario(g, tipo == null ? GuiaConteudo.cenario(p.id()) : tipo.cenario(), x0 + 1, y0 + 1, x0 + 59, y0 + 63);   // moradores: id = povo
        int cx = x0 + 64, larg = LARG - 64;
        ajustado(g, Component.translatable(GuiaConteudo.TXT + "vida", CriaturaNaTela.atributo(criatura, Attributes.MAX_HEALTH)), cx, y0 + 1, larg, TINTA, LETRA);
        ajustado(g, Component.translatable(GuiaConteudo.TXT + "ataque", CriaturaNaTela.atributo(criatura, Attributes.ATTACK_DAMAGE)), cx, y0 + 10, larg, TINTA, LETRA);
        ajustado(g, Component.translatable(GuiaConteudo.TXT + "defesa", CriaturaNaTela.atributo(criatura, Attributes.ARMOR)), cx, y0 + 19, larg, TINTA, LETRA);
        if (tipo == null) return;
        CartaItem carta = Cartas.item(tipo, tipo.campeao() ? tipo.nivelUnico() : NivelCarta.COMUM);
        g.renderItem(new ItemStack(carta), cx - 2, y0 + 30);
        Component nome = tipo.campeao() ? Component.translatable(GuiaConteudo.TXT + "carta_unica")
                : Component.translatable("carta.povosdomundo.nome_atributo." + tipo.atributo.id());
        int ly = 0;
        g.pose().pushPose();
        g.pose().translate(cx, y0 + 48, 0);
        g.pose().scale(0.65F, 0.65F, 1.0F);
        for (FormattedCharSequence s : font.split(nome, (int) (larg / 0.65F))) {
            if (ly < 2) g.drawString(font, s, 0, ly++ * 9, 0xFF1E4E9A, false);
        }
        g.pose().popPose();
    }

    private void paragrafos(GuiGraphics g, String chave, int col, int ty) {
        escrever(g, font.split(Component.translatable(chave), (int) (LARG / LETRA)), col, ty);
    }

    private void escrever(GuiGraphics g, List<FormattedCharSequence> linhas, int col, int ty) {
        g.pose().pushPose();
        g.pose().translate(x + col, y + ty, 0);
        g.pose().scale(LETRA, LETRA, 1.0F);
        for (int i = 0; i < linhas.size(); i++) g.drawString(font, linhas.get(i), 0, i * 9, TINTA, false);
        g.pose().popPose();
    }

    /** Uma linha, encolhida se nao couber na largura. */
    private void ajustado(GuiGraphics g, Component texto, int px, int py, int largura, int cor, float maximo) {
        float k = Math.min(maximo, largura / (float) Math.max(1, font.width(texto)));
        g.pose().pushPose();
        g.pose().translate(px, py + (1.0F - k) * 4.0F, 0);
        g.pose().scale(k, k, 1.0F);
        g.drawString(font, texto, 0, 0, cor, false);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ mouse e teclado
    private boolean naLinha(int i, int mx, int my) {
        int lx = linhaX(i), ly = linhaY(i) - 1;
        return mx >= lx && mx < lx + LARG && my >= ly && my < ly + passo(i);
    }

    private boolean noBotaoVoltar(int mx, int my) {
        return mx >= x + ESQ - 2 && mx < x + ESQ + 60 && my >= y + 165 && my < y + 180;
    }

    private boolean naSeta(int mx, int my, boolean avancar) {
        int sx = avancar ? x + DIR + LARG - 38 : x + DIR + 18;
        return mx >= sx && mx < sx + 20 && my >= y + 165 && my < y + 180;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int botao) {
        int mx = (int) Math.round(mouseX / escala), my = (int) Math.round(mouseY / escala);
        if (botao == InputConstants.MOUSE_BUTTON_LEFT) {
            if (capituloAberto < 0) {
                for (int i = 0; i < livro.size(); i++) {
                    if (naLinha(i, mx, my)) { ir(i, 0); return true; }
                }
            } else {
                for (int i = 0; i < livro.get(capituloAberto).paginas().size(); i++) {
                    if (naLinha(i, mx, my)) { ir(capituloAberto, i); return true; }
                }
                if (noBotaoVoltar(mx, my)) { ir(-1, 0); return true; }
                if (naSeta(mx, my, true) && folhear(1) || naSeta(mx, my, false) && folhear(-1)) return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, botao);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double giro) {
        return capituloAberto >= 0 && folhear(giro < 0 ? 1 : -1);
    }

    private boolean folhear(int passo) {
        int nova = folha + passo;
        if (nova < 0 || nova >= folhas) return false;
        folha = nova;
        virar();
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (minecraft != null && minecraft.options.keyInventory.isActiveAndMatches(InputConstants.getKey(tecla, scan))) {
            onClose();
            return true;
        }
        return super.keyPressed(tecla, scan, mods);
    }
}
