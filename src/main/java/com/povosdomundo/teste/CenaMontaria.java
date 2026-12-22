package com.povosdomundo.teste;

import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.montaria.Montaria;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/** Fotos das montarias: soltas com os filhotes, seladas em todas as cores e com o jogador em cima. */
final class CenaMontaria {

    private static final int X = 1800, Z = 1800;
    private static final List<Montaria> BICHOS = new ArrayList<>();

    private static List<EntityType<? extends Montaria>> tipos() {
        return List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.JAVALI_GUERRA.get(), ModEntities.CERVO_REAL.get(), ModEntities.CORCEL_OSSUDO.get());
    }

    private static int limpar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        p.stopRiding();
        BICHOS.forEach(net.minecraft.world.entity.Entity::discard);
        BICHOS.clear();
        m.setDayTime(5000L);
        m.getChunk(X >> 4, Z >> 4);
        return m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z);
    }

    private static Montaria criar(ServerLevel m, EntityType<? extends Montaria> tipo, double x, int y, double z, int cor, boolean selado, boolean filhote) {
        Montaria b = tipo.create(m);
        b.setNoAi(true);
        b.cor(cor);
        b.setTamed(true);
        if (selado) b.equipSaddle(SoundSource.NEUTRAL);
        if (filhote) b.setAge(-24000);
        b.moveTo(x, y, z, 150.0F, 0.0F);
        b.setYBodyRot(150.0F);
        b.setYHeadRot(165.0F);
        m.addFreshEntity(b);
        BICHOS.add(b);
        return b;
    }

    /** As quatro especies lado a lado, sem sela, com um filhote de cada que tem. */
    static void familia(ServerPlayer p) {
        int y = limpar(p);
        for (int i = 0; i < 4; i++) {
            Montaria b = criar(p.serverLevel(), tipos().get(i), X + 6.0D - i * 4.0D, y, Z + 1.0D, 0, false, false);
            if (b.procria()) criar(p.serverLevel(), tipos().get(i), X + 4.2D - i * 4.0D, y, Z - 1.0D, 1, false, true);
        }
        p.setGameMode(GameType.SPECTATOR);
        p.teleportTo(p.serverLevel(), X + 0.5D, y + 1.6D, Z - 9.5D, 0.0F, 9.0F);
    }

    static void cores(ServerPlayer p) {
        int y = limpar(p);
        for (int i = 0; i < 4; i++) {
            int n = tipos().get(i).create(p.serverLevel()).cores();
            for (int c = 0; c < n; c++) criar(p.serverLevel(), tipos().get(i), X + 6.0D - i * 4.0D, y, Z + c * 3.5D, c, true, false);
        }
        p.teleportTo(p.serverLevel(), X + 0.5D, y + 5.0D, Z - 9.0D, 0.0F, 24.0F);
    }

    static void montar(ServerPlayer p, int qual) {
        int y = limpar(p);
        p.setGameMode(GameType.SURVIVAL);
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        p.teleportTo(p.serverLevel(), X + 0.5D, y, Z + 0.5D, 0.0F, 5.0F);
        Montaria b = criar(p.serverLevel(), tipos().get(qual), X + 0.5D, y, Z + 0.5D, 0, true, false);
        b.setNoAi(false);
        b.setYRot(0.0F);
        p.startRiding(b, true);
    }

    static void camera(CameraType tipo) {
        Minecraft.getInstance().options.setCameraType(tipo);
    }

    static void bagagem(ServerPlayer p) {
        int y = limpar(p);
        p.teleportTo(p.serverLevel(), X + 0.5D, y, Z + 0.5D, 0.0F, 5.0F);
        Montaria b = criar(p.serverLevel(), tipos().get(2), X + 0.5D, y, Z + 3.0D, 1, true, false);
        p.getInventory().setItem(0, new ItemStack(Items.APPLE, 16));
        b.openCustomInventoryScreen(p);
    }

    static void fim(ServerPlayer p) {
        p.closeContainer();
        limpar(p);
        p.getInventory().clearContent();
    }

    private CenaMontaria() {}
}
