package com.povosdomundo.reputacao.cliente;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.guerra.Ataque;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.Rede;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/** O que o servidor contou sobre a reputacao, a tecla que abre a lista e a barra que aparece quando ela muda. */
public final class ReputacaoCliente {

    public static final KeyMapping TECLA = new KeyMapping("key.povosdomundo.reputacao", InputConstants.KEY_K, "itemGroup.povosdomundo");
    private static final int DURA = 80, SAI = 15, ANDA = 30;

    private static final int[] PONTOS = new int[Race.values().length];
    private static int inimigo = -30, amigo = 30, aliado = 70;
    private static List<Missao> missoes = List.of();
    private static CompoundTag alfas = new CompoundTag();
    private static Rede.Mudou ultima;
    private static int idade;

    public static void receber(Rede.Estado m) {
        CompoundTag t = m.dados();
        for (Race r : Race.values()) PONTOS[r.ordinal()] = t.getInt(r.getSerializedName());
        int[] n = t.getIntArray("Niveis");
        if (n.length == 3) {
            inimigo = n[0];
            amigo = n[1];
            aliado = n[2];
        }
        List<Missao> l = new ArrayList<>();
        for (Tag x : t.getList("Missoes", Tag.TAG_COMPOUND)) l.add(Missao.ler((CompoundTag) x));
        missoes = l;
        alfas = t.getCompound("Alfas");
    }

    public static void mudou(Rede.Mudou m) {
        // varios ganhos seguidos do mesmo povo viram uma barra so
        ultima = ultima != null && ultima.povo() == m.povo() && idade < DURA ? new Rede.Mudou(m.povo(), ultima.antes(), m.agora()) : m;
        idade = 0;
        PONTOS[m.povo().ordinal()] = m.agora();
    }

    /** O mesmo que o jogo faz com o totem. */
    public static void ativou(Rede.Ativou m) {
        Minecraft mc = Minecraft.getInstance();
        net.minecraft.world.entity.Entity quem = mc.level == null ? null : mc.level.getEntity(m.quem());
        if (quem == null) return;
        mc.particleEngine.createTrackingEmitter(quem, net.minecraft.core.particles.ParticleTypes.TOTEM_OF_UNDYING, 30);
        mc.level.playLocalSound(quem.getX(), quem.getY(), quem.getZ(), net.minecraft.sounds.SoundEvents.TOTEM_USE, quem.getSoundSource(), 1.0F, 1.0F, false);
        if (quem == mc.player) mc.gameRenderer.displayItemActivation(m.item());
    }

    public static List<Missao> missoes() {
        return missoes;
    }

    public static int pontos(Race povo) {
        return PONTOS[povo.ordinal()];
    }

    public static Nivel nivel(Race povo) {
        return nivel(pontos(povo));
    }

    private static Nivel nivel(int pontos) {
        return Nivel.de(pontos, inimigo, amigo, aliado);
    }

    /** Onde o nivel comeca e onde vira o seguinte. */
    private static int piso(Nivel n) {
        return switch (n) {
            case INIMIGO -> Reputacao.MINIMO;
            case NEUTRO -> inimigo + 1;
            case AMIGO -> amigo;
            case ALIADO -> aliado;
        };
    }

    private static int teto(Nivel n) {
        return switch (n) {
            case INIMIGO -> inimigo + 1;
            case NEUTRO -> amigo;
            case AMIGO -> aliado;
            case ALIADO -> Reputacao.MAXIMO;
        };
    }

    /** "12/40": quanto ja andou dentro do nivel. */
    public static String conta(int pontos) {
        Nivel n = nivel(pontos);
        return (pontos - piso(n)) + "/" + (teto(n) - piso(n));
    }

    /** A barra do nivel atual: comeca vazia e, cheia, passa para o seguinte. */
    public static void barra(GuiGraphics g, float pontos, int x, int y, int larg, int alt, float alfa) {
        Nivel n = nivel(Math.round(pontos));
        float cheia = Mth.clamp((pontos - piso(n)) / Math.max(1.0F, teto(n) - piso(n)), 0.0F, 1.0F);
        int a = Mth.clamp((int) (alfa * 255.0F), 0, 255) << 24;
        g.fill(x - 1, y - 1, x + larg + 1, y + alt + 1, a | 0x120C08);
        g.fill(x, y, x + larg, y + alt, a | 0x3A3028);
        int ate = Math.round(larg * cheia);
        if (ate > 0) {
            g.fill(x, y, x + ate, y + alt, a | n.cor);
            g.fill(x, y + alt / 2, x + ate, y + alt, a >>> 2 & 0xFF000000);
            g.fill(x, y, x + ate, y + 1, a >>> 2 & 0xFF000000 | 0xFFFFFF);
        }
        for (int i = 1; i < 4; i++) g.fill(x + larg * i / 4, y, x + larg * i / 4 + 1, y + alt, a >>> 1 & 0xFF000000 | 0x120C08);
    }

    /** Sete linhas pequenas com todos os povos, para o Livro dos Povos. */
    public static void noLivro(GuiGraphics g, Font fonte, int x, int y) {
        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            Nivel n = nivel(r);
            miudo(g, fonte, Ataque.povo(r), x, y + 1, 0xFF3A2A1C, 0.75F);
            barra(g, pontos(r), x + 44, y + 2, 38, 4, 1.0F);
            miudo(g, fonte, n.nome(), x + 87, y + 1, n.tinta, 0.75F);
            y += 10;
        }
    }

    /** O maior Alfa vencido de cada especie, para o Livro dos Povos. */
    public static void alfasNoLivro(GuiGraphics g, Font fonte, int x, int y) {
        for (String especie : com.povosdomundo.alfa.Alfas.especies().keySet()) {
            float k = alfas.getFloat(especie);
            miudo(g, fonte, Component.translatable("entity.povosdomundo." + especie), x, y, k > 0.0F ? 0xFF3A2A1C : 0xFF9A8660, 0.75F);
            miudo(g, fonte, k > 0.0F ? com.povosdomundo.alfa.Alfas.texto("vezes", com.povosdomundo.alfa.Alfas.numero(k)) : Component.literal("?"), x + 96, y, k > 0.0F ? 0xFF8A4A10 : 0xFF9A8660, 0.75F);
            y += 8;
        }
    }

    static void miudo(GuiGraphics g, Font fonte, Component texto, int x, int y, int cor, float k) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1.0F);
        g.drawString(fonte, texto, 0, 0, cor, false);
        g.pose().popPose();
    }

    // ------------------------------------------------------------------ na tela
    private static void desenhar(ForgeGui gui, GuiGraphics g, float parcial, int largura, int altura) {
        if (ultima == null || Minecraft.getInstance().options.hideGui || Minecraft.getInstance().screen instanceof ReputacaoScreen) return;
        float t = idade + parcial, alfa = t > DURA - SAI ? (DURA - t) / SAI : 1.0F;
        if (alfa < 0.05F) return;
        Font fonte = Minecraft.getInstance().font;
        int larg = 150, x = (largura - larg) / 2, y = 44, a = Mth.clamp((int) (alfa * 255.0F), 8, 255) << 24;
        float agora = Mth.lerp(Mth.clamp(t / ANDA, 0.0F, 1.0F), ultima.antes(), ultima.agora());
        Nivel n = nivel(Math.round(agora));
        int mudou = ultima.agora() - ultima.antes();
        RenderSystem.enableBlend();
        g.drawString(fonte, Ataque.povo(ultima.povo()).copy().append(": ").append(n.nome()), x, y, a | n.cor, true);
        String quanto = (mudou > 0 ? "+" : "") + mudou;
        g.drawString(fonte, quanto, x + larg - fonte.width(quanto), y, a | (mudou > 0 ? 0x8CF07A : 0xFF7A66), true);
        barra(g, agora, x, y + 11, larg, 6, alfa);
        RenderSystem.disableBlend();
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class NoMod {
        @SubscribeEvent
        public static void aoRegistrar(RegisterGuiOverlaysEvent event) {
            event.registerAbove(VanillaGuiOverlay.TITLE_TEXT.id(), "reputacao", ReputacaoCliente::desenhar);
        }

        @SubscribeEvent
        public static void teclas(RegisterKeyMappingsEvent event) {
            event.register(TECLA);
        }
    }

    @Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class NoJogo {
        @SubscribeEvent
        public static void aoTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            while (TECLA.consumeClick()) if (mc.player != null && mc.screen == null) mc.setScreen(new ReputacaoScreen());
            if (ultima != null && !mc.isPaused() && ++idade >= DURA) ultima = null;
        }

        @SubscribeEvent
        public static void aoSair(ClientPlayerNetworkEvent.LoggingOut event) {
            java.util.Arrays.fill(PONTOS, 0);
            missoes = List.of();
            alfas = new CompoundTag();
            ultima = null;
        }
    }

    private ReputacaoCliente() {}
}
