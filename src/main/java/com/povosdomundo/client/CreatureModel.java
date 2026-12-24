package com.povosdomundo.client;

import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import com.povosdomundo.entity.montaria.Dragonete;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

/**
 * Modelo de criatura nao humanoide (javali, aranha, crocodilo).
 * Partes animadas vem da ficha gerada: head (olha), leg (anda), spider (pernas de aranha),
 * tail (balanca) e jaw (abre ao atacar). O corpo inteiro acompanha o golpe: o javali investe e joga
 * as presas para cima, a aranha empina e o crocodilo morde e sacode a presa.
 */
public class CreatureModel<T extends Mob> extends HierarchicalModel<T> {

    private final ModelPart root;
    private static final int DURACAO_GOLPE = 14;

    private final String id;
    private final List<Anim> anims = new ArrayList<>();

    /** So os bichos pequenos: as pernas deles tem juntas e os passos ficam a parte. */
    private final PassosBicho passos;

    private record Anim(ModelPart part, String kind, float phase, boolean dianteira) {}

    public CreatureModel(String id, ModelPart root, String[][] animated) {
        this.id = id;
        this.root = root;
        com.povosdomundo.bicho.Bichos.Especie especie = null;
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) if (e.id.equals(id)) especie = e;
        this.passos = especie == null ? null : new PassosBicho(id, especie.escala, root, animated);
        if (passos == null) for (String[] a : animated) {
            anims.add(new Anim(root.getChild(a[0]), a[1], Float.parseFloat(a[2]), a[0].endsWith("0") || a[0].endsWith("1") || a[0].startsWith("perna_f")));
        }
    }

    @Override
    public ModelPart root() {
        return root;
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        root.getAllParts().forEach(ModelPart::resetPose);
        netHeadYaw = Mth.wrapDegrees(netHeadYaw);      // pode vir com uma volta a mais, e aqui o giro e multiplicado
        if (passos != null) {
            float parcial = ageInTicks - entity.tickCount;
            var manso = entity instanceof com.povosdomundo.bicho.Bichinho b ? b : null;
            var enfeite = entity instanceof com.povosdomundo.bicho.Enfeite f ? f : null;
            float bate = entity instanceof Golpeador g ? g.movimento().fase(ageInTicks, DURACAO_GOLPE) : this.attackTime;
            if (enfeite != null) {
                passos.enfeitar(new PassosBicho.Estado(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, entity.getId() % 97, false, 0.0F, enfeite.nado(parcial), enfeite.medo(parcial), enfeite.voo(parcial)),
                        enfeite.sobe(parcial), enfeite.curva(parcial));
                return;
            }
            if (entity instanceof com.povosdomundo.bicho.Marinho f) {
                passos.nadar(new PassosBicho.Estado(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, entity.getId() % 97, false, Math.max(bate, 0.0F), f.nado(parcial), 0.0F, 0.0F), f.curva(parcial));
                return;
            }
            passos.animar(new PassosBicho.Estado(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, entity.getId() % 97, entity.isBaby(), Math.max(bate, 0.0F),
                    manso == null ? 0.0F : manso.nado(parcial), manso == null ? 0.0F : manso.medo(parcial), manso == null ? 0.0F : manso.voo(parcial)));
            return;
        }
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        if (!(entity instanceof Montaria) && !"felino".equals(id) && !"urso_espiritual".equals(id)) walk = 1.0F - (1.0F - walk) * (1.0F - walk);      // devagar, a passada encolhe menos do que a velocidade
        float step = limbSwing * 0.6662F;
        Movimento mov = entity instanceof Golpeador g ? g.movimento() : null;
        float f = mov == null ? -1.0F : mov.fase(ageInTicks, DURACAO_GOLPE);
        float corrida = 0.0F;
        if (mov != null) {
            float esp = mov.faseEspecial(ageInTicks, Golpe.DURACAO_ESPECIAL);
            if (esp >= 0.0F) corrida = Mth.clamp(Math.min(esp, 1.0F - esp) * 8.0F, 0.0F, 1.0F);
        }
        boolean felino = "felino".equals(id);
        float abaixa = 0.0F, estica = 0.0F;
        if (felino) {      // montaria da Mirana: so o salto e dela, os tiros sao de quem esta em cima
            float salto = mov == null ? -1.0F : mov.faseEspecial(ageInTicks, Golpe.DURACAO_ESPECIAL);
            abaixa = abaixar(salto);
            estica = pico(salto, 0.24F, 0.45F, 0.88F);
            f = -1.0F;
            corrida = 0.0F;
            walk *= 1.0F - Math.max(abaixa, estica);
            root.y += abaixa * ABAIXA;
        }
        boolean urso = "urso_espiritual".equals(id);
        float ergue = 0.0F, patada = 0.0F;
        if (urso) {      // ergue as patas da frente para bater e, antes de investir, para avisar
            float esp = mov == null ? -1.0F : mov.faseEspecial(ageInTicks, Golpe.DURACAO_ESPECIAL);
            ergue = Math.max(pico(f, 0.0F, 0.34F, 0.72F) * 0.75F, pico(esp, 0.0F, 0.26F, 0.50F));
            patada = pico(f, 0.30F, 0.48F, 0.90F);
            corrida = esp < 0.5F ? 0.0F : Mth.clamp((1.0F - esp) * 10.0F, 0.0F, 1.0F);
        }
        float bote = pico(f, 0.0F, 0.22F, 0.45F);       // prepara
        float golpe = pico(f, 0.22F, 0.42F, 1.0F);      // acerta e volta
        float cabeca = 0.0F, boca = 0.0F, patas = 0.0F;
        switch (id) {
            case "javali", "javali_guerra", "auroque", "quebra_cerca" -> {
                cabeca = bote * 0.45F - golpe * 0.75F + corrida * 0.50F;
                inclinar(bote * 0.10F - golpe * 0.16F + corrida * 0.10F, 0.0F, 0.0F);
            }
            case "aranha_cristal", "viuva" -> {
                inclinar(-bote * 0.60F + golpe * 0.12F, 0.0F, 0.0F);
                patas = bote * 0.90F - golpe * 0.35F;
                boca = bote * 0.60F;
            }
            case "urso_espiritual" -> {
                boca = 0.0F;
                cabeca = ergue * 0.35F - patada * 0.10F;
                inclinar(-ergue * 0.62F + patada * 0.10F + corrida * 0.05F, 0.0F, patada * 0.06F);
                root.y -= 11.0F * Mth.sin(ergue * 0.62F);      // apoiado nas patas de tras, que ficam atras do centro
            }
            case "lobo_gigante" -> {      // bote: abaixa, avanca de boca aberta; na arrancada, corre esticado
                cabeca = bote * 0.30F - golpe * 0.40F + corrida * 0.25F;
                inclinar(bote * 0.08F - golpe * 0.10F, 0.0F, 0.0F);
            }
            case "cervo_real", "corcel_ossudo", "dragonete" -> {
                cabeca = bote * 0.35F - golpe * 0.45F;
                inclinar(-bote * 0.12F + golpe * 0.08F, 0.0F, 0.0F);
            }
            case "devorador" -> {
                boolean suga = entity instanceof com.povosdomundo.devorador.Devorador d && d.sugando(), engasga = entity instanceof com.povosdomundo.devorador.Devorador e && e.engasgado();
                float treme = suga ? Mth.sin(ageInTicks * 1.9F) * 0.05F : engasga ? Mth.sin(ageInTicks * 0.9F) * 0.30F : 0.0F;
                boca = suga ? 0.85F + treme : engasga ? 0.45F + treme : bote * 0.75F;
                cabeca = (suga ? -0.40F : engasga ? 0.25F + treme : -bote * 0.40F) + golpe * 0.20F;
                inclinar(-bote * 0.12F + golpe * 0.12F + (engasga ? treme * 0.3F : 0.0F), 0.0F, suga ? treme : 0.0F);
            }
            case "felino" -> cabeca = abaixa * 0.25F - estica * 0.15F;
            default -> {
                boca = bote * 0.70F;
                cabeca = -bote * 0.35F + golpe * 0.15F;
                float sacode = f < 0.4F ? 0.0F : Mth.sin((f - 0.4F) * 21.0F) * (1.0F - f);
                inclinar(-bote * 0.08F, sacode * 0.35F, sacode * 0.45F);
            }
        }
        walk = Math.max(walk, corrida * 0.9F);
        float asas = 0.0F, bate = 0.0F;
        if (entity instanceof Dragonete d) {      // recolhidas no chao; no ar batem, e mais devagar quando ele so plana
            asas = d.asas(ageInTicks - entity.tickCount);
            bate = Mth.sin(ageInTicks * (d.folego() > 0 ? 0.55F : 0.20F));
            walk *= 1.0F - asas;
            root.y -= asas * bate * 1.5F;
        }
        if (!(entity instanceof Montaria) && !felino && !urso) cabeca += balancar(step, walk);
        ModelPart cranio = null, cauda = null;
        for (Anim a : anims) {
            ModelPart p = a.part;
            switch (a.kind) {
                case "head" -> {
                    cranio = p;
                    p.yRot += netHeadYaw * ((float) (Math.PI / 180.0)) * 0.6F;
                    p.xRot += headPitch * ((float) (Math.PI / 180.0)) * 0.6F + cabeca;
                }
                case "leg" -> {
                    p.xRot += Mth.cos(step + a.phase) * (felino ? 0.8F : 1.1F + corrida * 0.4F) * walk;
                    p.xRot += (a.dianteira ? -1.15F : 1.05F) * estica + (a.dianteira ? -0.45F : 0.45F) * abaixa;
                    p.xRot += asas * (a.dianteira ? 0.7F : 1.0F);
                    if (urso) p.xRot += a.dianteira ? -ergue * 0.55F - (a.phase == 0.0F ? patada * 0.9F : 0.0F) : ergue * 0.62F;
                }
                case "asa" -> {
                    float lado = p.x < 0.0F ? 1.0F : -1.0F;
                    p.zRot += lado * Mth.lerp(asas, 1.15F, 0.15F + bate * 0.55F);
                    p.yRot += lado * Mth.lerp(asas, 1.25F, 0.15F);
                }
                case "espinho" -> p.visible = !(entity instanceof com.povosdomundo.devorador.Devorador d) || d.estagio() >= 3;
                case "espolio" -> p.visible = !(entity instanceof com.povosdomundo.devorador.Devorador d) || d.estagio() >= 4;
                case "sela" -> p.visible = !(entity instanceof Montaria m) || m.mostraSela();
                case "spider" -> {
                    p.yRot += Mth.cos(step * 2.0F + a.phase) * 0.4F * walk;
                    p.zRot += Math.abs(Mth.sin(step + a.phase)) * 0.3F * walk * Math.signum(p.zRot);
                    if (a.dianteira) {
                        p.zRot -= patas * 0.6F * Math.signum(p.zRot);
                        p.yRot += patas * 0.4F * Math.signum(p.yRot);
                    }
                }
                case "tail" -> {
                    float balanco = Mth.sin(ageInTicks * 0.08F) * 0.15F + Mth.sin(step) * walk * (felino ? 0.2F : 0.5F);
                    if (felino && cauda != null) {      // a ponta acompanha o resto da cauda
                        float dx = p.x - cauda.x, dz = p.z - cauda.z;
                        p.x = cauda.x + dx * Mth.cos(balanco) + dz * Mth.sin(balanco);
                        p.z = cauda.z - dx * Mth.sin(balanco) + dz * Mth.cos(balanco);
                    }
                    cauda = p;
                    p.yRot += balanco;
                }
                case "jaw" -> {
                    if (cranio != null) {      // a boca acompanha a cabeca
                        Vector3f v = new Matrix3f().rotationZYX(0.0F, cranio.yRot, cranio.xRot)
                                .transform(new Vector3f(p.x - cranio.x, p.y - cranio.y, p.z - cranio.z));
                        p.setPos(cranio.x + v.x, cranio.y + v.y, cranio.z + v.z);
                        p.xRot += cranio.xRot;
                        p.yRot += cranio.yRot;
                    }
                    p.xRot += boca + Mth.sin(ageInTicks * 0.05F) * 0.03F;
                }
                default -> { }
            }
        }
    }

    /** O corpo acompanha as pernas: sobe e desce a cada pisada, joga o peso de um lado para o outro e a cabeca compensa. Devolve quanto ela abaixa. */
    private float balancar(float step, float walk) {
        float pisa = Mth.cos(step * 2.0F), lado = Mth.sin(step);
        switch (id) {
            case "lebre_galhada" -> {      // corre aos pulos
                root.xRot += Mth.cos(step + 0.6F) * 0.20F * walk;
                root.y -= Math.max(0.0F, lado) * 2.6F * walk;
                return -Mth.cos(step + 0.6F) * 0.16F * walk;
            }
            case "aranha_cristal", "viuva" -> {
                root.y += pisa * 0.5F * walk;
                root.yRot += lado * 0.04F * walk;
                return pisa * 0.04F * walk;
            }
            case "crocodilo", "mordida" -> {      // rasteja torcendo o corpo
                root.yRot += lado * 0.13F * walk;
                root.zRot += Mth.cos(step) * 0.05F * walk;
                return 0.0F;
            }
            default -> {
                root.y -= (1.0F + pisa) * 0.35F * walk;
                root.zRot += lado * 0.035F * walk;
                root.xRot += Mth.sin(step * 2.0F) * 0.018F * walk;
                return (0.05F + Mth.sin(step * 2.0F + 0.8F) * 0.07F) * walk;
            }
        }
    }

    /** Quantos pixels do modelo o felino desce ao se preparar para saltar e ao cair. */
    static final float ABAIXA = 3.0F;

    static float abaixar(float salto) {
        return pico(salto, 0.0F, 0.20F, 0.32F) + pico(salto, 0.82F, 0.90F, 1.0F) * 0.6F;
    }

    /** Sobe de 0 a 1 entre a e b e volta a 0 em c. */
    private static float pico(float f, float a, float b, float c) {
        if (f <= a || f >= c) return 0.0F;
        float k = f < b ? (f - a) / (b - a) : (c - f) / (c - b);
        return k * k * (3.0F - 2.0F * k);
    }

    /** Inclina o corpo inteiro sem tirar os pes do chao (o chao fica 24 pixels abaixo da origem do modelo). */
    private void inclinar(float x, float y, float z) {
        root.xRot = x;
        root.yRot = y;
        root.zRot = z;
        root.y += 24.0F * (1.0F - Mth.cos(x) * Mth.cos(z));
        root.z -= 24.0F * Mth.sin(x);
        root.x += 24.0F * Mth.sin(z);
    }
}
