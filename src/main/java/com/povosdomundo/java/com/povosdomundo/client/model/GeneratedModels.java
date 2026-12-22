package com.povosdomundo.client.model;

// ARQUIVO GERADO por tools/arte/gerar_arte.py - nao edite a mao, altere as fichas em entidades.py

import com.povosdomundo.PovosDoMundo;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;

public final class GeneratedModels {

    public static final ModelLayerLocation GOBLIN = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "goblin"), "main");
    public static final ModelLayerLocation KOBOLD = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "kobold"), "main");
    public static final ModelLayerLocation LIZARDFOLK = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "lizardfolk"), "main");
    public static final ModelLayerLocation ANAO = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "anao"), "main");
    public static final ModelLayerLocation ELFO = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "elfo"), "main");
    public static final ModelLayerLocation CAPACETE_ELFO = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "capacete_elfo"), "main");
    public static final ModelLayerLocation PEITORAL_ANAO = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "peitoral_anao"), "main");
    public static final ModelLayerLocation CALCAS_LIZARDFOLK = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "calcas_lizardfolk"), "main");
    public static final ModelLayerLocation BOTAS_KOBOLD = new ModelLayerLocation(new ResourceLocation(PovosDoMundo.MOD_ID, "botas_kobold"), "main");

    public static ModelLayerLocation armorLayer(String piece) {
        return switch (piece) {
            case "capacete_elfo" -> CAPACETE_ELFO;
            case "peitoral_anao" -> PEITORAL_ANAO;
            case "calcas_lizardfolk" -> CALCAS_LIZARDFOLK;
            case "botas_kobold" -> BOTAS_KOBOLD;
            default -> throw new IllegalArgumentException("Peca sem modelo: " + piece);
        };
    }

    public static void registerAll(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(GOBLIN, GeneratedModels::goblin);
        event.registerLayerDefinition(KOBOLD, GeneratedModels::kobold);
        event.registerLayerDefinition(LIZARDFOLK, GeneratedModels::lizardfolk);
        event.registerLayerDefinition(ANAO, GeneratedModels::anao);
        event.registerLayerDefinition(ELFO, GeneratedModels::elfo);
        event.registerLayerDefinition(CAPACETE_ELFO, GeneratedModels::capaceteElfo);
        event.registerLayerDefinition(PEITORAL_ANAO, GeneratedModels::peitoralAnao);
        event.registerLayerDefinition(CALCAS_LIZARDFOLK, GeneratedModels::calcasLizardfolk);
        event.registerLayerDefinition(BOTAS_KOBOLD, GeneratedModels::botasKobold);
    }

    public static final String[][] GOBLIN_VARIANTS = {{"head", "v0_gorro", "0"}, {"head", "v0_gorro_ponta", "0"}, {"head", "v0_gorro_aba", "0"}, {"head", "v1_capuz", "1"}, {"head", "v1_capuz_ponta", "1"}, {"head", "v2_elmo", "2"}, {"head", "v2_espinho", "2"}, {"head", "v2_nasal", "2"}, {"right_arm", "v2_ombreira", "2"}};
    public static final String[][] KOBOLD_VARIANTS = {{"head", "v0_capacete", "0"}, {"head", "v0_aba", "0"}, {"head", "v0_vela", "0"}, {"head", "v0_chama", "0"}, {"body", "v0_cinto_ferramentas", "0"}, {"head", "v1_oculos_tira", "1"}, {"head", "v1_lente_dir", "1"}, {"head", "v1_lente_esq", "1"}, {"body", "v1_avental", "1"}, {"body", "v2_mochila", "2"}, {"body", "v2_cristal_1", "2"}, {"body", "v2_cristal_2", "2"}, {"body", "v2_cristal_3", "2"}, {"head", "v2_bandana", "2"}};
    public static final String[][] LIZARDFOLK_VARIANTS = {{"head", "v0_pena_1", "0"}, {"head", "v0_pena_2", "0"}, {"head", "v0_pena_3", "0"}, {"body", "v0_colar", "0"}, {"body", "v0_pingente", "0"}, {"right_arm", "v1_ombreira_osso", "1"}, {"left_arm", "v1_ombreira_osso", "1"}, {"body", "v1_cinto_guerra", "1"}, {"head", "v1_cicatriz", "1"}, {"head", "v2_chapeu", "2"}, {"head", "v2_chapeu_topo", "2"}, {"body", "v2_rede", "2"}};
    public static final String[][] ANAO_VARIANTS = {{"head", "v0_elmo", "0"}, {"head", "v0_elmo_crista", "0"}, {"head", "v0_chifre_dir", "0"}, {"head", "v0_chifre_dir_ponta", "0"}, {"head", "v0_chifre_esq", "0"}, {"head", "v0_chifre_esq_ponta", "0"}, {"head", "v1_gorro_mineiro", "1"}, {"head", "v1_lanterna", "1"}, {"body", "v1_bolsa_pedras", "1"}, {"head", "v2_tranca_dir", "2"}, {"head", "v2_tranca_esq", "2"}, {"head", "v2_anel_dir", "2"}, {"head", "v2_anel_esq", "2"}, {"body", "v2_ombreira_couro", "2"}};
    public static final String[][] ELFO_VARIANTS = {{"head", "v0_capuz", "0"}, {"body", "v0_aljava", "0"}, {"body", "v0_flechas", "0"}, {"body", "v1_manto", "1"}, {"head", "v1_tiara", "1"}, {"head", "v1_gema_tiara", "1"}, {"body", "v2_capa_folhas", "2"}, {"head", "v2_coroa_flores", "2"}};

    public static LayerDefinition goblin() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 9.5F, -1.5F));
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 9.5F, -1.5F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 9.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-3.75F, 10.0F, -0.5F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(3.75F, 10.0F, -0.5F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.75F, 17.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.75F, 17.0F, 0.0F));
        body.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(42, 19).addBox(-3.5F, 0.0F, -2.5F, 7.0F, 6.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
        body.addOrReplaceChild("barriga", CubeListBuilder.create().texOffs(46, 39).addBox(-3.0F, 2.0F, -3.25F, 6.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.22F, 0.0F, 0.0F));
        body.addOrReplaceChild("quadril", CubeListBuilder.create().texOffs(20, 32).addBox(-3.0F, 6.0F, -2.0F, 6.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cinto", CubeListBuilder.create().texOffs(40, 32).addBox(-3.5F, 5.5F, -2.5F, 7.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("bolsa", CubeListBuilder.create().texOffs(108, 39).addBox(2.5F, 6.0F, -3.0F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cranio", CubeListBuilder.create().texOffs(42, 0).addBox(-5.0F, -7.0F, -4.5F, 10.0F, 7.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("topo", CubeListBuilder.create().texOffs(82, 19).addBox(-4.0F, -8.0F, -3.5F, 8.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("nariz", CubeListBuilder.create().texOffs(60, 39).addBox(-1.0F, -4.5F, -6.5F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("ponta_nariz", CubeListBuilder.create().texOffs(114, 39).addBox(-0.5F, -3.0F, -7.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("presa_dir", CubeListBuilder.create().texOffs(118, 39).addBox(-2.5F, -1.5F, -5.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("presa_esq", CubeListBuilder.create().texOffs(122, 39).addBox(1.5F, -1.5F, -5.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(66, 19).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("manga", CubeListBuilder.create().texOffs(64, 32).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(76, 32).addBox(-1.5F, 6.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(110, 19).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(88, 32).addBox(-1.5F, 5.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("orelha_dir", CubeListBuilder.create().texOffs(68, 39).addBox(-8.0F, -1.5F, -0.5F, 8.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(-5.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.28F));
        head.addOrReplaceChild("orelha_dir_ponta", CubeListBuilder.create().texOffs(30, 45).addBox(-11.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-5.0F, -4.5F, 0.0F, 0.0F, 0.0F, 0.28F));
        head.addOrReplaceChild("orelha_esq", CubeListBuilder.create().texOffs(86, 39).mirror().addBox(0.0F, -1.5F, -0.5F, 8.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(5.0F, -4.5F, 0.0F, 0.0F, -0.0F, -0.28F));
        head.addOrReplaceChild("orelha_esq_ponta", CubeListBuilder.create().texOffs(38, 45).mirror().addBox(8.0F, -0.5F, -0.5F, 3.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(5.0F, -4.5F, 0.0F, 0.0F, -0.0F, -0.28F));
        leftArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(74, 19).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("manga", CubeListBuilder.create().texOffs(102, 32).mirror().addBox(-1.5F, -1.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(114, 32).mirror().addBox(-1.5F, 6.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(118, 19).mirror().addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(0, 39).mirror().addBox(-1.5F, 5.0F, -3.0F, 3.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        head.addOrReplaceChild("v0_gorro", CubeListBuilder.create().texOffs(0, 19).addBox(-5.5F, -9.0F, -5.0F, 11.0F, 3.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_gorro_ponta", CubeListBuilder.create().texOffs(0, 32).addBox(-2.0F, -11.0F, -1.0F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3F));
        head.addOrReplaceChild("v0_gorro_aba", CubeListBuilder.create().texOffs(0, 45).addBox(-5.5F, -6.5F, -6.0F, 11.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_capuz", CubeListBuilder.create().texOffs(0, 0).addBox(-5.5F, -8.5F, -5.0F, 11.0F, 9.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_capuz_ponta", CubeListBuilder.create().texOffs(14, 39).addBox(-2.0F, -10.5F, 1.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_elmo", CubeListBuilder.create().texOffs(78, 0).addBox(-5.5F, -9.0F, -5.0F, 11.0F, 4.0F, 10.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_espinho", CubeListBuilder.create().texOffs(104, 39).addBox(-0.5F, -12.0F, -0.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_nasal", CubeListBuilder.create().texOffs(26, 45).addBox(-0.5F, -5.0F, -5.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("v2_ombreira", CubeListBuilder.create().texOffs(30, 39).addBox(-2.0F, -2.5F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition kobold() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 10.5F, -1.0F));
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 10.5F, -1.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 10.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-3.5F, 11.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(3.5F, 11.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.5F, 17.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.5F, 17.0F, 0.0F));
        body.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(28, 0).addBox(-3.0F, 0.0F, -2.0F, 6.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("peito", CubeListBuilder.create().texOffs(108, 13).addBox(-2.0F, 1.0F, -2.5F, 4.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda", CubeListBuilder.create().texOffs(62, 13).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 1.5F, -0.7F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda_meio", CubeListBuilder.create().texOffs(0, 22).addBox(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 1.5F, -0.7F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda_ponta", CubeListBuilder.create().texOffs(68, 28).addBox(-0.5F, -0.5F, 8.0F, 1.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 6.0F, 1.5F, -0.7F, 0.0F, 0.0F));
        head.addOrReplaceChild("cranio", CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("focinho", CubeListBuilder.create().texOffs(76, 13).addBox(-2.5F, -4.0F, -7.5F, 5.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(100, 22).addBox(-2.0F, -1.0F, -7.0F, 4.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(32, 13).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("garra", CubeListBuilder.create().texOffs(116, 22).addBox(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("coxa", CubeListBuilder.create().texOffs(12, 22).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("canela", CubeListBuilder.create().texOffs(0, 28).addBox(-1.0F, 3.0F, 0.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(8, 28).addBox(-1.5F, 6.0F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("chifre_dir", CubeListBuilder.create().texOffs(24, 22).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-2.5F, -5.5F, 0.5F, 0.45F, 0.0F, 0.0F));
        head.addOrReplaceChild("chifre_esq", CubeListBuilder.create().texOffs(36, 22).mirror().addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(2.5F, -5.5F, 0.5F, 0.45F, -0.0F, -0.0F));
        head.addOrReplaceChild("barbatana_dir", CubeListBuilder.create().texOffs(48, 22).addBox(-1.0F, -1.5F, 0.0F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-3.5F, -3.5F, -0.5F, 0.0F, 0.35F, 0.0F));
        head.addOrReplaceChild("barbatana_esq", CubeListBuilder.create().texOffs(56, 22).mirror().addBox(0.0F, -1.5F, 0.0F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(3.5F, -3.5F, -0.5F, 0.0F, -0.35F, -0.0F));
        leftArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(40, 13).mirror().addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("garra", CubeListBuilder.create().texOffs(22, 28).mirror().addBox(-1.5F, 5.0F, -1.5F, 3.0F, 2.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("coxa", CubeListBuilder.create().texOffs(64, 22).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("canela", CubeListBuilder.create().texOffs(34, 28).mirror().addBox(-1.0F, 3.0F, 0.0F, 2.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(42, 28).mirror().addBox(-1.5F, 6.0F, -2.5F, 3.0F, 1.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        head.addOrReplaceChild("v0_capacete", CubeListBuilder.create().texOffs(48, 0).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_aba", CubeListBuilder.create().texOffs(74, 28).addBox(-4.5F, -5.5F, -5.0F, 9.0F, 1.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_vela", CubeListBuilder.create().texOffs(60, 28).addBox(-0.5F, -10.0F, -2.0F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_chama", CubeListBuilder.create().texOffs(112, 28).addBox(-0.5F, -11.0F, -2.0F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v0_cinto_ferramentas", CubeListBuilder.create().texOffs(76, 22).addBox(-3.5F, 5.0F, -2.5F, 7.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_oculos_tira", CubeListBuilder.create().texOffs(0, 13).addBox(-4.0F, -5.0F, -4.0F, 8.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_lente_dir", CubeListBuilder.create().texOffs(96, 28).addBox(-3.0F, -5.5F, -4.5F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_lente_esq", CubeListBuilder.create().texOffs(102, 28).addBox(1.0F, -5.5F, -4.5F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v1_avental", CubeListBuilder.create().texOffs(48, 13).addBox(-3.0F, 0.5F, -2.75F, 6.0F, 7.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_mochila", CubeListBuilder.create().texOffs(94, 13).addBox(-2.5F, 0.5F, 2.0F, 5.0F, 5.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_cristal_1", CubeListBuilder.create().texOffs(64, 28).addBox(-1.5F, -2.0F, 2.5F, 1.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_cristal_2", CubeListBuilder.create().texOffs(56, 28).addBox(0.5F, -3.0F, 2.5F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_cristal_3", CubeListBuilder.create().texOffs(108, 28).addBox(1.5F, -1.0F, 3.0F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_bandana", CubeListBuilder.create().texOffs(80, 0).addBox(-4.0F, -6.5F, -4.0F, 8.0F, 2.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition lizardfolk() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -1.0F));
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.5F, -1.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-6.5F, 2.0F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(6.5F, 2.0F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.25F, 12.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.25F, 12.0F, 0.0F));
        body.addOrReplaceChild("peito", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, 0.0F, -3.0F, 9.0F, 7.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(18, 13).addBox(-3.5F, 7.0F, -2.5F, 7.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("tanga", CubeListBuilder.create().texOffs(36, 40).addBox(-3.5F, 10.0F, -3.25F, 7.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda", CubeListBuilder.create().texOffs(102, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, -0.35F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda_meio", CubeListBuilder.create().texOffs(74, 13).addBox(-1.5F, -1.5F, 7.0F, 3.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, -0.35F, 0.0F, 0.0F));
        body.addOrReplaceChild("cauda_ponta", CubeListBuilder.create().texOffs(116, 33).addBox(-1.0F, -1.0F, 13.0F, 2.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 10.0F, 2.0F, -0.35F, 0.0F, 0.0F));
        head.addOrReplaceChild("cranio", CubeListBuilder.create().texOffs(30, 0).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("focinho", CubeListBuilder.create().texOffs(92, 13).addBox(-2.5F, -4.5F, -9.5F, 5.0F, 3.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(84, 24).addBox(-2.0F, -1.5F, -9.0F, 4.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("crista", CubeListBuilder.create().texOffs(0, 13).addBox(-0.5F, -9.0F, -3.0F, 1.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("ombro", CubeListBuilder.create().texOffs(0, 24).addBox(-2.0F, -1.5F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("antebraco", CubeListBuilder.create().texOffs(16, 24).addBox(-1.5F, 3.5F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(0, 40).addBox(-2.0F, 9.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("coxa", CubeListBuilder.create().texOffs(42, 13).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("canela", CubeListBuilder.create().texOffs(104, 24).addBox(-1.5F, 6.0F, -0.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(0, 33).addBox(-2.0F, 10.0F, -3.5F, 4.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("aleta_dir", CubeListBuilder.create().texOffs(18, 33).addBox(-1.0F, -2.0F, 0.0F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-3.5F, -5.0F, 0.5F, 0.0F, 0.4F, 0.0F));
        head.addOrReplaceChild("aleta_esq", CubeListBuilder.create().texOffs(26, 33).mirror().addBox(0.0F, -2.0F, 0.0F, 1.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(3.5F, -5.0F, 0.5F, 0.0F, -0.4F, -0.0F));
        leftArm.addOrReplaceChild("ombro", CubeListBuilder.create().texOffs(28, 24).mirror().addBox(-2.0F, -1.5F, -2.0F, 4.0F, 5.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("antebraco", CubeListBuilder.create().texOffs(44, 24).mirror().addBox(-1.5F, 3.5F, -1.5F, 3.0F, 6.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(16, 40).mirror().addBox(-2.0F, 9.0F, -2.0F, 4.0F, 2.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("coxa", CubeListBuilder.create().texOffs(58, 13).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 6.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("canela", CubeListBuilder.create().texOffs(34, 33).mirror().addBox(-1.5F, 6.0F, -0.5F, 3.0F, 4.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("pe", CubeListBuilder.create().texOffs(46, 33).mirror().addBox(-2.0F, 10.0F, -3.5F, 4.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        head.addOrReplaceChild("v0_pena_1", CubeListBuilder.create().texOffs(52, 40).addBox(-2.5F, -11.0F, 0.0F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_pena_2", CubeListBuilder.create().texOffs(32, 40).addBox(-0.5F, -12.5F, 1.0F, 1.0F, 5.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_pena_3", CubeListBuilder.create().texOffs(56, 40).addBox(1.5F, -11.0F, 0.0F, 1.0F, 4.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v0_colar", CubeListBuilder.create().texOffs(66, 40).addBox(-3.5F, -0.5F, -3.25F, 7.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v0_pingente", CubeListBuilder.create().texOffs(60, 40).addBox(-1.0F, 0.5F, -3.5F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("v1_ombreira_osso", CubeListBuilder.create().texOffs(64, 33).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("v1_ombreira_osso", CubeListBuilder.create().texOffs(84, 33).mirror().addBox(-2.5F, -2.5F, -2.5F, 5.0F, 2.0F, 5.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        body.addOrReplaceChild("v1_cinto_guerra", CubeListBuilder.create().texOffs(82, 40).addBox(-4.0F, 6.5F, -3.25F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_cicatriz", CubeListBuilder.create().texOffs(100, 40).addBox(-3.75F, -4.0F, -3.75F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_chapeu", CubeListBuilder.create().texOffs(58, 0).addBox(-5.5F, -7.0F, -5.5F, 11.0F, 1.0F, 11.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_chapeu_topo", CubeListBuilder.create().texOffs(56, 24).addBox(-3.5F, -9.0F, -3.5F, 7.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_rede", CubeListBuilder.create().texOffs(104, 33).addBox(-2.5F, 2.0F, 3.0F, 5.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition anao() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, -0.5F));
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, -0.5F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 6.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-6.25F, 7.5F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(6.25F, 7.5F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-2.5F, 18.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(2.5F, 18.0F, 0.0F));
        body.addOrReplaceChild("tronco", CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, 0.0F, -3.0F, 10.0F, 12.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cinto", CubeListBuilder.create().texOffs(88, 18).addBox(-5.5F, 8.0F, -3.5F, 11.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("fivela", CubeListBuilder.create().texOffs(0, 47).addBox(-1.5F, 7.5F, -4.0F, 3.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cabeca", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("nariz", CubeListBuilder.create().texOffs(92, 39).addBox(-1.5F, -5.0F, -5.5F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("barba", CubeListBuilder.create().texOffs(0, 30).addBox(-4.5F, -3.0F, -5.0F, 9.0F, 7.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("barba_ponta", CubeListBuilder.create().texOffs(102, 39).addBox(-3.0F, 4.0F, -4.75F, 6.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("bigode", CubeListBuilder.create().texOffs(54, 47).addBox(-4.0F, -3.5F, -5.5F, 8.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(36, 18).addBox(-3.0F, -1.5F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("bracadeira", CubeListBuilder.create().texOffs(52, 39).addBox(-3.5F, 4.5F, -2.5F, 5.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("punho", CubeListBuilder.create().texOffs(58, 30).addBox(-3.0F, 5.5F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(20, 39).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("bota", CubeListBuilder.create().texOffs(74, 30).addBox(-2.5F, 3.0F, -3.0F, 5.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(52, 18).mirror().addBox(-1.0F, -1.5F, -2.0F, 4.0F, 7.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("bracadeira", CubeListBuilder.create().texOffs(72, 39).mirror().addBox(-1.5F, 4.5F, -2.5F, 5.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("punho", CubeListBuilder.create().texOffs(94, 30).mirror().addBox(-1.0F, 5.5F, -2.0F, 4.0F, 4.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(36, 39).mirror().addBox(-2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("bota", CubeListBuilder.create().texOffs(0, 39).mirror().addBox(-2.5F, 3.0F, -3.0F, 5.0F, 3.0F, 5.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        head.addOrReplaceChild("v0_elmo", CubeListBuilder.create().texOffs(64, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 4.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_elmo_crista", CubeListBuilder.create().texOffs(68, 18).addBox(-0.5F, -10.0F, -4.5F, 1.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v0_chifre_dir", CubeListBuilder.create().texOffs(8, 47).addBox(-3.0F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-4.5F, -7.5F, 0.0F, 0.0F, 0.0F, 0.5F));
        head.addOrReplaceChild("v0_chifre_dir_ponta", CubeListBuilder.create().texOffs(40, 47).addBox(-4.0F, -2.5F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-4.5F, -7.5F, 0.0F, 0.0F, 0.0F, 0.5F));
        head.addOrReplaceChild("v0_chifre_esq", CubeListBuilder.create().texOffs(18, 47).mirror().addBox(0.0F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(4.5F, -7.5F, 0.0F, 0.0F, -0.0F, -0.5F));
        head.addOrReplaceChild("v0_chifre_esq_ponta", CubeListBuilder.create().texOffs(44, 47).mirror().addBox(3.0F, -2.5F, -0.5F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(4.5F, -7.5F, 0.0F, 0.0F, -0.0F, -0.5F));
        head.addOrReplaceChild("v1_gorro_mineiro", CubeListBuilder.create().texOffs(0, 18).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 3.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_lanterna", CubeListBuilder.create().texOffs(48, 47).addBox(-1.0F, -9.0F, -5.5F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v1_bolsa_pedras", CubeListBuilder.create().texOffs(118, 39).addBox(3.0F, 6.0F, -3.5F, 3.0F, 3.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_tranca_dir", CubeListBuilder.create().texOffs(28, 47).addBox(-3.5F, 7.0F, -4.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_tranca_esq", CubeListBuilder.create().texOffs(34, 47).addBox(1.5F, 7.0F, -4.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_anel_dir", CubeListBuilder.create().texOffs(72, 47).addBox(-3.75F, 6.5F, -4.75F, 2.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_anel_esq", CubeListBuilder.create().texOffs(78, 47).addBox(1.75F, 6.5F, -4.75F, 2.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_ombreira_couro", CubeListBuilder.create().texOffs(22, 30).addBox(-5.5F, -0.5F, -3.5F, 11.0F, 2.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition elfo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition hat = root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
        PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-4.5F, 1.5F, 0.0F));
        PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(4.5F, 1.5F, 0.0F));
        PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.75F, 11.0F, 0.0F));
        PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.75F, 11.0F, 0.0F));
        body.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(36, 0).addBox(-3.5F, 0.0F, -2.0F, 7.0F, 11.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("faixa", CubeListBuilder.create().texOffs(100, 32).addBox(-4.0F, 7.5F, -2.5F, 8.0F, 1.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("gola", CubeListBuilder.create().texOffs(66, 42).addBox(-2.5F, -0.5F, -2.5F, 5.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cabeca", CubeListBuilder.create().texOffs(58, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cabelo_topo", CubeListBuilder.create().texOffs(94, 18).addBox(-4.0F, -8.5F, -4.0F, 8.0F, 3.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("cabelo_tras", CubeListBuilder.create().texOffs(26, 18).addBox(-4.0F, -6.0F, 3.0F, 8.0F, 12.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(68, 18).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("bracelete", CubeListBuilder.create().texOffs(0, 42).addBox(-1.5F, 5.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(24, 42).addBox(-1.0F, 8.5F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(44, 18).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("bota", CubeListBuilder.create().texOffs(68, 32).addBox(-2.0F, 10.0F, -2.5F, 4.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("orelha_dir", CubeListBuilder.create().texOffs(46, 42).addBox(-4.0F, -1.0F, -0.5F, 4.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, -4.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        head.addOrReplaceChild("orelha_dir_ponta", CubeListBuilder.create().texOffs(78, 42).addBox(-6.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(-3.5F, -4.5F, 0.0F, 0.0F, 0.0F, 0.6F));
        head.addOrReplaceChild("orelha_esq", CubeListBuilder.create().texOffs(56, 42).mirror().addBox(0.0F, -1.0F, -0.5F, 4.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(3.5F, -4.5F, 0.0F, 0.0F, -0.0F, -0.6F));
        head.addOrReplaceChild("orelha_esq_ponta", CubeListBuilder.create().texOffs(84, 42).mirror().addBox(4.0F, -0.5F, -0.5F, 2.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(3.5F, -4.5F, 0.0F, 0.0F, -0.0F, -0.6F));
        leftArm.addOrReplaceChild("braco", CubeListBuilder.create().texOffs(76, 18).mirror().addBox(-1.0F, -1.5F, -1.0F, 2.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("bracelete", CubeListBuilder.create().texOffs(12, 42).mirror().addBox(-1.5F, 5.5F, -1.5F, 3.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftArm.addOrReplaceChild("mao", CubeListBuilder.create().texOffs(32, 42).mirror().addBox(-1.0F, 8.5F, -1.0F, 2.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("perna", CubeListBuilder.create().texOffs(56, 18).mirror().addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        leftLeg.addOrReplaceChild("bota", CubeListBuilder.create().texOffs(84, 32).mirror().addBox(-2.0F, 10.0F, -2.5F, 4.0F, 3.0F, 4.0F), PartPose.offsetAndRotation(-0.0F, 0.0F, 0.0F, 0.0F, -0.0F, -0.0F));
        head.addOrReplaceChild("v0_capuz", CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v0_aljava", CubeListBuilder.create().texOffs(84, 18).addBox(0.5F, -1.0F, 2.0F, 3.0F, 10.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3F));
        body.addOrReplaceChild("v0_flechas", CubeListBuilder.create().texOffs(40, 42).addBox(1.0F, -3.5F, 2.5F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.3F));
        body.addOrReplaceChild("v1_manto", CubeListBuilder.create().texOffs(0, 18).addBox(-4.0F, 10.0F, -2.5F, 8.0F, 9.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_tiara", CubeListBuilder.create().texOffs(36, 32).addBox(-4.0F, -6.75F, -4.0F, 8.0F, 1.0F, 8.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v1_gema_tiara", CubeListBuilder.create().texOffs(90, 42).addBox(-0.5F, -7.25F, -4.5F, 1.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("v2_capa_folhas", CubeListBuilder.create().texOffs(86, 0).addBox(-4.5F, 0.0F, 2.0F, 9.0F, 14.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("v2_coroa_flores", CubeListBuilder.create().texOffs(0, 32).addBox(-4.25F, -9.0F, -4.25F, 9.0F, 1.0F, 9.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition capaceteElfo() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition head = root.getChild("head");
        head.addOrReplaceChild("crista", CubeListBuilder.create().texOffs(0, 32).addBox(-0.5F, -12.5F, -3.0F, 1.0F, 4.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("asa_dir", CubeListBuilder.create().texOffs(16, 32).addBox(-6.25F, -10.0F, -0.5F, 1.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("asa_dir_ponta", CubeListBuilder.create().texOffs(28, 32).addBox(-6.75F, -12.0F, 2.5F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("asa_esq", CubeListBuilder.create().texOffs(36, 32).mirror().addBox(5.25F, -10.0F, -0.5F, 1.0F, 5.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("asa_esq_ponta", CubeListBuilder.create().texOffs(48, 32).mirror().addBox(5.75F, -12.0F, 2.5F, 1.0F, 3.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        head.addOrReplaceChild("gema", CubeListBuilder.create().texOffs(56, 32).addBox(-1.0F, -8.0F, -5.75F, 2.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition peitoralAnao() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition leftArm = root.getChild("left_arm");
        PartDefinition rightArm = root.getChild("right_arm");
        body.addOrReplaceChild("placa", CubeListBuilder.create().texOffs(0, 32).addBox(-3.5F, 1.0F, -3.75F, 7.0F, 6.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("runa", CubeListBuilder.create().texOffs(16, 32).addBox(-1.0F, 2.5F, -4.25F, 2.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("fivela", CubeListBuilder.create().texOffs(22, 32).addBox(-1.5F, 8.25F, -3.75F, 3.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("ombreira_dir", CubeListBuilder.create().texOffs(30, 32).addBox(-4.75F, -3.75F, -3.5F, 6.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightArm.addOrReplaceChild("ombreira_dir_borda", CubeListBuilder.create().texOffs(0, 42).addBox(-5.0F, -1.0F, -3.75F, 6.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("ombreira_esq", CubeListBuilder.create().texOffs(26, 42).mirror().addBox(-1.25F, -3.75F, -3.5F, 6.0F, 3.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftArm.addOrReplaceChild("ombreira_esq_borda", CubeListBuilder.create().texOffs(0, 52).mirror().addBox(-1.0F, -1.0F, -3.75F, 6.0F, 1.0F, 7.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition calcasLizardfolk() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(0.5F), 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition body = root.getChild("body");
        PartDefinition leftLeg = root.getChild("left_leg");
        PartDefinition rightLeg = root.getChild("right_leg");
        body.addOrReplaceChild("saiote", CubeListBuilder.create().texOffs(0, 32).addBox(-4.75F, 9.0F, -2.75F, 9.0F, 4.0F, 5.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        body.addOrReplaceChild("cinto_osso", CubeListBuilder.create().texOffs(28, 32).addBox(-4.75F, 8.5F, -3.0F, 9.0F, 1.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("joelheira_dir", CubeListBuilder.create().texOffs(48, 32).addBox(-2.25F, 4.0F, -3.0F, 4.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("joelheira_esq", CubeListBuilder.create().texOffs(0, 41).mirror().addBox(-1.75F, 4.0F, -3.0F, 4.0F, 3.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    public static LayerDefinition botasKobold() {
        MeshDefinition mesh = HumanoidModel.createMesh(new CubeDeformation(1.0F), 0.0F);
        PartDefinition root = mesh.getRoot();
        PartDefinition leftLeg = root.getChild("left_leg");
        PartDefinition rightLeg = root.getChild("right_leg");
        rightLeg.addOrReplaceChild("biqueira_dir", CubeListBuilder.create().texOffs(0, 32).addBox(-2.5F, 10.0F, -4.5F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("biqueira_esq", CubeListBuilder.create().texOffs(14, 32).mirror().addBox(-2.5F, 10.0F, -4.5F, 5.0F, 2.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("punho_dir", CubeListBuilder.create().texOffs(28, 32).addBox(-3.25F, 5.5F, -3.25F, 6.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("punho_esq", CubeListBuilder.create().texOffs(0, 39).mirror().addBox(-2.75F, 5.5F, -3.25F, 6.0F, 1.0F, 6.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        rightLeg.addOrReplaceChild("cristal_dir", CubeListBuilder.create().texOffs(24, 39).addBox(-0.5F, 7.5F, 2.75F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        leftLeg.addOrReplaceChild("cristal_esq", CubeListBuilder.create().texOffs(28, 39).addBox(-0.5F, 7.5F, 2.75F, 1.0F, 2.0F, 1.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    private GeneratedModels() {}
}
