package com.povosdomundo.client;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

import java.util.HashMap;
import java.util.Map;

/**
 * Os movimentos dos bichos pequenos. O passo acompanha o chao: cada pe fica parado onde pisou enquanto o corpo avanca, e so depois
 * levanta e vai para a frente. Por isso o balanco nao encolhe quando o bicho anda devagar, como acontecia antes.
 * Parado, cada um tem o que fazer: o caranguejo come, o tatu fareja, o marreco cisca, o esquilo senta para roer.
 */
final class PassosBicho {

    /** Tudo o que o desenho precisa saber do bicho neste quadro. nado, medo e voo vao de 0 a 1. */
    record Estado(float passo, float forca, float idade, float giro, float inclina, int semente, boolean filhote, float golpe, float nado, float medo, float voo) {}

    private static final float PI = (float) Math.PI, VOLTA = PI * 2.0F, GRAU = PI / 180.0F;
    /** Os pes escorregam um pouco para a perninha nao virar borrao. */
    private static final float CADENCIA = 0.72F;

    private final String id;
    private final float escala;
    private final ModelPart raiz;
    private final Map<String, ModelPart> partes = new HashMap<>();

    PassosBicho(String id, float escala, ModelPart raiz, String[][] juntas) {
        this.id = id;
        this.escala = escala;
        this.raiz = raiz;
        for (String[] j : juntas) {
            ModelPart p = raiz;
            for (String nome : j[0].split("/")) p = p.getChild(nome);
            partes.put(j[0].substring(j[0].lastIndexOf('/') + 1), p);
        }
    }

    private ModelPart p(String nome) {
        return partes.get(nome);
    }

    void animar(Estado e) {
        float anda = suave(e.forca * 7.0F) * (1.0F - e.medo);
        float olhar = Mth.clamp(e.giro, -75.0F, 75.0F) * GRAU, cabeca = Mth.clamp(e.inclina, -50.0F, 50.0F) * GRAU;
        switch (id) {
            case "caranguejo" -> caranguejo(e, anda, olhar);
            case "tatu" -> tatu(e, anda, olhar, cabeca);
            case "marreco" -> marreco(e, anda, olhar, cabeca);
            case "esquilo" -> esquilo(e, anda, olhar, cabeca);
            case "pinguim" -> pinguim(e, anda, olhar, cabeca);
            case "escorpiao" -> escorpiao(e, anda, olhar, cabeca);
            case "ratazana" -> ratazana(e, anda, olhar, cabeca);
            case "mico" -> mico(e, anda, olhar, cabeca);
            case "suricato" -> suricato(e, anda, olhar, cabeca);
            case "calango" -> calango(e, anda, olhar, cabeca);
            case "jararaca" -> jararaca(e, anda, olhar, cabeca);
            case "caracol" -> caracol(e, anda, olhar);
            case "ourico" -> ourico(e, anda, olhar, cabeca);
            case "foca" -> foca(e, anda, olhar, cabeca);
            case "besouro_brasa" -> besouro(e, anda, olhar, cabeca);
            case "verme_ossos" -> verme(e, anda, olhar, cabeca);
            default -> throw new IllegalArgumentException("Bicho sem passos: " + id);
        }
    }

    // ------------------------------------------------------------------ caranguejo
    private void caranguejo(Estado e, float anda, float olhar) {
        float passada = 6.0F, apoio = 0.56F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17;
        float parado = 1.0F - anda, golpe = Mth.sin(e.golpe * PI);
        ModelPart corpo = p("body");
        float sobe = 0.7F * anda * Mth.sin(c * 2.0F * VOLTA) + 0.35F * parado * Mth.sin(t * 0.09F) - 0.8F * anda;
        corpo.y += sobe;
        corpo.xRot += anda * (0.06F + 0.05F * Mth.sin(c * VOLTA));      // o lado que vai na frente fica um pouco mais baixo
        corpo.zRot += anda * 0.05F * Mth.cos(c * 2.0F * VOLTA) - golpe * 0.22F;
        raiz.yRot += golpe * 1.25F;      // vira de frente para beliscar
        for (int i = 0; i < 4; i++) {
            for (int lado = -1; lado <= 1; lado += 2) {
                float f = fase(c + i * 0.27F + (lado > 0 ? 0.5F : 0.0F));
                float vai = desliza(f, apoio) * passada * 0.5F * anda, ergue = levanta(f, apoio) * 2.6F * anda;
                float inquieto = parado * pulso(t + i * 41 + lado * 23, 170.0F, 9.0F);
                pisar(lado < 0 ? "e" + i : "d" + i, 5.0F, 6.0F, (i - 1.5F) * 0.9F, lado * 6.4F + vai, 23.6F - ergue - inquieto * 1.5F);
            }
        }
        // parado, leva uma pinca de cada vez a boca; andando, elas vao erguidas e sacodem
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            float come = parado * (1.0F - golpe) * trecho(t + (lado > 0 ? 75.0F : 0.0F), 150.0F, 60.0F);
            float estala = pulso(t + lado * 31, 97.0F, 7.0F) + pulso(t + lado * 31 + 90.0F, 97.0F, 7.0F);
            ModelPart braco = p("braco_" + n), pinca = p("pinca_" + n), dedo = p("dedo_" + n);
            float sacode = anda * Mth.sin(c * 2.0F * VOLTA + lado) * 0.12F, respira = parado * Mth.sin(t * 0.07F + lado) * 0.05F;
            braco.yRot += lado * (0.35F * come - 0.12F * anda) + golpe * lado * -0.15F;
            braco.zRot += -0.18F - 0.22F * anda + sacode + respira - 0.10F * come - golpe * (lado < 0 ? 0.55F : 0.25F);
            pinca.yRot += lado * (0.45F + 0.95F * come - golpe * 0.35F);
            pinca.zRot += 0.10F + 0.25F * come * Mth.sin(t * 0.55F) - sacode;
            float abre = 0.18F + 0.45F * estala + 0.30F * come * (0.5F + 0.5F * Mth.sin(t * 0.55F)) + 0.9F * bico(e.golpe, 0.0F, 0.35F, 0.6F);
            dedo.zRot -= abre;
            ModelPart olho = p("olho_" + n);
            float recolhe = Math.max(pulso(t + 13, 131.0F, 8.0F) * (lado < 0 ? 1.0F : 0.0F), Math.max(pulso(t + 60, 190.0F, 8.0F) * (lado > 0 ? 1.0F : 0.0F), golpe * 0.7F));
            olho.zRot += recolhe * 1.2F + Mth.sin(t * 0.06F + lado * 1.7F) * 0.10F + anda * Mth.sin(c * 2.0F * VOLTA + 1.0F) * 0.14F;
            olho.xRot += -olhar * 0.25F + Mth.sin(t * 0.045F + lado) * 0.12F - anda * 0.15F;
        }
    }

    // ------------------------------------------------------------------ tatu-bola
    private void tatu(Estado e, float anda, float olhar, float cabeca) {
        float medo = e.medo, fecha = suave(medo / 0.55F);
        boolean virou = medo > 0.55F;
        for (String n : new String[]{"body", "perna_fe", "perna_fd", "perna_te", "perna_td"}) p(n).visible = !virou;
        ModelPart bola = p("bola");
        bola.visible = virou;
        if (virou) {      // fecha com um tranco, balanca e assenta; de vez em quando treme de medo
            float k = Mth.clamp((medo - 0.55F) / 0.45F, 0.0F, 1.0F), tam = 0.86F + 0.14F * suave(k);
            bola.xScale = bola.yScale = bola.zScale = tam;
            bola.y += 6.0F * (1.0F - tam);
            float treme = pulso(e.idade + e.semente * 7, 34.0F, 9.0F) * Mth.sin(e.idade * 2.4F) * 0.05F;
            bola.xRot += Mth.sin(k * PI * 2.0F) * 0.35F * (1.0F - k) + treme;
            bola.zRot += treme * 0.7F;
            return;
        }
        float passada = 4.6F, apoio = 0.58F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float fareja = parado * (1.0F - fecha) * trecho(t, 210.0F, 120.0F);
        ModelPart corpo = p("body"), frente = p("frente"), tras = p("tras"), head = p("head");
        corpo.y += anda * 0.35F * Mth.sin(c * 2.0F * VOLTA) + parado * 0.2F * Mth.sin(t * 0.08F) + fecha * 1.2F;
        corpo.zRot += anda * 0.09F * Mth.sin(c * VOLTA);
        corpo.yRot += anda * 0.05F * Mth.cos(c * VOLTA);
        frente.yRot += anda * 0.13F * Mth.sin(c * VOLTA);
        frente.xRot += fareja * 0.10F + fecha * 0.75F;
        tras.yRot -= anda * 0.15F * Mth.sin(c * VOLTA);
        tras.xRot -= fecha * 0.75F;
        head.yRot += olhar * 0.7F * (1.0F - fareja) - anda * 0.10F * Mth.sin(c * VOLTA) + fareja * Mth.sin(t * 0.07F) * 0.45F;
        head.xRot += cabeca * 0.6F * (1.0F - fareja) + anda * (0.18F + 0.07F * Mth.sin(c * 2.0F * VOLTA)) + fareja * 0.30F + fecha * 1.1F;
        p("focinho").xRot += Mth.sin(t * 1.1F) * (0.05F + 0.13F * fareja);
        p("focinho").yRot += Mth.sin(t * 0.63F) * 0.10F * fareja;
        orelhas(t, anda, c, 0.5F * fecha);
        rabo(t, c, anda, 0.16F, "cauda", "cauda_2");
        p("cauda").xRot -= fecha * 0.9F;
        quatro(e, c, anda, passada, apoio, 4.0F, 1.5F, 0.0F, 0.5F, 0.5F, 0.0F, 0.0F);
        for (String n : new String[]{"fe", "fd", "te", "td"}) p("perna_" + n).y -= fecha * 2.0F;
    }

    // ------------------------------------------------------------------ marreco
    private void marreco(Estado e, float anda, float olhar, float cabeca) {
        float passada = 4.6F, apoio = 0.60F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, nado = e.nado, voo = e.voo;
        float chao = anda * (1.0F - nado) * (1.0F - voo), parado = (1.0F - anda) * (1.0F - nado) * (1.0F - voo);
        float cisca = parado * trecho(t, 230.0F, 70.0F), coca = parado * trecho(t + 115.0F, 230.0F, 45.0F), bamboleio = Mth.sin(c * VOLTA);
        ModelPart corpo = p("body"), pescoco = p("head"), cara = p("cabeca");
        corpo.zRot += chao * 0.20F * bamboleio;      // o peso vai todo para o pe que esta no chao
        corpo.yRot += chao * 0.12F * Mth.cos(c * VOLTA);
        corpo.x -= chao * 0.8F * bamboleio;
        corpo.y += -chao * 0.5F * Math.abs(Mth.cos(c * VOLTA)) + nado * (2.0F + 0.5F * Mth.sin(t * 0.11F));
        corpo.xRot += nado * 0.05F * Mth.sin(t * 0.11F + 1.0F) - voo * 0.25F + cisca * 0.30F;
        // o pescoco vai e volta: a cabeca fica parada no ar e depois alcanca o corpo
        float f = fase(c * 2.0F), avanca = (f < 0.7F ? 1.0F - f / 0.7F * 2.0F : -1.0F + suave((f - 0.7F) / 0.3F) * 2.0F) * (chao + 0.35F * nado * anda);
        float bica = cisca * (0.5F + 0.5F * Mth.sin(t * 0.8F));
        pescoco.xRot += -avanca * 0.24F + cisca * 1.35F + bica * 0.35F + voo * 0.8F;
        cara.xRot += avanca * 0.24F - cisca * 0.55F - voo * 0.75F + cabeca * 0.5F * (1.0F - cisca);
        pescoco.yRot += olhar * 0.4F * (1.0F - coca) + coca * 1.5F;      // vira para tras e arruma as penas
        cara.yRot += olhar * 0.4F * (1.0F - coca) + coca * 1.0F;
        cara.xRot += coca * (0.55F + 0.18F * Mth.sin(t * 1.3F));
        pescoco.zRot -= chao * 0.16F * bamboleio;
        p("bico").xRot += 0.35F * Math.max(bica, pulso(t + 40, 160.0F, 8.0F));
        float bate = voo * (0.95F + 0.85F * Mth.sin(e.idade * 1.7F)) + parado * trecho(t + 40.0F, 370.0F, 22.0F) * (0.6F + 0.5F * Mth.sin(t * 1.5F)) + chao * 0.06F * (1.0F + bamboleio);
        asa("asa_e", bate, 1.0F, voo);
        asa("asa_d", bate, -1.0F, voo);
        ModelPart cauda = p("cauda");
        cauda.yRot += chao * -0.25F * bamboleio + Mth.sin(t * 1.4F) * 0.38F * Math.max(trecho(t + 150.0F, 190.0F, 22.0F) * (1.0F - voo), 0.0F);
        cauda.xRot += Mth.sin(t * 0.1F) * 0.06F - voo * 0.3F;
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            float fp = fase(c + (lado < 0 ? 0.0F : 0.5F)), rema = Mth.sin(t * (0.22F + 0.25F * anda) + (lado < 0 ? 0.0F : PI));
            pe(n, desliza(fp, apoio) * passada * 0.5F * chao, levanta(fp, apoio) * 1.8F * chao, levanta(fp, apoio) * 0.7F * chao, 4.0F);
            ModelPart perna = p("perna_" + n);
            perna.xRot += nado * (0.35F + 0.65F * rema) + voo * 1.1F;
            perna.y += nado * 1.4F;
            p("pe_" + n).xRot += nado * (0.5F + 0.5F * Mth.cos(t * (0.22F + 0.25F * anda) + (lado < 0 ? 0.0F : PI))) + voo * 0.6F;
        }
    }

    private void asa(String nome, float bate, float lado, float voo) {
        ModelPart a = p(nome);
        a.zRot += lado * bate;
        a.yRot -= lado * 0.25F * voo;
    }

    // ------------------------------------------------------------------ esquilo
    private void esquilo(Estado e, float anda, float olhar, float cabeca) {
        float passada = 6.0F, apoio = 0.30F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float senta = parado * trecho(t, 260.0F, 150.0F), roi = senta * (0.6F + 0.4F * Mth.sin(t * 0.9F)), salto = Mth.sin(c * VOLTA), estica = Mth.cos(c * VOLTA), junta = 0.5F - 0.5F * estica;
        float ar = fase(c + 0.20F), pulo = ar < 0.30F ? Mth.sin(ar / 0.30F * PI) * 1.9F * anda : 0.0F;      // entre o empurrao de tras e o pouso da frente
        ModelPart corpo = p("body"), frente = p("frente"), head = p("head");
        // corre aos pulos: junta as patas embaixo do corpo, arqueia a espinha e se estica no ar
        corpo.y -= pulo + anda * junta * 0.8F + parado * 0.1F * Mth.sin(t * 0.15F);
        corpo.xRot += anda * (0.16F * salto - 0.22F * junta) - senta * 0.85F;
        frente.xRot += anda * 0.40F * junta - senta * 0.25F;
        head.xRot += cabeca * 0.6F * (1.0F - senta) + anda * (-0.10F * salto - 0.14F * junta) + senta * (0.95F + 0.05F * Mth.sin(t * 0.9F)) + parado * (1.0F - senta) * trecho(t + 20.0F, 90.0F, 30.0F) * 0.45F;
        head.yRot += arisco(t) * 0.45F * parado * (1.0F - senta * 0.6F) + olhar * 0.6F;
        orelhas(t, anda, c, 0.35F * anda);
        ModelPart c1 = p("cauda"), c2 = p("cauda_2"), c3 = p("cauda_3");
        float chicote = parado * trecho(t + 90.0F, 120.0F, 26.0F) * Mth.sin(t * 0.95F), onda = Mth.sin(t * 0.09F) * 0.06F;
        c1.xRot += senta * 0.65F - anda * (0.75F + 0.22F * Mth.sin(c * VOLTA - 0.6F)) + onda;
        c2.xRot += senta * 0.10F - anda * (0.35F + 0.28F * Mth.sin(c * VOLTA - 1.4F)) + chicote * 0.30F + onda;
        c3.xRot += -senta * 0.25F + anda * (0.25F + 0.35F * Mth.sin(c * VOLTA - 2.2F)) - chicote * 0.45F + onda * 2.0F;
        c1.yRot += Mth.sin(t * 0.07F) * 0.10F + olhar * -0.1F;
        c2.zRot += Mth.sin(t * 0.07F - 0.8F) * 0.07F;
        quatro(e, c, anda, passada, apoio, 3.0F, 1.6F, 0.90F, 0.96F, 0.50F, 0.55F, -corpo.xRot - frente.xRot);
        float cai = 2.4F * Mth.sin(corpo.xRot) + 2.2F * Mth.sin(corpo.xRot + frente.xRot) - anda * junta * 0.8F;      // o ombro sobe e desce com a espinha; a pata, nao
        for (String n : new String[]{"perna_fe", "perna_fd"}) p(n).y -= anda * cai;
        for (String n : new String[]{"perna_te", "perna_td"}) p(n).y -= pulo;
        for (int lado = -1; lado <= 1; lado += 2) {      // sentado, segura a noz com as maos
            ModelPart mao = p(lado < 0 ? "perna_fe" : "perna_fd");
            mao.xRot -= senta * (0.55F + 0.12F * roi + 0.85F);
            mao.zRot += senta * lado * 0.35F;
            mao.y -= senta * 1.2F;
            p(lado < 0 ? "pe_fe" : "pe_fd").xRot -= senta * 0.6F;
        }
    }

    // ------------------------------------------------------------------ pinguim
    private void pinguim(Estado e, float anda, float olhar, float cabeca) {
        float passada = 3.4F, apoio = 0.62F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, nado = e.nado;
        float chao = anda * (1.0F - nado), parado = (1.0F - anda) * (1.0F - nado), b = Mth.sin(c * VOLTA);
        float sacode = parado * trecho(t, 240.0F, 24.0F), espia = parado * trecho(t + 110.0F, 240.0F, 60.0F);
        ModelPart corpo = p("body"), head = p("head"), ae = p("asa_e"), ad = p("asa_d");
        corpo.zRot += chao * 0.24F * b + sacode * Mth.sin(t * 1.6F) * 0.08F + parado * 0.03F * Mth.sin(t * 0.05F);
        corpo.x -= chao * 0.9F * b;
        corpo.yRot += chao * 0.20F * Mth.cos(c * VOLTA);
        corpo.y -= chao * 0.5F * Math.abs(Mth.cos(c * VOLTA));
        corpo.xRot += chao * 0.10F - espia * 0.10F + nado * (1.35F + 0.08F * Mth.sin(t * 0.25F));      // na agua, deita e vira torpedo
        corpo.y -= nado * 5.0F;
        corpo.z += nado * 5.0F;
        head.zRot -= chao * 0.20F * b + sacode * Mth.sin(t * 1.6F - 0.5F) * 0.12F;
        head.yRot += olhar * 0.6F - chao * 0.12F * Mth.cos(c * VOLTA) + espia * Mth.sin(t * 0.13F) * 0.6F;
        head.xRot += cabeca * 0.6F - chao * 0.08F - espia * 0.25F - nado * 1.15F;
        float rema = nado * (0.75F + 0.55F * Mth.sin(t * (0.35F + 0.35F * anda))), abre = chao * 0.55F + sacode * (0.7F + 0.4F * Mth.sin(t * 1.5F)) + 0.04F * Mth.sin(t * 0.08F);
        ae.zRot += abre - chao * 0.22F * b + rema;
        ad.zRot -= abre + chao * 0.22F * b + rema;
        ae.xRot += chao * 0.18F * Mth.cos(c * VOLTA) + nado * 0.35F;
        ad.xRot += -chao * 0.18F * Mth.cos(c * VOLTA) + nado * 0.35F;
        p("cauda").yRot += -chao * 0.35F * b + sacode * Mth.sin(t * 1.9F) * 0.5F;
        p("cauda").xRot += nado * 0.4F;
        for (int lado = -1; lado <= 1; lado += 2) {
            ModelPart perna = p(lado < 0 ? "perna_e" : "perna_d");
            float f = fase(c + (lado < 0 ? 0.0F : 0.5F)), ergue = levanta(f, apoio);
            perna.z += desliza(f, apoio) * passada * 0.5F * chao;
            perna.y -= ergue * 1.7F * chao;
            perna.xRot += -ergue * 0.45F * chao + nado * (1.75F + 0.25F * Mth.sin(t * 0.5F + lado));
            perna.y -= nado * 4.0F;
            perna.z += nado * 5.0F;
        }
    }

    // ------------------------------------------------------------------ escorpiao
    private void escorpiao(Estado e, float anda, float olhar, float cabeca) {
        float passada = 5.4F, apoio = 0.58F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float arma = bico(e.golpe, 0.0F, 0.25F, 0.46F), fere = bico(e.golpe, 0.24F, 0.44F, 1.0F);
        ModelPart corpo = p("body"), head = p("head");
        corpo.y += anda * 0.35F * Mth.sin(c * 2.0F * VOLTA) + parado * 0.25F * Mth.sin(t * 0.08F) + arma * 0.8F;
        corpo.yRot += anda * 0.07F * Mth.sin(c * VOLTA);
        corpo.zRot += anda * 0.05F * Mth.cos(c * VOLTA);
        corpo.xRot += arma * 0.08F - fere * 0.12F;
        corpo.z += arma * 1.2F - fere * 2.4F;
        head.yRot += olhar * 0.35F - anda * 0.05F * Mth.sin(c * VOLTA);
        head.xRot += cabeca * 0.25F;
        for (int i = 0; i < 4; i++) {
            for (int lado = -1; lado <= 1; lado += 2) {
                float f = fase(c + i * 0.27F + (lado > 0 ? 0.5F : 0.0F)), inquieto = parado * pulso(t + i * 37 + lado * 29, 190.0F, 9.0F);
                float z = desliza(f, apoio) * passada * 0.5F * anda;
                pisar(lado < 0 ? "e" + i : "d" + i, 4.0F, 6.0F, lado * (i == 0 || i == 3 ? 5.4F : 6.2F), (i - 1.5F) * 1.9F + z, 23.6F - levanta(f, apoio) * 2.3F * anda - inquieto * 1.4F);
            }
        }
        // o rabo ondula gomo por gomo; no golpe encolhe, e desenrola por cima da cabeca
        String[] gomos = {"cauda", "cauda_2", "cauda_3", "cauda_4", "bolsa", "ferrao"};
        float[] encolhe = {-0.30F, 0.10F, 0.10F, 0.15F, 0.10F, 0.0F}, desenrola = {0.90F, 0.35F, -0.30F, -0.50F, -0.20F, 0.0F};
        for (int i = 0; i < gomos.length; i++) {
            ModelPart g = p(gomos[i]);
            g.xRot += Mth.sin(t * 0.08F - i * 0.7F) * 0.06F + anda * Mth.sin(c * 2.0F * VOLTA - i * 0.6F) * 0.05F + arma * encolhe[i] + fere * desenrola[i];
            g.yRot += Mth.sin(t * 0.055F - i * 0.5F) * 0.07F + anda * Mth.sin(c * VOLTA - i * 0.5F) * 0.06F;
        }
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            float abre = 0.12F + 0.38F * (pulso(t + lado * 27, 110.0F, 8.0F) + pulso(t + lado * 27 + 98.0F, 110.0F, 8.0F)) + arma * 0.6F;
            float tateia = Mth.sin(t * 0.06F + lado * 1.3F) * 0.12F;
            p("braco_" + n).yRot += -lado * (0.45F + tateia + arma * 0.35F - fere * 0.45F) + anda * 0.08F * Mth.sin(c * VOLTA);
            p("braco_" + n).xRot += -0.08F - arma * 0.35F + tateia * 0.5F;
            p("pinca_" + n).yRot += lado * (0.70F + tateia * 0.8F - fere * 0.15F);
            p("dedo_" + n).yRot -= lado * abre;
        }
    }

    // ------------------------------------------------------------------ ratazana
    private void ratazana(Estado e, float anda, float olhar, float cabeca) {
        float passada = 5.0F, apoio = 0.52F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float fareja = parado * trecho(t, 180.0F, 100.0F), arma = bico(e.golpe, 0.0F, 0.22F, 0.45F), morde = bico(e.golpe, 0.22F, 0.42F, 1.0F);
        ModelPart corpo = p("body"), frente = p("frente"), head = p("head");
        corpo.y -= anda * (0.4F + 0.5F * Mth.sin(c * 2.0F * VOLTA)) + parado * 0.15F * Mth.sin(t * 0.18F);
        corpo.xRot += anda * 0.06F * Mth.sin(c * 2.0F * VOLTA + 0.8F) + arma * 0.10F - morde * 0.16F;
        corpo.yRot += anda * 0.08F * Mth.sin(c * VOLTA);
        corpo.z += arma * 1.0F - morde * 2.2F;
        frente.yRot -= anda * 0.16F * Mth.sin(c * VOLTA);
        frente.xRot -= fareja * 0.16F + morde * 0.12F;
        head.yRot += olhar * 0.6F + anda * 0.08F * Mth.sin(c * VOLTA) + fareja * Mth.sin(t * 0.09F) * 0.35F;
        head.xRot += cabeca * 0.6F - fareja * 0.20F + fareja * Mth.sin(t * 0.17F) * 0.14F + arma * 0.45F - morde * 0.45F - anda * 0.05F * Mth.sin(c * 2.0F * VOLTA);
        p("focinho").xRot += Mth.sin(t * 1.5F) * (0.04F + 0.10F * fareja);
        orelhas(t, anda, c, 0.25F * anda + 0.4F * arma);
        rabo(t, c, anda, 0.30F, "cauda", "cauda_2", "cauda_3");
        p("cauda").xRot += 0.12F - anda * 0.10F;
        p("cauda_2").xRot += 0.05F;
        quatro(e, c, anda, passada, apoio, 3.0F, 1.5F, 0.0F, 0.5F, 0.55F, 0.05F, 0.0F);
    }

    // ------------------------------------------------------------------ mico
    private void mico(Estado e, float anda, float olhar, float cabeca) {
        float passada = 6.0F, apoio = 0.50F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float senta = parado * trecho(t, 280.0F, 190.0F), coca = senta * trecho(t + 200.0F, 140.0F, 40.0F);
        ModelPart corpo = p("body"), frente = p("frente"), head = p("head");
        corpo.y -= anda * (0.3F + 0.6F * Math.abs(Mth.sin(c * VOLTA))) - parado * 0.12F * Mth.sin(t * 0.13F);
        corpo.xRot += anda * 0.07F * Mth.sin(c * 2.0F * VOLTA) - senta * 0.95F;
        frente.yRot -= anda * 0.12F * Mth.sin(c * VOLTA);
        frente.xRot -= senta * 0.10F;
        head.xRot += cabeca * 0.6F + senta * 1.0F - anda * 0.06F * Mth.sin(c * 2.0F * VOLTA);
        head.yRot += olhar * 0.6F + parado * arisco(t) * 0.7F * (1.0F - coca);
        head.zRot += parado * trecho(t + 70.0F, 190.0F, 50.0F) * 0.35F - coca * 0.30F;      // entorta a cabeca, curioso
        orelhas(t, anda, c, 0.0F);
        // o rabo sobe num S e enrola na ponta
        float onda = Mth.sin(t * 0.08F), passo = anda * Mth.sin(c * VOLTA);
        p("cauda").xRot += 0.55F + senta * 0.55F + anda * 0.25F + onda * 0.06F;
        p("cauda_2").xRot += 0.45F + Mth.sin(t * 0.08F - 0.8F) * 0.09F;
        p("cauda_3").xRot += -0.75F + Mth.sin(t * 0.08F - 1.6F) * 0.14F;
        p("cauda_4").xRot += -1.10F + Mth.sin(t * 0.08F - 2.4F) * 0.20F;
        p("cauda").yRot += Mth.sin(t * 0.05F) * 0.18F + passo * 0.20F;
        p("cauda_2").yRot += Mth.sin(t * 0.05F - 0.8F) * 0.16F + passo * 0.15F;
        quatro(e, c, anda, passada, apoio, 4.0F, 1.8F, 0.0F, 0.5F, 0.55F, 0.05F, -corpo.xRot * anda);
        p("perna_fe").xRot += senta * 0.85F;      // apoiado numa mao, a outra coca a orelha
        p("perna_fd").xRot += senta * (0.85F * (1.0F - coca / Math.max(senta, 0.01F))) - coca * (1.75F + 0.25F * Mth.sin(t * 1.6F));
        p("perna_fd").zRot -= coca * 0.25F;
    }

    // ------------------------------------------------------------------ suricato
    private void suricato(Estado e, float anda, float olhar, float cabeca) {
        float passada = 5.4F, apoio = 0.46F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float vigia = parado * trecho(t, 340.0F, 250.0F), cava = parado * trecho(t + 80.0F, 340.0F, 70.0F);
        ModelPart corpo = p("body"), frente = p("frente"), head = p("head");
        corpo.y -= anda * (0.3F + 0.5F * Mth.sin(c * 2.0F * VOLTA)) + parado * 0.10F * Mth.sin(t * 0.12F);
        corpo.xRot += anda * 0.07F * Mth.sin(c * 2.0F * VOLTA + 0.8F) - vigia * 1.38F + cava * 0.16F;
        corpo.yRot += anda * 0.07F * Mth.sin(c * VOLTA) + vigia * 0.10F * Mth.sin(t * 0.03F);
        frente.yRot -= anda * 0.14F * Mth.sin(c * VOLTA);
        frente.xRot += -vigia * 0.10F + cava * 0.10F;
        head.xRot += cabeca * 0.6F + vigia * 1.42F + cava * (0.35F + 0.08F * Mth.sin(t * 0.8F));
        head.yRot += olhar * 0.5F + vigia * arisco(t * 0.7F) * 1.1F;      // varre o horizonte aos trancos
        p("focinho").xRot += Mth.sin(t * 1.3F) * (0.04F + 0.10F * cava);
        orelhas(t, anda, c, 0.0F);
        rabo(t, c, anda, 0.14F, "cauda", "cauda_2", "cauda_3");
        p("cauda").xRot += vigia * 1.12F + anda * 0.55F - 0.12F;
        p("cauda_2").xRot += vigia * 0.12F + anda * 0.12F;
        quatro(e, c, anda, passada, apoio, 3.0F, 1.6F, 0.0F, 0.5F, 0.55F, 0.05F, 0.0F);
        for (int lado = -1; lado <= 1; lado += 2) {      // em pe, os bracos caem sobre a barriga; no chao, cava com uma mao de cada vez
            ModelPart mao = p(lado < 0 ? "perna_fe" : "perna_fd");
            mao.xRot += vigia * (0.95F + 0.05F * Mth.sin(t * 0.09F + lado)) + cava * 0.75F * Mth.sin(t * 0.9F + (lado < 0 ? 0.0F : PI));
            mao.zRot += vigia * lado * 0.10F;
        }
    }

    // ------------------------------------------------------------------ calango
    private void calango(Estado e, float anda, float olhar, float cabeca) {
        float passada = 6.4F, apoio = 0.50F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float flexao = parado * trecho(t, 200.0F, 56.0F) * (0.5F + 0.5F * Mth.sin(t * 0.55F)), s = Mth.sin(c * VOLTA);
        ModelPart corpo = p("body"), head = p("head");
        corpo.y -= flexao * 1.3F + anda * 0.5F - parado * 0.25F;      // parado, deita a barriga; de vez em quando faz flexao para marcar o lugar
        corpo.xRot -= flexao * 0.16F;
        p("frente").yRot += anda * 0.30F * s;
        p("tras").yRot -= anda * 0.30F * s;
        corpo.yRot += anda * 0.12F * Mth.cos(c * VOLTA);
        head.yRot += olhar * 0.6F - anda * 0.26F * s + parado * arisco(t) * 0.55F;
        head.xRot += cabeca * 0.6F - parado * 0.16F - flexao * 0.22F;
        p("papo").y += (0.5F + 0.5F * Mth.sin(t * 0.30F)) * 0.45F * parado + flexao * 0.7F;
        String[] gomos = {"cauda", "cauda_2", "cauda_3"};
        for (int i = 0; i < gomos.length; i++) {
            ModelPart g = p(gomos[i]);
            g.yRot += anda * 0.42F * Mth.sin(c * VOLTA - 0.9F - i * 0.9F) + parado * Mth.sin(t * 0.045F - i * 0.9F) * 0.20F;
            g.xRot += i == 0 ? -0.10F + anda * 0.16F : anda * 0.06F + 0.05F;
        }
        String[] nomes = {"fe", "fd", "te", "td"};
        float[] fases = {0.0F, 0.5F, 0.5F, 0.0F};
        for (int i = 0; i < 4; i++) {
            float f = fase(c + fases[i]), lado = i % 2 == 0 ? -1.0F : 1.0F, calor = parado * pulso(t + i * 45, 180.0F, 14.0F);      // levanta um pe de cada vez da areia quente
            pisar(nomes[i], 3.0F, 3.0F, lado * 3.3F, (i < 2 ? -1.0F : 1.0F) + desliza(f, apoio) * passada * 0.5F * anda, 23.7F - levanta(f, apoio) * 1.5F * anda - calor * 1.6F);
        }
    }

    // ------------------------------------------------------------------ jararaca
    /** Cada gomo segue o caminho do que vai na frente: a onda desce pelo corpo na velocidade do chao. Parada, enrola e ergue a cabeca. */
    private void jararaca(Estado e, float anda, float olhar, float cabeca) {
        float t = e.idade + e.semente * 17, atraso = 0.95F, largo = 0.55F, c = ciclo(e, VOLTA / atraso * 4.0F, 1.0F) * VOLTA;
        float arma = bico(e.golpe, 0.0F, 0.22F, 0.42F), bote = bico(e.golpe, 0.20F, 0.40F, 1.0F), rosca = (1.0F - anda) * (1.0F - 0.55F * bote), ergue = Math.max(rosca * (0.75F + 0.08F * Mth.sin(t * 0.06F)), 0.9F * Math.max(arma, bote));
        ModelPart corpo = p("body"), head = p("head"), lingua = p("lingua");
        corpo.x += anda * largo * 4.0F / atraso * Mth.cos(c) - rosca * 3.6F;
        corpo.z += rosca * 7.5F + arma * 2.0F - bote * 7.0F;
        corpo.y -= 4.0F * Mth.sin(ergue);
        corpo.xRot -= ergue;
        corpo.yRot += anda * largo * Mth.sin(c);
        p("gomo_1").xRot += ergue;
        for (int i = 1; i < 7; i++) {
            ModelPart g = p("gomo_" + i);
            g.yRot += anda * largo * (Mth.sin(c - i * atraso) - Mth.sin(c - (i - 1) * atraso)) + (i == 1 ? 0.0F : rosca * (0.92F + i * 0.05F));
            if (i == 6) g.yRot += (1.0F - anda) * Mth.sin(t * 0.12F) * 0.20F + arma * Mth.sin(t * 3.0F) * 0.25F;      // a ponta do rabo treme antes do bote
        }
        head.xRot += ergue + cabeca * 0.4F - bote * 0.35F;
        head.yRot += olhar * 0.6F * rosca - anda * largo * 0.8F * Mth.sin(c) + rosca * Mth.sin(t * 0.04F) * 0.25F;
        p("queixo").xRot += Math.max(bote, arma * 0.5F) * 0.95F;
        float prova = Math.max(pulso(t, 58.0F, 12.0F), pulso(t + 16.0F, 116.0F, 10.0F)) * (1.0F - bote);
        lingua.visible = prova > 0.05F;
        lingua.z += 2.2F * (1.0F - prova);
        lingua.xRot += Mth.sin(t * 2.2F) * 0.35F;
    }

    // ------------------------------------------------------------------ caracol
    private void caracol(Estado e, float anda, float olhar) {
        float t = e.idade + e.semente * 17, c = ciclo(e, 5.0F, 1.0F), parado = (1.0F - anda) * (1.0F - e.medo), some = suave(e.medo), espia = parado * trecho(t, 260.0F, 120.0F);
        ModelPart corpo = p("body"), frente = p("frente"), casco = p("casco");
        float estica = anda * 0.11F * Mth.sin(c * VOLTA) + parado * 0.02F * Mth.sin(t * 0.06F);      // o pe estica e encolhe, e o casco vem atras
        corpo.zScale = (1.0F + estica) * (1.0F - 0.45F * some);
        corpo.xScale = 1.0F - estica * 0.4F;
        frente.z += some * 5.0F;
        frente.xRot += -0.12F - espia * 0.28F + anda * 0.07F * Mth.sin(c * VOLTA + 1.0F) + some * 0.5F;
        frente.yRot += olhar * 0.5F + espia * Mth.sin(t * 0.05F) * 0.45F;
        frente.visible = p("cauda").visible = some < 0.8F;
        p("cauda").yRot += Mth.sin(t * 0.04F) * 0.12F;
        for (int lado = -1; lado <= 1; lado += 2) {
            ModelPart h = p(lado < 0 ? "haste_e" : "haste_d");
            float recolhe = Math.max(some * 2.0F, pulso(t + lado * 37, 170.0F, 14.0F) * 0.6F);
            h.yScale = Math.max(0.1F, 1.0F - recolhe);
            h.zRot += lado * (0.22F + 0.10F * Mth.sin(t * 0.07F + lado));
            h.xRot += -0.10F + Mth.sin(t * 0.055F + lado * 1.4F) * 0.22F;
        }
        float balanco = anda * Mth.sin(c * VOLTA - 1.0F), treme = some * pulso(t, 44.0F, 9.0F) * Mth.sin(t * 2.3F) * 0.04F;
        casco.y += some * 1.9F;
        casco.z -= estica * 4.0F;
        casco.xRot += balanco * 0.05F + treme;
        casco.zRot += anda * 0.04F * Mth.sin(c * PI) + treme;
        for (int i = 1; i <= 3; i++) {
            ModelPart g = p("cogu_" + i);
            g.xRot += -anda * 0.10F * Mth.sin(c * VOLTA - 1.8F - i * 0.4F) + 0.04F * Mth.sin(t * 0.07F + i);
            g.zRot += (i == 2 ? -0.18F : i == 3 ? 0.20F : 0.05F) + 0.05F * Mth.sin(t * 0.06F + i * 1.7F) + treme * 3.0F;
        }
    }

    // ------------------------------------------------------------------ ourico
    private void ourico(Estado e, float anda, float olhar, float cabeca) {
        float medo = e.medo, fecha = suave(medo / 0.55F);
        boolean virou = medo > 0.55F;
        for (String n : new String[]{"body", "perna_fe", "perna_fd", "perna_te", "perna_td"}) p(n).visible = !virou;
        ModelPart bola = p("bola");
        bola.visible = virou;
        if (virou) {      // os espinhos arrepiam quando treme
            float k = Mth.clamp((medo - 0.55F) / 0.45F, 0.0F, 1.0F), treme = pulso(e.idade + e.semente * 7, 38.0F, 9.0F) * Mth.sin(e.idade * 2.4F), tam = 0.86F + 0.14F * suave(k) + Math.abs(treme) * 0.04F;
            bola.xScale = bola.yScale = bola.zScale = tam;
            bola.y += 3.5F * (1.0F - tam);
            bola.xRot += Mth.sin(k * PI * 2.0F) * 0.30F * (1.0F - k) + treme * 0.05F;
            bola.zRot += treme * 0.04F;
            return;
        }
        float passada = 3.4F, apoio = 0.56F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda, fareja = parado * (1.0F - fecha) * trecho(t, 190.0F, 110.0F);
        ModelPart corpo = p("body"), head = p("head"), nariz = p("focinho");
        corpo.y += anda * 0.25F * Mth.sin(c * 2.0F * VOLTA) + parado * 0.12F * Mth.sin(t * 0.10F) + fecha * 1.0F;
        corpo.zRot += anda * 0.11F * Mth.sin(c * VOLTA);
        corpo.yRot += anda * 0.08F * Mth.cos(c * VOLTA);
        corpo.xRot += fareja * 0.08F + fecha * 0.2F;
        head.yRot += olhar * 0.6F * (1.0F - fareja) - anda * 0.10F * Mth.sin(c * VOLTA) + fareja * Mth.sin(t * 0.08F) * 0.5F;
        head.xRot += cabeca * 0.5F * (1.0F - fareja) + fareja * 0.25F + fecha * 1.1F + anda * 0.06F * Mth.sin(c * 2.0F * VOLTA);
        nariz.xRot += Mth.sin(t * 1.2F) * (0.06F + 0.14F * fareja);
        nariz.yRot += Mth.sin(t * 0.7F) * 0.12F * fareja;
        orelhas(t, anda, c, 0.4F * fecha);
        quatro(e, c, anda, passada, apoio, 2.4F, 1.1F, 0.0F, 0.5F, 0.5F, 0.0F, 0.0F);
        for (String n : new String[]{"fe", "fd", "te", "td"}) p("perna_" + n).y -= fecha * 1.2F;
    }

    // ------------------------------------------------------------------ foca
    /** Na terra, a barriga vai em solavancos: junta, ergue a frente e se joga. Na agua, estica e so a parte de tras balanca. */
    private void foca(Estado e, float anda, float olhar, float cabeca) {
        float passada = 5.0F, c = ciclo(e, passada, 1.0F), t = e.idade + e.semente * 17, nado = suave(e.nado), chao = anda * (1.0F - nado), parado = (1.0F - anda) * (1.0F - nado);
        float s = Mth.sin(c * VOLTA), k = Mth.cos(c * VOLTA), banana = parado * trecho(t, 260.0F, 80.0F), palma = parado * trecho(t + 130.0F, 390.0F, 46.0F), pose = parado * (1.0F - banana);
        ModelPart corpo = p("body"), frente = p("frente"), head = p("head"), tras = p("tras"), cauda = p("cauda");
        corpo.y += -chao * (0.6F + 0.9F * s) + nado * 0.6F * Mth.sin(t * 0.12F) + parado * 0.12F * Mth.sin(t * 0.09F) - palma * 0.3F;
        corpo.xRot += chao * 0.10F * k + e.inclina * GRAU * 0.7F * nado;
        frente.xRot += -chao * (0.20F + 0.22F * s) - pose * 0.32F - banana * 0.50F - palma * 0.18F;
        tras.xRot += chao * 0.20F * Mth.sin(c * VOLTA - 1.2F) + banana * 0.45F;
        cauda.xRot += chao * 0.25F * Mth.sin(c * VOLTA - 2.2F) + banana * 0.55F;
        head.xRot += cabeca * 0.5F * (1.0F - nado) + chao * (0.18F + 0.18F * s) + pose * 0.30F + banana * 0.10F;
        head.yRot += olhar * 0.6F + pose * arisco(t * 0.6F) * 0.45F;
        head.zRot += parado * trecho(t + 60.0F, 210.0F, 40.0F) * 0.25F;
        p("focinho").xRot += Mth.sin(t * 1.1F) * 0.05F * parado;
        float onda = e.passo * 0.55F + t * 0.06F, bate = nado * (0.16F + 0.30F * Math.min(1.0F, e.forca * 1.6F));
        tras.yRot += bate * Mth.sin(onda);
        cauda.yRot += bate * 1.2F * Mth.sin(onda - 0.9F);
        corpo.yRot -= bate * 0.3F * Mth.sin(onda);
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            ModelPart nad = p("nad_" + n), pe = p("pe_" + n);
            nad.zRot += lado * (0.12F * (1.0F - nado) + chao * 0.35F * Math.max(0.0F, -s) + nado * (0.35F + 0.15F * Mth.sin(t * 0.13F)) + palma * 0.35F);
            nad.yRot += lado * (-chao * 0.45F * k - nado * 0.55F + palma * (0.85F + 0.45F * Mth.sin(t * 0.9F)));      // bate palma
            pe.yRot += lado * (0.22F + 0.10F * Mth.sin(t * 0.10F) + nado * 0.12F * Mth.sin(onda - 1.6F));
            pe.zRot += lado * nado * 0.9F;      // na agua os pes de tras viram leme em pe
        }
    }

    // ------------------------------------------------------------------ besouro de brasa
    /** Seis pernas, tres de cada vez no chao. Parado, limpa as antenas; as vezes abre a casca, mostra a brasa e tenta voar, sem sair do lugar. */
    private void besouro(Estado e, float anda, float olhar, float cabeca) {
        float passada = 5.0F, apoio = 0.55F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, parado = 1.0F - anda;
        float abre = parado * trecho(t, 300.0F, 90.0F), zumbe = parado * trecho(t - 14.0F, 300.0F, 62.0F), limpa = parado * trecho(t + 130.0F, 300.0F, 60.0F);
        ModelPart corpo = p("body"), head = p("head");
        corpo.y += anda * 0.30F * Mth.sin(c * 2.0F * VOLTA) + parado * 0.20F * Mth.sin(t * 0.07F) - zumbe * (0.9F + 0.25F * Mth.sin(t * 2.6F));
        corpo.zRot += anda * 0.06F * Mth.sin(c * VOLTA);
        corpo.yRot += anda * 0.05F * Mth.cos(c * VOLTA);
        corpo.xRot -= abre * 0.12F;
        head.yRot += olhar * 0.45F - anda * 0.06F * Mth.sin(c * VOLTA);
        head.xRot += cabeca * 0.4F + abre * 0.16F + limpa * (0.28F + 0.05F * Mth.sin(t * 0.7F)) - parado * pulso(t + 60.0F, 170.0F, 16.0F) * 0.30F;      // ergue o chifre
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            ModelPart capa = p("capa_" + n), asa = p("asa_" + n);
            float respira = 0.03F * (1.0F + Mth.sin(t * 0.07F)) + anda * 0.02F * (1.0F + Mth.sin(c * 2.0F * VOLTA));
            capa.yRot += lado * (abre * 0.75F + respira);
            capa.xRot += abre * 0.45F + respira;
            capa.zRot -= lado * abre * 0.35F;
            asa.visible = abre > 0.25F;
            asa.yRot -= lado * (0.55F * (1.0F - zumbe));
            asa.zRot -= lado * (0.25F + zumbe * 0.55F * Mth.sin(t * 2.6F));
            p("mand_" + n).yRot += lado * (0.10F + 0.30F * Math.max(pulso(t + 25.0F, 88.0F, 9.0F), pulso(t + 34.0F, 88.0F, 9.0F)));
            ModelPart ant = p("ant_" + n), ponta = p("ant_" + n + "2");
            float coca = limpa * trecho(t + (lado > 0 ? 100.0F : 130.0F), 300.0F, 30.0F);
            ant.yRot -= lado * (0.45F + 0.16F * Mth.sin(t * 0.10F + lado) - coca * 0.5F);
            ant.xRot += -0.45F + 0.18F * Mth.sin(t * 0.13F + lado * 1.4F) + anda * 0.10F * Mth.sin(c * 2.0F * VOLTA + lado) + coca * 1.0F;
            ponta.xRot += 0.35F + 0.20F * Mth.sin(t * 0.13F + lado * 1.4F - 0.9F);
            for (int i = 0; i < 3; i++) {
                float f = fase(c + ((i + (lado > 0 ? 1 : 0)) % 2 == 0 ? 0.0F : 0.5F)), mao = i == 0 ? coca : 0.0F, inquieto = parado * pulso(t + i * 43 + lado * 29, 180.0F, 9.0F);
                pisar(n + i, 4.0F, 5.0F, lado * (5.4F - mao * 2.6F), (i - 1) * 2.2F + desliza(f, apoio) * passada * 0.5F * anda - mao * 3.6F, 23.6F - levanta(f, apoio) * 2.0F * anda - inquieto * 1.3F - mao * (3.4F + 0.5F * Mth.sin(t * 0.9F)));
            }
        }
    }

    // ------------------------------------------------------------------ verme de ossos
    /** Anda feito lagarta: a onda sobe e desce, corre para tras na velocidade do chao e as costelas pisam onde ela encosta. Parado, ergue a frente e balanca. */
    private void verme(Estado e, float anda, float olhar, float cabeca) {
        float t = e.idade + e.semente * 17, atraso = 1.15F, gomo = 3.6F, alto = 0.50F, c = ciclo(e, VOLTA / atraso * gomo, 1.0F) * VOLTA;
        float arma = bico(e.golpe, 0.0F, 0.24F, 0.44F), bote = bico(e.golpe, 0.22F, 0.42F, 1.0F), parado = (1.0F - anda) * (1.0F - bote), ergue = Math.max(parado * (0.55F + 0.10F * Mth.sin(t * 0.05F)), 0.85F * arma);
        ModelPart corpo = p("body"), head = p("head");
        corpo.y -= anda * alto * gomo / atraso * (1.0F + Mth.cos(c)) + 2.0F * gomo * Mth.sin(ergue);
        corpo.xRot += anda * alto * Mth.sin(c) - ergue;
        corpo.z += arma * 2.4F - bote * 6.0F;
        corpo.yRot += parado * 0.16F * Mth.sin(t * 0.045F);
        for (int i = 0; i < 7; i++) {
            if (i > 0) {
                ModelPart g = p("gomo_" + i);
                g.xRot += anda * alto * (Mth.sin(c - i * atraso) - Mth.sin(c - (i - 1) * atraso)) + (i == 2 ? ergue : 0.0F);
                g.yRot += (1.0F - 0.6F * anda) * 0.17F * Mth.sin(t * 0.045F - i * 0.8F) + (i == 1 ? -parado * 0.10F * Mth.sin(t * 0.045F) : 0.0F);
                g.zRot += 0.05F * Mth.sin(t * 0.06F - i * 0.6F);
            }
            if (i == 6) continue;
            float pisa = anda * Mth.sin(c - i * atraso), treme = arma * Mth.sin(t * 3.0F + i) * 0.12F + pulso(t - i * 3.0F, 120.0F, 9.0F) * 0.35F * parado;      // um arrepio desce pela espinha
            for (int lado = -1; lado <= 1; lado += 2) {
                ModelPart k = p("costela_" + (lado < 0 ? "e" : "d") + i);
                k.zRot += lado * (0.42F - 0.30F * Math.max(0.0F, anda * Mth.cos(c - i * atraso)) - treme);
                k.yRot -= lado * pisa * 0.40F;
            }
        }
        head.xRot += ergue - anda * alto * 0.7F * Mth.sin(c) + cabeca * 0.4F - arma * 0.25F + bote * 0.10F;
        head.yRot += olhar * 0.6F * (1.0F - anda * 0.5F) + parado * arisco(t * 0.5F) * 0.35F;
        head.zRot += parado * 0.12F * Mth.sin(t * 0.037F);
        p("queixo").xRot += 0.05F + arma * 0.75F + bote * 0.15F + parado * pulso(t, 74.0F, 10.0F) * 0.45F;
        for (int lado = -1; lado <= 1; lado += 2) p(lado < 0 ? "garra_e" : "garra_d").yRot -= lado * (0.10F + arma * 0.75F - bote * 0.30F + 0.22F * parado * (pulso(t + 11.0F, 74.0F, 8.0F) + 0.3F * Mth.sin(t * 0.08F)));
    }

    // ------------------------------------------------------------------ mar
    /** curva: para onde esta virando, de -1 a 1. Fora da agua todos se debatem de lado. */
    void nadar(Estado e, float curva) {
        float t = e.idade + e.semente * 17, fora = 1.0F - suave(e.nado);
        ModelPart corpo = p("body");
        switch (id) {
            case "agua_viva" -> aguaViva(e, t, corpo);
            case "arraia" -> arraia(e, t, corpo, curva);
            case "cavalo_marinho" -> cavaloMarinho(e, t, corpo, curva);
            case "tubarao" -> tubarao(e, t, corpo, curva);
            default -> throw new IllegalArgumentException("Bicho sem nado: " + id);
        }
        if (!id.equals("agua_viva") && !id.equals("arraia")) corpo.zRot += fora * (1.45F + 0.15F * Mth.sin(t * 0.9F));
        if (!id.equals("cavalo_marinho")) corpo.xRot += e.inclina * GRAU * (1.0F - fora);
    }

    /** Fecha depressa e abre devagar; a franja, as fitas e os fios chegam atrasados. */
    private void aguaViva(Estado e, float t, ModelPart corpo) {
        float f = fase(t / 46.0F), pulsa = f < 0.28F ? suave(f / 0.28F) : 1.0F - suave((f - 0.28F) / 0.72F), atras = fase(t / 46.0F - 0.10F), franja = atras < 0.28F ? suave(atras / 0.28F) : 1.0F - suave((atras - 0.28F) / 0.72F);
        corpo.xScale = corpo.zScale = 1.0F - pulsa * 0.16F;
        corpo.yScale = 1.0F + pulsa * 0.14F;
        corpo.y -= pulsa * 1.6F - 0.8F * Mth.sin(t * 0.03F);
        corpo.xRot += 0.10F * Mth.sin(t * 0.021F);
        corpo.zRot += 0.10F * Mth.cos(t * 0.027F);
        corpo.yRot += t * 0.006F;
        ModelPart saia = p("saia");
        saia.xScale = saia.zScale = 1.0F + (0.5F - franja) * 0.16F;
        for (int i = 0; i < 4; i++) {
            float a = (i < 2 ? -1.0F : 1.0F), b = i == 0 || i == 3 ? -1.0F : 1.0F, onda = Mth.sin(t * 0.09F - i * 0.8F);
            p("fita_" + i).xRot += a * 0.10F * (1.0F - franja) + onda * 0.12F;
            p("fita_" + i).zRot -= b * 0.10F * (1.0F - franja) - 0.08F * Mth.cos(t * 0.07F + i);
            p("fita_" + i + "b").xRot += Mth.sin(t * 0.09F - i * 0.8F - 1.0F) * 0.24F;
        }
        for (int i = 0; i < 8; i++) {      // os fios abrem para fora quando o domo relaxa e se juntam no impulso
            float giro = (float) Math.atan2(p("fio_" + i).x, -p("fio_" + i).z), abre = 0.30F * (1.0F - franja) - 0.10F;
            ModelPart fio = p("fio_" + i), ponta = p("fio_" + i + "b");
            fio.xRot -= Mth.cos(giro) * abre + 0.07F * Mth.sin(t * 0.08F + i);
            fio.zRot -= Mth.sin(giro) * abre + 0.07F * Mth.cos(t * 0.07F + i * 1.3F);
            ponta.xRot += Mth.cos(giro) * abre * 0.8F + 0.16F * Mth.sin(t * 0.08F + i - 1.1F);
            ponta.zRot += Mth.sin(giro) * abre * 0.8F + 0.16F * Mth.cos(t * 0.07F + i * 1.3F - 1.1F);
        }
    }

    /** A onda sai do ombro e chega atrasada na ponta; de vez em quando so plana. */
    private void arraia(Estado e, float t, ModelPart corpo, float curva) {
        float onda = e.passo * 0.42F + t * 0.075F, forca = (0.45F + 0.55F * Math.min(1.0F, e.forca * 2.0F)) * (1.0F - 0.75F * trecho(t, 230.0F, 60.0F));
        corpo.y -= forca * 0.9F * Mth.sin(onda - 0.4F);
        corpo.zRot += curva * 0.45F;
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            p("asa_" + n).zRot -= lado * (0.10F + 0.36F * forca * Mth.sin(onda));
            p("ponta_" + n).zRot -= lado * (0.40F * forca * Mth.sin(onda - 0.8F));
            p("fim_" + n).zRot -= lado * (0.12F + 0.50F * forca * Mth.sin(onda - 1.6F));
            p("asa_" + n).xRot += 0.10F * forca * Mth.cos(onda);
        }
        String[] gomos = {"cauda", "cauda_2", "cauda_3"};
        for (int i = 0; i < 3; i++) {
            p(gomos[i]).yRot += 0.10F * Mth.sin(t * 0.06F - i * 0.8F) - curva * 0.25F;
            p(gomos[i]).xRot += 0.07F * forca * Mth.sin(onda - 1.0F - i * 0.7F);
        }
    }

    /** Em pe: sobe e desce, a barbatana das costas treme sem parar e o rabo enrola e desenrola. */
    private void cavaloMarinho(Estado e, float t, ModelPart corpo, float curva) {
        float vai = Math.min(1.0F, e.forca * 3.0F), agarra = 0.5F + 0.5F * Mth.sin(t * 0.035F);
        corpo.y += 0.9F * Mth.sin(t * 0.07F);
        corpo.xRot += 0.10F + vai * 0.24F + 0.05F * Mth.sin(t * 0.07F + 1.0F);
        corpo.zRot += curva * 0.25F;
        p("head").xRot += -0.05F - vai * 0.12F + 0.10F * Mth.sin(t * 0.05F) + pulso(t, 150.0F, 12.0F) * 0.35F;
        p("head").yRot += arisco(t * 0.6F) * 0.35F * (1.0F - vai);
        p("leque").yRot += Mth.sin(t * 2.3F) * 0.55F;
        p("nad_e").yRot -= 0.45F + 0.40F * Mth.sin(t * 2.0F);
        p("nad_d").yRot += 0.45F + 0.40F * Mth.sin(t * 2.0F + 1.0F);
        p("cauda").xRot -= 0.18F + 0.12F * agarra;
        p("cauda_2").xRot -= 0.40F + 0.35F * agarra;
        p("cauda_3").xRot -= 0.70F + 0.55F * agarra;
        p("cauda_4").xRot -= 0.85F + 0.65F * agarra;
    }

    /** O S nasce atras da cabeca e cresce ate o leme. No bote, ergue o focinho e abre a boca. */
    private void tubarao(Estado e, float t, ModelPart corpo, float curva) {
        float onda = e.passo * 0.46F + t * 0.07F, forca = 0.10F + 0.17F * Math.min(1.0F, e.forca * 1.3F), arma = bico(e.golpe, 0.0F, 0.28F, 0.50F), morde = bico(e.golpe, 0.30F, 0.48F, 1.0F);
        corpo.yRot += forca * 0.35F * Mth.sin(onda + 0.9F) + morde * 0.25F * Mth.sin(t * 1.4F);
        corpo.zRot += curva * 0.35F;
        corpo.z -= morde * 5.0F;
        p("head").yRot += -forca * 0.45F * Mth.sin(onda + 0.9F) + curva * 0.22F;
        p("head").xRot -= arma * 0.40F + morde * 0.12F;
        p("queixo").xRot += 0.06F + 0.04F * Mth.sin(t * 0.09F) + arma * 0.75F + morde * 0.20F;
        p("tras").yRot += forca * Mth.sin(onda) - curva * 0.25F;
        p("cauda").yRot += forca * 1.35F * Mth.sin(onda - 0.8F) - curva * 0.25F;
        p("leme").yRot += forca * 1.6F * Mth.sin(onda - 1.6F);
        for (int lado = -1; lado <= 1; lado += 2) {
            ModelPart n = p(lado < 0 ? "nad_e" : "nad_d");
            n.zRot += lado * (0.32F + 0.05F * Mth.sin(t * 0.06F)) + curva * 0.20F;
            n.yRot -= lado * 0.32F;
        }
    }

    // ------------------------------------------------------------------ enfeites
    void enfeitar(Estado e, float sobe, float curva) {
        float anda = suave(e.forca * 7.0F) * (1.0F - e.medo), olhar = Mth.clamp(e.giro, -75.0F, 75.0F) * GRAU, cabeca = Mth.clamp(e.inclina, -50.0F, 50.0F) * GRAU;
        if (id.equals("cogumelo")) cogumelo(e, anda, olhar);
        else if (id.equals("mariposa")) mariposa(e, anda, olhar, sobe, curva);
        else ave(e, anda, olhar, cabeca, sobe, curva);
    }

    /** O modelo esta deitado, na pose de voo; no chao o corpo se ergue sobre as pernas e as asas se fecham. */
    private void ave(Estado e, float anda, float olhar, float cabeca, float sobe, float curva) {
        boolean coruja = id.equals("coruja"), urubu = id.equals("urubu"), plana = urubu || id.equals("gaivota"), tsuru = id.equals("tsuru"), tucano = id.equals("tucano"), miudo = tucano || id.equals("passarinho");
        float t = e.idade + e.semente * 17, voo = suave(e.voo), nado = e.nado * (1.0F - voo), chao = anda * (1.0F - voo) * (1.0F - nado), parado = (1.0F - anda) * (1.0F - voo) * (1.0F - nado), sono = suave(e.medo);
        float passada = tsuru ? 9.0F : miudo ? 4.0F : 3.6F, apoio = miudo ? 0.40F : 0.60F, c = ciclo(e, passada, apoio), acordado = parado * (1.0F - sono);
        float cisca = coruja ? 0.0F : acordado * trecho(t, 190.0F, 60.0F), bica = cisca * (0.5F + 0.5F * Mth.sin(t * 0.75F)), arruma = acordado * trecho(t + 95.0F, 230.0F, 44.0F);
        float pulo = miudo ? Math.abs(Mth.sin(c * VOLTA)) * 1.6F * chao : 0.0F, bamboleio = miudo ? 0.0F : Mth.sin(c * VOLTA) * chao;
        float ergue = (coruja ? 1.05F : miudo ? 0.45F : urubu ? 0.55F : 0.14F) * (1.0F - voo) * (1.0F - 0.7F * nado) - cisca * (tsuru ? 0.20F : miudo ? 0.75F : 0.55F) - bica * 0.15F;

        // asas: o passarinho bate em rajadas e se fecha entre elas, a gaivota plana, a coruja bate devagar e sem barulho
        float ritmo = tucano ? 1.15F : miudo ? 1.75F : tsuru ? 0.36F : plana ? 0.42F : 0.50F, rajada = miudo ? (Mth.sin(t * 0.32F) > -0.45F || sobe > 0.15F ? 1.0F : 0.0F) : plana ? Math.max(trecho(t, urubu ? 260.0F : 120.0F, 46.0F), suave(sobe * 2.5F)) : Math.max(0.55F, suave(sobe * 3.0F));
        float batida = Mth.sin(e.idade * ritmo + e.semente), atraso = Mth.sin(e.idade * ritmo + e.semente - 1.0F), forca = (miudo ? 1.0F : plana ? 0.60F : 0.75F) * rajada;
        float aberta = voo * (miudo && rajada == 0.0F ? 0.35F : 1.0F), sacode = acordado * trecho(t + 150.0F, 310.0F, 16.0F) * (0.4F + 0.4F * Mth.sin(t * 1.9F));
        float danca = tsuru ? acordado * trecho(t + 30.0F, 520.0F, 90.0F) : 0.0F, salta = danca * Math.abs(Mth.sin(t * 0.16F)) * 3.0F;      // o tsuru abre as asas e pula no lugar
        sacode += danca * (0.95F + 0.30F * Mth.sin(t * 0.32F));
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            ModelPart asa = p("asa_" + n), ponta = p("ponta_" + n);
            asa.zRot -= lado * (aberta * (1.52F + (urubu ? 0.26F : plana ? 0.16F : 0.05F) + batida * forca) + sacode + (1.0F - voo) * 0.05F);
            asa.yRot += lado * aberta * 0.10F;
            if (ponta != null) {
                ponta.zRot -= lado * (-3.05F * (1.0F - aberta) * (1.0F - danca) + aberta * ((urubu ? 0.10F : plana ? -0.30F : -0.10F) + atraso * forca * 0.65F));
                ponta.yRot += lado * aberta * 0.12F;
            }
        }

        ModelPart corpo = p("body"), cara = p("head");
        corpo.xRot -= ergue + voo * (0.10F + sobe * 0.45F);
        corpo.zRot += curva * voo * 0.55F + bamboleio * 0.12F;
        corpo.y += -pulo - salta - voo * (batida * forca * (miudo ? 0.5F : 0.9F)) + nado * (1.4F + 0.4F * Mth.sin(t * 0.10F)) + parado * 0.12F * Mth.sin(t * 0.12F);
        corpo.x += bamboleio * 0.5F;
        cara.xRot += ergue * (cisca > 0.1F ? 0.4F : 1.0F) + voo * sobe * 0.35F + cabeca * 0.6F * (1.0F - cisca) + sono * 0.35F + arruma * 0.55F - bica * 0.2F;
        cara.yRot += olhar * 0.6F * (1.0F - arruma) * (1.0F - sono) + arruma * 2.1F;
        if (coruja) {      // vira a cabeca quase para tras e a deita de lado para ouvir
            cara.yRot += acordado * (1.0F - arruma) * arisco(t * 0.4F) * 1.5F;
            cara.zRot += acordado * trecho(t + 60.0F, 170.0F, 50.0F) * 0.55F;
            p("palpebra").visible = e.medo > 0.5F || pulso(t, 83.0F, 5.0F) > 0.2F;
            corpo.y += sono * 0.5F + sono * 0.15F * Mth.sin(t * 0.06F);
        } else {
            cara.yRot += acordado * (1.0F - cisca) * (1.0F - arruma) * arisco(t) * 0.6F;
            cara.z += chao * (miudo ? 0.0F : 0.7F * Mth.sin(c * 2.0F * VOLTA));
        }
        if (tsuru) {      // o pescoco estica no voo, desce ate o chao para ciscar e fica para tras a cada passo
            float vai = Mth.sin(c * 2.0F * VOLTA) * chao * 0.16F, dobra = voo * 1.30F + cisca * 2.05F + bica * 0.15F;
            cara.xRot += dobra + vai - danca * 0.35F;
            p("cabeca").xRot += -voo * 1.25F - cisca * 0.75F - vai + danca * (0.30F + 0.25F * Mth.sin(t * 0.32F));
        }
        p("bico").xRot += 0.35F * Math.max(bica, pulso(t + 40.0F, miudo ? 70.0F : 150.0F, 8.0F) * (1.0F - sono));
        ModelPart cauda = p("cauda");
        cauda.xRot += ergue * 0.35F - acordado * 0.45F * pulso(t + 20.0F, 47.0F, 7.0F) - voo * sobe * 0.35F + Mth.sin(t * 0.1F) * 0.04F;
        cauda.zRot -= curva * voo * 0.4F;

        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            ModelPart perna = p("perna_" + n), pata = p("pe_" + n);
            if (miudo) {      // pula com os dois pes juntos
                perna.y -= pulo;
                perna.xRot += chao * 0.5F * Mth.sin(c * 2.0F * VOLTA);
            } else {
                float f = fase(c + (lado < 0 ? 0.0F : 0.5F));
                pe(n, desliza(f, apoio) * passada * 0.5F * chao, levanta(f, apoio) * (tsuru ? 2.6F : 1.3F) * chao, levanta(f, apoio) * 0.6F * chao, tsuru ? 8.0F : 3.0F);
                perna.y -= salta;
            }
            perna.xRot += voo * 1.35F + nado * (0.5F + 0.4F * Mth.sin(t * 0.25F + (lado < 0 ? 0.0F : PI)));
            perna.y += nado * 1.4F - voo * 0.6F;
            pata.xRot += voo * 0.7F;
        }
    }

    /** Voa em batidas largas, com as asas de tras atrasadas. Pousada, abre e fecha as asas devagar para mostrar os olhos. */
    private void mariposa(Estado e, float anda, float olhar, float sobe, float curva) {
        float t = e.idade + e.semente * 17, voo = suave(e.voo), chao = 1.0F - voo, ritmo = 0.62F, b = t * ritmo, forca = 0.75F + 0.25F * suave(sobe * 2.0F);
        float fecha = chao * (0.5F + 0.5F * Mth.sin(t * 0.055F)) * (0.35F + 0.65F * trecho(t, 260.0F, 150.0F)), treme = chao * trecho(t + 60.0F, 260.0F, 24.0F) * Mth.sin(t * 2.1F) * 0.10F;
        ModelPart corpo = p("body"), head = p("head"), cauda = p("cauda");
        corpo.y += chao * 0.10F * Mth.sin(t * 0.09F) - voo * (1.2F + 1.5F * Mth.sin(b - 1.9F));
        corpo.xRot -= voo * (0.22F + sobe * 0.30F + 0.08F * Mth.sin(b - 1.2F));
        corpo.zRot += curva * voo * 0.50F + chao * anda * 0.05F * Mth.sin(t * 0.8F);
        head.xRot += voo * 0.15F + chao * 0.06F * Mth.sin(t * 0.07F);
        head.yRot += olhar * 0.4F * chao + chao * arisco(t * 0.5F) * 0.25F;
        cauda.xRot += voo * (0.18F + 0.16F * Mth.sin(b - 2.4F)) + chao * 0.05F * Mth.sin(t * 0.11F);
        for (int lado = -1; lado <= 1; lado += 2) {
            String n = lado < 0 ? "e" : "d";
            ModelPart asa = p("asa_" + n), tras = p("tras_" + n), ant = p("ant_" + n), perna = p("perna_" + n);
            float bate = voo * (0.22F + 0.85F * forca * Mth.sin(b)), segue = voo * (0.16F + 0.75F * forca * Mth.sin(b - 0.55F));
            asa.zRot -= lado * (bate + fecha * 1.15F + chao * 0.04F + treme);
            asa.yRot += lado * (voo * 0.18F * Mth.cos(b) - chao * 0.12F);
            p("ponta_" + n).zRot -= lado * (voo * 0.50F * forca * Mth.sin(b - 0.9F) + fecha * 0.10F);
            tras.zRot -= lado * (segue + fecha * 1.05F + chao * 0.02F + treme);
            tras.yRot += lado * chao * 0.10F;
            p("fita_" + n).xRot += voo * (0.10F + 0.40F * Mth.sin(b - 1.7F)) + 0.06F * Mth.sin(t * 0.08F + lado);
            p("fita_" + n).yRot += 0.10F * Mth.sin(t * 0.06F + lado) + curva * voo * 0.3F;
            ant.yRot -= lado * (0.40F + 0.08F * Mth.sin(t * 0.09F + lado));
            ant.xRot += -0.40F + voo * 0.25F + 0.14F * Mth.sin(t * 0.12F + lado * 1.3F);
            perna.xRot += voo * 0.9F;
        }
    }

    /** Anda gingando com o chapeu atrasado; as vezes danca sozinho. Com medo, afunda e so o chapeu fica de fora. */
    private void cogumelo(Estado e, float anda, float olhar) {
        float passada = 3.4F, apoio = 0.55F, c = ciclo(e, passada, apoio), t = e.idade + e.semente * 17, medo = suave(e.medo), parado = (1.0F - anda) * (1.0F - medo);
        float danca = parado * trecho(t, 420.0F, 110.0F), g = Mth.sin(c * VOLTA), d = Mth.sin(t * 0.42F), treme = medo * pulso(t, 41.0F, 10.0F) * Mth.sin(t * 2.2F) * 0.05F;
        ModelPart corpo = p("body"), chapeu = p("chapeu");
        corpo.zRot += anda * 0.17F * g + danca * 0.22F * d + treme;
        corpo.yRot += olhar * 0.5F * (1.0F - danca) + danca * 0.35F * Mth.sin(t * 0.21F);
        corpo.y += medo * 6.6F - anda * 0.7F * Math.abs(Mth.cos(c * VOLTA)) - danca * 0.9F * Math.abs(d);
        float respira = Mth.sin(t * 0.09F) * 0.02F, amassa = respira * parado - danca * 0.05F * Math.abs(d) + anda * 0.04F * Mth.cos(c * 2.0F * VOLTA);
        corpo.yScale = 1.0F + amassa;
        corpo.xScale = corpo.zScale = 1.0F - amassa * 0.6F;
        chapeu.zRot += -anda * 0.13F * Mth.sin(c * VOLTA - 0.7F) - danca * 0.20F * Mth.sin(t * 0.42F - 0.8F) + parado * 0.03F * Mth.sin(t * 0.05F);
        chapeu.xRot += parado * 0.05F * Mth.sin(t * 0.063F) - parado * (1.0F - danca) * trecho(t + 210.0F, 260.0F, 40.0F) * 0.28F;      // levanta a aba para espiar
        chapeu.yRot += danca * 0.4F * Mth.sin(t * 0.21F - 0.6F);
        p("aba").y += 0.25F * Mth.sin(t * 0.09F - 0.5F);
        for (int lado = -1; lado <= 1; lado += 2) {
            ModelPart perna = p(lado < 0 ? "perna_e" : "perna_d");
            float f = fase(c + (lado < 0 ? 0.0F : 0.5F));
            perna.visible = e.medo < 0.6F;
            perna.z += desliza(f, apoio) * passada * 0.5F * anda;
            perna.y += -levanta(f, apoio) * 1.3F * anda - danca * 1.1F * Math.max(0.0F, lado * d) + medo * 1.5F;
            perna.xRot -= levanta(f, apoio) * 0.35F * anda;
        }
    }

    // ------------------------------------------------------------------ pecas do passo
    /** Quantos passos completos ja deu. O jogo soma 4 por bloco andado; daqui sai quanto do modelo passou pelo chao. */
    private float ciclo(Estado e, float passada, float apoio) {
        float pixels = 4.0F / escala * (e.filhote ? 1.0F / (0.55F * 3.0F) : 1.0F);      // no filhote o jogo conta o passo tres vezes
        return e.passo * pixels * apoio / passada * CADENCIA;
    }

    /** Onde o pe esta, de -1 (na frente) a 1 (atras). No chao anda junto com o chao; no ar, volta com calma nas pontas. */
    private static float desliza(float f, float apoio) {
        if (f < apoio) return f / apoio * 2.0F - 1.0F;
        return 1.0F - 2.0F * suave((f - apoio) / (1.0F - apoio));
    }

    private static float levanta(float f, float apoio) {
        return f < apoio ? 0.0F : Mth.sin((f - apoio) / (1.0F - apoio) * PI);
    }

    /** Balanca uma perna reta de comprimento longo ate o pe ir a z, e deixa a sola deitada. */
    private void pe(String n, float z, float ergue, float ponta, float longo) {
        ModelPart perna = p("perna_" + n);
        float a = (float) Math.asin(Mth.clamp(z / longo, -0.9F, 0.9F));
        perna.xRot += a;
        perna.y += longo * (1.0F - Mth.cos(a)) - ergue;
        p("pe_" + n).xRot += -a + ponta;
    }

    /** Quatro patas; as fases dizem a ordem em que cada uma pisa, e nivela desfaz a inclinacao do corpo nas da frente. */
    private void quatro(Estado e, float c, float anda, float passada, float apoio, float longo, float ergue, float fe, float fd, float te, float td, float nivela) {
        String[] nomes = {"fe", "fd", "te", "td"};
        float[] fases = {fe, fd, te, td};
        for (int i = 0; i < 4; i++) {
            float f = fase(c + fases[i]), alto = levanta(f, apoio) * anda;
            pe(nomes[i], desliza(f, apoio) * passada * 0.5F * anda, alto * ergue, alto * 0.7F, longo);
            if (i < 2) p("perna_" + nomes[i]).xRot += nivela * 0.8F;
        }
    }

    /** Dobra o quadril e o joelho para a ponta da perna ficar exatamente no ponto pedido: x e z contados do quadril, y do modelo. */
    private void pisar(String n, float coxa, float canela, float x, float z, float y) {
        ModelPart cx = p("coxa_" + n);
        float plano = Mth.sqrt(x * x + z * z), cai = y - cx.y, d = Mth.clamp(Mth.sqrt(plano * plano + cai * cai), Math.abs(coxa - canela) + 0.1F, coxa + canela - 0.05F);
        float quadril = angulo(coxa, d, canela), joelho = angulo(coxa, canela, d);
        cx.yRot = (float) Mth.atan2(-x, -z);
        cx.xRot = (float) Mth.atan2(cai, plano) - quadril;
        p("canela_" + n).xRot = PI - joelho;
    }

    /** Angulo entre os lados a e b de um triangulo cujo terceiro lado e c. */
    private static float angulo(float a, float b, float c) {
        return (float) Math.acos(Mth.clamp((a * a + b * b - c * c) / (2.0F * a * b), -1.0F, 1.0F));
    }

    private void orelhas(float t, float anda, float c, float deita) {
        p("orelha_e").xRot -= deita + anda * 0.10F * Mth.sin(c * 2.0F * VOLTA);
        p("orelha_d").xRot -= deita + anda * 0.10F * Mth.sin(c * 2.0F * VOLTA + 0.7F);
        p("orelha_e").zRot -= pulso(t, 73.0F, 6.0F) * 0.45F;
        p("orelha_d").zRot += pulso(t + 31, 101.0F, 6.0F) * 0.45F;
    }

    /** Uma onda que desce do quadril ate a ponta. */
    private void rabo(float t, float c, float anda, float quanto, String... gomos) {
        for (int i = 0; i < gomos.length; i++) {
            ModelPart g = p(gomos[i]);
            g.yRot += (1.0F - anda) * Mth.sin(t * 0.07F - i * 0.9F) * quanto + anda * Mth.sin(c * VOLTA - 0.6F - i * 1.0F) * quanto * 1.2F;
            g.xRot += Mth.sin(t * 0.05F - i * 0.8F) * quanto * 0.25F;
        }
    }

    // ------------------------------------------------------------------ curvas
    private static float fase(float v) {
        return v - Mth.floor(v);
    }

    private static float suave(float v) {
        float k = Mth.clamp(v, 0.0F, 1.0F);
        return k * k * (3.0F - 2.0F * k);
    }

    /** Sobe de 0 a 1 entre a e b e volta a 0 em c; golpe negativo quer dizer que nao ha golpe. */
    private static float bico(float f, float a, float b, float c) {
        if (f <= a || f >= c) return 0.0F;
        return suave(f < b ? (f - a) / (b - a) : (c - f) / (c - b));
    }

    /** Um gesto rapido de dura ticks a cada volta. */
    private static float pulso(float t, float volta, float dura) {
        float f = fase(t / volta) * volta;
        return f < dura ? Mth.sin(f / dura * PI) : 0.0F;
    }

    /** Vale 1 durante um trecho de cada volta, entrando e saindo com calma. */
    private static float trecho(float t, float volta, float dura) {
        float f = fase(t / volta) * volta, borda = Math.min(8.0F, dura * 0.3F);
        return suave(f / borda) * suave((dura - f) / borda);
    }

    /** Vira a cabeca aos trancos: olha para um lado, para, olha para outro. */
    private static float arisco(float t) {
        int n = Mth.floor(t / 23.0F);
        float de = Mth.sin(n * 12.9898F), ate = Mth.sin((n + 1) * 12.9898F);
        return Mth.lerp(suave(fase(t / 23.0F) * 6.0F), de, ate);
    }
}
