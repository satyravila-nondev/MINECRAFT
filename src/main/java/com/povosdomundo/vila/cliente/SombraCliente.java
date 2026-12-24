package com.povosdomundo.vila.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.vila.Construcao;
import com.povosdomundo.vila.Planta;
import com.povosdomundo.vila.RedeVila;
import com.povosdomundo.vila.Terreno;
import com.povosdomundo.vila.Vilas;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * Escolher o lugar: a construcao aparece transparente onde o jogador olha, verde se cabe e vermelha se nao, com uma seta na entrada.
 * Se so falta nivelar, usar prende o lugar: as maos ficam livres, o que tapar e o que tirar fica marcado, e plano o chao a obra se confirma agachado.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SombraCliente {

    private static final double ALCANCE = 48.0D;
    /** Marcas demais nao ajudam ninguem e pesam. */
    private static final int MARCAS = 1200;

    @Nullable
    private static Construcao oque;
    private static BlockPos marco = BlockPos.ZERO;
    private static int raio, giro;
    private static List<BoundingBox> obras = List.of();
    @Nullable
    private static Level mundo;
    @Nullable
    private static BlockPos canto;
    @Nullable
    private static Terreno.Exame exame;
    private static List<BlockPos> tapar = List.of(), tirar = List.of();
    private static int espera;
    /** O lugar esta escolhido e o jogador esta nivelando. */
    private static boolean preso;
    /** O botao de usar ainda esta apertado desde a ultima escolha: segura-lo nao pode por um bloco. */
    private static boolean segurando;

    static void comecar(Construcao c, BlockPos marcoDaVila, int raioDaVila, List<BoundingBox> prontas) {
        oque = c;
        marco = marcoDaVila;
        raio = raioDaVila;
        obras = prontas;
        var jogador = Minecraft.getInstance().player;
        giro = jogador == null ? 0 : Planta.giroPara(c, jogador.getDirection().getOpposite());      // comeca com a entrada virada para quem escolhe
        preso = false;
        exame = null;
        espera = 0;
        canto = null;
        mundo = Minecraft.getInstance().level;
    }

    static void parar() {
        if (oque == null) return;
        oque = null;
        canto = null;
        exame = null;
        preso = false;
        mundo = null;
    }

    @SubscribeEvent
    public static void aoTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END) return;
        if (!mc.options.keyUse.isDown()) segurando = false;
        if (oque == null) return;
        if (mc.player == null || mc.level == null || mc.level != mundo || !mc.player.isAlive()) {
            parar();
            return;
        }
        BlockPos antes = canto;
        if (!preso) canto = mirar(mc);
        // conferir o terreno custa: so quando a sombra anda, ou de meio em meio segundo
        if (canto != null && (!canto.equals(antes) || --espera <= 0) && carregado(mc)) {
            espera = 10;
            boolean servia = exame != null && exame.serve();
            exame = Terreno.examinar(mc.level, Planta.de(oque, giro), canto, marco, raio, obras);
            tapar = aVista(mc.level, exame.tapar());
            tirar = aVista(mc.level, exame.tirar());
            if (preso && exame.serve() && !servia) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.8F));
        }
    }

    /** Uma faixa no alto da tela: embaixo, o chat cobriria. Em cima o que ha com o lugar, embaixo os botoes. */
    @SubscribeEvent
    public static void aoDesenharTela(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (oque == null || mc.options.hideGui || mc.screen != null) return;
        GuiGraphics g = event.getGuiGraphics();
        List<FormattedCharSequence> linhas = new ArrayList<>(mc.font.split(recado(), g.guiWidth() - 24));
        linhas.addAll(mc.font.split(ajuda(), g.guiWidth() - 24));
        int larg = linhas.stream().mapToInt(mc.font::width).max().orElse(0), meio = g.guiWidth() / 2, y = 26;      // abaixo da barra de um boss
        g.fill(meio - larg / 2 - 6, y - 5, meio + larg / 2 + 6, y + linhas.size() * 11 + 3, 0xB0140C06);
        for (FormattedCharSequence l : linhas) {
            g.drawCenteredString(mc.font, l, meio, y, 0xFFF0E0BC);
            y += 11;
        }
    }

    private static Component ajuda() {
        if (!preso) return Vilas.texto(exame != null && exame.desnivel() ? "botoes_marcar" : "botoes");
        return Vilas.texto(exame != null && exame.serve() ? "botoes_plano" : "nivelar").withStyle(ChatFormatting.GRAY);
    }

    private static Component recado() {
        if (canto == null || exame == null) return Vilas.texto("olhe");
        if (preso) return exame.serve() ? Vilas.texto("plano").withStyle(ChatFormatting.GREEN) : exame.texto().withStyle(ChatFormatting.YELLOW);
        if (!exame.serve()) return exame.texto().withStyle(ChatFormatting.RED);
        return Vilas.texto("sombra", oque.nome(), Vilas.texto("lado." + Planta.de(oque, giro).frente.getName())).withStyle(ChatFormatting.GREEN);
    }

    /** Longe demais, o mundo do jogador fica vazio e o chao pareceria um buraco so. */
    private static boolean carregado(Minecraft mc) {
        BoundingBox c = Planta.de(oque, giro).caixa(canto);
        for (int x = c.minX() >> 4; x <= c.maxX() >> 4; x++) for (int z = c.minZ() >> 4; z <= c.maxZ() >> 4; z++) if (!mc.level.getChunkSource().hasChunk(x, z)) return false;
        return true;
    }

    /** So o que tem um lado a mostra: o miolo de um morro nao precisa de marca. */
    private static List<BlockPos> aVista(Level mundo, List<BlockPos> todos) {
        return todos.stream().filter(p -> {
            for (Direction d : Direction.values()) if (!mundo.getBlockState(p.relative(d)).isSolidRender(mundo, p.relative(d))) return true;
            return false;
        }).limit(MARCAS).toList();
    }

    /** O bloco do chao para onde o jogador olha vira o meio da construcao. */
    @Nullable
    private static BlockPos mirar(Minecraft mc) {
        HitResult r = mc.player.pick(ALCANCE, 1.0F, false);
        if (r.getType() != HitResult.Type.BLOCK) return null;
        BlockPos alvo = ((BlockHitResult) r).getBlockPos();
        while (alvo.getY() > mc.level.getMinBuildHeight() && Terreno.sai(mc.level, alvo)) alvo = alvo.below();      // atravessa mato e arvore ate o chao
        Planta p = Planta.de(oque, giro);
        return alvo.offset(-p.largura / 2, 0, -p.fundo / 2);
    }

    @SubscribeEvent
    public static void aoClicar(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.getInstance();
        boolean usar = event.isUseItem();
        if (oque == null ? !(usar && segurando) : event.isPickBlock()) return;
        boolean confirma = usar && preso && exame != null && exame.serve() && mc.player != null && mc.player.isSecondaryUseActive();
        if (preso && !confirma && !(usar && segurando)) return;      // nivelando: as maos sao do jogador
        event.setCanceled(true);
        event.setSwingHand(false);
        if (usar && segurando) return;
        if (event.isAttack()) {
            if (mc.player != null && mc.player.isSecondaryUseActive()) {
                som(mc, 1.4F);
                parar();
            } else girar();
        } else if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND) usar();
    }

    /** A entrada passa para o lado seguinte. */
    public static void girar() {
        som(Minecraft.getInstance(), 1.4F);
        giro = giro + 1 & 3;
        canto = null;
    }

    /** Confirma, se o lugar serve; se so falta nivelar, prende a sombra ali. Aberto para as fotos dos testes. */
    public static void usar() {
        Minecraft mc = Minecraft.getInstance();
        if (oque == null || canto == null || exame == null) return;
        segurando = mc.options.keyUse.isDown();
        if (exame.serve()) {
            som(mc, 1.0F);
            RedeVila.mandar(new RedeVila.Lugar(marco, oque, canto, giro));
            parar();
        } else if (exame.desnivel()) {
            som(mc, 1.0F);
            preso = true;
            espera = 0;
        } else som(mc, 0.6F);
    }

    private static void som(Minecraft mc, float tom) {
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, tom));
    }

    @SubscribeEvent
    public static void aoDesenhar(RenderLevelStageEvent event) {
        if (oque == null || canto == null || exame == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        Vec3 olho = event.getCamera().getPosition();
        PoseStack pose = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        Planta planta = Planta.de(oque, giro);
        pose.pushPose();
        pose.translate(-olho.x, -olho.y, -olho.z);
        MarcasNoChao.desenhar(pose, buffers, planta, canto, tapar, tirar);
        // nivelando, o predio taparia o trabalho: so volta quando o chao fica plano
        if (!preso || exame.serve()) PlantaNaTela.sombra(pose, buffers, planta, canto, exame.serve() ? 0xA0FFB0 : 0xFF6A5A, 0.55F);
        pose.popPose();
    }

    private SombraCliente() {}
}
