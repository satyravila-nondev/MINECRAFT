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
    private static int fundo = Integer.MIN_VALUE;
    private static final List<Montaria> BICHOS = new ArrayList<>();

    private static List<EntityType<? extends Montaria>> tipos() {
        return List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.JAVALI_GUERRA.get(), ModEntities.CERVO_REAL.get(), ModEntities.CORCEL_OSSUDO.get(),
                ModEntities.CROCODILO_GIGANTE.get(), ModEntities.DRAGONETE.get());
    }

    private static int limpar(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        p.stopRiding();
        BICHOS.clear();
        m.setDayTime(5000L);
        m.getChunk(X >> 4, Z >> 4);
        if (fundo != Integer.MIN_VALUE) {      // tapa o lago do crocodilo
            for (var q : net.minecraft.core.BlockPos.betweenClosed(X - 9, fundo - 3, Z - 9, X + 9, fundo - 1, Z + 30)) m.setBlock(q, net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
            fundo = Integer.MIN_VALUE;
        }
        for (var b : m.getEntitiesOfClass(Montaria.class, new net.minecraft.world.phys.AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) b.discard();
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
        for (int i = 0; i < 6; i++) {
            Montaria b = criar(p.serverLevel(), tipos().get(i), X + 10.0D - i * 4.0D, y, Z + 1.0D, 0, false, false);
            if (b.procria()) criar(p.serverLevel(), tipos().get(i), X + 8.2D - i * 4.0D, y, Z - 1.0D, 1, false, true);
        }
        p.setGameMode(GameType.SPECTATOR);
        p.teleportTo(p.serverLevel(), X + 0.5D, y + 2.4D, Z - 13.0D, 0.0F, 10.0F);
    }

    static void cores(ServerPlayer p) {
        int y = limpar(p);
        for (int i = 0; i < 6; i++) {
            int n = tipos().get(i).create(p.serverLevel()).cores();
            for (int c = 0; c < n; c++) criar(p.serverLevel(), tipos().get(i), X + 10.0D - i * 4.0D, y, Z + c * 3.5D, c, true, false);
        }
        p.teleportTo(p.serverLevel(), X + 0.5D, y + 6.5D, Z - 12.0D, 0.0F, 24.0F);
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

    /** Em cima do dragonete, no ar, com o olhar um pouco para o alto. */
    static void voar(ServerPlayer p) {
        montar(p, 5);
        var d = (com.povosdomundo.entity.montaria.Dragonete) BICHOS.get(0);
        d.moveTo(X + 0.5D, d.getY() + 9.0D, Z + 0.5D, 0.0F, 0.0F);
        d.decolar();
    }

    /** Um lago raso e o crocodilo na superficie. */
    static void nadar(ServerPlayer p) {
        int y = limpar(p);
        for (var q : net.minecraft.core.BlockPos.betweenClosed(X - 9, y - 3, Z - 9, X + 9, y - 1, Z + 30)) p.serverLevel().setBlock(q, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 2);
        montar(p, 4);
        fundo = y;
        BICHOS.get(0).moveTo(X + 0.5D, y - 1.0D, Z + 0.5D, 0.0F, 0.0F);
    }

    /** Camera ao lado do jogador montado, sem a interface. */
    static void lado() {
        Minecraft mc = Minecraft.getInstance();
        var olho = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, 0.0D, 0.0D, 0.0D);
        olho.moveTo(mc.player.getX() + 4.6D, mc.player.getY() - 1.3D, mc.player.getZ() + 2.6D, 118.0F, 5.0F);
        olho.setYHeadRot(118.0F);
        olho.setOldPosAndRot();
        olho.yHeadRotO = 118.0F;
        mc.options.hideGui = true;
        mc.setCameraEntity(olho);
    }

    // ------------------------------------------------------------------ passeio: o cliente anda, pula e voa de verdade
    private static net.minecraft.world.phys.Vec3 partida = net.minecraft.world.phys.Vec3.ZERO;

    static void anotar(String quando) {
        Minecraft mc = Minecraft.getInstance();
        var b = mc.player.getVehicle();
        if (b == null) {
            com.mojang.logging.LogUtils.getLogger().info("PASSEIO {}: desmontou em {}", quando, mc.player.position());
            return;
        }
        String extra = b instanceof com.povosdomundo.entity.montaria.Dragonete d ? ", voando " + d.voando() + ", folego " + d.folego() : "";
        com.mojang.logging.LogUtils.getLogger().info("PASSEIO {} {}: andou {}, no chao {}, na agua {}{}", b.getType().toShortString(), quando, b.position().subtract(partida), b.onGround(), b.isInWater(), extra);
        partida = b.position();
    }

    static void andar(float olhar) {
        Minecraft mc = Minecraft.getInstance();
        anotar("antes");
        mc.player.setXRot(olhar);
        mc.options.keyUp.setDown(true);
    }

    /** O mesmo que segurar e soltar a tecla de pulo. */
    static void pular() {
        Minecraft mc = Minecraft.getInstance();
        anotar("pula");
        if (mc.player.getVehicle() instanceof Montaria m) {
            m.onPlayerJump(100);
            mc.player.connection.send(new net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket(mc.player, net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action.START_RIDING_JUMP, 100));
        }
    }

    static void parar() {
        anotar("para");
        Minecraft.getInstance().options.keyUp.setDown(false);
    }

    static void olhos() {
        Minecraft mc = Minecraft.getInstance();
        mc.options.hideGui = false;
        mc.setCameraEntity(mc.player);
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
