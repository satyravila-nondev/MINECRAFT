package com.povosdomundo.mata.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.client.model.GeneratedModels;
import com.povosdomundo.mata.CascoIlha;
import com.povosdomundo.mata.Mata;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

/** O jabuti e o que cresceu nas costas dele: uma arvore, as colunas de um templo e o altar das cartas, com blocos do proprio jogo. */
public class CascoIlhaRenderer extends MobRenderer<CascoIlha, CascoIlhaModel> {

    private static final ResourceLocation TEXTURA = new ResourceLocation(PovosDoMundo.MOD_ID, "textures/entity/casco_ilha_0.png");
    private static final float ESCALA = 4.0F;

    private record Peca(double x, double y, double z, BlockState bloco) {}

    private static List<Peca> cenario;
    private final ItemStack carta = new ItemStack(Cartas.item(TipoCarta.TROLL, NivelCarta.RARA)), fruto = new ItemStack(Mata.FRUTO.get());

    public CascoIlhaRenderer(EntityRendererProvider.Context contexto) {
        super(contexto, new CascoIlhaModel(contexto.bakeLayer(GeneratedModels.layer("casco_ilha"))), 6.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(CascoIlha e) {
        return TEXTURA;
    }

    @Override
    protected void scale(CascoIlha e, PoseStack pose, float parcial) {
        pose.scale(ESCALA, ESCALA, ESCALA);
    }

    @Override
    protected float getFlipDegrees(CascoIlha e) {
        return 0.0F;
    }

    @Override
    public void render(CascoIlha e, float giro, float parcial, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        float s = e.sacudindo(parcial);
        if (s >= 0.0F) {      // rebola em volta de si, com o chao no lugar
            float forca = Mth.sin(s * Mth.PI), idade = e.tickCount + parcial;
            pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(idade * 1.3F) * 6.0F * forca));
            pose.mulPose(Axis.ZP.rotationDegrees(Mth.sin(idade * 0.9F) * 4.0F * forca));
        }
        super.render(e, giro, parcial, pose, buffer, luz);
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(parcial, e.yBodyRotO, e.yBodyRot)));
        var blocos = Minecraft.getInstance().getBlockRenderer();
        for (Peca p : cenario()) {
            pose.pushPose();
            pose.translate(p.x, p.y, p.z);
            blocos.renderSingleBlock(p.bloco, pose, buffer, luz, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        float idade = e.tickCount + parcial;
        if (e.altarAceso()) {
            float y = (float) CascoIlha.ALTAR.y + 1.75F + Mth.sin(idade * 0.05F) * 0.08F;
            item(carta, CascoIlha.ALTAR.x, y, CascoIlha.ALTAR.z, idade * 2.0F, 0.8F, e, pose, buffer, 0xF000F0);
        }
        if (e.comFruto()) item(fruto, CascoIlha.FRUTO.x, CascoIlha.FRUTO.y + 0.55F, CascoIlha.FRUTO.z, 30.0F, 0.95F, e, pose, buffer, luz);
        pose.popPose();
    }

    private static void item(ItemStack item, double x, double y, double z, float giro, float k, CascoIlha e, PoseStack pose, MultiBufferSource buffer, int luz) {
        pose.pushPose();
        pose.translate(x, y, z);
        pose.mulPose(Axis.YP.rotationDegrees(giro));
        pose.scale(k, k, k);
        Minecraft.getInstance().getItemRenderer().renderStatic(item, ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, pose, buffer, e.level(), 0);
        pose.popPose();
    }

    // ------------------------------------------------------------------ o que cresceu em cima
    private static List<Peca> cenario() {
        if (cenario != null) return cenario;
        List<Peca> l = new ArrayList<>();
        double t = CascoIlha.TOPO;
        BlockState tronco = Blocks.DARK_OAK_WOOD.defaultBlockState(), folha = Blocks.AZALEA_LEAVES.defaultBlockState(), flor = Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState();
        // arvore torta, para tras
        double ax = 0.6D, az = -2.6D;
        for (int i = 0; i < 3; i++) por(l, ax, t + i, az, tronco);
        por(l, ax - 1, t + 2, az, tronco.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
        por(l, ax - 1, t + 3, az, tronco);
        for (int x = -3; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = 0; y < 3; y++) {
            double d = (x + 0.5D) * (x + 0.5D) / 8.0D + z * z / 5.5D + y * y / 4.5D;
            int sorte = Math.floorMod(x * 7 + z * 13 + y * 5, 9);
            if (d < 1.0D && (y > 0 || sorte > 1) && !(x == -1 && z == 0 && y == 0)) por(l, ax + x, t + 3 + y, az + z, sorte % 4 == 0 ? flor : folha);
        }
        // colunas do templo, cada uma quebrada numa altura
        BlockState muro = Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState().setValue(WallBlock.UP, true), base = Blocks.CHISELED_STONE_BRICKS.defaultBlockState();
        coluna(l, 2.7D, t, 2.2D, 3, base, muro);
        coluna(l, -2.7D, t, 2.2D, 2, base, muro);
        coluna(l, 3.0D, t, -0.6D, 1, base, muro);
        coluna(l, -3.0D, t, -0.4D, 3, base, muro);
        por(l, 2.7D, t + 4, 2.2D, Blocks.MOSSY_STONE_BRICK_SLAB.defaultBlockState());
        // o altar
        por(l, CascoIlha.ALTAR.x, t, CascoIlha.ALTAR.z, Blocks.CHISELED_DEEPSLATE.defaultBlockState());
        por(l, CascoIlha.ALTAR.x, t + 1, CascoIlha.ALTAR.z, Blocks.DEEPSLATE_TILE_SLAB.defaultBlockState());
        // mato
        Block[] matos = {Blocks.FERN, Blocks.GRASS, Blocks.AZALEA, Blocks.GRASS, Blocks.BROWN_MUSHROOM, Blocks.FERN, Blocks.MOSS_CARPET, Blocks.OXEYE_DAISY};
        double[][] onde = {{1.7D, 3.1D}, {-1.5D, 3.0D}, {-2.4D, -2.0D}, {2.2D, 0.8D}, {-1.4D, 0.4D}, {2.6D, -2.2D}, {1.2D, 0.2D}, {-2.0D, 1.1D}};
        for (int i = 0; i < matos.length; i++) por(l, onde[i][0], t, onde[i][1], matos[i].defaultBlockState());
        for (int i = 0; i < 14; i++) {      // nos degraus de baixo, fugindo dos cipos
            double a = Math.toRadians(i * 360.0D / 14.0D + 13.0D), r = i % 2 == 0 ? 6.1D : 4.7D;
            if (Math.min(Math.abs(Math.sin(a)), Math.abs(Math.cos(a))) < 0.32D) continue;
            por(l, Math.cos(a) * r, i % 2 == 0 ? 6.15D : 8.15D, Math.sin(a) * r, (i % 3 == 0 ? Blocks.FERN : i % 3 == 1 ? Blocks.GRASS : Blocks.AZALEA).defaultBlockState());
        }
        return cenario = l;
    }

    private static void coluna(List<Peca> l, double x, double y, double z, int alto, BlockState base, BlockState muro) {
        por(l, x, y, z, base);
        for (int i = 1; i <= alto; i++) por(l, x, y + i, z, muro);
    }

    /** x e z sao o meio do bloco. */
    private static void por(List<Peca> l, double x, double y, double z, BlockState b) {
        l.add(new Peca(x - 0.5D, y, z - 0.5D, b));
    }
}
