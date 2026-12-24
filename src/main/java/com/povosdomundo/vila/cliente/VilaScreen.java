package com.povosdomundo.vila.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.moeda.Moedas;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.cliente.PainelScreen;
import com.povosdomundo.vila.Construcao;
import com.povosdomundo.vila.Esquadro;
import com.povosdomundo.vila.Material;
import com.povosdomundo.vila.Planta;
import com.povosdomundo.vila.RedeVila;
import com.povosdomundo.vila.Vilas;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** A tela do Marco: sem obra, o que o construtor de cada povo faz; com obra, os materiais que faltam ou o andamento. */
public class VilaScreen extends PainelScreen {

    private static final List<Race> POVOS = Arrays.stream(Race.values()).filter(r -> !r.hostil()).toList();
    private static final int LINHA = 15, LISTA_L = 108, CASAS = 8, FOLHA_X = 132, FOLHA_LARG = 128, TINTA_FRACA = 0xFF6B5638;

    private static Construcao escolhida = Construcao.TOCA;

    private CompoundTag dados;
    private BlockPos marco;
    @Nullable
    private Construcao obra;
    private int[] precisa = {}, tem = {};
    private boolean completa, certeza;
    private int porcento, tique;

    /** Uma casa pronta: que numero tem na vila, o que e, e o povo e o nome de quem mora nela. */
    private record Casa(int numero, Construcao oque, @Nullable Race povo, String nome) {}

    private final List<Casa> casas = new ArrayList<>();
    private boolean moradores;
    private int casa, primeira;
    private Race convidado = Race.GOBLIN;
    @Nullable
    private LivingEntity figura;
    @Nullable
    private Race daFigura;

    private VilaScreen(CompoundTag dados) {
        super(Vilas.texto("titulo", dados.getString("Nome")));
        ler(dados);
        if (obra == null && !aliado(escolhida.povo)) POVOS.stream().filter(this::aliado).findFirst().ifPresent(r -> escolhida = Construcao.de(r).get(0));
    }

    public static void receber(CompoundTag dados) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof VilaScreen aberta) aberta.ler(dados);
        else if (mc.screen == null) {
            SombraCliente.parar();
            mc.setScreen(new VilaScreen(dados));
        }
    }

    private void ler(CompoundTag dados) {
        this.dados = dados;
        marco = NbtUtils.readBlockPos(dados.getCompound("Marco"));
        CompoundTag o = dados.getCompound("Obra");
        obra = o.isEmpty() ? null : Construcao.valueOf(o.getString("Oque").toUpperCase(Locale.ROOT));
        precisa = o.getIntArray("Precisa");
        tem = o.getIntArray("Tem");
        porcento = o.getInt("Porcento");
        completa = o.getBoolean("Completa");
        casas.clear();
        for (Tag t : dados.getList("Casas", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            casas.add(new Casa(c.getInt("Obra"), Construcao.valueOf(c.getString("Oque").toUpperCase(Locale.ROOT)), c.getString("Povo").isEmpty() ? null : Race.valueOf(c.getString("Povo")), c.getString("Nome")));
        }
        casa = Math.max(0, Math.min(casa, casas.size() - 1));
        primeira = Math.max(0, Math.min(primeira, casas.size() - CASAS));
    }

    /** Para as fotos dos testes. */
    public void verMoradores(int casa, Race convidado) {
        this.moradores = true;
        this.casa = casa;
        this.convidado = convidado;
    }

    /** Para as fotos dos testes. */
    public void ver(Construcao c) {
        escolhida = c;
    }

    public void noChao() {
        List<BoundingBox> caixas = new ArrayList<>();
        int[] c = dados.getIntArray("Caixas");
        for (int i = 0; i + 5 < c.length; i += 6) caixas.add(new BoundingBox(c[i], c[i + 1], c[i + 2], c[i + 3], c[i + 4], c[i + 5]));
        onClose();
        SombraCliente.comecar(escolhida, marco, dados.getInt("Raio"), caixas);
    }

    private int pontos(Race r) {
        return dados.getIntArray("Pontos")[r.ordinal()];
    }

    private boolean aliado(Race r) {
        return pontos(r) >= dados.getInt("Aliado");
    }

    private int preco(Construcao c) {
        return dados.getIntArray("Precos")[c.tamanho.ordinal()];
    }

    private Esquadro esquadro(Race r) {
        return Esquadro.values()[dados.getIntArray("Esquadros")[r.ordinal()]];
    }

    private int precoDoEsquadro(Esquadro e) {
        return dados.getIntArray("PrecosDoEsquadro")[e.ordinal()];
    }

    /** O esquadro aparece embaixo do catalogo e da obra andando. Pedindo material, a lista ocupa o lugar dele. */
    private boolean mostraEsquadro() {
        return obra == null || completa;
    }

    private Race povoDoConstrutor() {
        return obra == null ? escolhida.povo : obra.povo;
    }

    private boolean podeSubir() {
        Esquadro e = esquadro(povoDoConstrutor());
        return !e.ultimo() && aliado(povoDoConstrutor()) && dobroes() >= precoDoEsquadro(e.proximo());
    }

    private void esquadros(GuiGraphics g, int mx, int my) {
        Esquadro e = esquadro(povoDoConstrutor());
        icone(g, e.pilha(), x + 16, y + 171, 1.0F);
        letra(g, Component.empty().append(e.nome()).append(": ").append(Vilas.texto("por_segundo", dados.getIntArray("Blocos")[e.ordinal()])), x + 36, y + 168, 88, CLARO, 0.75F, true);
        if (e.ultimo()) letra(g, Vilas.texto("esquadro_ultimo"), x + 36, y + 179, 88, FRACO, 0.75F, true);
        else botao(g, Vilas.texto("subir", precoDoEsquadro(e.proximo())), x + 36, y + 177, 88, 13, podeSubir(), mx, my);
    }

    private static int dobroes() {
        var p = Minecraft.getInstance().player;
        return p == null ? 0 : p.getAbilities().instabuild ? Integer.MAX_VALUE : p.getInventory().countItem(Moedas.DOBRAO.get());
    }

    @Override
    public void tick() {
        if (obra != null && completa && ++tique % 20 == 0) RedeVila.mandar(new RedeVila.Botao(marco, RedeVila.Acao.OLHAR));
    }

    // ------------------------------------------------------------------ desenho
    @Override
    protected void desenhar(GuiGraphics g, int mx, int my) {
        String dividir = dados.getString("Dividir");
        letra(g, title, x + 18, y + 12, dividir.isEmpty() ? 236 : 146, CLARO, 1.0F, true);
        if (!dividir.isEmpty()) botao(g, Vilas.texto(dividir, dados.getString("Quem")), x + 170, y + 9, 88, 13, true, mx, my);
        botao(g, moradores ? Vilas.texto("aba_construtor") : Vilas.texto("aba_moradores", casas.stream().filter(c -> c.povo != null).count(), casas.size()), x + 17, y + 24, 107, 12, true, mx, my);
        g.fill(x + FOLHA_X - 1, y + 27, x + FOLHA_X + FOLHA_LARG + 1, y + 193, 0xFF20140C);
        g.fill(x + FOLHA_X, y + 28, x + FOLHA_X + FOLHA_LARG, y + 192, 0xFFD8C294);
        g.fill(x + FOLHA_X + 2, y + 30, x + FOLHA_X + FOLHA_LARG - 2, y + 190, 0xFFE4D1A6);
        g.fill(x + FOLHA_X + 4, y + 32, x + FOLHA_X + FOLHA_LARG - 4, y + 110, 0x302A1A0C);
        if (moradores) {
            moradores(g, mx, my);
            return;
        }
        Construcao c = obra == null ? escolhida : obra;
        PlantaNaTela.desenhar(g, c, x + FOLHA_X + 4, y + 32, x + FOLHA_X + FOLHA_LARG - 4, y + 110, escala, (System.currentTimeMillis() % 24000L) * 0.015F);
        if (obra == null) catalogo(g, mx, my);
        else andamento(g, mx, my);
        if (mostraEsquadro()) esquadros(g, mx, my);
    }

    private void moradores(GuiGraphics g, int mx, int my) {
        int px = x + FOLHA_X + 7;
        if (casas.isEmpty()) {
            linhas(g, Vilas.texto("sem_casas"), px, y + 116);
            return;
        }
        Casa esta = casas.get(casa);
        Race quem = esta.povo == null ? convidado : esta.povo;
        povos(g, quem, dados.getInt("Maxima"));
        for (int i = 0; i < CASAS && primeira + i < casas.size(); i++) {
            Casa c = casas.get(primeira + i);
            int ly = y + 60 + i * LINHA;
            boolean este = primeira + i == casa, sobre = dentro(mx, my, x + 16, ly, LISTA_L, LINHA - 1);
            g.fill(x + 16, ly, x + 16 + LISTA_L, ly + LINHA - 1, este ? 0xFF6E4A22 : sobre ? 0xFF4A3420 : 0x80201208);
            letra(g, c.oque.nome(), x + 20, ly + 3, 74, este ? 0xFFFFF0C8 : CLARO, 0.9F, true);
            letra(g, c.povo == null ? Vilas.texto("casa_vazia") : Component.literal(c.nome), x + 97, ly + 3, 25, c.povo == null ? FRACO : 0xFF8CD070, 0.7F, true);
        }
        if (daFigura != quem) {
            daFigura = quem;
            figura = CriaturaNaTela.criar(quem.name().toLowerCase(Locale.ROOT));
        }
        if (figura != null) {      // ela ja converte as medidas para a tela
            g.pose().pushPose();
            g.pose().scale(1.0F / escala, 1.0F / escala, 1.0F);
            CriaturaNaTela.desenhar(g, figura, x + FOLHA_X + 4, y + 32, x + FOLHA_X + FOLHA_LARG - 4, y + 110, escala, Math.round(mx * escala), Math.round(my * escala));
            g.pose().popPose();
        }
        letra(g, esta.povo == null ? nome(quem) : Component.literal(esta.nome + ", ").append(nome(quem)), px, y + 113, 70, TINTA, 1.0F, false);
        if (esta.povo != null) letra(g, Vilas.texto("mora_aqui"), x + FOLHA_X + 80, y + 114, 42, Nivel.AMIGO.tinta, 0.8F, false);
        linhas(g, Vilas.texto("loja"), px, y + 125);
        if (esta.povo != null) {
            botao(g, Vilas.texto(certeza ? "certeza" : "dispensar"), x + FOLHA_X + 24, y + 174, 80, 13, true, mx, my);
            return;
        }
        int preco = dados.getInt("PrecoMorador"), maxima = dados.getInt("Maxima");
        letra(g, Vilas.texto("preco_morador"), px, y + 163, 70, TINTA, 0.85F, false);
        icone(g, Moedas.dobroes(1), x + FOLHA_X + 84, y + 161, 0.7F);
        letra(g, Component.literal("x" + preco), x + FOLHA_X + 98, y + 163, 24, dobroes() >= preco ? TINTA : Nivel.INIMIGO.tinta, 0.9F, false);
        if (pontos(quem) >= maxima) botao(g, Vilas.texto("chamar"), x + FOLHA_X + 24, y + 174, 80, 13, dobroes() >= preco, mx, my);
        else letra(g, Vilas.texto("precisa_100", pontos(quem), maxima), px, y + 177, 114, Nivel.INIMIGO.tinta, 0.85F, false);
    }

    private static Component nome(Race r) {
        return Component.translatable("entity.povosdomundo." + r.name().toLowerCase(Locale.ROOT));
    }

    private void linhas(GuiGraphics g, Component texto, int px, int ly) {
        for (var linha : font.split(texto, 142)) {
            g.pose().pushPose();
            g.pose().translate(px, ly, 0);
            g.pose().scale(0.8F, 0.8F, 1.0F);
            g.drawString(font, linha, 0, 0, TINTA, false);
            g.pose().popPose();
            ly += 9;
        }
    }

    /** Os emblemas dos sete povos; ficam apagados os que ainda nao chegaram a esta reputacao. */
    private void povos(GuiGraphics g, Race escolhido, int precisa) {
        for (int i = 0; i < POVOS.size(); i++) {
            Race r = POVOS.get(i);
            int px = x + 17 + i * 16;
            boolean este = r == escolhido;
            g.fill(px - 1, y + 40, px + 14, y + 55, este ? 0xFFC89A54 : 0xFF20140C);
            g.fill(px, y + 41, px + 13, y + 54, este ? 0xFF6E4A22 : 0xFF3A2818);
            var emblema = ForgeRegistries.ITEMS.getValue(new ResourceLocation(PovosDoMundo.MOD_ID, "emblema_" + r.name().toLowerCase(Locale.ROOT)));
            if (emblema != null) icone(g, new ItemStack(emblema), px + 1, y + 42, 0.7F);
            if (pontos(r) < precisa) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.fill(px, y + 41, px + 13, y + 54, 0xA0201208);
                g.pose().popPose();
            }
        }
    }

    private void catalogo(GuiGraphics g, int mx, int my) {
        povos(g, escolhida.povo, dados.getInt("Aliado"));
        List<Construcao> lista = Construcao.de(escolhida.povo);
        for (int i = 0; i < lista.size(); i++) {
            Construcao c = lista.get(i);
            int ly = y + 60 + i * LINHA;
            boolean este = c == escolhida, sobre = dentro(mx, my, x + 16, ly, LISTA_L, LINHA - 1);
            g.fill(x + 16, ly, x + 16 + LISTA_L, ly + LINHA - 1, este ? 0xFF6E4A22 : sobre ? 0xFF4A3420 : 0x80201208);
            letra(g, c.nome(), x + 20, ly + 3, c.casa ? 78 : 100, este ? 0xFFFFF0C8 : esquadro(c.povo).faz(c) ? CLARO : FRACO, 0.9F, true);
            if (c.casa) letra(g, Vilas.texto("casa"), x + 102, ly + 3, 20, FRACO, 0.7F, true);
        }
        int px = x + FOLHA_X + 7;
        Planta p = Planta.de(escolhida, 0);
        letra(g, Component.empty().append(escolhida.tamanho.nome()).append(", ").append(Vilas.texto("mede", p.largura, p.fundo, p.altura)), px, y + 113, 114, TINTA, 0.8F, false);
        letra(g, Vilas.texto("mao_de_obra"), px, y + 124, 60, TINTA, 0.85F, false);
        icone(g, Moedas.dobroes(1), x + FOLHA_X + 84, y + 122, 0.7F);
        letra(g, Component.literal("x" + preco(escolhida)), x + FOLHA_X + 98, y + 124, 24, dobroes() >= preco(escolhida) ? TINTA : Nivel.INIMIGO.tinta, 0.9F, false);
        int[] m = dados.getCompound("Materiais").getIntArray(escolhida.id());
        int n = 0;
        for (Material q : Material.values()) {
            if (q.ordinal() >= m.length || m[q.ordinal()] == 0) continue;
            int ix = px + n % 2 * 60, iy = y + 135 + n / 2 * 12;
            icone(g, new ItemStack(q.icone), ix, iy, 0.65F);
            letra(g, Component.literal(m[q.ordinal()] + " ").append(q.nome()), ix + 13, iy + 2, 45, TINTA_FRACA, 0.8F, false);
            n++;
        }
        if (aliado(escolhida.povo) && !esquadro(escolhida.povo).faz(escolhida)) letra(g, Vilas.texto("so_esquadro", Esquadro.para(escolhida).nome()), px, y + 177, 114, Nivel.INIMIGO.tinta, 0.85F, false);
        else if (aliado(escolhida.povo)) botao(g, Vilas.texto("escolher"), x + FOLHA_X + 24, y + 174, 80, 13, dobroes() >= preco(escolhida), mx, my);
        else letra(g, Component.empty().append(Ataque.povo(escolhida.povo)).append(": ").append(Vilas.texto("so_aliado", pontos(escolhida.povo), dados.getInt("Aliado"))), px, y + 177, 114, Nivel.INIMIGO.tinta, 0.85F, false);
    }

    private void andamento(GuiGraphics g, int mx, int my) {
        letra(g, obra.nome(), x + 18, y + 42, 104, CLARO, 1.0F, true);
        letra(g, completa ? Vilas.texto("erguendo", porcento) : Vilas.texto("falta"), x + 18, y + 54, 104, 0xFFC89A54, 0.85F, true);
        int px = x + FOLHA_X + 7, n = 0;
        if (completa) {
            g.fill(x + 17, y + 66, x + 123, y + 76, 0xFF20140C);
            g.fill(x + 18, y + 67, x + 18 + 104 * porcento / 100, y + 75, 0xFFC89A54);
        }
        for (Material q : Material.values()) {
            int i = q.ordinal();
            if (completa || i >= precisa.length || precisa[i] == 0) continue;
            int iy = y + 67 + n++ * 18;
            icone(g, new ItemStack(q.icone), x + 18, iy, 0.9F);
            letra(g, q.nome(), x + 36, iy, 43, CLARO, 0.85F, true);
            letra(g, Component.literal(tem[i] + "/" + precisa[i]), x + 84, iy, 40, tem[i] >= precisa[i] ? 0xFF8CD070 : FRACO, 0.85F, true);
            g.fill(x + 36, iy + 10, x + 124, iy + 13, 0xFF20140C);
            g.fill(x + 36, iy + 10, x + 36 + 88 * tem[i] / precisa[i], iy + 13, tem[i] >= precisa[i] ? 0xFF6AA84C : 0xFFC89A54);
        }
        linhas(g, completa ? Vilas.texto("fique_perto", dados.getInt("Perto")) : Vilas.texto("bau"), px, y + 116);
        if (completa) return;
        botao(g, Vilas.texto("entregar"), x + FOLHA_X + 6, y + 174, 60, 13, true, mx, my);
        botao(g, Vilas.texto(certeza ? "certeza" : "cancelar"), x + FOLHA_X + 72, y + 174, 50, 13, true, mx, my);
    }

    private static void icone(GuiGraphics g, ItemStack s, int px, int py, float k) {
        g.pose().pushPose();
        g.pose().translate(px, py, 0);
        g.pose().scale(k, k, 1.0F);
        g.renderItem(s, 0, 0);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ mouse
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int botao) {
        int mx = (int) Math.round(mouseX / escala), my = (int) Math.round(mouseY / escala);
        if (botao != InputConstants.MOUSE_BUTTON_LEFT) return super.mouseClicked(mouseX, mouseY, botao);
        if (!dados.getString("Dividir").isEmpty() && dentro(mx, my, x + 170, y + 9, 88, 13)) {
            clique();
            RedeVila.mandar(new RedeVila.Botao(marco, RedeVila.Acao.DIVIDIR));
            if (dados.getString("Dividir").equals("sair")) onClose();
            return true;
        }
        if (dentro(mx, my, x + 17, y + 24, 107, 12)) {
            clique();
            moradores = !moradores;
            certeza = false;
            return true;
        }
        if (moradores) return clicouEmMoradores(mx, my) || super.mouseClicked(mouseX, mouseY, botao);
        if (mostraEsquadro() && podeSubir() && dentro(mx, my, x + 36, y + 177, 88, 13)) {
            clique();
            RedeVila.mandar(new RedeVila.Subir(marco, povoDoConstrutor()));
            return true;
        }
        if (obra != null) {
            if (completa) return super.mouseClicked(mouseX, mouseY, botao);
            if (dentro(mx, my, x + FOLHA_X + 6, y + 174, 60, 13)) {
                clique();
                RedeVila.mandar(new RedeVila.Botao(marco, RedeVila.Acao.ENTREGAR));
                return true;
            }
            if (dentro(mx, my, x + FOLHA_X + 72, y + 174, 50, 13)) {
                clique();
                if (certeza) RedeVila.mandar(new RedeVila.Botao(marco, RedeVila.Acao.CANCELAR));
                certeza = !certeza;
                return true;
            }
            return super.mouseClicked(mouseX, mouseY, botao);
        }
        for (int i = 0; i < POVOS.size(); i++) {
            if (!dentro(mx, my, x + 16 + i * 16, y + 40, 15, 15)) continue;
            clique();
            escolhida = Construcao.de(POVOS.get(i)).get(0);
            return true;
        }
        List<Construcao> lista = Construcao.de(escolhida.povo);
        for (int i = 0; i < lista.size(); i++) {
            if (!dentro(mx, my, x + 16, y + 60 + i * LINHA, LISTA_L, LINHA - 1)) continue;
            clique();
            escolhida = lista.get(i);
            return true;
        }
        if (aliado(escolhida.povo) && esquadro(escolhida.povo).faz(escolhida) && dobroes() >= preco(escolhida) && dentro(mx, my, x + FOLHA_X + 24, y + 174, 80, 13)) {
            clique();
            noChao();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, botao);
    }

    private boolean clicouEmMoradores(int mx, int my) {
        if (casas.isEmpty()) return false;
        Casa esta = casas.get(casa);
        for (int i = 0; i < POVOS.size() && esta.povo == null; i++) {
            if (!dentro(mx, my, x + 16 + i * 16, y + 40, 15, 15)) continue;
            clique();
            convidado = POVOS.get(i);
            return true;
        }
        for (int i = 0; i < CASAS && primeira + i < casas.size(); i++) {
            if (!dentro(mx, my, x + 16, y + 60 + i * LINHA, LISTA_L, LINHA - 1)) continue;
            clique();
            casa = primeira + i;
            certeza = false;
            return true;
        }
        if (!dentro(mx, my, x + FOLHA_X + 24, y + 174, 80, 13)) return false;
        if (esta.povo != null) {
            clique();
            if (certeza) RedeVila.mandar(new RedeVila.Casa(marco, esta.numero, esta.povo, false));
            certeza = !certeza;
        } else if (pontos(convidado) >= dados.getInt("Maxima") && dobroes() >= dados.getInt("PrecoMorador")) {
            clique();
            RedeVila.mandar(new RedeVila.Casa(marco, esta.numero, convidado, true));
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double giro) {
        int nova = Math.max(0, Math.min(casas.size() - CASAS, primeira + (giro < 0 ? 1 : -1)));
        if (!moradores || nova == primeira) return false;
        primeira = nova;
        return true;
    }
}
