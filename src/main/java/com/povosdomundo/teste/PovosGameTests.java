package com.povosdomundo.teste;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.BancadaCartasMenu;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.CartasConfig;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.monster.Javali;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/** Testes automaticos, rodados no GitHub com "gradlew runGameTestServer". Nao afetam o jogo normal. */
@GameTestHolder(PovosDoMundo.MOD_ID)
@PrefixGameTestTemplate(false)
public class PovosGameTests {

    private static final String VAZIO = "vazio";

    private static ItemStack espada(RaridadeArma r) {
        return Encaixes.comRaridade(new ItemStack(ModItems.ESPADA_ELFICA.get()), r);
    }

    private static CartaItem carta(TipoCarta t, NivelCarta n) {
        return Cartas.item(t, n);
    }

    private static double soma(ItemStack s, Attribute a) {
        return s.getAttributeModifiers(EquipmentSlot.MAINHAND).get(a).stream().mapToDouble(AttributeModifier::getAmount).sum();
    }

    private static void igual(GameTestHelper h, Object real, Object esperado, String oque) {
        if (!esperado.equals(real)) h.fail(oque + ": esperado " + esperado + ", veio " + real);
    }

    @GameTest(template = VAZIO)
    public static void encaixesPorRaridade(GameTestHelper h) {
        TipoCarta[] tres = {TipoCarta.JAVALI, TipoCarta.TROLL, TipoCarta.ELFO_DUELISTA, TipoCarta.CAMPEAO_ANAO};
        for (RaridadeArma r : RaridadeArma.values()) {
            ItemStack arma = espada(r);
            int entraram = 0;
            for (TipoCarta t : tres) {
                if (Encaixes.encaixar(arma, carta(t, t.campeao() ? NivelCarta.CAMPEAO : NivelCarta.COMUM)).aceita()) entraram++;
            }
            igual(h, entraram, r.ordinal(), "cartas aceitas em arma " + r);
        }
        igual(h, Encaixes.encaixar(new ItemStack(Items.STICK), carta(TipoCarta.JAVALI, NivelCarta.COMUM)).aceita(), false, "carta em graveto");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void mesmoAtributoNaoSoma(GameTestHelper h) {
        ItemStack arma = espada(RaridadeArma.LENDARIA);
        double base = soma(arma, Attributes.ATTACK_DAMAGE);
        Encaixes.encaixar(arma, carta(TipoCarta.JAVALI, NivelCarta.MEDIA));
        igual(h, soma(arma, Attributes.ATTACK_DAMAGE) - base, 1.5D, "bonus da carta media");
        igual(h, Encaixes.encaixar(arma, carta(TipoCarta.CROCODILO, NivelCarta.MEDIA)).aceita(), false, "segunda carta de dano igual");
        Encaixes.Resultado troca = Encaixes.encaixar(arma, carta(TipoCarta.CROCODILO, NivelCarta.LENDARIA));
        igual(h, troca.aceita(), true, "troca por carta melhor");
        igual(h, troca.devolvida().getItem(), carta(TipoCarta.JAVALI, NivelCarta.MEDIA), "carta devolvida");
        igual(h, soma(arma, Attributes.ATTACK_DAMAGE) - base, 3.0D, "bonus da carta lendaria");
        Encaixes.encaixar(arma, carta(TipoCarta.TROLL, NivelCarta.RARA));
        igual(h, soma(arma, Attributes.ARMOR), 2.0D, "armadura da carta rara");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void bancadaTemReceita(GameTestHelper h) {
        igual(h, h.getLevel().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, "bancada_cartas")).isPresent(),
                true, "receita da bancada");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void fusaoDeCartas(GameTestHelper h) {
        for (TipoCarta t : TipoCarta.values()) {
            if (t.campeao()) continue;
            for (int n = 0; n < 4; n++) {
                Player p = h.makeMockPlayer();
                p.getInventory().setItem(9, new ItemStack(carta(t, NivelCarta.values()[n]), 7));
                BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
                m.quickMoveStack(p, 8);                       // shift-clique: uma carta em cada espaco
                if (n == 3) {
                    igual(h, m.getSlot(0).hasItem(), false, "lendaria nao entra na fusao: " + t);
                    continue;
                }
                igual(h, p.getInventory().getItem(9).getCount(), 2, "cartas que sobraram de " + t);
                igual(h, m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).getItem().getItem(), carta(t, NivelCarta.values()[n + 1]), "fusao de " + t);
                m.quickMoveStack(p, BancadaCartasMenu.SLOT_FUNDIDA);
                igual(h, m.getSlot(0).hasItem() || m.getSlot(4).hasItem() || m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).hasItem(), false, "cartas gastas");
                igual(h, p.getInventory().countItem(carta(t, NivelCarta.values()[n + 1])), 1, "carta fundida no inventario");
            }
        }
        // cartas diferentes nao fundem
        Player p = h.makeMockPlayer();
        BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
        for (int i = 0; i < 5; i++) m.getSlot(i).set(new ItemStack(carta(i == 3 ? TipoCarta.TROLL : TipoCarta.JAVALI, NivelCarta.COMUM)));
        igual(h, m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).hasItem(), false, "fusao de cartas diferentes");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void retirarCarta(GameTestHelper h) {
        ItemStack arma = espada(RaridadeArma.EPICA);
        Encaixes.encaixar(arma, carta(TipoCarta.JAVALI, NivelCarta.COMUM));
        Encaixes.encaixar(arma, carta(TipoCarta.TROLL, NivelCarta.RARA));
        Player p = h.makeMockPlayer();
        BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
        m.getSlot(BancadaCartasMenu.SLOT_ARMA).set(arma);
        m.quickMoveStack(p, BancadaCartasMenu.SLOT_RETIRADA);
        igual(h, p.getInventory().countItem(carta(TipoCarta.TROLL, NivelCarta.RARA)), 1, "carta retirada");
        igual(h, m.getSlot(BancadaCartasMenu.SLOT_RETIRADA).getItem().getItem(), carta(TipoCarta.JAVALI, NivelCarta.COMUM), "proxima carta");
        ItemStack sobra = m.getSlot(BancadaCartasMenu.SLOT_ARMA).getItem();
        igual(h, Encaixes.cartas(sobra).size(), 1, "cartas que ficaram na arma");
        igual(h, Encaixes.raridade(sobra), RaridadeArma.EPICA, "raridade depois de retirar");
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "drops")
    public static void monstroDeixaCarta(GameTestHelper h) {
        double antes = CartasConfig.DROP_COMUM.get();
        CartasConfig.DROP_COMUM.set(1.0D);
        try {
            Javali j = h.spawn(ModEntities.JAVALI.get(), new BlockPos(2, 2, 2));
            AABB area = j.getBoundingBox().inflate(4.0D);
            j.hurt(h.getLevel().damageSources().playerAttack(h.makeMockPlayer()), 1000.0F);
            boolean caiu = h.getLevel().getEntitiesOfClass(ItemEntity.class, area).stream()
                    .anyMatch(e -> e.getItem().getItem() instanceof CartaItem c && c.tipo() == TipoCarta.JAVALI);
            igual(h, caiu, true, "carta do javali no chao");
        } finally {
            CartasConfig.DROP_COMUM.set(antes);
        }
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "flecha")
    public static void flechaUsaCartaDoArco(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        ItemStack arco = Encaixes.comRaridade(new ItemStack(ModItems.ARCO_ELFO.get()), RaridadeArma.RARA);
        Encaixes.encaixar(arco, carta(TipoCarta.ELFO_ARQUEIRO, NivelCarta.LENDARIA));
        p.setItemSlot(EquipmentSlot.MAINHAND, arco);
        Arrow f = new Arrow(h.getLevel(), p);
        Vec3 pos = h.absoluteVec(new Vec3(2.5D, 3.0D, 2.5D));
        f.setPos(pos.x, pos.y, pos.z);
        h.getLevel().addFreshEntity(f);
        Javali j = h.spawn(ModEntities.JAVALI.get(), new BlockPos(2, 2, 2));
        j.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        float vida = j.getHealth();
        j.hurt(h.getLevel().damageSources().arrow(f, p), 2.0F);
        igual(h, vida - j.getHealth(), 5.0F, "dano da flecha com carta lendaria");
        f.discard();
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "campeao", timeoutTicks = 60)
    public static void campeaoTemArmaRara(GameTestHelper h) {
        RaceChampion c = h.spawn(ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ANAO).get(), new BlockPos(2, 2, 2));
        h.runAfterDelay(20, () -> {
            igual(h, Encaixes.aceitaCartas(c.getMainHandItem()), true, "arma do campeao aceita cartas");
            igual(h, Encaixes.raridade(c.getMainHandItem()).encaixes() >= 1, true, "arma do campeao tem encaixe");
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ cidades (uma por vez)
    @GameTest(template = VAZIO, batch = "cidade_goblin", timeoutTicks = 400)
    public static void cidadeGoblin(GameTestHelper h) { cidade(h, "goblin", Race.GOBLIN, 1); }

    @GameTest(template = VAZIO, batch = "cidade_kobold", timeoutTicks = 400)
    public static void cidadeKobold(GameTestHelper h) { cidade(h, "kobold", Race.KOBOLD, 2); }

    @GameTest(template = VAZIO, batch = "cidade_lizardfolk", timeoutTicks = 400)
    public static void cidadeLizardfolk(GameTestHelper h) { cidade(h, "lizardfolk", Race.LIZARDFOLK, 3); }

    @GameTest(template = VAZIO, batch = "cidade_anao", timeoutTicks = 400)
    public static void cidadeAnao(GameTestHelper h) { cidade(h, "anao", Race.ANAO, 4); }

    @GameTest(template = VAZIO, batch = "cidade_elfos", timeoutTicks = 400)
    public static void cidadeElfos(GameTestHelper h) { cidade(h, "elfos", Race.ELFO, 5); }

    private static void cidade(GameTestHelper h, String nome, Race raca, int k) {
        ServerLevel level = h.getLevel();
        int cx = 1000 * k, cz = 3000;
        for (int x = (cx >> 4) - 8; x <= (cx >> 4) + 8; x++) {
            for (int z = (cz >> 4) - 8; z <= (cz >> 4) + 8; z++) {
                level.setChunkForced(x, z, true);
                level.getChunk(x, z);
            }
        }
        int solo = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz) - 1;
        h.runAfterDelay(20, () -> {
            var fonte = level.getServer().createCommandSourceStack().withLevel(level).withPosition(new Vec3(cx, solo + 1, cz));
            int ok = level.getServer().getCommands().performPrefixedCommand(fonte,
                    "place structure povosdomundo:cidade_" + nome + " " + cx + " " + (solo + 1) + " " + cz);
            igual(h, ok > 0, true, "comando /place da cidade " + nome);
        });
        // confere a altura logo depois de montar, antes de o Campeao sair andando e subir em algo
        h.runAfterDelay(26, () -> {
            var c = level.getEntitiesOfClass(RaceChampion.class, new AABB(cx - 128, solo - 10, cz - 128, cx + 128, solo + 60, cz + 128));
            igual(h, c.size(), 1, "campeoes ao montar a cidade " + nome);
            igual(h, c.get(0).blockPosition().getY(), solo + 1, "altura do chao da cidade " + nome);
        });
        h.runAfterDelay(140, () -> {
            AABB area = new AABB(cx - 128, solo - 10, cz - 128, cx + 128, solo + 60, cz + 128);
            var campeoes = level.getEntitiesOfClass(RaceChampion.class, area);
            igual(h, campeoes.size(), 1, "campeoes na cidade " + nome);
            long estrangeiros = level.getEntitiesOfClass(RaceVillager.class, area, v -> v.race() != raca).size();
            igual(h, estrangeiros, 3L, "2 presos e 1 mercador de fora em " + nome);
            for (int x = (cx >> 4) - 8; x <= (cx >> 4) + 8; x++) {
                for (int z = (cz >> 4) - 8; z <= (cz >> 4) + 8; z++) level.setChunkForced(x, z, false);
            }
            h.succeed();
        });
    }
}
