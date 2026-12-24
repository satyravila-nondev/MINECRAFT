package com.povosdomundo.assobio.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.povosdomundo.assobio.Estabulo;
import com.povosdomundo.assobio.RedeAssobio;
import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.reputacao.cliente.PainelScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** As montarias do jogador: onde cada uma esta e como esta. Clicar chama. */
public class MontariasScreen extends PainelScreen {

    private static final int LINHA = 21, CABEM = 7, TOPO = 32, LISTA_L = 146, FIGURA_X = 168, FIGURA_L = 94;

    private record Linha(UUID id, Component nome, @Nullable LivingEntity corpo, float vida, float cheia, String onde, int blocos, boolean pode) {
        Component lugar() {
            return onde.equals("longe") ? Estabulo.texto("onde.longe", blocos) : Estabulo.texto("onde." + onde);
        }
    }

    private final List<Linha> linhas = new ArrayList<>();
    private int primeira = 0, vista = 0;

    private MontariasScreen(CompoundTag dados) {
        super(Estabulo.texto("tela"));
        for (Tag t : dados.getList("Montarias", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            var nivel = Minecraft.getInstance().level;
            LivingEntity corpo = nivel != null && EntityType.create(c.getCompound("Corpo"), nivel).orElse(null) instanceof LivingEntity viva ? viva : null;
            if (corpo != null) corpo.refreshDimensions();
            Component nome = c.getString("Nome").isEmpty() ? null : Component.Serializer.fromJson(c.getString("Nome"));
            linhas.add(new Linha(c.getUUID("Id"), nome == null ? Component.empty() : nome, corpo, c.getFloat("Vida"), c.getFloat("Cheia"), c.getString("Onde"), c.getInt("Blocos"), c.getBoolean("Pode")));
        }
    }

    public static void receber(CompoundTag dados) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) mc.setScreen(new MontariasScreen(dados));
    }

    private int naLinha(int mx, int my) {
        for (int i = 0; i < CABEM && primeira + i < linhas.size(); i++) if (dentro(mx, my, x + 16, y + TOPO + i * LINHA, LISTA_L, LINHA - 2)) return primeira + i;
        return -1;
    }

    @Override
    protected void desenhar(GuiGraphics g, int mx, int my) {
        g.drawString(font, title, x + (L - font.width(title)) / 2, y + 14, CLARO, true);
        if (linhas.isEmpty()) {
            int i = 0;
            for (var l : font.split(Estabulo.texto("tela.vazia"), L - 60)) g.drawString(font, l, x + 30, y + 80 + i++ * 11, FRACO, true);
            return;
        }
        int sobre = naLinha(mx, my);
        if (sobre >= 0) vista = sobre;
        for (int i = 0; i < CABEM && primeira + i < linhas.size(); i++) {
            Linha q = linhas.get(primeira + i);
            int ly = y + TOPO + i * LINHA;
            g.fill(x + 16, ly, x + 16 + LISTA_L, ly + LINHA - 2, primeira + i == sobre && q.pode ? 0xFF6E4A22 : primeira + i == vista ? 0xFF4A3420 : 0x80201208);
            letra(g, q.nome, x + 20, ly + 2, 84, q.pode ? CLARO : FRACO, 1.0F, true);
            letra(g, q.lugar(), x + 20, ly + 10, 84, q.pode ? 0xFF8CD070 : FRACO, 0.75F, true);
            float parte = q.cheia <= 0.0F ? 0.0F : Math.min(1.0F, q.vida / q.cheia);
            g.fill(x + 108, ly + 7, x + 158, ly + 12, 0xFF20140C);
            g.fill(x + 109, ly + 8, x + 109 + Math.round(48 * parte), ly + 11, parte > 0.5F ? 0xFF6CC04A : parte > 0.25F ? 0xFFE0A030 : 0xFFD04030);
        }
        if (linhas.size() > CABEM) {
            int alto = CABEM * LINHA - 2, tam = Math.max(10, alto * CABEM / linhas.size()), onde = (alto - tam) * primeira / (linhas.size() - CABEM);
            g.fill(x + 163, y + TOPO, x + 165, y + TOPO + alto, 0x80201208);
            g.fill(x + 163, y + TOPO + onde, x + 165, y + TOPO + onde + tam, 0xFFC89A54);
        }
        Linha q = linhas.get(vista);
        int fx = x + FIGURA_X;
        g.fill(fx, y + TOPO, fx + FIGURA_L, y + TOPO + CABEM * LINHA - 2, 0x80201208);
        if (q.corpo != null) {
            g.pose().pushPose();
            g.pose().scale(1.0F / escala, 1.0F / escala, 1.0F);
            CriaturaNaTela.desenhar(g, q.corpo, fx + 2, y + TOPO + 4, fx + FIGURA_L - 2, y + TOPO + 104, escala, Math.round(mx * escala), Math.round(my * escala));
            g.pose().popPose();
        }
        letra(g, q.nome, fx + 6, y + TOPO + 110, FIGURA_L - 12, CLARO, 1.0F, true);
        letra(g, Estabulo.texto("tela.vida", Math.round(q.vida), Math.round(q.cheia)), fx + 6, y + TOPO + 122, FIGURA_L - 12, FRACO, 0.85F, true);
        letra(g, q.lugar(), fx + 6, y + TOPO + 133, FIGURA_L - 12, FRACO, 0.85F, true);
        letra(g, Estabulo.texto("tela.clique"), x + 18, y + A - 22, L - 36, FRACO, 0.85F, true);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int botao) {
        int i = naLinha((int) Math.round(mouseX / escala), (int) Math.round(mouseY / escala));
        if (botao != InputConstants.MOUSE_BUTTON_LEFT || i < 0 || !linhas.get(i).pode) return super.mouseClicked(mouseX, mouseY, botao);
        clique();
        RedeAssobio.mandar(new RedeAssobio.Chamar(Optional.of(linhas.get(i).id)));
        onClose();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double quanto) {
        primeira = Math.max(0, Math.min(primeira - (int) Math.signum(quanto), linhas.size() - CABEM));
        return true;
    }

    @Override
    public boolean keyPressed(int tecla, int scan, int mods) {
        if (AssobioCliente.TECLA.isActiveAndMatches(InputConstants.getKey(tecla, scan))) return true;      // ainda segurando a tecla que abriu
        return super.keyPressed(tecla, scan, mods);
    }
}
