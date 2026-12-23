package com.povosdomundo.teste;

import com.povosdomundo.ModItems;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.forja.Forja;
import com.povosdomundo.invocador.Altar;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Retratos de perto dos blocos e dos bichos, de dia e de noite. */
final class CenaVisual {

    private static final int X = 2100, Z = 2100;

    private static int limpar(ServerPlayer p, long hora) {
        ServerLevel m = p.serverLevel();
        p.stopRiding();
        p.setGameMode(GameType.SPECTATOR);
        p.getInventory().clearContent();
        m.setDayTime(hora);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) m.getChunk((X >> 4) + dx, (Z >> 4) + dz);
        for (Mob b : m.getEntitiesOfClass(Mob.class, new AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) b.discard();
        return m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z - 6);
    }

    static void blocos(ServerPlayer p) {
        int y = limpar(p, 9000L);
        List<Block> fila = List.of(Cartas.BANCADA.get(), Forja.BLOCO.get(), Altar.BLOCO.get());
        for (int i = 0; i < 3; i++) p.serverLevel().setBlock(new BlockPos(X + 2 - i * 2, y, Z), fila.get(i).defaultBlockState(), 2);
        p.teleportTo(p.serverLevel(), X + 0.6D, y + 0.4D, Z - 2.6D, 0.0F, 28.0F);
    }

    static void semBlocos(ServerPlayer p) {
        int y = p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, X, Z - 6);
        for (int i = 0; i < 3; i++) p.serverLevel().setBlock(new BlockPos(X + 2 - i * 2, y, Z), Blocks.AIR.defaultBlockState(), 2);
    }

    static void bichos(ServerPlayer p, long hora, List<EntityType<? extends Mob>> tipos) {
        int y = limpar(p, hora);
        for (int i = 0; i < tipos.size(); i++) {
            Mob b = tipos.get(i).create(p.serverLevel());
            b.setNoAi(true);
            b.moveTo(X + 3.2D - i * 3.4D, y, Z, 150.0F, 0.0F);
            b.setYBodyRot(150.0F);
            b.setYHeadRot(165.0F);
            p.serverLevel().addFreshEntity(b);
        }
        p.teleportTo(p.serverLevel(), X + 0.3D, y + 0.6D, Z - 5.2D, 0.0F, 6.0F);
    }

    /** Oito suportes com o conjunto inteiro de cada povo. */
    static void armaduras(ServerPlayer p, boolean costas) {
        int y = limpar(p, 5000L);
        ServerLevel m = p.serverLevel();
        for (ArmorStand a : m.getEntitiesOfClass(ArmorStand.class, new AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) a.discard();
        for (Race r : Race.values()) {
            ArmorStand a = new ArmorStand(m, X + 5.6D - r.ordinal() * 1.6D, y, Z);
            float giro = costas ? 0.0F : 165.0F;
            a.moveTo(a.getX(), a.getY(), a.getZ(), giro, 0.0F);
            a.getEntityData().set(ArmorStand.DATA_CLIENT_FLAGS, (byte) (ArmorStand.CLIENT_FLAG_SHOW_ARMS | ArmorStand.CLIENT_FLAG_NO_BASEPLATE));
            ModItems.PECAS.get(r).forEach((tipo, item) -> a.setItemSlot(tipo.getSlot(), new ItemStack(item.get())));
            m.addFreshEntity(a);
        }
        p.teleportTo(m, X, y + 0.1D, Z - 5.2D, 0.0F, 6.0F);
    }

    /** O bau com tudo o que e novo: materiais, bussolas e pecas. */
    static void bau(ServerPlayer p) {
        SimpleContainer caixa = new SimpleContainer(54);
        int i = 0;
        for (Race r : Race.values()) caixa.setItem(i++, new ItemStack(ModItems.MATERIAIS.get(r).get()));
        i = 9;
        for (Race r : Race.values()) {
            ItemStack b = new ItemStack(ModItems.BUSSOLAS.get(r).get());
            double giro = Math.PI * 2.0D * r.ordinal() / 8.0D;
            com.povosdomundo.item.BussolaItem.apontar(b, p.blockPosition().offset((int) (Math.cos(giro) * 900), 0, (int) (Math.sin(giro) * 900)), 1);
            caixa.setItem(i++, b);
        }
        for (Race r : Race.values()) for (var t : ArmorItem.Type.values()) caixa.setItem(18 + r.ordinal() + 9 * t.ordinal(), new ItemStack(ModItems.PECAS.get(r).get(t).get()));
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> ChestMenu.sixRows(id, inv, caixa), Component.literal("Novos itens")));
    }

    static void vestir(ServerPlayer p, Race r) {
        p.closeContainer();
        ModItems.PECAS.get(r).forEach((tipo, item) -> p.setItemSlot(tipo.getSlot(), new ItemStack(item.get())));
    }

    /** Uma invasao de anoes contra goblins, num campo que faz as vezes de cidade. */
    static void guerra(ServerPlayer p) {
        int y = limpar(p, 5000L);
        ServerLevel m = p.serverLevel();
        for (ArmorStand a : m.getEntitiesOfClass(ArmorStand.class, new AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) a.discard();
        p.setGameMode(GameType.CREATIVE);
        for (int i = 0; i < 6; i++) {
            Mob g = i < 3 ? ModEntities.GOBLIN.get().create(m) : ModEntities.WARRIORS.get(com.povosdomundo.entity.WarriorType.GOBLIN_BRUTO).get().create(m);
            g.moveTo(X - 5 + i * 2.0D, y, Z + (i < 3 ? 4 : 8), 180.0F, 0.0F);
            m.addFreshEntity(g);
        }
        p.teleportTo(m, X, y, Z - 6.0D, 0.0F, 4.0F);
        com.povosdomundo.guerra.Guerras.invadir(m, new com.povosdomundo.lugares.Lugar(com.povosdomundo.lugares.Lugar.Tipo.GOBLIN, 1,
                new net.minecraft.world.level.levelgen.structure.BoundingBox(X - 30, y - 2, Z - 30, X + 30, y + 10, Z + 30)), new BlockPos(X, y, Z), Race.ANAO);
    }

    static void horda(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        com.povosdomundo.guerra.Guerras.encerrarTudo();
        int y = limpar(p, 18000L);
        p.setGameMode(GameType.CREATIVE);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 6000, 0, false, false));
        p.teleportTo(m, X, y, Z - 6.0D, 0.0F, 4.0F);
        com.povosdomundo.guerra.Guerras.horda(m, new BlockPos(X, y, Z));
    }

    /** Tres quadros lado a lado, cada um com a caixa e o poste do povo. */
    static void quadros(ServerPlayer p) {
        com.povosdomundo.guerra.Guerras.encerrarTudo();
        int y = limpar(p, 5000L);
        p.closeContainer();
        p.removeAllEffects();
        for (ArmorStand a : p.serverLevel().getEntitiesOfClass(ArmorStand.class, new AABB(X - 60, -64, Z - 60, X + 60, 100, Z + 60))) a.discard();
        Race[] povos = {Race.GOBLIN, Race.ORC, Race.EXILADO};
        for (int i = 0; i < 3; i++) com.povosdomundo.reputacao.Quadros.montar(p.serverLevel(), povos[i], new BlockPos(X + 6 - 6 * i, y, Z), net.minecraft.core.Direction.NORTH);
        p.teleportTo(p.serverLevel(), X + 0.5D, y + 0.2D, Z - 6.5D, 0.0F, 6.0F);
    }

    /** Um pouco de cada nivel e duas missoes aceitas, uma ja pronta. */
    static void reputacoes(ServerPlayer p) {
        p.setGameMode(GameType.SURVIVAL);
        int[] pontos = {82, 12, -8, 44, 28, 61, 0, -55};
        for (Race r : Race.values()) if (!r.hostil()) com.povosdomundo.reputacao.Reputacao.gravar(p, r, pontos[r.ordinal()], false);
        var missoes = com.povosdomundo.reputacao.QuadroBlock.lista(p, Race.ORC);
        com.povosdomundo.reputacao.QuadroBlock.pegar(p, missoes.get(0));
        com.povosdomundo.reputacao.QuadroBlock.pegar(p, missoes.get(1));
        ItemStack pedido = missoes.get(0).icone();
        pedido.setCount(missoes.get(0).quantos());
        p.getInventory().add(pedido);
        com.povosdomundo.reputacao.Rede.estado(p);
    }

    static void abrirQuadro(ServerPlayer p) {
        com.povosdomundo.reputacao.QuadroBlock.abrir(p, new BlockPos(X, p.getBlockY(), Z), Race.ORC);
    }

    static void novidadesDaReputacao(ServerPlayer p) {
        SimpleContainer caixa = new SimpleContainer(27);
        caixa.setItem(4, new ItemStack(ModItems.BANDEIRA_PAZ.get()));
        int i = 10;
        for (var t : ModItems.TROMPAS.values()) caixa.setItem(i++, new ItemStack(t.get()));
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> ChestMenu.threeRows(id, inv, caixa), Component.literal("Novos itens")));
    }

    static void companheiro(ServerPlayer p) {
        p.closeContainer();
        p.teleportTo(p.serverLevel(), X + 0.5D, p.getY(), Z - 14.0D, 180.0F, 12.0F);
        com.povosdomundo.reputacao.Reputacao.gravar(p, Race.GOBLIN, 90, false);
        com.povosdomundo.reputacao.Companheiros.chamar(p, Race.GOBLIN);
        RaceWarrior w = com.povosdomundo.reputacao.Companheiros.de(p);
        if (w != null) w.moveTo(X + 0.5D, p.getY(), Z - 17.5D, 0.0F, 0.0F);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(ModItems.TREGUA.get(), 300, 0, false, false, true));
    }

    private static Mob fera(ServerPlayer p, EntityType<? extends Mob> tipo, double tamanho, double x, double y, double z, float giro) {
        Mob b = tipo.create(p.serverLevel());
        b.moveTo(X + x, y, Z + z, giro, 0.0F);
        b.setYBodyRot(giro);
        b.setYHeadRot(giro + 12.0F);
        if (tamanho > 1.0D) com.povosdomundo.alfa.Alfas.tornar(b, tamanho);
        b.setNoAi(true);
        b.setSilent(true);
        p.serverLevel().addFreshEntity(b);
        return b;
    }

    /** O comum ao lado do Alfa. */
    static void alfas(ServerPlayer p, long hora, boolean altos) {
        int y = limpar(p, hora);
        if (altos) {
            fera(p, ModEntities.TROLL.get(), 1.0D, 6.5D, y, 0.0D, 165.0F);
            fera(p, ModEntities.TROLL.get(), 2.2D, 2.5D, y, 3.0D, 165.0F);
            fera(p, ModEntities.ENT.get(), 2.0D, -4.0D, y, 3.0D, 195.0F);
        } else {
            fera(p, ModEntities.JAVALI.get(), 1.0D, 6.0D, y, -1.0D, 150.0F);
            fera(p, ModEntities.JAVALI.get(), 2.5D, 2.6D, y, 2.0D, 150.0F);
            fera(p, ModEntities.CROCODILO.get(), 2.2D, -2.2D, y, 1.0D, 160.0F);
            fera(p, ModEntities.LOBO_GIGANTE.get(), 1.5D, -6.0D, y, 2.0D, 200.0F);
        }
        p.teleportTo(p.serverLevel(), X + 0.3D, y + (altos ? 1.4D : 0.8D), Z - (altos ? 9.0D : 7.0D), 0.0F, altos ? -4.0F : 4.0F);
    }

    static void trofeus(ServerPlayer p) {
        int y = limpar(p, 5000L);
        String[] quem = {"javali", "troll", "crocodilo", "ent", "cervo_real"};
        for (int i = 0; i < quem.length; i++) {
            BlockPos onde = new BlockPos(X + 2 - i, y, Z);
            p.serverLevel().setBlock(onde.below(), Blocks.STONE_BRICKS.defaultBlockState(), 2);
            p.serverLevel().setBlock(onde, com.povosdomundo.alfa.TrofeuBlock.BLOCO.get().defaultBlockState(), 3);
            net.minecraft.world.item.BlockItem.updateCustomBlockEntityTag(p.serverLevel(), null, onde, com.povosdomundo.alfa.TrofeuBlock.de(quem[i], 2.2F, "Luis"));
        }
        p.teleportTo(p.serverLevel(), X + 0.5D, y - 0.3D, Z - 2.6D, 0.0F, 12.0F);
    }

    static void montarAlfa(ServerPlayer p) {
        int y = limpar(p, 5000L);
        for (int i = 0; i < 5; i++) p.serverLevel().setBlock(new BlockPos(X + 2 - i, y, Z), Blocks.AIR.defaultBlockState(), 2);
        p.setGameMode(GameType.CREATIVE);
        p.teleportTo(p.serverLevel(), X, y, Z, 0.0F, 10.0F);
        Mob j = fera(p, ModEntities.JAVALI.get(), 2.2D, 0.0D, y, 0.0D, 0.0F);
        j.setNoAi(false);
        com.povosdomundo.alfa.Montada.subir(p, j);
        for (String e : new String[]{"javali", "crocodilo", "troll", "lobo_gigante"}) com.povosdomundo.alfa.Alfas.recordes(p).putFloat(e, 1.3F + e.length() * 0.08F);
        com.povosdomundo.reputacao.Rede.estado(p);
    }

    private static final int XC = X + 400;
    private static final BlockPos NINHO = new BlockPos(XC, 63, Z);

    /** O covil inteiro, longe das outras cenas. */
    static void covil(ServerPlayer p) {
        limpar(p, 18000L);
        ServerLevel m = p.serverLevel();
        for (int dx = -3; dx <= 3; dx++) for (int dz = -3; dz <= 3; dz++) m.getChunk((XC >> 4) + dx, (Z >> 4) + dz);
        BlockPos canto = NINHO.offset(-24, -3, -24);
        m.getStructureManager().getOrCreate(new net.minecraft.resources.ResourceLocation("povosdomundo", "covil/covil_guardiao"))
                .placeInWorld(m, canto, canto, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), m.getRandom(), 2);
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 6000, 0, false, false, false));
        p.teleportTo(m, XC + 11.5D, 67.0D, Z - 11.5D, 45.0F, 16.0F);
    }

    static void guardiao(ServerPlayer p, boolean perto) {
        ServerLevel m = p.serverLevel();
        p.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
        for (Mob b : m.getEntitiesOfClass(Mob.class, new AABB(NINHO).inflate(40.0D))) b.discard();
        Mob g = fera(p, ModEntities.GUARDIAO_CAVERNA.get(), 1.0D, 0.0D, 0, 0.0D, 180.0F);
        g.moveTo(XC + 0.5D, 62.0D, Z - 4.5D, 190.0F, 0.0F);
        g.setYBodyRot(190.0F);
        g.setYHeadRot(180.0F);
        p.teleportTo(m, XC + (perto ? 1.5D : 0.5D), perto ? 62.3D : 62.6D, Z - (perto ? 9.0D : 13.0D), perto ? 12.0F : 0.0F, perto ? -12.0F : -2.0F);
    }

    /** Vencido ha pouco: a barra com o tempo que falta. */
    static void covilVazio(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        for (Mob b : m.getEntitiesOfClass(Mob.class, new AABB(NINHO).inflate(40.0D))) b.discard();
        com.povosdomundo.covil.Covis.de(m).caiu(m, NINHO, List.of(p));
        com.povosdomundo.covil.Covis.de(m).adiantar(NINHO, 60000L);
        p.setGameMode(GameType.CREATIVE);
        p.teleportTo(m, XC + 3.5D, 62.0D, Z - 5.5D, 32.0F, 20.0F);
    }

    static void itensDoCovil(ServerPlayer p) {
        p.setGameMode(GameType.SPECTATOR);
        SimpleContainer caixa = new SimpleContainer(27);
        caixa.setItem(10, new ItemStack(com.povosdomundo.covil.Covil.AEGIS.get()));
        caixa.setItem(12, new ItemStack(com.povosdomundo.covil.Covil.QUEIJO.get(), 3));
        caixa.setItem(14, new ItemStack(com.povosdomundo.covil.Covil.BUSSOLA.get()));
        caixa.setItem(16, new ItemStack(com.povosdomundo.covil.Covil.NINHO.get()));
        caixa.setItem(17, new ItemStack(com.povosdomundo.covil.Covil.OVO.get()));
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> ChestMenu.threeRows(id, inv, caixa), Component.literal("Covil do Guardião")));
    }

    static List<EntityType<? extends Mob>> terra() {
        return List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.CERVO_REAL.get(), ModEntities.CORCEL_OSSUDO.get());
    }

    static List<EntityType<? extends Mob>> raros() {
        return List.of(ModEntities.DRAGONETE.get(), ModEntities.JAVALI_GUERRA.get(), ModEntities.CROCODILO_GIGANTE.get());
    }

    static List<EntityType<? extends Mob>> selvagens() {
        return List.of(ModEntities.TROLL.get(), ModEntities.ENT.get(), ModEntities.ARANHA_CRISTAL.get());
    }

    private CenaVisual() {}
}
