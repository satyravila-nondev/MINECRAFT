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
import net.minecraft.world.item.Items;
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

    /** O quadro de um Amigo dos orcs e, depois, os dois contratados ao lado dele. */
    static void quadroDeGuerreiros(ServerPlayer p, int pontos) {
        p.closeContainer();
        com.povosdomundo.reputacao.Reputacao.gravar(p, Race.ORC, pontos, false);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(40));
        com.povosdomundo.reputacao.QuadroBlock.abrir(p, new BlockPos(X, p.getBlockY(), Z), Race.ORC);
    }

    // ------------------------------------------------------------------ a vila do jogador
    private static final int VX = X + 400, VZ = Z;

    private static BlockPos chaoDaVila(ServerPlayer p, int dx, int dz) {
        for (int cx = -6; cx <= 6; cx++) for (int cz = -6; cz <= 6; cz++) p.serverLevel().getChunk((VX + dx >> 4) + cx, (VZ + dz >> 4) + cz);
        return p.serverLevel().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(VX + dx, 0, VZ + dz)).below();
    }

    static void marcoDaVila(ServerPlayer p) {
        p.closeContainer();
        p.getInventory().clearContent();
        p.setGameMode(GameType.SURVIVAL);
        p.serverLevel().setDayTime(4000L);
        for (Race r : Race.values()) if (!r.hostil()) com.povosdomundo.reputacao.Reputacao.gravar(p, r, r == Race.ORC ? 35 : 90, false);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(64));
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(64));
        BlockPos m = chaoDaVila(p, 0, 0).above();
        p.serverLevel().setBlockAndUpdate(m, com.povosdomundo.vila.MarcoBlock.MARCO.get().defaultBlockState());
        com.povosdomundo.vila.Vilas.de(p.server).esquecer(p.getUUID());
        com.povosdomundo.vila.Vilas.de(p.server).fundar(p, m);
        p.teleportTo(p.serverLevel(), VX + 0.5D, m.getY(), VZ - 3.0D, 0.0F, 8.0F);
    }

    static void abrirMarco(ServerPlayer p) {
        com.povosdomundo.vila.RedeVila.abrir(p, com.povosdomundo.vila.Vilas.de(p.server).doJogador(p));
    }

    static void olharOTerreno(ServerPlayer p) {
        p.teleportTo(p.serverLevel(), VX + 0.5D, p.getY() + 6.0D, VZ + 3.0D, 0.0F, 24.0F);
        p.setNoGravity(true);
    }

    static void contratarObra(ServerPlayer p) {
        var vilas = com.povosdomundo.vila.Vilas.de(p.server);
        var v = vilas.doJogador(p);
        vilas.contratar(p, v, com.povosdomundo.vila.Construcao.CASA_PEDRA, chaoDaVila(p, -7, 14), 0);
        p.getInventory().add(new ItemStack(Items.SPRUCE_LOG, 12));
        p.getInventory().add(new ItemStack(Items.COBBLESTONE, 64));
        vilas.entregar(p, v);
        abrirMarco(p);
    }

    static void adiantarObra(ServerPlayer p) {
        p.closeContainer();
        var vilas = com.povosdomundo.vila.Vilas.de(p.server);
        var v = vilas.doJogador(p);
        p.setGameMode(GameType.CREATIVE);
        vilas.entregar(p, v);
        var o = v.atual();
        while (o.porcento() < 55) com.povosdomundo.vila.Construtor.trabalhar(p.serverLevel(), v, o, 5, null);
        p.getAbilities().flying = true;
        p.onUpdateAbilities();
        p.teleportTo(p.serverLevel(), VX - 7.0D, chaoDaVila(p, 0, 6).getY() + 5.0D, VZ + 5.0D, -20.0F, 22.0F);
    }

    /** Um pedaco torto na frente do Marco: um monte de um lado e um buraco do outro. */
    private static void torto(ServerPlayer p, boolean plano) {
        BlockPos c = chaoDaVila(p, 0, 1);
        ServerLevel mundo = p.serverLevel();
        var ar = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        for (int x = -5; x <= 5; x++) for (int z = 9; z <= 19; z++) {
            boolean monte = x >= 1 && z >= 13, buraco = x <= -1 && x >= -4 && z <= 13;
            if (monte) for (int y = 1; y <= (x >= 3 ? 2 : 1); y++) mundo.setBlockAndUpdate(c.offset(x, y, z - 1), plano ? ar : net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState());
            if (buraco) mundo.setBlockAndUpdate(c.offset(x, 0, z - 1), plano ? net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState() : ar);
        }
    }

    static void terrenoTorto(ServerPlayer p) {
        torto(p, false);
        p.setNoGravity(true);
        p.teleportTo(p.serverLevel(), VX + 0.5D, p.getY() + 7.0D, VZ + 1.0D, 0.0F, 32.0F);
    }

    static void terrenoPlano(ServerPlayer p) {
        torto(p, true);
    }

    static void melhorarAnao(ServerPlayer p) {
        var vilas = com.povosdomundo.vila.Vilas.de(p.server);
        vilas.subir(p, vilas.doJogador(p), Race.ANAO);
        abrirMarco(p);
    }

    /** De frente para o construtor, para ver o esquadro na mao. */
    static void verConstrutor(ServerPlayer p) {
        for (var r : p.serverLevel().getEntitiesOfClass(com.povosdomundo.entity.RaceVillager.class, p.getBoundingBox().inflate(48.0D), r -> r.isInvulnerable())) {
            r.setNoAi(true);
            r.moveTo(VX + 3.5D, chaoDaVila(p, 3, 4).getY() + 1.0D, VZ + 4.5D, 180.0F, 0.0F);
            r.setYBodyRot(180.0F);
            r.setYHeadRot(180.0F);
            p.teleportTo(p.serverLevel(), VX + 3.5D, r.getY(), VZ + 1.8D, 0.0F, 12.0F);
        }
    }

    static void obraComEsquadro(ServerPlayer p) {
        contratarObra(p);
        adiantarObra(p);
    }

    /** Quatro casas, tres com gente: uma vila pequena vista de cima do Marco. */
    static void vilaComMoradores(ServerPlayer p) {
        p.closeContainer();
        var vilas = com.povosdomundo.vila.Vilas.de(p.server);
        vilas.esquecer(p.getUUID());
        for (int i = 0; i < 4; i++) p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(64));
        BlockPos m = chaoDaVila(p, 0, -100).above();
        p.serverLevel().setBlockAndUpdate(m, com.povosdomundo.vila.MarcoBlock.MARCO.get().defaultBlockState());
        vilas.fundar(p, m);
        var v = vilas.doJogador(p);
        com.povosdomundo.vila.Construcao[] casas = {com.povosdomundo.vila.Construcao.TOCA, com.povosdomundo.vila.Construcao.CASA_PEDRA, com.povosdomundo.vila.Construcao.TENDA_FAMILIA, com.povosdomundo.vila.Construcao.CASA_1,
                com.povosdomundo.vila.Construcao.CASA_3};
        int[][] onde = {{12, 2}, {-8, 6}, {-24, 2}, {-28, 22}, {8, 24}};
        Race[] quem = {Race.GOBLIN, Race.ANAO, Race.ORC, Race.ELFO, null};
        for (int i = 0; i < casas.length; i++) {
            var o = com.povosdomundo.vila.Construtor.ergueNaVila(p.serverLevel(), v, casas[i], m.offset(onde[i][0], -1, onde[i][1]), 0);
            if (quem[i] == null) continue;
            com.povosdomundo.reputacao.Reputacao.gravar(p, quem[i], 100, false);
            com.povosdomundo.vila.Moradores.chamar(p, v, o, quem[i]);
            var morador = com.povosdomundo.vila.Moradores.em(p.serverLevel(), o);
            if (morador == null) continue;
            morador.setNoAi(true);
            morador.setCustomNameVisible(true);      // no jogo o nome so aparece ao olhar para ele
            morador.moveTo(m.getX() - 4.0D + i * 2.6D, m.getY(), m.getZ() + 1.5D, 180.0F, 0.0F);
            morador.setYBodyRot(180.0F);
            morador.setYHeadRot(180.0F);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.setNoGravity(false);
        p.teleportTo(p.serverLevel(), VX + 0.5D, m.getY(), VZ - 107.0D, 0.0F, 2.0F);
    }

    /** Tudo o que o construtor de um povo faz, em duas fileiras. */
    static void galeria(ServerPlayer p, Race povo) {
        p.closeContainer();
        p.setGameMode(GameType.SPECTATOR);
        int fila = 200 + povo.ordinal() * 100, x = 0, i = 0;
        for (var c : com.povosdomundo.vila.Construcao.de(povo)) {
            var planta = com.povosdomundo.vila.Planta.de(c, 0);
            com.povosdomundo.vila.Construtor.erguerJa(p.serverLevel(), c, chaoDaVila(p, x - 32, fila + i % 2 * 26), 0);
            if (i++ % 2 == 1) x += 22;
        }
        p.teleportTo(p.serverLevel(), VX - 2.0D, chaoDaVila(p, 0, fila - 20).getY() + 24.0D, VZ + fila - 24.0D, 0.0F, 34.0F);
    }

    private static final int TZ = Z + 1200;

    /** Uma taverna de cada vez, montada de frente para o jogador. dentro: a camera fica perto da porta, no salao. */
    static void taverna(ServerPlayer p, com.povosdomundo.taverna.Taverna t, boolean dentro) {
        p.closeContainer();
        ServerLevel mundo = p.serverLevel();
        int x = X + t.ordinal() * 80;
        for (int i = -3; i <= 4; i++) for (int j = -3; j <= 4; j++) mundo.getChunk((x >> 4) + i, (TZ >> 4) + j);
        int y = mundo.getHeightmapPos(Heightmap.Types.WORLD_SURFACE, new BlockPos(x - 12, 0, TZ - 12)).getY();
        p.setGameMode(GameType.SPECTATOR);
        if (!dentro) {
            var fonte = p.server.createCommandSourceStack().withLevel(mundo).withPosition(new net.minecraft.world.phys.Vec3(x, y, TZ));
            p.server.getCommands().performPrefixedCommand(fonte, "place template povosdomundo:taverna/" + t.id + " " + x + " " + (y - 2) + " " + TZ);
            p.teleportTo(mundo, x - 5.0D, y + 9.0D, TZ - 13.0D, -38.0F, 18.0F);
            return;
        }
        p.teleportTo(mundo, x + 6.0D, y + 1.6D, TZ + 6.6D, -28.0F, 12.0F);
    }

    /** A tela de quem e Aliado de um dos povos da casa. */
    static void telaDaTaverna(ServerPlayer p, com.povosdomundo.taverna.Taverna t) {
        for (Race r : t.povos) com.povosdomundo.reputacao.Reputacao.gravar(p, r, r == t.povos.get(2) ? 40 : 95, false);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(40));
        p.serverLevel().getEntitiesOfClass(RaceWarrior.class, p.getBoundingBox().inflate(16.0D), w -> w.taverna() == t).stream().findFirst().ifPresent(w -> com.povosdomundo.taverna.Tavernas.abrir(p, w));
    }

    /** O quadro com o caminho, como num mundo com tavernas (o das fotos e plano e nao tem). */
    static void quadroComCaminho(ServerPlayer p) {
        var dados = new net.minecraft.nbt.CompoundTag();
        dados.putString("Povo", "ORC");
        dados.put("Quadro", net.minecraft.nbt.NbtUtils.writeBlockPos(p.blockPosition()));
        var g = com.povosdomundo.reputacao.Contratados.escrever(p, com.povosdomundo.taverna.Taverna.PRESA_ESCAMA);
        for (var t : g.getList("Classes", 10)) {
            var onde = new net.minecraft.nbt.CompoundTag();
            var c = (net.minecraft.nbt.CompoundTag) t;
            boolean orc = c.getInt("Classe") == com.povosdomundo.entity.WarriorType.ORC_BERSERKER.ordinal();
            onde.putInt("Qual", orc ? com.povosdomundo.taverna.Taverna.SEM_BANDEIRA.ordinal() : -1);
            onde.putInt("Longe", 380);
            onde.putString("Direcao", "ne");
            c.put("Onde", onde);
        }
        dados.put("Guerreiros", g);
        com.povosdomundo.reputacao.Rede.quadro(p, dados);
    }

    static void contratados(ServerPlayer p) {
        p.closeContainer();
        p.teleportTo(p.serverLevel(), X + 0.5D, p.getY(), Z - 14.0D, 180.0F, 12.0F);
        com.povosdomundo.reputacao.Contratados.contratar(p, Race.ORC, com.povosdomundo.entity.WarriorType.ORC_GUERREIRO);
        com.povosdomundo.reputacao.Contratados.contratar(p, Race.ORC, com.povosdomundo.entity.WarriorType.ORC_BERSERKER);
        double lado = -1.3D;
        for (RaceWarrior w : com.povosdomundo.reputacao.Contratados.de(p)) {
            w.setNoAi(true);
            w.setCustomNameVisible(true);
            w.moveTo(X + 0.5D + lado, p.getY(), Z - 18.0D, 0.0F, 0.0F);
            w.setYBodyRot(0.0F);
            w.setYHeadRot(0.0F);
            lado = 1.3D;
        }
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

    /** A casa do Colecionador, com a porta para o norte. */
    static void casaDoColecionador(ServerPlayer p, double x, double y, double z, float giro, float olhar) {
        int chao = limpar(p, 6000L) - 1;
        canto = new BlockPos(X - 8, chao, Z - 8);
        ServerLevel m = p.serverLevel();
        m.getStructureManager().getOrCreate(new net.minecraft.resources.ResourceLocation("povosdomundo", "colecionador/casa"))
                .placeInWorld(m, canto, canto, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), m.getRandom(), 2);
        verCasa(p, x, y, z, giro, olhar);
    }

    /** Camera nas coordenadas da planta (tools/arte/colecionador.py). */
    static void verCasa(ServerPlayer p, double x, double y, double z, float giro, float olhar) {
        p.teleportTo(p.serverLevel(), canto.getX() + x, canto.getY() + y, canto.getZ() + z, giro, olhar);
    }

    private static BlockPos canto = BlockPos.ZERO;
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

    private static final List<net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item>> FERRAMENTAS = List.of(
            com.povosdomundo.ferramentas.Ferramentas.BONECO, com.povosdomundo.ferramentas.Ferramentas.PICARETA, com.povosdomundo.ferramentas.Ferramentas.ARPAO, com.povosdomundo.ferramentas.Ferramentas.MARRETA,
            com.povosdomundo.ferramentas.Ferramentas.SEMENTE, com.povosdomundo.ferramentas.Ferramentas.BOLEADEIRA, com.povosdomundo.ferramentas.Ferramentas.PA, com.povosdomundo.ferramentas.Ferramentas.ARPEU);

    /** Limpa a cena das ferramentas: um terreno proprio, para as paredes nao ficarem no caminho das outras fotos. */
    private static int oficina(ServerPlayer p) {
        limpar(p, 6000L);
        ServerLevel m = p.serverLevel();
        for (int dx = -1; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) m.getChunk((XF >> 4) + dx, (Z >> 4) + dz);
        int y = m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, XF - 12, Z - 12);
        for (BlockPos q : BlockPos.betweenClosed(XF - 10, y, Z - 4, XF + 10, y + 9, Z + 12)) m.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        for (var e : m.getEntities(p, new AABB(XF - 40, y - 4, Z - 40, XF + 40, y + 30, Z + 40))) e.discard();
        return y;
    }

    private static final int XF = X - 200, XI = X - 420;

    /** A Casco-Ilha andando para o sul, vista de lado. */
    static void ilha(ServerPlayer p) {
        limpar(p, 5000L);
        ServerLevel m = p.serverLevel();
        p.setGameMode(GameType.SPECTATOR);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 3; dz++) m.getChunk((XI >> 4) + dx, (Z >> 4) + dz);
        int y = m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, XI, Z);
        for (var e : m.getEntities(p, new AABB(XI - 60, y - 4, Z - 60, XI + 60, y + 40, Z + 60))) e.discard();
        var ilha = ModEntities.CASCO_ILHA.get().create(m);
        ilha.moveTo(XI + 0.5D, y, Z - 10.5D, 0.0F, 0.0F);
        m.addFreshEntity(ilha);
        ilha.andar(0.0F);
        p.teleportTo(m, XI + 19.5D, y + 6.5D, Z + 7.5D, 132.0F, 4.0F);
    }

    /** Procurada na hora: o pedaco do mundo pode ter sido guardado e carregado de novo desde que ela nasceu. */
    private static com.povosdomundo.mata.CascoIlha ilha(ServerLevel m) {
        return m.getEntitiesOfClass(com.povosdomundo.mata.CascoIlha.class, new AABB(XI - 80, -64, Z - 80, XI + 80, 300, Z + 80)).get(0);
    }

    static void ilhaDeFrente(ServerPlayer p) {
        p.teleportTo(p.serverLevel(), ilha(p.serverLevel()).getX() + 5.5D, ilha(p.serverLevel()).getY() + 1.0D, ilha(p.serverLevel()).getZ() + 17.0D, 158.0F, -8.0F);
    }

    /** No chao, colado nos cipos de tras. */
    static void ilhaSubir(ServerPlayer p) {
        p.setGameMode(GameType.CREATIVE);
        p.getAbilities().flying = false;
        p.onUpdateAbilities();
        p.teleportTo(p.serverLevel(), ilha(p.serverLevel()).getX(), ilha(p.serverLevel()).getY(), ilha(p.serverLevel()).getZ() - 8.2D, 0.0F, 0.0F);
    }

    private static final int XL = X - 640;

    private static int palco(ServerPlayer p, long hora) {
        limpar(p, hora);
        ServerLevel m = p.serverLevel();
        p.setGameMode(GameType.SPECTATOR);
        for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) m.getChunk((XL >> 4) + dx, (Z >> 4) + dz);
        int y = m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, XL, Z);
        for (var e : m.getEntities(p, new AABB(XL - 50, y - 4, Z - 50, XL + 50, y + 40, Z + 50))) e.discard();
        return y;
    }

    static void curupira(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        for (int i = 0; i < 2; i++) {
            var c = ModEntities.CURUPIRA.get().create(m);
            float giro = i == 0 ? 150.0F : 20.0F;
            c.moveTo(XL - 0.6D + i * 2.2D, y, Z + 0.5D, giro, 0.0F);
            c.setYBodyRot(giro);
            c.setYHeadRot(giro);
            c.setNoAi(true);
            m.addFreshEntity(c);
        }
        p.teleportTo(m, XL + 0.8D, y + 0.6D, Z - 3.6D, 0.0F, 12.0F);
    }

    static void curupiraCostas(ServerPlayer p) {
        int y = p.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, XL, Z);
        p.teleportTo(p.serverLevel(), XL + 3.4D, y + 1.2D, Z - 2.6D, 50.0F, 28.0F);
        for (int i = 0; i < 9; i++) com.povosdomundo.mata.Caca.pegada(p.serverLevel(), XL + 2.6D - i * 0.55D, y, Z - 1.0D + (i % 2) * 0.32D, 90.0F);
    }

    static void boitata(ServerPlayer p) {
        int y = palco(p, 18000L);
        ServerLevel m = p.serverLevel();
        var c = ModEntities.BOITATA.get().create(m);
        c.moveTo(XL + 0.5D, y, Z + 6.5D, 90.0F, 0.0F);
        c.setPersistenceRequired();
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        m.addFreshEntity(c);
        p.teleportTo(m, XL + 0.5D, y + 3.0D, Z - 5.0D, 0.0F, 18.0F);
    }

    private static <T extends net.minecraft.world.entity.Mob> T parado(ServerLevel m, net.minecraft.world.entity.EntityType<T> tipo, double x, double y, double z, float giro) {
        T e = tipo.create(m);
        e.moveTo(x, y, z, giro, 0.0F);
        e.setYBodyRot(giro);
        e.setYHeadRot(giro);
        e.setNoAi(true);
        m.addFreshEntity(e);
        return e;
    }

    /** Circulo de adultos em volta do bezerro, o maior na frente. */
    static void manada(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        parado(m, ModEntities.AUROQUE.get(), XL + 0.5D, y, Z + 8.0D, 180.0F).setBaby(true);
        for (int i = 0; i < 4; i++) {
            double g = Math.toRadians(20 + i * 90);
            var a = parado(m, ModEntities.AUROQUE.get(), XL + 0.5D + Math.cos(g) * 4.2D, y, Z + 8.0D + Math.sin(g) * 4.2D, 20.0F + i * 90.0F - 90.0F);
            a.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(52.0D + i * 5);
        }
        var maior = parado(m, ModEntities.AUROQUE.get(), XL - 1.2D, y, Z + 0.5D, 195.0F);
        maior.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(75.0D);
        p.teleportTo(m, XL + 1.8D, y + 1.8D, Z - 5.0D, 5.0F, 14.0F);
    }

    static void lebres(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        parado(m, ModEntities.LEBRE_GALHADA.get(), XL - 0.4D, y, Z + 0.5D, 140.0F);
        parado(m, ModEntities.LEBRE_GALHADA.get(), XL + 1.6D, y, Z + 0.9D, 60.0F);
        p.teleportTo(m, XL + 0.6D, y + 0.1D, Z - 1.9D, 0.0F, 24.0F);
    }

    static void capivaras(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        for (int i = 0; i < 3; i++) parado(m, ModEntities.CAPIVARA.get(), XL - 1.6D + i * 2.0D, y, Z + 1.0D + (i % 2) * 1.2D, 150.0F + i * 40.0F).setBaby(i == 2);
        p.teleportTo(m, XL + 0.6D, y + 0.3D, Z - 2.8D, 0.0F, 16.0F);
    }

    static void lacos(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        var l = com.povosdomundo.fera.Feras.LACO.get().defaultBlockState();
        m.setBlock(new BlockPos(XL - 1, y, Z), l, 3);
        ((com.povosdomundo.fera.LacoBlock.Laco) m.getBlockEntity(new BlockPos(XL - 1, y, Z))).trocar(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_CARROT));
        m.setBlock(new BlockPos(XL + 1, y, Z), l.setValue(com.povosdomundo.fera.LacoBlock.ARMADO, false), 3);
        p.teleportTo(m, XL + 0.5D, y + 0.1D, Z - 1.6D, 0.0F, 38.0F);
    }

    static void mochilaDeCaca(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        p.getInventory().clearContent();
        for (var i : com.povosdomundo.fera.Feras.ITENS.getEntries()) p.getInventory().add(new net.minecraft.world.item.ItemStack(i.get()));
        p.teleportTo(m, XL + 0.5D, y, Z, 0.0F, 10.0F);
    }

    /** Os cinco estagios lado a lado. */
    static void devoradores(ServerPlayer p) {
        int y = palco(p, 5000L);
        double x = XL + 6.0D;
        for (int e = 1; e <= 5; e++) {
            var d = parado(p.serverLevel(), ModEntities.DEVORADOR.get(), x, y, Z + 1.5D + e * 0.5D, 170.0F);
            d.estagio(e);
            x -= 1.1D + e * 0.72D;
        }
        p.teleportTo(p.serverLevel(), XL - 0.5D, y + 2.2D, Z - 6.0D, 0.0F, 14.0F);
    }

    static void devoradorSuga(ServerPlayer p) {
        int y = palco(p, 5000L);
        ServerLevel m = p.serverLevel();
        var d = ModEntities.DEVORADOR.get().create(m);
        d.estagio(5);
        d.moveTo(XL + 0.5D, y, Z + 7.0D, 180.0F, 0.0F);
        m.addFreshEntity(d);
        for (int i = 0; i < 3; i++) {
            var porco = net.minecraft.world.entity.EntityType.PIG.create(m);
            porco.moveTo(XL - 2.0D + i * 2.5D, y, Z - 0.5D, 0.0F, 0.0F);
            m.addFreshEntity(porco);
        }
        p.teleportTo(m, XL - 5.5D, y + 1.6D, Z - 0.5D, -40.0F, 8.0F);
        d.comecarASugar();
    }

    static void feraDeContrato(ServerPlayer p) {
        int y = palco(p, 13500L);
        ServerLevel m = p.serverLevel();
        p.teleportTo(m, XL + 0.5D, y + 1.6D, Z - 7.0D, 0.0F, 6.0F);
        var c = com.povosdomundo.contrato.Contratos.surgir(p, com.povosdomundo.contrato.Contrato.RASGA_MONTE, new BlockPos(XL, y, Z + 1));
        if (c != null) c.setNoAi(true);
    }

    /** Uma fera de contrato de cada vez, para ver o corpo inteiro. */
    static void feraDeDia(ServerPlayer p, com.povosdomundo.contrato.Contrato qual) {
        fera(p, qual, 6000L, 155.0F);
    }

    static void fera(ServerPlayer p, com.povosdomundo.contrato.Contrato qual, long hora, float giro) {
        int y = palco(p, hora);
        ServerLevel m = p.serverLevel();
        double longe = switch (qual) {
            case RAIZ_NEGRA, RASGA_MONTE -> 7.5D;
            case CONDE -> 4.4D;
            default -> 4.9D;
        };
        p.teleportTo(m, XL + 0.5D, y + 1.0D, Z - longe, 0.0F, 3.0F);
        var c = com.povosdomundo.contrato.Contratos.surgir(p, qual, new BlockPos(XL, y, Z + 1));
        if (c == null) return;
        c.setNoAi(true);
        c.setYRot(giro);
        c.setYBodyRot(giro);
        c.setYHeadRot(giro + 10.0F);
    }

    static void cartazes(ServerPlayer p) {
        p.getInventory().clearContent();
        for (var c : com.povosdomundo.contrato.Contrato.values()) p.getInventory().add(com.povosdomundo.contrato.CartazItem.de(c));
    }

    static void rivalVolta(ServerPlayer p) {
        palco(p, 6000L);
        var r = com.povosdomundo.rival.Rivais.criar(p, com.povosdomundo.entity.WarriorType.ORC_GUERREIRO, 3);
        r.putInt("Mortes", 3);
        r.putInt("Cicatrizes", 1);
        r.putString("Apelido", "fogo");
        r.putString("Fala", "fogo");
        var w = com.povosdomundo.rival.Rivais.emboscar(p);
        if (w == null) return;
        w.setNoAi(true);
        p.teleportTo(p.serverLevel(), w.getX(), w.getY(), w.getZ() - 4.6D, 0.0F, 2.0F);
        int lado = 0;
        for (var e : p.serverLevel().getEntitiesOfClass(com.povosdomundo.entity.RaceWarrior.class, w.getBoundingBox().inflate(12.0D), o -> o != w)) {
            e.setNoAi(true);
            e.moveTo(w.getX() + (lado++ == 0 ? 2.4D : -2.4D), w.getY(), w.getZ() + 1.5D, 180.0F, 0.0F);
        }
        w.setYRot(180.0F);
        w.setYBodyRot(180.0F);
        w.setYHeadRot(180.0F);
    }

    /** Os quatro tipos de cicatriz, em povos diferentes, e um com todas. */
    static void rivalMarcas(ServerPlayer p) {
        com.povosdomundo.rival.Rivais.esquecer(p);
        int y = palco(p, 6000L);
        var tipos = new com.povosdomundo.entity.WarriorType[] {com.povosdomundo.entity.WarriorType.ORC_BERSERKER, com.povosdomundo.entity.WarriorType.ELFO_DUELISTA, com.povosdomundo.entity.WarriorType.LIZARDFOLK_CACADOR,
                com.povosdomundo.entity.WarriorType.EXILADO_VINDICANTE, com.povosdomundo.entity.WarriorType.GOBLIN_BRUTO};
        for (int i = 0; i < tipos.length; i++) {
            var w = ModEntities.WARRIORS.get(tipos[i]).get().create(p.serverLevel());
            w.setNoAi(true);
            w.moveTo(XL - 4.0D + i * 2.0D, y, Z + 0.5D, 180.0F, 0.0F);
            w.setYBodyRot(180.0F);
            w.setYHeadRot(180.0F);
            p.serverLevel().addFreshEntity(w);
        }
        p.teleportTo(p.serverLevel(), XL, y + 0.3D, Z - 3.6D, 0.0F, 5.0F);
    }

    /** Depois que a cena carrega: as marcas nao ficam gravadas no mundo. */
    static void rivalPintar(ServerPlayer p) {
        for (var w : p.serverLevel().getEntitiesOfClass(com.povosdomundo.entity.RaceWarrior.class, p.getBoundingBox().inflate(20.0D))) {
            w.marcas(switch (w.warrior()) {
                case ORC_BERSERKER -> 1;
                case ELFO_DUELISTA -> 2;
                case LIZARDFOLK_CACADOR -> 4;
                case EXILADO_VINDICANTE -> 8;
                default -> 15;
            });
        }
    }

    /** As quatro fases da mesa e as comidas todas na mochila. */
    static void cozinha(ServerPlayer p) {
        int y = palco(p, 6000L);
        ServerLevel m = p.serverLevel();
        for (int i = 0; i < 4; i++) {
            BlockPos b = new BlockPos(XL + 2 - i * 2 + (i > 1 ? 1 : 0), y, Z);
            m.setBlock(b, com.povosdomundo.cozinha.Cozinha.BANQUETE.get().defaultBlockState().setValue(com.povosdomundo.cozinha.BanqueteBlock.PORCOES, 8 - i * 2), 3);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        for (var i : com.povosdomundo.cozinha.Cozinha.ITENS.getEntries()) p.getInventory().add(new ItemStack(i.get()));
        p.teleportTo(m, XL + 0.2D, y, Z - 2.0D, 0.0F, 32.0F);
    }

    /** Bichos de habitat: os sete lado a lado, com as duas cores de cada um. O tatu do fundo esta fechado. */
    static void bichos(ServerPlayer p) {
        int y = palco(p, 6000L);
        ServerLevel m = p.serverLevel();
        double[] onde = {4.6D, 3.0D, 1.6D, 0.4D, -0.8D, -2.4D, -4.2D};
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) {
            if (e.enfeite || e.ordinal() >= onde.length) continue;
            for (int fila = 0; fila < 2; fila++) {
                var b = e.tipo.get().create(m);
                for (int i = 0; i < 64 && Math.floorMod(b.getUUID().hashCode(), 2) != fila; i++) b.setUUID(java.util.UUID.randomUUID());
                float giro = e == com.povosdomundo.bicho.Bichos.Especie.CARANGUEJO ? 270.0F : 200.0F - fila * 50.0F;
                b.moveTo(XL + onde[e.ordinal()], y, Z + fila * 1.8D, giro, 0.0F);
                b.setYBodyRot(giro);
                b.setYHeadRot(giro);
                b.setNoAi(true);
                m.addFreshEntity(b);
            }
        }
        p.teleportTo(m, XL + 0.2D, y + 0.6D, Z - 4.4D, 0.0F, 16.0F);
    }

    /** Soltos num cercado com um laguinho, cada um cuidando da vida. */
    static void bichosSoltos(ServerPlayer p) {
        int y = palco(p, 6000L);
        ServerLevel m = p.serverLevel();
        int cx = (int) XL, cz = Z + 3;
        for (int dx = -7; dx <= 7; dx++) for (int dz = -5; dz <= 5; dz++) {
            BlockPos chao = new BlockPos(cx + dx, y - 1, cz + dz);
            boolean borda = Math.abs(dx) == 7 || Math.abs(dz) == 5, lago = dx < -1 && dx > -7 && Math.abs(dz) < 4;
            m.setBlock(chao.below(), Blocks.SAND.defaultBlockState(), 2);
            m.setBlock(chao, (lago ? Blocks.WATER : Blocks.SMOOTH_SANDSTONE).defaultBlockState(), 2);
            if (borda) for (int h = 1; h <= 2; h++) m.setBlock(chao.above(h), Blocks.BARRIER.defaultBlockState(), 2);
        }
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) for (int i = 0; i < 2; i++) {
            if (e.praga() || e.enfeite || e.ordinal() > 6) continue;
            boolean nada = e == com.povosdomundo.bicho.Bichos.Especie.MARRECO || e == com.povosdomundo.bicho.Bichos.Especie.PINGUIM;
            var b = e.tipo.get().create(m);
            b.moveTo(cx + (nada ? -4.0D + i : 1.0D + e.ordinal() * 0.9D), y, cz - 2.0D + i * 3.0D, i * 120.0F, 0.0F);
            m.addFreshEntity(b);
        }
        p.teleportTo(m, cx, y + 2.2D, Z - 3.5D, 0.0F, 32.0F);
    }

    /** O tatu do fundo se fecha de susto e abre sozinho em cinco segundos. */
    static void tatuBola(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        for (var b : m.getEntitiesOfClass(com.povosdomundo.bicho.Bichinho.class, new AABB(XL - 8, -64, Z + 1, XL + 8, 300, Z + 4))) {
            if (b.especie() == com.povosdomundo.bicho.Bichos.Especie.TATU) b.hurt(m.damageSources().mobAttack(b), 0.5F);
        }
    }

    static void bichosDePerto(ServerPlayer p, double x) {
        p.teleportTo(p.serverLevel(), XL + x, p.getY(), Z - 2.4D, 0.0F, 26.0F);
    }

    /** Um goblin mercador e dobroes espalhados na frente dele. */
    static void moeda(ServerPlayer p) {
        int y = palco(p, 6000L);
        ServerLevel m = p.serverLevel();
        var goblin = ModEntities.GOBLIN.get().create(m);
        goblin.moveTo(XL + 0.5D, y, Z + 1.0D, 180.0F, 0.0F);
        goblin.setYBodyRot(180.0F);
        goblin.setYHeadRot(180.0F);
        goblin.setNoAi(true);
        m.addFreshEntity(goblin);
        for (int i = 0; i < 9; i++) {
            var solta = new net.minecraft.world.entity.item.ItemEntity(m, XL - 1.6D + i * 0.5D, y + 0.1D, Z - 0.6D - (i % 3) * 0.4D, com.povosdomundo.moeda.Moedas.dobroes(i % 4 == 0 ? 40 : 1), 0.0D, 0.0D, 0.0D);
            solta.setNeverPickUp();
            m.addFreshEntity(solta);
        }
        p.setGameMode(GameType.SURVIVAL);
        p.getInventory().clearContent();
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(64));
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(23));
        p.getInventory().add(new ItemStack(net.minecraft.world.item.Items.ROTTEN_FLESH, 40));
        com.povosdomundo.reputacao.Reputacao.gravar(p, Race.GOBLIN, 0, false);
        p.teleportTo(m, XL + 0.5D, y, Z - 3.0D, 0.0F, 24.0F);
    }

    static void moedaLoja(ServerPlayer p) {
        for (var g : p.serverLevel().getEntitiesOfClass(com.povosdomundo.entity.RaceVillager.class, p.getBoundingBox().inflate(8.0D))) {
            g.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            return;
        }
    }

    static void boitataDePerto(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        var c = m.getEntitiesOfClass(com.povosdomundo.mata.Boitata.class, new AABB(XL - 80, -64, Z - 80, XL + 80, 300, Z + 80)).get(0);
        var f = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, c.getYRot());
        var onde = c.position().add(f.scale(7.5D)).add(-f.z * 3.5D, 1.6D, f.x * 3.5D);
        var olha = c.position().subtract(onde);
        p.teleportTo(m, onde.x, onde.y, onde.z, (float) Math.toDegrees(Math.atan2(olha.z, olha.x)) - 90.0F, 14.0F);
    }

    static void boitataDeLonge(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        var c = m.getEntitiesOfClass(com.povosdomundo.mata.Boitata.class, new AABB(XL - 80, -64, Z - 80, XL + 80, 300, Z + 80)).get(0);
        p.teleportTo(m, c.getX(), c.getY() + 3.0D, c.getZ() - 44.0D, 0.0F, 2.0F);
    }

    static void tochas(ServerPlayer p) {
        int y = palco(p, 18000L);
        ServerLevel m = p.serverLevel();
        var t = com.povosdomundo.mata.Mata.TOCHA.get().defaultBlockState();
        for (int x = -3; x <= 3; x++) for (int h = 0; h < 4; h++) m.setBlock(new BlockPos(XL + x, y + h, Z + 3), net.minecraft.world.level.block.Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), 3);
        m.setBlock(new BlockPos(XL - 1, y + 1, Z + 2), t.setValue(com.povosdomundo.mata.TochaBlock.FACE, net.minecraft.core.Direction.NORTH), 3);
        m.setBlock(new BlockPos(XL + 1, y, Z + 1), t, 3);
        p.teleportTo(m, XL + 0.5D, y + 0.2D, Z - 2.0D, 0.0F, 6.0F);
    }

    static void ilhaAlto(ServerPlayer p) {
        net.minecraft.world.phys.Vec3 v = ilha(p.serverLevel()).noMundo(new net.minecraft.world.phys.Vec3(1.6D, com.povosdomundo.mata.CascoIlha.TOPO + 0.1D, -2.6D));
        p.teleportTo(p.serverLevel(), v.x, v.y, v.z, 20.0F, 8.0F);
    }

    /** O mesmo lobo duas vezes: normal e depois do fruto. */
    static void montariaGrande(ServerPlayer p) {
        ServerLevel m = p.serverLevel();
        p.setGameMode(GameType.SPECTATOR);
        ilha(p.serverLevel()).discard();
        int y = m.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, XI, Z);
        for (int i = 0; i < 2; i++) {
            var lobo = ModEntities.LOBO_GIGANTE.get().create(m);
            lobo.moveTo(XI - 1.0D + i * 3.4D, y, Z + 0.5D, 180.0F, 0.0F);
            lobo.setYBodyRot(180.0F);
            lobo.setYHeadRot(180.0F);
            lobo.setNoAi(true);
            lobo.setTamed(true);
            lobo.setOwnerUUID(p.getUUID());
            m.addFreshEntity(lobo);
            if (i == 1) com.povosdomundo.mata.FrutoItem.dar(m, p, lobo);
        }
        p.teleportTo(m, XI + 1.0D, y + 1.0D, Z - 5.5D, 0.0F, 8.0F);
    }

    static void medir(String quando) {
        var p = net.minecraft.client.Minecraft.getInstance().player;
        for (var e : net.minecraft.client.Minecraft.getInstance().level.entitiesForRendering()) {
            if (e instanceof com.povosdomundo.mata.CascoIlha c) com.mojang.logging.LogUtils.getLogger().info("Casco-Ilha, {}: jogador {} acima do chao dela e {} do meio, ela em z {}", quando, p.getY() - c.getY(), p.position().subtract(c.position()).horizontalDistance(), c.getZ());
            if (e instanceof com.povosdomundo.mata.CascoIlha c && p.getY() - c.getY() > 10.0D) net.minecraft.client.Minecraft.getInstance().options.keyUp.setDown(false);
        }
    }

    static void ferramentas(ServerPlayer p) {
        int y = oficina(p);
        ServerLevel m = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(XF - 3, y, Z + 1, XF + 4, y + 3, Z + 1)) m.setBlock(q, Blocks.DEEPSLATE_BRICKS.defaultBlockState(), 2);
        for (int i = 0; i < 8; i++) {
            var q = new net.minecraft.world.entity.decoration.ItemFrame(m, new BlockPos(XF + 2 - i % 4, y + 2 - i / 4, Z), net.minecraft.core.Direction.NORTH);
            q.setItem(new ItemStack(FERRAMENTAS.get(i).get()), false);
            q.setInvisible(true);
            m.addFreshEntity(q);
        }
        p.teleportTo(m, XF + 1.0D, y + 0.4D, Z - 0.9D, 0.0F, 0.0F);
    }

    static void boneco(ServerPlayer p) {
        int y = oficina(p);
        ServerLevel m = p.serverLevel();
        var b = ModEntities.BONECO_SUCATA.get().create(m);
        b.moveTo(XF + 0.5D, y, Z + 0.5D, 165.0F, 0.0F);
        b.setYBodyRot(165.0F);
        b.setYHeadRot(170.0F);
        m.addFreshEntity(b);
        for (int i = 0; i < 4; i++) {
            Mob z = EntityType.HUSK.create(m);
            double a = Math.PI * (0.05D + 0.3D * i);
            z.moveTo(XF + 0.5D + Math.cos(a) * 3.2D, y, Z + 0.8D + Math.sin(a) * 2.6D, 0.0F, 0.0F);
            z.setNoAi(true);
            float giro = (float) Math.toDegrees(Math.atan2(-(b.getX() - z.getX()), b.getZ() - z.getZ()));
            z.setYRot(giro);
            z.setYBodyRot(giro);
            z.setYHeadRot(giro);
            m.addFreshEntity(z);
        }
        p.teleportTo(m, XF + 0.5D, y + 0.2D, Z - 4.0D, 0.0F, 6.0F);
    }

    static void trepadeira(ServerPlayer p) {
        int y = oficina(p);
        ServerLevel m = p.serverLevel();
        var pedra = Blocks.STONE.defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(XF + 2, y, Z + 3, XF + 6, y + 6, Z + 5)) m.setBlock(q, pedra, 2);
        for (BlockPos q : BlockPos.betweenClosed(XF - 6, y, Z + 3, XF - 4, y + 3, Z + 5)) m.setBlock(q, pedra, 2);
        var muda = com.povosdomundo.ferramentas.Ferramentas.TREPADEIRA.get().defaultBlockState().setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RESTA, 11);
        for (int x : new int[]{3, 5}) m.setBlock(new BlockPos(XF + x, y, Z + 2), muda.setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RUMO, net.minecraft.core.Direction.SOUTH), 3);
        for (int z : new int[]{3, 4}) m.setBlock(new BlockPos(XF - 3, y + 3, Z + z), muda.setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RUMO, net.minecraft.core.Direction.EAST).setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.PONTE, true), 3);
        m.setBlock(new BlockPos(XF, y, Z - 1), com.povosdomundo.ferramentas.Ferramentas.COVA.get().defaultBlockState(), 3);
        p.teleportTo(m, XF + 0.5D, y + 2.6D, Z - 5.5D, 0.0F, 14.0F);
    }

    static void parede(ServerPlayer p) {
        int y = oficina(p);
        ServerLevel m = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(XF - 8, y, Z + 1, XF + 8, y + 7, Z + 7)) m.setBlock(q, Blocks.DEEPSLATE.defaultBlockState(), 2);
        Block[] tipos = {Blocks.DEEPSLATE_DIAMOND_ORE, Blocks.DEEPSLATE_IRON_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.DEEPSLATE_REDSTONE_ORE, Blocks.DEEPSLATE_EMERALD_ORE, Blocks.DEEPSLATE_LAPIS_ORE};
        int[][] onde = {{-3, 1, 3}, {-1, 4, 5}, {3, 2, 4}, {5, 4, 3}, {0, 1, 6}, {-5, 3, 4}};
        for (int i = 0; i < 6; i++) for (int k = 0; k < 4; k++) m.setBlock(new BlockPos(XF + onde[i][0] + (k & 1), y + onde[i][1] + (k >> 1), Z + onde[i][2]), tipos[i].defaultBlockState(), 2);
        p.teleportTo(m, XF + 0.5D, y + 0.6D, Z - 3.5D, 0.0F, -4.0F);
    }

    /** Um pedaco de Nether, para o eco achar o detrito no meio do quartzo e do ouro. */
    static void mina(ServerPlayer p) {
        parede(p);
        ServerLevel m = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(XF - 8, p.getBlockY(), Z + 1, XF + 8, p.getBlockY() + 7, Z + 7)) {
            Block b = m.getBlockState(q).getBlock();
            Block novo = b == Blocks.DEEPSLATE ? Blocks.NETHERRACK : b == Blocks.DEEPSLATE_DIAMOND_ORE || b == Blocks.DEEPSLATE_LAPIS_ORE ? Blocks.ANCIENT_DEBRIS
                    : b == Blocks.DEEPSLATE_GOLD_ORE ? Blocks.NETHER_GOLD_ORE : Blocks.NETHER_QUARTZ_ORE;
            m.setBlock(q, novo.defaultBlockState(), 2);
        }
    }

    static void corda(ServerPlayer p) {
        int y = oficina(p);
        ServerLevel m = p.serverLevel();
        for (BlockPos q : BlockPos.betweenClosed(XF - 3, y, Z + 8, XF + 3, y + 9, Z + 9)) m.setBlock(q, Blocks.DEEPSLATE_TILES.defaultBlockState(), 2);
        p.setGameMode(GameType.CREATIVE);
        p.getInventory().selected = 0;
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.povosdomundo.ferramentas.Ferramentas.ARPEU.get()));
        p.teleportTo(m, XF + 0.5D, y, Z - 8.5D, 8.0F, -18.0F);
    }

    static void itensDasFerramentas(ServerPlayer p) {
        p.stopUsingItem();
        p.getInventory().clearContent();
        p.setGameMode(GameType.SPECTATOR);
        SimpleContainer caixa = new SimpleContainer(27);
        for (int i = 0; i < 8; i++) caixa.setItem(9 + i, new ItemStack(FERRAMENTAS.get(i).get()));
        ItemStack mapa = new ItemStack(com.povosdomundo.ferramentas.Ferramentas.MAPA.get());
        com.povosdomundo.ferramentas.MapaCharadaItem.sortear(mapa, p.serverLevel(), p.blockPosition(), p.getRandom());
        caixa.setItem(17, mapa);
        p.openMenu(new SimpleMenuProvider((id, inv, quem) -> ChestMenu.threeRows(id, inv, caixa), Component.literal("Ferramentas dos povos")));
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
