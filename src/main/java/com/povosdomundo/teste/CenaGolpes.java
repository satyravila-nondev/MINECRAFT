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

    enum Modo { GOLPE, ESPECIAL, PROVOCAR, GIRO, ANDAR, PASSEAR, PARADO, VOAR, PLANAR, QUIETO }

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

    private static final String[] PEQUENOS = {"caranguejo", "tatu", "marreco", "esquilo", "pinguim", "escorpiao", "ratazana"};
    /** Os bichos no passo em que andam de verdade no mundo, bem mais devagar que as outras cenas, e depois parados. */
    private static final List<Cena> BICHOS = List.of(
            new Cena("bichos_anda", 1, java.util.stream.Stream.concat(java.util.Arrays.stream(PEQUENOS), java.util.stream.Stream.of("lebre_galhada", "capivara", "javali")).map(id -> new Ator(id, Modo.PASSEAR)).toList()),
            new Cena("bichos_para", 2, java.util.stream.Stream.concat(java.util.Arrays.stream(PEQUENOS).map(id -> new Ator(id, Modo.PARADO)),
                    java.util.stream.Stream.of("caranguejo", "escorpiao", "ratazana").map(id -> new Ator(id, Modo.GOLPE))).toList()));

    private static final String[] AVES = {"passarinho", "coruja", "gaivota"};
    private static final List<Cena> ENFEITES = List.of(
            new Cena("enfeites_anda", 1, java.util.stream.Stream.concat(java.util.Arrays.stream(new String[]{"passarinho", "coruja", "gaivota", "cogumelo"}).map(id -> new Ator(id, Modo.PASSEAR)),
                    java.util.stream.Stream.of(new Ator("cogumelo", Modo.QUIETO))).toList()),
            new Cena("enfeites_voa", 1, java.util.stream.Stream.concat(java.util.Arrays.stream(AVES).map(id -> new Ator(id, Modo.VOAR)), java.util.Arrays.stream(AVES).map(id -> new Ator(id, Modo.PLANAR))).toList()),
            new Cena("enfeites_para", 2, java.util.stream.Stream.concat(java.util.Arrays.stream(new String[]{"passarinho", "coruja", "gaivota", "cogumelo"}).map(id -> new Ator(id, Modo.PARADO)),
                    java.util.stream.Stream.of(new Ator("coruja", Modo.QUIETO))).toList()));

    private static final List<Cena> TERRA = List.of(
            new Cena("terra_anda", 1, java.util.Arrays.stream(new String[]{"mico", "suricato", "calango", "jararaca", "caracol", "ourico", "tucano", "urubu", "tsuru"}).map(id -> new Ator(id, Modo.PASSEAR)).toList()),
            new Cena("terra_voa", 1, List.of(new Ator("tucano", Modo.VOAR), new Ator("urubu", Modo.VOAR), new Ator("tsuru", Modo.VOAR), new Ator("urubu", Modo.PLANAR), new Ator("tsuru", Modo.PLANAR),
                    new Ator("jararaca", Modo.GOLPE), new Ator("caracol", Modo.QUIETO), new Ator("ourico", Modo.QUIETO))),
            new Cena("terra_para", 2, java.util.Arrays.stream(new String[]{"mico", "suricato", "calango", "jararaca", "caracol", "ourico", "tucano", "urubu", "tsuru"}).map(id -> new Ator(id, Modo.PARADO)).toList()));

    private static final String[] MARINHOS = {"agua_viva", "arraia", "cavalo_marinho", "tubarao", "foca"};
    private static final List<Cena> MAR = List.of(
            new Cena("mar_nada", 1, java.util.stream.Stream.concat(java.util.Arrays.stream(MARINHOS).map(id -> new Ator(id, Modo.PASSEAR)), java.util.stream.Stream.of(new Ator("tubarao", Modo.GOLPE), new Ator("foca", Modo.VOAR))).toList()),
            new Cena("mar_para", 2, java.util.Arrays.stream(MARINHOS).map(id -> new Ator(id, Modo.PARADO)).toList()));

    private static final List<Cena> FORA = List.of(
            new Cena("fora_anda", 1, List.of(new Ator("besouro_brasa", Modo.PASSEAR), new Ator("verme_ossos", Modo.PASSEAR), new Ator("mariposa", Modo.VOAR), new Ator("cogumelo", Modo.PASSEAR), new Ator("cogumelo", Modo.PASSEAR),
                    new Ator("cogumelo", Modo.PASSEAR), new Ator("verme_ossos", Modo.GOLPE), new Ator("mariposa", Modo.PLANAR))),
            new Cena("fora_para", 2, List.of(new Ator("besouro_brasa", Modo.PARADO), new Ator("verme_ossos", Modo.PARADO), new Ator("mariposa", Modo.PARADO), new Ator("cogumelo", Modo.PARADO))));

    private final List<Mob> mobs = new ArrayList<>();
    private final List<Cena> cenas;
    private int cena = 0, tick = -4;
    private boolean fim = false;

    CenaGolpes(String quais) {
        super(Component.literal("golpes"));
        this.cenas = switch (quais) {
            case "bichos" -> BICHOS;
            case "enfeites" -> ENFEITES;
            case "terra" -> TERRA;
            case "mar" -> MAR;
            case "nether" -> FORA;
            default -> CENAS;
        };
    }

    boolean terminou() {
        return fim;
    }

    private void montar() {
        mobs.clear();
        int i = 0;
        for (Ator a : cenas.get(cena).atores) {
            LivingEntity viva = CriaturaNaTela.criar(a.id);
            if (!(viva instanceof Mob m)) throw new IllegalStateException("Sem criatura: " + a.id);
            m.setAggressive(a.modo.ordinal() < Modo.ANDAR.ordinal());
            m.yBodyRot = m.yBodyRotO = m.yHeadRot = m.yHeadRotO = a.id.equals("caranguejo") ? 285.0F : 180.0F + 48.0F;
            if (m instanceof com.povosdomundo.bicho.Enfeite f) {
                f.cor(i++ % f.especie().variantes);
                f.posar(a.modo == Modo.VOAR || a.modo == Modo.PLANAR ? 1.0F : 0.0F, a.modo == Modo.VOAR ? 0.5F : 0.0F, a.modo == Modo.QUIETO ? 1.0F : 0.0F);
            }
            if (m instanceof com.povosdomundo.bicho.Bichinho b) b.posar(a.modo == Modo.QUIETO ? 1.0F : 0.0F, a.modo == Modo.VOAR ? 1.0F : 0.0F);      // o bicho manso so voa na agua
            if (m instanceof Golpeador g) {
                m.tickCount = BASE - 20;
                for (int k = 0; k < 3; k++) g.movimento().guarda(a.modo != Modo.ANDAR, BASE - 20 + k * 5);
            }
            mobs.add(m);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float parcial) {
        g.fillGradient(0, 0, width, height, 0xFF3A4654, 0xFF1C222B);
        if (fim) return;
        Cena c = cenas.get(cena);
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
            if (a.modo == Modo.PASSEAR) {      // a velocidade que a perna de fato ve: 4 vezes os blocos andados por tick
                double v = m.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED) * 0.9D;
                m.walkAnimation.update(m instanceof com.povosdomundo.bicho.Marinho ? 0.4F : (float) Math.min(1.0D, v * v * 8.6D), 1.0F);
            }
            if (a.modo == Modo.VOAR && m instanceof com.povosdomundo.bicho.Bichinho) m.walkAnimation.update(0.4F, 1.0F);
            if (a.modo == Modo.GOLPE && !(m instanceof Golpeador)) {
                float bate = (t % 24 - 2) / 6.0F;
                m.attackAnim = m.oAttackAnim = bate > 0.0F && bate < 1.0F ? bate : 0.0F;
            }
            int x = larg * (i % COLUNAS), y = alt * (i / COLUNAS);
            float tam = Math.max(m.getBbHeight() * 1.35F, m.getBbWidth() * 1.7F) * (a.modo == Modo.VOAR || a.modo == Modo.PLANAR ? 1.8F : 1.0F);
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
        if (tick >= (c.nome.endsWith("_para") ? 180 : TICKS)) {
            tick = -4;
            mobs.clear();
            fim = ++cena >= cenas.size();
            if (fim) cena = 0;
        }
    }
}
