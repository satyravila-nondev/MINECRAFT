package com.povosdomundo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.entity.anim.Golpeador;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.client.event.EntityRenderersEvent;

/**
 * Renderiza moradores e guerreiros das racas com escala propria.
 * A variacao (roupa/acessorio) e escolhida pelo UUID, entao cada mob mantem a sua.
 */
public class RaceRenderer<T extends Mob> extends MobRenderer<T, RaceModel<T>> {

    private final ResourceLocation[] textures;
    private final float scale;

    public RaceRenderer(EntityRendererProvider.Context context, String id, int variants, float scale) {
        super(context, new RaceModel<>(id, context.bakeLayer(GeneratedModels.layer(id)),
                GeneratedModels.variants(id), GeneratedModels.anim(id)), 0.4F * scale);
        this.textures = new ResourceLocation[variants];
        for (int v = 0; v < variants; v++) {
            textures[v] = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/" + id + "_" + v + ".png");
        }
        this.scale = scale;
        var olhos = com.povosdomundo.alfa.cliente.OlhosAlfa.de(this, context, id);
        if (olhos != null) this.addLayer(olhos);
        var luz = com.povosdomundo.alfa.cliente.OlhosAlfa.sempre(this, context, id);
        if (luz != null) this.addLayer(luz);
        if (java.util.Arrays.stream(com.povosdomundo.entity.WarriorType.values()).anyMatch(t -> t.id.equals(id))) this.addLayer(new com.povosdomundo.rival.cliente.MarcasLayer<>(this));
        this.addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    private int variantOf(T entity) {
        return Math.floorMod(entity.getUUID().hashCode(), textures.length);
    }

    @Override
    public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        this.model.setVariant(variantOf(entity));
        super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return textures[variantOf(entity)];
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        float alfa = com.povosdomundo.alfa.Alfas.tamanho(entity), k = scale * alfa;
        this.shadowRadius = 0.4F * k;
        poseStack.scale(k, k, k);
    }

    /** No golpe de giro, o corpo inteiro roda. */
    @Override
    protected void setupRotations(T entity, PoseStack poseStack, float idade, float giro, float parcial) {
        super.setupRotations(entity, poseStack, idade, giro, parcial);
        if (entity instanceof Golpeador g) {
            float volta = g.movimento().volta(idade);
            if (volta != 0.0F) poseStack.mulPose(Axis.YP.rotationDegrees(volta));
        }
    }

    public static void registerAll(EntityRenderersEvent.RegisterRenderers event) {
        // moradores (3 variacoes) - escalas iguais as fichas em tools/arte/mobs.py
        event.registerEntityRenderer(ModEntities.GOBLIN.get(), ctx -> new RaceRenderer<>(ctx, "goblin", 3, 0.78F));
        event.registerEntityRenderer(ModEntities.KOBOLD.get(), ctx -> new RaceRenderer<>(ctx, "kobold", 3, 0.8F));
        event.registerEntityRenderer(ModEntities.LIZARDFOLK.get(), ctx -> new RaceRenderer<>(ctx, "lizardfolk", 3, 0.95F));
        event.registerEntityRenderer(ModEntities.ANAO.get(), ctx -> new RaceRenderer<>(ctx, "anao", 3, 0.88F));
        event.registerEntityRenderer(ModEntities.ELFO.get(), ctx -> new RaceRenderer<>(ctx, "elfo", 3, 0.95F));
        event.registerEntityRenderer(ModEntities.ORC.get(), ctx -> new RaceRenderer<>(ctx, "orc", 3, 1.02F));
        event.registerEntityRenderer(ModEntities.MORTO.get(), ctx -> new RaceRenderer<>(ctx, "morto", 3, 1.0F));
        event.registerEntityRenderer(ModEntities.EXILADO.get(), ctx -> new RaceRenderer<>(ctx, "exilado", 3, 1.08F));
        // guerreiros (2 variacoes de cor)
        for (WarriorType w : WarriorType.values()) {
            event.registerEntityRenderer(ModEntities.WARRIORS.get(w).get(),
                    ctx -> new RaceRenderer<>(ctx, w.id, 2, w.scale));
        }
        // campeoes: visual da classe base, maiores
        for (com.povosdomundo.entity.ChampionType c : com.povosdomundo.entity.ChampionType.values()) {
            event.registerEntityRenderer(ModEntities.CHAMPIONS.get(c).get(),
                    ctx -> new RaceRenderer<>(ctx, c.base.id, 2, c.base.scale * com.povosdomundo.entity.ChampionType.SCALE));
        }
        // monstros selvagens (escalas iguais as fichas em tools/arte/criaturas.py)
        event.registerEntityRenderer(ModEntities.JAVALI.get(), ctx -> new CreatureRenderer<>(ctx, "javali", 2, 1.0F, 0.7F));
        event.registerEntityRenderer(ModEntities.ARANHA_CRISTAL.get(), ctx -> new CreatureRenderer<>(ctx, "aranha_cristal", 2, 1.0F, 0.8F));
        event.registerEntityRenderer(ModEntities.CROCODILO.get(), ctx -> new CreatureRenderer<>(ctx, "crocodilo", 2, 1.1F, 0.8F));
        event.registerEntityRenderer(ModEntities.JAVALI_GUERRA.get(), ctx -> new CreatureRenderer<>(ctx, "javali_guerra", 3, 1.25F, 0.9F));
        event.registerEntityRenderer(ModEntities.LOBO_GIGANTE.get(), ctx -> new CreatureRenderer<>(ctx, "lobo_gigante", 4, 1.25F, 0.8F));
        event.registerEntityRenderer(ModEntities.CERVO_REAL.get(), ctx -> new CreatureRenderer<>(ctx, "cervo_real", 3, 1.3F, 0.7F));
        event.registerEntityRenderer(ModEntities.CORCEL_OSSUDO.get(), ctx -> new CreatureRenderer<>(ctx, "corcel_ossudo", 3, 1.25F, 0.7F));
        event.registerEntityRenderer(ModEntities.CROCODILO_GIGANTE.get(), ctx -> new CreatureRenderer<>(ctx, "crocodilo_gigante", 4, 1.8F, 1.1F));
        event.registerEntityRenderer(ModEntities.DRAGONETE.get(), ctx -> new CreatureRenderer<>(ctx, "dragonete", 4, 1.35F, 0.8F));
        event.registerEntityRenderer(ModEntities.TROLL.get(), ctx -> new RaceRenderer<>(ctx, "troll", 2, 1.55F));
        // bosses
        event.registerEntityRenderer(ModEntities.RASGA_MONTE.get(), ctx -> new RaceRenderer<>(ctx, "rasga_monte", 1, 1.0F));
        event.registerEntityRenderer(ModEntities.QUEBRA_CERCA.get(), ctx -> new CreatureRenderer<>(ctx, "quebra_cerca", 1, 0.5F, 0.7F));
        event.registerEntityRenderer(ModEntities.MORDIDA.get(), ctx -> new CreatureRenderer<>(ctx, "mordida", 1, 0.55F, 0.8F));
        event.registerEntityRenderer(ModEntities.VIUVA.get(), ctx -> new CreatureRenderer<>(ctx, "viuva", 1, 0.62F, 0.8F));
        event.registerEntityRenderer(ModEntities.RAIZ_NEGRA.get(), ctx -> new RaceRenderer<>(ctx, "raiz_negra", 1, 0.72F));
        event.registerEntityRenderer(ModEntities.CONDE.get(), ctx -> new RaceRenderer<>(ctx, "conde", 1, 0.72F));
        event.registerEntityRenderer(ModEntities.PUDGE.get(), ctx -> new RaceRenderer<>(ctx, "pudge", 1, 1.75F));
        event.registerEntityRenderer(ModEntities.GUARDIAO_CAVERNA.get(), ctx -> new RaceRenderer<>(ctx, "guardiao_caverna", 1, 1.25F));
        event.registerEntityRenderer(ModEntities.AXE.get(), ctx -> new RaceRenderer<>(ctx, "axe", 1, 1.6F));
        event.registerEntityRenderer(ModEntities.MIRANA.get(), MiranaRenderer::new);
        event.registerEntityRenderer(ModEntities.LONE_DRUID.get(), LoneDruidRenderer::new);
        event.registerEntityRenderer(ModEntities.URSO_ESPIRITUAL.get(), ctx -> new CreatureRenderer<>(ctx, "urso_espiritual", 1, 1.45F, 1.1F));
        event.registerEntityRenderer(ModEntities.LICH.get(), LichRenderer::new);
        event.registerEntityRenderer(ModEntities.INVOCADOR.get(), InvocadorRenderer::new);
        event.registerEntityRenderer(ModEntities.MAGIA.get(), MagiaRenderer::new);
        event.registerEntityRenderer(ModEntities.ESPIRITO_FORJA.get(), EspiritoForjaRenderer::new);
        event.registerEntityRenderer(net.minecraft.world.entity.EntityType.ENDER_DRAGON, JakiroRenderer::new);
        event.registerEntityRenderer(net.minecraft.world.entity.EntityType.DRAGON_FIREBALL, JakiroCliente.BolaRenderer::new);
        event.registerEntityRenderer(ModEntities.ESFERA_GELO.get(), EsferaGeloRenderer::new);
        event.registerEntityRenderer(ModEntities.BONECO_SUCATA.get(), ctx -> new RaceRenderer<>(ctx, "boneco_sucata", 1, 1.0F));
        event.registerEntityRenderer(ModEntities.COLECIONADOR.get(), ctx -> new RaceRenderer<>(ctx, "colecionador", 1, 1.05F));
        event.registerEntityRenderer(ModEntities.CASCO_ILHA.get(), com.povosdomundo.mata.cliente.CascoIlhaRenderer::new);
        event.registerEntityRenderer(ModEntities.DEVORADOR.get(), ctx -> new CreatureRenderer<>(ctx, "devorador", 3, 1.0F, 0.7F));
        event.registerEntityRenderer(ModEntities.AUROQUE.get(), ctx -> new CreatureRenderer<>(ctx, "auroque", 2, 1.2F, 1.1F));
        event.registerEntityRenderer(ModEntities.LEBRE_GALHADA.get(), ctx -> new CreatureRenderer<>(ctx, "lebre_galhada", 2, 0.9F, 0.35F));
        event.registerEntityRenderer(ModEntities.CAPIVARA.get(), ctx -> new CreatureRenderer<>(ctx, "capivara", 2, 1.0F, 0.6F));
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) event.<net.minecraft.world.entity.Mob>registerEntityRenderer(e.tipo.get(), ctx -> new CreatureRenderer<>(ctx, e.id, e.variantes, e.escala, e.sombra));
        event.registerEntityRenderer(ModEntities.CURUPIRA.get(), ctx -> new RaceRenderer<>(ctx, "curupira", 1, 0.95F));
        event.registerEntityRenderer(ModEntities.BOITATA.get(), com.povosdomundo.mata.cliente.BoitataRenderer::new);
        event.registerEntityRenderer(ModEntities.BOLEADEIRA.get(), com.povosdomundo.ferramentas.cliente.BoleadeiraRenderer::new);
        event.registerEntityRenderer(ModEntities.CORDA.get(), com.povosdomundo.ferramentas.cliente.CordaRenderer::new);
        event.registerEntityRenderer(ModEntities.GANCHO.get(), GanchoRenderer::new);
        event.registerEntityRenderer(ModEntities.FLECHA_LUNAR.get(), FlechaLunarRenderer::new);
        event.registerEntityRenderer(ModEntities.ENT.get(), ctx -> new RaceRenderer<>(ctx, "ent", 2, 1.45F));
    }
}
