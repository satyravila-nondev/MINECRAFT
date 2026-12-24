package com.povosdomundo.cartas.cliente;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;

/** Criatura viva desenhada dentro de uma janela da tela. Usada pela carta e pelo livro guia. */
public final class CriaturaNaTela {

    /** Cria a criatura so para exibir, com a arma da classe na mao. */
    @Nullable
    public static LivingEntity criar(String id) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        var tipo = id.equals(TipoCarta.JAKIRO.id) ? EntityType.ENDER_DRAGON : ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(PovosDoMundo.MOD_ID, id));
        if (tipo == null || !(tipo.create(mc.level) instanceof LivingEntity viva)) return null;
        if (viva instanceof RaceWarrior w && w.warrior() != null) {
            var arma = ForgeRegistries.ITEMS.getValue(new ResourceLocation(w.warrior().weapon));
            if (arma != null) viva.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(arma));
        }
        return viva;
    }

    /** A janela (x0..y1) esta nas unidades ja escaladas; as medidas sao convertidas para a tela aqui. */
    public static void desenhar(GuiGraphics g, LivingEntity criatura, int x0, int y0, int x1, int y1, float escala, int mouseX, int mouseY) {
        float alt = Math.max(criatura.getBbHeight(), criatura.getBbWidth() * 1.15F);
        if (criatura instanceof Montaria m) alt = m.alturaNaTela();
        if (criatura instanceof EnderDragon dragao) {      // so as asas sao largas assim: elas passam da janela e as cabecas aparecem
            alt *= 0.42F;
            dragao.oFlapTime = dragao.flapTime = (System.currentTimeMillis() % 3200L) / 3200.0F;
        }
        int tam = Math.round((y1 - y0) * 0.77F * escala / Math.max(0.6F, alt));
        int cx = Math.round((x0 + x1) / 2.0F * escala), pe = Math.round((y1 - 6) * escala);
        if (criatura instanceof EnderDragon) pe -= Math.round((y1 - y0) * 0.24F * escala);      // as cabecas pendem abaixo dos pes
        g.enableScissor(Math.round(x0 * escala), Math.round(y0 * escala), Math.round(x1 * escala), Math.round(y1 * escala));
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, cx, pe, tam, Mth.clamp(cx - mouseX, -60, 60),
                Mth.clamp(pe - (y1 - y0) * 0.47F * escala - mouseY, -25, 25), criatura);
        g.disableScissor();
    }

    public static ResourceLocation textura(String nome) {
        return new ResourceLocation(PovosDoMundo.MOD_ID, "textures/gui/carta/" + nome + ".png");
    }

    /** Pinta o cenario na janela, cortando os lados se ela for mais estreita que a pintura (256x172). */
    public static void cenario(GuiGraphics g, String nome, int x0, int y0, int x1, int y1) {
        int larg = Math.min(256, Math.round(172.0F * (x1 - x0) / (y1 - y0)));
        g.blit(textura("cenario_" + nome), x0, y0, x1 - x0, y1 - y0, (256 - larg) / 2.0F, 0, larg, 172, 256, 172);
    }

    public static String atributo(@Nullable LivingEntity criatura, Attribute a) {
        if (criatura instanceof EnderDragon && a == Attributes.ATTACK_DAMAGE) return "10";      // a mordida dele nao e um atributo
        if (criatura == null || criatura.getAttribute(a) == null) return "0";
        double v = criatura.getAttributeBaseValue(a);
        if (a == Attributes.ATTACK_DAMAGE && criatura instanceof RaceWarrior) {      // eles batem com a arma: conta junto. Os bosses, nao
            for (var arma : criatura.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND).get(a)) v += arma.getAmount();
        }
        return Math.abs(v - Math.rint(v)) < 1.0E-6D ? String.valueOf(Math.round(v)) : String.valueOf(v);
    }

    private CriaturaNaTela() {}
}
