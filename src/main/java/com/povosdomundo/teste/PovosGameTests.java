package com.povosdomundo.teste;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.BancadaCartasMenu;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.Encaixes;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.RaridadeArma;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.reputacao.Companheiros;
import com.povosdomundo.reputacao.Contratados;
import com.povosdomundo.reputacao.Conversa;
import com.povosdomundo.reputacao.Missao;
import com.povosdomundo.reputacao.Nivel;
import com.povosdomundo.reputacao.QuadroBlock;
import com.povosdomundo.reputacao.Reputacao;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceVillager;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.entity.anim.Golpe;
import com.povosdomundo.entity.monster.Javali;
import com.povosdomundo.entity.monster.Troll;
import com.povosdomundo.entity.boss.BossDaArena;
import com.povosdomundo.entity.boss.Axe;
import com.povosdomundo.entity.boss.FlechaLunar;
import com.povosdomundo.entity.boss.Gancho;
import com.povosdomundo.entity.boss.EsferaGelo;
import com.povosdomundo.entity.boss.Lich;
import com.povosdomundo.entity.boss.LoneDruid;
import com.povosdomundo.entity.boss.Mirana;
import com.povosdomundo.entity.boss.UrsoEspiritual;
import com.povosdomundo.entity.boss.Pudge;
import com.povosdomundo.event.Atordoar;
import com.povosdomundo.lugares.Chegada;
import com.povosdomundo.lugares.Lugar;
import com.povosdomundo.invocador.AltarPovosBlock;
import com.povosdomundo.invocador.EspiritoForja;
import com.povosdomundo.invocador.Feitico;
import com.povosdomundo.invocador.Invocador;
import com.povosdomundo.invocador.Magia;
import com.povosdomundo.portal.Arena;
import com.povosdomundo.portal.Chamado;
import com.povosdomundo.portal.Moldura;
import com.povosdomundo.portal.Portal;
import com.povosdomundo.portal.SeloPortaoBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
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
        if (!java.util.Objects.equals(esperado, real)) h.fail(oque + ": esperado " + esperado + ", veio " + real);
    }

    @GameTest(template = VAZIO)
    public static void encaixesPorRaridade(GameTestHelper h) {
        TipoCarta[] tres = {TipoCarta.JAVALI, TipoCarta.ANAO_GUARDA, TipoCarta.ELFO_DUELISTA, TipoCarta.CAMPEAO_ANAO};
        for (RaridadeArma r : RaridadeArma.values()) {
            ItemStack arma = espada(r);
            int entraram = 0;
            for (TipoCarta t : tres) {
                if (Encaixes.encaixar(arma, carta(t, t.campeao() ? t.nivelUnico() : NivelCarta.COMUM)).aceita()) entraram++;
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
        igual(h, Encaixes.encaixar(arma, carta(TipoCarta.ANAO_GUERREIRO, NivelCarta.MEDIA)).aceita(), false, "segunda carta de dano igual");
        Encaixes.Resultado troca = Encaixes.encaixar(arma, carta(TipoCarta.ANAO_GUERREIRO, NivelCarta.LENDARIA));
        igual(h, troca.aceita(), true, "troca por carta melhor");
        igual(h, troca.devolvida().getItem(), carta(TipoCarta.JAVALI, NivelCarta.MEDIA), "carta devolvida");
        igual(h, soma(arma, Attributes.ATTACK_DAMAGE) - base, 3.0D, "bonus da carta lendaria");
        Encaixes.encaixar(arma, carta(TipoCarta.ANAO_GUARDA, NivelCarta.RARA));
        igual(h, soma(arma, Attributes.ARMOR), 2.0D, "armadura da carta rara");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void bussolaDoColecionadorTemReceita(GameTestHelper h) {
        for (String r : new String[]{"bussola_colecionador", "bussola_colecionador_da_bancada"}) {
            igual(h, h.getLevel().getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita " + r);
        }
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void fusaoDeCartas(GameTestHelper h) {
        for (TipoCarta t : TipoCarta.values()) {
            if (t.campeao()) continue;
            for (int n = 0; n < 4; n++) {
                Player p = h.makeMockPlayer();
                p.getInventory().setItem(9, new ItemStack(carta(t, NivelCarta.values()[n]), 5));
                BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
                m.quickMoveStack(p, BancadaCartasMenu.FUSAO + 3);                       // shift-clique: uma carta em cada espaco
                if (n == 3) {
                    igual(h, m.getSlot(0).hasItem(), false, "lendaria nao entra na fusao: " + t);
                    continue;
                }
                igual(h, p.getInventory().getItem(9).getCount(), 2, "cartas que sobraram de " + t);
                igual(h, m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).getItem().getItem(), carta(t, NivelCarta.values()[n + 1]), "fusao de " + t);
                m.quickMoveStack(p, BancadaCartasMenu.SLOT_FUNDIDA);
                igual(h, m.getSlot(0).hasItem() || m.getSlot(2).hasItem() || m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).hasItem(), false, "cartas gastas");
                igual(h, p.getInventory().countItem(carta(t, NivelCarta.values()[n + 1])), 1, "carta fundida no inventario");
            }
        }
        // cartas diferentes nao fundem
        Player p = h.makeMockPlayer();
        BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
        for (int i = 0; i < 3; i++) m.getSlot(i).set(new ItemStack(carta(i == 2 ? TipoCarta.TROLL : TipoCarta.JAVALI, NivelCarta.COMUM)));
        igual(h, m.getSlot(BancadaCartasMenu.SLOT_FUNDIDA).hasItem(), false, "fusao de cartas diferentes");
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void retirarCarta(GameTestHelper h) {
        ItemStack arma = espada(RaridadeArma.EPICA);
        Encaixes.encaixar(arma, carta(TipoCarta.JAVALI, NivelCarta.COMUM));
        Encaixes.encaixar(arma, carta(TipoCarta.ANAO_GUARDA, NivelCarta.RARA));
        Player p = h.makeMockPlayer();
        BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory());
        m.getSlot(BancadaCartasMenu.SLOT_ARMA).set(arma);
        m.quickMoveStack(p, BancadaCartasMenu.SLOT_RETIRADA);
        igual(h, p.getInventory().countItem(carta(TipoCarta.ANAO_GUARDA, NivelCarta.RARA)), 1, "carta retirada");
        igual(h, m.getSlot(BancadaCartasMenu.SLOT_RETIRADA).getItem().getItem(), carta(TipoCarta.JAVALI, NivelCarta.COMUM), "proxima carta");
        ItemStack sobra = m.getSlot(BancadaCartasMenu.SLOT_ARMA).getItem();
        igual(h, Encaixes.cartas(sobra).size(), 1, "cartas que ficaram na arma");
        igual(h, Encaixes.raridade(sobra), RaridadeArma.EPICA, "raridade depois de retirar");
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "drops")
    public static void monstroDeixaCarta(GameTestHelper h) {
        // com a chance normal da config (1,25% no total), sem mexer no arquivo dela: 5 mil vitorias
        Javali j = h.spawnWithNoFreeWill(ModEntities.JAVALI.get(), new BlockPos(2, 2, 2));
        var golpe = h.getLevel().damageSources().playerAttack(h.makeMockPlayer());
        int n = 0;
        for (int i = 0; i < 5000; i++) {
            var caidos = new java.util.ArrayList<ItemEntity>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDropsEvent(j, golpe, caidos, 0, true));
            for (ItemEntity item : caidos) {
                if (!(item.getItem().getItem() instanceof CartaItem c)) continue;
                igual(h, c.tipo(), TipoCarta.JAVALI, "o javali so deixa carta de javali");
                n++;
            }
        }
        igual(h, n > 25 && n < 110, true, "cartas em 5 mil javalis: " + n);
        j.discard();
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "flecha")
    public static void flechaUsaCartaDoArco(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        ItemStack arco = Encaixes.comRaridade(new ItemStack(ModItems.ARCO_ELFO.get()), RaridadeArma.RARA);
        Encaixes.encaixar(arco, carta(TipoCarta.GOBLIN_ARQUEIRO, NivelCarta.LENDARIA));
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
            c.discard();      // solto, ele entra na luta dos outros testes
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ armaduras e atributos novos
    private static ItemStack lendaria(net.minecraft.world.item.Item item, TipoCarta... cartas) {
        ItemStack s = Encaixes.comRaridade(new ItemStack(item), RaridadeArma.LENDARIA);
        for (TipoCarta t : cartas) Encaixes.encaixar(s, carta(t, t.campeao() ? t.nivelUnico() : NivelCarta.LENDARIA));
        return s;
    }

    private static boolean perto(double a, double b) {
        return Math.abs(a - b) < 0.02D;
    }

    /** Javali parado e sem armadura propria, para medir dano. */
    private static Javali alvo(GameTestHelper h, double armadura) {
        Javali j = h.spawnWithNoFreeWill(ModEntities.JAVALI.get(), new BlockPos(2, 2, 2));
        j.getAttribute(Attributes.ARMOR).setBaseValue(armadura);
        return j;
    }

    @GameTest(template = VAZIO)
    public static void cadaCartaNoSeuLugar(GameTestHelper h) {
        ItemStack espada = espada(RaridadeArma.LENDARIA), peitoral = lendaria(ModItems.PEITORAL_ANAO.get());
        ItemStack arco = lendaria(ModItems.ARCO_ELFO.get()), escudo = lendaria(ModItems.ESCUDO_GOBLIN.get());
        igual(h, Encaixes.serve(espada, carta(TipoCarta.GOBLIN_BRUTO, NivelCarta.COMUM)), false, "vida em espada");
        igual(h, Encaixes.serve(peitoral, carta(TipoCarta.GOBLIN_BRUTO, NivelCarta.COMUM)), true, "vida em peitoral");
        igual(h, Encaixes.serve(escudo, carta(TipoCarta.ENT, NivelCarta.COMUM)), true, "espinhos em escudo");
        igual(h, Encaixes.serve(peitoral, carta(TipoCarta.JAVALI, NivelCarta.COMUM)), false, "dano em peitoral");
        igual(h, Encaixes.serve(peitoral, carta(TipoCarta.CAMPEAO_ANAO, NivelCarta.CAMPEAO)), false, "Campeao em peitoral");
        igual(h, Encaixes.serve(arco, carta(TipoCarta.ELFO_DUELISTA, NivelCarta.COMUM)), false, "velocidade de ataque em arco");
        igual(h, Encaixes.serve(espada, carta(TipoCarta.ANAO_GUARDA, NivelCarta.COMUM))
                && Encaixes.serve(peitoral, carta(TipoCarta.ANAO_GUARDA, NivelCarta.COMUM)), true, "armadura nos dois");
        igual(h, Encaixes.serve(arco, carta(TipoCarta.ORC_CACADOR, NivelCarta.COMUM)), true, "flecha rapida em arco");
        igual(h, Encaixes.serve(espada, carta(TipoCarta.ORC_CACADOR, NivelCarta.COMUM)), false, "flecha rapida em espada");
        igual(h, Encaixes.encaixar(new ItemStack(ModItems.PEITORAL_ANAO.get()), carta(TipoCarta.GOBLIN_BRUTO, NivelCarta.COMUM)).aceita(), false, "peca comum nao tem encaixe");
        for (TipoCarta t : TipoCarta.values()) {
            CartaItem c = carta(t, t.campeao() ? t.nivelUnico() : NivelCarta.COMUM);
            igual(h, Encaixes.serve(espada, c) || Encaixes.serve(peitoral, c) || Encaixes.serve(arco, c), true, "algum lugar para " + t);
        }
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void armadurasSomam(GameTestHelper h) {
        ItemStack peitoral = lendaria(ModItems.PEITORAL_ANAO.get(), TipoCarta.GOBLIN_BRUTO, TipoCarta.ANAO_GUARDA);
        ItemStack capacete = lendaria(ModItems.CAPACETE_ELFO.get(), TipoCarta.ELFO_GUARDIAO, TipoCarta.KOBOLD_LANCEIRO);
        Player p = h.makeMockPlayer();
        double vida = p.getMaxHealth();
        p.getAttributes().addTransientAttributeModifiers(peitoral.getAttributeModifiers(EquipmentSlot.CHEST));
        p.getAttributes().addTransientAttributeModifiers(capacete.getAttributeModifiers(EquipmentSlot.HEAD));
        igual(h, p.getMaxHealth() - vida, 8.0D, "vida de duas pecas lendarias");
        igual(h, peitoral.getAttributeModifiers(EquipmentSlot.MAINHAND).isEmpty(), true, "peitoral na mao nao da bonus");
        ItemStack escudo = lendaria(ModItems.ESCUDO_GOBLIN.get(), TipoCarta.GOBLIN_BRUTO);
        igual(h, escudo.getAttributeModifiers(EquipmentSlot.OFFHAND).containsKey(Attributes.MAX_HEALTH), true, "escudo na mao secundaria");
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "perfuracao")
    public static void perfuracaoIgnoraArmadura(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        var fonte = h.getLevel().damageSources().playerAttack(p);
        Javali j = alvo(h, 20.0D);
        float vida = j.getHealth();
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_ELFICA.get(), TipoCarta.LIZARDFOLK_LANCEIRO));
        j.hurt(fonte, 10.0F);
        float esperado = net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(10.0F, 20.0F * 0.86F, 0.0F);
        igual(h, perto(vida - j.getHealth(), esperado), true, "dano com 14% de perfuracao: esperado " + esperado + ", veio " + (vida - j.getHealth()));
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "roubo")
    public static void rouboDeVida(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        p.setHealth(10.0F);
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_ELFICA.get(), TipoCarta.LIZARDFOLK_XAMA));
        alvo(h, 0.0D).hurt(h.getLevel().damageSources().playerAttack(p), 10.0F);
        igual(h, perto(p.getHealth(), 10.5D), true, "vida depois de roubar 5% de 10: " + p.getHealth());
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "espinhos")
    public static void espinhosDevolvem(GameTestHelper h) {
        Javali vitima = alvo(h, 0.0D), atacante = alvo(h, 0.0D);
        vitima.setItemSlot(EquipmentSlot.CHEST, lendaria(ModItems.PEITORAL_ANAO.get(), TipoCarta.ENT));
        float vida = atacante.getHealth();
        vitima.hurt(h.getLevel().damageSources().mobAttack(atacante), 10.0F);
        igual(h, perto(vida - atacante.getHealth(), 1.2D), true, "12% de 10 devolvidos: " + (vida - atacante.getHealth()));
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "rapto")
    public static void raptoDeixaOvo(GameTestHelper h) {
        int ovos = 0;
        Player p = h.makeMockPlayer();
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_ELFICA.get(), TipoCarta.GOBLIN_XAMA));
        var fonte = h.getLevel().damageSources().playerAttack(p);
        for (int i = 0; i < 4000; i++) {                 // 0,5%: esperado 20 em 4000
            var pig = new net.minecraft.world.entity.animal.Pig(net.minecraft.world.entity.EntityType.PIG, h.getLevel());
            var caidos = new java.util.ArrayList<ItemEntity>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(
                    new net.minecraftforge.event.entity.living.LivingDropsEvent(pig, fonte, caidos, 0, true));
            ovos += (int) caidos.stream().filter(e -> e.getItem().is(Items.PIG_SPAWN_EGG)).count();
        }
        igual(h, ovos >= 4 && ovos <= 45, true, "ovos em 4000 porcos: " + ovos);
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "critico")
    public static void criticoSemPular(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_ELFICA.get(), TipoCarta.ELFO_ARQUEIRO));
        Javali j = alvo(h, 0.0D);
        int n = 0;
        for (int i = 0; i < 2000; i++) {
            var r = net.minecraftforge.common.ForgeHooks.getCriticalHit(p, j, false, 1.0F);
            if (r != null && r.getDamageModifier() == 1.5F) n++;
        }
        igual(h, n > 130 && n < 280, true, "criticos em 2000 golpes com 10%: " + n);
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "orcs_cartas")
    public static void cartasDosOrcs(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_ELFICA.get(), TipoCarta.ORC_GUERREIRO));
        Javali j = alvo(h, 0.0D);
        var pulo = net.minecraftforge.common.ForgeHooks.getCriticalHit(p, j, true, 1.5F);
        igual(h, pulo != null && perto(pulo.getDamageModifier(), 1.68D), true, "critico de pulo com +18%");
        igual(h, net.minecraftforge.common.ForgeHooks.getCriticalHit(p, j, false, 1.0F), null, "golpe comum continua comum");

        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ARCO_ORC.get(), TipoCarta.ORC_CACADOR));
        Arrow f = new Arrow(h.getLevel(), p);
        Vec3 pos = h.absoluteVec(new Vec3(2.5D, 4.0D, 2.5D));
        f.setPos(pos.x, pos.y, pos.z);
        f.setDeltaMovement(0.0D, 1.0D, 0.0D);
        h.getLevel().addFreshEntity(f);
        igual(h, perto(f.getDeltaMovement().y, 1.14D), true, "velocidade da flecha: " + f.getDeltaMovement().y);
        f.discard();

        ItemStack peitoral = lendaria(ModItems.PEITORAL_ANAO.get(), TipoCarta.JAVALI_GUERRA, TipoCarta.ORC_XAMA);
        double firme = p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
        p.getAttributes().addTransientAttributeModifiers(peitoral.getAttributeModifiers(EquipmentSlot.CHEST));
        double semCarta = new ItemStack(ModItems.PEITORAL_ANAO.get()).getAttributeModifiers(EquipmentSlot.CHEST)
                .get(Attributes.KNOCKBACK_RESISTANCE).stream().mapToDouble(AttributeModifier::getAmount).sum();
        igual(h, perto(p.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) - firme - semCarta, 0.2D), true, "resistencia a empurrao");

        j.setItemSlot(EquipmentSlot.CHEST, peitoral);
        float vida = j.getHealth();
        j.hurt(h.getLevel().damageSources().magic(), 10.0F);
        igual(h, perto(vida - j.getHealth(), 9.2D), true, "magia com 8% de protecao: " + (vida - j.getHealth()));
        h.succeed();
    }

    // ------------------------------------------------------------------ patrulha
    /** Os orcs nascem montados, andam juntos, nao atacam ninguem a toa e lutam de cima do javali. */
    @GameTest(template = VAZIO, batch = "patrulha", timeoutTicks = 900)
    public static void patrulhaMontada(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cx = 7000, cz = 3000;
        chunks(level, cx, cz, 4, true);
        java.util.List<com.povosdomundo.entity.RaceWarrior> grupo = new java.util.ArrayList<>();
        Vec3[] inicio = new Vec3[1];
        net.minecraft.world.entity.animal.IronGolem[] golem = new net.minecraft.world.entity.animal.IronGolem[1];
        h.runAfterDelay(20, () -> {
            grupo.addAll(com.povosdomundo.entity.PatrulhaOrc.montar(level, new BlockPos(cx, 0, cz), 4));
            igual(h, grupo.size(), 4, "orcs na patrulha");
            inicio[0] = grupo.get(0).position();
            for (var orc : grupo) {
                igual(h, orc.getVehicle() instanceof com.povosdomundo.entity.monster.JavaliGuerra, true, "orc montado");
                igual(h, orc.getMainHandItem().isEmpty(), false, "orc armado");
            }
        });
        double[] longe = {0.0D};
        h.onEachTick(() -> {
            if (!grupo.isEmpty() && golem[0] == null) longe[0] = Math.max(longe[0], grupo.get(0).position().distanceTo(inicio[0]));
        });
        h.runAfterDelay(500, () -> {
            igual(h, longe[0] > 6.0D, true, "o lider guiou a patrulha: " + longe[0] + " blocos");
            for (var orc : grupo) {
                igual(h, orc.isPassenger() && orc.isAlive(), true, "orc continua montado");
                igual(h, orc.distanceTo(grupo.get(0)) < 32.0F, true, "orc perto do lider: " + orc.distanceTo(grupo.get(0)));
                igual(h, orc.getTarget(), null, "patrulha sem inimigos");
            }
            var lider = grupo.get(0);
            golem[0] = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);
            golem[0].setNoAi(true);
            golem[0].moveTo(lider.getX() + 9.0D, lider.getVehicle().getY(), lider.getZ(), 0.0F, 0.0F);
            level.addFreshEntity(golem[0]);
            lider.getVehicle().hurt(level.damageSources().mobAttack(golem[0]), 1.0F);
            igual(h, lider.getTarget(), golem[0], "ferir o javali chama o montador");
        });
        h.runAfterDelay(800, () -> {
            igual(h, golem[0].getHealth() < golem[0].getMaxHealth() - 9.0F, true, "dano na luta montada: " + (golem[0].getMaxHealth() - golem[0].getHealth()));
            com.mojang.logging.LogUtils.getLogger().info("Patrulha andou {} blocos e tirou {} de vida do golem", longe[0], golem[0].getMaxHealth() - golem[0].getHealth());
            golem[0].discard();
            for (var orc : grupo) {
                orc.getRootVehicle().discard();
                orc.discard();
            }
            chunks(level, cx, cz, 4, false);
            h.succeed();
        });
    }

    private static void chunks(ServerLevel level, int cx, int cz, int raio, boolean ligar) {
        for (int x = (cx >> 4) - raio; x <= (cx >> 4) + raio; x++) {
            for (int z = (cz >> 4) - raio; z <= (cz >> 4) + raio; z++) {
                level.setChunkForced(x, z, ligar);
                if (ligar) level.getChunk(x, z);
            }
        }
    }

    // ------------------------------------------------------------------ sons
    /** Todo som registrado precisa estar no sounds.json, ter os arquivos .ogg e a legenda. */
    @GameTest(template = VAZIO)
    public static void sonsTemArquivo(GameTestHelper h) throws java.io.IOException {
        String base = "/assets/" + PovosDoMundo.MOD_ID + "/";
        var sons = lerJson(base + "sounds.json");
        var legendas = lerJson(base + "lang/pt_br.json");
        var registrados = com.povosdomundo.Sons.SONS.getEntries();
        igual(h, registrados.size(), sons.size(), "sons registrados");
        for (var som : registrados) {
            var dados = sons.getAsJsonObject(som.getId().getPath());
            igual(h, dados != null, true, "no sounds.json: " + som.getId());
            igual(h, legendas.has(dados.get("subtitle").getAsString()), true, "legenda de " + som.getId());
            for (var arquivo : dados.getAsJsonArray("sounds")) {
                String nome = arquivo.getAsJsonObject().get("name").getAsString().split(":")[1];
                igual(h, PovosDoMundo.class.getResource(base + "sounds/" + nome + ".ogg") != null, true, "arquivo " + nome);
            }
        }
        h.succeed();
    }

    private static com.google.gson.JsonObject lerJson(String caminho) throws java.io.IOException {
        try (var leitor = new java.io.InputStreamReader(PovosDoMundo.class.getResourceAsStream(caminho), java.nio.charset.StandardCharsets.UTF_8)) {
            return com.google.gson.JsonParser.parseReader(leitor).getAsJsonObject();
        }
    }

    // ------------------------------------------------------------------ aliancas, invasoes e hordas
    @GameTest(template = VAZIO)
    public static void aliancasDosPovos(GameTestHelper h) {
        limpar(h);
        for (Race a : Race.values()) {
            for (Race b : Race.values()) {
                igual(h, com.povosdomundo.guerra.Aliancas.amigos(a, b), com.povosdomundo.guerra.Aliancas.amigos(b, a), "amizade nos dois sentidos");
                igual(h, com.povosdomundo.guerra.Aliancas.amigos(a, b) && com.povosdomundo.guerra.Aliancas.inimigos(a, b), false, "amigo e inimigo: " + a + " " + b);
            }
            igual(h, a == Race.MORTO || com.povosdomundo.guerra.Aliancas.inimigos(a, Race.MORTO), true, "mortos contra todos");
            igual(h, a == Race.ELFO || a == Race.MORTO || com.povosdomundo.guerra.Aliancas.amigos(a, Race.ELFO), true, "elfos com todos");
        }
        igual(h, com.povosdomundo.guerra.Aliancas.amigosDe(Race.MORTO).isEmpty(), true, "mortos sem amigos");
        var goblin = h.spawn(ModEntities.WARRIORS.get(WarriorType.GOBLIN_BRUTO).get(), 1, 2, 1);
        var anao = h.spawn(ModEntities.WARRIORS.get(WarriorType.ANAO_GUERREIRO).get(), 3, 2, 3);
        var elfo = h.spawn(ModEntities.WARRIORS.get(WarriorType.ELFO_GUARDIAO).get(), 1, 2, 3);
        elfo.setInvulnerable(true);      // um golpe em area perdido o faria revidar, e nao e isso que se testa
        var morador = h.spawn(ModEntities.GOBLIN.get(), 3, 2, 1);
        igual(h, elfo.canAttack(goblin) || elfo.canAttack(anao), false, "elfo em paz com os dois");
        for (Mob m : new Mob[]{goblin, anao}) {       // ninguem cai antes de os dois se olharem
            m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
            m.setHealth(1000.0F);
        }
        boolean[] mirou = new boolean[2];
        h.succeedWhen(() -> {
            mirou[0] |= goblin.getTarget() == anao;      // a mira pode passar por um monstro de um teste vizinho no meio da briga
            mirou[1] |= anao.getTarget() == goblin;
            igual(h, mirou[0] && mirou[1], true, "goblin e anao brigam: " + goblin.getTarget() + " " + anao.getTarget());
            igual(h, elfo.getTarget() == goblin || elfo.getTarget() == anao, false, "elfo entrou na briga");      // pode mirar um monstro de um teste vizinho
            igual(h, morador.isAlive(), true, "morador fora da briga");
        });
    }

    /** Uma invasao inteira: ondas, capitao, reforco amigo, premio, quem morreu volta no dia seguinte e a horda atras do jogador. */
    @GameTest(template = VAZIO, batch = "guerra", timeoutTicks = 1200)
    public static void invasaoEHorda(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        level.setDayTime(18000L);
        int cx = 12000, cz = 12000;
        chunks(level, cx, cz, 5, true);
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
        var cidade = new Lugar(Lugar.Tipo.GOBLIN, 1, new net.minecraft.world.level.levelgen.structure.BoundingBox(cx - 30, y - 2, cz - 30, cx + 30, y + 10, cz + 30));
        BlockPos centro = new BlockPos(cx, y, cz);
        var morador = ModEntities.GOBLIN.get().create(level);
        morador.moveTo(cx + 2.5D, y, cz + 2.5D);
        morador.setNoAi(true);
        level.addFreshEntity(morador);
        var vitima = ModEntities.GOBLIN.get().create(level);
        vitima.moveTo(cx - 2.5D, y, cz + 2.5D);
        vitima.setNoAi(true);
        level.addFreshEntity(vitima);
        var ataque = com.povosdomundo.guerra.Guerras.invadir(level, cidade, centro, Race.ANAO);
        igual(h, ataque != null, true, "invasao comecou");
        igual(h, com.povosdomundo.guerra.Guerras.horda(level, centro) == null, true, "um ataque por vez no mesmo lugar");
        var p = aventureiro(level);
        int[] visto = {0, 0};
        boolean[] feito = {false, false};
        com.povosdomundo.guerra.Ataque[] horda = {null};
        h.onEachTick(() -> {
            if (feito[1]) return;
            morador.setHealth(morador.getMaxHealth());
            if (ataque.onda() > visto[0] && !ataque.atacantes().isEmpty()) {
                visto[0] = ataque.onda();
                visto[1] = Math.max(visto[1], ataque.reforcos().size());
                igual(h, ataque.atacantes().stream().allMatch(w -> w.povo() == Race.ANAO && w.invasor() && w.getTarget() != null), true, "todos com alvo");
                igual(h, ataque.atacantes().stream().anyMatch(w -> w.hasCustomName()), ataque.onda() == 3, "capitao so na ultima onda");
                if (visto[0] == 1) {
                    vitima.kill();
                    igual(h, com.povosdomundo.guerra.Baixas.de(level).quantas() >= 1, true, "baixa anotada");
                }
                for (var w : java.util.List.copyOf(ataque.atacantes())) w.hurt(level.damageSources().playerAttack(p), 900.0F);
            }
            if (ataque.acabou() && !feito[0]) {
                feito[0] = true;
                igual(h, visto[0], 3, "ondas");
                igual(h, visto[1] > 0, true, "reforco dos amigos");
                level.setDayTime(24000L * 3 + 18000L);
                com.povosdomundo.guerra.Baixas.de(level).trazerDeVolta(level);
                igual(h, level.getEntitiesOfClass(com.povosdomundo.entity.RaceVillager.class, new net.minecraft.world.phys.AABB(centro).inflate(12.0D)).size(), 2, "morador volta no dia seguinte");
                horda[0] = com.povosdomundo.guerra.Guerras.horda(level, centro);
                igual(h, horda[0] != null, true, "horda comecou");
            } else if (feito[0] && horda[0].onda() == 1) {
                feito[1] = true;
                igual(h, horda[0].atacantes().size() >= 5 && horda[0].atacantes().stream().allMatch(w -> w.povo() == Race.MORTO && w.invasor()), true, "bando de mortos: " + horda[0].atacantes().size());
                for (var w : java.util.List.copyOf(horda[0].atacantes())) w.discard();
                level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, new net.minecraft.world.phys.AABB(centro).inflate(80.0D)).forEach(net.minecraft.world.entity.Entity::discard);
                chunks(level, cx, cz, 5, false);
                h.succeed();
            }
        });
    }

    // ------------------------------------------------------------------ reputacao
    /** Pontos, niveis, amigos e inimigos do povo, presentes, mediacao e as missoes do quadro. */
    @GameTest(template = VAZIO, batch = "reputacao")
    public static void reputacaoComOsPovos(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.getInventory().clearContent();
        Reputacao.mudar(p, Race.GOBLIN, 25, true);
        igual(h, java.util.List.of(Reputacao.pontos(p, Race.GOBLIN), Reputacao.pontos(p, Race.ORC), Reputacao.pontos(p, Race.ELFO), Reputacao.pontos(p, Race.ANAO), Reputacao.pontos(p, Race.KOBOLD)),
                java.util.List.of(25, 6, 6, -5, 0), "amigos ganham e inimigos perdem");
        for (int i = 0; i < 30; i++) Reputacao.mudar(p, Race.GOBLIN, 25, true);
        igual(h, Reputacao.nivel(p, Race.GOBLIN), Nivel.ALIADO, "aliado dos goblins");
        igual(h, Reputacao.nivel(p, Race.ANAO), Nivel.NEUTRO, "ajudar um povo nunca torna o outro inimigo");
        igual(h, Reputacao.nivel(p, Race.MORTO), Nivel.INIMIGO, "mortos nao tem conversa");

        var orc = h.spawn(ModEntities.ORC.get(), 1, 2, 1);
        Reputacao.gravar(p, Race.ORC, -40, false);
        igual(h, Reputacao.nivel(p, Race.ORC), Nivel.INIMIGO, "inimigo dos orcs");
        ItemStack carne = new ItemStack(Items.COOKED_BEEF, 64);
        for (int i = 0; i < 5; i++) Conversa.falar(orc, p, carne);
        igual(h, Reputacao.pontos(p, Race.ORC) + " " + carne.getCount(), "-22 52", "tres presentes por dia, em dobro");
        ItemStack dinheiro = new ItemStack(com.povosdomundo.moeda.Moedas.DOBRAO.get(), 64);
        var goblin = h.spawn(ModEntities.GOBLIN.get(), 3, 2, 1);
        for (int i = 0; i < 2; i++) Conversa.falar(goblin, p, dinheiro);
        igual(h, Reputacao.pontos(p, Race.ORC) + " " + dinheiro.getCount(), "-12 52", "goblins falam com os orcs uma vez por dia");

        igual(h, Conversa.exclusivas(p, Race.GOBLIN).size() + " " + Conversa.exclusivas(p, Race.ORC).size(), "5 0", "itens so para aliados");
        var ofertas = goblin.getOffers();
        Conversa.descontar(ofertas, p, Race.GOBLIN);
        igual(h, ofertas.stream().anyMatch(o -> o.getCostA().getCount() < o.getBaseCostA().getCount()), true, "desconto");

        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            for (long dia = 0; dia < 60; dia++) {
                for (Missao m : Missao.doDia(r, dia, level.getSeed())) igual(h, m.valida() && m.quantos() > 0 && !m.icone().isEmpty(), true, "missao " + m);
            }
        }
        Missao entrega = QuadroBlock.lista(p, Race.KOBOLD).get(1);      // a primeira e o contrato
        igual(h, QuadroBlock.pegar(p, entrega) && !QuadroBlock.pegar(p, entrega), true, "pega uma vez so");
        igual(h, QuadroBlock.entregar(p, entrega), false, "sem os itens");
        ItemStack pedido = entrega.icone();
        pedido.setCount(entrega.quantos() + 1);
        p.getInventory().add(pedido);
        int antes = Reputacao.pontos(p, Race.KOBOLD);
        igual(h, QuadroBlock.entregarTudo(p, Race.KOBOLD), 1, "a caixa recebe");
        igual(h, Reputacao.pontos(p, Race.KOBOLD) - antes, entrega.pontos(), "pontos da missao");
        igual(h, p.getInventory().countItem(entrega.icone().getItem()) + " " + p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), "1 " + entrega.moedas(), "troco e premio");
        igual(h, QuadroBlock.pegar(p, entrega), false, "nao repete no mesmo dia");

        Missao caca = new Missao(Race.KOBOLD, 0L, 1, true, "minecraft:zombie", 2, 6, 6, 0);
        QuadroBlock.pegar(p, caca);
        for (int i = 0; i < 2; i++) {
            var zumbi = h.spawn(net.minecraft.world.entity.EntityType.ZOMBIE, 2, 2, 2);
            zumbi.hurt(level.damageSources().playerAttack(p), 500.0F);
        }
        igual(h, QuadroBlock.entregar(p, caca), true, "cacada contada");
        p.getInventory().clearContent();
        limpar(h);
        h.succeed();
    }

    /** Bater custa pontos uma vez por briga, matar custa mais, e a tregua segura o guerreiro ate ser quebrada. */
    @GameTest(template = VAZIO, batch = "reputacao_briga")
    public static void treguaEBriga(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.removeAllEffects();
        var orc = h.spawn(ModEntities.WARRIORS.get(WarriorType.ORC_GUERREIRO).get(), 2, 2, 2);
        igual(h, orc.canAttack(p), true, "sem tregua, pode brigar");
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(ModItems.TREGUA.get(), 300));
        igual(h, orc.canAttack(p), false, "tregua");
        var morto = h.spawn(ModEntities.WARRIORS.get(WarriorType.MORTO_CARNICAL).get(), 2, 2, 4);
        igual(h, morto.canAttack(p), true, "mortos nao respeitam");
        morto.discard();
        orc.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, p.hasEffect(ModItems.TREGUA.get()), false, "bater quebra a tregua");
        igual(h, orc.canAttack(p), true, "e ele revida");
        igual(h, Reputacao.pontos(p, Race.ORC), -1, "primeiro golpe");
        orc.invulnerableTime = 0;
        orc.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, Reputacao.pontos(p, Race.ORC), -1, "mesma briga");
        orc.invulnerableTime = 0;
        orc.hurt(level.damageSources().playerAttack(p), 900.0F);
        igual(h, Reputacao.pontos(p, Race.ORC), -6, "matou");
        var morador = h.spawn(ModEntities.ORC.get(), 1, 2, 1);
        morador.hurt(level.damageSources().playerAttack(p), 900.0F);
        igual(h, Reputacao.pontos(p, Race.ORC), -31, "morador pesa mais");
        var campeao = h.spawn(ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ORC).get(), 2, 2, 2);
        campeao.hurt(level.damageSources().playerAttack(p), 9000.0F);
        igual(h, Reputacao.pontos(p, Race.ORC), -31, "duelo de honra");
        limpar(h);
        h.succeed();
    }

    /** O quadro nasce a uns 20 blocos da cidade, e em volta dele ninguem dos povos ataca. */
    @GameTest(template = VAZIO, batch = "reputacao_quadro")
    public static void quadroPertoDaCidade(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cx = 14000, cz = 14000;
        chunks(level, cx, cz, 6, true);
        int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
        var area = new net.minecraft.world.level.levelgen.structure.BoundingBox(cx - 20, y - 2, cz - 20, cx + 20, y + 10, cz + 20);
        BlockPos onde = com.povosdomundo.reputacao.Quadros.construir(level, Race.ORC, area);
        igual(h, onde != null, true, "achou lugar");
        int longe = Math.max(Math.max(cx - 20 - onde.getX(), onde.getX() - cx - 20), Math.max(cz - 20 - onde.getZ(), onde.getZ() - cz - 20));
        igual(h, longe >= 20 && longe <= 28, true, "distancia da borda: " + longe);
        var quadro = level.getBlockState(onde);
        igual(h, quadro.is(QuadroBlock.QUADRO.get()) && quadro.getValue(QuadroBlock.POVO) == Race.ORC, true, "quadro dos orcs");
        igual(h, BlockPos.betweenClosedStream(onde.offset(-2, 0, -2), onde.offset(2, 0, 2)).anyMatch(b -> level.getBlockState(b).is(QuadroBlock.CAIXA.get())), true, "caixa ao lado");
        com.povosdomundo.reputacao.Quadros.de(level).anotar("teste", onde);
        var p = aventureiro(level);
        p.removeAllEffects();
        p.setPos(onde.getX() + 5.5D, onde.getY(), onde.getZ() + 0.5D);
        igual(h, Reputacao.emPaz(p, Race.ORC), true, "area neutra");
        p.setPos(onde.getX() + 25.5D, onde.getY(), onde.getZ() + 0.5D);
        igual(h, Reputacao.emPaz(p, Race.ORC), false, "fora dela");
        chunks(level, cx, cz, 6, false);
        h.succeed();
    }

    /** Uma cidade que ja existia no mundo ganha o quadro quando o terreno carrega, e so um. */
    @GameTest(template = VAZIO, batch = "reputacao_cidade", timeoutTicks = 500)
    public static void cidadeAntigaGanhaQuadro(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cx = 17000, cz = 17000;
        chunks(level, cx, cz, 8, true);
        var estrutura = Lugar.Tipo.ORC.estrutura(level);
        var origem = new ChunkPos(new BlockPos(cx, 0, cz));
        var gerador = level.getChunkSource().getGenerator();
        var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), origem, 0, level, b -> true);
        var chunk = level.getChunk(origem.x, origem.z);
        chunk.setStartForStructure(estrutura, inicio);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.ChunkEvent.Load(chunk, false));
        h.succeedWhen(() -> {
            BlockPos onde = com.povosdomundo.reputacao.Quadros.de(level).da(Race.ORC, origem);
            igual(h, onde != null && level.getBlockState(onde).is(QuadroBlock.QUADRO.get()), true, "quadro da cidade: " + onde);
            igual(h, inicio.getBoundingBox().isInside(new BlockPos(onde.getX(), inicio.getBoundingBox().minY(), onde.getZ())), false, "fora da cidade");
            chunk.setStartForStructure(estrutura, net.minecraft.world.level.levelgen.structure.StructureStart.INVALID_START);
            chunks(level, cx, cz, 8, false);
        });
    }

    /** So aliados chamam; ele nao fere o dono nem apanha dele, e vai embora quando o dono some. */
    @GameTest(template = VAZIO, batch = "reputacao_companheiro", timeoutTicks = 300)
    public static void companheiroDoAliado(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        BlockPos aqui = h.absolutePos(new BlockPos(2, 2, 2));
        p.setPos(aqui.getX() + 0.5D, aqui.getY(), aqui.getZ() + 0.5D);
        igual(h, Companheiros.chamar(p, Race.ORC), false, "so aliados");
        Reputacao.gravar(p, Race.ORC, 80, false);
        igual(h, Companheiros.chamar(p, Race.ORC), true, "atendeu");
        RaceWarrior w = Companheiros.de(p);
        igual(h, w != null && w.povo() == Race.ORC && p.getUUID().equals(w.dono()) && !w.canAttack(p), true, "companheiro");
        igual(h, w.hurt(level.damageSources().playerAttack(p), 5.0F), false, "o dono nao fere");
        h.succeedWhen(() -> igual(h, w.isRemoved() && Companheiros.de(p) == null, true, "foi embora sem o dono"));      // o jogador falso nao esta no mundo
    }

    /** Os desenhos carregam nos quatro giros, cabem nas medidas, custam alguma coisa e nao trazem nada de valor. */
    @GameTest(template = VAZIO, batch = "vila_plantas", timeoutTicks = 200)
    public static void plantasDoConstrutor(GameTestHelper h) {
        var valiosos = java.util.Set.of(net.minecraft.world.level.block.Blocks.IRON_ORE, net.minecraft.world.level.block.Blocks.GOLD_BLOCK, net.minecraft.world.level.block.Blocks.IRON_BLOCK, net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK,
                net.minecraft.world.level.block.Blocks.EMERALD_BLOCK, net.minecraft.world.level.block.Blocks.COPPER_BLOCK, net.minecraft.world.level.block.Blocks.COAL_BLOCK, net.minecraft.world.level.block.Blocks.RAW_IRON_BLOCK, net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE);
        for (var c : com.povosdomundo.vila.Construcao.values()) {
            int blocos = com.povosdomundo.vila.Planta.de(c, 0).blocos.size();
            for (int giro = 0; giro < 4; giro++) {
                var p = com.povosdomundo.vila.Planta.de(c, giro);
                igual(h, p.blocos.size(), blocos, "mesmos blocos girada: " + c);
                igual(h, p.blocos.stream().allMatch(b -> b.x() >= 0 && b.z() >= 0 && b.x() < p.largura && b.z() < p.fundo && b.y() >= 0), true, "dentro das medidas: " + c);
                igual(h, p.blocos.stream().noneMatch(b -> valiosos.contains(b.estado().getBlock())), true, "sem blocos de valor: " + c);
                for (var b : p.blocos) if (b.y() <= 3 && b.estado().getBlock() instanceof net.minecraft.world.level.block.DoorBlock)
                    igual(h, b.estado().getValue(net.minecraft.world.level.block.DoorBlock.FACING), p.frente, "a porta olha para a frente: " + c);
                igual(h, p.portaX >= 0 && p.portaZ >= 0 && p.portaX < p.largura && p.portaZ < p.fundo, true, "porta dentro das medidas: " + c);
                igual(h, com.povosdomundo.vila.Planta.giroPara(c, p.frente), giro, "o giro que deixa a frente para ca: " + c);
                igual(h, p.largura <= 32 && p.fundo <= 32 && !p.colunas.isEmpty(), true, "tamanho: " + c);
            }
            int[] m = com.povosdomundo.vila.Planta.de(c, 0).materiais();
            igual(h, java.util.Arrays.stream(m).sum() > 0, true, "custa alguma coisa: " + c);
            com.mojang.logging.LogUtils.getLogger().info("Construcao {} {} {}x{}x{} blocos {} materiais {}", c, c.tamanho, com.povosdomundo.vila.Planta.de(c, 0).largura, com.povosdomundo.vila.Planta.de(c, 0).fundo, com.povosdomundo.vila.Planta.de(c, 0).altura, blocos, java.util.Arrays.toString(m));
        }
        h.succeed();
    }

    /** Do Marco a casa pronta: reputacao, dinheiro, terreno, materiais do bau, devolucao e o que o jogador construiu intacto. */
    @GameTest(template = VAZIO, batch = "vila_obra", timeoutTicks = 200)
    public static void vilaDoJogador(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.getInventory().clearContent();
        var vilas = com.povosdomundo.vila.Vilas.de(level.getServer());
        vilas.esquecer(p.getUUID());
        BlockPos longe = h.absolutePos(BlockPos.ZERO).offset(1500, 0, 1500);
        for (int cx = -5; cx <= 5; cx++) for (int cz = -5; cz <= 5; cz++) level.getChunk((longe.getX() >> 4) + cx, (longe.getZ() >> 4) + cz);
        BlockPos marco = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, longe), canto = marco.offset(5, -1, 5);
        p.setPos(marco.getX() + 0.5D, marco.getY(), marco.getZ() - 2.0D);
        igual(h, vilas.recusa(p, marco) == null, true, "pode fundar");
        level.setBlockAndUpdate(marco, com.povosdomundo.vila.MarcoBlock.MARCO.get().defaultBlockState());
        vilas.fundar(p, marco);
        igual(h, vilas.recusa(p, marco.offset(200, 0, 0)) != null, true, "uma vila por jogador");
        var v = vilas.doJogador(p);
        var casa = com.povosdomundo.vila.Construcao.CASA_PEDRA;
        Reputacao.gravar(p, Race.ANAO, 60, false);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(30));
        igual(h, vilas.contratar(p, v, casa, canto, 1), false, "amigo ainda nao contrata");
        Reputacao.gravar(p, Race.ANAO, 70, false);
        igual(h, vilas.contratar(p, v, com.povosdomundo.vila.Construcao.TORRE_GUARDA, canto, 0), false, "a media pede esquadro de ouro");
        igual(h, vilas.contratar(p, v, casa, marco.offset(40, -1, 0), 0), false, "fora da area");
        BlockPos meu = canto.offset(4, 2, 4);
        level.setBlockAndUpdate(meu, net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState());
        igual(h, vilas.contratar(p, v, casa, canto, 1), false, "tem coisa do jogador no caminho");
        level.setBlockAndUpdate(meu, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        // o terreno: buraco e sobra impedem, qualquer bloco firme serve de chao
        var girada = com.povosdomundo.vila.Planta.de(casa, 1);
        java.util.function.Supplier<com.povosdomundo.vila.Terreno.Exame> exame = () -> com.povosdomundo.vila.Terreno.examinar(level, girada, canto, marco, 48, v.caixas());
        BlockPos furo = canto.offset(girada.colunas.get(20)[0], 0, girada.colunas.get(20)[1]), monte = canto.offset(girada.colunas.get(30)[0], 1, girada.colunas.get(30)[1]);
        var gramado = level.getBlockState(furo);
        level.setBlockAndUpdate(furo, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(monte, net.minecraft.world.level.block.Blocks.DIRT.defaultBlockState());
        igual(h, exame.get().desnivel() && exame.get().tapar().equals(java.util.List.of(furo)) && exame.get().tirar().equals(java.util.List.of(monte)), true, "marca o buraco e a sobra");
        igual(h, vilas.contratar(p, v, casa, canto, 1), false, "terreno torto");
        level.setBlockAndUpdate(furo, net.minecraft.world.level.block.Blocks.OAK_PLANKS.defaultBlockState());
        level.setBlockAndUpdate(monte, net.minecraft.world.level.block.Blocks.GRASS.defaultBlockState());
        igual(h, exame.get().serve(), true, "tabua serve de chao, e mato nao atrapalha");
        level.setBlockAndUpdate(furo, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        igual(h, exame.get().tapar().contains(furo), true, "agua no chao se tapa");
        level.setBlockAndUpdate(furo, gramado);
        BlockPos porao = furo.below();
        level.setBlockAndUpdate(porao, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 30, "nada cobrado");
        igual(h, vilas.contratar(p, v, casa, canto, 1), true, "contratou");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 6, "pagou a mao de obra");
        p.getInventory().add(new ItemStack(Items.BIRCH_LOG, 1));
        igual(h, vilas.entregar(p, v), 1, "um tronco");
        igual(h, v.atual().tem[0], 4, "tronco vale quatro");
        igual(h, vilas.cancelar(p, v), true, "cancelou");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()) + p.getInventory().countItem(Items.BIRCH_LOG), 31, "devolveu tudo");
        vilas.contratar(p, v, casa, canto, 1);
        level.setBlockAndUpdate(marco.west(), net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        var bau = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(marco.west());
        net.minecraft.world.item.Item[] deCada = {Items.OAK_LOG, Items.COBBLESTONE, Items.CLAY, Items.WHITE_WOOL, Items.GLASS, Items.COPPER_INGOT};
        for (int i = 0; i < 27; i++) bau.setItem(i, new ItemStack(deCada[i % 6], 64));
        for (int i = 0; i < 9 && !v.atual().completa(); i++) {
            vilas.entregar(p, v);
            for (int k = 0; k < 27; k++) bau.setItem(k, new ItemStack(deCada[k % 6], 64));
        }
        var o = v.atual();
        igual(h, o.completa(), true, "materiais do bau encostado");
        igual(h, vilas.cancelar(p, v), false, "depois de completa nao cancela");
        com.povosdomundo.vila.Construtor.trabalhar(level, v, o, 60, null);
        igual(h, o.pronta(), false, "ainda erguendo");
        var planta = o.planta();
        var alto = planta.blocos.get(planta.blocos.size() - 1);
        BlockPos tabua = canto.offset(alto.x(), alto.y(), alto.z());
        level.setBlockAndUpdate(tabua, net.minecraft.world.level.block.Blocks.BOOKSHELF.defaultBlockState());
        for (int i = 0; i < 40 && !o.pronta(); i++) com.povosdomundo.vila.Construtor.trabalhar(level, v, o, 100, null);
        igual(h, o.pronta(), true, "pronta");
        igual(h, level.getBlockState(porao).isAir(), true, "o porao embaixo do chao fica");
        int certos = 0, contam = 0;
        for (var b : planta.blocos) {
            if (b.terra()) continue;
            contam++;
            BlockPos q = canto.offset(b.x(), b.y(), b.z());
            if (level.getBlockState(q).is(b.estado().getBlock())) certos++;
            if (level.getBlockEntity(q) instanceof net.minecraft.world.Container c) igual(h, c.isEmpty(), true, "bau vazio");
        }
        igual(h, certos, contam - 1, "todos os blocos no lugar, menos onde o jogador pos o dele");
        igual(h, level.getBlockState(tabua).is(net.minecraft.world.level.block.Blocks.BOOKSHELF), true, "o do jogador ficou");
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(60));
        igual(h, vilas.contratar(p, v, casa, canto.offset(3, 0, 3), 0), false, "em cima da outra");
        niveisDoConstrutor(h, p, vilas, v);
        var lida = com.povosdomundo.vila.Vilas.ler(vilas.save(new net.minecraft.nbt.CompoundTag())).doJogador(p);
        igual(h, lida != null && lida.obras().size() == 1 && lida.obras().get(0).pronta() && lida.marco().equals(marco), true, "grava e le");
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) level.setChunkForced((canto.getX() + 6 >> 4) + cx, (canto.getZ() + 6 >> 4) + cz, true);
        h.runAfterDelay(20, () -> moradorDaVila(h, p, v, o, marco));
    }

    /** Continua o anterior, com a casa pronta: reputacao 100, um por casa, a loja que fecha e a casa que esvazia. */
    /** Ferro, ouro e diamante: preco, obras, velocidade, um por povo e gravado. Devolve a mochila com os Dobroes de antes. */
    private static void niveisDoConstrutor(GameTestHelper h, net.minecraftforge.common.util.FakePlayer p, com.povosdomundo.vila.Vilas vilas, com.povosdomundo.vila.Vilas.Vila v) {
        var dobrao = com.povosdomundo.moeda.Moedas.DOBRAO.get();
        int tinha = p.getInventory().countItem(dobrao);
        var torre = com.povosdomundo.vila.Construcao.TORRE_GUARDA;
        var salao = com.povosdomundo.vila.Construcao.SALAO_REI;
        igual(h, v.esquadro(Race.ANAO), com.povosdomundo.vila.Esquadro.FERRO, "comeca com o de ferro");
        igual(h, v.esquadro(Race.ANAO).blocosPorSegundo(), 4, "a velocidade de antes");
        igual(h, vilas.subir(p, v, Race.MORTO), false, "morto-vivo nao constroi");
        Reputacao.gravar(p, Race.ANAO, 60, false);
        igual(h, vilas.subir(p, v, Race.ANAO), false, "so Aliado melhora");
        Reputacao.gravar(p, Race.ANAO, 70, false);
        igual(h, p.getInventory().countItem(dobrao), tinha, "nada cobrado");
        igual(h, vilas.subir(p, v, Race.ANAO), true, "ouro");
        igual(h, p.getInventory().countItem(dobrao), tinha - 30, "o ouro custa 30");
        var ouro = v.esquadro(Race.ANAO);
        igual(h, ouro.faz(torre) && !ouro.faz(salao) && ouro.blocosPorSegundo() == 8, true, "ouro faz as medias, a 8 por segundo");
        p.getInventory().clearOrCountMatchingItems(s -> s.is(dobrao), 1000, p.inventoryMenu.getCraftSlots());
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(59));
        igual(h, vilas.subir(p, v, Race.ANAO), false, "faltou 1 Dobrao");
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(1));
        igual(h, vilas.subir(p, v, Race.ANAO), true, "diamante");
        igual(h, p.getInventory().countItem(dobrao), 0, "o diamante custa 60");
        igual(h, v.esquadro(Race.ANAO).faz(salao) && v.esquadro(Race.ANAO).blocosPorSegundo() == 12, true, "diamante faz todas, a 12 por segundo");
        igual(h, vilas.subir(p, v, Race.ANAO), false, "nao ha depois do diamante");
        igual(h, v.esquadro(Race.ELFO), com.povosdomundo.vila.Esquadro.FERRO, "o do elfo nao muda");
        igual(h, com.povosdomundo.vila.Vilas.ler(vilas.save(new net.minecraft.nbt.CompoundTag())).doJogador(p).esquadro(Race.ANAO), com.povosdomundo.vila.Esquadro.DIAMANTE, "grava o esquadro");
        for (int falta = tinha; falta > 0; falta -= 64) p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(Math.min(64, falta)));
    }

    private static void moradorDaVila(GameTestHelper h, net.minecraftforge.common.util.FakePlayer p, com.povosdomundo.vila.Vilas.Vila v, com.povosdomundo.vila.Obra o, BlockPos marco) {
        ServerLevel level = h.getLevel();
        var vilas = com.povosdomundo.vila.Vilas.de(level.getServer());
        BlockPos canto = o.canto;
        int tinha = p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get());
        Reputacao.gravar(p, Race.ORC, 99, false);
        igual(h, com.povosdomundo.vila.Moradores.chamar(p, v, o, Race.ORC), false, "99 nao basta");
        Reputacao.gravar(p, Race.ORC, 100, false);
        igual(h, com.povosdomundo.vila.Moradores.chamar(p, v, o, Race.MORTO), false, "morto-vivo nao vem");
        igual(h, com.povosdomundo.vila.Moradores.chamar(p, v, o, Race.ORC), true, "orc em casa de anao");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), tinha - 30, "pagou o morador");
        igual(h, com.povosdomundo.vila.Moradores.chamar(p, v, o, Race.ORC), false, "um por casa");
        RaceVillager orc = com.povosdomundo.vila.Moradores.em(level, o);
        igual(h, orc != null && o.caixa().isInside(orc.blockPosition()) && orc.race() == Race.ORC, true, "esta dentro de casa");
        com.povosdomundo.vila.Moradores.cuidar(orc);
        igual(h, orc.isRemoved(), false, "tem casa, fica");
        String nome = orc.getName().getString();
        igual(h, com.povosdomundo.entity.Nomes.de(Race.ORC).contains(nome) && nome.equals(com.povosdomundo.vila.Moradores.nome(level, o)), true, "nome de orc: " + nome);
        String construtor = vilas.nomeDoConstrutor(level, v, Race.ORC);
        igual(h, vilas.nomes().contains(nome) && vilas.nomes().contains(construtor) && !construtor.equals(nome), true, "o construtor tem outro nome");
        var relida = com.povosdomundo.vila.Vilas.ler(vilas.save(new net.minecraft.nbt.CompoundTag()));
        igual(h, relida.nomes().contains(nome) && relida.nomeDoConstrutor(level, relida.doJogador(p), Race.ORC).equals(construtor), true, "os nomes ficam gravados");
        ItemStack etiqueta = new ItemStack(Items.NAME_TAG);
        etiqueta.setHoverName(net.minecraft.network.chat.Component.literal("Bisteca"));
        p.setItemInHand(InteractionHand.MAIN_HAND, etiqueta);
        orc.interact(p, InteractionHand.MAIN_HAND);
        igual(h, com.povosdomundo.vila.Moradores.nome(level, o), "Bisteca", "a etiqueta troca o nome na vila");
        orc.setCustomName(null);      // como quem ja morava na vila antes de haver nomes
        com.povosdomundo.vila.Moradores.cuidar(orc);
        igual(h, orc.getName().getString(), "Bisteca", "sem nome, recebe o da casa");
        var antiga = vilas.save(new net.minecraft.nbt.CompoundTag());
        for (var a : antiga.getList("Vilas", 10)) for (var b : ((net.minecraft.nbt.CompoundTag) a).getList("Obras", 10)) ((net.minecraft.nbt.CompoundTag) b).remove("NomeDoMorador");
        orc.setCustomName(null);
        String novo = com.povosdomundo.vila.Moradores.nome(level, com.povosdomundo.vila.Vilas.ler(antiga).doJogador(p).obras().get(0));
        igual(h, com.povosdomundo.entity.Nomes.de(Race.ORC).contains(novo), true, "vila de antes ganha nome: " + novo);
        com.povosdomundo.vila.Moradores.cuidar(orc);
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Reputacao.gravar(p, Race.ORC, 69, false);
        orc.interact(p, InteractionHand.MAIN_HAND);
        igual(h, orc.getTradingPlayer() == null, true, "loja fechada para quem nao e aliado");
        Reputacao.gravar(p, Race.ORC, 70, false);
        orc.interact(p, InteractionHand.MAIN_HAND);
        igual(h, orc.getTradingPlayer() == p, true, "loja aberta de novo");
        orc.setTradingPlayer(null);
        var salvo = new net.minecraft.nbt.CompoundTag();
        orc.saveWithoutId(salvo);
        igual(h, salvo.contains("Lar"), true, "lembra da casa");
        igual(h, com.povosdomundo.vila.Vilas.ler(vilas.save(new net.minecraft.nbt.CompoundTag())).doJogador(p).obras().get(0).povoDoMorador(), Race.ORC, "a vila lembra dele");
        orc.hurt(level.damageSources().genericKill(), 1000.0F);
        igual(h, o.povoDoMorador() == null, true, "morreu, casa vazia");
        Reputacao.gravar(p, Race.ELFO, 100, false);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(30));
        igual(h, com.povosdomundo.vila.Moradores.chamar(p, v, o, Race.ELFO), true, "outro no lugar");
        RaceVillager elfo = com.povosdomundo.vila.Moradores.em(level, o);
        com.povosdomundo.vila.Moradores.dispensar(level, o);
        igual(h, elfo.isRemoved() && o.povoDoMorador() == null, true, "mandado embora");
        for (int cx = -1; cx <= 1; cx++) for (int cz = -1; cz <= 1; cz++) level.setChunkForced((canto.getX() + 6 >> 4) + cx, (canto.getZ() + 6 >> 4) + cz, false);
        level.setBlockAndUpdate(marco, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        igual(h, vilas.no(marco) == null && vilas.recusa(p, marco.offset(3, 0, 0)) == null && vilas.recusa(p, marco.offset(120, 0, 0)) != null, true, "tirou, e so volta para perto");
        vilas.esquecer(p.getUUID());
        p.getInventory().clearContent();
        h.succeed();
    }

    /** Cada povo vivo tem nomes de sobra, sem repetir entre povos; acabando, vem o segundo do mesmo nome. */
    @GameTest(template = VAZIO, batch = "reputacao_nomes")
    public static void nomesProprios(GameTestHelper h) {
        var todos = new java.util.HashSet<String>();
        var sorte = net.minecraft.util.RandomSource.create(7L);
        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            var nomes = com.povosdomundo.entity.Nomes.de(r);
            for (String n : nomes) igual(h, todos.add(n), true, "nome repetido: " + n);
            var usados = new java.util.HashSet<String>();
            for (int i = 0; i < nomes.size() + 5; i++) igual(h, usados.add(com.povosdomundo.entity.Nomes.sortear(r, sorte, usados)), true, "sem repetir: " + r);
            igual(h, usados.containsAll(nomes) && usados.stream().filter(n -> n.endsWith(" II")).count() == 5, true, "primeiro todos, depois os segundos: " + r);
        }
        h.succeed();
    }

    /** Reputacao, preco e limite; ele luta contra o Campeao de outro povo, come, espera a vez, e o contrato acaba com o tempo ou com a morte. */
    @GameTest(template = VAZIO, batch = "reputacao_contratado", timeoutTicks = 300)
    public static void guerreiroContratado(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.getInventory().clearContent();
        BlockPos aqui = h.absolutePos(new BlockPos(2, 2, 2));
        p.setPos(aqui.getX() + 0.5D, aqui.getY(), aqui.getZ() + 0.5D);
        for (Race r : Race.values()) {
            var classes = Contratados.classes(r);
            igual(h, classes.stream().filter(Contratados::elite).count(), r.hostil() ? 0L : 1L, "um de elite: " + r);
            igual(h, classes.stream().noneMatch(w -> w.style == WarriorType.Style.MAGIC), true, "sem magos: " + r);
        }
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(45));
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ORC_GUERREIRO), false, "neutro nao contrata");
        Reputacao.gravar(p, Race.ORC, 40, false);
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ORC_BERSERKER), false, "amigo nao leva o de elite");
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ANAO_GUARDA), false, "classe de outro povo");
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ORC_GUERREIRO), true, "comum");
        Reputacao.gravar(p, Race.ORC, 90, false);
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ORC_BERSERKER), true, "elite");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 15, "troco");
        igual(h, Contratados.contratar(p, Race.ORC, WarriorType.ORC_GUERREIRO), false, "limite de dois");
        for (int i = 0; i < 20 && Contratados.de(p).size() < 2; i++) Contratados.segundo(p, 2);
        igual(h, Contratados.de(p).size(), 2, "os dois chegaram");
        RaceWarrior comum = Contratados.de(p).get(0), elite = Contratados.de(p).get(1);
        String nome = comum.getName().getString();
        igual(h, com.povosdomundo.entity.Nomes.de(Race.ORC).contains(nome) && Contratados.nomes(p).contains(nome), true, "nome proprio: " + nome);
        igual(h, comum.getMaxHealth(), 66.0F, "vida do comum");
        igual(h, elite.getMaxHealth(), 80.0F, "vida do de elite");
        igual(h, comum.shouldBeSaved() || comum.canAttack(p) || comum.canAttack(elite), false, "nao se grava nem ataca os seus");
        igual(h, comum.hurt(level.damageSources().playerAttack(p), 5.0F) || elite.hurt(level.damageSources().mobAttack(comum), 5.0F), false, "nao se ferem");
        Mob anao = ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ANAO).get().create(level), orc = ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ORC).get().create(level);
        Mob elfo = ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ELFO).get().create(level);
        for (Mob m : new Mob[]{anao, orc, elfo}) m.moveTo(aqui.getX() + 3.5D, aqui.getY(), aqui.getZ() + 0.5D);
        igual(h, comum.canAttack(anao) && anao.canAttack(comum) && comum.canAttack(elfo) && elfo.canAttack(comum), true, "enfrenta o Campeao, mesmo de povo amigo");
        igual(h, comum.canAttack(orc) || orc.canAttack(comum), false, "menos o do proprio povo");
        level.addFreshEntity(anao);
        anao.setTarget(p);
        for (int i = 0; i < 60 && anao.getTarget() == p; i++) {
            anao.invulnerableTime = 0;
            anao.setHealth(anao.getMaxHealth());
            anao.hurt(level.damageSources().mobAttack(elite), 6.0F);
        }
        igual(h, anao.getTarget(), elite, "o Campeao vira para ele");
        anao.discard();
        comum.setHealth(20.0F);
        p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.COOKED_BEEF, 3));
        comum.interact(p, InteractionHand.MAIN_HAND);
        igual(h, comum.getHealth(), 36.0F, "comeu");
        igual(h, p.getMainHandItem().getCount(), 2, "gastou um bife");
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        Contratados.segundo(p, 2);
        Contratados.segundo(p, 1);
        igual(h, elite.isRemoved() && !comum.isRemoved() && Contratados.quantos(p) == 2, true, "com mais gente, o segundo espera");
        comum.discard();
        for (int i = 0; i < 20 && Contratados.de(p).size() < 2; i++) Contratados.segundo(p, 2);
        igual(h, Math.round(Contratados.de(p).get(0).getHealth()), 36, "volta com a vida que tinha");
        igual(h, Contratados.de(p).get(0).getName().getString(), nome, "volta com o mesmo nome");
        RaceWarrior outro = Contratados.de(p).get(1);
        Contratados.encerrar(p, outro);
        igual(h, Contratados.quantos(p), 1, "morto, o contrato acaba");
        for (int i = 0; i < 3700; i++) Contratados.segundo(p, 2);
        igual(h, Contratados.quantos(p), 0, "uma hora de jogo");
        h.succeedWhen(() -> igual(h, outro.isRemoved(), true, "sem contrato, vai embora"));
    }

    /** As cinco nascem inteiras, com cinco mercenarios de povos da casa, sem inimigos entre si; ninguem fica preso, se fere, briga ou sai do salao. */
    @GameTest(template = VAZIO, batch = "tavernas", timeoutTicks = 400)
    public static void tavernasDeMercenarios(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cz = 21000;
        var tavernas = com.povosdomundo.taverna.Taverna.values();
        java.util.Map<Race, Integer> vezes = new java.util.EnumMap<>(Race.class);
        for (var t : tavernas) {
            for (Race a : t.povos) {
                vezes.merge(a, 1, Integer::sum);
                for (Race b : t.povos) igual(h, com.povosdomundo.guerra.Aliancas.inimigos(a, b), false, "inimigos juntos em " + t);
            }
            chunks(level, 21000 + t.ordinal() * 200, cz, 3, true);
        }
        for (Race r : Race.values()) igual(h, vezes.getOrDefault(r, 0) >= 2, !r.hostil(), "em quantas tavernas: " + r);
        int solo = level.getHeight(Heightmap.Types.WORLD_SURFACE, 21000, cz) - 1;
        h.runAfterDelay(20, () -> {
            for (var t : tavernas) {
                int cx = 21000 + t.ordinal() * 200;
                var fonte = level.getServer().createCommandSourceStack().withLevel(level).withPosition(new Vec3(cx, solo + 1, cz));
                igual(h, level.getServer().getCommands().performPrefixedCommand(fonte, "place structure povosdomundo:taverna_" + t.id + " " + cx + " " + (solo + 1) + " " + cz) > 0, true, "comando /place de " + t);
            }
        });
        h.runAfterDelay(220, () -> {
            for (var t : tavernas) {
                int cx = 21000 + t.ordinal() * 200;
                var gente = level.getEntitiesOfClass(RaceWarrior.class, new AABB(cx - 60, solo - 5, cz - 60, cx + 60, solo + 40, cz + 60));
                igual(h, gente.size(), 5, "mercenarios em " + t);
                igual(h, gente.stream().map(RaceWarrior::povo).collect(java.util.stream.Collectors.toSet()), java.util.Set.copyOf(t.povos), "povos em " + t);
                for (RaceWarrior w : gente) {
                    igual(h, w.taverna() == t && Contratados.elite(w.warrior()) && w.isInvulnerable() && w.hasRestriction(), true, "mercenario " + w + " em " + t);
                    igual(h, w.getY() >= solo + 1 && w.getY() < solo + 3, true, "no salao, no maximo em cima de um banco: " + w + " em " + t);
                    igual(h, w.isInWall(), false, "livre: " + w + " em " + t);
                    igual(h, Math.sqrt(w.blockPosition().distSqr(w.getRestrictCenter())) < 6.0D, true, "no salao: " + w + " em " + t);
                    igual(h, gente.stream().anyMatch(w::canAttack), false, "ninguem briga em " + t);
                    w.discard();
                }
                chunks(level, cx, cz, 3, false);
            }
            h.succeed();
        });
    }

    /** O de elite so se contrata na taverna, por um Aliado e com o mercenario por perto; na cidade, o quadro recusa e vende so o comum. */
    @GameTest(template = VAZIO, batch = "taverna_contrato", timeoutTicks = 200)
    public static void eliteSoNaTaverna(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.getInventory().clearContent();
        BlockPos aqui = h.absolutePos(new BlockPos(2, 2, 2));
        p.setPos(aqui.getX() + 0.5D, aqui.getY(), aqui.getZ() + 0.5D);
        p.getInventory().add(com.povosdomundo.moeda.Moedas.dobroes(60));
        Reputacao.gravar(p, Race.ORC, 90, false);
        BlockPos quadro = aqui.offset(1, 0, 1);
        level.setBlockAndUpdate(quadro, QuadroBlock.QUADRO.get().defaultBlockState().setValue(QuadroBlock.POVO, Race.ORC));
        igual(h, Contratados.contratarNaCidade(p, Race.ORC, WarriorType.ORC_BERSERKER), false, "elite na cidade");
        igual(h, Contratados.contratarNaCidade(p, Race.ORC, WarriorType.ORC_GUERREIRO), true, "comum na cidade");
        igual(h, com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.ORC_BERSERKER), false, "sem mercenario por perto");
        igual(h, com.povosdomundo.taverna.Tavernas.perto(level, Race.ORC, quadro) == null, true, "mundo plano nao tem tavernas");
        level.setBlockAndUpdate(quadro, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

        RaceWarrior m = ModEntities.WARRIORS.get(WarriorType.LIZARDFOLK_ESCUDEIRO).get().create(level);
        m.moveTo(aqui.getX() + 3.5D, aqui.getY(), aqui.getZ() + 0.5D);
        m.empregar(com.povosdomundo.taverna.Taverna.PRESA_ESCAMA, 3);
        level.addFreshEntity(m);
        igual(h, m.hurt(level.damageSources().playerAttack(p), 5.0F) || m.canBeLeashed(p) || m.startRiding(p, false), false, "nao se fere nem sai dali");
        igual(h, m.interact(p, InteractionHand.MAIN_HAND).consumesAction(), true, "fala com o jogador");
        igual(h, com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.GOBLIN_BRUTO), false, "povo que nao e da casa");
        igual(h, com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.ORC_GUERREIRO), false, "comum nao fica na taverna");
        igual(h, com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.ANAO_GUERREIRO), false, "neutro com os anoes");
        igual(h, com.povosdomundo.taverna.Tavernas.contratar(p, WarriorType.ORC_BERSERKER), true, "elite na taverna");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 30, "pagou 10 e 20");
        igual(h, Contratados.quantos(p), 2, "os dois contratos");

        var tag = new net.minecraft.nbt.CompoundTag();
        m.saveWithoutId(tag);
        RaceWarrior volta = ModEntities.WARRIORS.get(WarriorType.LIZARDFOLK_ESCUDEIRO).get().create(level);
        volta.load(tag);
        igual(h, volta.taverna() == com.povosdomundo.taverna.Taverna.PRESA_ESCAMA && volta.isInvulnerable(), true, "continua empregado depois de carregar");
        for (RaceWarrior w : Contratados.de(p)) Contratados.encerrar(p, w);
        m.discard();
        h.succeed();
    }

    // ------------------------------------------------------------------ itens dos povos
    /** Cada povo tem material, bussola e quatro pecas com receita; as quatro juntas dao o bonus e misturadas contam povos. */
    @GameTest(template = VAZIO, batch = "conjuntos")
    public static void conjuntosDosPovos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var receitas = level.getRecipeManager();
        Player p = h.makeMockPlayer();
        for (Race r : Race.values()) {
            String povo = r.name().toLowerCase(java.util.Locale.ROOT);
            var feitos = receitas.getRecipes().stream().map(x -> x.getResultItem(level.registryAccess()).getItem()).collect(java.util.stream.Collectors.toSet());
            igual(h, feitos.contains(ModItems.BUSSOLAS.get(r).get()), true, "receita da bussola de " + povo);
            for (var t : net.minecraft.world.item.ArmorItem.Type.values()) {
                ItemStack peca = new ItemStack(ModItems.PECAS.get(r).get(t).get());
                igual(h, feitos.contains(peca.getItem()), true, "receita de " + peca.getItem());
                igual(h, Encaixes.ehPeca(peca), true, "aceita cartas: " + peca.getItem());
                igual(h, ((net.minecraft.world.item.ArmorItem) peca.getItem()).getMaterial().getRepairIngredient().test(new ItemStack(ModItems.MATERIAIS.get(r).get())), true, "conserto com o material");
                p.setItemSlot(t.getSlot(), peca);
            }
            igual(h, com.povosdomundo.SetBonus.completo(p, r), true, "conjunto completo de " + povo);
            igual(h, com.povosdomundo.SetBonus.countRaces(p), 1, "um povo so");
        }
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ModItems.PECAS.get(Race.ORC).get(net.minecraft.world.item.ArmorItem.Type.HELMET).get()));
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(ModItems.ESCUDO_GOBLIN.get()));
        igual(h, com.povosdomundo.SetBonus.countRaces(p), 3, "exilado, orc e goblin");
        // toda arma dos guerreiros se fabrica
        var ids = receitas.getRecipes().stream().map(x -> String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(x.getResultItem(level.registryAccess()).getItem()))).collect(java.util.stream.Collectors.toSet());
        for (WarriorType w : WarriorType.values()) igual(h, ids.contains(w.weapon), true, "receita de " + w.weapon);
        // a agulha guarda a cidade
        ItemStack b = new ItemStack(ModItems.BUSSOLAS.get(Race.ANAO).get());
        igual(h, com.povosdomundo.item.BussolaItem.alvo(b) == null, true, "bussola nova gira a toa");
        com.povosdomundo.item.BussolaItem.apontar(b, new BlockPos(640, 0, -320), 3);
        igual(h, com.povosdomundo.item.BussolaItem.alvo(b).pos(), new BlockPos(640, 0, -320), "cidade guardada");
        h.succeed();
    }

    /** Os bonus dos conjuntos valem na pratica: anao firme, orc furioso, exilado com escudo, morto que cura e guerreiro que deixa material. */
    @GameTest(template = VAZIO, batch = "conjuntos_bonus")
    public static void bonusDosConjuntos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.moveTo(h.absoluteVec(new net.minecraft.world.phys.Vec3(2.5D, 2.0D, 2.5D)));
        java.util.function.Consumer<Race> veste = r -> {
            for (var t : net.minecraft.world.item.ArmorItem.Type.values()) p.setItemSlot(t.getSlot(), new ItemStack(ModItems.PECAS.get(r).get(t).get()));
            net.minecraftforge.event.ForgeEventFactory.onPlayerPostTick(p);
        };
        veste.accept(Race.ANAO);
        igual(h, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) >= 0.7D, true, "anao firme");
        p.setHealth(p.getMaxHealth());
        veste.accept(Race.ORC);
        double cheio = p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        p.setHealth(6.0F);
        veste.accept(Race.ORC);
        igual(h, p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) > cheio * 1.3D, true, "orc bate mais forte ferido");
        veste.accept(Race.EXILADO);
        igual(h, p.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION), true, "escudo de luz");
        p.removeAllEffects();
        veste.accept(Race.MORTO);
        p.setHealth(6.0F);
        int material = 0;
        for (int i = 0; i < 40; i++) {
            RaceWarrior alvo = ModEntities.WARRIORS.get(WarriorType.GOBLIN_SAQUEADOR).get().create(level);
            alvo.moveTo(p.getX(), p.getY(), p.getZ());
            level.addFreshEntity(alvo);
            alvo.hurt(level.damageSources().playerAttack(p), 500.0F);
        }
        igual(h, p.getHealth() > 9.9F, true, "morto-vivo recupera vida ao matar: " + p.getHealth());
        for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, p.getBoundingBox().inflate(6.0D))) {
            if (e.getItem().is(ModItems.MATERIAIS.get(Race.GOBLIN).get())) material += e.getItem().getCount();
            e.discard();
        }
        igual(h, material >= 5, true, "sucata deixada por 40 goblins: " + material);
        p.getInventory().clearContent();
        p.setHealth(p.getMaxHealth());
        h.succeed();
    }

    // ------------------------------------------------------------------ idioma
    /** Com o jogo em ingles (ou em qualquer idioma que o mod nao tenha) os textos do mod continuam em portugues. */
    @GameTest(template = VAZIO)
    public static void sempreEmPortugues(GameTestHelper h) throws java.io.IOException {
        for (String dono : new String[]{PovosDoMundo.MOD_ID, "minecraft"}) {
            var pt = lerJson("/assets/" + dono + "/lang/pt_br.json");
            var en = lerJson("/assets/" + dono + "/lang/en_us.json");
            igual(h, en.size(), pt.size(), "textos de " + dono);
            for (String k : pt.keySet()) igual(h, en.has(k) ? en.get(k).getAsString() : null, pt.get(k).getAsString(), k);
        }
        // o servidor de testes roda em ingles: a charada tem de sair em portugues mesmo assim
        var pt = lerJson("/assets/" + PovosDoMundo.MOD_ID + "/lang/pt_br.json");
        for (String k : new String[]{"contrato.povosdomundo.viuva.charada", "tooltip.povosdomundo.picareta_eco"})
            igual(h, net.minecraft.network.chat.Component.translatable(k).getString(), pt.get(k).getAsString(), "no jogo: " + k);
        h.succeed();
    }

    // ------------------------------------------------------------------ guia e missoes
    @GameTest(template = VAZIO)
    public static void livroCompleto(GameTestHelper h) throws Exception {
        java.util.Map<?, ?> pt;
        try (var in = PovosDoMundo.class.getResourceAsStream("/assets/povosdomundo/lang/pt_br.json")) {
            pt = new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8), java.util.Map.class);
        }
        for (String k : new String[]{"adormecido", "trancado", "chamar", "ocupada", "pacifico", "acordou", "vencido", "vencido_todos"}) igual(h, pt.containsKey("arena.povosdomundo." + k), true, "aviso da arena: " + k);
        for (NivelCarta n : NivelCarta.values()) igual(h, pt.containsKey("carta.povosdomundo.nivel." + n.id), true, "nome do nivel " + n);
        java.util.Set<String> criaturas = new java.util.HashSet<>();
        for (var c : com.povosdomundo.guia.GuiaConteudo.capitulos()) {
            igual(h, pt.containsKey(c.titulo()), true, "titulo do capitulo " + c.id());
            for (var pag : c.paginas()) {
                igual(h, pt.containsKey(pag.titulo()) && pt.containsKey(pag.texto()), true, "textos da pagina " + pag.id());
                igual(h, pag.itemDoIcone().isEmpty(), false, "icone da pagina " + pag.id());
                if (pag.criatura() != null) criaturas.add(pag.criatura());
            }
        }
        for (TipoCarta t : TipoCarta.values()) {
            igual(h, PovosDoMundo.class.getResource("/assets/povosdomundo/textures/gui/carta/cenario_" + t.cenario() + ".png") != null, true, "cenario de " + t);
        }
        for (TipoCarta t : TipoCarta.values()) igual(h, criaturas.contains(t.id), true, "criatura no livro: " + t);
        Player p = h.makeMockPlayer();
        com.povosdomundo.guia.GuiaEventos.entregar(p);
        com.povosdomundo.guia.GuiaEventos.entregar(p);
        igual(h, p.getInventory().countItem(ModItems.LIVRO_DOS_POVOS.get()), 1, "livros recebidos");
        h.succeed();
    }

    /** O Ender Dragon vira o Jakiro sem perder nada do jogo: alterna o sopro, queima, gela e deixa a carta uma vez so. */
    @GameTest(template = VAZIO)
    public static void jakiroQueimaEGela(GameTestHelper h) throws Exception {
        ServerLevel level = h.getLevel();
        try (var in = PovosDoMundo.class.getResourceAsStream("/assets/minecraft/lang/pt_br.json")) {
            var nomes = new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8), java.util.Map.class);
            igual(h, nomes.get("entity.minecraft.ender_dragon"), "Jakiro", "nome do dragao");
        }
        BlockPos chao = h.absolutePos(new BlockPos(1, 2, 1));
        var dragao = EntityType.ENDER_DRAGON.create(level);
        dragao.moveTo(chao.getX() + 0.5D, chao.getY(), chao.getZ() + 0.5D);
        Boolean[] sopros = new Boolean[3];
        for (int i = 0; i < 3; i++) {
            var nuvem = new net.minecraft.world.entity.AreaEffectCloud(level, dragao.getX(), dragao.getY(), dragao.getZ());
            nuvem.setOwner(dragao);
            nuvem.setDuration(1);
            level.addFreshEntity(nuvem);
            sopros[i] = com.povosdomundo.jakiro.Jakiro.gelo(nuvem);
            igual(h, sopros[i] != null, true, "sopro com elemento");
            igual(h, nuvem.getOwner() == dragao, true, "o frasco vazio ainda reconhece o sopro");
            var porco = EntityType.PIG.create(level);
            porco.moveTo(dragao.getX(), dragao.getY(), dragao.getZ());
            igual(h, porco.hurt(level.damageSources().indirectMagic(nuvem, dragao), 1.0F), true, "o sopro fere");
            igual(h, porco.isOnFire(), !sopros[i], "fogo queima");
            igual(h, porco.getTicksFrozen() > 0, (boolean) sopros[i], "gelo congela");
            nuvem.discard();
        }
        igual(h, sopros[0] != sopros[1].booleanValue() && sopros[0].equals(sopros[2]), true, "uma cabeca de cada vez");

        var comum = new net.minecraft.world.entity.AreaEffectCloud(level, dragao.getX(), dragao.getY(), dragao.getZ());
        comum.setDuration(1);
        level.addFreshEntity(comum);
        igual(h, com.povosdomundo.jakiro.Jakiro.gelo(comum) == null, true, "nuvem de pocao comum nao muda");
        comum.discard();

        double antes = dragao.head.getBoundingBox().getXsize();
        com.povosdomundo.jakiro.Jakiro.alargarCabeca(dragao);
        com.povosdomundo.jakiro.Jakiro.alargarCabeca(dragao);
        igual(h, Math.abs(dragao.head.getBoundingBox().getXsize() - antes - 1.5D) < 0.01D, true, "a caixa cobre as duas cabecas e nao cresce sem parar");

        // golpes com a carta: sempre um dos dois, nunca os dois
        int fogo = 0, gelo = 0;
        for (int i = 0; i < 40; i++) {
            var porco = EntityType.PIG.create(level);
            com.povosdomundo.jakiro.Jakiro.golpe(dragao, porco);
            if (porco.isOnFire()) fogo++;
            if (porco.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) gelo++;
        }
        igual(h, fogo + gelo, 40, "todo golpe tem um elemento");
        igual(h, fogo > 5 && gelo > 5, true, "os dois elementos aparecem: " + fogo + "/" + gelo);

        dragao.dragonDeathTime = 199;
        for (int i = 0; i < 2; i++) net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent(dragao));
        var cartas = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, dragao.getBoundingBox().inflate(3.0D), i -> i.getItem().is(Cartas.item(TipoCarta.JAKIRO, NivelCarta.BOSS)));
        igual(h, cartas.size(), 1, "uma carta por dragao");
        cartas.forEach(net.minecraft.world.entity.Entity::discard);

        try (var in = PovosDoMundo.class.getResourceAsStream("/assets/povosdomundo/lang/pt_br.json")) {
            var textos = new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8), java.util.Map.class);
            for (int i = 0; i < com.povosdomundo.jakiro.Jakiro.FALAS; i++) igual(h, textos.containsKey("historia.povosdomundo.jakiro." + i), true, "fala " + i);
        }
        Player ouvinte = h.makeMockPlayer();
        igual(h, com.povosdomundo.jakiro.Jakiro.primeiraVez(ouvinte), true, "ouve na primeira vitoria");
        igual(h, com.povosdomundo.jakiro.Jakiro.primeiraVez(ouvinte), false, "nao repete a historia");
        h.succeed();
    }

    /** Do nivel 1 ao 5: custo exato, cartas guardadas, dano, armadura, flecha e escudo. */
    @GameTest(template = VAZIO)
    public static void forjaMelhoraAteCinco(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, "forja_povos")).isPresent(), true, "receita da forja");
        Player p = h.makeMockPlayer();
        var menu = new com.povosdomundo.forja.ForjaMenu(1, p.getInventory());
        ItemStack adaga = lendaria(ModItems.ADAGA_SERRILHADA.get(), TipoCarta.LICH);
        adaga.setDamageValue(7);
        double antes = dano(adaga);
        double[] vezes = {1.10D, 1.20D, 1.35D, 1.50D};
        menu.getSlot(0).set(adaga);
        for (var n : com.povosdomundo.forja.Melhoria.NIVEIS) {
            igual(h, menu.getSlot(3).hasItem(), false, "sem material nao sai nada");
            igual(h, menu.getSlot(1).mayPlace(new ItemStack(net.minecraft.world.item.Items.DIRT)), false, "terra nao entra");
            menu.getSlot(1).set(new ItemStack(n.minerio(), n.quantos()));
            menu.getSlot(2).set(new ItemStack(n.apoio(), n.quantosApoio() - 1));
            igual(h, menu.getSlot(3).hasItem(), false, "falta um para o nivel " + n.numero());
            menu.getSlot(2).set(new ItemStack(n.apoio(), n.quantosApoio() + 3));
            ItemStack pronto = menu.getSlot(3).getItem().copy();
            igual(h, com.povosdomundo.forja.Melhoria.nivel(pronto), n.numero(), "nivel do resultado");
            igual(h, Encaixes.cartas(pronto).size(), 1, "a carta fica");
            igual(h, pronto.getDamageValue(), 7, "o desgaste continua igual");
            igual(h, Math.abs(dano(pronto) - antes * vezes[n.numero() - 2]) < 1.0E-4D, true, "dano no nivel " + n.numero() + ": " + dano(pronto));
            menu.getSlot(3).onTake(p, pronto);
            igual(h, menu.getSlot(0).hasItem(), false, "o item antigo some");
            igual(h, menu.getSlot(1).getItem().getCount(), 0, "minerio gasto");
            igual(h, menu.getSlot(2).getItem().getCount(), 3, "o troco fica");
            menu.getSlot(2).set(ItemStack.EMPTY);
            menu.getSlot(0).set(pronto);
        }
        igual(h, menu.proximo() == null, true, "cinco e o maximo");
        menu.getSlot(0).set(ItemStack.EMPTY);

        // com shift: o item e os materiais acham o proprio lugar e o resultado vai para a mochila
        p.getInventory().clearContent();
        p.getInventory().setItem(9, new ItemStack(ModItems.PEITORAL_ANAO.get()));
        p.getInventory().setItem(10, new ItemStack(net.minecraft.world.item.Items.COAL, 5));
        p.getInventory().setItem(11, new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 5));
        for (int i = 0; i < 3; i++) menu.quickMoveStack(p, 4 + i);
        igual(h, menu.getSlot(3).hasItem(), true, "peitoral pronto para subir");
        menu.quickMoveStack(p, 3);
        ItemStack peitoral = ItemStack.EMPTY;
        for (int i = 0; i < 36; i++) if (p.getInventory().getItem(i).is(ModItems.PEITORAL_ANAO.get())) peitoral = p.getInventory().getItem(i);
        igual(h, com.povosdomundo.forja.Melhoria.nivel(peitoral), 2, "peitoral melhorado na mochila");
        igual(h, menu.getSlot(0).hasItem() || menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem(), false, "nada sobrou na forja");
        igual(h, armadura(peitoral) - armadura(new ItemStack(ModItems.PEITORAL_ANAO.get())), 0.5D, "armadura a mais");

        ItemStack escudo = new ItemStack(ModItems.ESCUDO_GOBLIN.get());
        int durava = escudo.getMaxDamage();
        igual(h, com.povosdomundo.forja.Melhoria.comNivel(escudo, 5).getMaxDamage(), durava * 2, "escudo no nivel 5");

        var atirador = EntityType.ZOMBIE.create(level);
        atirador.setItemSlot(EquipmentSlot.MAINHAND, com.povosdomundo.forja.Melhoria.comNivel(new ItemStack(ModItems.ARCO_ORC.get()), 5));
        BlockPos alto = h.absolutePos(new BlockPos(1, 3, 1));
        var flecha = new net.minecraft.world.entity.projectile.Arrow(level, alto.getX() + 0.5D, alto.getY(), alto.getZ() + 0.5D);
        flecha.setOwner(atirador);
        double base = flecha.getBaseDamage();
        level.addFreshEntity(flecha);
        igual(h, Math.abs(flecha.getBaseDamage() - base * 1.5D) < 1.0E-6D, true, "flecha do arco no nivel 5: " + flecha.getBaseDamage());
        flecha.discard();
        h.succeed();
    }

    /** O numero que a arma mostra: o dano dela mais o 1 da mao vazia. */
    private static double dano(ItemStack arma) {
        return 1.0D + soma(arma, EquipmentSlot.MAINHAND, net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
    }

    private static double armadura(ItemStack peca) {
        return soma(peca, EquipmentSlot.CHEST, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
    }

    private static double soma(ItemStack item, EquipmentSlot onde, net.minecraft.world.entity.ai.attributes.Attribute atributo) {
        return item.getAttributeModifiers(onde).get(atributo).stream().mapToDouble(net.minecraft.world.entity.ai.attributes.AttributeModifier::getAmount).sum();
    }

    /** Modelo 3D que herda de item/generated e ignorado pelo jogo, e o item fica invisivel. */
    @GameTest(template = VAZIO)
    public static void modelosVisiveis(GameTestHelper h) throws Exception {
        int com3d = 0;
        for (var e : net.minecraftforge.registries.ForgeRegistries.ITEMS.getEntries()) {
            var id = e.getKey().location();
            if (!id.getNamespace().equals(PovosDoMundo.MOD_ID)) continue;
            try (var in = PovosDoMundo.class.getResourceAsStream("/assets/povosdomundo/models/item/" + id.getPath() + ".json")) {
                igual(h, in != null, true, "modelo de " + id);
                var m = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                if (!m.has("elements")) continue;
                igual(h, m.has("parent"), false, "modelo 3D com parent, que o esconde: " + id);
                com3d++;
            }
        }
        igual(h, com3d >= 16, true, "itens 3D: " + com3d);
        h.succeed();
    }

    @GameTest(template = VAZIO)
    public static void missoesInstalamUmaVez(GameTestHelper h) throws Exception {
        java.nio.file.Path pasta = java.nio.file.Files.createTempDirectory("povos");
        java.nio.file.Path arquivo = pasta.resolve("ftbquests/quests/chapters/povosdomundo.snbt");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), true, "primeira copia");
        igual(h, java.nio.file.Files.size(arquivo) > 1000, true, "arquivo de missoes");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), false, "nao copia de novo a mesma versao");
        // quem ja tinha o capitulo, mesmo editado, ganha so as missoes novas, uma vez
        java.nio.file.Path marca = pasta.resolve("povosdomundo-missoes-instaladas.txt");
        java.nio.file.Files.writeString(marca, "marca da versao 0.10");
        java.nio.file.Files.writeString(arquivo, "{\n\tquests: [\n\t\t{\n\t\t\tid: \"50564D0000000052\"\n\t\t\ttitle: \"Editada\"\n\t\t}\n\t]\n}\n");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), true, "recebe as missoes novas");
        String junto = java.nio.file.Files.readString(arquivo);
        igual(h, junto.contains("Editada") && junto.contains("cidade_orc") && junto.contains("cidade_morto") && junto.contains("cidade_exilado") && junto.contains("povosdomundo:arena") && !junto.contains("cidade_goblin"), true, "so as novas, sem mexer no resto");
        // o capitulo antigo ganha o nome novo do mod, uma vez; titulo que o jogador trocou fica
        java.nio.file.Files.writeString(arquivo, "{\n\ttitle: \"Povos do Mundo\"\n\tquests: [ ]\n}\n");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), true, "troca o titulo antigo");
        igual(h, java.nio.file.Files.readString(arquivo).contains("title: \"Crônicas de Octária\""), true, "titulo novo");
        java.nio.file.Files.writeString(arquivo, "{\n\ttitle: \"Meu titulo\"\n\tquests: [ ]\n}\n");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), false, "titulo do jogador fica");
        java.nio.file.Files.writeString(arquivo, "{\n\tquests: [ ]\n}\n");
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), false, "nao recria missao que o jogador apagou");
        java.nio.file.Files.delete(arquivo);
        igual(h, com.povosdomundo.integracao.MissoesFtb.instalar(pasta), false, "nao recria o que o jogador apagou");
        // todo item e criatura citados nas missoes precisam existir
        String texto;
        try (var in = PovosDoMundo.class.getResourceAsStream("/ftbquests/povosdomundo.snbt")) {
            texto = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        var m = java.util.regex.Pattern.compile("(item|icon|entity|structure): \"([a-z_]+:[a-z_]+)\"").matcher(texto);
        int n = 0;
        while (m.find()) {
            var id = new net.minecraft.resources.ResourceLocation(m.group(2));
            boolean existe = switch (m.group(1)) {
                case "entity" -> net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.containsKey(id);
                case "structure" -> h.getLevel().registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).containsKey(id);
                default -> net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(id);
            };
            igual(h, existe, true, "existe " + id);
            n++;
        }
        igual(h, n > 60, true, "referencias conferidas: " + n);
        h.succeed();
    }

    /** So confere de verdade quando o FTB Quests esta instalado (gradlew runGameTestServer -Pftb). */
    @GameTest(template = VAZIO)
    public static void ftbQuestsLeOCapitulo(GameTestHelper h) throws Exception {
        if (net.minecraftforge.fml.ModList.get().isLoaded("ftbquests")) {
            Class<?> arquivo = Class.forName("dev.ftb.mods.ftbquests.quest.ServerQuestFile");
            Object missoes = arquivo.getField("INSTANCE").get(null);
            Object capitulo = null;
            for (Object c : (java.util.List<?>) arquivo.getMethod("getAllChapters").invoke(missoes)) {
                if ("povosdomundo".equals(c.getClass().getMethod("getFilename").invoke(c))) capitulo = c;
            }
            igual(h, capitulo != null, true, "capitulo carregado pelo FTB Quests");
            var lista = (java.util.List<?>) capitulo.getClass().getMethod("getQuests").invoke(capitulo);
            igual(h, lista.size(), 67, "missoes carregadas");
            int comDependencia = 0;
            for (Object q : lista) {
                igual(h, ((java.util.Collection<?>) q.getClass().getMethod("getTasks").invoke(q)).isEmpty(), false, "tarefas da missao");
                if ((boolean) q.getClass().getMethod("hasDependencies").invoke(q)) comDependencia++;
            }
            igual(h, comDependencia, 66, "missoes ligadas a uma anterior");
            com.mojang.logging.LogUtils.getLogger().info("FTB Quests leu o capitulo Cronicas de Octaria: {} missoes", lista.size());
        }
        h.succeed();
    }

    // ------------------------------------------------------------------ animacoes
    /** Toda classe tem um jeito de lutar proprio da arma, e toda arma de perto tem ficha para o Better Combat. */
    @GameTest(template = VAZIO)
    public static void golpePorArma(GameTestHelper h) {
        for (WarriorType w : WarriorType.values()) {
            igual(h, Golpe.de(w) == Golpe.MAOS, false, "golpe sem arma em " + w.id);
            igual(h, Golpe.de(w).aDistancia(), w.style == WarriorType.Style.BOW, "golpe a distancia em " + w.id);
        }
        boolean combate = net.minecraftforge.fml.ModList.get().isLoaded("bettercombat");
        int fichas = 0;
        for (var item : ForgeRegistries.ITEMS.getValues()) {
            var id = ForgeRegistries.ITEMS.getKey(item);
            if (!PovosDoMundo.MOD_ID.equals(id.getNamespace()) || !(item instanceof net.minecraft.world.item.TieredItem)) continue;
            igual(h, PovosGameTests.class.getResource("/data/povosdomundo/weapon_attributes/" + id.getPath() + ".json") != null,
                    true, "ficha de combate de " + id);
            if (combate) igual(h, fichaCarregada(new ItemStack(item)), true, "Better Combat leu " + id);
            fichas++;
        }
        com.mojang.logging.LogUtils.getLogger().info("Fichas de combate: {} (Better Combat instalado: {})", fichas, combate);
        h.succeed();
    }

    private static boolean fichaCarregada(ItemStack arma) {
        try {
            return Class.forName("net.bettercombat.logic.WeaponRegistry").getMethod("getAttributes", ItemStack.class).invoke(null, arma) != null;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Better Combat mudou por dentro", e);
        }
    }

    /** O terremoto do Troll avisa antes: ninguem se machuca enquanto ele ergue os bracos. */
    @GameTest(template = VAZIO, timeoutTicks = 300)
    public static void trollAvisa(GameTestHelper h) {
        Troll troll = h.spawn(ModEntities.TROLL.get(), 1, 2, 1);
        var golem = h.spawn(net.minecraft.world.entity.EntityType.IRON_GOLEM, 3, 2, 1);
        golem.setNoAi(true);
        troll.setTarget(golem);
        float[] vida = {-1.0F};
        h.onEachTick(() -> {
            if (troll.preparando()) {
                if (vida[0] < 0.0F) vida[0] = golem.getHealth();
                igual(h, golem.getHealth(), vida[0], "vida durante o aviso");
            } else if (vida[0] > 0.0F) {
                igual(h, golem.getHealth() < vida[0], true, "dano no impacto");
                h.succeed();
            }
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

    @GameTest(template = VAZIO, batch = "cidade_orc", timeoutTicks = 400)
    public static void cidadeOrc(GameTestHelper h) { cidade(h, "orc", Race.ORC, 6); }

    /**
     * As catacumbas descem 25 blocos e o mundo de teste tem 4 de chao, por isso elas sao montadas no alto e sem /place structure.
     * O Campeao nasce no segundo andar e, sem jogador por perto, todos continuam vivos (os presos fora da vista dos mortos).
     */
    @GameTest(template = VAZIO, batch = "cidade_morto", timeoutTicks = 500)
    public static void catacumbasDosMortos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cx = 8000, cz = 3000;
        chunks(level, cx, cz, 8, true);
        int fundo = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz), solo = fundo + 30;
        h.runAfterDelay(20, () -> {
            var fonte = level.getServer().createCommandSourceStack().withLevel(level).withPosition(new Vec3(cx, solo + 1, cz));
            int ok = level.getServer().getCommands().performPrefixedCommand(fonte,
                    "place template povosdomundo:morto/cidade " + (cx - 34) + " " + (solo - 25) + " " + (cz - 34));
            igual(h, ok > 0, true, "comando /place das catacumbas");
        });
        AABB area = new AABB(cx - 128, fundo - 4, cz - 128, cx + 128, solo + 40, cz + 128);
        h.runAfterDelay(26, () -> {
            var c = level.getEntitiesOfClass(RaceChampion.class, area);
            igual(h, c.size(), 1, "campeoes nas catacumbas");
            igual(h, c.get(0).blockPosition().getY(), solo - 23, "altura da sala do trono");
        });
        h.runAfterDelay(200, () -> {
            igual(h, level.getEntitiesOfClass(RaceChampion.class, area).size(), 1, "campeao continua la");
            igual(h, level.getEntitiesOfClass(RaceVillager.class, area, v -> v.race() != Race.MORTO).size(), 2, "presos vivos");
            igual(h, level.getEntitiesOfClass(RaceVillager.class, area, v -> v.race() == Race.MORTO).size(), 2, "coveiros vivos");
            int mortos = level.getEntitiesOfClass(RaceWarrior.class, area, w -> w.hostil() && w.isPersistenceRequired()).size();
            igual(h, mortos >= 20, true, "guarda das catacumbas: " + mortos);
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, area)) e.discard();
            chunks(level, cx, cz, 8, false);
            h.succeed();
        });
    }

    /** Gerada pelo mundo, a cripta fica rente ao chao e o resto embaixo dele. */
    @GameTest(template = VAZIO)
    public static void criptaNaAlturaDoChao(GameTestHelper h) { profundidade(h, "cidade_morto", 25); }

    /** O casco fica meio enterrado, com a neve da cratera na altura do chao. */
    @GameTest(template = VAZIO)
    public static void naveNaAlturaDoChao(GameTestHelper h) { profundidade(h, "cidade_exilado", 8); }

    private static void profundidade(GameTestHelper h, String nome, int fundo) {
        ServerLevel level = h.getLevel();
        int cx = 8000, cz = 5000;
        level.getChunk(cx >> 4, cz >> 4);
        int solo = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz) - 1;
        var estrutura = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE)
                .get(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, nome));
        var gerador = level.getChunkSource().getGenerator();
        var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(),
                level.getStructureManager(), level.getSeed(), new net.minecraft.world.level.ChunkPos(cx >> 4, cz >> 4), 0, level, b -> true);
        igual(h, inicio.isValid(), true, nome + " gerada");
        igual(h, inicio.getPieces().get(0).getBoundingBox().minY(), solo - fundo, "fundo de " + nome);
        h.succeed();
    }

    // ------------------------------------------------------------------ mortos-vivos
    /** Tira as criaturas que sobraram de testes anteriores: elas entrariam na luta. */
    private static void limpar(GameTestHelper h) {
        AABB area = new AABB(h.absolutePos(BlockPos.ZERO)).inflate(64.0D);
        for (Mob m : h.getLevel().getEntitiesOfClass(Mob.class, area)) m.discard();
    }

    /** Hostis com quem encontram, em paz entre si, e o coveiro nao e alvo de ninguem. */
    @GameTest(template = VAZIO, batch = "mortos_hostis", timeoutTicks = 300)
    public static void mortosAtacamPovos(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        level.setDayTime(18000);
        var goblin = h.spawn(ModEntities.GOBLIN.get(), 1, 2, 1);
        var coveiro = h.spawn(ModEntities.MORTO.get(), 3, 2, 1);
        var bruto = h.spawn(ModEntities.WARRIORS.get(WarriorType.GOBLIN_BRUTO).get(), 1, 2, 3);
        var carnical = h.spawn(ModEntities.WARRIORS.get(WarriorType.MORTO_CARNICAL).get(), 3, 2, 3);
        var arqueiro = h.spawn(ModEntities.WARRIORS.get(WarriorType.MORTO_ARQUEIRO).get(), 2, 2, 2);
        igual(h, carnical.canAttack(arqueiro), false, "mortos nao brigam entre si");
        igual(h, coveiro.canBeSeenAsEnemy(), false, "coveiro fora da mira dos zumbis");
        igual(h, carnical.getMobType() == net.minecraft.world.entity.MobType.UNDEAD && coveiro.getMobType() == net.minecraft.world.entity.MobType.UNDEAD, true, "tipo morto-vivo");
        h.succeedWhen(() -> {
            var a = carnical.getTarget();
            igual(h, a == goblin || a == bruto, true, "alvo do carnical: " + a);
            igual(h, bruto.getTarget() == carnical || bruto.getTarget() == arqueiro, true, "alvo do bruto: " + bruto.getTarget());
            igual(h, carnical.getTarget() == coveiro || arqueiro.getTarget() == coveiro || bruto.getTarget() == coveiro, false, "coveiro em paz");
        });
    }

    /** De dia queimam, menos o Campeao e o coveiro. */
    @GameTest(template = VAZIO, batch = "mortos_sol", timeoutTicks = 400)
    public static void mortosQueimamNoSol(GameTestHelper h) {
        h.getLevel().setDayTime(6000);
        var cavaleiro = h.spawnWithNoFreeWill(ModEntities.WARRIORS.get(WarriorType.MORTO_CAVALEIRO).get(), new BlockPos(1, 2, 1));
        var campeao = h.spawnWithNoFreeWill(ModEntities.CHAMPIONS.get(com.povosdomundo.entity.ChampionType.CAMPEAO_MORTO).get(), new BlockPos(3, 2, 1));
        var coveiro = h.spawnWithNoFreeWill(ModEntities.MORTO.get(), new BlockPos(1, 2, 3));
        h.succeedWhen(() -> {
            igual(h, cavaleiro.isOnFire(), true, "cavaleiro queimando");
            igual(h, campeao.isOnFire() || coveiro.isOnFire(), false, "campeao e coveiro nao queimam");
        });
    }

    /** O Necromante ergue um Carnical, que ao cair nao deixa nada. */
    @GameTest(template = VAZIO, batch = "mortos_ritual", timeoutTicks = 400)
    public static void necromanteErgueMortos(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        level.setDayTime(18000);
        var golem = h.spawn(net.minecraft.world.entity.EntityType.IRON_GOLEM, 1, 2, 1);
        golem.setNoAi(true);
        golem.setInvulnerable(true);
        var necromante = h.spawn(ModEntities.WARRIORS.get(WarriorType.MORTO_NECROMANTE).get(), 3, 2, 3);
        h.onEachTick(() -> {
            if (necromante.getTarget() == null) necromante.setTarget(golem);
            var erguidos = level.getEntitiesOfClass(RaceWarrior.class, necromante.getBoundingBox().inflate(16.0D),
                    w -> w.isAlive() && w.getPersistentData().getBoolean(RaceWarrior.NBT_ERGUIDO));
            if (erguidos.isEmpty()) return;
            igual(h, erguidos.size(), 1, "um por vez");
            var m = erguidos.get(0);
            igual(h, m.warrior(), WarriorType.MORTO_CARNICAL, "quem foi erguido");
            igual(h, m.shouldDropExperience(), false, "erguido sem experiencia");
            var caidos = new java.util.ArrayList<ItemEntity>();
            boolean cancelado = net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDropsEvent(
                    m, level.damageSources().generic(), caidos, 0, true));
            igual(h, cancelado, true, "erguido sem itens");
            m.discard();
            necromante.discard();
            h.succeed();
        });
    }

    @GameTest(template = VAZIO, batch = "mortos_cartas")
    public static void cartasDosMortos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Player p = h.makeMockPlayer();
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.ESPADA_TUMBA.get(), TipoCarta.MORTO_ARQUEIRO, TipoCarta.MORTO_NECROMANTE, TipoCarta.CAMPEAO_MORTO));
        var golpe = level.damageSources().playerAttack(p);
        var zumbi = h.spawnWithNoFreeWill(net.minecraft.world.entity.EntityType.ZOMBIE, new BlockPos(1, 2, 1));
        zumbi.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        float vida = zumbi.getHealth();
        zumbi.hurt(golpe, 10.0F);
        igual(h, perto(vida - zumbi.getHealth(), 11.8D), true, "18% a mais em morto-vivo: " + (vida - zumbi.getHealth()));
        Javali j = alvo(h, 0.0D);
        vida = j.getHealth();
        j.hurt(golpe, 10.0F);
        igual(h, perto(vida - j.getHealth(), 10.0D), true, "dano normal no javali: " + (vida - j.getHealth()));
        igual(h, net.minecraftforge.event.ForgeEventFactory.getExperienceDrop(j, p, 100), 120, "20% a mais de experiencia");

        p.setHealth(10.0F);
        zumbi.invulnerableTime = 0;
        zumbi.hurt(golpe, 100.0F);
        igual(h, zumbi.isDeadOrDying() && perto(p.getHealth(), 12.0D), true, "um coracao por vitoria: " + p.getHealth());

        Javali k = alvo(h, 0.0D);
        k.setItemSlot(EquipmentSlot.CHEST, lendaria(ModItems.PEITORAL_ANAO.get(), TipoCarta.MORTO_CAVALEIRO, TipoCarta.MORTO_CARNICAL));
        vida = k.getHealth();
        k.hurt(level.damageSources().arrow(new Arrow(level, p), p), 10.0F);
        igual(h, perto(vida - k.getHealth(), 9.2D), true, "flecha com 8% de protecao: " + (vida - k.getHealth()));
        k.setHealth(k.getMaxHealth());
        k.invulnerableTime = 0;
        vida = k.getHealth();
        k.hurt(level.damageSources().fall(), 10.0F);
        igual(h, perto(vida - k.getHealth(), 6.5D), true, "queda com 35% de protecao: " + (vida - k.getHealth()));
        h.succeed();
    }

    // ------------------------------------------------------------------ exilados
    /** Montada no alto: o bico desce 8 blocos e o mundo de teste tem 4 de chao. O Campeao espera na ponte. */
    @GameTest(template = VAZIO, batch = "cidade_exilado", timeoutTicks = 500)
    public static void naveDosExilados(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int cx = 9000, cz = 3000;
        chunks(level, cx, cz, 8, true);
        int solo = level.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz) + 20;
        AABB area = new AABB(cx - 128, solo - 24, cz - 128, cx + 128, solo + 40, cz + 128);
        h.runAfterDelay(20, () -> {
            var fonte = level.getServer().createCommandSourceStack().withLevel(level).withPosition(new Vec3(cx, solo + 1, cz));
            int ok = level.getServer().getCommands().performPrefixedCommand(fonte,
                    "place template povosdomundo:exilado/cidade " + (cx - 28) + " " + (solo - 8) + " " + (cz - 36));
            igual(h, ok > 0, true, "comando /place da nave");
        });
        h.runAfterDelay(26, () -> {
            var c = level.getEntitiesOfClass(RaceChampion.class, area);
            igual(h, c.size(), 1, "campeoes na nave");
            igual(h, c.get(0).blockPosition().getY(), solo - 4, "altura da ponte");
        });
        h.runAfterDelay(200, () -> {
            igual(h, level.getEntitiesOfClass(RaceChampion.class, area).size(), 1, "campeao continua la");
            igual(h, level.getEntitiesOfClass(RaceVillager.class, area, v -> v.race() != Race.EXILADO).size(), 3, "2 presos e 1 mercador de fora");
            igual(h, level.getEntitiesOfClass(RaceVillager.class, area, v -> v.race() == Race.EXILADO).size(), 4, "moradores da nave");
            igual(h, level.getEntitiesOfClass(RaceWarrior.class, area, w -> !(w instanceof RaceChampion) && w.warrior().race == Race.EXILADO).size(), 7, "guarda da nave");
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, area)) e.discard();
            chunks(level, cx, cz, 8, false);
            h.succeed();
        });
    }

    /** O Curandeiro ergue o cajado e cura 8 de vida dos feridos do proprio povo, e so deles. */
    @GameTest(template = VAZIO, batch = "exilados_cura", timeoutTicks = 200)
    public static void curandeiroCuraAliados(GameTestHelper h) {
        limpar(h);
        var vindicante = h.spawnWithNoFreeWill(ModEntities.WARRIORS.get(WarriorType.EXILADO_VINDICANTE).get(), new BlockPos(1, 2, 1));
        var morador = h.spawnWithNoFreeWill(ModEntities.EXILADO.get(), new BlockPos(3, 2, 1));
        var bruto = h.spawnWithNoFreeWill(ModEntities.WARRIORS.get(WarriorType.GOBLIN_BRUTO).get(), new BlockPos(1, 2, 3));
        var curandeiro = h.spawn(ModEntities.WARRIORS.get(WarriorType.EXILADO_CURANDEIRO).get(), 3, 2, 3);
        vindicante.setHealth(20.0F);
        morador.setHealth(5.0F);
        bruto.setHealth(10.0F);
        h.succeedWhen(() -> {
            igual(h, perto(vindicante.getHealth(), 28.0D), true, "vida do vindicante: " + vindicante.getHealth());
            igual(h, perto(morador.getHealth(), 13.0D), true, "vida do morador: " + morador.getHealth());
            igual(h, perto(bruto.getHealth(), 10.0D), true, "goblin nao e curado: " + bruto.getHealth());
            curandeiro.discard();
        });
    }

    @GameTest(template = VAZIO, batch = "exilados_cartas")
    public static void cartasDosExilados(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Player p = h.makeMockPlayer();
        ItemStack lanca = lendaria(ModItems.LANCA_PRISMA.get(), TipoCarta.EXILADO_SENTINELA, TipoCarta.EXILADO_VINDICANTE, TipoCarta.EXILADO_CACADOR);
        var alcance = net.minecraftforge.common.ForgeMod.ENTITY_REACH.get();
        double sem = new ItemStack(ModItems.LANCA_PRISMA.get()).getAttributeModifiers(EquipmentSlot.MAINHAND).get(alcance).stream().mapToDouble(AttributeModifier::getAmount).sum();
        double com = lanca.getAttributeModifiers(EquipmentSlot.MAINHAND).get(alcance).stream().mapToDouble(AttributeModifier::getAmount).sum();
        igual(h, perto(com - sem, 0.5D), true, "meio bloco a mais de alcance: " + (com - sem));

        p.setItemSlot(EquipmentSlot.MAINHAND, lanca);
        float ritmo = net.minecraftforge.event.ForgeEventFactory.getBreakSpeed(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 10.0F, BlockPos.ZERO);
        igual(h, perto(ritmo, 12.0D), true, "20% mais rapido ao quebrar: " + ritmo);

        // mesmas 20 mil vitorias, sem e com o Colecionador
        int normal = cartasSoltas(h, p, new ItemStack(ModItems.LANCA_PRISMA.get())), extra = cartasSoltas(h, p, lanca);
        igual(h, extra > normal * 1.3D && extra < normal * 1.95D, true, "cartas com Colecionador: " + extra + " contra " + normal);

        Javali j = alvo(h, 0.0D);
        j.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.MARTELO_PRISMA.get(), TipoCarta.CAMPEAO_EXILADO));
        j.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100.0D);
        j.setHealth(100.0F);
        j.hurt(level.damageSources().magic(), 10.0F);
        igual(h, perto(j.getHealth(), 90.0D), true, "com muita vida, dano normal: " + j.getHealth());
        j.setHealth(30.0F);
        j.invulnerableTime = 0;
        j.hurt(level.damageSources().magic(), 10.0F);
        igual(h, perto(j.getHealth(), 22.5D), true, "com pouca vida, 25% a menos: " + j.getHealth());
        h.succeed();
    }

    private static int cartasSoltas(GameTestHelper h, Player p, ItemStack arma) {
        p.setItemSlot(EquipmentSlot.MAINHAND, arma);
        var goblin = h.spawnWithNoFreeWill(ModEntities.WARRIORS.get(WarriorType.GOBLIN_BRUTO).get(), new BlockPos(2, 2, 2));
        var golpe = h.getLevel().damageSources().playerAttack(p);
        int n = 0;
        for (int i = 0; i < 20000; i++) {
            var caidos = new java.util.ArrayList<ItemEntity>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDropsEvent(goblin, golpe, caidos, 0, true));
            for (ItemEntity item : caidos) if (item.getItem().getItem() instanceof CartaItem) n++;
        }
        goblin.discard();
        return n;
    }

    // ------------------------------------------------------------------ portal e arena
    /** Monta a moldura no mundo, com o canto de baixo nesta posicao. */
    static void moldura(ServerLevel level, BlockPos canto, net.minecraft.core.Direction lado) {
        Moldura.DESENHO.forEach((l, bloco) -> level.setBlockAndUpdate(canto.relative(lado, l.lado()).above(l.altura()), bloco.get().defaultBlockState()));
    }

    /** Nos 4 sentidos (de frente e espelhada) a moldura acende com 10 blocos, e apaga quando um sai. */
    @GameTest(template = VAZIO, batch = "portal")
    public static void portalAcendeEApaga(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(2, 30, 2));
        for (var lado : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            moldura(level, base, lado);
            BlockPos meio = base.relative(lado).above(2), pedra = base.above(2);
            level.setBlockAndUpdate(pedra, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            igual(h, Moldura.procurar(level, base.above(1)).certos(), 9, "blocos no lugar com um errado, " + lado);
            Moldura.acender(level, base.above(1));
            igual(h, level.getBlockState(meio).isAir(), true, "moldura incompleta nao acende, " + lado);
            level.setBlockAndUpdate(pedra, Portal.PEDRAS.get(Race.LIZARDFOLK).get().defaultBlockState());
            Moldura.acender(level, pedra);
            for (int a = 1; a <= 2; a++) {
                for (int y = 1; y <= 3; y++) igual(h, level.getBlockState(base.relative(lado, a).above(y)).is(Portal.PORTAL.get()), true, "portal aceso, " + lado);
            }
            level.destroyBlock(pedra, false);
            igual(h, level.getBlockState(meio).isAir(), true, "apaga sem a pedra, " + lado);
            igual(h, level.getBlockState(base.relative(lado, 2).above(3)).isAir(), true, "apaga inteiro, " + lado);
            Moldura.DESENHO.keySet().forEach(l -> level.removeBlock(base.relative(lado, l.lado()).above(l.altura()), false));
        }
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "arena", timeoutTicks = 200)
    public static void arenaMontada(GameTestHelper h) {
        ServerLevel arena = h.getLevel().getServer().getLevel(Arena.DIMENSAO);
        igual(h, arena != null, true, "dimensao da arena");
        Arena.montar(arena);
        BlockPos c = Arena.CENTRO;
        igual(h, arena.getBlockState(c).is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN), true, "centro da praca");
        igual(h, Moldura.procurar(arena, c.offset(1, 0, 24)).completa(), true, "moldura de volta completa");
        igual(h, arena.getBlockState(c.offset(1, 2, 24)).is(Portal.PORTAL.get()), true, "portal de volta aceso");
        igual(h, arena.getBlockState(c.offset(1, 1, 20)).isAir() && arena.getBlockState(c.offset(1, 2, 20)).isAir(), true, "lugar de chegada livre");
        java.util.Set<Integer> marcas = new java.util.TreeSet<>();
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-34, 4, -34), c.offset(34, 4, 34))) {
            var s = arena.getBlockState(p);
            if (s.is(Portal.SELO.get()) && s.getValue(SeloPortaoBlock.MARCA)) marcas.add(s.getValue(SeloPortaoBlock.NUMERO));
        }
        igual(h, marcas.toString(), "[1, 2, 3, 4, 5]", "selos numerados");
        // montada uma vez so: o que mudar depois fica
        arena.setBlockAndUpdate(c.above(3), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        arena.setBlockAndUpdate(c, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        Arena.montar(arena);
        igual(h, arena.getBlockState(c).is(net.minecraft.world.level.block.Blocks.STONE), true, "nao monta de novo");
        arena.setBlockAndUpdate(c, net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN.defaultBlockState());
        arena.removeBlock(c.above(3), false);
        Player p = h.makeMockPlayer();
        igual(h, Chamado.aviso(1, Arena.vencidos(p)).toString().contains("chamar") && Chamado.aviso(2, Arena.vencidos(p)).toString().contains("trancado"), true, "so o primeiro selo responde a quem chega");
        boolean preso = net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.BlockEvent.BreakEvent(arena, c, arena.getBlockState(c), p));
        igual(h, preso, false, "no criativo, quebra");      // o jogador de mentira do teste e criativo
        var comum = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(arena);
        comum.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        preso = net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.BlockEvent.BreakEvent(arena, c, arena.getBlockState(c), comum));
        igual(h, preso, true, "ninguem quebra a arena");
        preso = net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.level.BlockEvent.BreakEvent(h.getLevel(), h.absolutePos(BlockPos.ZERO), arena.getBlockState(c), comum));
        igual(h, preso, false, "fora dela, quebra normal");
        h.succeed();
    }

    @GameTest(template = VAZIO, batch = "pedras")
    public static void campeoesDeixamAPedra(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        for (ChampionType tipo : ChampionType.values()) {
            var c = h.spawnWithNoFreeWill(ModEntities.CHAMPIONS.get(tipo).get(), new BlockPos(2, 2, 2));
            var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, c)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, c.position())
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
            var itens = level.getServer().getLootData().getLootTable(c.getLootTable()).getRandomItems(dados);
            var pedra = Portal.PEDRAS.get(c.warrior().race).get().asItem();
            igual(h, itens.stream().filter(i -> i.is(pedra)).count(), 1L, "pedra runica de " + tipo);
            igual(h, itens.stream().filter(Moldura::ehEmblema).count(), 1L, "emblema de " + tipo);
            c.discard();
        }
        h.succeed();
    }

    // ------------------------------------------------------------------ bosses
    private static net.minecraftforge.common.util.FakePlayer aventureiro(ServerLevel level) {
        var p = net.minecraftforge.common.util.FakePlayerFactory.getMinecraft(level);
        p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        p.getPersistentData().remove(Player.PERSISTED_NBT_TAG);
        return p;
    }

    /** O titulo aparece ao chegar numa cidade gerada pelo mundo, uma vez por visita, e o nome e sempre o mesmo. */
    @GameTest(template = VAZIO, batch = "nome_do_lugar", timeoutTicks = 200)
    public static void lugaresTemNome(GameTestHelper h) throws Exception {
        java.util.Map<?, ?> pt;
        try (var in = PovosDoMundo.class.getResourceAsStream("/assets/povosdomundo/lang/pt_br.json")) {
            pt = new com.google.gson.Gson().fromJson(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8), java.util.Map.class);
        }
        ServerLevel level = h.getLevel();
        for (Lugar.Tipo t : Lugar.Tipo.values()) {
            igual(h, pt.containsKey("lugar.povosdomundo." + t.id + ".sub"), true, "subtitulo de " + t);
            for (int i = 0; i < (t.povo() ? Lugar.NOMES : t == Lugar.Tipo.TAVERNA ? com.povosdomundo.taverna.Taverna.values().length : 0); i++) igual(h, pt.containsKey("lugar.povosdomundo." + t.id + "." + i), true, "nome " + i + " de " + t);
            igual(h, t.povo() || t == Lugar.Tipo.TAVERNA || pt.containsKey("lugar.povosdomundo." + t.id), true, "nome de " + t);
            igual(h, !t.povo() && t != Lugar.Tipo.COLECIONADOR || t.estrutura(level) != null, true, "estrutura de " + t);
        }
        int[] vezes = new int[Lugar.NOMES];
        for (int x = 0; x < 40; x++) for (int z = 0; z < 40; z++) vezes[Lugar.nome(1234L, new ChunkPos(x * 40, z * 40))]++;
        for (int v : vezes) igual(h, v > 90 && v < 240, true, "nomes bem espalhados: " + java.util.Arrays.toString(vezes));

        // uma cidade como o mundo a registra (o comando /place nao registra)
        int cx = 9000, cz = 9000;
        chunks(level, cx, cz, 1, true);
        var estrutura = Lugar.Tipo.ORC.estrutura(level);
        var origem = new ChunkPos(new BlockPos(cx, 0, cz));
        var gerador = level.getChunkSource().getGenerator();
        var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), origem, 0, level, b -> true);
        igual(h, inicio.isValid(), true, "acampamento gerado");
        var area = inicio.getBoundingBox();
        BlockPos dentro = new BlockPos(cx, Math.max(level.getMinBuildHeight() + 4, area.minY() + 5), cz);      // no mundo plano o acampamento comeca abaixo do fundo
        igual(h, area.isInside(dentro), true, "o centro fica dentro da cidade");
        var chunk = level.getChunk(origem.x, origem.z);
        chunk.setStartForStructure(estrutura, inicio);
        chunk.addReferenceForStructure(estrutura, origem.toLong());

        var p = aventureiro(level);
        p.moveTo(dentro.getX() + 0.5D, dentro.getY(), dentro.getZ() + 0.5D, 0.0F, 0.0F);
        Lugar chegou = Chegada.conferir(p);
        igual(h, chegou != null && chegou.tipo() == Lugar.Tipo.ORC && chegou.nome() == Lugar.nome(level.getSeed(), origem), true, "chegou ao acampamento: " + chegou);
        igual(h, Chegada.conferir(p) == null, true, "nao repete enquanto esta la");
        p.moveTo(area.maxX() + 10.0D, dentro.getY(), cz, 0.0F, 0.0F);
        igual(h, Chegada.conferir(p) == null, true, "na beirada nada muda");
        p.moveTo(dentro.getX() + 0.5D, dentro.getY(), dentro.getZ() + 0.5D, 0.0F, 0.0F);
        igual(h, Chegada.conferir(p) == null, true, "voltou da beirada sem repetir");
        p.moveTo(area.maxX() + 60.0D, dentro.getY(), cz, 0.0F, 0.0F);
        Chegada.conferir(p);
        p.moveTo(dentro.getX() + 0.5D, dentro.getY(), dentro.getZ() + 0.5D, 0.0F, 0.0F);
        igual(h, Chegada.conferir(p) != null, true, "quem foi embora e voltou ve de novo");
        p.moveTo(area.maxX() + 60.0D, dentro.getY(), cz, 0.0F, 0.0F);
        Chegada.conferir(p);
        chunk.setStartForStructure(estrutura, net.minecraft.world.level.levelgen.structure.StructureStart.INVALID_START);
        chunks(level, cx, cz, 1, false);
        h.succeed();
    }

    /** Emblema no selo 1 acorda o Pudge sem gastar, um por vez, e a vitoria libera o selo seguinte. */
    @GameTest(template = VAZIO, batch = "boss_chamado", timeoutTicks = 400)
    public static void emblemaAcordaOPudge(GameTestHelper h) {
        ServerLevel arena = h.getLevel().getServer().getLevel(Arena.DIMENSAO);
        Arena.montar(arena);
        chunks(arena, 0, 0, 3, true);
        var p = aventureiro(arena);
        ItemStack emblema = new ItemStack(ModItems.EMBLEMA_GOBLIN.get(), 3);
        h.runAfterDelay(20, () -> {
            igual(h, Chamado.tocar(arena, 1, p, ItemStack.EMPTY).toString().contains("chamar"), true, "sem Emblema, so explica");
            igual(h, Chamado.tocar(arena, 2, p, emblema).toString().contains("trancado"), true, "selo 2 trancado");
            igual(h, Chamado.acordado(arena) == null, true, "ninguem acordou ainda");
            igual(h, Chamado.tocar(arena, 1, p, emblema).toString().contains("acordou"), true, "Emblema acorda");
            igual(h, emblema.getCount(), 3, "Emblema nao e gasto");
        });
        h.runAfterDelay(30, () -> {
            BossDaArena boss = Chamado.acordado(arena);
            igual(h, boss instanceof Pudge, true, "Pudge na arena: " + boss);
            igual(h, boss.acordado(), false, "ainda despertando");
            igual(h, boss.hurt(arena.damageSources().playerAttack(p), 50.0F), false, "nao leva dano ao despertar");
            igual(h, Chamado.tocar(arena, 1, p, emblema).toString().contains("ocupada"), true, "um por vez");
        });
        h.runAfterDelay(100, () -> {
            BossDaArena boss = Chamado.acordado(arena);
            igual(h, boss != null && boss.acordado(), true, "acordou de vez");
            igual(h, boss.getY() >= Arena.CENTRO.getY(), true, "de pe na praca: " + boss.position());
            igual(h, boss.getAttributeValue(Attributes.ATTACK_DAMAGE), 18.0D, "ataque igual ao da carta");
            boss.teleportTo(0.5D, Arena.CENTRO.getY() - 20.0D, 60.5D);
        });
        h.runAfterDelay(110, () -> {
            BossDaArena boss = Chamado.acordado(arena);
            igual(h, boss != null && boss.getY() >= Arena.CENTRO.getY() - 1.0D, true, "caiu e voltou para o centro");
            boss.hurt(arena.damageSources().playerAttack(p), 100000.0F);
            igual(h, boss.isDeadOrDying() && Chamado.acordado(arena) == null, true, "derrotado");
            igual(h, Arena.vencer(p, 2), false, "fora de ordem nao conta");
            igual(h, Arena.vencer(p, 1) && !Arena.vencer(p, 1), true, "conta uma vez");
            igual(h, Chamado.aviso(2, Arena.vencidos(p)).toString().contains("chamar") && Chamado.aviso(3, Arena.vencidos(p)).toString().contains("trancado"), true, "selo 2 passa a responder");
            igual(h, Chamado.tocar(arena, 1, p, emblema).toString().contains("acordou"), true, "pode lutar de novo");
            igual(h, Chamado.aviso(3, 2).toString().contains("chamar") && Chamado.aviso(4, 3).toString().contains("chamar") && Chamado.aviso(5, 4).toString().contains("chamar"), true, "todos os selos tem dono");
        });
        h.runAfterDelay(120, () -> {
            for (Mob m : arena.getEntitiesOfClass(Mob.class, new AABB(Arena.CENTRO).inflate(96.0D))) m.discard();
        });
        h.runAfterDelay(125, () -> igual(h, Chamado.tocar(arena, 2, p, emblema).toString().contains("acordou"), true, "selo 2 acorda o proximo"));
        h.runAfterDelay(135, () -> {
            igual(h, Chamado.acordado(arena) instanceof Axe, true, "Axe na arena: " + Chamado.acordado(arena));
            for (Mob m : arena.getEntitiesOfClass(Mob.class, new AABB(Arena.CENTRO).inflate(96.0D))) m.discard();
            for (ItemEntity i : arena.getEntitiesOfClass(ItemEntity.class, new AABB(Arena.CENTRO).inflate(96.0D))) i.discard();
            chunks(arena, 0, 0, 3, false);
            h.succeed();
        });
    }

    /** Pista de pedra no alto, longe do que sobrou de outros testes. */
    private static BlockPos pista(GameTestHelper h) {
        BlockPos b = h.absolutePos(new BlockPos(2, 40, 2));
        for (BlockPos p : BlockPos.betweenClosed(b.offset(-4, -1, -4), b.offset(4, -1, 20))) h.getLevel().setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        return b;
    }

    private static net.minecraft.world.entity.animal.Pig porco(ServerLevel level, BlockPos pos) {
        var porco = net.minecraft.world.entity.EntityType.PIG.create(level);
        porco.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
        porco.setHealth(1000.0F);
        porco.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        porco.removeFreeWill();
        level.addFreshEntity(porco);
        return porco;
    }

    /** Gancho puxa de longe, a nuvem envenena de perto, a furia morde e apanhar faz soltar. */
    @GameTest(template = VAZIO, batch = "boss_pudge", timeoutTicks = 1200)
    public static void pudgePuxaEnvenenaEMorde(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        Pudge pudge = ModEntities.PUDGE.get().create(level);
        pudge.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(pudge);
        var porco = porco(level, b.offset(0, 0, 14));
        int[] etapa = {0};
        float[] vida = {0.0F};
        h.onEachTick(() -> {
            if (etapa[0] < 0) return;
            pudge.setTarget(porco);
            if (etapa[0] == 0 && !pudge.ganchoNoAr() && porco.distanceTo(pudge) > 12.0F) pudge.getNavigation().stop();
            switch (etapa[0]) {
                case 0 -> {
                    if (porco.getHealth() < 1000.0F) {      // o primeiro que fere e o gancho: ainda esta longe
                        igual(h, porco.distanceTo(pudge) > 4.0F && pudge.getOffhandItem().isEmpty(), true, "ferido pelo gancho a " + porco.distanceTo(pudge));
                        etapa[0] = 1;
                    }
                }
                case 1 -> {
                    if (porco.distanceTo(pudge) < 3.5F && !pudge.ganchoNoAr() && porco.hasEffect(net.minecraft.world.effect.MobEffects.POISON)) {
                        igual(h, pudge.naNuvem(), true, "nuvem aberta");
                        igual(h, pudge.hasEffect(net.minecraft.world.effect.MobEffects.POISON), false, "o gas nao fere o dono");
                        igual(h, pudge.emFuria(), false, "calmo com a vida cheia");
                        pudge.setHealth(200.0F);
                        etapa[0] = 2;
                    }
                }
                case 2 -> {
                    if (!pudge.emFuria() || pudge.ganchoNoAr()) return;
                    pudge.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
                    porco.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 14.5D, 0.0F, 0.0F);
                    etapa[0] = 3;
                }
                case 3 -> {
                    if (!pudge.mordendo()) return;
                    vida[0] = pudge.getHealth();
                    etapa[0] = 4;
                }
                case 4 -> {
                    if (pudge.getHealth() <= vida[0]) return;
                    igual(h, pudge.mordendo(), true, "continua mordendo");
                    pudge.invulnerableTime = 0;
                    pudge.hurt(level.damageSources().mobAttack(porco), 30.0F);
                    igual(h, pudge.mordendo(), false, "apanhar faz soltar");
                    etapa[0] = -1;
                    pudge.discard();
                    porco.discard();
                    h.succeed();
                }
                default -> { }
            }
        });
    }

    /** A arma do jogador: puxa o alvo e fica em espera. */
    @GameTest(template = VAZIO, batch = "boss_gancho", timeoutTicks = 200)
    public static void ganchoDoJogador(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 7.0F);
        p.yBodyRot = p.yBodyRotO = p.yHeadRot = p.yHeadRotO = 0.0F;
        ItemStack arma = new ItemStack(ModItems.GANCHO_ACOUGUEIRO.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, arma);
        var porco = porco(level, b.offset(0, 0, 11));
        h.runAfterDelay(5, () -> {
            arma.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, p.getCooldowns().isOnCooldown(arma.getItem()), true, "em espera depois de lancar");
            igual(h, level.getEntitiesOfClass(Gancho.class, new AABB(b).inflate(20.0D)).size(), 1, "gancho no ar");
        });
        h.succeedWhen(() -> {
            igual(h, porco.getHealth() < 1000.0F && porco.distanceTo(p) < 3.0F, true, "porco puxado: a " + porco.distanceTo(p));
            igual(h, level.getEntitiesOfClass(Gancho.class, new AABB(b).inflate(20.0D)).size(), 0, "gancho recolhido");
            porco.discard();
        });
    }

    /** Sempre deixa a carta e os elos; a carta puxa o alvo; as duas armas tem receita. */
    @GameTest(template = VAZIO, batch = "boss_premios")
    public static void premiosDoPudge(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var pudge = h.spawnWithNoFreeWill(ModEntities.PUDGE.get(), new BlockPos(2, 2, 2));
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, pudge)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, pudge.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        var carta = Cartas.item(TipoCarta.PUDGE, NivelCarta.BOSS);
        for (int i = 0; i < 20; i++) {
            var itens = level.getServer().getLootData().getLootTable(pudge.getLootTable()).getRandomItems(dados);
            int elos = itens.stream().filter(s -> s.is(ModItems.ELO_MALDITO.get())).mapToInt(ItemStack::getCount).sum();
            igual(h, itens.stream().filter(s -> s.is(carta)).count(), 1L, "carta do Pudge");
            igual(h, elos == 2 || elos == 3, true, "elos: " + elos);
        }
        igual(h, pudge.getType().is(net.minecraftforge.common.Tags.EntityTypes.BOSSES), true, "marcado como boss: o Rapto nao da o ovo");
        var p = aventureiro(level);
        igual(h, cartasDe(pudge, p), 0, "nenhuma carta alem da garantida");
        pudge.discard();
        for (String r : new String[]{"cutelo_acougueiro", "gancho_acougueiro"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var porco = porco(level, h.absolutePos(new BlockPos(2, 2, 2)));
        p.moveTo(porco.getX(), porco.getY(), porco.getZ() - 8.0D, 0.0F, 0.0F);
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.CUTELO_ACOUGUEIRO.get(), TipoCarta.PUDGE));
        int puxados = 0;
        for (int i = 0; i < 300; i++) {
            porco.invulnerableTime = 0;
            porco.setDeltaMovement(Vec3.ZERO);
            porco.removeAllEffects();
            porco.hurt(level.damageSources().playerAttack(p), 1.0F);
            if (porco.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)) {
                puxados++;
                igual(h, porco.getDeltaMovement().z < -0.4D, true, "puxado na direcao de quem bateu: " + porco.getDeltaMovement());
            }
        }
        porco.discard();
        igual(h, puxados > 30 && puxados < 95, true, "perto de 20% das vezes: " + puxados + " em 300");
        h.succeed();
    }

    /** O grito arrasta quem esta perto, o 4o golpe faz girar e quem tem pouca vida e executado. */
    @GameTest(template = VAZIO, batch = "boss_axe", timeoutTicks = 900)
    public static void axeProvocaGiraEExecuta(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        Axe axe = ModEntities.AXE.get().create(level);
        axe.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(axe);
        var porco = porco(level, b.offset(0, 0, 8));
        int[] etapa = {0};
        float[] vida = {0.0F};
        h.onEachTick(() -> {
            if (etapa[0] < 0) return;
            axe.setTarget(porco);
            switch (etapa[0]) {
                case 0 -> {
                    if (axe.provocando()) {
                        igual(h, axe.getArmorValue(), 24, "pele dura durante a provocacao");
                        etapa[0] = 1;
                        return;
                    }
                    axe.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
                    porco.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 8.5D, 0.0F, 0.0F);
                }
                case 1 -> {
                    axe.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);      // parado: quem chega perto e o porco
                    igual(h, axe.provocando(), true, "arrastado antes de a provocacao acabar: a " + porco.distanceTo(axe));
                    if (porco.distanceTo(axe) > 3.5F) return;
                    for (int i = 1; i <= 4; i++) {
                        igual(h, axe.girando(), false, "ainda nao gira no golpe " + i);
                        axe.invulnerableTime = 0;
                        igual(h, axe.hurt(level.damageSources().mobAttack(porco), 5.0F), true, "golpe " + i);
                    }
                    etapa[0] = 2;
                }
                case 2 -> {
                    if (!axe.girando()) return;
                    porco.moveTo(axe.getX(), axe.getY(), axe.getZ() + 3.0D, 0.0F, 0.0F);
                    porco.invulnerableTime = 0;
                    vida[0] = porco.getHealth();
                    etapa[0] = 3;
                }
                case 3 -> {
                    if (axe.girando()) return;
                    igual(h, porco.getHealth() < vida[0] - 8.0F, true, "ferido pelo giro: " + vida[0] + " para " + porco.getHealth());
                    igual(h, axe.executando(), false, "nao executa quem esta inteiro");
                    porco.setHealth(250.0F);
                    porco.moveTo(axe.getX(), axe.getY(), axe.getZ() + 4.0D, 0.0F, 0.0F);
                    etapa[0] = 4;
                }
                case 4 -> {
                    if (!axe.executando()) return;
                    porco.setHealth(55.0F);
                    axe.setHealth(400.0F);
                    etapa[0] = 5;
                }
                case 5 -> {
                    if (axe.executando() && porco.isAlive()) return;
                    igual(h, porco.isAlive(), false, "executado");
                    igual(h, axe.getHealth() > 430.0F && axe.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED), true, "comemora: vida " + axe.getHealth());
                    etapa[0] = -1;
                    axe.discard();
                    h.succeed();
                }
                default -> { }
            }
        });
    }

    /** Carta e lascas garantidas, receitas, carta que executa e os botoes direitos das duas armas. */
    @GameTest(template = VAZIO, batch = "boss_axe_premios", timeoutTicks = 200)
    public static void premiosDoAxe(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var axe = ModEntities.AXE.get().create(level);
        axe.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, axe)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, axe.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        var carta = Cartas.item(TipoCarta.AXE, NivelCarta.BOSS);
        for (int i = 0; i < 20; i++) {
            var itens = level.getServer().getLootData().getLootTable(axe.getLootTable()).getRandomItems(dados);
            int lascas = itens.stream().filter(s -> s.is(ModItems.LASCA_RUBRA.get())).mapToInt(ItemStack::getCount).sum();
            igual(h, itens.stream().filter(s -> s.is(carta)).count(), 1L, "carta do Axe");
            igual(h, lascas == 2 || lascas == 3, true, "lascas: " + lascas);
        }
        igual(h, axe.getType().is(net.minecraftforge.common.Tags.EntityTypes.BOSSES), true, "marcado como boss");
        for (String r : new String[]{"machado_redemoinho", "machadinha_provocador"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);

        // carta: so derruba abaixo de 15%
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.MACHADO_REDEMOINHO.get(), TipoCarta.AXE));
        var alvo = porco(level, b.offset(0, 0, 2));
        alvo.setHealth(200.0F);
        alvo.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, alvo.getHealth() > 190.0F, true, "com 20% da vida aguenta: " + alvo.getHealth());
        alvo.setHealth(140.0F);
        alvo.invulnerableTime = 0;
        alvo.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, alvo.isAlive(), false, "com 14% cai");

        // machado: fere todos em volta, e so ate 4 blocos
        ItemStack machado = new ItemStack(ModItems.MACHADO_REDEMOINHO.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, machado);
        var frente = porco(level, b.offset(0, 0, 3));
        var lado = porco(level, b.offset(-3, 0, 0));
        var longe = porco(level, b.offset(0, 0, 8));
        machado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, frente.getHealth() < 1000.0F && lado.getHealth() < 1000.0F, true, "giro fere os dois de perto");
        igual(h, longe.getHealth(), 1000.0F, "e nao alcanca o de longe");
        igual(h, p.getCooldowns().isOnCooldown(machado.getItem()), true, "em espera depois de girar");

        // machadinha: chama os monstros e deixa os povos pacificos em paz
        ItemStack machadinha = new ItemStack(ModItems.MACHADINHA_PROVOCADOR.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, machadinha);
        var zumbi = net.minecraft.world.entity.EntityType.HUSK.create(level);
        zumbi.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 10.5D, 0.0F, 0.0F);
        zumbi.removeFreeWill();
        level.addFreshEntity(zumbi);
        var guarda = ModEntities.WARRIORS.get(WarriorType.ORC_GUERREIRO).get().create(level);
        guarda.moveTo(b.getX() + 2.5D, b.getY(), b.getZ() + 5.5D, 0.0F, 0.0F);
        guarda.removeFreeWill();
        level.addFreshEntity(guarda);
        machadinha.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, zumbi.getTarget() == p, true, "zumbi provocado");
        igual(h, guarda.getTarget() == null, true, "guarda da cidade nao");
        igual(h, p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE), true, "pele dura");
        for (Mob m : java.util.List.of(frente, lado, longe, zumbi, guarda)) m.discard();
        h.succeed();
    }

    /** Na arena de verdade: a flecha da lua atordoa, quem encosta a faz saltar para longe e na furia saem 3 flechas. */
    @GameTest(template = VAZIO, batch = "boss_mirana", timeoutTicks = 1600)
    public static void miranaAtiraAtordoaESalta(GameTestHelper h) {
        ServerLevel arena = h.getLevel().getServer().getLevel(Arena.DIMENSAO);
        Arena.montar(arena);
        chunks(arena, 0, 0, 3, true);
        BlockPos meio = Arena.CENTRO.above();
        int[] etapa = {0};
        Mirana[] boss = {null};
        Mob[] alvo = {null};
        h.runAfterDelay(20, () -> {
            boss[0] = (Mirana) Chamado.chamar(arena, 3);
            alvo[0] = porco(arena, meio);
        });
        h.onEachTick(() -> {
            if (etapa[0] < 0 || boss[0] == null) return;
            Mirana m = boss[0];
            Mob porco = alvo[0];
            m.setTarget(porco);
            double doMeio = m.position().subtract(Vec3.atBottomCenterOf(meio)).horizontalDistance();
            igual(h, doMeio < 29.0D && m.getY() > Arena.CENTRO.getY(), true, "nao sai da praca: " + m.position());
            switch (etapa[0]) {
                case 0 -> {
                    if (!Atordoar.atordoado(porco)) return;
                    igual(h, porco.getHealth() < 990.0F, true, "flecha da lua fere: " + porco.getHealth());
                    igual(h, m.distanceTo(porco) > 5.0F, true, "atirou de longe: " + m.distanceTo(porco));
                    etapa[0] = 1;
                }
                case 1 -> {
                    if (m.saltando()) {
                        etapa[0] = 2;
                        return;
                    }
                    if (!m.mirando()) porco.moveTo(m.getX() + (m.getX() > 0.0D ? -3.0D : 3.0D), m.getY(), m.getZ(), 0.0F, 0.0F);
                }
                case 2 -> {
                    if (m.saltando()) return;
                    igual(h, m.distanceTo(porco) > 8.0F, true, "saltou para longe: " + m.distanceTo(porco));
                    porco.moveTo(meio.getX() + 0.5D, meio.getY(), meio.getZ() + 0.5D, 0.0F, 0.0F);
                    m.setHealth(300.0F);
                    etapa[0] = 3;
                }
                case 3 -> {
                    long juntas = arena.getEntitiesOfClass(Arrow.class, new AABB(Arena.CENTRO).inflate(60.0D), a -> a.getOwner() == m && a.tickCount <= 1).size();
                    if (juntas == 0) return;
                    if (!m.emFuria()) return;
                    igual(h, juntas, 3L, "leque da furia");
                    etapa[0] = -1;
                    for (var e : arena.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(Arena.CENTRO).inflate(96.0D), e -> !(e instanceof Player))) e.discard();
                    chunks(arena, 0, 0, 3, false);
                    h.succeed();
                }
                default -> { }
            }
        });
    }

    /** Carta e fragmentos garantidos, receitas, carta que atordoa de longe, arco que doi mais de longe e lanca que salta. */
    @GameTest(template = VAZIO, batch = "boss_mirana_premios", timeoutTicks = 200)
    public static void premiosDaMirana(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var mirana = ModEntities.MIRANA.get().create(level);
        mirana.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, mirana)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, mirana.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        var carta = Cartas.item(TipoCarta.MIRANA, NivelCarta.BOSS);
        for (int i = 0; i < 20; i++) {
            var itens = level.getServer().getLootData().getLootTable(mirana.getLootTable()).getRandomItems(dados);
            int pedacos = itens.stream().filter(s -> s.is(ModItems.FRAGMENTO_LUNAR.get())).mapToInt(ItemStack::getCount).sum();
            igual(h, itens.stream().filter(s -> s.is(carta)).count(), 1L, "carta da Mirana");
            igual(h, pedacos == 2 || pedacos == 3, true, "fragmentos: " + pedacos);
        }
        igual(h, Atordoar.aplicar(mirana, 40, null), false, "boss nao e atordoado");
        for (String r : new String[]{"arco_lunar", "lanca_luar"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() - 2.5D, 0.0F, 0.0F);

        // carta: 25% de longe, nunca de perto
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.LANCA_LUAR.get(), TipoCarta.MIRANA));
        var perto = porco(level, b.offset(-2, 0, 2));
        var longe = porco(level, b.offset(2, 0, 19));
        int[] vezes = {0, 0};
        for (int i = 0; i < 300; i++) {
            for (int k = 0; k < 2; k++) {
                Mob quem = k == 0 ? perto : longe;
                quem.removeAllEffects();
                quem.invulnerableTime = 0;
                quem.setHealth(1000.0F);
                quem.hurt(level.damageSources().playerAttack(p), 1.0F);
                if (Atordoar.atordoado(quem)) vezes[k]++;
            }
        }
        igual(h, vezes[0], 0, "de perto nao atordoa");
        igual(h, vezes[1] > 40 && vezes[1] < 112, true, "perto de 25% das vezes de longe: " + vezes[1] + " em 300");

        // lanca: salta para a frente, entra em espera e a queda do salto nao conta
        ItemStack lanca = new ItemStack(ModItems.LANCA_LUAR.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, lanca);
        lanca.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, p.getDeltaMovement().z > 1.0D && p.getDeltaMovement().y > 0.4D, true, "salto: " + p.getDeltaMovement());
        igual(h, p.getCooldowns().isOnCooldown(lanca.getItem()), true, "em espera depois do salto");
        p.fallDistance = 9.0F;
        lanca.getItem().inventoryTick(lanca, level, p, 0, true);
        igual(h, p.fallDistance, 0.0F, "queda do salto nao conta");
        p.setDeltaMovement(Vec3.ZERO);
        p.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);

        // arco: a mesma flecha em um alvo a 5 e outro a 21 blocos
        for (Mob quem : new Mob[]{perto, longe}) {
            quem.removeAllEffects();
            quem.invulnerableTime = 0;
            quem.setHealth(1000.0F);
            quem.setDeltaMovement(Vec3.ZERO);
            boolean aqui = quem == perto;
            quem.moveTo(b.getX() + (aqui ? -1.5D : 2.5D), b.getY(), b.getZ() + (aqui ? 2.5D : 19.5D), 0.0F, 0.0F);
            p.moveTo(quem.getX(), b.getY(), b.getZ() - 2.5D, 0.0F, 0.0F);
            var flecha = ((com.povosdomundo.item.ArcoLunarItem) ModItems.ARCO_LUNAR.get()).customArrow(new Arrow(level, p));
            igual(h, flecha instanceof FlechaLunar, true, "flecha comum vira lunar");
            flecha.setPos(p.getX(), b.getY() + 0.5D, p.getZ() + 0.5D);
            flecha.shoot(0.0D, aqui ? 0.0D : 0.062D, 1.0D, 3.0F, 0.0F);
            level.addFreshEntity(flecha);
        }
        h.runAfterDelay(20, () -> {
            float curto = 1000.0F - perto.getHealth(), comprido = 1000.0F - longe.getHealth();
            igual(h, curto > 5.0F && comprido > curto * 1.2F, true, "de longe doi mais: " + curto + " e " + comprido);
            igual(h, Atordoar.atordoado(longe) && !Atordoar.atordoado(perto), true, "so a de longe atordoa");
            perto.discard();
            longe.discard();
            h.succeed();
        });
    }

    /** Chama o urso, as raizes prendem, a queda do urso doi nele e na metade da vida ele vira urso (tambem depois de recarregar). */
    @GameTest(template = VAZIO, batch = "boss_lone_druid", timeoutTicks = 1600)
    public static void druidaChamaPrendeEVira(GameTestHelper h) {
        ServerLevel arena = h.getLevel().getServer().getLevel(Arena.DIMENSAO);
        Arena.montar(arena);
        chunks(arena, 0, 0, 3, true);
        BlockPos meio = Arena.CENTRO.above();
        int[] etapa = {0};
        LoneDruid[] boss = {null};
        Mob[] alvo = {null};
        float[] vida = {0.0F};
        h.runAfterDelay(20, () -> {
            boss[0] = (LoneDruid) Chamado.chamar(arena, 4);
            alvo[0] = porco(arena, meio);
        });
        h.onEachTick(() -> {
            if (etapa[0] < 0 || boss[0] == null) return;
            LoneDruid d = boss[0];
            Mob porco = alvo[0];
            d.setTarget(porco);
            porco.setHealth(Math.max(porco.getHealth(), 500.0F));
            if (porco.distanceToSqr(meio.getCenter()) > 400.0D) porco.teleportTo(meio.getX() + 0.5D, meio.getY(), meio.getZ() + 0.5D);      // jogado longe demais
            switch (etapa[0]) {
                case 0 -> {
                    UrsoEspiritual urso = d.urso();
                    if (urso == null || !Atordoar.atordoado(porco)) return;
                    igual(h, urso.getTarget() == porco, true, "urso ataca o mesmo alvo");
                    igual(h, urso.canAttack(d) || d.canAttack(urso), false, "os dois nao brigam");
                    vida[0] = d.getHealth();
                    urso.invulnerableTime = 0;
                    urso.hurt(arena.damageSources().mobAttack(porco), 10000.0F);
                    igual(h, urso.isDeadOrDying(), true, "urso caiu");
                    etapa[0] = 1;
                }
                case 1 -> {
                    if (!d.abalado()) return;
                    float perdeu = vida[0] - d.getHealth();
                    igual(h, perdeu > 70.0F && perdeu < 80.0F, true, "a queda do urso doi nele: " + perdeu);
                    igual(h, d.virouUrso(), false, "ainda e homem");
                    igual(h, d.getAttributeValue(Attributes.ATTACK_DAMAGE), 14.0D, "homem bate mais fraco");
                    d.setHealth(370.0F);
                    etapa[0] = 2;
                }
                case 2 -> {
                    if (!d.virouUrso()) return;
                    igual(h, d.getBbWidth() > 2.0F && d.getAttributeValue(Attributes.ATTACK_DAMAGE) == 22.0D, true, "maior e mais forte: " + d.getBbWidth());
                    var nbt = new net.minecraft.nbt.CompoundTag();
                    d.saveWithoutId(nbt);
                    LoneDruid outro = ModEntities.LONE_DRUID.get().create(arena);
                    outro.load(nbt);
                    igual(h, outro.virouUrso() && outro.getMainHandItem().isEmpty(), true, "continua urso depois de recarregar");
                    porco.setHealth(1000.0F);
                    etapa[0] = 3;
                }
                case 3 -> {
                    if (porco.getHealth() > 990.0F) return;
                    igual(h, d.urso() == null, true, "como urso nao chama outro");
                    etapa[0] = -1;
                    for (var e : arena.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(Arena.CENTRO).inflate(96.0D), e -> !(e instanceof Player))) e.discard();
                    chunks(arena, 0, 0, 3, false);
                    h.succeed();
                }
                default -> { }
            }
        });
    }

    /** Carta e garras garantidas, receitas, carta e cajado que chamam o urso, e a furia das garras. */
    @GameTest(template = VAZIO, batch = "boss_lone_druid_premios", timeoutTicks = 300)
    public static void premiosDoLoneDruid(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var druida = ModEntities.LONE_DRUID.get().create(level);
        druida.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, druida)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, druida.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        var carta = Cartas.item(TipoCarta.LONE_DRUID, NivelCarta.BOSS);
        for (int i = 0; i < 20; i++) {
            var itens = level.getServer().getLootData().getLootTable(druida.getLootTable()).getRandomItems(dados);
            int garras = itens.stream().filter(s -> s.is(ModItems.GARRA_ANCESTRAL.get())).mapToInt(ItemStack::getCount).sum();
            igual(h, itens.stream().filter(s -> s.is(carta)).count(), 1L, "carta do Lone Druid");
            igual(h, garras == 2 || garras == 3, true, "garras: " + garras);
        }
        for (String r : new String[]{"cajado_urso", "garras_urso"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        p.removeAllEffects();
        AABB perto = new AABB(b).inflate(40.0D);

        // carta: perto de 8% dos golpes chama um urso, nunca dois
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.GARRAS_URSO.get(), TipoCarta.LONE_DRUID));
        var alvo = porco(level, b.offset(0, 0, 3));
        int vezes = 0;
        for (int i = 0; i < 600; i++) {
            alvo.invulnerableTime = 0;
            alvo.setHealth(1000.0F);
            alvo.hurt(level.damageSources().playerAttack(p), 1.0F);
            var ursos = level.getEntitiesOfClass(UrsoEspiritual.class, perto);
            igual(h, ursos.size() <= 1, true, "um urso por vez");
            vezes += ursos.size();
            ursos.forEach(net.minecraft.world.entity.Entity::discard);
        }
        igual(h, vezes > 20 && vezes < 85, true, "perto de 8% das vezes: " + vezes + " em 600");
        alvo.discard();

        // garras: furia
        ItemStack garras = new ItemStack(ModItems.GARRAS_URSO.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, garras);
        garras.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST) && p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED), true, "furia do urso");

        // cajado: chama um urso que defende o dono
        ItemStack cajado = new ItemStack(ModItems.CAJADO_URSO.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, cajado);
        cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        var chamados = level.getEntitiesOfClass(UrsoEspiritual.class, perto);
        igual(h, chamados.size(), 1, "um urso chamado");
        UrsoEspiritual urso = chamados.get(0);
        igual(h, urso.canAttack(p), false, "nao ataca o dono");
        igual(h, urso.hurt(level.damageSources().playerAttack(p), 5.0F), false, "o dono nao o fere sem querer");
        var inimigo = porco(level, b.offset(0, 0, 9));
        p.setLastHurtMob(inimigo);
        boolean[] fim = {false};
        h.onEachTick(() -> {
            if (fim[0] || inimigo.getHealth() > 990.0F) return;
            fim[0] = true;
            igual(h, urso.getTarget() == inimigo, true, "luta contra quem o dono atacou");
            urso.discard();
            inimigo.discard();
            p.removeAllEffects();
            h.succeed();
        });
    }

    /** O chao congela e prende (sem mudar o mundo), a esfera vai e volta, rebatida fere o Lich, e a furia vem na metade da vida. */
    @GameTest(template = VAZIO, batch = "boss_lich", timeoutTicks = 2000)
    public static void lichCongelaELancaAEsfera(GameTestHelper h) {
        ServerLevel arena = h.getLevel().getServer().getLevel(Arena.DIMENSAO);
        Arena.montar(arena);
        chunks(arena, 0, 0, 3, true);
        BlockPos meio = Arena.CENTRO.above();
        int[] etapa = {0};
        Lich[] boss = {null};
        Mob[] alvo = {null};
        float[] vida = {0.0F};
        var pisos = new java.util.HashMap<BlockPos, net.minecraft.world.level.block.state.BlockState>();
        h.runAfterDelay(20, () -> {
            boss[0] = (Lich) Chamado.chamar(arena, 5);
            alvo[0] = porco(arena, meio);
            for (BlockPos p : BlockPos.betweenClosed(Arena.CENTRO.offset(-6, 0, -6), Arena.CENTRO.offset(6, 0, 6))) pisos.put(p.immutable(), arena.getBlockState(p));
        });
        h.onEachTick(() -> {
            if (etapa[0] < 0 || boss[0] == null) return;
            Lich l = boss[0];
            Mob porco = alvo[0];
            l.setTarget(porco);
            porco.setHealth(Math.max(porco.getHealth(), 500.0F));
            if (porco.distanceToSqr(meio.getCenter()) > 400.0D) porco.teleportTo(meio.getX() + 0.5D, meio.getY(), meio.getZ() + 0.5D);      // jogado longe demais
            switch (etapa[0]) {
                case 0 -> {
                    if (!l.chaoGelado() || !Atordoar.atordoado(porco)) return;
                    igual(h, l.getAttributeValue(Attributes.ATTACK_DAMAGE), 24.0D, "ataque igual ao da carta");
                    igual(h, porco.getTicksFrozen() > 0 || porco.getHealth() < 1000.0F, true, "o gelo machuca");
                    pisos.forEach((p, b) -> igual(h, arena.getBlockState(p) == b, true, "o chao de verdade nao muda em " + p));
                    etapa[0] = 1;
                }
                case 1 -> {
                    EsferaGelo e = l.esfera();
                    if (e == null || e.ricochetes() > 4) return;      // ja bateu, voltou nele e bateu de novo
                    igual(h, e.hurt(arena.damageSources().mobAttack(l), 1.0F), false, "ele mesmo nao rebate");
                    vida[0] = l.getHealth();
                    igual(h, e.hurt(arena.damageSources().mobAttack(porco), 1.0F), true, "rebatida");
                    igual(h, e.hurt(arena.damageSources().mobAttack(porco), 1.0F), false, "uma vez so");
                    etapa[0] = 2;
                }
                case 2 -> {
                    if (l.esfera() != null && l.getHealth() >= vida[0]) return;
                    float perdeu = vida[0] - l.getHealth();
                    igual(h, perdeu > EsferaGelo.DANO_DEVOLVIDA - 1.0F && perdeu < EsferaGelo.DANO_DEVOLVIDA + 1.0F, true, "a esfera devolvida doi nele: " + perdeu);
                    igual(h, l.emFuria(), false, "ainda calmo");
                    l.setHealth(440.0F);
                    etapa[0] = 3;
                }
                case 3 -> {
                    if (!l.emFuria()) return;
                    l.hurt(arena.damageSources().fellOutOfWorld(), 100000.0F);
                    igual(h, l.isDeadOrDying(), true, "o ultimo caiu");
                    igual(h, l.chaoGelado(), false, "o gelo derrete com ele");
                    etapa[0] = -1;
                    for (var e : arena.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(Arena.CENTRO).inflate(96.0D), e -> !(e instanceof Player))) e.discard();
                    chunks(arena, 0, 0, 3, false);
                    h.succeed();
                }
                default -> { }
            }
        });
    }

    /** O altar explica o que falta e, com tudo na mao, faz o ritual e chama o Invoker, um por vez, sem gastar nada. */
    @GameTest(template = VAZIO, batch = "invoker_altar", timeoutTicks = 400)
    public static void altarChamaOInvoker(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h), altar = b.offset(0, 0, 6);
        level.setBlock(altar, com.povosdomundo.invocador.Altar.BLOCO.get().defaultBlockState(), 3);
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        p.getInventory().clearContent();
        ItemStack testemunho = new ItemStack(ModItems.TESTEMUNHO_LICH.get());
        igual(h, AltarPovosBlock.tocar(level, altar, p, ItemStack.EMPTY).toString().contains("altar.povosdomundo.testemunho"), true, "pede o testemunho");
        var emblemas = AltarPovosBlock.emblemas();
        igual(h, emblemas.size(), 8, "oito emblemas");
        for (var e : emblemas) {
            igual(h, AltarPovosBlock.tocar(level, altar, p, testemunho).toString().contains("altar.povosdomundo.faltam"), true, "falta " + e);
            p.getInventory().add(new ItemStack(e));
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, e.toString())).isPresent(), false, "emblema nao tem receita: " + e);
        }
        level.setBlock(altar.above(3), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
        igual(h, AltarPovosBlock.tocar(level, altar, p, testemunho).toString().contains("altar.povosdomundo.ceu"), true, "pede ceu aberto");
        level.setBlock(altar.above(3), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        igual(h, AltarPovosBlock.tocar(level, altar, p, testemunho).toString().contains("altar.povosdomundo.comecou"), true, "comeca");
        igual(h, AltarPovosBlock.tocar(level, altar, p, testemunho).toString().contains("altar.povosdomundo.ocupado"), true, "um ritual por vez");
        igual(h, emblemas.stream().allMatch(e -> p.getInventory().hasAnyMatching(s -> s.is(e))), true, "nada e gasto");
        boolean[] fim = {false};
        h.onEachTick(() -> {
            if (fim[0]) return;
            var bosses = level.getEntitiesOfClass(Invocador.class, new AABB(altar).inflate(24.0D));
            if (bosses.isEmpty()) return;
            fim[0] = true;
            igual(h, bosses.size(), 1, "um so");
            igual(h, bosses.get(0).acordado(), false, "chega sem atacar");
            igual(h, bosses.get(0).getMaxHealth(), 1000.0F, "vida");
            igual(h, AltarPovosBlock.tocar(level, altar, p, testemunho).toString().contains("altar.povosdomundo.ocupado"), true, "um boss por vez");
            bosses.get(0).discard();
            p.getInventory().clearContent();
            level.removeBlock(altar, false);
            h.succeed();
        });
    }

    /** Cada uma das dez magias faz o que promete, as fases vem na hora certa e o Tornado puxa o Meteoro. */
    @GameTest(template = VAZIO, batch = "invoker_magias", timeoutTicks = 3000)
    public static void dezMagiasDoInvoker(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-12, -1, -12), b.offset(12, -1, 26))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        java.util.Set<Integer> codigos = new java.util.HashSet<>();
        for (Feitico f : Feitico.values()) {
            codigos.add(f.codigo());
            for (int i = 0; i < 3; i++) igual(h, Feitico.orbe(f.codigo(), i), f.orbe(i), "orbe " + i + " de " + f);
        }
        igual(h, codigos.size(), 10, "dez combinacoes diferentes");
        Invocador boss = ModEntities.INVOCADOR.get().create(level);
        boss.setNoAi(true);
        boss.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(boss);
        var porco = porco(level, b.offset(0, 0, 8));
        AABB perto = new AABB(b).inflate(40.0D);
        var regen = net.minecraft.world.effect.MobEffects.REGENERATION;
        var lento = net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
        int[] vez = {0}, etapa = {0}, parado = {0}, antes = {-1};
        h.onEachTick(() -> {
            if (etapa[0] < 0) return;
            if (antes[0] != vez[0] * 10 + etapa[0]) parado[0] = 0;
            antes[0] = vez[0] * 10 + etapa[0];
            igual(h, ++parado[0] < 400, true, "travou em " + (vez[0] < 10 ? Feitico.values()[vez[0]] : "fase " + etapa[0]) + ", vida " + porco.getHealth() + ", em " + porco.position().subtract(boss.position()));
            boss.setTarget(porco);
            porco.setHealth(Math.max(porco.getHealth(), 500.0F));
            if (vez[0] < 10) {
                Feitico f = Feitico.values()[vez[0]];
                if (etapa[0] == 0) {
                    level.getEntitiesOfClass(Magia.class, perto).forEach(Magia::discard);
                    boss.setHealth(boss.getMaxHealth());
                    boss.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D);
                    porco.removeAllEffects();
                    porco.clearFire();
                    porco.setHealth(1000.0F);
                    porco.setDeltaMovement(0.0D, 0.0D, 0.0D);
                    porco.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 8.5D);
                    if (f == Feitico.PULSO) porco.addEffect(new net.minecraft.world.effect.MobEffectInstance(regen, 2000));
                    boss.comecar(f);
                    igual(h, boss.orbe(0) == f.orbe(0) && boss.orbe(2) == f.orbe(2) && boss.conjura(), true, "as orbes avisam " + f);
                    etapa[0] = 1;
                    return;
                }
                if (boss.conjurando() == f) return;
                if (f == Feitico.MURALHA) porco.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 6.0D);      // em cima da parede
                boolean feito = switch (f) {
                    case ESTALO -> {
                        porco.invulnerableTime = 0;
                        porco.hurt(level.damageSources().mobAttack(boss), 2.0F);
                        yield Invocador.noEstalo(porco) && Atordoar.atordoado(porco);
                    }
                    case FANTASMA -> {
                        if (!boss.isInvisible()) yield false;
                        boss.invulnerableTime = 0;
                        boss.hurt(level.damageSources().mobAttack(porco), 5.0F);
                        igual(h, boss.isInvisible(), false, "um golpe revela");
                        yield true;
                    }
                    case MURALHA -> porco.hasEffect(lento) && porco.getEffect(lento).getAmplifier() == 3;
                    case PULSO -> !porco.hasEffect(regen);
                    case TORNADO -> porco.getDeltaMovement().y > 0.3D || porco.getY() > b.getY() + 1.0D;
                    case PRONTIDAO -> boss.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) > 0.4D;
                    case RAIO, METEORO -> porco.isOnFire() && porco.getHealth() < 985.0F;
                    case FORJADOS -> level.getEntitiesOfClass(EspiritoForja.class, perto).size() == 2;
                    case EXPLOSAO -> porco.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
                };
                if (!feito) return;
                igual(h, boss.fase(), 1, "ainda na fase 1");
                vez[0]++;
                etapa[0] = 0;
                return;
            }
            switch (etapa[0]) {
                case 0 -> {      // fase 2: o tornado puxa o meteoro
                    level.getEntitiesOfClass(Magia.class, perto).forEach(Magia::discard);
                    porco.setDeltaMovement(0.0D, 0.0D, 0.0D);
                    porco.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 8.5D);
                    boss.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D);
                    boss.setHealth(590.0F);
                    etapa[0] = 1;
                }
                case 1 -> {
                    if (!boss.emFuria()) return;
                    igual(h, boss.fase(), 2, "fase 2 com 60%");
                    boss.comecar(Feitico.TORNADO);
                    etapa[0] = 2;
                }
                case 2 -> {
                    if (level.getEntitiesOfClass(Magia.class, perto, m -> m.tipo() == Magia.Tipo.METEORO).isEmpty()) return;
                    boss.setHealth(249.0F);
                    igual(h, boss.fase(), 3, "fase 3 com 25%");
                    boss.hurt(level.damageSources().fellOutOfWorld(), 100000.0F);
                    igual(h, boss.isDeadOrDying(), true, "caiu");
                    etapa[0] = 3;
                }
                default -> {
                    if (!boss.isRemoved()) return;
                    igual(h, level.getEntitiesOfClass(EspiritoForja.class, perto).size(), 0, "os espiritos somem com ele");
                    etapa[0] = -1;
                    level.getEntitiesOfClass(Magia.class, perto).forEach(Magia::discard);
                    level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, perto).forEach(net.minecraft.world.entity.Entity::discard);
                    porco.discard();
                    h.succeed();
                }
            }
        });
    }

    /** Orbes, carta e testemunho garantidos, receitas, e o cajado que solta a magia de cada orbe sem ferir o dono. */
    @GameTest(template = VAZIO, batch = "invoker_premios", timeoutTicks = 600)
    public static void premiosDoInvoker(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        for (Mob boss : new Mob[]{ModEntities.INVOCADOR.get().create(level), ModEntities.LICH.get().create(level)}) {
            boss.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
            var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, boss)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, new net.minecraft.world.phys.Vec3(b.getX(), b.getY(), b.getZ()))
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
            var itens = level.getServer().getLootData().getLootTable(boss.getLootTable()).getRandomItems(dados);
            var esperados = boss instanceof Invocador ? new net.minecraft.world.item.Item[]{ModItems.ORBE_QUAS.get(), ModItems.ORBE_WEX.get(), ModItems.ORBE_EXORT.get(), Cartas.item(TipoCarta.INVOCADOR, NivelCarta.BOSS)}
                    : new net.minecraft.world.item.Item[]{ModItems.TESTEMUNHO_LICH.get()};
            for (var e : esperados) igual(h, itens.stream().filter(s -> s.is(e)).mapToInt(ItemStack::getCount).sum(), 1, "deixa " + e);
        }
        for (String r : new String[]{"altar_povos", "cajado_invocador"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 25.0F);
        p.removeAllEffects();
        ItemStack cajado = new ItemStack(ModItems.CAJADO_INVOCADOR.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, cajado);
        Mob orc = orcParado(level, b.offset(0, 0, 4));
        orc.setTarget(p);
        float vp = p.getHealth();
        int[] etapa = {0};
        h.onEachTick(() -> {
            if (etapa[0] < 0) return;
            int i = etapa[0] / 2;
            if (etapa[0] % 2 == 0) {
                level.getEntitiesOfClass(Magia.class, new AABB(b).inflate(60.0D)).forEach(Magia::discard);
                orc.removeAllEffects();
                orc.clearFire();
                orc.setHealth(1000.0F);
                orc.setDeltaMovement(0.0D, 0.0D, 0.0D);
                orc.teleportTo(b.getX() + 0.5D, b.getY(), b.getZ() + 4.5D);
                orc.setTarget(p);
                p.getCooldowns().removeCooldown(cajado.getItem());
                igual(h, com.povosdomundo.item.CajadoInvocadorItem.orbe(cajado).ordinal(), i, "orbe acesa");
                cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
                igual(h, p.getCooldowns().isOnCooldown(cajado.getItem()), true, "entra em espera");
                etapa[0]++;
                return;
            }
            orc.setTarget(p);
            if (orc.getHealth() >= 1000.0F) return;
            igual(h, p.getHealth(), vp, "nao fere o dono");
            p.setShiftKeyDown(true);
            p.getCooldowns().removeCooldown(cajado.getItem());
            cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
            p.setShiftKeyDown(false);
            if (++etapa[0] < 6) return;
            etapa[0] = -1;
            igual(h, com.povosdomundo.item.CajadoInvocadorItem.orbe(cajado).ordinal(), 0, "volta para a primeira");
            level.getEntitiesOfClass(Magia.class, new AABB(b).inflate(60.0D)).forEach(Magia::discard);
            orc.discard();
            h.succeed();
        });
    }

    /** Carta e coracoes garantidos, receitas, carta que gela em volta, foice que prende e esfera do cajado que ricocheteia. */
    @GameTest(template = VAZIO, batch = "boss_lich_premios", timeoutTicks = 400)
    public static void premiosDoLich(GameTestHelper h) {
        limpar(h);
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var lich = ModEntities.LICH.get().create(level);
        lich.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, lich)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, lich.position())
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
        var carta = Cartas.item(TipoCarta.LICH, NivelCarta.BOSS);
        for (int i = 0; i < 20; i++) {
            var itens = level.getServer().getLootData().getLootTable(lich.getLootTable()).getRandomItems(dados);
            int coracoes = itens.stream().filter(s -> s.is(ModItems.CORACAO_GELIDO.get())).mapToInt(ItemStack::getCount).sum();
            igual(h, itens.stream().filter(s -> s.is(carta)).count(), 1L, "carta do Lich");
            igual(h, coracoes == 2 || coracoes == 3, true, "coracoes: " + coracoes);
        }
        for (String r : new String[]{"cajado_inverno", "foice_geada"}) {
            igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, r)).isPresent(), true, "receita de " + r);
        }
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        p.removeAllEffects();
        var primeiro = orcParado(level, b.offset(0, 0, 4));
        var segundo = orcParado(level, b.offset(1, 0, 5));
        igual(h, com.povosdomundo.event.Inimigos.de(p, primeiro), false, "guerreiro em paz nao e inimigo");
        primeiro.setTarget(p);
        segundo.setTarget(p);
        igual(h, com.povosdomundo.event.Inimigos.de(p, primeiro), true, "quem ataca o jogador e");

        // carta: o golpe gela o alvo e quem esta colado nele
        p.setItemSlot(EquipmentSlot.MAINHAND, lendaria(ModItems.FOICE_GEADA.get(), TipoCarta.LICH));
        primeiro.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, primeiro.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN) && segundo.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), true, "gela em volta");
        igual(h, p.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN), false, "mas nao quem bateu");

        // foice: prende os monstros em volta
        primeiro.removeAllEffects();
        segundo.removeAllEffects();
        ItemStack foice = new ItemStack(ModItems.FOICE_GEADA.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, foice);
        foice.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, Atordoar.atordoado(primeiro) && Atordoar.atordoado(segundo) && !Atordoar.atordoado(p), true, "foice prende");

        // cajado: a esfera acerta um e passa para o outro
        ItemStack cajado = new ItemStack(ModItems.CAJADO_INVERNO.get());
        p.setItemSlot(EquipmentSlot.MAINHAND, cajado);
        p.setYRot(180.0F);
        igual(h, cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction(), false, "sem alvo nao gasta");
        igual(h, p.getCooldowns().isOnCooldown(cajado.getItem()), false, "nem entra em espera");
        p.setYRot(0.0F);
        cajado.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, p.getCooldowns().isOnCooldown(cajado.getItem()), true, "lancou");
        float v1 = primeiro.getHealth(), v2 = segundo.getHealth(), vp = p.getHealth();
        boolean[] fim = {false};
        h.onEachTick(() -> {
            if (fim[0] || primeiro.getHealth() >= v1 || segundo.getHealth() >= v2) return;
            fim[0] = true;
            igual(h, p.getHealth(), vp, "nao fere o dono");
            for (var e : level.getEntitiesOfClass(EsferaGelo.class, new AABB(b).inflate(40.0D))) e.discard();
            primeiro.discard();
            segundo.discard();
            p.removeAllEffects();
            h.succeed();
        });
    }

    private static Mob orcParado(ServerLevel level, BlockPos onde) {
        Mob m = ModEntities.WARRIORS.get(com.povosdomundo.entity.WarriorType.ORC_BERSERKER).get().create(level);
        m.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0D);
        m.setHealth(1000.0F);
        m.setNoAi(true);
        m.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, 180.0F, 0.0F);
        level.addFreshEntity(m);
        return m;
    }

    private static int cartasDe(Mob quem, Player p) {
        int n = 0;
        for (int i = 0; i < 300; i++) {
            var caidos = new java.util.ArrayList<ItemEntity>();
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.living.LivingDropsEvent(quem, quem.damageSources().playerAttack(p), caidos, 0, true));
            for (ItemEntity item : caidos) if (item.getItem().getItem() instanceof CartaItem) n++;
        }
        return n;
    }

    private static void cidade(GameTestHelper h, String nome, Race raca, int k) {
        ServerLevel level = h.getLevel();
        int cx = 1000 * k, cz = 3000;
        chunks(level, cx, cz, 8, true);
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
            chunks(level, cx, cz, 8, false);
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ montarias
    private static <T extends com.povosdomundo.entity.montaria.Montaria> T montaria(ServerLevel level, net.minecraft.world.entity.EntityType<T> tipo, BlockPos pos) {
        T m = tipo.create(level);
        m.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        m.setNoAi(true);
        level.addFreshEntity(m);
        return m;
    }

    /** Comida favorita doma, sem sela ninguem sobe, com sela o jogador guia. Vale para todas. */
    @GameTest(template = VAZIO, batch = "montaria_doma")
    public static void montariasDomamESelam(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        java.util.Map<net.minecraft.world.entity.EntityType<? extends com.povosdomundo.entity.montaria.Montaria>, net.minecraft.world.item.Item> comidas = java.util.Map.of(
                ModEntities.LOBO_GIGANTE.get(), net.minecraft.world.item.Items.BEEF, ModEntities.JAVALI_GUERRA.get(), net.minecraft.world.item.Items.CARROT,
                ModEntities.CERVO_REAL.get(), net.minecraft.world.item.Items.APPLE, ModEntities.CORCEL_OSSUDO.get(), net.minecraft.world.item.Items.BONE,
                ModEntities.CROCODILO_GIGANTE.get(), net.minecraft.world.item.Items.SALMON, ModEntities.DRAGONETE.get(), net.minecraft.world.item.Items.COOKED_BEEF);
        comidas.forEach((tipo, comida) -> {
            var m = montaria(level, tipo, b);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(b), net.minecraft.world.entity.MobSpawnType.EVENT, null, null);
            m.setAge(0);
            igual(h, m.cor() < m.cores() && Math.abs(m.getMaxHealth() / m.padrao(Attributes.MAX_HEALTH) - 1.0D) < 0.101D, true, "atributos de nascenca de " + tipo);
            p.setItemInHand(hand, ItemStack.EMPTY);
            m.mobInteract(p, hand);
            igual(h, m.isVehicle() || m.isTamed(), false, "selvagem nao deixa montar: " + tipo);
            p.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.STICK));
            m.mobInteract(p, hand);
            igual(h, m.isTamed(), false, "graveto nao doma " + tipo);
            for (int i = 0; i < 200 && !m.isTamed(); i++) {
                p.setItemInHand(hand, new ItemStack(comida));
                m.mobInteract(p, hand);
            }
            igual(h, m.isTamed() && p.getUUID().equals(m.getOwnerUUID()), true, "domado: " + tipo);
            igual(h, m.canAttack(p), false, "nao ataca o dono: " + tipo);
            p.setItemInHand(hand, ItemStack.EMPTY);
            m.mobInteract(p, hand);
            igual(h, m.isVehicle(), false, "sem sela ninguem sobe: " + tipo);
            igual(h, m.mostraSela(), false, "sela escondida: " + tipo);
            p.setItemInHand(hand, new ItemStack(net.minecraft.world.item.Items.SADDLE));
            m.mobInteract(p, hand);
            igual(h, m.isSaddled() && m.mostraSela() && p.getItemInHand(hand).isEmpty(), true, "selado: " + tipo);
            m.setHealth(10.0F);
            p.setItemInHand(hand, new ItemStack(comida));
            m.mobInteract(p, hand);
            igual(h, m.getHealth(), 16.0F, "comida cura: " + tipo);
            m.setHealth(m.getMaxHealth());
            m.mobInteract(p, hand);
            p.setItemInHand(hand, ItemStack.EMPTY);
            if (!m.isVehicle()) m.mobInteract(p, hand);
            igual(h, m.getControllingPassenger() == p && m.canJump(), true, "o jogador guia: " + tipo);
            p.stopRiding();
            var nbt = new net.minecraft.nbt.CompoundTag();
            m.cor(m.cores() - 1);
            m.addAdditionalSaveData(nbt);
            var copia = tipo.create(level);
            copia.readAdditionalSaveData(nbt);
            igual(h, copia.isTamed() && copia.isSaddled() && copia.cor() == m.cor(), true, "volta igual ao carregar: " + tipo);
            m.discard();
        });
        h.succeed();
    }

    /** O filhote fica perto da media dos pais, dentro do limite da especie, e herda cor e dono. */
    @GameTest(template = VAZIO)
    public static void filhoteHerdaDosPais(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var tipo = ModEntities.LOBO_GIGANTE.get();
        var pai = montaria(level, tipo, b);
        var mae = montaria(level, tipo, b.offset(0, 0, 3));
        java.util.UUID dono = java.util.UUID.randomUUID();
        for (var m : java.util.List.of(pai, mae)) {
            m.setTamed(true);
            m.setOwnerUUID(dono);
            m.setInLove(null);
        }
        pai.cor(1);
        mae.cor(3);
        double base = pai.padrao(Attributes.MOVEMENT_SPEED), soma = 0.0D;
        pai.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(base * 1.1D);
        igual(h, pai.canMate(mae), true, "podem namorar");
        int dosPais = 0, melhores = 0;
        for (int i = 0; i < 400; i++) {
            var f = (com.povosdomundo.entity.montaria.Montaria) pai.getBreedOffspring(level, mae);
            double v = f.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) / base;
            igual(h, v >= 0.849D && v <= 1.251D, true, "dentro do limite: " + v);
            igual(h, f.isTamed() && dono.equals(f.getOwnerUUID()), true, "nasce do mesmo dono");
            soma += v;
            if (v > 1.1D) melhores++;
            if (f.cor() == 1 || f.cor() == 3) dosPais++;
        }
        igual(h, Math.abs(soma / 400.0D - 1.065D) < 0.015D, true, "media dos filhotes: " + soma / 400.0D);
        igual(h, melhores > 40 && melhores < 160, true, "melhores que os dois pais: " + melhores);
        igual(h, dosPais > 340, true, "cor dos pais: " + dosPais);
        pai.spawnChildFromBreeding(level, mae);
        var filhotes = level.getEntitiesOfClass(com.povosdomundo.entity.montaria.LoboGigante.class, new AABB(b).inflate(6.0D), net.minecraft.world.entity.AgeableMob::isBaby);
        igual(h, filhotes.size(), 1, "nasceu um");
        var corcel = montaria(level, ModEntities.CORCEL_OSSUDO.get(), b);
        var outro = montaria(level, ModEntities.CORCEL_OSSUDO.get(), b);
        corcel.setTamed(true);
        outro.setTamed(true);
        corcel.setInLove(null);
        outro.setInLove(null);
        igual(h, corcel.canMate(outro) || pai.canMate(corcel), false, "corcel nao procria");
        for (var m : java.util.List.of(pai, mae, filhotes.get(0), corcel, outro)) m.discard();
        h.succeed();
    }

    /** A tecla de pulo no javali atropela quem esta na frente, uma vez so, e precisa de descanso. */
    @GameTest(template = VAZIO, batch = "montaria_investe", timeoutTicks = 200)
    public static void javaliAtropela(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        var javali = ModEntities.JAVALI_GUERRA.get().create(level);
        javali.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        javali.setTamed(true);
        javali.setOwnerUUID(p.getUUID());
        javali.equipSaddle(null);
        level.addFreshEntity(javali);
        p.startRiding(javali, true);
        var porco = porco(level, b.offset(0, 0, 2));
        h.runAfterDelay(5, () -> {
            igual(h, porco.getHealth(), 1000.0F, "parado nao fere");
            javali.handleStartJump(100);
            javali.handleStartJump(100);
        });
        h.runAfterDelay(40, () -> {
            igual(h, porco.getHealth() <= 990.0F && porco.getHealth() > 985.0F, true, "uma trombada: " + porco.getHealth());      // mais a queda
            igual(h, porco.getZ() > b.getZ() + 3.0D, true, "jogado para a frente: " + (porco.getZ() - b.getZ()));
            igual(h, javali.getJumpCooldown() > 0, true, "descansando");
            p.stopRiding();
            javali.discard();
            porco.discard();
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ o assobio
    private static net.minecraftforge.common.util.FakePlayer assobiador(ServerLevel level, BlockPos onde) {
        var p = net.minecraftforge.common.util.FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "Assobiador"));
        p.gameMode.changeGameModeForPlayer(net.minecraft.world.level.GameType.SURVIVAL);
        p.moveTo(onde.getX() + 0.5D, onde.getY(), onde.getZ() + 0.5D, 180.0F, 0.0F);
        return p;
    }

    private static <T extends net.minecraft.world.entity.animal.horse.AbstractHorse> T selada(ServerLevel level, net.minecraft.world.entity.EntityType<T> tipo, BlockPos pos, Player dono) {
        return selada(level, tipo, pos, dono, m -> { });
    }

    private static <T extends net.minecraft.world.entity.animal.horse.AbstractHorse> T selada(ServerLevel level, net.minecraft.world.entity.EntityType<T> tipo, BlockPos pos, Player dono, java.util.function.Consumer<net.minecraft.world.entity.animal.horse.AbstractHorse> antes) {
        T m = tipo.create(level);
        m.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, 0.0F, 0.0F);
        m.setNoAi(true);
        m.setTamed(true);
        m.setOwnerUUID(dono.getUUID());
        m.equipSaddle(null);
        antes.accept(m);
        level.addFreshEntity(m);
        return m;
    }

    private static java.util.List<net.minecraft.world.entity.animal.horse.AbstractHorse> doDono(ServerLevel level, BlockPos b, Player p) {
        return level.getEntitiesOfClass(net.minecraft.world.entity.animal.horse.AbstractHorse.class, new AABB(b).inflate(40.0D), m -> m.isAlive() && p.getUUID().equals(m.getOwnerUUID()));
    }

    /** Longe, em outro andar ou em outra dimensao: vem a mesma, com sela, vida e bagagem, e a copia antiga e barrada. */
    @GameTest(template = VAZIO, batch = "assobio_chama")
    public static void assobioTrazAMesmaMontaria(GameTestHelper h) {
        ServerLevel level = h.getLevel(), nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        BlockPos b = pista(h), alto = b.above(32);
        for (BlockPos q : BlockPos.betweenClosed(alto.offset(-3, -1, -3), alto.offset(3, -1, 3))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var estabulo = com.povosdomundo.assobio.Estabulo.de(level.getServer());
        java.util.List<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.animal.horse.AbstractHorse>> tipos = java.util.List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.JAVALI_GUERRA.get(),
                ModEntities.CERVO_REAL.get(), ModEntities.CORCEL_OSSUDO.get(), ModEntities.CROCODILO_GIGANTE.get(), ModEntities.DRAGONETE.get(),
                net.minecraft.world.entity.EntityType.HORSE, net.minecraft.world.entity.EntityType.DONKEY, net.minecraft.world.entity.EntityType.MULE);
        for (var tipo : tipos) for (ServerLevel de : new ServerLevel[]{level, nether}) {
            var p = assobiador(level, b.offset(0, 0, 8));
            igual(h, estabulo.assobiar(p, null), false, "sem montaria: " + tipo);
            // no Nether o lugar nao esta carregado, entao tudo tem de estar pronto antes de ela entrar no mundo
            var m = selada(de, tipo, alto, p, n -> {
                if (n instanceof com.povosdomundo.entity.montaria.Montaria x) {
                    x.darBagagem();
                    x.bagagem().setItem(5, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 7));
                    com.povosdomundo.alfa.Alfas.crescer(n, 1.5D);
                }
                n.setHealth(9.0F);
            });
            var copia = new net.minecraft.nbt.CompoundTag();
            m.saveWithoutId(copia);
            copia.putString("id", net.minecraft.world.entity.EntityType.getKey(tipo).toString());
            float largura = m.getBbWidth();
            igual(h, estabulo.assobiar(p, null), true, "assobiou: " + tipo + " de " + de.dimension().location());
            var vieram = doDono(level, b, p);
            igual(h, vieram.size(), 1, "uma so: " + tipo);
            var veio = vieram.get(0);
            igual(h, veio.getUUID().equals(m.getUUID()) && veio.isSaddled() && veio.distanceTo(p) < 16.0F, true, "a mesma, selada e perto: " + tipo);
            igual(h, veio.getHealth(), 9.0F, "com a mesma vida: " + tipo);
            igual(h, Math.abs(veio.getBbWidth() - largura) < 0.01F, true, "do mesmo tamanho: " + tipo);
            igual(h, level.noCollision(veio), true, "em lugar com espaco: " + tipo);
            if (veio instanceof com.povosdomundo.entity.montaria.Montaria x) {
                igual(h, x.bagagem().getItem(5).getCount(), 7, "com a bagagem: " + tipo);
                x.bagagem().setItem(5, ItemStack.EMPTY);
            }
            igual(h, estabulo.assobiar(p, null), false, "precisa de folego: " + tipo);
            // a copia que ficou gravada no pedaco antigo do mundo tenta voltar
            for (ServerLevel onde : new ServerLevel[]{level, nether}) {
                var velha = net.minecraft.world.entity.EntityType.create(copia, onde).orElseThrow();
                igual(h, onde.addFreshEntity(velha), false, "copia antiga barrada: " + tipo);
            }
            igual(h, doDono(level, b, p).size(), 1, "continua uma so: " + tipo);
            veio.discard();
            com.povosdomundo.assobio.Estabulo.descansar(p);
            igual(h, estabulo.assobiar(p, null), false, "a que se foi nao volta: " + tipo);
        }
        h.succeed();
    }

    /** Tres montarias deixadas longe: cada uma volta para casa no seu espaco, e o assobio chama so a escolhida. */
    @GameTest(template = VAZIO, batch = "assobio_casa")
    public static void montariasVoltamParaCasa(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h), casa = b.offset(0, 0, 8), longe = b.offset(300, 0, 0);
        var estabulo = com.povosdomundo.assobio.Estabulo.de(level.getServer());
        var p = assobiador(level, longe);
        var tres = new java.util.ArrayList<java.util.UUID>();
        for (var tipo : java.util.List.of(ModEntities.LOBO_GIGANTE.get(), ModEntities.CERVO_REAL.get(), ModEntities.CROCODILO_GIGANTE.get())) {
            var m = selada(level, tipo, b.offset(0, 0, 2 + tres.size() * 5), p);
            p.moveTo(m.getX(), m.getY(), m.getZ());
            p.startRiding(m, true);
            p.stopRiding();
            tres.add(m.getUUID());
        }
        estabulo.cuidar(p, true);
        igual(h, doDono(level, b, p).size(), 3, "com o dono por perto, ficam");
        p.moveTo(longe.getX(), longe.getY(), longe.getZ());
        estabulo.cuidar(p, true);
        igual(h, doDono(level, b, p).size(), 0, "sem casa, esperam o assobio");
        estabulo.cuidar(p, true);
        igual(h, estabulo.listar(p).stream().filter(t -> ((net.minecraft.nbt.CompoundTag) t).getString("Onde").equals("guardada")).count(), 3L, "na lista, guardadas");
        // grava e le: nada se perde
        var lido = com.povosdomundo.assobio.Estabulo.ler(estabulo.save(new net.minecraft.nbt.CompoundTag()));
        igual(h, lido.listar(p).size(), 3, "gravadas com o mundo");
        p.setRespawnPosition(level.dimension(), casa, 0.0F, false, false);
        estabulo.cuidar(p, true);
        igual(h, doDono(level, b, p).size(), 0, "so aparecem quando ele chega");
        p.moveTo(casa.getX() + 0.5D, casa.getY(), casa.getZ() + 0.5D);
        for (int i = 0; i < 10; i++) estabulo.cuidar(p, true);
        var em = doDono(level, b, p);
        igual(h, em.size(), 3, "as tres em casa");
        for (var x : em) for (var y : em) igual(h, x != y && x.getBoundingBox().intersects(y.getBoundingBox()), false, "uma em cima da outra");
        p.moveTo(longe.getX(), longe.getY(), longe.getZ());
        estabulo.cuidar(p, true);
        igual(h, doDono(level, b, p).size(), 3, "em casa, ficam a vista");
        // no andar de cima, chama a segunda
        BlockPos alto = b.above(40);
        for (BlockPos q : BlockPos.betweenClosed(alto.offset(-4, -1, -4), alto.offset(4, -1, 20))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        p.moveTo(alto.getX() + 0.5D, alto.getY(), alto.getZ() + 8.5D);
        igual(h, estabulo.assobiar(p, tres.get(1)), true, "chamou a escolhida");
        var cima = level.getEntitiesOfClass(net.minecraft.world.entity.animal.horse.AbstractHorse.class, new AABB(alto).inflate(20.0D), m -> p.getUUID().equals(m.getOwnerUUID()));
        igual(h, cima.size() == 1 && cima.get(0).getUUID().equals(tres.get(1)), true, "so ela veio");
        // sem numero, vem a ultima montada
        com.povosdomundo.assobio.Estabulo.descansar(p);
        var porco = porco(level, alto);
        porco.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, estabulo.assobiar(p, tres.get(0)), false, "lutando nao vem");
        porco.discard();
        com.povosdomundo.assobio.Estabulo.descansar(p);
        // com alguem montado, nao vem
        var primeira = em.stream().filter(m -> m.getUUID().equals(tres.get(0))).findFirst().orElseThrow();
        var outro = assobiador(level, b);
        outro.startRiding(primeira, true);
        igual(h, estabulo.assobiar(p, tres.get(0)), false, "ocupada nao vem");
        outro.stopRiding();
        // se morrer, morreu
        primeira.hurt(level.damageSources().fellOutOfWorld(), 10000.0F);
        igual(h, estabulo.assobiar(p, tres.get(0)), false, "morta nao volta");
        igual(h, estabulo.listar(p).size(), 2, "saiu da lista");
        for (var m : level.getEntitiesOfClass(net.minecraft.world.entity.animal.horse.AbstractHorse.class, new AABB(b).inflate(60.0D), m -> p.getUUID().equals(m.getOwnerUUID()))) m.discard();
        for (BlockPos q : BlockPos.betweenClosed(alto.offset(-4, -1, -4), alto.offset(4, -1, 20))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        h.succeed();
    }

    /** O ovo so choca no calor, o filhote nasce do dono, e um casal deixa um ovo com a heranca dentro. */
    @GameTest(template = VAZIO, batch = "montaria_ovo")
    public static void ovoDeDragonete(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var classe = com.povosdomundo.entity.montaria.Dragonete.class;
        AABB perto = new AABB(b).inflate(6.0D);
        p.setItemInHand(hand, new ItemStack(ModItems.OVO_DE_DRAGONETE.get()));
        var mira = new net.minecraft.world.phys.BlockHitResult(Vec3.atCenterOf(b.below()), net.minecraft.core.Direction.UP, b.below(), false);
        p.getItemInHand(hand).useOn(new net.minecraft.world.item.context.UseOnContext(p, hand, mira));
        igual(h, p.getItemInHand(hand).getCount() == 1 && level.getEntitiesOfClass(classe, perto).isEmpty(), true, "na pedra fria nao choca");
        level.setBlock(b.below(), net.minecraft.world.level.block.Blocks.MAGMA_BLOCK.defaultBlockState(), 2);
        p.getItemInHand(hand).useOn(new net.minecraft.world.item.context.UseOnContext(p, hand, mira));
        var nascidos = level.getEntitiesOfClass(classe, perto);
        igual(h, p.getItemInHand(hand).isEmpty() && nascidos.size() == 1, true, "chocou");
        var filhote = nascidos.get(0);
        igual(h, filhote.isBaby() && filhote.isTamed() && p.getUUID().equals(filhote.getOwnerUUID()), true, "nasce filhote e domado");
        filhote.discard();
        var pai = montaria(level, ModEntities.DRAGONETE.get(), b);
        var mae = montaria(level, ModEntities.DRAGONETE.get(), b);
        for (var m : java.util.List.of(pai, mae)) {
            m.setTamed(true);
            m.cor(2);
            m.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(m.padrao(Attributes.MOVEMENT_SPEED) * 1.24D);
        }
        pai.spawnChildFromBreeding(level, mae);
        var ovos = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, perto, i -> i.getItem().is(ModItems.OVO_DE_DRAGONETE.get()));
        igual(h, ovos.size() == 1 && level.getEntitiesOfClass(classe, perto).size() == 2, true, "um ovo e nenhum filhote solto");
        var herdeiro = com.povosdomundo.item.OvoDragoneteItem.chocar(level, b, ovos.get(0).getItem(), null);
        double v = herdeiro.getAttributeBaseValue(Attributes.MOVEMENT_SPEED) / herdeiro.padrao(Attributes.MOVEMENT_SPEED);
        igual(h, v > 1.05D && v <= 1.251D, true, "o ovo guarda a heranca: " + v);
        for (var e : java.util.List.of(pai, mae, herdeiro, ovos.get(0))) e.discard();
        h.succeed();
    }

    /** Decola com a tecla de pulo, gasta folego no ar, nao decola cansado e recupera no chao. */
    @GameTest(template = VAZIO, batch = "montaria_voo", timeoutTicks = 400)
    public static void dragoneteVoaEDescansa(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        var d = ModEntities.DRAGONETE.get().create(level);
        d.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        d.setTamed(true);
        d.equipSaddle(null);
        level.addFreshEntity(d);
        p.startRiding(d, true);
        h.runAfterDelay(5, () -> {
            igual(h, d.voando(), false, "comeca no chao");
            d.handleStartJump(100);
            igual(h, d.voando() && d.isNoGravity(), true, "decolou");
        });
        h.runAfterDelay(12, () -> igual(h, d.folego() < com.povosdomundo.entity.montaria.Dragonete.FOLEGO_PADRAO, true, "gasta folego: " + d.folego()));
        h.runAfterDelay(50, () -> {
            igual(h, d.voando(), true, "continua no ar");
            d.move(net.minecraft.world.entity.MoverType.PLAYER, new Vec3(0.0D, -0.5D, 0.0D));      // como o pacote do jogador ao descer
        });
        h.runAfterDelay(60, () -> {
            igual(h, d.voando() || d.isNoGravity(), false, "encostou no chao, pousou");
            var nbt = new net.minecraft.nbt.CompoundTag();
            d.addAdditionalSaveData(nbt);
            nbt.putInt("Folego", 20);
            d.readAdditionalSaveData(nbt);
            d.handleStartJump(100);
            igual(h, d.voando(), false, "cansado nao decola");
        });
        h.runAfterDelay(220, () -> {
            igual(h, d.folego() > 150, true, "descansou: " + d.folego());
            d.handleStartJump(100);
            igual(h, d.voando(), true, "voa de novo");
            p.stopRiding();
        });
        h.runAfterDelay(225, () -> {
            igual(h, d.voando(), false, "sem montador ele pousa");
            igual(h, d.causeFallDamage(80.0F, 1.0F, level.damageSources().fall()), false, "nao se machuca ao cair");
            d.discard();
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ Alfas
    private static Javali javaliAlfa(ServerLevel level, BlockPos b, double tamanho) {
        Javali j = ModEntities.JAVALI.get().create(level);
        j.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 2.5D, 0.0F, 0.0F);
        com.povosdomundo.alfa.Alfas.tornar(j, tamanho);
        level.addFreshEntity(j);
        return j;
    }

    /** O tamanho muda hitbox, vida e dano, fica gravado e, na derrota, vira trofeu e recorde. */
    @GameTest(template = VAZIO, batch = "alfa_tamanho", timeoutTicks = 200)
    public static void alfaGrandeETrofeu(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        Javali j = javaliAlfa(level, b, 2.0D);
        igual(h, Math.abs(j.getBbWidth() - 2.2F) < 0.02F && Math.abs(j.getBbHeight() - 2.0F) < 0.02F, true, "hitbox: " + j.getBbWidth() + " x " + j.getBbHeight());
        igual(h, j.getMaxHealth(), 75.0F, "vida");
        igual(h, j.getAttributeValue(Attributes.ATTACK_DAMAGE), 7.5D, "dano");
        igual(h, com.povosdomundo.alfa.Alfas.sorteDeCarta(j), 4.0D, "sorte de carta");
        var nbt = new net.minecraft.nbt.CompoundTag();
        j.saveWithoutId(nbt);
        Javali outro = ModEntities.JAVALI.get().create(level);
        igual(h, com.povosdomundo.alfa.Alfas.alfa(outro), false, "o comum nao e Alfa");
        outro.load(nbt);
        igual(h, com.povosdomundo.alfa.Alfas.tamanho(outro), 2.0F, "tamanho gravado");
        igual(h, outro.getMaxHealth(), 75.0F, "vida gravada");
        h.runAfterDelay(5, () -> {
            igual(h, j.getHealth(), 75.0F, "nasce com a vida cheia");
            j.hurt(level.damageSources().playerAttack(p), 1000.0F);
            var perto = level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(12.0D), i -> i.getItem().is(com.povosdomundo.alfa.TrofeuBlock.ITEM.get()));
            igual(h, perto.size(), 1, "um trofeu");
            igual(h, com.povosdomundo.alfa.Alfas.recordes(p).getFloat("javali"), 2.0F, "recorde");
            // no chao e de volta para a mochila
            ItemStack item = perto.get(0).getItem();
            BlockPos onde = b.offset(3, 0, 0);
            level.setBlock(onde, com.povosdomundo.alfa.TrofeuBlock.BLOCO.get().defaultBlockState(), 3);
            net.minecraft.world.item.BlockItem.updateCustomBlockEntityTag(level, null, onde, item);
            var volta = net.minecraft.world.level.block.Block.getDrops(level.getBlockState(onde), level, onde, level.getBlockEntity(onde));
            igual(h, volta.size() == 1 && ItemStack.isSameItemSameTags(volta.get(0), item), true, "o trofeu guarda a criatura: " + volta);
            level.removeBlock(onde, false);
            level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(12.0D)).forEach(net.minecraft.world.entity.Entity::discard);
            h.succeed();
        });
    }

    /** Cansado ele para e deixa subir; guiado, atropela o monstro, bate na parede, se fere e no fim derruba o jogador. */
    @GameTest(template = VAZIO, batch = "alfa_montada", timeoutTicks = 700)
    public static void alfaCansadoLevaJogador(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-4, 0, 18), b.offset(4, 4, 18))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var p = aventureiro(level);
        p.setPos(b.getX() + 0.5D, b.getY(), b.getZ() - 1.5D);
        Javali j = javaliAlfa(level, b, 2.0D);
        var zumbi = EntityType.HUSK.create(level);
        zumbi.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 9.5D, 0.0F, 0.0F);
        zumbi.setNoAi(true);
        level.addFreshEntity(zumbi);
        float[] vida = {0.0F, zumbi.getHealth()};
        h.runAfterDelay(5, () -> {
            igual(h, com.povosdomundo.alfa.Montada.cansado(j), false, "ainda inteiro");
            j.hurt(level.damageSources().magic(), 52.0F);
            igual(h, com.povosdomundo.alfa.Montada.cansado(j), true, "cansou com " + j.getHealth());
            j.setTarget(zumbi);
            igual(h, j.getTarget() == null, true, "cansado nao ataca");
            p.setYRot(0.0F);
            igual(h, com.povosdomundo.alfa.Montada.subir(p, j), true, "subiu");
            j.setHealth(j.getMaxHealth());      // para aguentar as batidas ate o fim do tempo
            vida[0] = j.getHealth();
        });
        h.onEachTick(() -> {
            if (p.getVehicle() == j) p.zza = 1.0F;
        });
        h.runAfterDelay(110, () -> {
            igual(h, zumbi.getHealth() < vida[1], true, "atropelou: " + zumbi.getHealth());
            igual(h, j.getHealth() < vida[0] - 5.0F, true, "bateu na parede: " + vida[0] + " > " + j.getHealth());
        });
        h.onEachTick(() -> {
            if (j.isAlive() && vida[0] > 0.0F && j.getHealth() < 20.0F && p.getVehicle() == j) j.setHealth(j.getMaxHealth());
        });
        h.runAfterDelay(430, () -> {
            igual(h, j.isAlive(), true, "vivo ate o fim");
            igual(h, p.isPassenger(), false, "derrubado no fim do tempo");
            igual(h, com.povosdomundo.alfa.Montada.montado(j), false, "livre de novo");
            p.zza = 0.0F;
            j.discard();
            zumbi.discard();
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-4, 0, 18), b.offset(4, 4, 18))) level.removeBlock(q, false);
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ Guardiao da Caverna
    /** O ninho solta um Guardiao por vez; vencido, espera duas horas, e volta mais forte e com o queijo. */
    @GameTest(template = VAZIO, batch = "covil_ninho", timeoutTicks = 400)
    public static void ninhoRenasceMaisForte(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h).offset(0, 0, 4);
        level.setBlock(b, com.povosdomundo.covil.Covil.NINHO.get().defaultBlockState(), 3);
        var ninho = (com.povosdomundo.covil.NinhoBlock.Ninho) level.getBlockEntity(b);
        var covis = com.povosdomundo.covil.Covis.de(level);
        AABB area = new AABB(b).inflate(20.0D);
        igual(h, covis.vitorias(), 0, "ninguem o venceu ainda");
        var p = aventureiro(level);
        p.setPos(b.getX() + 0.5D, b.getY(), b.getZ() - 6.5D);
        ninho.cuidar(level, java.util.List.of());
        igual(h, level.getEntitiesOfClass(com.povosdomundo.entity.boss.Guardiao.class, area).size(), 0, "sem ninguem perto ele dorme");
        ninho.cuidar(level, java.util.List.of(p));
        ninho.cuidar(level, java.util.List.of(p));
        var g = level.getEntitiesOfClass(com.povosdomundo.entity.boss.Guardiao.class, area);
        igual(h, g.size(), 1, "um so");
        igual(h, g.get(0).getMaxHealth(), 300.0F, "vida da primeira vez");
        h.runAfterDelay(70, () -> {
            igual(h, g.get(0).hurt(level.damageSources().arrow(new net.minecraft.world.entity.projectile.Arrow(level, p), p), 10.0F), false, "a couraca segura a primeira flecha");
            g.get(0).hurt(level.damageSources().playerAttack(p), 100000.0F);
            igual(h, g.get(0).isAlive(), false, "caiu");
            igual(h, covis.vitorias(), 1, "vitoria contada");
            igual(h, covis.falta(level, b), 144000L, "volta em duas horas");
            igual(h, com.povosdomundo.covil.Covis.tempo(covis.falta(level, b)), "2 h", "texto do tempo");
            igual(h, contar(level, area, com.povosdomundo.covil.Covil.AEGIS.get()), 1, "Aegis");
            igual(h, contar(level, area, com.povosdomundo.covil.Covil.QUEIJO.get()), 0, "queijo so na segunda");
            ninho.cuidar(level, java.util.List.of(p));
            igual(h, level.getEntitiesOfClass(com.povosdomundo.entity.boss.Guardiao.class, area, net.minecraft.world.entity.LivingEntity::isAlive).size(), 0, "esperando");
            igual(h, level.getBlockState(b).getValue(com.povosdomundo.covil.NinhoBlock.BRASA), 0, "ninho frio");
            covis.adiantar(b, 72000L);
            ninho.cuidar(level, java.util.List.of(p));
            igual(h, level.getBlockState(b).getValue(com.povosdomundo.covil.NinhoBlock.BRASA), 2, "ninho morno na metade");
            covis.adiantar(b, 72000L);
            ninho.cuidar(level, java.util.List.of(p));
            var volta = level.getEntitiesOfClass(com.povosdomundo.entity.boss.Guardiao.class, area, net.minecraft.world.entity.LivingEntity::isAlive);
            igual(h, volta.size(), 1, "renasceu");
            igual(h, volta.get(0).getMaxHealth(), 345.0F, "mais forte");
            h.runAfterDelay(70, () -> {
                volta.get(0).hurt(level.damageSources().playerAttack(p), 100000.0F);
                igual(h, contar(level, area, com.povosdomundo.covil.Covil.AEGIS.get()), 2, "outro Aegis");
                igual(h, contar(level, area, com.povosdomundo.covil.Covil.QUEIJO.get()), 1, "agora com queijo");
                level.removeBlock(b, false);
                level.getEntitiesOfClass(ItemEntity.class, area).forEach(net.minecraft.world.entity.Entity::discard);
                h.succeed();
            });
        });
    }

    private static int contar(ServerLevel level, AABB area, net.minecraft.world.item.Item item) {
        return level.getEntitiesOfClass(ItemEntity.class, area, i -> i.getItem().is(item)).stream().mapToInt(i -> i.getItem().getCount()).sum();
    }

    /** O Aegis segura a morte uma vez, menos no vazio, e o queijo devolve a vida inteira. */
    @GameTest(template = VAZIO, batch = "covil_aegis")
    public static void aegisSeguraAMorte(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        ItemStack aegis = new ItemStack(com.povosdomundo.covil.Covil.AEGIS.get());
        var porco = porco(level, b);
        porco.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, aegis.copy());
        porco.hurt(level.damageSources().generic(), 5000.0F);
        igual(h, porco.isAlive(), true, "salvo");
        igual(h, porco.getHealth(), 1.0F, "por um fio");
        igual(h, porco.getOffhandItem().isEmpty(), true, "o Aegis se gasta");
        igual(h, porco.hasEffect(MobEffects.REGENERATION) && porco.hasEffect(MobEffects.ABSORPTION) && porco.hasEffect(MobEffects.FIRE_RESISTANCE), true, "efeitos do totem");
        ItemStack queijo = new ItemStack(com.povosdomundo.covil.Covil.QUEIJO.get(), 2);
        queijo.finishUsingItem(level, porco);
        igual(h, porco.getHealth(), 1000.0F, "vida inteira");
        igual(h, queijo.getCount(), 1, "um queijo gasto");
        porco.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, aegis.copy());
        porco.hurt(level.damageSources().fellOutOfWorld(), 100000.0F);
        igual(h, porco.isAlive(), false, "o vazio nao perdoa");
        level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(8.0D)).forEach(net.minecraft.world.entity.Entity::discard);
        h.succeed();
    }

    /** O covil gerado pelo mundo fica fundo, tem o ninho onde a bussola aponta e nao cria monstros comuns. */
    @GameTest(template = VAZIO, batch = "covil_mundo", timeoutTicks = 200)
    public static void covilTemNinhoNoMeio(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var estrutura = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE).get(new net.minecraft.resources.ResourceLocation("povosdomundo", "covil_guardiao"));
        igual(h, estrutura != null, true, "estrutura registrada");
        igual(h, PovosDoMundo.class.getResource("/assets/povosdomundo/textures/gui/carta/cenario_" + com.povosdomundo.guia.GuiaConteudo.cenario("guardiao_caverna") + ".png") != null, true, "fundo no livro");
        igual(h, estrutura.spawnOverrides().get(net.minecraft.world.entity.MobCategory.MONSTER).spawns().isEmpty(), true, "sem monstros comuns");
        var gerador = level.getChunkSource().getGenerator();
        for (int i = 0; i < 4; i++) {
            int cx = 14000 + i * 160, cz = 14000;
            chunks(level, cx, cz, 4, true);
            var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(new BlockPos(cx, 0, cz)), 0, level, b -> true);
            igual(h, inicio.isValid(), true, "covil gerado");
            var area = inicio.getBoundingBox();
            igual(h, area.minY() >= -60 && area.maxY() <= 0, true, "bem fundo: " + area);
            for (int x = area.minX() >> 4; x <= area.maxX() >> 4; x++) for (int z = area.minZ() >> 4; z <= area.maxZ() >> 4; z++) {
                ChunkPos c = new ChunkPos(x, z);
                inicio.placeInChunk(level, level.structureManager(), gerador, level.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(c.getMinBlockX(), level.getMinBuildHeight(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxBuildHeight(), c.getMaxBlockZ()), c);
            }
            BlockPos ninho = com.povosdomundo.covil.BussolaCovilItem.ninhoDe(area);
            igual(h, level.getBlockState(ninho).is(com.povosdomundo.covil.Covil.NINHO.get()), true, "ninho em " + ninho + ", achei " + level.getBlockState(ninho));
            igual(h, level.noCollision(new AABB(ninho.above()).inflate(1.0D, 0.0D, 1.0D).expandTowards(0.0D, 3.0D, 0.0D)), true, "espaco para ele sair");
        }
        chunks(level, 14000, 14000, 4, false);
        for (int i = 1; i < 4; i++) chunks(level, 14000 + i * 160, 14000, 4, false);
        h.succeed();
    }

    // ------------------------------------------------------------------ colecionador
    private static com.povosdomundo.colecionador.Colecionador colecionador(GameTestHelper h) {
        var c = ModEntities.COLECIONADOR.get().create(h.getLevel());
        BlockPos b = h.absolutePos(new BlockPos(1, 2, 1));
        c.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D);
        h.getLevel().addFreshEntity(c);
        return c;
    }

    /** Falar com ele abre a tela que era da bancada, com as mesmas contas, e fechar devolve tudo. */
    @GameTest(template = VAZIO, batch = "colecionador")
    public static void colecionadorFazOqueABancadaFazia(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var c = colecionador(h);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.moveTo(c.getX(), c.getY(), c.getZ() - 2.0D);
        var acesso = net.minecraft.world.inventory.ContainerLevelAccess.create(level, c.blockPosition());
        BancadaCartasMenu m = new BancadaCartasMenu(1, p.getInventory(), acesso, quem -> quem.distanceToSqr(c) < 64.0D);
        igual(h, m.stillValid(p), true, "perto dele a tela fica aberta");
        for (int i = 0; i < 3; i++) m.getSlot(i).set(new ItemStack(carta(TipoCarta.TROLL, NivelCarta.COMUM)));
        m.quickMoveStack(p, BancadaCartasMenu.SLOT_FUNDIDA);
        igual(h, p.getInventory().countItem(carta(TipoCarta.TROLL, NivelCarta.MEDIA)), 1, "carta fundida");
        ItemStack arma = espada(RaridadeArma.EPICA);
        Encaixes.encaixar(arma, carta(TipoCarta.JAVALI, NivelCarta.COMUM));
        var espada = arma.getItem();
        m.getSlot(BancadaCartasMenu.SLOT_ARMA).set(arma);
        m.quickMoveStack(p, BancadaCartasMenu.SLOT_RETIRADA);
        igual(h, p.getInventory().countItem(carta(TipoCarta.JAVALI, NivelCarta.COMUM)), 1, "carta retirada");
        for (int i = 0; i < 2; i++) m.getSlot(i).set(new ItemStack(carta(TipoCarta.TROLL, NivelCarta.RARA)));
        p.moveTo(c.getX(), c.getY(), c.getZ() - 20.0D);
        igual(h, m.stillValid(p), false, "longe dele a tela fecha");
        m.removed(p);
        // o jogador de mentira conta como desconectado: a devolucao dele cai no chao
        int cartas = p.getInventory().countItem(carta(TipoCarta.TROLL, NivelCarta.RARA)), armas = p.getInventory().countItem(espada);
        for (ItemEntity e : level.getEntitiesOfClass(ItemEntity.class, p.getBoundingBox().inflate(6.0D))) {
            if (e.getItem().is(carta(TipoCarta.TROLL, NivelCarta.RARA))) cartas += e.getItem().getCount();
            if (e.getItem().is(espada)) armas++;
            e.discard();
        }
        igual(h, cartas, 2, "cartas devolvidas");
        igual(h, armas, 1, "arma devolvida");
        p.getInventory().clearContent();
        c.discard();
        h.succeed();
    }

    /** Ninguem o fere fora do criativo, e tirado do balcao ele volta. */
    @GameTest(template = VAZIO, batch = "colecionador", timeoutTicks = 60)
    public static void colecionadorNaoSaiDeCasa(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var c = colecionador(h);
        BlockPos casa = c.blockPosition();
        igual(h, c.hurt(level.damageSources().playerAttack(aventureiro(level)), 1000.0F), false, "jogador nao fere");
        igual(h, c.hurt(level.damageSources().explosion(null, null), 1000.0F), false, "explosao nao fere");
        igual(h, c.canBeSeenAsEnemy(), false, "monstro nao mira nele");
        h.runAfterDelay(5, () -> c.teleportTo(casa.getX() + 6.5D, casa.getY() + 2.0D, casa.getZ() + 0.5D));
        h.runAfterDelay(12, () -> {
            igual(h, c.blockPosition(), casa, "voltou para casa");
            var salvo = c.saveWithoutId(new net.minecraft.nbt.CompoundTag());
            igual(h, net.minecraft.nbt.NbtUtils.readBlockPos(salvo.getCompound("Casa")), casa, "a casa fica gravada");
            igual(h, c.hurt(level.damageSources().fellOutOfWorld(), 1000.0F), true, "o /kill ainda o tira");
            c.discard();
            h.succeed();
        });
    }

    /** A casa gerada pelo mundo tem o dono, as molduras com pecas dentro e os manequins, em qualquer giro. */
    @GameTest(template = VAZIO, batch = "colecionador_casa", timeoutTicks = 200)
    public static void casaDoColecionadorCompleta(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var estrutura = Lugar.Tipo.COLECIONADOR.estrutura(level);
        igual(h, estrutura != null, true, "estrutura registrada");
        var gerador = level.getChunkSource().getGenerator();
        for (int i = 0; i < 4; i++) {
            int cx = 16000 + i * 160, cz = 16000;
            chunks(level, cx, cz, 3, true);
            var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), new ChunkPos(new BlockPos(cx, 0, cz)), 0, level, b -> true);
            igual(h, inicio.isValid(), true, "casa gerada");
            var area = inicio.getBoundingBox();
            for (int x = area.minX() >> 4; x <= area.maxX() >> 4; x++) for (int z = area.minZ() >> 4; z <= area.maxZ() >> 4; z++) {
                ChunkPos c = new ChunkPos(x, z);
                inicio.placeInChunk(level, level.structureManager(), gerador, level.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(c.getMinBlockX(), level.getMinBuildHeight(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxBuildHeight(), c.getMaxBlockZ()), c);
            }
            AABB casa = AABB.of(area).inflate(1.0D);
            var donos = level.getEntitiesOfClass(com.povosdomundo.colecionador.Colecionador.class, casa);
            igual(h, donos.size(), 1, "um Colecionador");
            igual(h, level.noCollision(donos.get(0)), true, "ele cabe atras do balcao");
            BlockPos balcao = donos.get(0).blockPosition().relative(net.minecraft.core.Direction.fromYRot(donos.get(0).getYRot()));
            igual(h, level.getBlockState(balcao).is(net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE), true, "virado para o balcao");
            var molduras = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, casa);
            igual(h, molduras.size(), 21, "molduras");
            for (var m : molduras) {
                igual(h, m.getItem().isEmpty(), false, "moldura com peca em " + m.getPos());
                igual(h, level.getBlockState(m.getPos()).is(com.povosdomundo.colecionador.Colecoes.VITRINE.get()), true, "dentro da vitrine em " + m.getPos());
                igual(h, level.getBlockState(m.getPos().relative(m.getDirection())).isAir(), true, "virada para a sala em " + m.getPos());
                m.hurt(level.damageSources().playerAttack(aventureiro(level)), 10.0F);
                igual(h, m.isAlive() && !m.getItem().isEmpty(), true, "ninguem leva a peca");
            }
            var manequins = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ArmorStand.class, casa);
            colecaoTrancada(h, molduras, manequins);
            // uma casa da 0.52: vidro comum, um deles ja quebrado, e o manequim num pedestal
            var vidro = net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState();
            for (var m : molduras) level.setBlock(m.getPos(), m == molduras.get(0) ? net.minecraft.world.level.block.Blocks.AIR.defaultBlockState() : vidro, 2);
            for (var m : manequins) {
                BlockPos pe = m.blockPosition();
                for (int k = 1; k < 3; k++) level.setBlock(pe.above(k), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
                level.setBlock(pe, net.minecraft.world.level.block.Blocks.POLISHED_DEEPSLATE_SLAB.defaultBlockState(), 2);
                m.setNoGravity(false);
                m.setPos(m.getX(), pe.getY() + 0.5D, m.getZ());
            }
            donos.get(0).tick();      // o primeiro instante dele grava onde e a casa
            donos.get(0).guardar();
            colecaoTrancada(h, molduras, manequins);
            donos.forEach(net.minecraft.world.entity.Entity::discard);
            molduras.forEach(net.minecraft.world.entity.Entity::discard);
            manequins.forEach(net.minecraft.world.entity.Entity::discard);
            chunks(level, cx, cz, 3, false);
        }
        h.succeed();
    }

    /** Cada peca dentro da vitrine, e nenhum golpe, explosao ou clique tira algo dela. */
    private static void colecaoTrancada(GameTestHelper h, java.util.List<net.minecraft.world.entity.decoration.ItemFrame> molduras, java.util.List<net.minecraft.world.entity.decoration.ArmorStand> manequins) {
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        p.getInventory().clearContent();
        var vitrine = com.povosdomundo.colecionador.Colecoes.VITRINE.get();
        var golpes = java.util.List.of(level.damageSources().playerAttack(p), level.damageSources().explosion(null, null), level.damageSources().inFire());
        for (var m : molduras) {
            igual(h, level.getBlockState(m.getPos()).is(vitrine), true, "moldura na vitrine em " + m.getPos());
            for (var g : golpes) m.hurt(g, 100.0F);
            m.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, m.isAlive() && !m.getItem().isEmpty(), true, "peca da moldura em " + m.getPos());
        }
        igual(h, manequins.size(), 2, "manequins");
        for (var m : manequins) {
            BlockPos pe = m.blockPosition();
            igual(h, m.getY(), (double) pe.getY(), "manequim no chao da vitrine");
            for (int k = 0; k < 3; k++) igual(h, level.getBlockState(pe.above(k)).is(vitrine), true, "manequim na vitrine em " + pe.above(k));
            for (var g : golpes) m.hurt(g, 100.0F);
            for (double y = 0.1D; y < 2.0D; y += 0.3D) m.interactAt(p, new net.minecraft.world.phys.Vec3(0.0D, y, 0.0D), net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, m.isAlive(), true, "manequim inteiro");
            for (EquipmentSlot e : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) igual(h, m.getItemBySlot(e).isEmpty(), false, "manequim com " + e);
        }
        igual(h, p.getInventory().isEmpty(), true, "nada foi para a mochila");
    }

    /** Nem picareta, nem TNT, nem pistao tiram a vitrine do lugar. */
    @GameTest(template = VAZIO, batch = "vitrine", timeoutTicks = 60)
    public static void vitrineNaoQuebra(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = h.absolutePos(new BlockPos(1, 3, 1));
        var vitrine = com.povosdomundo.colecionador.Colecoes.VITRINE.get();
        level.setBlockAndUpdate(b, vitrine.defaultBlockState());
        var p = aventureiro(level);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.NETHERITE_PICKAXE));
        igual(h, vitrine.defaultBlockState().getDestroyProgress(p, level, b), 0.0F, "a picareta nao avanca");
        level.explode(null, b.getX() + 0.5D, b.getY() + 1.5D, b.getZ() + 0.5D, 8.0F, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
        igual(h, level.getBlockState(b).is(vitrine), true, "resiste a explosao");
        level.setBlockAndUpdate(b.west(), net.minecraft.world.level.block.Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, net.minecraft.core.Direction.EAST));
        level.setBlockAndUpdate(b.west().below(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.runAfterDelay(10, () -> {
            igual(h, level.getBlockState(b).is(vitrine), true, "o pistao nao empurra");
            for (BlockPos q : new BlockPos[]{b.west().below(), b.west(), b}) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            h.succeed();
        });
    }

    /** A bancada que ja estava no mundo continua la, mas so ensina o caminho. */
    @GameTest(template = VAZIO, batch = "colecionador")
    public static void bancadaAntigaSoEnfeita(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = h.absolutePos(new BlockPos(1, 2, 1));
        var bancada = com.povosdomundo.cartas.Cartas.BANCADA.get().defaultBlockState();
        level.setBlockAndUpdate(b, bancada);
        var p = aventureiro(level);
        p.containerMenu = p.inventoryMenu;      // o jogador de mentira e o mesmo em todos os testes
        bancada.use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(b), net.minecraft.core.Direction.UP, b, false));
        igual(h, p.containerMenu == p.inventoryMenu, true, "nao abre tela");
        igual(h, bancada.getMenuProvider(level, b) == null, true, "sem tela");
        igual(h, level.getBlockState(b).is(bancada.getBlock()), true, "continua no lugar");
        level.setBlockAndUpdate(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        h.succeed();
    }

    // ------------------------------------------------------------------ ferramentas dos povos
    /** Sem amizade a bancada nao monta; ao virar Amigo aprende, e continua sabendo se a amizade acabar. */
    @GameTest(template = VAZIO, batch = "ferr_aprender")
    public static void ferramentaSeAprende(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        int n = 0;
        for (var r : level.getRecipeManager().getRecipes()) if (r instanceof com.povosdomundo.ferramentas.ReceitaEnsinada) n++;
        igual(h, n, 8, "uma receita por povo");
        var menu = new net.minecraft.world.inventory.CraftingMenu(1, p.getInventory(), net.minecraft.world.inventory.ContainerLevelAccess.create(level, h.absolutePos(BlockPos.ZERO)));
        level.players().add(p);
        p.containerMenu = menu;
        try {
            var M = ModItems.MATERIAIS.get(Race.ANAO).get();
            for (int i : new int[]{1, 3, 4, 6}) menu.getSlot(i).set(new ItemStack(M));
            for (int i : new int[]{2, 5}) menu.getSlot(i).set(new ItemStack(net.minecraft.world.item.Items.IRON_BLOCK));
            menu.getSlot(8).set(new ItemStack(net.minecraft.world.item.Items.STICK));
            igual(h, menu.getSlot(0).getItem().isEmpty(), true, "desconhecido nao monta");
            com.povosdomundo.reputacao.Reputacao.gravar(p, Race.ANAO, 40, false);
            igual(h, com.povosdomundo.ferramentas.Aprendizado.sabe(p, Race.ANAO), true, "amigo aprende");
            igual(h, com.povosdomundo.ferramentas.Aprendizado.sabe(p, Race.ORC), false, "so com aquele povo");
            menu.slotsChanged(menu.getSlot(1).container);
            igual(h, menu.getSlot(0).getItem().is(com.povosdomundo.ferramentas.Ferramentas.MARRETA.get()), true, "agora monta: " + menu.getSlot(0).getItem());
            com.povosdomundo.reputacao.Reputacao.gravar(p, Race.ANAO, -50, false);
            igual(h, com.povosdomundo.ferramentas.Aprendizado.sabe(p, Race.ANAO), true, "nao desaprende");
        } finally {
            level.players().remove(p);
            p.containerMenu = p.inventoryMenu;
        }
        h.succeed();
    }

    /** O zumbi troca o jogador pela lata, e a lata quebrada explode em cima dele sem quebrar blocos. */
    @GameTest(template = VAZIO, batch = "ferr_boneco", timeoutTicks = 200)
    public static void bonecoChamaEExplode(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var boneco = ModEntities.BONECO_SUCATA.get().create(level);
        boneco.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D);
        level.addFreshEntity(boneco);
        var zumbi = EntityType.HUSK.create(level);
        zumbi.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 9.5D, 180.0F, 0.0F);
        level.addFreshEntity(zumbi);
        h.runAfterDelay(25, () -> igual(h, zumbi.getTarget() == boneco, true, "alvo: " + zumbi.getTarget()));
        h.runAfterDelay(70, () -> {
            igual(h, zumbi.distanceTo(boneco) < 6.0F, true, "veio atras: " + zumbi.distanceTo(boneco));
            zumbi.setPos(boneco.getX() + 1.0D, boneco.getY(), boneco.getZ());
            float antes = zumbi.getHealth();
            boneco.hurt(level.damageSources().generic(), 100.0F);
            igual(h, boneco.isRemoved(), true, "quebrou");
            igual(h, zumbi.getHealth() < antes, true, "a explosao fere: " + zumbi.getHealth());
            igual(h, level.getBlockState(b.below()).is(net.minecraft.world.level.block.Blocks.STONE), true, "chao inteiro");
            zumbi.discard();
            h.succeed();
        });
    }

    /** Nove blocos de uma vez na parede olhada; agachado, um; o que guarda coisas dentro fica. */
    @GameTest(template = VAZIO, batch = "ferr_marreta")
    public static void marretaAbreTunel(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h), meio = b.offset(0, 1, 6);
        var pedra = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (BlockPos q : BlockPos.betweenClosed(meio.offset(-2, -1, 0), meio.offset(2, 3, 2))) level.setBlock(q, pedra, 2);
        level.setBlock(meio.offset(1, 1, 0), net.minecraft.world.level.block.Blocks.FURNACE.defaultBlockState(), 2);
        var p = aventureiro(level);
        ItemStack marreta = new ItemStack(com.povosdomundo.ferramentas.Ferramentas.MARRETA.get());
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, marreta);
        p.moveTo(meio.getX() + 0.5D, b.getY(), meio.getZ() - 2.5D, 0.0F, 0.0F);
        p.setShiftKeyDown(true);
        p.gameMode.destroyBlock(meio.above(2));
        igual(h, vazios(level, meio), 1, "agachado quebra um");
        level.setBlock(meio.above(2), pedra, 2);
        p.setShiftKeyDown(false);
        p.gameMode.destroyBlock(meio);
        igual(h, vazios(level, meio), 8, "3x3 menos a fornalha");
        igual(h, level.getBlockState(meio.south()).is(net.minecraft.world.level.block.Blocks.STONE), true, "so uma camada");
        igual(h, marreta.getDamageValue(), 9, "gasto por bloco");
        for (BlockPos q : BlockPos.betweenClosed(meio.offset(-2, -1, 0), meio.offset(2, 3, 2))) level.removeBlock(q, false);
        level.getEntitiesOfClass(ItemEntity.class, new AABB(meio).inflate(8.0D)).forEach(net.minecraft.world.entity.Entity::discard);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        h.succeed();
    }

    private static int vazios(ServerLevel level, BlockPos meio) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(meio.offset(-2, -1, 0), meio.offset(2, 3, 2))) if (level.getBlockState(q).isAir()) n++;
        return n;
    }

    /** Sobe a parede ate o topo dela, atravessa o buraco ate o outro lado, e nao fica nada depois. */
    @GameTest(template = VAZIO, batch = "ferr_semente", timeoutTicks = 200)
    public static void sementeViraEscadaEPonte(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h), pe = b.offset(0, 0, 5);
        var pedra = net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        for (int y = 0; y < 6; y++) level.setBlock(pe.offset(0, y, 1), pedra, 2);
        var muda = com.povosdomundo.ferramentas.Ferramentas.TREPADEIRA.get().defaultBlockState().setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RUMO, net.minecraft.core.Direction.SOUTH)
                .setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RESTA, 11);
        level.setBlock(pe, muda, 3);
        BlockPos beira = b.offset(5, -1, 0);      // logo depois da borda da pista
        level.setBlock(beira.offset(6, 0, 0), pedra, 2);
        level.setBlock(beira, muda.setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.PONTE, true).setValue(com.povosdomundo.ferramentas.TrepadeiraBlock.RUMO, net.minecraft.core.Direction.EAST), 3);
        h.runAfterDelay(60, () -> {
            var t = com.povosdomundo.ferramentas.Ferramentas.TREPADEIRA.get();
            int alto = 0, longe = 0;
            for (int i = 0; i < 12; i++) {
                if (level.getBlockState(pe.above(i)).is(t)) alto++;
                if (level.getBlockState(beira.east(i)).is(t)) longe++;
            }
            igual(h, alto, 6, "altura da parede");
            igual(h, longe, 6, "tamanho do buraco");
            igual(h, level.getBlockState(pe).isLadder(level, pe, porcoSolto(level)), true, "da para escalar");
            igual(h, level.getBlockState(beira).getCollisionShape(level, beira).max(net.minecraft.core.Direction.Axis.Y), 1.0D, "ponte rente ao chao");
            // adianta o relogio: seca e some
            for (int fase = 0; fase < 2; fase++) level.getBlockState(beira).tick(level, beira, level.random);
            igual(h, level.getBlockState(beira).isAir(), true, "sumiu");
            for (int i = 0; i < 12; i++) {
                level.removeBlock(pe.above(i), false);
                level.removeBlock(pe.offset(0, i, 1), false);
                level.removeBlock(beira.east(i), false);
            }
            h.succeed();
        });
    }

    private static net.minecraft.world.entity.animal.Pig porcoSolto(ServerLevel level) {
        return net.minecraft.world.entity.EntityType.PIG.create(level);
    }

    /** O arpao traz item e porco sem ferir, vai ate o troll em vez de trazer, e o arpeu puxa quem segura o botao. */
    @GameTest(template = VAZIO, batch = "ferr_corda", timeoutTicks = 300)
    public static void cordasPuxam(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 8.0F);
        var porco = porco(level, b.offset(0, 0, 9));      // sem vontade propria: solto, ele passeava antes da conferencia
        float vida = porco.getHealth();
        com.povosdomundo.ferramentas.Corda.lancar(p, false);
        h.runAfterDelay(45, () -> {
            igual(h, porco.distanceTo(p) < 3.5F, true, "o porco veio: " + porco.distanceTo(p));
            igual(h, porco.getHealth(), vida, "sem se ferir");
            porco.discard();
            com.povosdomundo.ferramentas.Corda.de(p).forEach(net.minecraft.world.entity.Entity::discard);
            var item = new ItemEntity(level, b.getX() + 0.5D, b.getY() + 0.1D, b.getZ() + 9.5D, new ItemStack(net.minecraft.world.item.Items.DIAMOND), 0, 0, 0);
            level.addFreshEntity(item);
            com.povosdomundo.ferramentas.Corda.lancar(p, false);
            h.runAfterDelay(40, () -> {
                igual(h, item.distanceTo(p) < 3.5F, true, "o item veio: " + item.distanceTo(p));
                item.discard();
                com.povosdomundo.ferramentas.Corda.de(p).forEach(net.minecraft.world.entity.Entity::discard);
                var troll = ModEntities.TROLL.get().create(level);
                troll.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 9.5D, 180.0F, 0.0F);
                troll.setNoAi(true);
                level.addFreshEntity(troll);
                p.setDeltaMovement(0.0D, 0.0D, 0.0D);
                var corda = com.povosdomundo.ferramentas.Corda.lancar(p, false);
                h.runAfterDelay(12, () -> {
                    igual(h, corda.presa() && corda.levaDono() && corda.alvo() == troll, true, "presa no grande");
                    igual(h, p.getDeltaMovement().z > 0.2D, true, "leva o dono: " + p.getDeltaMovement());
                    troll.discard();
                    corda.discard();
                    for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, 0, 12), b.offset(1, 8, 12))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                    p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.povosdomundo.ferramentas.Ferramentas.ARPEU.get()));
                    p.setXRot(-20.0F);
                    p.setDeltaMovement(0.0D, 0.0D, 0.0D);
                    p.startUsingItem(net.minecraft.world.InteractionHand.MAIN_HAND);
                    var gancho = com.povosdomundo.ferramentas.Corda.lancar(p, true);
                    h.runAfterDelay(12, () -> {
                        igual(h, gancho.presa(), true, "cravou");
                        igual(h, p.getDeltaMovement().z > 0.3D && p.getDeltaMovement().y > 0.05D, true, "sobe: " + p.getDeltaMovement());
                        p.stopUsingItem();
                        h.runAfterDelay(3, () -> {
                            igual(h, gancho.isRemoved(), true, "soltou o botao, soltou a corda");
                            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                            p.setDeltaMovement(0.0D, 0.0D, 0.0D);
                            for (BlockPos q : BlockPos.betweenClosed(b.offset(-1, 0, 12), b.offset(1, 8, 12))) level.removeBlock(q, false);
                            h.succeed();
                        });
                    });
                });
            });
        });
    }

    /** Boleadeira prende e volta para o chao; o mapa sorteia longe, a cova aparece perto do dono e so a pa abre. */
    @GameTest(template = VAZIO, batch = "ferr_mapa", timeoutTicks = 200)
    public static void boleadeiraPaEMapa(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos b = pista(h);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 5.0F);
        var porco = porco(level, b.offset(0, 0, 7));
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.povosdomundo.ferramentas.Ferramentas.BOLEADEIRA.get()));
        p.getMainHandItem().use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, p.getMainHandItem().isEmpty(), true, "arremessada");

        ItemStack mapa = new ItemStack(com.povosdomundo.ferramentas.Ferramentas.MAPA.get());
        com.povosdomundo.ferramentas.MapaCharadaItem.sortear(mapa, level, b, level.random);
        double longe = Math.hypot(mapa.getTag().getInt("CovaX") - b.getX(), mapa.getTag().getInt("CovaZ") - b.getZ());
        igual(h, longe >= 148.0D && longe <= 452.0D, true, "distancia " + longe);
        igual(h, com.povosdomundo.ferramentas.MapaCharadaItem.versos(mapa).size(), 3, "tres versos");
        mapa.getTag().putInt("CovaX", b.getX());
        mapa.getTag().putInt("CovaZ", b.getZ() + 4);
        p.getInventory().setItem(9, mapa);
        h.runAfterDelay(25, () -> {
            igual(h, com.povosdomundo.event.Atordoar.atordoado(porco), true, "porco preso");
            igual(h, contar(level, new AABB(b).inflate(16.0D), com.povosdomundo.ferramentas.Ferramentas.BOLEADEIRA.get()), 1, "caiu no chao");
            porco.discard();
        });
        h.onEachTick(() -> mapa.inventoryTick(level, p, 9, false));
        h.runAfterDelay(45, () -> {
            BlockPos cova = b.offset(0, 0, 4);
            igual(h, level.getBlockState(cova).is(com.povosdomundo.ferramentas.Ferramentas.COVA.get()), true, "cova enterrada");
            var toque = new net.minecraft.world.phys.BlockHitResult(cova.getCenter(), net.minecraft.core.Direction.UP, cova, false);
            level.getBlockState(cova).use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND, toque);
            igual(h, level.getBlockState(cova).is(com.povosdomundo.ferramentas.Ferramentas.COVA.get()), true, "sem a pa nao abre");
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(com.povosdomundo.ferramentas.Ferramentas.PA.get()));
            level.getBlockState(cova).use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND, toque);
            igual(h, level.getBlockState(cova).isAir(), true, "aberta");
            igual(h, mapa.isEmpty(), true, "mapa gasto");
            igual(h, level.getEntitiesOfClass(ItemEntity.class, new AABB(cova).inflate(4.0D)).size() >= 4, true, "tesouro");
            p.getInventory().clearContent();
            limpar(h);
            level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(20.0D)).forEach(net.minecraft.world.entity.Entity::discard);
            h.succeed();
        });
    }

    // ------------------------------------------------------------------ guardioes da mata
    /** Anda sem subir em parede, copia uma carta so, da um fruto so e derruba quem insiste em bater. */
    @GameTest(template = VAZIO, batch = "mata_ilha", timeoutTicks = 200)
    public static void cascoIlha(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        var ilha = ModEntities.CASCO_ILHA.get().create(level);
        ilha.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(ilha);
        var p = aventureiro(level);
        igual(h, ilha.getParts().length, 11, "partes");
        igual(h, ilha.getParts()[0].getId(), ilha.getId() + 1, "numero da primeira parte");
        h.runAfterDelay(2, () -> {
            igual(h, level.getEntityOrPart(ilha.altar().getId()) == ilha.altar(), true, "o clique acha o altar");
            var carta = new ItemStack(com.povosdomundo.cartas.Cartas.item(com.povosdomundo.cartas.TipoCarta.TROLL, com.povosdomundo.cartas.NivelCarta.RARA));
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.STICK));
            ilha.altar().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, ilha.altarAceso(), true, "graveto nao gasta o altar");
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, carta);
            ilha.altar().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            ilha.altar().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, p.getInventory().countItem(carta.getItem()), 2, "a carta e uma copia so");
            igual(h, ilha.altarAceso(), false, "altar apagado");
            ilha.fruto().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            ilha.fruto().interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
            igual(h, p.getInventory().countItem(com.povosdomundo.mata.Mata.FRUTO.get()), 1, "um fruto so");
            var salvo = new net.minecraft.nbt.CompoundTag();
            ilha.addAdditionalSaveData(salvo);
            var outra = ModEntities.CASCO_ILHA.get().create(level);
            outra.readAdditionalSaveData(salvo);
            igual(h, outra.altarAceso() || outra.comFruto(), false, "o altar gasto e o fruto colhido ficam gravados");

            var costas = ilha.noMundo(new net.minecraft.world.phys.Vec3(0.0D, 2.0D, -7.4D));
            p.moveTo(costas.x, costas.y, costas.z, 0.0F, 0.0F);
            igual(h, ilha.noCipo(p), 0, "agarrado no cipo de tras");
            var frente = ilha.noMundo(new net.minecraft.world.phys.Vec3(0.0D, 2.0D, 7.4D));
            p.moveTo(frente.x, frente.y, frente.z, 0.0F, 0.0F);
            igual(h, ilha.noCipo(p), -1, "na frente nao ha cipo");
            var alto = ilha.noMundo(new net.minecraft.world.phys.Vec3(1.0D, com.povosdomundo.mata.CascoIlha.TOPO, 0.0D));
            p.moveTo(alto.x, alto.y, alto.z, 0.0F, 0.0F);
            igual(h, ilha.aBordo(p), true, "em cima dela");

            float vida = ilha.getHealth();
            ilha.getParts()[0].hurt(level.damageSources().playerAttack(p), 14.0F);
            igual(h, ilha.sacudindo(0.0F) < 0.0F, true, "um golpe ela aguenta");
            ilha.getParts()[0].hurt(level.damageSources().playerAttack(p), 20.0F);
            igual(h, ilha.sacudindo(0.0F) >= 0.0F, true, "se sacode");
            igual(h, ilha.getHealth(), vida, "nao perde vida");
            double z = ilha.getZ();
            h.runAfterDelay(com.povosdomundo.mata.CascoIlha.SACUDIDA + 2, () -> {
                igual(h, ilha.sacudindo(0.0F) < 0.0F, true, "parou de se sacudir");
                igual(h, Math.abs(ilha.getZ() - z) < 0.01D, true, "nao anda enquanto se sacode");
                ilha.andar(0.0F);
                h.runAfterDelay(40, () -> {
                    igual(h, ilha.getZ() - z > 1.0D, true, "andou: " + (ilha.getZ() - z));
                    igual(h, Math.abs(ilha.getY() - b.getY()) < 1.5D, true, "pes no chao: " + (ilha.getY() - b.getY()));
                    ilha.discard();
                    h.succeed();
                });
            });
        });
    }

    /** O fruto: montaria para sempre e com bagagem, companheiro por um tempo, inimigo com premio dobrado. */
    @GameTest(template = VAZIO, batch = "mata_fruto", timeoutTicks = 100)
    public static void frutoDoColosso(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        chunks(level, b.getX(), b.getZ(), 1, true);      // o companheiro fica a 4 blocos e pode cair no chunk vizinho, que parado nao conta o tempo
        var p = aventureiro(level);
        var lobo = ModEntities.LOBO_GIGANTE.get().create(level);
        lobo.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(lobo);
        var fruto = new ItemStack(com.povosdomundo.mata.Mata.FRUTO.get(), 9);
        java.util.function.Consumer<net.minecraft.world.entity.LivingEntity> dar = e -> fruto.interactLivingEntity(p, e, net.minecraft.world.InteractionHand.MAIN_HAND);
        dar.accept(lobo);
        igual(h, fruto.getCount(), 9, "selvagem nao come");
        lobo.setTamed(true);
        lobo.setOwnerUUID(p.getUUID());
        float vida = lobo.getMaxHealth(), largura = lobo.getBbWidth();
        dar.accept(lobo);
        igual(h, fruto.getCount(), 8, "comeu um");
        igual(h, lobo.getBbWidth() > largura * 1.4F && lobo.getMaxHealth() > vida * 1.3F, true, "maior e com mais vida");
        dar.accept(lobo);
        igual(h, fruto.getCount(), 8, "so uma vez");
        lobo.bagagem().setItem(5, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 7));
        var salvo = new net.minecraft.nbt.CompoundTag();
        lobo.saveWithoutId(salvo);
        var volta = ModEntities.LOBO_GIGANTE.get().create(level);
        volta.load(salvo);
        igual(h, volta.temBagagem() && volta.bagagem().getItem(5).getCount() == 7 && com.povosdomundo.alfa.Alfas.tamanho(volta) > 1.4F, true, "tamanho e bagagem ficam gravados");

        var amigo = ModEntities.WARRIORS.get(com.povosdomundo.entity.WarriorType.values()[0]).get().create(level);
        amigo.moveTo(b.getX() + 4.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        amigo.acompanhar(p.getUUID());
        level.addFreshEntity(amigo);
        dar.accept(amigo);
        igual(h, com.povosdomundo.alfa.Alfas.tamanho(amigo), 2.0F, "companheiro gigante");
        amigo.getPersistentData().putLong(com.povosdomundo.alfa.Alfas.ENCOLHE, level.getGameTime() + 5L);
        var troll = ModEntities.TROLL.get().create(level);
        troll.moveTo(b.getX() - 4.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(troll);
        dar.accept(troll);
        igual(h, com.povosdomundo.alfa.Alfas.alfa(troll), true, "troll gigante");
        igual(h, fruto.getCount(), 6, "tres frutos no total");
        h.runAfterDelay(10, () -> {
            igual(h, com.povosdomundo.alfa.Alfas.tamanho(amigo), 1.0F, "o efeito passou (vivo " + amigo.isAlive() + ", tiques " + amigo.tickCount
                    + ", chunk ativo " + level.isPositionEntityTicking(amigo.blockPosition()) + ", em " + amigo.blockPosition() + ")");
            for (var e : java.util.List.of(lobo, amigo, troll)) e.discard();
            chunks(level, b.getX(), b.getZ(), 1, false);
            h.succeed();
        });
    }

    /** A conta da mata: quatro avisos, a oferenda no tronco, o tempo que apaga e o presente de quem respeita. */
    @GameTest(template = VAZIO, batch = "mata_curupira", timeoutTicks = 400)
    public static void curupira(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-12, -1, -12), b.offset(12, -1, 20))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var conta = com.povosdomundo.mata.Caca.conta(level, p.getUUID(), b);
        conta.pontos = conta.respeito = 0.0D;
        int[] esperado = {0, 0, 0, 0, 1, 1, 1, 2, 2, 2, 3, 3, 3, 4};
        for (int i = 0; i < 14; i++) {
            com.povosdomundo.mata.Caca.cacou(p, b, 1.0D);
            igual(h, conta.estagio(), esperado[i], "estagio com " + (i + 1) + " bichos");
        }
        igual(h, com.povosdomundo.mata.Caca.conta(level, p.getUUID(), b.offset(600, 0, 0)).estagio(), 0, "outra mata, outra conta");
        var ele = com.povosdomundo.mata.Curupira.cacar(p);
        igual(h, ele != null && ele.jeito() == com.povosdomundo.mata.Curupira.Jeito.RAIVA, true, "ele veio");
        igual(h, com.povosdomundo.mata.Curupira.cacar(p) == null, true, "um de cada vez");
        ele.hurt(level.damageSources().playerAttack(p), 500.0F);
        igual(h, ele.isRemoved() && !ele.isDeadOrDying(), true, "vencido, some sem morrer");
        igual(h, conta.estagio(), 0, "a conta baixou");
        igual(h, conta.pontos, 4.0D, "mas nao zerou");

        conta.pontos = 14.0D;
        var bolo = new ItemStack(net.minecraft.world.item.Items.PUMPKIN_PIE, 2);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, bolo);
        ele = com.povosdomundo.mata.Curupira.cacar(p);
        ele.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        ele.interact(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, conta.estagio(), 0, "duas tortas acalmam");
        igual(h, bolo.isEmpty(), true, "ele comeu as duas");
        ele.discard();

        for (int i = 0; i < 9; i++) com.povosdomundo.mata.Caca.plantou(p, b);
        igual(h, Math.abs(conta.respeito - 1.0D) < 0.01D, true, "so cinco mudas por dia: " + conta.respeito);
        p.getInventory().clearContent();
        var visita = com.povosdomundo.mata.Curupira.visitar(p);
        igual(h, visita != null && !visita.canAttack(p), true, "visita nao ataca");
        var zumbi = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        h.runAfterDelay(80, () -> {
            boolean ganhou = p.getInventory().countItem(com.povosdomundo.mata.Mata.ASSOBIO.get()) > 0
                    || !level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(b).inflate(24.0D), i -> i.getItem().is(com.povosdomundo.mata.Mata.ASSOBIO.get())).isEmpty();
            igual(h, ganhou, true, "deixou o Assobio");
            visita.discard();
            var amigo = com.povosdomundo.mata.Curupira.ajudar(p);
            igual(h, amigo != null && !amigo.canAttack(p), true, "ajudante nao ataca o dono");
            zumbi.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 6.5D, 0.0F, 0.0F);
            zumbi.setNoAi(true);
            zumbi.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD, new ItemStack(net.minecraft.world.item.Items.STONE_BUTTON));
            level.addFreshEntity(zumbi);
            h.runAfterDelay(120, () -> {
                igual(h, zumbi.getHealth() < zumbi.getMaxHealth(), true, "ajudante bateu no zumbi");
                amigo.discard();
                zumbi.discard();
                h.succeed();
            });
        });
    }

    /** O Boitata so se ofende com fogo na mao, esquece quem o guarda, revida quem bate e vira escama. */
    @GameTest(template = VAZIO, batch = "mata_boitata", timeoutTicks = 400)
    public static void boitata(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        level.setDayTime(18000);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        var mao = net.minecraft.world.InteractionHand.MAIN_HAND;
        igual(h, com.povosdomundo.mata.Boitata.comLuz(p), false, "maos vazias");
        for (var item : new net.minecraft.world.item.Item[]{net.minecraft.world.item.Items.TORCH, net.minecraft.world.item.Items.LANTERN, net.minecraft.world.item.Items.LAVA_BUCKET}) {
            p.setItemInHand(mao, new ItemStack(item));
            igual(h, com.povosdomundo.mata.Boitata.comLuz(p), true, item.toString());
        }
        for (var item : new net.minecraft.world.item.Item[]{com.povosdomundo.mata.Mata.LANTERNA.get(), com.povosdomundo.mata.Mata.TOCHA_ITEM.get(), net.minecraft.world.item.Items.STONE}) {
            p.setItemInHand(mao, new ItemStack(item));
            igual(h, com.povosdomundo.mata.Boitata.comLuz(p), false, item.toString());
        }
        BlockPos b = pista(h);
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-14, -1, -14), b.offset(14, -1, 22))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
        var cobra = ModEntities.BOITATA.get().create(level);
        cobra.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(cobra);
        var porco = porco(level, b.offset(0, 0, 9));
        cobra.setTarget(porco);
        h.runAfterDelay(70, () -> {
            igual(h, cobra.getTarget() == null, true, "sem luz na mao, esqueceu");
            igual(h, porco.getHealth() < porco.getMaxHealth(), true, "mas antes mordeu");
            igual(h, Math.abs(cobra.getY() - b.getY()) < 2.5D, true, "anda rente ao chao: " + (cobra.getY() - b.getY()));
            cobra.hurt(level.damageSources().mobAttack(porco), 1.0F);
            igual(h, cobra.getTarget() == porco, true, "revida");
            cobra.die(level.damageSources().playerAttack(p));
            igual(h, contar(level, new AABB(b).inflate(24.0D), com.povosdomundo.mata.Mata.ESCAMA.get()) >= 2, true, "deixou escamas");
            // a tocha pega no chao, na parede e dentro da agua
            var tocha = com.povosdomundo.mata.Mata.TOCHA.get().defaultBlockState();
            level.setBlock(b, tocha.setValue(com.povosdomundo.mata.TochaBlock.AGUA, true), 3);
            igual(h, level.getBlockState(b).getLightEmission(level, b), 15, "luz");
            igual(h, level.getFluidState(b).isSource(), true, "dentro da agua");
            level.setBlock(b.below(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            igual(h, level.getBlockState(b).is(com.povosdomundo.mata.Mata.TOCHA.get()), false, "sem apoio, cai");
            level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            cobra.discard();
            porco.discard();
            h.succeed();
        });
    }

    private static <T extends net.minecraft.world.entity.Entity> T solta(ServerLevel level, net.minecraft.world.entity.EntityType<T> tipo, BlockPos b, double x, double z) {
        T e = tipo.create(level);
        e.moveTo(b.getX() + 0.5D + x, b.getY(), b.getZ() + 0.5D + z, 0.0F, 0.0F);
        level.addFreshEntity(e);
        return e;
    }

    private static void piso(ServerLevel level, BlockPos b, int r) {
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-r, -1, -r), b.offset(r, -1, r))) level.setBlock(q, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
    }

    /** Manada de auroques: com bezerro, so o maior investe e os outros guardam; sem bezerro, todos investem; a trompa leva a manada. */
    @GameTest(template = VAZIO, batch = "fera_auroque", timeoutTicks = 500)
    public static void auroques(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 20);
        var tipo = ModEntities.AUROQUE.get();
        var bois = new java.util.ArrayList<com.povosdomundo.fera.Auroque>();
        for (int i = 0; i < 4; i++) {
            var a = solta(level, tipo, b, i * 3 - 5, i % 2 * 3);
            a.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(50.0D + i * 8);
            a.setHealth(a.getMaxHealth());
            bois.add(a);
        }
        var maior = bois.get(3);
        igual(h, maior.porte() > bois.get(0).porte() + 0.15F, true, "mais vida, maior");
        var bezerro = solta(level, tipo, b, 0, -2);
        bezerro.setBaby(true);
        var zumbi = net.minecraft.world.entity.EntityType.HUSK.create(level);
        zumbi.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 14.5D, 180.0F, 0.0F);
        zumbi.setNoAi(true);
        zumbi.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(900.0D);
        zumbi.setHealth(900.0F);
        level.addFreshEntity(zumbi);
        bois.get(0).hurt(level.damageSources().mobAttack(zumbi), 1.0F);
        h.runAfterDelay(30, () -> {
            igual(h, maior.getTarget() == zumbi, true, "o maior investe");
            for (int i = 0; i < 3; i++) igual(h, bois.get(i).guardando(), true, "guarda " + i);
        });
        h.runAfterDelay(140, () -> {
            igual(h, zumbi.getHealth() < 900.0F, true, "o maior acertou");
            for (int i = 0; i < 3; i++) igual(h, bois.get(i).distanceTo(bezerro) < 8.0F, true, "perto do bezerro: " + bois.get(i).distanceTo(bezerro));
            bezerro.discard();
            bois.get(0).hurt(level.damageSources().mobAttack(zumbi), 1.0F);
        });
        h.runAfterDelay(165, () -> {
            for (var a : bois) igual(h, a.getTarget() == zumbi, true, "sem bezerro, todos investem");
            zumbi.discard();
        });
        h.runAfterDelay(190, () -> {
            for (var a : bois) igual(h, a.getTarget() == null && !a.guardando(), true, "sem ameaca, voltam a pastar");
            var p = aventureiro(level);
            p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
            igual(h, com.povosdomundo.fera.Auroque.chamar(p), 4, "a trompa chamou os quatro");
            igual(h, maior.seguindo(), true, "seguem");
            maior.hurt(level.damageSources().playerAttack(p), 1.0F);
            maior.die(level.damageSources().playerAttack(p));
            igual(h, contar(level, new AABB(b).inflate(24.0D), com.povosdomundo.fera.Feras.COURO.get()) >= 2, true, "deixou couro grosso");
            for (var a : bois) a.discard();
            h.succeed();
        });
    }

    /** Pele conforme os golpes, venda no quadro, bicho de criacao sem valor. */
    @GameTest(template = VAZIO, batch = "fera_pele")
    public static void esfolar(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 6);
        var p = aventureiro(level);
        var mao = net.minecraft.world.InteractionHand.MAIN_HAND;
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        p.setItemInHand(mao, new ItemStack(com.povosdomundo.fera.Feras.FACA.get()));
        AABB area = new AABB(b).inflate(12.0D);
        int[] golpes = {1, 3, 6};
        for (int i = 0; i < 3; i++) {
            var porco = porco(level, b.offset(2, 0, 2));
            porco.setHealth(10.0F);
            porco.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0D);
            for (int k = 1; k < golpes[i]; k++) {
                porco.invulnerableTime = 0;
                porco.hurt(level.damageSources().playerAttack(p), 0.5F);
            }
            porco.invulnerableTime = 0;
            porco.hurt(level.damageSources().playerAttack(p), 100.0F);
            igual(h, contar(level, area, com.povosdomundo.fera.Feras.PELES.get(2 - i).get()), 1, golpes[i] + " golpes");
        }
        igual(h, p.getMainHandItem().getDamageValue(), 3, "a faca gastou");
        p.setItemInHand(mao, ItemStack.EMPTY);
        var solto = porco(level, b.offset(2, 0, 2));
        solto.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10.0D);
        var perfeita = com.povosdomundo.fera.PeleItem.de(solto, 2);
        perfeita.setCount(5);
        solto.getPersistentData().putBoolean("povos_criado", true);
        var criado = com.povosdomundo.fera.PeleItem.de(solto, 2);
        solto.discard();
        p.setItemInHand(mao, perfeita);
        igual(h, com.povosdomundo.fera.Feras.vender(p, mao, com.povosdomundo.entity.Race.ELFO), true, "vendeu");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 8, "cinco peles perfeitas de porco");
        p.setItemInHand(mao, criado);
        com.povosdomundo.fera.Feras.vender(p, mao, com.povosdomundo.entity.Race.ELFO);
        igual(h, p.getMainHandItem() == criado, true, "bicho de criacao fica na mao");
        p.setItemInHand(mao, new ItemStack(net.minecraft.world.item.Items.STICK));
        igual(h, com.povosdomundo.fera.Feras.vender(p, mao, com.povosdomundo.entity.Race.ELFO), false, "graveto abre o quadro");
        p.getInventory().clearContent();
        h.succeed();
    }

    /** O laco: isca chama, pequeno fica preso, forte arrebenta, fraco vai para o saco, volta ao chao e vale no quadro. */
    @GameTest(template = VAZIO, batch = "fera_laco", timeoutTicks = 500)
    public static void laco(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 14);
        var p = aventureiro(level);
        var mao = net.minecraft.world.InteractionHand.MAIN_HAND;
        p.getInventory().clearContent();
        var bloco = com.povosdomundo.fera.Feras.LACO.get().defaultBlockState();
        var armado = com.povosdomundo.fera.LacoBlock.ARMADO;
        var presa = com.povosdomundo.fera.Feras.PRESA.get();
        level.setBlock(b, bloco, 3);
        var laco = (com.povosdomundo.fera.LacoBlock.Laco) level.getBlockEntity(b);
        var toque = new net.minecraft.world.phys.BlockHitResult(b.getCenter(), net.minecraft.core.Direction.UP, b, false);
        p.setItemInHand(mao, new ItemStack(net.minecraft.world.item.Items.CARROT, 2));
        level.getBlockState(b).use(level, p, mao, toque);
        igual(h, laco.isca().is(net.minecraft.world.item.Items.CARROT) && p.getMainHandItem().getCount() == 1, true, "isca posta");
        var porco = solta(level, net.minecraft.world.entity.EntityType.PIG, b, 7, 5);
        AABB area = new AABB(b).inflate(4.0D);
        h.succeedWhen(() -> {
            igual(h, contar(level, area, presa), 1, "porco preso");
            igual(h, porco.isRemoved(), true, "o porco sumiu");
            igual(h, level.getBlockState(b).getValue(armado), false, "desarmou");
            igual(h, laco.isca().isEmpty(), true, "a isca foi comida");
            for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) i.discard();
            p.setItemInHand(mao, ItemStack.EMPTY);
            level.getBlockState(b).use(level, p, mao, toque);
            igual(h, level.getBlockState(b).getValue(armado), true, "armou de novo");

            var boi = solta(level, ModEntities.AUROQUE.get(), b, 0, 0);
            igual(h, com.povosdomundo.fera.Feras.prende(boi), true, "auroque pode ser preso");
            laco.pisou(level, boi);
            igual(h, boi.isRemoved(), false, "forte demais");
            boi.setHealth(10.0F);
            laco.pisou(level, boi);
            igual(h, boi.isRemoved(), true, "fraco, ficou");
            igual(h, contar(level, area, presa), 1, "auroque amarrado");
            ItemStack saco = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area).get(0).getItem().copy();
            level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            p.setItemInHand(mao, saco.copy());
            var chao = b.offset(0, -1, 3);
            p.getMainHandItem().useOn(new net.minecraft.world.item.context.UseOnContext(p, mao, new net.minecraft.world.phys.BlockHitResult(chao.getCenter(), net.minecraft.core.Direction.UP, chao, false)));
            var solto = level.getEntitiesOfClass(com.povosdomundo.fera.Auroque.class, new AABB(b).inflate(8.0D));
            igual(h, solto.size(), 1, "voltou ao chao");
            igual(h, solto.get(0).getHealth(), 10.0F, "com a mesma vida");
            igual(h, p.getMainHandItem().isEmpty(), true, "saco vazio");
            solto.get(0).discard();
            p.setItemInHand(mao, saco);
            igual(h, com.povosdomundo.fera.Feras.vender(p, mao, com.povosdomundo.entity.Race.ELFO), true, "entregue vivo");
            igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 15, "quanto vale um auroque vivo");
            for (var i : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, area)) i.discard();
            p.getInventory().clearContent();
        });
    }

    /** A paz da capivara e a sorte da lebre. */
    @GameTest(template = VAZIO, batch = "fera_capivara", timeoutTicks = 200)
    public static void capivaraELebre(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 14);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.setLastHurtMob(null);
        p.getPersistentData().remove("povos_capivara_ate");
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        var zumbi = net.minecraft.world.entity.EntityType.HUSK.create(level);
        zumbi.moveTo(b.getX() + 6.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        zumbi.setNoAi(true);
        level.addFreshEntity(zumbi);
        zumbi.setTarget(p);
        igual(h, zumbi.getTarget() == p, true, "sem capivara, o monstro mira");
        zumbi.setTarget(null);
        var uma = solta(level, ModEntities.CAPIVARA.get(), b, 2, 0);
        var outra = solta(level, ModEntities.CAPIVARA.get(), b, -2, 1);
        igual(h, com.povosdomundo.fera.Capivara.protege(p), true, "em paz");
        zumbi.setTarget(p);
        igual(h, zumbi.getTarget() == null, true, "perto dela, ninguem mira");
        p.setLastHurtMob(zumbi);
        igual(h, com.povosdomundo.fera.Capivara.protege(p), false, "quem briga nao tem paz");
        p.setLastHurtMob(null);
        uma.die(level.damageSources().playerAttack(p));
        igual(h, com.povosdomundo.fera.Capivara.protege(p), false, "matou uma, perdeu a paz");
        p.getPersistentData().remove("povos_capivara_ate");
        igual(h, com.povosdomundo.fera.Capivara.protege(p), true, "passado o dia, a paz volta");
        outra.discard();

        var lebre = solta(level, ModEntities.LEBRE_GALHADA.get(), b, 4, 4);
        lebre.setNoAi(true);
        lebre.imitar(p);
        int fugiu = 0;
        var flecha = new net.minecraft.world.entity.projectile.Arrow(level, 0, 0, 0);
        for (int i = 0; i < 200; i++) {
            lebre.invulnerableTime = 0;
            if (!lebre.hurt(level.damageSources().arrow(flecha, p), 0.01F)) fugiu++;
        }
        igual(h, fugiu > 120 && fugiu < 180, true, "desvia de tres em cada quatro flechas: " + fugiu);
        lebre.invulnerableTime = 0;
        lebre.hurt(level.damageSources().playerAttack(p), 0.01F);
        igual(h, com.povosdomundo.fera.Feras.sorteDeCarta(lebre), 1.0D, "sem pe de lebre");
        p.getInventory().add(new ItemStack(com.povosdomundo.fera.Feras.PE.get()));
        igual(h, com.povosdomundo.fera.Feras.sorteDeCarta(lebre), 1.25D, "com pe de lebre");
        lebre.invulnerableTime = 0;
        lebre.hurt(level.damageSources().playerAttack(p), 100.0F);
        igual(h, contar(level, new AABB(b).inflate(10.0D), com.povosdomundo.fera.Feras.PE.get()), 1, "deixou o pe");
        p.getInventory().clearContent();
        zumbi.discard();
        h.succeed();
    }

    /** O Devorador cresce com o que come, engasga com o que faz mal, guarda o estagio e paga pelo tamanho. */
    @GameTest(template = VAZIO, batch = "devorador", timeoutTicks = 600)
    public static void devorador(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 16);
        var tipo = ModEntities.DEVORADOR.get();
        var d = solta(level, tipo, b, 0, 0);
        igual(h, d.estagio(), 1, "nasce filhote");
        float largura = d.getBbWidth();
        for (int e = 2; e <= 5; e++) {
            for (int i = 0; i < 4; i++) {
                igual(h, d.estagio(), e - 1, "ainda nao: " + i);
                var porco = porco(level, b.offset(3, 0, 3));
                d.comer(level, porco);
                porco.discard();
            }
            igual(h, d.estagio(), e, "cresceu");
        }
        igual(h, d.getBbWidth() > largura * 5.0F, true, "de " + largura + " para " + d.getBbWidth());
        igual(h, d.getMaxHealth(), 380.0F, "vida do adulto");
        igual(h, d.presa(solta(level, ModEntities.CAPIVARA.get(), b, 5, 5)), false, "capivara nao");
        var gravado = new net.minecraft.nbt.CompoundTag();
        d.setHealth(200.0F);
        d.saveWithoutId(gravado);
        d.discard();
        var outro = tipo.create(level);
        outro.load(gravado);
        igual(h, outro.estagio() + "/" + outro.getHealth(), "5/200.0", "guardou estagio e vida");
        outro.engasgar(level, false);
        float antes = outro.getHealth();
        igual(h, outro.engasgado(), true, "engasgou");
        outro.hurt(level.damageSources().magic(), 10.0F);
        igual(h, antes - outro.getHealth() >= 19.0F, true, "apanha em dobro: " + (antes - outro.getHealth()));
        for (var c : level.getEntitiesOfClass(com.povosdomundo.fera.Capivara.class, new AABB(b).inflate(12.0D))) c.discard();

        // premio conforme o estagio
        AABB area = new AABB(b).inflate(10.0D);
        for (int e : new int[]{1, 5}) {
            var m = solta(level, tipo, b, 0, 0);
            m.estagio(e);
            m.die(level.damageSources().generic());
            igual(h, contar(level, area, com.povosdomundo.devorador.Devoradores.DENTE.get()), e == 1 ? 0 : 7, "dentes no estagio " + e);
            igual(h, contar(level, area, com.povosdomundo.devorador.Devoradores.BUCHO.get()), e == 1 ? 0 : 1, "bucho no estagio " + e);
            m.discard();
        }
        for (var i : level.getEntitiesOfClass(ItemEntity.class, area)) i.discard();

        // ele caca sozinho e nao sobra carne; depois suga um baiacu
        var filhote = solta(level, tipo, b, 0, 0);
        filhote.estagio(2);
        var vaca = solta(level, net.minecraft.world.entity.EntityType.PIG, b, 6, 0);
        h.runAfterDelay(400, () -> {
            igual(h, vaca.isAlive(), false, "comeu o porco");
            igual(h, filhote.comidos(), 1, "contou a refeicao");
            igual(h, contar(level, new AABB(b).inflate(14.0D), net.minecraft.world.item.Items.PORKCHOP), 0, "nao sobrou nada");
            filhote.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
            filhote.estagio(4);
            var isca = new ItemEntity(level, b.getX() + 0.5D, b.getY() + 0.3D, b.getZ() + 5.0D, new ItemStack(net.minecraft.world.item.Items.PUFFERFISH));
            isca.setDeltaMovement(0.0D, 0.0D, 0.0D);
            level.addFreshEntity(isca);
            filhote.setYRot(0.0F);
            filhote.comecarASugar();
            h.runAfterDelay(38, () -> {
                igual(h, filhote.engasgado(), true, "engoliu o baiacu; isca viva: " + isca.isAlive() + " em " + isca.position().subtract(filhote.position()));
                filhote.discard();
                h.succeed();
            });
        });
    }

    /** O bucho guarda a comida e alimenta; a maca cresce com as mortes. */
    @GameTest(template = VAZIO, batch = "devorador_itens")
    public static void itensDoDevorador(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        var p = aventureiro(level);
        var mao = net.minecraft.world.InteractionHand.MAIN_HAND;
        p.getInventory().clearContent();
        var bucho = new ItemStack(com.povosdomundo.devorador.Devoradores.BUCHO.get());
        p.getInventory().selected = 0;
        p.setItemInHand(mao, bucho);
        p.getInventory().setItem(1, new ItemStack(net.minecraft.world.item.Items.BREAD, 3));
        p.getInventory().setItem(10, new ItemStack(net.minecraft.world.item.Items.BREAD, 10));
        p.getInventory().setItem(11, new ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE, 2));
        bucho.use(level, p, mao);
        igual(h, com.povosdomundo.devorador.BuchoItem.cheio(bucho), 50, "dez paes");
        igual(h, p.getInventory().countItem(net.minecraft.world.item.Items.BREAD), 3, "a barra fica");
        igual(h, p.getInventory().countItem(net.minecraft.world.item.Items.GOLDEN_APPLE), 2, "maca dourada fica");
        p.getFoodData().setFoodLevel(10);
        int agora = p.tickCount;
        p.tickCount = 40;
        bucho.inventoryTick(level, p, 0, true);
        p.tickCount = agora;
        igual(h, p.getFoodData().getFoodLevel(), 16, "alimentou");
        igual(h, com.povosdomundo.devorador.BuchoItem.cheio(bucho), 44, "gastou");

        var maca = new ItemStack(com.povosdomundo.devorador.Devoradores.MACA.get());
        p.setItemInHand(mao, maca);
        BlockPos b = pista(h);
        var porco = porco(level, b.offset(2, 0, 2));
        porco.setHealth(1.0F);
        porco.hurt(level.damageSources().playerAttack(p), 50.0F);
        igual(h, com.povosdomundo.devorador.MacaDentesItem.mortes(maca), 1, "contou a morte");
        var casa = net.minecraft.world.entity.EquipmentSlot.MAINHAND;
        double normal = maca.getAttributeModifiers(casa).get(Attributes.ATTACK_DAMAGE).stream().mapToDouble(m -> m.getAmount()).sum();
        maca.getOrCreateTag().putInt("Mortes", 65);
        igual(h, maca.getAttributeModifiers(casa).get(Attributes.ATTACK_DAMAGE).stream().mapToDouble(m -> m.getAmount()).sum() - normal, 2.0D, "mais dois de dano");
        maca.getOrCreateTag().putInt("Mortes", 9000);
        igual(h, com.povosdomundo.devorador.MacaDentesItem.bonus(maca), 4, "tem limite");
        p.getInventory().clearContent();
        h.succeed();
    }

    /** Contrato: sai do quadro, conta a charada, deixa rastro, a fera surge com nome, so a fraqueza entra bem, e o quadro paga. */
    @GameTest(template = VAZIO, batch = "contratos", timeoutTicks = 300)
    public static void contratoDeFera(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 24);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        long semente = level.getSeed();
        var vistos = new java.util.HashSet<String>();
        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            var a = Missao.contratoDe(r, 8L, semente);
            igual(h, a.valida() && a.contrato() != null && !a.icone().isEmpty(), true, "cartaz de " + r);
            igual(h, a.equals(Missao.contratoDe(r, 11L, semente)) && a.dia() == 8L, true, "o mesmo por quatro dias");
            for (long d = 0; d < 80; d += 4) vistos.add(Missao.contratoDe(r, d, semente).alvo());
        }
        igual(h, vistos.size(), com.povosdomundo.contrato.Contrato.values().length, "todas as feras aparecem");

        // charada do rebanho: trocar de bicho zera a conta
        var troll = com.povosdomundo.contrato.Contrato.RASGA_MONTE;
        for (var velha : new java.util.ArrayList<>(Missao.aceitas(p))) if (velha.contrato() != null) QuadroBlock.entregar(p, velha);
        var m = new Missao(Race.ELFO, 1000L, Missao.VAGA_CONTRATO, true, "contrato:" + troll.id, 1, 30, 24, 0);
        igual(h, QuadroBlock.pegar(p, m), true, "pegou o cartaz");
        igual(h, com.povosdomundo.contrato.CartazItem.contrato(p.getInventory().getItem(0)) == troll, true, "cartaz na mochila");
        var g = com.povosdomundo.contrato.Contrato.Gatilho.REBANHO;
        for (int i = 0; i < 5; i++) com.povosdomundo.contrato.Contratos.contar(p, g, "vaca", b);
        com.povosdomundo.contrato.Contratos.contar(p, g, "porco", b);
        igual(h, com.povosdomundo.contrato.Contratos.conta(p, troll), 1, "recomecou no porco");
        for (int i = 0; i < 11; i++) com.povosdomundo.contrato.Contratos.contar(p, g, "porco", b);
        igual(h, com.povosdomundo.contrato.Contratos.passo(p, troll), 1, "comecou o rastro");
        com.povosdomundo.contrato.Contratos.situacao(p, troll);
        com.povosdomundo.contrato.Contratos.seguir(p, troll);
        com.povosdomundo.contrato.Contratos.esquecer(p, troll);

        var fera = com.povosdomundo.contrato.Contratos.surgir(p, troll, b.offset(6, 0, 6));
        igual(h, fera != null && com.povosdomundo.alfa.Alfas.tamanho(fera) > 1.8F, true, "surgiu grande");
        fera.setNoAi(true);
        igual(h, fera.getName().getString().equals(troll.nome().getString()), true, "com o nome dela: " + fera.getName().getString());
        float[] tirou = new float[2];
        for (int i = 0; i < 2; i++) {
            fera.setHealth(fera.getMaxHealth());
            fera.invulnerableTime = 0;
            fera.hurt(i == 0 ? level.damageSources().playerAttack(p) : level.damageSources().onFire(), 20.0F);
            tirou[i] = fera.getMaxHealth() - fera.getHealth();
        }
        igual(h, tirou[1] > tirou[0] * 2.0F, true, "fogo entra melhor: " + tirou[0] + " e " + tirou[1]);
        fera.invulnerableTime = 0;
        fera.hurt(level.damageSources().playerAttack(p), 1.0F);
        fera.setHealth(1.0F);
        fera.invulnerableTime = 0;
        fera.hurt(level.damageSources().playerAttack(p), 100.0F);
        igual(h, contar(level, new AABB(b).inflate(24.0D), com.povosdomundo.cartas.Cartas.item(com.povosdomundo.cartas.TipoCarta.TROLL, com.povosdomundo.cartas.NivelCarta.RARA)) >= 1, true, "carta rara garantida");
        int antes = p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get());
        igual(h, QuadroBlock.entregar(p, m), true, "o quadro pagou");
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()) - antes, 24, "dobroes");
        igual(h, p.getInventory().countItem(com.povosdomundo.contrato.Contratos.CARTAZ.get()), 0, "o cartaz foi recolhido");

        // as outras cinco tambem nascem, e cada fraqueza e so dela
        for (var c : com.povosdomundo.contrato.Contrato.values()) {
            var outra = com.povosdomundo.contrato.Contratos.surgir(p, c, b.offset(-6, 0, -6));
            igual(h, outra != null, true, "surgiu " + c.id);
            igual(h, EntityType.getKey(outra.getType()).getPath(), c.id, "corpo proprio de " + c.id);
            igual(h, level.getServer().getLootData().getLootTable(outra.getType().getDefaultLootTable()) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, true, "despojos de " + c.id);
            var item = switch (c) {
                case VIUVA -> net.minecraft.world.item.Items.IRON_PICKAXE;
                case RAIZ_NEGRA -> net.minecraft.world.item.Items.STONE_AXE;
                case CONDE -> net.minecraft.world.item.Items.GOLDEN_SWORD;
                default -> net.minecraft.world.item.Items.STICK;
            };
            p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(item));
            boolean pela = c != troll && c != com.povosdomundo.contrato.Contrato.QUEBRA_CERCA;
            igual(h, c.fraco(outra, level.damageSources().playerAttack(p)), pela, "fraqueza de " + c.id);
            outra.discard();
        }
        p.getInventory().clearContent();
        for (var i : level.getEntitiesOfClass(ItemEntity.class, new AABB(b).inflate(24.0D))) i.discard();
        h.succeed();
    }

    /** Rival: quem mata o jogador ganha nome, volta mais forte, foge, volta marcado e, no fim, paga e e esquecido. */
    @GameTest(template = VAZIO, batch = "rival", timeoutTicks = 200)
    public static void rivalComMemoria(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var p = aventureiro(level);
        BlockPos b = h.absolutePos(new BlockPos(4, 1, 4));
        piso(level, b, 22);
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY() + 1.0D, b.getZ() + 0.5D, 0.0F, 0.0F);
        p.setHealth(p.getMaxHealth());

        RaceWarrior w = ModEntities.WARRIORS.get(WarriorType.ORC_GUERREIRO).get().create(level);
        w.moveTo(b.getX() + 3.5D, b.getY() + 1.0D, b.getZ() + 0.5D, 0.0F, 0.0F);
        level.addFreshEntity(w);
        double base = w.getMaxHealth();
        var r = com.povosdomundo.rival.Rivais.memoria(p);
        com.povosdomundo.rival.Rivais.matou(p, w);
        igual(h, com.povosdomundo.rival.Rivais.tem(p) && r.getInt("Patente") == 1 && w.hasCustomName(), true, "nasceu o rival");
        com.povosdomundo.rival.Rivais.matou(p, w);
        igual(h, r.getInt("Patente") + "," + r.getInt("Mortes"), "2,2", "subiu de patente");
        RaceWarrior outro = ModEntities.WARRIORS.get(WarriorType.ELFO_MAGO).get().create(level);
        com.povosdomundo.rival.Rivais.matou(p, outro);
        igual(h, r.getInt("Mortes") + r.getString("Guerreiro"), "2ORC_GUERREIRO", "so um por vez");
        w.discard();

        RaceWarrior v = com.povosdomundo.rival.Rivais.emboscar(p);
        igual(h, v != null, true, "voltou");
        v.setNoAi(true);
        igual(h, v.getMaxHealth() > base * 2.0D && com.povosdomundo.alfa.Alfas.tamanho(v) > 1.1F && !v.getMainHandItem().isEmpty(), true, "maior e mais forte: " + v.getMaxHealth());
        igual(h, level.getEntitiesOfClass(RaceWarrior.class, new AABB(b).inflate(30.0D), com.povosdomundo.rival.Rivais::rival).size(), 2, "ele e um da escolta");
        igual(h, v.canAttack(p), true, "ataca");
        com.povosdomundo.rival.Rivais.comecarFuga(v, p);
        igual(h, com.povosdomundo.rival.Rivais.fugindo(v) && !v.canAttack(p), true, "correndo nao ataca");
        v.hurt(level.damageSources().onFire(), 1.0F);
        com.povosdomundo.rival.Rivais.escapou(v, p);
        v.discard();
        igual(h, r.getInt("Cicatrizes") + r.getString("Apelido") + r.getInt("Fugas"), "1fogo1", "saiu queimado");

        RaceWarrior f = com.povosdomundo.rival.Rivais.emboscar(p);
        f.setNoAi(true);
        igual(h, f.marcas(), 1, "a marca aparece");
        float[] tirou = new float[2];
        for (int i = 0; i < 2; i++) {
            f.setHealth(f.getMaxHealth());
            f.invulnerableTime = 0;
            f.hurt(i == 0 ? level.damageSources().magic() : level.damageSources().onFire(), 10.0F);
            tirou[i] = f.getMaxHealth() - f.getHealth();
        }
        igual(h, tirou[1] < tirou[0] * 0.6F && tirou[1] > 0.0F, true, "fogo vale metade: " + tirou[0] + " e " + tirou[1]);
        AABB campo = new AABB(b).inflate(30.0D);
        f.invulnerableTime = 0;
        f.hurt(level.damageSources().playerAttack(p), 1.0F);
        f.setHealth(1.0F);
        f.invulnerableTime = 0;
        f.hurt(level.damageSources().playerAttack(p), 200.0F);
        igual(h, f.isAlive(), false, "caiu");
        igual(h, contar(level, campo, com.povosdomundo.cartas.Cartas.item(com.povosdomundo.cartas.TipoCarta.ORC_GUERREIRO, com.povosdomundo.cartas.NivelCarta.RARA)) >= 1, true, "carta rara");
        ItemStack insignia = level.getEntitiesOfClass(ItemEntity.class, campo, i -> i.getItem().is(com.povosdomundo.rival.Rivais.INSIGNIA.get())).get(0).getItem().copy();

        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, insignia);
        com.povosdomundo.rival.InsigniaItem.vender(p, net.minecraft.world.InteractionHand.MAIN_HAND, Race.ORC);
        igual(h, p.getMainHandItem().isEmpty(), false, "o povo dele nao compra");
        com.povosdomundo.rival.InsigniaItem.vender(p, net.minecraft.world.InteractionHand.MAIN_HAND, Race.ELFO);
        igual(h, p.getMainHandItem().isEmpty(), false, "nem o povo amigo");
        com.povosdomundo.rival.InsigniaItem.vender(p, net.minecraft.world.InteractionHand.MAIN_HAND, Race.ANAO);
        igual(h, p.getInventory().countItem(com.povosdomundo.moeda.Moedas.DOBRAO.get()), 20, "vendeu para outro");
        p.getInventory().clearContent();
        for (var i : level.getEntitiesOfClass(ItemEntity.class, campo)) i.discard();
        for (var i : level.getEntitiesOfClass(RaceWarrior.class, campo)) i.discard();
        h.succeedWhen(() -> igual(h, com.povosdomundo.rival.Rivais.tem(p), false, "a historia terminou"));
    }

    /** Cozinha: toda comida tem de onde vir, os bichos deixam a carne, o prato da o bonus e devolve a tigela, e a mesa serve oito. */
    @GameTest(template = VAZIO, batch = "cozinha", timeoutTicks = 200)
    public static void cozinhaDosPovos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 10);
        var feitos = level.getRecipeManager().getRecipes().stream().map(x -> x.getResultItem(level.registryAccess()).getItem()).collect(java.util.stream.Collectors.toSet());
        var crus = java.util.Set.of(com.povosdomundo.cozinha.Cozinha.AUROQUE.get(), com.povosdomundo.cozinha.Cozinha.JAVALI.get(), com.povosdomundo.cozinha.Cozinha.CROCODILO.get(), com.povosdomundo.cozinha.Cozinha.ARANHA.get(), com.povosdomundo.cozinha.Cozinha.TROLL.get(), com.povosdomundo.cozinha.Cozinha.CARANGUEJO.get());
        for (var i : com.povosdomundo.cozinha.Cozinha.ITENS.getEntries()) if (!crus.contains(i.get())) igual(h, feitos.contains(i.get()), true, "receita de " + i.getId());

        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        AABB perto = new AABB(b).inflate(10.0D);
        for (int fogo = 0; fogo < 2; fogo++) {
            var j = ModEntities.JAVALI.get().create(level);
            j.moveTo(b.getX() + 2.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
            level.addFreshEntity(j);
            if (fogo == 1) j.setSecondsOnFire(10);
            j.hurt(level.damageSources().playerAttack(p), 10000.0F);
        }
        igual(h, contar(level, perto, com.povosdomundo.cozinha.Cozinha.JAVALI.get()) >= 1 && contar(level, perto, com.povosdomundo.cozinha.Cozinha.JAVALI_ASSADA.get()) >= 1, true, "pernil cru e assado");
        for (var i : level.getEntitiesOfClass(ItemEntity.class, perto)) i.discard();

        p.removeAllEffects();
        p.getFoodData().setFoodLevel(4);
        ItemStack resto = new ItemStack(com.povosdomundo.cozinha.Cozinha.ENSOPADO.get()).finishUsingItem(level, p);
        igual(h, p.getFoodData().getFoodLevel(), 16, "matou a fome");
        igual(h, p.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST) && resto.is(net.minecraft.world.item.Items.BOWL), true, "bonus e tigela de volta");

        level.setBlock(b.above(0).east(2), com.povosdomundo.cozinha.Cozinha.BANQUETE.get().defaultBlockState(), 3);
        BlockPos mesa = b.east(2);
        var toque = new net.minecraft.world.phys.BlockHitResult(mesa.getCenter(), net.minecraft.core.Direction.UP, mesa, false);
        for (int i = 0; i < 8; i++) {
            igual(h, level.getBlockState(mesa).getValue(com.povosdomundo.cozinha.BanqueteBlock.PORCOES), 8 - i, "porcoes");
            p.getFoodData().setFoodLevel(6);
            level.getBlockState(mesa).use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND, toque);
        }
        igual(h, level.getBlockState(mesa).isAir() && p.getFoodData().getFoodLevel() == 16 && p.hasEffect(net.minecraft.world.effect.MobEffects.ABSORPTION), true, "acabou a mesa");
        level.setBlock(mesa, com.povosdomundo.cozinha.Cozinha.BANQUETE.get().defaultBlockState(), 3);
        p.getFoodData().setFoodLevel(20);
        level.getBlockState(mesa).use(level, p, net.minecraft.world.InteractionHand.MAIN_HAND, toque);
        igual(h, level.getBlockState(mesa).getValue(com.povosdomundo.cozinha.BanqueteBlock.PORCOES), 8, "satisfeito nao gasta");
        level.destroyBlock(mesa, true);
        igual(h, contar(level, perto, com.povosdomundo.cozinha.Cozinha.BANQUETE_ITEM.get()), 1, "mesa inteira volta para a mochila");
        for (var i : level.getEntitiesOfClass(ItemEntity.class, perto)) i.discard();
        p.removeAllEffects();
        h.succeed();
    }

    /** Bichos de habitat: todos nascem e deixam algo, cada um com o seu jeito, e as pragas so saem no escuro. */
    @GameTest(template = VAZIO, batch = "bichos", timeoutTicks = 300)
    public static void bichosDeHabitat(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 10);
        var p = aventureiro(level);
        p.getInventory().clearContent();
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);
        AABB perto = new AABB(b).inflate(12.0D);
        var pesos = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) {
            var m = (net.minecraft.world.entity.Mob) e.tipo.get().create(level);
            igual(h, (double) m.getMaxHealth(), e.vida, "vida de " + e.id);
            igual(h, m instanceof net.minecraft.world.entity.monster.Monster, e.praga(), "lado de " + e.id);
            igual(h, pesos.stream().anyMatch(x -> x.getMobSettings().getMobs(e.tipo.get().getCategory()).unwrap().stream().anyMatch(s -> s.type == e.tipo.get())), true, "tem onde nascer: " + e.id);
            igual(h, level.getServer().getLootData().getLootTable(m.getType().getDefaultLootTable()) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, true, "despojos de " + e.id);
        }

        var tatu = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.TATU.tipo.get(), b, 4, 0);
        tatu.hurt(level.damageSources().playerAttack(p), 1.0F);
        igual(h, tatu.bola(), true, "o tatu fecha");
        tatu.invulnerableTime = 0;
        tatu.hurt(level.damageSources().playerAttack(p), 4.0F);
        igual(h, tatu.getHealth(), 8.0F, "fechado, passa um quarto");

        var c = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.CARANGUEJO.tipo.get(), b, -4, 0);
        var esquilo = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.ESQUILO.tipo.get(), b, -4, 3);
        var par = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.ESQUILO.tipo.get(), b, -4, 5);
        for (var x : java.util.List.of(c, esquilo, par)) x.setInLove(null);
        igual(h, esquilo.canMate(c), false, "especies nao se misturam");
        igual(h, esquilo.canMate(par), true, "mesma especie cruza");
        igual(h, esquilo.getBreedOffspring(level, par).getType() == esquilo.getType(), true, "filhote da mesma especie");
        c.hurt(level.damageSources().onFire(), 10000.0F);
        igual(h, contar(level, perto, com.povosdomundo.cozinha.Cozinha.CARANGUEJO.get()) + contar(level, perto, com.povosdomundo.cozinha.Cozinha.CARANGUEJO_ASSADA.get()) >= 1, true, "pata do caranguejo");
        esquilo.discard();
        par.discard();

        var escorpiao = solta(level, com.povosdomundo.bicho.Bichos.Especie.ESCORPIAO.tipo.get(), b, 0, 5);
        var alvo = solta(level, EntityType.PIG, b, 0, 6);
        escorpiao.doHurtTarget(alvo);
        igual(h, alvo.hasEffect(net.minecraft.world.effect.MobEffects.POISON) && alvo.isAlive(), true, "a ferroada envenena");
        escorpiao.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 100));
        igual(h, escorpiao.hasEffect(net.minecraft.world.effect.MobEffects.POISON), false, "e nao envenena ele mesmo");
        escorpiao.discard();
        alvo.discard();
        h.runAfterDelay(130, () -> {
            igual(h, tatu.isAlive() && !tatu.bola(), true, "o tatu abre depois");
            tatu.discard();
            for (var i : level.getEntitiesOfClass(ItemEntity.class, perto)) i.discard();
            h.succeed();
        });
    }

    /** Enfeites: limite proprio, cada um na sua hora, voam e pousam, e pesam menos que uma galinha. */
    @GameTest(template = VAZIO, batch = "enfeites", timeoutTicks = 900)
    public static void bichosDeEnfeite(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        chunks(level, b.getX(), b.getZ(), 3, true);      // a ave voa longe, e num chunk parado ela ficaria presa no ar
        piso(level, b, 26);      // a pista fica 40 blocos no alto: fora dela a ave desceria ate o chao de verdade
        level.setDayTime(6000L);
        level.setWeatherParameters(6000, 0, false, false);
        level.setBlock(b.below(), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        var limite = com.povosdomundo.bicho.Bichos.ENFEITE;
        igual(h, limite.getMaxInstancesPerChunk() <= 12 && !limite.isPersistent(), true, "limite proprio, e somem de longe");
        igual(h, net.minecraft.world.entity.MobCategory.CODEC.encodeStart(com.mojang.serialization.JsonOps.INSTANCE, limite).result().isPresent(), true, "o jogo sabe gravar o grupo");
        for (var e : com.povosdomundo.bicho.Bichos.Especie.values()) {
            if (!e.enfeite) continue;
            igual(h, e.tipo.get().getCategory() == limite, true, "grupo de " + e.id);
            igual(h, com.povosdomundo.moeda.Moedas.quanto((net.minecraft.world.entity.LivingEntity) e.tipo.get().create(level), net.minecraft.util.RandomSource.create(1L)), 0, "sem dobrao: " + e.id);
            igual(h, PovosDoMundo.class.getResource("/assets/povosdomundo/textures/entity/" + e.id + "_" + (e.variantes - 1) + ".png") != null, true, "todas as cores de " + e.id);
        }
        for (String n : new String[]{"borboleta", "vaga_lume", "libelula", "bando"}) igual(h, PovosDoMundo.class.getResource("/assets/povosdomundo/particles/" + n + ".json") != null, true, "efeito " + n);
        var biomas = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.BIOME);
        for (var t : java.util.List.of(com.povosdomundo.bicho.Bichos.COM_BORBOLETAS, com.povosdomundo.bicho.Bichos.COM_VAGA_LUMES, com.povosdomundo.bicho.Bichos.COM_LIBELULAS)) igual(h, biomas.getTag(t).map(x -> x.size() > 0).orElse(false), true, "biomas de " + t);

        // o peso: o mesmo tanto de tempo no jogo, lado a lado com galinhas
        var aves = new java.util.ArrayList<Mob>();
        var galinhas = new java.util.ArrayList<Mob>();
        for (int i = 0; i < 24; i++) {
            galinhas.add(solta(level, EntityType.CHICKEN, b, i % 6 - 3, i / 6 + 6));
            var tipos = java.util.Arrays.stream(com.povosdomundo.bicho.Bichos.Especie.values()).filter(e -> e.enfeite).toList();
            aves.add((Mob) solta(level, tipos.get(i % 4).tipo.get(), b, i % 6 - 3, i / 6 - 8));
        }
        double[] gasto = new double[2];
        for (int rodada = 0; rodada < 14; rodada++) for (int k = 0; k < 2; k++) {
            var grupo = k == 0 ? galinhas : aves;
            long antes = System.nanoTime();
            for (int v = 0; v < 60; v++) for (Mob m : grupo) if (m.isAlive()) m.tick();
            if (rodada >= 4) gasto[k] += (System.nanoTime() - antes) / 1000.0D / (10 * 60 * 24);
        }
        com.mojang.logging.LogUtils.getLogger().info("PESO|servidor|galinha {} us por tick|enfeite {} us por tick", String.format("%.2f", gasto[0]), String.format("%.2f", gasto[1]));
        igual(h, gasto[1] < gasto[0] * 1.5D, true, "enfeite nao pesa: " + gasto[1] + " contra " + gasto[0]);
        for (Mob m : galinhas) m.discard();
        for (Mob m : aves) m.discard();

        var passaro = (com.povosdomundo.bicho.Enfeite) solta(level, com.povosdomundo.bicho.Bichos.Especie.PASSARINHO.tipo.get(), b, 6, 6);
        var vizinho = (com.povosdomundo.bicho.Enfeite) solta(level, com.povosdomundo.bicho.Bichos.Especie.PASSARINHO.tipo.get(), b, 8, 6);
        passaro.hurt(level.damageSources().generic(), 0.5F);
        igual(h, passaro.voando() && vizinho.voando(), true, "o bando levanta junto");
        var bando = new java.util.ArrayList<>(java.util.List.of(passaro, vizinho));
        for (int i = 0; i < 3; i++) {
            var outro = (com.povosdomundo.bicho.Enfeite) solta(level, com.povosdomundo.bicho.Bichos.Especie.PASSARINHO.tipo.get(), b, i * 4 - 6, -6);
            outro.decolar();
            bando.add(outro);
        }
        boolean[] feito = {false}, pousou = new boolean[bando.size()];
        double[] alto = new double[bando.size()];
        h.onEachTick(() -> {
            for (int i = 0; i < alto.length; i++) {
                alto[i] = Math.max(alto[i], bando.get(i).getY() - b.getY());
                if (!bando.get(i).voando()) pousou[i] = true;
            }
        });
        h.runAfterDelay(5, () -> {
            var P = com.povosdomundo.bicho.Bichos.Especie.PASSARINHO;
            var K = com.povosdomundo.bicho.Bichos.Especie.CORUJA;
            BlockPos livre = b.offset(0, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ()) - b.getY(), 0);
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(P, level, livre), true, "passarinho de dia");
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(K, level, livre), false, "coruja de dia, nao");
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(com.povosdomundo.bicho.Bichos.Especie.COGUMELO, level, b), true, "cogumelo na terra");
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(com.povosdomundo.bicho.Bichos.Especie.COGUMELO, level, b.offset(3, 0, 3)), false, "cogumelo na pedra, nao");
            var cheio = new java.util.ArrayList<Mob>();
            for (int i = 0; i < 8; i++) cheio.add((Mob) solta(level, com.povosdomundo.bicho.Bichos.Especie.COGUMELO.tipo.get(), b, i - 4, 9));
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(P, level, livre), false, "lugar cheio nao recebe mais");
            for (Mob m : cheio) m.discard();
            level.setDayTime(18000L);
        });
        h.runAfterDelay(10, () -> {
            BlockPos livre = b.offset(0, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ()) - b.getY(), 0);
            igual(h, com.povosdomundo.bicho.Bichos.enfeita(com.povosdomundo.bicho.Bichos.Especie.CORUJA, level, livre), true, "coruja de noite");
            level.setDayTime(6000L);
            feito[0] = true;
        });
        h.succeedWhen(() -> {
            for (int i = 0; i < alto.length; i++) igual(h, feito[0] && bando.get(i).isAlive() && alto[i] > 1.5D && pousou[i], true, "voou e pousou; ave " + i + " subiu " + alto[i] + ", pousou " + pousou[i] + ", esta em " + bando.get(i).position().subtract(Vec3.atLowerCornerOf(b)));
            for (var ave : bando) ave.discard();
            chunks(level, b.getX(), b.getZ(), 3, false);
        });
    }

    /** Terra firme: a jararaca envenena e so ve quem passa em pe, o ourico espeta, o caracol se fecha, o suricato foge de monstro e o calango, de gente. */
    @GameTest(template = VAZIO, batch = "terra_firme", timeoutTicks = 400)
    public static void bichosDeTerraFirme(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 14);
        level.setDayTime(6000L);
        var p = aventureiro(level);
        p.moveTo(b.getX() + 0.5D, b.getY(), b.getZ() + 0.5D, 0.0F, 0.0F);

        var ourico = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.OURICO.tipo.get(), b, 4, 0);
        var porco = solta(level, EntityType.PIG, b, 4, 1);
        float antes = porco.getHealth();
        ourico.hurt(level.damageSources().mobAttack(porco), 1.0F);
        igual(h, ourico.bola() && porco.getHealth() == antes - 2.0F, true, "o ourico fecha e espeta");
        porco.invulnerableTime = 0;
        ourico.invulnerableTime = 0;
        var flecha = new net.minecraft.world.entity.projectile.Arrow(level, porco);
        ourico.hurt(level.damageSources().arrow(flecha, porco), 1.0F);
        igual(h, porco.getHealth(), antes - 2.0F, "flecha nao espeta quem atirou");

        var caracol = (com.povosdomundo.bicho.Bichinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.CARACOL.tipo.get(), b, -4, 0);
        caracol.hurt(level.damageSources().mobAttack(porco), 1.0F);
        igual(h, caracol.bola(), true, "o caracol some no casco");

        var cobra = solta(level, com.povosdomundo.bicho.Bichos.Especie.JARARACA.tipo.get(), b, 0, 8);
        var alvo = solta(level, EntityType.PIG, b, 0, 9);
        cobra.doHurtTarget(alvo);
        igual(h, alvo.hasEffect(net.minecraft.world.effect.MobEffects.POISON), true, "a mordida envenena");
        cobra.discard();
        alvo.discard();
        porco.discard();

        var suricato = solta(level, com.povosdomundo.bicho.Bichos.Especie.SURICATO.tipo.get(), b, -8, -8);
        var zumbi = (Mob) solta(level, EntityType.HUSK, b, -8, -4);
        zumbi.setNoAi(true);
        zumbi.setSilent(true);
        double perto = suricato.distanceTo(zumbi);
        double[] longe = {0.0D};
        h.onEachTick(() -> longe[0] = Math.max(longe[0], suricato.distanceTo(zumbi)));
        h.succeedWhen(() -> {
            igual(h, longe[0] > perto + 2.0D, true, "o suricato corre do monstro; ficou a " + longe[0]);
            igual(h, !ourico.bola() && !caracol.bola(), true, "os que se fecham abrem depois");
            for (var m : java.util.List.of(ourico, caracol, suricato, zumbi)) m.discard();
        });
    }

    /** Mar: a agua-viva queima, o tubarao so quer quem esta ferido e larga quem bate nele, todos nadam e pesam menos que um bacalhau. */
    @GameTest(template = VAZIO, batch = "mar", timeoutTicks = 600)
    public static void bichosDoMar(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        piso(level, b, 9);
        for (BlockPos q : BlockPos.betweenClosed(b.offset(-7, 0, -7), b.offset(7, 5, 7))) {
            boolean parede = Math.abs(q.getX() - b.getX()) == 7 || Math.abs(q.getZ() - b.getZ()) == 7;
            level.setBlock(q, (parede ? net.minecraft.world.level.block.Blocks.GLASS : net.minecraft.world.level.block.Blocks.WATER).defaultBlockState(), 18);
        }
        var tipos = java.util.Arrays.stream(com.povosdomundo.bicho.Bichos.Especie.values()).filter(e -> e.mar()).toList();
        igual(h, tipos.size(), 4, "quatro so de agua");
        var nossos = new java.util.ArrayList<Mob>();
        var peixes = new java.util.ArrayList<Mob>();
        for (int i = 0; i < 20; i++) {
            peixes.add((Mob) solta(level, EntityType.COD, b.above(2), i % 5 - 2, i / 5 - 4));
            nossos.add((Mob) solta(level, tipos.get(i % 4).tipo.get(), b.above(2), i % 5 - 2, i / 5 + 1));
        }
        double[] gasto = new double[2];
        for (int rodada = 0; rodada < 14; rodada++) for (int k = 0; k < 2; k++) {
            var grupo = k == 0 ? peixes : nossos;
            long antes = System.nanoTime();
            for (int v = 0; v < 60; v++) for (Mob m : grupo) if (m.isAlive()) m.tick();
            if (rodada >= 4) gasto[k] += (System.nanoTime() - antes) / 1000.0D / (10 * 60 * 20);
        }
        com.mojang.logging.LogUtils.getLogger().info("PESO|mar|bacalhau {} us por tick|nosso {} us por tick", String.format("%.2f", gasto[0]), String.format("%.2f", gasto[1]));
        igual(h, nossos.stream().allMatch(m -> m.isAlive() && m.isInWater()), true, "ninguem saiu da agua");
        igual(h, gasto[1] < gasto[0] * 1.5D, true, "bicho do mar nao pesa: " + gasto[1] + " contra " + gasto[0]);
        for (Mob m : peixes) m.discard();
        for (Mob m : nossos) m.discard();

        var p = aventureiro(level);
        var tubarao = (com.povosdomundo.bicho.Marinho) solta(level, com.povosdomundo.bicho.Bichos.Especie.TUBARAO.tipo.get(), b.above(2), 0, 0);
        p.setHealth(p.getMaxHealth());
        igual(h, tubarao.quer(p), false, "vida cheia, o tubarao nao liga");
        p.setHealth(p.getMaxHealth() - 1.0F);
        igual(h, tubarao.quer(p), true, "ferido, interessa");
        p.setHealth(p.getMaxHealth());
        var queimado = solta(level, EntityType.PIG, b.above(2), 3, 3);
        float vida = queimado.getHealth();
        ((com.povosdomundo.bicho.Marinho) com.povosdomundo.bicho.Bichos.Especie.AGUA_VIVA.tipo.get().create(level)).queimar(queimado);
        igual(h, queimado.getHealth() == vida - 1.0F && queimado.hasEffect(net.minecraft.world.effect.MobEffects.POISON), true, "a agua-viva queima");
        queimado.discard();
        Vec3 aqui = tubarao.position();
        double[] longe = {0.0D};
        h.onEachTick(() -> longe[0] = Math.max(longe[0], tubarao.position().distanceTo(aqui)));
        h.succeedWhen(() -> {
            igual(h, tubarao.isAlive() && longe[0] > 2.5D, true, "o tubarao nada; andou " + longe[0]);
            tubarao.discard();
            for (BlockPos q : BlockPos.betweenClosed(b.offset(-7, 0, -7), b.offset(7, 5, 7))) level.setBlock(q, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 18);
        });
    }

    /** Nether e End: ninguem de la se queima, cada um no seu chao, o verme tem limite, os cogumelos tem a cor do lugar e nada pesa. */
    @GameTest(template = VAZIO, batch = "nether", timeoutTicks = 400)
    public static void bichosDoNetherEDoEnd(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        limpar(h);
        BlockPos b = pista(h);
        chunks(level, b.getX(), b.getZ(), 2, true);
        piso(level, b, 12);
        var B = com.povosdomundo.bicho.Bichos.Especie.BESOURO_BRASA;
        var V = com.povosdomundo.bicho.Bichos.Especie.VERME_OSSOS;
        var M = com.povosdomundo.bicho.Bichos.Especie.MARIPOSA;
        var C = com.povosdomundo.bicho.Bichos.Especie.COGUMELO;
        igual(h, B.tipo.get().fireImmune() && V.tipo.get().fireImmune() && !M.tipo.get().fireImmune(), true, "os do Nether nao queimam");

        var sorte = net.minecraft.util.RandomSource.create(7L);
        java.util.function.BooleanSupplier nasce = () -> java.util.stream.IntStream.range(0, 60).anyMatch(i -> com.povosdomundo.bicho.Bichos.podeNascer(V, level, b, sorte));
        level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        igual(h, com.povosdomundo.bicho.Bichos.podeNascer(B, level, b, sorte) && nasce.getAsBoolean(), true, "os dois nascem em chao firme");
        igual(h, com.povosdomundo.bicho.Bichos.podeNascer(B, level, b.above(3), sorte), false, "no ar, nao");
        var vermes = new java.util.ArrayList<Mob>();
        for (int i = 0; i < 3; i++) vermes.add((Mob) solta(level, V.tipo.get(), b, i * 2 - 2, 6));
        igual(h, nasce.getAsBoolean(), false, "tres vermes por perto bastam");
        for (Mob m : vermes) m.discard();

        level.setBlock(b.below(), net.minecraft.world.level.block.Blocks.WARPED_NYLIUM.defaultBlockState(), 2);
        igual(h, com.povosdomundo.bicho.Bichos.enfeita(C, level, b), true, "cogumelo no nilio");
        BlockPos livre = b.offset(0, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, b.getX(), b.getZ()) - b.getY(), 0);
        level.setDayTime(18000L);
        igual(h, com.povosdomundo.bicho.Bichos.enfeita(M, level, livre), true, "a mariposa nao olha a hora");
        level.setDayTime(6000L);
        igual(h, com.povosdomundo.bicho.Bichos.enfeita(M, level, livre.above()), false, "mas precisa de chao");
        var tabela = level.getServer().getLootData().getLootTable(C.tipo.get().getDefaultLootTable());
        for (int cor = 0; cor < 4; cor++) {
            var cogu = (com.povosdomundo.bicho.Enfeite) solta(level, C.tipo.get(), b, 0, 0);
            cogu.cor(cor);
            var visto = new java.util.HashSet<net.minecraft.world.item.Item>();
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, cogu)
                    .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, cogu.position()).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().generic())
                    .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.ENTITY);
            for (int i = 0; i < 60; i++) tabela.getRandomItems(params, (i + 1L) * 7_919_000_333L, x -> visto.add(x.getItem()));
            igual(h, visto.contains(net.minecraft.world.item.Items.CRIMSON_FUNGUS), cor == 2, "fungo carmesim, cor " + cor);
            igual(h, visto.contains(net.minecraft.world.item.Items.WARPED_FUNGUS), cor == 3, "fungo distorcido, cor " + cor);
            igual(h, visto.contains(net.minecraft.world.item.Items.RED_MUSHROOM), cor < 2, "cogumelo comum, cor " + cor);
            cogu.discard();
        }

        // o peso, contra bichos do jogo do mesmo tipo
        var nossos = new java.util.ArrayList<Mob>();
        var outros = new java.util.ArrayList<Mob>();
        for (int i = 0; i < 20; i++) {
            EntityType<? extends Mob> deles = i % 2 == 0 ? EntityType.PIG : EntityType.SPIDER, daqui = i % 2 == 0 ? B.tipo.get() : V.tipo.get();
            outros.add(solta(level, deles, b, i % 5 * 2 - 4, i / 5 - 8));
            nossos.add(solta(level, daqui, b, i % 5 * 2 - 4, i / 5 + 5));
        }
        double[] gasto = new double[2];
        for (int rodada = 0; rodada < 14; rodada++) for (int k = 0; k < 2; k++) {
            var grupo = k == 0 ? outros : nossos;
            long antes = System.nanoTime();
            for (int v = 0; v < 60; v++) for (Mob m : grupo) if (m.isAlive()) m.tick();
            if (rodada >= 4) gasto[k] += (System.nanoTime() - antes) / 1000.0D / (10 * 60 * 20);
        }
        com.mojang.logging.LogUtils.getLogger().info("PESO|nether|porco e aranha {} us por tick|nosso {} us por tick", String.format("%.2f", gasto[0]), String.format("%.2f", gasto[1]));
        igual(h, gasto[1] < gasto[0] * 1.5D, true, "bicho do Nether nao pesa: " + gasto[1] + " contra " + gasto[0]);
        for (Mob m : outros) m.discard();
        for (Mob m : nossos) m.discard();

        var verme = (Mob) solta(level, V.tipo.get(), b, 0, 4);
        var alvo = solta(level, EntityType.PIG, b, 0, 5);
        float vida = alvo.getHealth();
        verme.doHurtTarget(alvo);
        igual(h, alvo.getHealth(), vida - 3.0F, "a mordida do verme");
        verme.discard();
        alvo.discard();
        var besouro = (Mob) solta(level, B.tipo.get(), b, 0, -4);
        besouro.setSecondsOnFire(5);
        h.runAfterDelay(60, () -> {
            igual(h, besouro.getHealth(), besouro.getMaxHealth(), "o fogo nao machuca o besouro");
            besouro.discard();
            chunks(level, b.getX(), b.getZ(), 2, false);
            h.succeed();
        });
    }

    /** O Dobrao: quem deixa e quanto, o limite por dia, as lojas sem esmeralda e os moradores de mundos antigos. */
    @GameTest(template = VAZIO, batch = "vintem", timeoutTicks = 200)
    public static void moedaDosPovos(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var sorte = net.minecraft.util.RandomSource.create(5L);
        var dobrao = com.povosdomundo.moeda.Moedas.DOBRAO.get();
        java.util.function.BiFunction<EntityType<?>, Integer, int[]> soma = (tipo, vezes) -> {
            var m = (net.minecraft.world.entity.LivingEntity) tipo.create(level);
            int total = 0, menor = Integer.MAX_VALUE;
            for (int i = 0; i < vezes; i++) {
                int n = com.povosdomundo.moeda.Moedas.quanto(m, sorte);
                total += n;
                menor = Math.min(menor, n);
            }
            return new int[]{total, menor};
        };
        for (var manso : java.util.List.of(EntityType.COW, EntityType.PIG, EntityType.VILLAGER, ModEntities.GOBLIN.get(), com.povosdomundo.bicho.Bichos.Especie.TATU.tipo.get())) igual(h, soma.apply(manso, 200)[0], 0, "manso nao deixa: " + manso);
        int zumbi = soma.apply(EntityType.ZOMBIE, 4000)[0], goblin = soma.apply(ModEntities.WARRIORS.get(WarriorType.GOBLIN_BRUTO).get(), 4000)[0], troll = soma.apply(ModEntities.TROLL.get(), 4000)[0];
        igual(h, zumbi > 850 && zumbi < 1150, true, "zumbi, em 4000: " + zumbi);
        igual(h, goblin > 1900 && goblin < 3300 && troll >= goblin, true, "goblin e troll, em 4000: " + goblin + " " + troll);
        igual(h, soma.apply(ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_GOBLIN).get(), 50)[1] >= 10, true, "campeao sempre deixa");
        igual(h, soma.apply(ModEntities.PUDGE.get(), 50)[1] >= 20, true, "boss sempre deixa");
        igual(h, soma.apply(EntityType.WITHER, 50)[1] >= 6, true, "chefe do jogo sempre deixa");

        for (Race r : Race.values()) {
            var ofertas = new net.minecraft.world.item.trading.MerchantOffers();
            r.addTrades(ofertas);
            igual(h, com.povosdomundo.moeda.Moedas.antigas(ofertas), false, "sem esmeralda: " + r);
            for (var o : ofertas) {
                igual(h, o.getBaseCostA().is(dobrao) || o.getResult().is(dobrao), true, "toda troca usa dobrao");
                if (o.getResult().is(dobrao)) igual(h, o.getMaxUses(), 3, "compra poucas vezes por dia");
            }
        }
        var p = aventureiro(level);
        var velho = h.spawn(ModEntities.ORC.get(), 2, 2, 2);
        velho.getOffers().clear();
        velho.getOffers().add(new net.minecraft.world.item.trading.MerchantOffer(new ItemStack(Items.EMERALD, 2), new ItemStack(Items.LEATHER), 8, 1, 0.0F));
        igual(h, com.povosdomundo.moeda.Moedas.antigas(velho.getOffers()), true, "lista de antes da moeda");
        velho.mobInteract(p, net.minecraft.world.InteractionHand.MAIN_HAND);
        igual(h, !com.povosdomundo.moeda.Moedas.antigas(velho.getOffers()) && velho.getOffers().size() > 3, true, "refeita ao abrir");
        velho.setTradingPlayer(null);
        velho.discard();

        p.getInventory().clearContent();
        com.povosdomundo.moeda.Moedas.pagar(p, 150);
        igual(h, p.getInventory().countItem(dobrao), 150, "pagamento grande");
        p.getInventory().clearContent();
        var antiga = new net.minecraft.nbt.CompoundTag();
        antiga.putString("Povo", "ORC");
        antiga.putString("Alvo", "minecraft:bread");
        antiga.putInt("Esmeraldas", 9);
        igual(h, Missao.ler(antiga).moedas(), 9, "missao aceita antes da moeda");
        h.succeed();
    }

    /** Nenhuma loja dos povos compra algo que os aldeoes ou o mercador ambulante vendem por esmeralda, nem algo que outra loja venda mais barato. */
    @GameTest(template = VAZIO, batch = "dobrao", timeoutTicks = 200)
    public static void esmeraldaNaoViraDobrao(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var dobrao = com.povosdomundo.moeda.Moedas.DOBRAO.get();
        var aldeao = EntityType.VILLAGER.create(level);
        var sorte = net.minecraft.util.RandomSource.create(9L);
        var vendem = new java.util.TreeSet<String>();
        var listas = new java.util.ArrayList<net.minecraft.world.entity.npc.VillagerTrades.ItemListing[]>(net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.values());
        net.minecraft.world.entity.npc.VillagerTrades.TRADES.values().forEach(niveis -> listas.addAll(niveis.values()));
        for (var lista : listas) for (var troca : lista) {
            if (troca.getClass().getSimpleName().contains("Map") || troca.getClass().getName().endsWith("TreasureMapForEmeralds")) continue;
            for (int i = 0; i < 20; i++) {
                var o = troca.getOffer(aldeao, sorte);
                if (o != null && !o.getResult().is(Items.EMERALD)) vendem.add(String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(o.getResult().getItem())));
            }
        }
        igual(h, vendem.size() > 60 && vendem.contains("minecraft:apple"), true, "itens que os aldeoes vendem: " + vendem.size());
        java.util.Map<net.minecraft.world.item.Item, Double> compra = new java.util.HashMap<>(), venda = new java.util.HashMap<>();
        for (Race r : Race.values()) {
            var ofertas = new net.minecraft.world.item.trading.MerchantOffers();
            r.addTrades(ofertas);
            for (var o : ofertas) {
                if (o.getResult().is(dobrao)) compra.merge(o.getBaseCostA().getItem(), (double) o.getResult().getCount() / o.getBaseCostA().getCount(), Math::max);
                else venda.merge(o.getResult().getItem(), 0.7D * o.getBaseCostA().getCount() / o.getResult().getCount(), Math::min);
            }
        }
        for (var c : compra.entrySet()) {
            String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(c.getKey()));
            igual(h, vendem.contains(id), false, "esmeralda vira dobrao por " + id);
            igual(h, venda.getOrDefault(c.getKey(), 99.0D) >= c.getValue(), true, "compra barato e vende caro: " + id);
        }
        var missoes = new java.util.TreeSet<String>();
        for (Race r : Race.values()) if (!r.hostil()) for (long dia = 0; dia < 400; dia++) {
            for (Missao m : Missao.doDia(r, dia, 7L)) if (!m.caca() && vendem.contains(m.alvo())) missoes.add(r.getSerializedName() + ":" + m.alvo());
        }
        com.mojang.logging.LogUtils.getLogger().info("MISSOES COM ITEM DE ALDEAO: {}", missoes);
        h.succeed();
    }

    // ------------------------------------------------------------------ ajustes da progressao
    /** Quem montou o portal com netherita e obsidiana chorona continua com ele, em qualquer mistura. */
    @GameTest(template = VAZIO, batch = "portal_antigo")
    public static void portalAntigoContinua(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        BlockPos base = h.absolutePos(new BlockPos(2, 30, 2));
        var lado = net.minecraft.core.Direction.EAST;
        var netherita = net.minecraft.world.level.block.Blocks.NETHERITE_BLOCK.defaultBlockState();
        var chorona = net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN.defaultBlockState();
        for (int caso = 0; caso < 4; caso++) {
            moldura(level, base, lado);
            if ((caso & 1) != 0) level.setBlockAndUpdate(base.relative(lado, 1), netherita);
            if ((caso & 2) != 0) level.setBlockAndUpdate(base.relative(lado, 2), chorona);
            Moldura.acender(level, base.relative(lado, 2));
            BlockPos folha = base.relative(lado, 1).above();
            igual(h, level.getBlockState(folha).is(Portal.PORTAL.get()), true, "acende, caso " + caso);
            level.getBlockState(folha).updateNeighbourShapes(level, folha, 3);
            level.updateNeighborsAt(base.relative(lado, 1), net.minecraft.world.level.block.Blocks.STONE);
            igual(h, level.getBlockState(folha).is(Portal.PORTAL.get()), true, "continua aceso, caso " + caso);
            Moldura.DESENHO.keySet().forEach(l -> level.removeBlock(base.relative(lado, l.lado()).above(l.altura()), false));
        }
        moldura(level, base, lado);
        level.setBlockAndUpdate(base.relative(lado, 1), chorona);
        level.setBlockAndUpdate(base.relative(lado, 2), netherita);
        igual(h, Moldura.procurar(level, base.above()).certos(), 8, "trocados de lugar nao valem");
        Moldura.DESENHO.keySet().forEach(l -> level.removeBlock(base.relative(lado, l.lado()).above(l.altura()), false));
        h.succeed();
    }

    /** Toda receita que pede um Emblema devolve o Emblema, e so ele. */
    @GameTest(template = VAZIO)
    public static void emblemaVolta(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        int receitas = 0;
        for (var r : level.getRecipeManager().getAllRecipesFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING)) {
            if (!r.getId().getNamespace().equals(PovosDoMundo.MOD_ID) || !(r instanceof net.minecraft.world.item.crafting.ShapedRecipe forma)) continue;
            var grade = new net.minecraft.world.inventory.TransientCraftingContainer(new net.minecraft.world.inventory.AbstractContainerMenu(null, 0) {
                @Override public ItemStack quickMoveStack(Player p, int i) { return ItemStack.EMPTY; }
                @Override public boolean stillValid(Player p) { return true; }
            }, 3, 3);
            int postos = 0;
            for (int i = 0; i < forma.getIngredients().size(); i++) {
                var opcoes = forma.getIngredients().get(i).getItems();
                if (opcoes.length == 0) continue;
                ItemStack um = opcoes[0].copyWithCount(1);
                if (Moldura.ehEmblema(um)) postos++;
                grade.setItem(i % forma.getWidth() + 3 * (i / forma.getWidth()), um);
            }
            if (postos == 0) continue;
            receitas++;
            igual(h, forma.matches(grade, level), true, "receita montada: " + r.getId());
            int voltaram = 0;
            for (ItemStack resto : forma.getRemainingItems(grade)) if (Moldura.ehEmblema(resto)) voltaram += resto.getCount();
            igual(h, voltaram, postos, "Emblemas que voltam em " + r.getId());
        }
        igual(h, receitas, 11, "receitas com Emblema");
        for (String id : new String[]{"pedra_juramento", "pedra_pranto"}) igual(h, level.getRecipeManager().byKey(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, id)).isPresent(), true, "receita de " + id);
        h.succeed();
    }

    /** Nenhum guerreiro bate mais que o Campeao do seu povo, ja com a arma na mao. */
    @GameTest(template = VAZIO, batch = "ataques", timeoutTicks = 60)
    public static void campeaoBateMaisQueOsSeus(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        java.util.Map<Race, Double> campeoes = new java.util.EnumMap<>(Race.class);
        java.util.function.Function<net.minecraft.world.entity.Mob, Double> ataque = m -> {
            m.moveTo(h.absolutePos(new BlockPos(2, 40, 2)), 0.0F, 0.0F);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(m.blockPosition()), net.minecraft.world.entity.MobSpawnType.EVENT, null, null);
            m.setNoAi(true);
            m.tick();
            double v = m.getAttributeValue(Attributes.ATTACK_DAMAGE);
            m.discard();
            return v;
        };
        StringBuilder conta = new StringBuilder();
        for (ChampionType c : ChampionType.values()) {
            double v = ataque.apply(ModEntities.CHAMPIONS.get(c).get().create(level));
            campeoes.put(c.base.race, v);
            conta.append(c.id).append('=').append(v).append(' ');
        }
        com.mojang.logging.LogUtils.getLogger().info("ATAQUE DOS CAMPEOES: {}", conta);
        for (WarriorType w : WarriorType.values()) {
            double v = ataque.apply(ModEntities.WARRIORS.get(w).get().create(level));
            igual(h, v < campeoes.get(w.race), true, w.id + " bate " + v + ", o Campeao bate " + campeoes.get(w.race));
        }
        igual(h, campeoes.get(Race.GOBLIN), 14.0D, "as armas novas nao deixaram o Campeao Goblin mais forte");
        h.succeed();
    }

    /** Dois na luta: 60% a mais de vida, na mesma proporcao, sem repetir nem encolher, mesmo acima do limite do jogo. */
    @GameTest(template = VAZIO, batch = "grupo")
    public static void vidaPorJogador(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var c = ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_GOBLIN).get().create(level);
        c.setHealth(60.0F);
        com.povosdomundo.entity.Grupo.medir(c, 1);
        igual(h, c.getMaxHealth(), 120.0F, "sozinho, nada muda");
        com.povosdomundo.entity.Grupo.medir(c, 2);
        igual(h, perto(c.getMaxHealth(), 192.0D) && perto(c.getHealth(), 96.0D), true, "com dois: " + c.getHealth() + "/" + c.getMaxHealth());
        com.povosdomundo.entity.Grupo.medir(c, 2);
        com.povosdomundo.entity.Grupo.medir(c, 1);
        igual(h, perto(c.getMaxHealth(), 192.0D), true, "nao soma de novo nem encolhe na luta");
        var grupo = new com.povosdomundo.entity.Grupo();
        for (int i = 0; i < 700; i++) grupo.tick(c);
        igual(h, perto(c.getMaxHealth(), 120.0D) && perto(c.getHealth(), 60.0D), true, "acabou a luta: " + c.getHealth() + "/" + c.getMaxHealth());
        var campeao = ModEntities.CHAMPIONS.get(ChampionType.CAMPEAO_ORC).get().create(level);
        campeao.moveTo(h.absolutePos(new BlockPos(2, 40, 2)), 0.0F, 0.0F);
        Player um = h.makeMockPlayer(), dois = h.makeMockPlayer();
        dois.setUUID(java.util.UUID.randomUUID());
        um.setUUID(java.util.UUID.randomUUID());
        campeao.hurt(level.damageSources().playerAttack(um), 5.0F);
        igual(h, campeao.getMaxHealth(), 300.0F, "so um bateu");
        campeao.invulnerableTime = 0;
        campeao.hurt(level.damageSources().playerAttack(dois), 5.0F);
        igual(h, perto(campeao.getMaxHealth(), 480.0D), true, "o segundo bateu: " + campeao.getMaxHealth());
        var lich = (net.minecraft.world.entity.Mob) net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES.getValue(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, "lich")).create(level);
        com.povosdomundo.entity.Grupo.medir(lich, 2);
        double vale = lich.getMaxHealth() / com.povosdomundo.entity.Grupo.parte(lich);
        igual(h, Math.abs(vale - 1440.0D) < 1.0D, true, "Lich com dois vale " + vale);
        h.succeed();
    }

    // ------------------------------------------------------------------ cartas de mina
    /** Tres pecas com a Ratazana lendaria: todo minerio rende em dobro, menos o que alguem pos de volta. */
    @GameTest(template = VAZIO, batch = "mina", timeoutTicks = 100)
    public static void minerioEmDobro(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        Player p = h.makeMockPlayer();
        ItemStack picareta = new ItemStack(Items.DIAMOND_PICKAXE), suave = new ItemStack(Items.DIAMOND_PICKAXE);
        suave.enchant(net.minecraft.world.item.enchantment.Enchantments.SILK_TOUCH, 1);
        var pedra = net.minecraft.world.level.block.Blocks.DIAMOND_ORE.defaultBlockState();
        var detrito = net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS.defaultBlockState();
        BlockPos aqui = h.absolutePos(new BlockPos(1, 30, 1)), ali = aqui.east(2), la = aqui.above(4);
        java.util.function.Function<Object[], String> cai = o -> {
            var t = new java.util.TreeMap<String, Integer>();
            for (ItemStack s : net.minecraft.world.level.block.Block.getDrops((net.minecraft.world.level.block.state.BlockState) o[0], level, (BlockPos) o[1], null, (Player) o[2], (ItemStack) o[3])) t.merge(s.getItem().toString(), s.getCount(), Integer::sum);
            return t.toString();
        };
        igual(h, cai.apply(new Object[]{pedra, aqui, p, picareta}), "{diamond=1}", "sem carta");
        EquipmentSlot[] onde = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS};
        String[] peca = {"capacete_anao", "peitoral_anao", "calcas_anao"};
        for (int i = 0; i < 3; i++) p.setItemSlot(onde[i], lendaria(net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(PovosDoMundo.MOD_ID, peca[i])), TipoCarta.RATAZANA));
        igual(h, com.povosdomundo.mina.Veio.chance(p), 100.0D, "tres lendarias, no limite");
        igual(h, cai.apply(new Object[]{pedra, aqui, p, picareta}), "{diamond=2}", "com as cartas");
        igual(h, cai.apply(new Object[]{pedra, aqui, p, suave}), "{diamond_ore=1}", "toque suave nao dobra");
        igual(h, cai.apply(new Object[]{detrito, aqui, p, picareta}), "{ancient_debris=1, netherite_scrap=1}", "detrito rende sucata");
        igual(h, cai.apply(new Object[]{net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), aqui, p, picareta}), "{cobblestone=1}", "pedra comum nao dobra");
        var maquina = aventureiro(level);
        for (int i = 0; i < 3; i++) maquina.setItemSlot(onde[i], p.getItemBySlot(onde[i]).copy());
        igual(h, cai.apply(new Object[]{pedra, aqui, maquina, picareta}), "{diamond=1}", "maquina nao dobra");
        for (EquipmentSlot e : onde) maquina.setItemSlot(e, ItemStack.EMPTY);
        // posto de volta por alguem
        level.setBlockAndUpdate(ali.below(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        ItemStack bloco = new ItemStack(Items.ANCIENT_DEBRIS);
        p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, bloco);
        bloco.useOn(new net.minecraft.world.item.context.UseOnContext(p, net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.phys.BlockHitResult(ali.below().getCenter(), net.minecraft.core.Direction.UP, ali.below(), false)));
        igual(h, level.getBlockState(ali).is(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS), true, "posto de volta");
        igual(h, cai.apply(new Object[]{detrito, ali, p, picareta}), "{ancient_debris=1}", "recolocado nao rende");
        // e empurrado por pistao
        level.setBlockAndUpdate(la.east(), pedra);
        level.setBlockAndUpdate(la, net.minecraft.world.level.block.Blocks.PISTON.defaultBlockState().setValue(net.minecraft.world.level.block.piston.PistonBaseBlock.FACING, net.minecraft.core.Direction.EAST));
        level.setBlockAndUpdate(la.west(), net.minecraft.world.level.block.Blocks.REDSTONE_BLOCK.defaultBlockState());
        h.runAfterDelay(20, () -> {
            igual(h, level.getBlockState(la.east(2)).is(net.minecraft.world.level.block.Blocks.DIAMOND_ORE), true, "o pistao empurrou");
            igual(h, cai.apply(new Object[]{pedra, la.east(2), p, picareta}), "{diamond=1}", "empurrado nao rende");
            for (BlockPos b : new BlockPos[]{la.west(), la, la.east(), la.east(2), ali, ali.below()}) level.setBlock(b, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            h.succeed();
        });
    }

    /** O faro soma no eco ate o limite, e quem vende as cartas de mina sao kobolds e anoes, mesmo os moradores antigos. */
    @GameTest(template = VAZIO)
    public static void cartasDeMina(GameTestHelper h) {
        Player p = h.makeMockPlayer();
        igual(h, com.povosdomundo.ferramentas.PicaretaEcoItem.raio(p), 10, "eco sem carta");
        p.setItemSlot(EquipmentSlot.CHEST, lendaria(ModItems.PEITORAL_ANAO.get(), TipoCarta.ESCORPIAO));
        igual(h, com.povosdomundo.ferramentas.PicaretaEcoItem.raio(p), 16, "eco com uma lendaria");
        for (Race r : Race.values()) {
            var ofertas = new net.minecraft.world.item.trading.MerchantOffers();
            igual(h, r.faltaCarta(ofertas), r == Race.KOBOLD || r == Race.ANAO, "lista antiga, " + r);
            r.addTrades(ofertas);
            igual(h, r.faltaCarta(ofertas), false, "lista nova, " + r);
            long cartas = ofertas.stream().filter(o -> o.getResult().getItem() instanceof CartaItem).count();
            igual(h, cartas, r == Race.KOBOLD || r == Race.ANAO ? 1L : 0L, "cartas a venda, " + r);
        }
        for (TipoCarta t : TipoCarta.values()) igual(h, t.cenario().isEmpty(), false, "cenario de " + t);
        h.succeed();
    }

    // ------------------------------------------------------------------ baus e blocos de valor (v0.53.0)
    /** Nenhuma construcao do mundo da bloco de valor de graca, e todo bau dos povos usa uma tabela do mod que existe. A arena fica de fora: nela ninguem quebra nada. */
    @GameTest(template = VAZIO, batch = "baus", timeoutTicks = 200)
    public static void construcoesSemBlocoDeValor(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var proibidos = java.util.regex.Pattern.compile(".*(gold_block|raw_gold|gold_ore|gilded|diamond|emerald|netherite|ancient_debris|lapis_block|:iron_block|crying_obsidian|enchanting_table|beacon).*");
        int[] baus = {0};
        level.getStructureManager().listTemplates().filter(id -> id.getNamespace().equals(PovosDoMundo.MOD_ID) && !id.getPath().equals("arena")).forEach(id -> {
            var tag = level.getStructureManager().getOrCreate(id).save(new net.minecraft.nbt.CompoundTag());
            for (var b : tag.getList("palette", 10)) {
                String nome = ((net.minecraft.nbt.CompoundTag) b).getString("Name");
                igual(h, proibidos.matcher(nome).matches(), false, nome + " em " + id);
            }
            for (var b : tag.getList("blocks", 10)) {
                String tabela = ((net.minecraft.nbt.CompoundTag) b).getCompound("nbt").getString("LootTable");
                if (tabela.isEmpty() || id.getPath().startsWith("covil/")) continue;
                baus[0]++;
                igual(h, tabela.startsWith(PovosDoMundo.MOD_ID + ":chests/"), true, tabela + " em " + id);
                igual(h, level.getServer().getLootData().getLootTable(new net.minecraft.resources.ResourceLocation(tabela)) != net.minecraft.world.level.storage.loot.LootTable.EMPTY, true, "existe " + tabela);
            }
        });
        igual(h, baus[0] > 80, true, "baus conferidos: " + baus[0]);
        h.succeed();
    }

    /** Cada bau tem o material do povo dele, em quantidade pequena, e so coisa que existe. */
    @GameTest(template = VAZIO, batch = "baus")
    public static void bausComInsumosDoPovo(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var dados = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, h.absolutePos(BlockPos.ZERO).getCenter())
                .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
        var tabelas = level.getServer().getLootData().getKeys(net.minecraft.world.level.storage.loot.LootDataType.TABLE).stream()
                .filter(t -> t.getNamespace().equals(PovosDoMundo.MOD_ID) && t.getPath().startsWith("chests/") && !t.getPath().endsWith("/cova")).toList();
        igual(h, tabelas.size(), 23, "tabelas");
        for (var t : tabelas) {
            String nome = t.getPath().substring(7);
            var taverna = nome.startsWith("taverna_") ? com.povosdomundo.taverna.Taverna.de(nome.substring(8)) : null;
            var povos = taverna != null ? taverna.povos : java.util.List.of(Race.valueOf(nome.substring(0, nome.indexOf('_')).toUpperCase(java.util.Locale.ROOT)));
            var soma = new java.util.HashMap<net.minecraft.world.item.Item, Integer>();
            for (int i = 0; i < 100; i++) for (ItemStack s : level.getServer().getLootData().getLootTable(t).getRandomItems(dados)) {
                igual(h, s.isEmpty(), false, "item que existe em " + nome);
                soma.merge(s.getItem(), s.getCount(), Integer::sum);
            }
            for (Race r : Race.values()) {
                int n = soma.getOrDefault(ModItems.MATERIAIS.get(r).get(), 0);
                igual(h, povos.contains(r) ? n > 40 && n < 500 : n == 0, true, "material de " + r + " em 100 baus de " + nome + ": " + n);
            }
            int dobroes = soma.getOrDefault(com.povosdomundo.moeda.Moedas.DOBRAO.get(), 0);
            igual(h, dobroes > 5 && dobroes < 600, true, "dobroes em 100 baus de " + nome + ": " + dobroes);
        }
        h.succeed();
    }

    /** Mundo antigo: o bau que ninguem abriu passa a ter os insumos do povo; fora das construcoes do mod nada muda. */
    @GameTest(template = VAZIO, batch = "baus", timeoutTicks = 200)
    public static void bauAntigoFechadoSeAtualiza(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var estrutura = Lugar.Tipo.EXILADO.estrutura(level);
        var gerador = level.getChunkSource().getGenerator();
        int cx = 21000, cz = 21000;
        chunks(level, cx, cz, 5, true);
        ChunkPos origem = new ChunkPos(new BlockPos(cx, 0, cz));
        var inicio = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), origem, 0, level, b -> true);
        igual(h, inicio.isValid(), true, "nave gerada");
        BlockPos dentro = inicio.getBoundingBox().getCenter(), fora = new BlockPos(cx, level.getMaxBuildHeight() - 5, cz);
        level.getChunk(origem.x, origem.z).setStartForStructure(estrutura, inicio);
        level.getChunk(dentro).addReferenceForStructure(estrutura, origem.toLong());
        level.getChunk(fora).addReferenceForStructure(estrutura, origem.toLong());
        var antiga = new net.minecraft.resources.ResourceLocation("minecraft", "chests/end_city_treasure");
        java.util.function.Function<BlockPos, String> tabela = p -> level.getBlockEntity(p).saveWithoutMetadata().getString("LootTable");
        for (BlockPos p : new BlockPos[]{dentro, fora}) {
            level.setBlock(p, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 2);
            ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(p)).setLootTable(antiga, 0L);
            net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(new net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickBlock(aventureiro(level), net.minecraft.world.InteractionHand.MAIN_HAND, p,
                    new net.minecraft.world.phys.BlockHitResult(p.getCenter(), net.minecraft.core.Direction.UP, p, false)));
        }
        igual(h, tabela.apply(dentro), "povosdomundo:chests/exilado_tesouro", "bau da nave");
        igual(h, tabela.apply(fora), antiga.toString(), "bau fora da nave");
        // ja aberto: sem tabela, nada muda
        var bau = (net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(dentro);
        bau.setLootTable(null, 0L);
        bau.setItem(0, new ItemStack(Items.DIAMOND));
        igual(h, com.povosdomundo.lugares.Baus.atualizar(level, dentro), false, "bau aberto fica como esta");
        igual(h, bau.getItem(0).is(Items.DIAMOND), true, "nada se perde");
        // toda tabela antiga dos povos tem uma nova, e o covil fica como era
        String[][] casos = {{"cidade_elfos", "village/village_fletcher", "elfo_casa"}, {"casa_elfica", "village/village_fletcher", "elfo_casa"}, {"cidade_anao", "village/village_toolsmith", "anao_forja"},
                {"cidade_anao", "pillager_outpost", "anao_casa"}, {"goblin_construcao", "jungle_temple", "goblin_xama"}, {"cidade_goblin", "pillager_outpost", "goblin_saque"}, {"kobold_construcao", "abandoned_mineshaft", "kobold_mina"},
                {"cidade_lizardfolk", "village/village_fisher", "lizardfolk_pesca"}, {"cidade_orc", "pillager_outpost", "orc_tenda"}, {"cidade_morto", "stronghold_library", "morto_livros"}, {"cidade_exilado", "stronghold_corridor", "exilado_motor"},
                {"taverna_sem_bandeira", "pillager_outpost", "taverna_sem_bandeira"}, {"covil_guardiao", "ancient_city", null}};
        for (String[] c : casos) igual(h, com.povosdomundo.lugares.Baus.nova(c[0], new net.minecraft.resources.ResourceLocation("minecraft", "chests/" + c[1])), c[2] == null ? null : com.povosdomundo.lugares.Baus.tabela(c[2]), c[0] + " " + c[1]);
        for (BlockPos p : new BlockPos[]{dentro, fora}) {
            ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(p)).setLootTable(null, 0L);
            ((net.minecraft.world.level.block.entity.ChestBlockEntity) level.getBlockEntity(p)).clearContent();
            level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
        }
        chunks(level, cx, cz, 5, false);
        h.succeed();
    }

    /** Nave de mundo antigo: o ouro do desenho vira liga, uma vez so, em qualquer giro. Ouro de jogador fica. */
    @GameTest(template = VAZIO, batch = "naves", timeoutTicks = 200)
    public static void naveAntigaTrocaOuro(GameTestHelper h) {
        ServerLevel level = h.getLevel();
        var estrutura = Lugar.Tipo.EXILADO.estrutura(level);
        var gerador = level.getChunkSource().getGenerator();
        var ouro = net.minecraft.world.level.block.Blocks.GOLD_BLOCK.defaultBlockState();
        var liga = com.povosdomundo.lugares.Naves.LIGA.get();
        for (int i = 0; i < 3; i++) {
            int cx = 23000 + i * 320, cz = 23000;
            chunks(level, cx, cz, 6, true);
            ChunkPos origem = new ChunkPos(new BlockPos(cx, 0, cz));
            var nave = estrutura.generate(level.registryAccess(), gerador, gerador.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(), level.getSeed(), origem, 0, level, b -> true);
            igual(h, nave.isValid(), true, "nave gerada");
            var area = nave.getBoundingBox();
            level.getChunk(origem.x, origem.z).setStartForStructure(estrutura, nave);
            var pedacos = new java.util.ArrayList<ChunkPos>();
            for (int x = area.minX() >> 4; x <= area.maxX() >> 4; x++) for (int z = area.minZ() >> 4; z <= area.maxZ() >> 4; z++) {
                ChunkPos c = new ChunkPos(x, z);
                pedacos.add(c);
                level.getChunk(x, z).addReferenceForStructure(estrutura, origem.toLong());
                nave.placeInChunk(level, level.structureManager(), gerador, level.getRandom(), new net.minecraft.world.level.levelgen.structure.BoundingBox(c.getMinBlockX(), level.getMinBuildHeight(), c.getMinBlockZ(), c.getMaxBlockX(), level.getMaxBuildHeight(), c.getMaxBlockZ()), c);
            }
            var dourados = com.povosdomundo.lugares.Naves.dourados(level, nave);
            igual(h, dourados.size(), 72, "blocos dourados");
            for (BlockPos p : dourados) {
                igual(h, level.getBlockState(p).is(liga), true, "nave nova ja nasce com a liga em " + p);
                level.setBlock(p, ouro, 2);
            }
            BlockPos levado = dourados.get(0), meu = new BlockPos(area.getCenter().getX(), area.maxY() + 2, area.getCenter().getZ());
            level.setBlock(levado, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);      // alguem ja tirou este
            level.setBlock(meu, ouro, 2);
            int mudou = 0;
            for (ChunkPos c : pedacos) mudou += com.povosdomundo.lugares.Naves.trocar(level, c);
            igual(h, mudou, 71, "trocados");
            for (BlockPos p : dourados) igual(h, level.getBlockState(p).is(liga), !p.equals(levado), "trocado em " + p);
            igual(h, level.getBlockState(levado).isAir(), true, "o que saiu nao volta");
            igual(h, level.getBlockState(meu).is(ouro.getBlock()), true, "ouro fora do desenho fica");
            level.setBlock(levado, ouro, 2);
            for (ChunkPos c : pedacos) igual(h, com.povosdomundo.lugares.Naves.trocar(level, c), 0, "uma vez so");
            igual(h, level.getBlockState(levado).is(ouro.getBlock()), true, "ouro posto depois fica");
            level.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, AABB.of(area).inflate(8.0D), e -> !(e instanceof Player)).forEach(net.minecraft.world.entity.Entity::discard);
            chunks(level, cx, cz, 6, false);
        }
        h.succeed();
    }
}
