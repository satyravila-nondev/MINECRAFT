package com.povosdomundo.teste;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.entity.ChampionType;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.WarriorType;
import com.povosdomundo.forja.Melhoria;
import com.povosdomundo.moeda.Moedas;
import com.povosdomundo.reputacao.Missao;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterLists;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/**
 * Mede a progressao no jogo de verdade e escreve tudo no log, em linhas "SIM|...", para tools/simulacao.
 * So roda com a variavel POVOS_SIMULACAO; sem ela, passa direto.
 */
@GameTestHolder(PovosDoMundo.MOD_ID)
@PrefixGameTestTemplate(false)
public class Simulacao {

    private static final int VITORIAS = 4000, SEMENTES = 24, RAIO = 9000;

    private static void linha(Object... partes) {
        StringBuilder s = new StringBuilder("SIM");
        for (Object o : partes) s.append('|').append(o instanceof Double || o instanceof Float ? String.format(Locale.ROOT, "%.3f", ((Number) o).doubleValue()) : String.valueOf(o));
        LogUtils.getLogger().info(s.toString());
    }

    private static String id(Item i) {
        return String.valueOf(ForgeRegistries.ITEMS.getKey(i));
    }

    private static ItemStack item(String id) {
        Item i = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return i == null ? ItemStack.EMPTY : new ItemStack(i);
    }

    @GameTest(template = "vazio", batch = "simulacao", timeoutTicks = 4000)
    public static void medir(GameTestHelper h) {
        if (System.getenv("POVOS_SIMULACAO") == null) {
            h.succeed();
            return;
        }
        ServerLevel level = h.getLevel();
        com.povosdomundo.Config.HEALTH_PER_EXTRA_PLAYER.set(0.0D);      // cada conjunto medido e um jogador novo: a vida do chefe subiria a cada um
        lojas(level);
        missoes(level);
        distancias(level);
        eco(level);
        List<Mob> bichos = new ArrayList<>();
        BlockPos base = h.absolutePos(new BlockPos(1, 2, 1));
        int i = 0;
        for (EntityType<?> t : lutas()) {
            if (!(t.create(level) instanceof Mob m)) continue;
            m.moveTo(base.getX() + 0.5D + (i % 12) * 6, base.getY(), base.getZ() + 40.5D + (i / 12) * 6, 0.0F, 0.0F);
            i++;
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(base), MobSpawnType.EVENT, null, null);
            com.povosdomundo.alfa.Alfas.tamanho(m);
            m.setNoAi(true);
            m.setInvulnerable(true);
            m.setPersistenceRequired();
            level.addFreshEntity(m);
            bichos.add(m);
        }
        h.runAfterDelay(20, () -> {
            for (Mob m : bichos) {
                m.setInvulnerable(false);
                m.tick();      // longe do centro o mundo nao anda: sem isto a arma na mao nao conta no ataque
                String nome = String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(m.getType()));
                try {
                    linha("BICHO", nome, (double) m.getMaxHealth(), valor(m, Attributes.ARMOR), valor(m, Attributes.ATTACK_DAMAGE), com.povosdomundo.alfa.Alfas.alfa(m));
                    lutar(h, m, nome);
                    despojos(h, m, nome);
                } catch (RuntimeException e) {
                    linha("ERRO", nome, e);
                }
                m.discard();
            }
            linha("FIM", bichos.size());
            h.succeed();
        });
    }

    /** Quantos detritos ancestrais o eco ouve no Nether de verdade, por altura e alcance, de um ponto qualquer. */
    private static void eco(ServerLevel level) {
        ServerLevel nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
        int lado = 14, x0 = 160;
        for (int x = -1; x <= lado; x++) for (int z = -1; z <= lado; z++) nether.getChunk(x0 + x, x0 + z);
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        List<BlockPos> detritos = new ArrayList<>();
        int[] altura = new int[128];
        for (int x = 0; x < lado * 16; x++) for (int z = 0; z < lado * 16; z++) for (int y = 1; y < 127; y++) {
            if (nether.getBlockState(p.set(x0 * 16 + x, y, x0 * 16 + z)).is(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS)) {
                detritos.add(p.immutable());
                altura[y]++;
            }
        }
        linha("DETRITO_TOTAL", lado * lado, detritos.size());
        for (int y = 1; y < 127; y++) if (altura[y] > 0) linha("DETRITO_ALTURA", y, altura[y]);
        for (int y : new int[]{12, 14, 15, 16, 18}) for (int raio : new int[]{10, 12, 14, 16, 20, 24}) {
            int n = 0, soma = 0, vazios = 0;
            for (int x = 24; x < lado * 16 - 24; x += 4) for (int z = 24; z < lado * 16 - 24; z += 4) {
                int aqui = 0;
                for (BlockPos d : detritos) if (d.distToLowCornerSqr(x0 * 16 + x, y, x0 * 16 + z) <= (double) raio * raio) aqui++;
                n++;
                soma += aqui;
                if (aqui == 0) vazios++;
            }
            linha("ECO", y, raio, (double) soma / n, (double) vazios / n);
        }
    }

    private static double valor(LivingEntity m, net.minecraft.world.entity.ai.attributes.Attribute a) {
        return m.getAttribute(a) == null ? 0.0D : m.getAttributeValue(a);
    }

    private static List<EntityType<?>> lutas() {
        List<EntityType<?>> l = new ArrayList<>(List.of(EntityType.ZOMBIE, EntityType.SKELETON, EntityType.SPIDER, EntityType.CREEPER, EntityType.ENDERMAN));
        l.addAll(List.of(ModEntities.JAVALI.get(), ModEntities.ARANHA_CRISTAL.get(), ModEntities.CROCODILO.get(), ModEntities.TROLL.get(), ModEntities.ENT.get(),
                com.povosdomundo.bicho.Bichos.Especie.ESCORPIAO.tipo.get(), com.povosdomundo.bicho.Bichos.Especie.RATAZANA.tipo.get()));
        for (WarriorType w : WarriorType.values()) l.add(ModEntities.WARRIORS.get(w).get());
        for (ChampionType c : ChampionType.values()) l.add(ModEntities.CHAMPIONS.get(c).get());
        for (String s : List.of("rasga_monte", "viuva", "mordida", "quebra_cerca", "raiz_negra", "conde", "auroque", "guardiao_caverna", "pudge", "axe", "mirana", "lone_druid", "lich", "invocador")) l.add(ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation(PovosDoMundo.MOD_ID, s)));
        return l;
    }

    // ------------------------------------------------------------------ luta: dano de verdade, com armadura, cartas do bicho e couraca
    private record Kit(String nome, ItemStack arma, List<ItemStack> armadura) {}

    private static List<Kit> kits() {
        List<Kit> l = new ArrayList<>();
        l.add(kit("ferro", "minecraft:iron_sword", "minecraft:iron_", 1));
        String[] armas = {"adaga_goblin", "martelo_kobold", "lanca_lizardfolk", "machado_anao", "espada_elfica", "machado_orc", "espada_tumba", "lanca_prisma"};
        for (Race r : Race.values()) {
            for (int nivel : new int[]{1, 3, 5}) l.add(kit(r.getSerializedName() + "_" + nivel, PovosDoMundo.MOD_ID + ":" + armas[r.ordinal()], r.getSerializedName(), nivel));
        }
        l.add(kit("diamante", "minecraft:diamond_sword", "minecraft:diamond_", 1));
        l.add(kit("netherita", "minecraft:netherite_sword", "minecraft:netherite_", 1));
        return l;
    }

    private static Kit kit(String nome, String arma, String povo, int nivel) {
        List<ItemStack> pecas = new ArrayList<>();
        boolean doJogo = povo.startsWith("minecraft:");
        String[] ing = {"helmet", "chestplate", "leggings", "boots"}, pt = {"capacete_", "peitoral_", "calcas_", "botas_"};
        for (int i = 0; i < 4; i++) pecas.add(melhor(item(doJogo ? povo + ing[i] : PovosDoMundo.MOD_ID + ":" + pt[i] + povo), nivel));
        return new Kit(nome, melhor(item(arma), nivel), pecas);
    }

    private static ItemStack melhor(ItemStack i, int nivel) {
        return nivel == 1 || i.isEmpty() ? i : Melhoria.comNivel(i, nivel);
    }

    private static Player vestido(GameTestHelper h, Kit k) {
        Player p = h.makeMockPlayer();
        EquipmentSlot[] onde = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        p.setItemSlot(EquipmentSlot.MAINHAND, k.arma);
        p.getAttributes().addTransientAttributeModifiers(k.arma.getAttributeModifiers(EquipmentSlot.MAINHAND));
        for (int i = 0; i < 4; i++) {
            p.setItemSlot(onde[i], k.armadura.get(i));
            p.getAttributes().addTransientAttributeModifiers(k.armadura.get(i).getAttributeModifiers(onde[i]));
        }
        return p;
    }

    private static void lutar(GameTestHelper h, Mob m, String nome) {
        for (Kit k : kits()) {
            Player p = vestido(h, k);
            if (nome.equals("minecraft:zombie")) linha("KIT", k.nome, p.getAttributeValue(Attributes.ATTACK_DAMAGE), p.getAttributeValue(Attributes.ATTACK_SPEED), p.getAttributeValue(Attributes.ARMOR), p.getAttributeValue(Attributes.ARMOR_TOUGHNESS), (double) p.getMaxHealth());
            m.setHealth(m.getMaxHealth());
            m.invulnerableTime = 0;
            float antes = m.getHealth();
            m.hurt(h.getLevel().damageSources().playerAttack(p), (float) p.getAttributeValue(Attributes.ATTACK_DAMAGE));
            double dou = antes - m.getHealth();
            m.setHealth(m.getMaxHealth());
            p.setHealth(p.getMaxHealth());
            p.invulnerableTime = 0;
            float vida = p.getHealth();
            p.hurt(h.getLevel().damageSources().mobAttack(m), (float) Math.max(1.0D, valor(m, Attributes.ATTACK_DAMAGE)));
            linha("LUTA", nome, k.nome, dou, (double) (vida - p.getHealth()));
            p.discard();
        }
    }

    // ------------------------------------------------------------------ o que cada um deixa, em milhares de vitorias
    private static void despojos(GameTestHelper h, Mob m, String nome) {
        ServerLevel level = h.getLevel();
        Player p = h.makeMockPlayer();
        var golpe = level.damageSources().playerAttack(p);
        var tabela = level.getServer().getLootData().getLootTable(m.getLootTable());
        Map<String, Integer> total = new TreeMap<>();
        int dobroes = 0, comDobrao = 0;
        RandomSource sorte = RandomSource.create(77L);
        for (int i = 0; i < VITORIAS; i++) {
            LootParams.Builder b = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, m).withParameter(LootContextParams.ORIGIN, m.position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, golpe).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, p).withOptionalParameter(LootContextParams.KILLER_ENTITY, p).withOptionalParameter(LootContextParams.DIRECT_KILLER_ENTITY, p);
            for (ItemStack s : tabela.getRandomItems(b.create(LootContextParamSets.ENTITY))) total.merge(id(s.getItem()), s.getCount(), Integer::sum);
            List<ItemEntity> caidos = new ArrayList<>();
            MinecraftForge.EVENT_BUS.post(new LivingDropsEvent(m, golpe, caidos, 0, true));
            for (ItemEntity e : caidos) {
                ItemStack s = e.getItem();
                if (s.is(Moedas.DOBRAO.get())) continue;
                total.merge(s.getItem() instanceof CartaItem c ? "carta_" + c.nivel().id : "peca:" + id(s.getItem()), s.getCount(), Integer::sum);
            }
            int n = Moedas.quanto(m, sorte);
            dobroes += n;
            if (n > 0) comDobrao++;
        }
        linha("MOEDA", nome, (double) dobroes / VITORIAS, (double) comDobrao / VITORIAS, Moedas.especial(m));
        total.forEach((q, n) -> linha("CAI", nome, q, String.format(Locale.ROOT, "%.5f", (double) n / VITORIAS)));
    }

    // ------------------------------------------------------------------ dinheiro
    private static void lojas(ServerLevel level) {
        for (Race r : Race.values()) {
            MerchantOffers o = new MerchantOffers();
            r.addTrades(o);
            for (MerchantOffer x : o) linha("LOJA", r.getSerializedName(), id(x.getBaseCostA().getItem()), x.getBaseCostA().getCount(), id(x.getResult().getItem()), x.getResult().getCount(), x.getMaxUses());
        }
    }

    private static void missoes(ServerLevel level) {
        for (Race r : Race.values()) {
            if (r.hostil()) continue;
            Map<String, Integer> vezes = new LinkedHashMap<>();
            for (long dia = 0; dia < 2000; dia++) for (Missao m : Missao.doDia(r, dia, 4242L)) vezes.merge(m.vaga() + "|" + m.alvo() + "|" + m.quantos() + "|" + m.pontos() + "|" + m.moedas(), 1, Integer::sum);
            vezes.forEach((q, n) -> linha("MISSAO", r.getSerializedName(), q, n));
            Map<String, Integer> feras = new TreeMap<>();
            for (long dia = 0; dia < 4000; dia++) feras.merge(Missao.contratoDe(r, dia, 4242L).alvo(), 1, Integer::sum);
            feras.forEach((q, n) -> linha("CONTRATO", r.getSerializedName(), q, n));
        }
    }

    // ------------------------------------------------------------------ distancias num mundo normal, em varias sementes
    private static void distancias(ServerLevel level) {
        var acesso = level.registryAccess();
        var fonte = MultiNoiseBiomeSource.createFromPreset(acesso.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST).getHolderOrThrow(MultiNoiseBiomeSourceParameterLists.OVERWORLD));
        Holder<NoiseGeneratorSettings> regras = acesso.registryOrThrow(Registries.NOISE_SETTINGS).getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD);
        var gerador = new NoiseBasedChunkGenerator(fonte, regras);
        LevelHeightAccessor altura = LevelHeightAccessor.create(-64, 384);
        for (long semente = 1; semente <= SEMENTES; semente++) {
            RandomState estado = RandomState.create(regras.value(), acesso.lookupOrThrow(Registries.NOISE), semente * 7919L);
            Climate.Sampler clima = estado.sampler();
            BlockPos nascer = clima.findSpawnPosition();
            linha("NASCE", semente, nascer.getX(), nascer.getZ());
            for (var conjunto : acesso.registryOrThrow(Registries.STRUCTURE_SET).entrySet()) {
                ResourceLocation nome = conjunto.getKey().location();
                if (!nome.getNamespace().equals(PovosDoMundo.MOD_ID) || !(conjunto.getValue().placement() instanceof RandomSpreadStructurePlacement lugar)) continue;
                var estrutura = conjunto.getValue().structures().get(0).structure().value();
                int passo = lugar.spacing(), ate = RAIO / 16 / passo + 1;
                for (int a = -ate; a <= ate; a++) for (int b = -ate; b <= ate; b++) {
                    var c = lugar.getPotentialStructureChunk(semente * 7919L, (nascer.getX() >> 4) + a * passo, (nascer.getZ() >> 4) + b * passo);
                    int x = c.getMiddleBlockX(), z = c.getMiddleBlockZ();
                    if (Math.hypot(x - nascer.getX(), z - nascer.getZ()) > RAIO) continue;
                    int y = nome.getPath().startsWith("covil") ? -43 : gerador.getBaseHeight(x, z, Heightmap.Types.WORLD_SURFACE_WG, altura, estado);
                    if (estrutura.biomes().contains(fonte.getNoiseBiome(x >> 2, y >> 2, z >> 2, clima))) linha("LUGAR", semente, nome.getPath(), x, z);
                }
            }
        }
    }

    private Simulacao() {}
}
