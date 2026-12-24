package com.povosdomundo.client;

import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.entity.boss.Lich;
import com.povosdomundo.entity.boss.Mirana;
import com.povosdomundo.entity.anim.Golpeador;
import com.povosdomundo.entity.anim.Movimento;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

import org.joml.Matrix3f;
import org.joml.Vector3f;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modelo humanoide com proporcoes proprias por raca.
 * - Restaura os pivos de cada raca depois da animacao padrao (goblin curvado, anao largo...).
 * - Cubos "v{n}_" so aparecem na variacao n.
 * - Anima cauda (balanca), orelhas (mexem) e capa/cabelo (esvoacam ao andar).
 * - Em combate usa a guarda e os golpes da arma da classe (ver Poses) e, andando, o jeito de cada povo.
 */
public class RaceModel<T extends Mob> extends HumanoidModel<T> {

    private final Andar andar;
    private final ModelPart[] parts;
    private final float[][] pivots;
    private final List<ModelPart> variantParts = new ArrayList<>();
    private final List<Integer> variantIds = new ArrayList<>();
    private final List<Anim> anims = new ArrayList<>();

    private record Anim(ModelPart part, String kind, float side, float x, float y, float z) {}

    public RaceModel(String id, ModelPart root, String[][] variants, String[][] animated) {
        super(root);
        this.andar = Andar.de(id);
        this.conde = "conde".equals(id);
        this.parts = new ModelPart[]{head, hat, body, rightArm, leftArm, rightLeg, leftLeg};
        this.pivots = new float[parts.length][];
        for (int i = 0; i < parts.length; i++) {
            pivots[i] = new float[]{parts[i].x, parts[i].y, parts[i].z};
        }
        for (String[] v : variants) {
            variantParts.add(root.getChild(v[0]).getChild(v[1]));
            variantIds.add(Integer.parseInt(v[2]));
        }
        for (String[] a : animated) {
            ModelPart p = root.getChild(a[0]).getChild(a[1]);
            anims.add(new Anim(p, a[2], Float.parseFloat(a[3]), p.xRot, p.yRot, p.zRot));
        }
    }

    /** O Conde tem o braco mais comprido, e a espada acompanha o tamanho dele. */
    @Override
    public void translateToHand(net.minecraft.world.entity.HumanoidArm lado, com.mojang.blaze3d.vertex.PoseStack pose) {
        super.translateToHand(lado, pose);
        if (!conde) return;
        pose.translate(0.0F, 0.2F, 0.0F);
        pose.scale(1.5F, 1.5F, 1.5F);
    }

    public void setVariant(int variant) {
        for (int i = 0; i < variantParts.size(); i++) {
            variantParts.get(i).visible = variantIds.get(i) == variant;
        }
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        netHeadYaw = Mth.wrapDegrees(netHeadYaw);      // pode vir com uma volta a mais, e aqui o giro e multiplicado
        Movimento mov = entity instanceof Golpeador g ? g.movimento() : null;
        if (mov != null) this.attackTime = 0.0F;      // os golpes sao os de Poses, nao o balanco padrao do braco
        boolean amazona = entity instanceof Mirana;
        if (amazona) this.riding = true;      // o felino e desenhado junto com ela, em MiranaRenderer
        super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        if (amazona) montar();
        if (entity instanceof Lich) {      // as "pernas" sao a barra do manto: so balancam para tras quando ele desliza
            float deriva = 0.30F * Mth.clamp(limbSwingAmount, 0.0F, 1.0F) + Mth.sin(ageInTicks * 0.07F) * 0.05F;
            rightLeg.setRotation(deriva, 0.0F, 0.0F);
            leftLeg.setRotation(deriva, 0.0F, 0.0F);
        }
        for (int i = 0; i < parts.length; i++) {
            parts[i].x = pivots[i][0];
            parts[i].y = pivots[i][1];
            parts[i].z = pivots[i][2];
        }
        body.setRotation(0.0F, 0.0F, 0.0F);      // o modelo padrao nao zera todos os eixos, e o giro iria somando a cada quadro
        float walk = Mth.clamp(limbSwingAmount, 0.0F, 1.0F);
        float step = limbSwing * 0.6662F;
        animarEnfeites(ageInTicks, walk, step);

        // andar: cada povo tem o seu peso
        rightArm.xRot *= andar.bracos;
        leftArm.xRot *= andar.bracos;
        rightArm.zRot += andar.abertura;
        leftArm.zRot -= andar.abertura;
        float respiro = Mth.sin(ageInTicks * andar.folego);
        float tx = andar.curva * walk + respiro * 0.015F;
        float ty = Mth.cos(step) * andar.quadril * walk;
        float tz = Mth.cos(step) * andar.gingado * walk;
        rightArm.zRot += respiro * 0.02F;
        leftArm.zRot -= respiro * 0.02F;

        if (mov != null) {
            float[] pose = combate(entity, mov, ageInTicks);
            if (pose != null) {
                float k = peso;
                tx += pose[Poses.TRONCO] * k;
                ty += pose[Poses.TRONCO + 1] * k;
                tz += pose[Poses.TRONCO + 2] * k;
                girar(rightArm, pose, Poses.DIREITO, k);
                girar(leftArm, pose, Poses.ESQUERDO, k);
                head.xRot += pose[Poses.CABECA] * k;
                float parado = riding || entity instanceof Lich ? 0.0F : 1.0F - walk * 0.8F;      // montado, as pernas ficam na sela
                rightLeg.xRot += pose[Poses.PERNA_D] * k * parado;
                leftLeg.xRot += pose[Poses.PERNA_E] * k * parado;
                rightArm.z -= pose[Poses.AVANCO] * k;
            }
        }
        inclinarTronco(tx, ty, tz);
        float pulo = Math.abs(Mth.sin(step)) * andar.pulo * walk;
        if (pulo > 0.0F) for (ModelPart p : parts) p.y -= pulo;
        hat.copyFrom(head);
    }

    /** Pernas abertas em volta da sela larga do felino, com os pes para baixo. */
    private void montar() {
        rightLeg.setRotation(-1.0F, 0.50F, 0.42F);
        leftLeg.setRotation(-1.0F, -0.50F, -0.42F);
    }

    private final boolean conde;

    /** Quanto da pose de combate vale agora (0 a 1). Preenchido por {@link #combate}. */
    private float peso;

    @Nullable
    private float[] combate(T entity, Movimento mov, float idade) {
        Golpe golpe = entity instanceof RaceWarrior w && w.warrior() != null ? Golpe.de(w.warrior())
                : entity instanceof BossDaArena b ? b.golpe() : Golpe.MAOS;
        peso = mov.guarda(entity.isAggressive(), idade);
        float[] guarda = golpe.aDistancia() ? mira(golpe, mov, idade) : Poses.guarda(golpe);
        float fase = entity instanceof Mirana ? -1.0F : mov.faseEspecial(idade, Golpe.DURACAO_ESPECIAL);      // quem salta e o felino
        float[] pose = guarda;
        if (fase >= 0.0F) {
            pose = Poses.especial(golpe, mov.tipoEspecial(), guarda, fase);
        } else if (!golpe.aDistancia()) {
            fase = mov.fase(idade, golpe.duracao);
            if (fase >= 0.0F) pose = Poses.golpe(golpe, mov.golpes(), fase);
        }
        // um golpe dado fora da guarda entra e sai sem tranco
        if (fase >= 0.0F) peso = Math.max(peso, Mth.clamp(Math.min(fase, 1.0F - fase) * 6.0F, 0.0F, 1.0F));
        return peso > 0.0F ? pose : null;
    }

    /** Arco, besta e zarabatana: os bracos seguem o olhar, a mao esquerda puxa e o tiro da um tranco. */
    private float[] mira(Golpe golpe, Movimento mov, float idade) {
        float puxada = mov.puxada(idade);
        float tiro = mov.fase(idade, golpe.duracao);
        float tranco = tiro < 0.0F ? 0.0F : (1.0F - tiro) * (1.0F - tiro);
        float cima = -1.5708F + head.xRot, lado = head.yRot;
        float[] r = new float[Poses.TAMANHO];
        r[Poses.TRONCO] = -0.05F - tranco * (golpe == Golpe.BESTA ? 0.22F : 0.08F);
        r[Poses.PERNA_D] = 0.18F;
        r[Poses.PERNA_E] = -0.18F;
        switch (golpe) {
            case ARCO -> {
                r[3] = cima;
                r[4] = lado - 0.10F;
                r[6] = cima + puxada * 0.10F;
                r[7] = lado + 0.75F - puxada * 0.40F;
                r[8] = -puxada * 0.30F;
            }
            case BESTA -> {
                r[3] = cima + 0.10F - tranco * 0.45F;
                r[4] = lado - 0.30F;
                r[6] = cima - tranco * 0.40F;
                r[7] = lado + 0.60F;
            }
            default -> {      // zarabatana na boca
                r[3] = cima - 0.25F;
                r[4] = lado - 0.45F;
                r[6] = cima - 0.30F;
                r[7] = lado + 0.50F;
                r[Poses.CABECA] = -puxada * 0.12F + tranco * 0.35F;
            }
        }
        return r;
    }

    private static void girar(ModelPart p, float[] pose, int i, float k) {
        p.xRot += (pose[i] - p.xRot) * k;
        p.yRot += (pose[i + 1] - p.yRot) * k;
        p.zRot += (pose[i + 2] - p.zRot) * k;
    }

    /** Gira corpo, cabeca e bracos juntos em volta do quadril. A cabeca muda de lugar, mas continua olhando para o alvo. */
    private void inclinarTronco(float x, float y, float z) {
        Matrix3f giro = new Matrix3f().rotationZYX(z, y, x);
        float quadril = rightLeg.y;
        for (ModelPart p : new ModelPart[]{body, head, rightArm, leftArm}) {
            Vector3f v = giro.transform(new Vector3f(p.x, p.y - quadril, p.z));
            p.x = v.x;
            p.y = v.y + quadril;
            p.z = v.z;
            if (p == head) continue;
            Matrix3f m = new Matrix3f(giro).mul(new Matrix3f().rotationZYX(p.zRot, p.yRot, p.xRot));
            p.yRot = (float) Math.asin(Mth.clamp(-m.m02, -1.0F, 1.0F));
            p.xRot = (float) Math.atan2(m.m12, m.m22);
            p.zRot = (float) Math.atan2(m.m01, m.m00);
        }
    }

    private void animarEnfeites(float ageInTicks, float walk, float step) {
        for (Anim a : anims) {
            switch (a.kind) {
                case "tail" -> {
                    a.part.yRot = a.y + Mth.sin(ageInTicks * 0.08F) * 0.12F + Mth.sin(step) * walk * 0.45F;
                    a.part.xRot = a.x + Mth.sin(ageInTicks * 0.05F) * 0.04F;
                }
                case "ear" -> a.part.zRot = a.z + a.side * (Mth.sin(ageInTicks * 0.09F) * 0.05F
                        + Math.abs(Mth.sin(step)) * walk * 0.22F);
                case "cape" -> a.part.xRot = a.x + walk * 0.35F + Mth.sin(ageInTicks * 0.07F) * 0.03F;
                default -> { }
            }
        }
    }

    /**
     * Jeito de andar de cada povo.
     * bracos: quanto balancam; abertura: bracos afastados do corpo; curva: inclinado para a frente ao andar;
     * quadril e gingado: giro e balanco do tronco; pulo: altura do passo; folego: ritmo da respiracao.
     */
    private enum Andar {
        GOBLIN(1.15F, 0.08F, 0.22F, 0.10F, 0.05F, 0.9F, 0.11F),
        KOBOLD(0.70F, 0.05F, 0.18F, 0.06F, 0.03F, 0.5F, 0.14F),
        LIZARDFOLK(0.80F, 0.10F, 0.12F, 0.20F, 0.04F, 0.0F, 0.06F),
        ANAO(0.85F, 0.16F, 0.05F, 0.12F, 0.13F, 0.3F, 0.07F),
        ELFO(0.60F, 0.03F, 0.03F, 0.05F, 0.02F, 0.0F, 0.06F),
        ORC(0.85F, 0.14F, 0.12F, 0.18F, 0.10F, 0.2F, 0.05F),
        MORTO(0.35F, 0.07F, 0.20F, 0.08F, 0.16F, 0.1F, 0.025F),
        EXILADO(0.60F, 0.10F, 0.04F, 0.10F, 0.05F, 0.1F, 0.045F),
        TROLL(0.75F, 0.18F, 0.16F, 0.16F, 0.12F, 0.4F, 0.05F),
        RASGA_MONTE(0.70F, 0.10F, 0.24F, 0.14F, 0.16F, 0.3F, 0.045F),
        RAIZ_NEGRA(0.40F, 0.12F, 0.06F, 0.05F, 0.10F, 0.0F, 0.03F),
        CONDE(0.40F, 0.09F, 0.08F, 0.06F, 0.06F, 0.0F, 0.03F),
        MIRANA(0.20F, 0.05F, 0.10F, 0.03F, 0.02F, 0.6F, 0.06F),
        LONE_DRUID(0.55F, 0.14F, 0.10F, 0.10F, 0.10F, 0.1F, 0.04F),
        LICH(0.10F, 0.16F, 0.12F, 0.02F, 0.02F, 0.0F, 0.04F),
        INVOCADOR(0.20F, 0.12F, 0.12F, 0.03F, 0.02F, 0.0F, 0.05F),
        BONECO(0.0F, 1.25F, 0.0F, 0.0F, 0.0F, 0.0F, 0.09F),
        GUARDIAO(0.65F, 0.16F, 0.14F, 0.14F, 0.14F, 0.5F, 0.035F),
        CURUPIRA(1.10F, 0.10F, 0.20F, 0.12F, 0.08F, 1.0F, 0.10F),
        AXE(0.80F, 0.18F, 0.10F, 0.18F, 0.10F, 0.2F, 0.05F),
        PUDGE(0.55F, 0.20F, 0.06F, 0.12F, 0.16F, 0.3F, 0.045F),
        COLECIONADOR(0.30F, 0.10F, 0.10F, 0.05F, 0.03F, 0.0F, 0.05F),
        ENT(0.45F, 0.14F, 0.04F, 0.05F, 0.09F, 0.0F, 0.035F);

        final float bracos, abertura, curva, quadril, gingado, pulo, folego;

        Andar(float bracos, float abertura, float curva, float quadril, float gingado, float pulo, float folego) {
            this.bracos = bracos;
            this.abertura = abertura;
            this.curva = curva;
            this.quadril = quadril;
            this.gingado = gingado;
            this.pulo = pulo;
            this.folego = folego;
        }

        static Andar de(String id) {
            for (Andar a : values()) if (id.startsWith(a.name().toLowerCase(Locale.ROOT))) return a;
            throw new IllegalArgumentException("Povo sem jeito de andar: " + id);
        }
    }
}
