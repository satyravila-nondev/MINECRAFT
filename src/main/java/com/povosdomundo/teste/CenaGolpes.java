package com.povosdomundo.teste;

import com.povosdomundo.cartas.cliente.CriaturaNaTela;
import com.povosdomundo.entity.anim.Golpeador;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.joml.Quaternionf;

import java.util.ArrayList;
import java.util.List;

/** Filma os movimentos quadro a quadro: cada quadro e um tick do jogo. So abre no modo de fotos. */
final class CenaGolpes extends Screen {

    enum Modo { GOLPE, ESPECIAL, PROVOCAR, GIRO, ANDAR }

    record Ator(String id, Modo modo) {}

    private static final int TICKS = 48, BASE = 1000, COLUNAS = 5;

    private record Cena(String nome, int passo, List<Ator> atores) {}

    private static final List<Cena> CENAS = List.of(
            new Cena("golpes", 1, List.of(
                    new Ator("elfo_guardiao", Modo.GOLPE), new Ator("elfo_duelista", Modo.GOLPE), new Ator("anao_guerreiro", Modo.GOLPE),
                    new Ator("lizardfolk_lanceiro", Modo.GOLPE), new Ator("goblin_bruto", Modo.GOLPE),
                    new Ator("elfo_mago", Modo.GOLPE), new Ator("kobold_sapador", Modo.GOLPE), new Ator("elfo_arqueiro", Modo.GOLPE),
                    new Ator("anao_besteiro", Modo.GOLPE), new Ator("lizardfolk_cacador", Modo.GOLPE),
                    new Ator("troll", Modo.GOLPE), new Ator("troll", Modo.ESPECIAL), new Ator("javali", Modo.GOLPE),
                    new Ator("aranha_cristal", Modo.GOLPE), new Ator("crocodilo", Modo.GOLPE))),
            new Cena("andar", 2, List.of(
                    new Ator("goblin", Modo.ANDAR), new Ator("kobold", Modo.ANDAR), new Ator("lizardfolk", Modo.ANDAR),
                    new Ator("anao", Modo.ANDAR), new Ator("elfo", Modo.ANDAR),
                    new Ator("troll", Modo.ANDAR), new Ator("ent", Modo.ANDAR), new Ator("anao_guarda", Modo.ANDAR),
                    new Ator("javali", Modo.ANDAR), new Ator("crocodilo", Modo.ANDAR),
                    new Ator("ent", Modo.GOLPE), new Ator("ent", Modo.ESPECIAL), new Ator("campeao_anao", Modo.ESPECIAL),
                    new Ator("campeao_elfo", Modo.ESPECIAL), new Ator("javali", Modo.ESPECIAL))),
            new Cena("orcs", 1, List.of(
                    new Ator("orc_guerreiro", Modo.GOLPE), new Ator("orc_berserker", Modo.GOLPE), new Ator("orc_cacador", Modo.GOLPE),
                    new Ator("orc_xama", Modo.GOLPE), new Ator("campeao_orc", Modo.ESPECIAL),
                    new Ator("orc", Modo.ANDAR), new Ator("orc_guerreiro", Modo.ANDAR), new Ator("javali_guerra", Modo.ANDAR),
                    new Ator("javali_guerra", Modo.GOLPE), new Ator("javali_guerra", Modo.ESPECIAL))),
            new Cena("mortos", 1, List.of(
                    new Ator("morto_cavaleiro", Modo.GOLPE), new Ator("morto_carnical", Modo.GOLPE), new Ator("morto_arqueiro", Modo.GOLPE),
                    new Ator("morto_necromante", Modo.ESPECIAL), new Ator("campeao_morto", Modo.ESPECIAL),
                    new Ator("morto", Modo.ANDAR), new Ator("morto_cavaleiro", Modo.ANDAR), new Ator("morto_carnical", Modo.ANDAR),
                    new Ator("morto_arqueiro", Modo.ANDAR), new Ator("morto_necromante", Modo.ANDAR))),
            new Cena("exilados", 1, List.of(
                    new Ator("exilado_vindicante", Modo.GOLPE), new Ator("exilado_sentinela", Modo.GOLPE), new Ator("exilado_cacador", Modo.GOLPE),
                    new Ator("exilado_curandeiro", Modo.ESPECIAL), new Ator("campeao_exilado", Modo.ESPECIAL),
                    new Ator("exilado", Modo.ANDAR), new Ator("exilado_vindicante", Modo.ANDAR), new Ator("exilado_sentinela", Modo.ANDAR),
                    new Ator("exilado_cacador", Modo.ANDAR), new Ator("exilado_curandeiro", Modo.ANDAR))),
            new Cena("bosses", 1, List.of(new Ator("pudge", Modo.GOLPE), new Ator("pudge", Modo.ESPECIAL), new Ator("pudge", Modo.ANDAR))),
            new Cena("axe", 1, List.of(new Ator("axe", Modo.GOLPE), new Ator("axe", Modo.ESPECIAL), new Ator("axe", Modo.PROVOCAR), new Ator("axe", Modo.GIRO),
                    new Ator("axe", Modo.ANDAR))),
            new Cena("mirana", 1, List.of(new Ator("mirana", Modo.GOLPE), new Ator("mirana", Modo.ESPECIAL), new Ator("mirana", Modo.ANDAR))),
            new Cena("druida", 1, List.of(new Ator("lone_druid", Modo.GOLPE), new Ator("lone_druid", Modo.ESPECIAL), new Ator("lone_druid", Modo.ANDAR),
                    new Ator("urso_espiritual", Modo.GOLPE), new Ator("urso_espiritual", Modo.ESPECIAL), new Ator("urso_espiritual", Modo.ANDAR))),
            new Cena("lich", 1, List.of(new Ator("lich", Modo.GOLPE), new Ator("lich", Modo.ESPECIAL), new Ator("lich", Modo.PROVOCAR), new Ator("lich", Modo.ANDAR))));

    private final List<Mob> mobs = new ArrayList<>();
    private int cena = 0, tick = -4;
    private boolean fim = false;

    CenaGolpes() {
        super(Component.literal("golpes"));
    }

    boolean terminou() {
        return fim;
    }

    private void montar() {
        mobs.clear();
        for (Ator a : CENAS.get(cena).atores) {
            LivingEntity viva = CriaturaNaTela.criar(a.id);
            if (!(viva instanceof Mob m)) throw new IllegalStateException("Sem criatura: " + a.id);
            m.setAggressive(a.modo != Modo.ANDAR);
            m.yBodyRot = m.yBodyRotO = m.yHeadRot = m.yHeadRotO = 180.0F + 48.0F;
            if (m instanceof Golpeador g) {
                m.tickCount = BASE - 20;
                for (int i = 0; i < 3; i++) g.movimento().guarda(a.modo != Modo.ANDAR, BASE - 20 + i * 5);
            }
            mobs.add(m);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        g.fillGradient(0, 0, width, height, 0xFF3A4654, 0xFF1C222B);
        if (fim) return;
        Cena c = CENAS.get(cena);
        if (mobs.isEmpty()) montar();
        int larg = width / COLUNAS, linhas = (c.atores.size() + COLUNAS - 1) / COLUNAS, alt = Math.min(height / linhas, larg * 5 / 4);
        for (int i = 0; i < mobs.size(); i++) {
            Mob m = mobs.get(i);
            Ator a = c.atores.get(i);
            int t = Math.max(0, tick);
            m.tickCount = BASE + t;
            if (tick >= 0 && m instanceof Golpeador gp && (t == 2 || t == 26)) {
                if (a.modo == Modo.GOLPE) gp.movimento().golpear(BASE + t);
                if (a.modo == Modo.ESPECIAL) gp.movimento().especial(BASE + t);
                if (a.modo == Modo.PROVOCAR) gp.movimento().especial(BASE + t, Golpeador.EVENTO_PROVOCAR);
                if (a.modo == Modo.GIRO) gp.movimento().especial(BASE + t, Golpeador.EVENTO_GIRO);
            }
            if (a.modo == Modo.ANDAR) for (int k = 0; k < c.passo; k++) m.walkAnimation.update(0.75F, 1.0F);
            int x = larg * (i % COLUNAS), y = alt * (i / COLUNAS);
            float tam = Math.max(m.getBbHeight() * 1.35F, m.getBbWidth() * 1.7F);
            g.fill(x + 6, y + alt - 14, x + larg - 6, y + alt - 13, 0x40FFFFFF);
            InventoryScreen.renderEntityInInventory(g, x + larg / 2, y + alt - 18, Math.round((alt - 22) / tam),
                    new Quaternionf().rotateZ((float) Math.PI).rotateX(-0.12F), null, m);
            g.drawCenteredString(font, m.getType().getDescription(), x + larg / 2, y + alt - 11, 0xFFE8E0C8);
        }
        g.flush();
        if (tick >= 0) {
            Minecraft mc = Minecraft.getInstance();
            Screenshot.grab(mc.gameDirectory, String.format("%s_%02d.png", c.nome, tick), mc.getMainRenderTarget(), x -> {});
        }
        tick += tick < 0 ? 1 : c.passo;
        if (tick >= TICKS) {
            tick = -4;
            mobs.clear();
            fim = ++cena >= CENAS.size();
            if (fim) cena = 0;
        }
    }
}
