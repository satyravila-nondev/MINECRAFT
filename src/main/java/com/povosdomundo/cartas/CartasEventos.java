package com.povosdomundo.cartas;

import com.povosdomundo.ModItems;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.entity.boss.UrsoEspiritual;
import com.povosdomundo.event.Atordoar;
import com.povosdomundo.event.Inimigos;
import com.povosdomundo.event.CombatEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.ItemAttributeModifierEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

/** Efeitos das cartas (arma na mao principal, armaduras vestidas) e drop das cartas e pecas. */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CartasEventos {

    /** Tempo sem apanhar para a carta de regeneracao funcionar. */
    private static final int FORA_DE_COMBATE = 160;
    private static final int FOLEGO_NORMAL = 15;
    /** Abaixo desta parte da vida a carta do Campeao dos exilados protege. */
    private static final float POUCA_VIDA = 0.35F;
    /** A partir desta distancia, em blocos, a carta da Mirana pode atordoar. */
    private static final double LONGE = 15.0D;

    // ------------------------------------------------------------------ atributos
    @SubscribeEvent
    public static void aoCalcularAtributos(ItemAttributeModifierEvent event) {
        ItemStack item = event.getItemStack();
        if (!item.hasTag() || !Encaixes.aceitaCartas(item) || event.getSlotType() != Encaixes.espaco(item)) return;
        for (CartaItem carta : Encaixes.cartas(item)) {
            if (carta.tipo().campeao()) continue;
            double v = carta.valor();
            switch (carta.tipo().atributo) {
                case DANO -> {
                    // em arcos o dano vai para a flecha (ver aoDisparar)
                    if (!(item.getItem() instanceof ProjectileWeaponItem)) {
                        somar(event, Attributes.ATTACK_DAMAGE, carta, v, AttributeModifier.Operation.ADDITION);
                    }
                }
                case ARMADURA -> somar(event, Attributes.ARMOR, carta, v, AttributeModifier.Operation.ADDITION);
                case VIDA -> somar(event, Attributes.MAX_HEALTH, carta, v, AttributeModifier.Operation.ADDITION);
                case FIRMEZA -> somar(event, Attributes.KNOCKBACK_RESISTANCE, carta, v / 100.0D, AttributeModifier.Operation.ADDITION);
                case VELOCIDADE -> somar(event, Attributes.MOVEMENT_SPEED, carta, v / 100.0D, AttributeModifier.Operation.MULTIPLY_BASE);
                case ALCANCE -> somar(event, ForgeMod.ENTITY_REACH.get(), carta, v, AttributeModifier.Operation.ADDITION);
                case VELOCIDADE_ATAQUE -> somar(event, Attributes.ATTACK_SPEED, carta, v / 100.0D, AttributeModifier.Operation.MULTIPLY_BASE);
                default -> { }      // os demais agem nos eventos abaixo
            }
        }
    }

    /** O id muda por espaco do corpo: duas armaduras com a mesma carta somam. */
    private static void somar(ItemAttributeModifierEvent event, Attribute atributo, CartaItem carta, double valor, AttributeModifier.Operation op) {
        String chave = "povosdomundo:carta:" + carta.tipo().chave() + ":" + event.getSlotType().getName();
        event.addModifier(atributo, new AttributeModifier(UUID.nameUUIDFromBytes(chave.getBytes(StandardCharsets.UTF_8)), chave, valor, op));
    }

    /** Regeneracao fora de combate e folego extra, das cartas nas armaduras. */
    @SubscribeEvent
    public static void aoTickDoJogador(TickEvent.PlayerTickEvent event) {
        Player p = event.player;
        if (event.phase != TickEvent.Phase.END || p.level().isClientSide || !p.isAlive()) return;
        if (p.tickCount % 20 == 0 && p.getHealth() < p.getMaxHealth() && CombatEvents.ticksSinceHurt(p) >= FORA_DE_COMBATE) {
            double porMinuto = Encaixes.somaVestida(p, Atributo.REGENERACAO);
            if (porMinuto > 0.0D) p.heal((float) (porMinuto / 60.0D));
        }
        if (p.isUnderWater() && p.getAirSupply() < p.getMaxAirSupply()) {
            double extra = Encaixes.somaVestida(p, Atributo.RESPIRACAO);
            // devolve o ar gasto em parte dos ticks: 15 s viram 15 + extra
            double parte = extra / (FOLEGO_NORMAL + extra);
            if (Math.floor(p.tickCount * parte) > Math.floor((p.tickCount - 1) * parte)) p.setAirSupply(p.getAirSupply() + 1);
        }
    }

    // ------------------------------------------------------------------ combate
    /** A flecha guarda as cartas do arco no momento do disparo. */
    @SubscribeEvent
    public static void aoDisparar(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof AbstractArrow flecha) || !(flecha.getOwner() instanceof LivingEntity dono)) return;
        ItemStack arco = dono.getMainHandItem().getItem() instanceof ProjectileWeaponItem ? dono.getMainHandItem() : dono.getOffhandItem();
        if (!(arco.getItem() instanceof ProjectileWeaponItem)) return;
        List<CartaItem> cartas = Encaixes.cartas(arco);
        if (!cartas.isEmpty()) {
            flecha.getPersistentData().put(Encaixes.NBT_CARTAS, Encaixes.gravar(cartas));
            double rapida = soma(cartas, Atributo.ARQUEIRO);
            if (rapida > 0.0D) flecha.setDeltaMovement(flecha.getDeltaMovement().scale(1.0D + rapida / 100.0D));
        }
    }

    /** Cartas da arma que causou este dano: do arco, se foi flecha; da mao principal, se foi golpe. */
    private static List<CartaItem> cartasDoGolpe(@Nullable DamageSource fonte) {
        if (fonte == null || !(fonte.getEntity() instanceof LivingEntity atacante)) return List.of();
        Entity direto = fonte.getDirectEntity();
        if (direto instanceof AbstractArrow) {
            return Encaixes.ler(direto.getPersistentData().getList(Encaixes.NBT_CARTAS, Tag.TAG_STRING));
        }
        if (direto != atacante || fonte.is(DamageTypes.THORNS)) return List.of();
        ItemStack arma = atacante.getMainHandItem();
        return Encaixes.ehPeca(arma) ? List.of() : Encaixes.cartas(arma);
    }

    /** Cartas da arma na mao principal, sem olhar para nenhum golpe. */
    private static List<CartaItem> naMao(LivingEntity quem) {
        ItemStack arma = quem.getMainHandItem();
        return Encaixes.ehPeca(arma) ? List.of() : Encaixes.cartas(arma);
    }

    /** Vale para tudo que a arma na mao quebra; vai nos dois lados para o bloco rachar no ritmo certo. */
    @SubscribeEvent
    public static void aoMinerar(PlayerEvent.BreakSpeed event) {
        double extra = soma(naMao(event.getEntity()), Atributo.MINERACAO);
        if (extra > 0.0D) event.setNewSpeed((float) (event.getNewSpeed() * (1.0D + extra / 100.0D)));
    }

    private static double soma(List<CartaItem> cartas, Atributo atributo) {
        return cartas.stream().filter(c -> c.tipo().atributo == atributo).mapToDouble(CartaItem::valor).sum();
    }

    private static boolean sorteio(RandomSource random, double porcento) {
        return porcento > 0.0D && random.nextDouble() * 100.0D < porcento;
    }

    /** Critico das armas corpo a corpo do jogador. O das flechas esta em aoFerir. */
    @SubscribeEvent
    public static void aoGolpear(CriticalHitEvent event) {
        Player p = event.getEntity();
        if (p.level().isClientSide) return;
        ItemStack arma = p.getMainHandItem();
        if (Encaixes.ehPeca(arma)) return;
        List<CartaItem> cartas = Encaixes.cartas(arma);
        boolean critico = event.isVanillaCritical();
        if (!critico && sorteio(p.getRandom(), soma(cartas, Atributo.CRITICO))) {
            event.setDamageModifier(1.5F);
            event.setResult(Event.Result.ALLOW);
            critico = true;
        }
        if (critico) event.setDamageModifier(event.getDamageModifier() + (float) (soma(cartas, Atributo.DANO_CRITICO) / 100.0D));
    }

    @SubscribeEvent
    public static void aoFerir(LivingHurtEvent event) {
        LivingEntity alvo = event.getEntity();
        DamageSource fonte = event.getSource();
        if (alvo.level().isClientSide) return;
        if (fonte.is(DamageTypeTags.IS_FIRE) || fonte.is(DamageTypeTags.WITCH_RESISTANT_TO)) {
            reduzir(event, Atributo.PROTECAO_MAGIA);
        }
        if (fonte.is(DamageTypeTags.IS_PROJECTILE)) reduzir(event, Atributo.PROTECAO_FLECHAS);
        if (alvo.getHealth() <= alvo.getMaxHealth() * POUCA_VIDA && naMao(alvo).stream().anyMatch(c -> c.tipo() == TipoCarta.CAMPEAO_EXILADO)) {
            event.setAmount(event.getAmount() * 0.75F);
        }
        if (fonte.is(DamageTypeTags.IS_FALL)) reduzir(event, Atributo.QUEDA_LEVE);
        if (!(fonte.getEntity() instanceof LivingEntity atacante)) return;
        List<CartaItem> cartas = cartasDoGolpe(fonte);
        if (!cartas.isEmpty()) {
            boolean flecha = fonte.getDirectEntity() instanceof AbstractArrow;
            RandomSource random = atacante.getRandom();
            float dano = event.getAmount();
            for (CartaItem carta : cartas) {
                switch (carta.tipo()) {
                    case CAMPEAO_GOBLIN -> {
                        if (pelasCostas(atacante, alvo)) dano *= 1.25F;
                    }
                    case CAMPEAO_KOBOLD -> {
                        if (random.nextFloat() < 0.10F) alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 9), atacante);
                    }
                    case CAMPEAO_LIZARDFOLK -> {
                        if (random.nextFloat() < 0.20F) alvo.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), atacante);
                    }
                    case CAMPEAO_ANAO -> dano += Math.min(2.0F, alvo.getArmorValue() * 0.10F);
                    case CAMPEAO_ELFO -> {
                        if (random.nextFloat() < 0.15F) atacante.heal(1.0F);
                    }
                    case CAMPEAO_ORC -> dano *= 1.30F - 0.30F * atacante.getHealth() / atacante.getMaxHealth();
                    case PUDGE -> {
                        if (random.nextFloat() < 0.20F) puxar(atacante, alvo);
                    }
                    case LONE_DRUID -> {
                        if (atacante instanceof Player p && random.nextFloat() < 0.08F && !UrsoEspiritual.jaTem(p)) UrsoEspiritual.doJogador(p, 300);
                    }
                    case LICH -> gelar(atacante, alvo);
                    case INVOCADOR -> {
                        if (random.nextFloat() < 0.15F) com.povosdomundo.invocador.Invocador.elemento(atacante, alvo);
                    }
                    case JAKIRO -> com.povosdomundo.jakiro.Jakiro.golpe(atacante, alvo);
                    case MIRANA -> {
                        if (atacante.distanceToSqr(alvo) >= LONGE * LONGE && random.nextFloat() < 0.25F) Atordoar.aplicar(alvo, 40, atacante);
                    }
                    default -> { }
                }
            }
            if (flecha) {
                dano += (float) soma(cartas, Atributo.DANO);
                if (sorteio(random, soma(cartas, Atributo.CRITICO))) {
                    dano *= 1.5F + (float) (soma(cartas, Atributo.DANO_CRITICO) / 100.0D);
                    if (atacante instanceof Player p) p.crit(alvo);
                }
            }
            if (alvo.getMobType() == MobType.UNDEAD) dano *= 1.0F + (float) (soma(cartas, Atributo.CACADOR) / 100.0D);
            double perfura = soma(cartas, Atributo.PERFURACAO) / 100.0D;
            if (perfura > 0.0D && !fonte.is(DamageTypeTags.BYPASSES_ARMOR)) dano = perfurar(dano, alvo, perfura);
            if (cartas.stream().anyMatch(c -> c.tipo() == TipoCarta.AXE)) dano = executar(dano, alvo);
            event.setAmount(dano);
        }
        // espinhos: so contra golpes corpo a corpo, e nunca em resposta a outros espinhos
        if (fonte.getDirectEntity() == atacante && atacante != alvo && !fonte.is(DamageTypes.THORNS)) {
            double espinhos = Encaixes.somaVestida(alvo, Atributo.ESPINHOS);
            if (espinhos > 0.0D) atacante.hurt(alvo.damageSources().thorns(alvo), (float) (event.getAmount() * espinhos / 100.0D));
        }
    }

    /** Carta do Pudge: traz o alvo para perto. Vem antes do empurrao do golpe, que corta metade da forca. */
    static void puxar(LivingEntity atacante, LivingEntity alvo) {
        Vec3 ate = atacante.position().subtract(alvo.position());
        double longe = ate.horizontalDistance();
        if (alvo.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE) >= 0.9D || longe < 0.1D) return;
        double forca = Math.min(2.8D, 0.9D + longe * 0.2D);
        alvo.setDeltaMovement(ate.x / longe * forca, 0.5D, ate.z / longe * forca);
        alvo.hurtMarked = true;
        alvo.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), atacante);
    }

    /** Carta do Lich: o alvo e os monstros colados nele ficam lentos e gelados. */
    static void gelar(LivingEntity atacante, LivingEntity alvo) {
        for (LivingEntity e : alvo.level().getEntitiesOfClass(LivingEntity.class, alvo.getBoundingBox().inflate(2.5D, 1.0D, 2.5D), e -> e == alvo || Inimigos.de(atacante, e))) {
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), atacante);
            e.setTicksFrozen(Math.max(e.getTicksFrozen(), 80));
        }
        if (alvo.level() instanceof ServerLevel s) s.sendParticles(ParticleTypes.SNOWFLAKE, alvo.getX(), alvo.getY() + 0.2D, alvo.getZ(), 12, 1.2D, 0.1D, 1.2D, 0.02D);
    }

    /** Carta do Axe: quem esta com menos de 15% da vida cai com o golpe. Nao vale para jogadores nem bosses. */
    static float executar(float dano, LivingEntity alvo) {
        if (alvo instanceof Player || alvo.getType().is(Tags.EntityTypes.BOSSES) || alvo.getHealth() >= alvo.getMaxHealth() * 0.15F) return dano;
        return Math.max(dano, alvo.getHealth() * 12.0F);      // sobra para passar por armadura e encantamentos
    }

    /** Tira do dano a porcentagem somada das cartas vestidas. */
    private static void reduzir(LivingHurtEvent event, Atributo atributo) {
        double protege = Encaixes.somaVestida(event.getEntity(), atributo);
        if (protege > 0.0D) event.setAmount((float) (event.getAmount() * Math.max(0.0D, 1.0D - protege / 100.0D)));
    }

    /**
     * Dano que, passando pela armadura inteira, fere tanto quanto o original passando pela armadura reduzida.
     * A armadura perde forca contra golpes maiores, por isso a conta e refeita algumas vezes.
     */
    static float perfurar(float dano, LivingEntity alvo, double parte) {
        float armadura = alvo.getArmorValue();
        float dureza = (float) alvo.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
        if (armadura <= 0.0F || dano <= 0.0F) return dano;
        float meta = CombatRules.getDamageAfterAbsorb(dano, (float) (armadura * (1.0D - parte)), dureza);
        float novo = dano;
        for (int i = 0; i < 8; i++) {
            float passa = CombatRules.getDamageAfterAbsorb(novo, armadura, dureza);
            if (passa <= 0.0F) return dano;
            novo *= (float) Math.sqrt(meta / passa);       // a raiz evita passar do ponto e voltar
        }
        return Math.max(dano, novo);
    }

    /** Roubo de vida sobre o dano que realmente entrou, depois da armadura. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void aoCausarDano(LivingDamageEvent event) {
        LivingEntity alvo = event.getEntity();
        if (alvo.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity atacante) || atacante == alvo) return;
        double roubo = soma(cartasDoGolpe(event.getSource()), Atributo.ROUBO_VIDA);
        if (roubo > 0.0D) atacante.heal((float) (Math.min(event.getAmount(), alvo.getHealth()) * roubo / 100.0D));
    }

    /** Carta do Campeao dos mortos-vivos: cada vitoria devolve um coracao. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void aoMorrer(LivingDeathEvent event) {
        LivingEntity morto = event.getEntity();
        if (morto.level().isClientSide || !(event.getSource().getEntity() instanceof LivingEntity atacante) || atacante == morto) return;
        if (cartasDoGolpe(event.getSource()).stream().anyMatch(c -> c.tipo() == TipoCarta.CAMPEAO_MORTO)) atacante.heal(2.0F);
    }

    /** Sabedoria: soma a arma na mao e as armaduras. A fracao de ponto vira chance de um ponto inteiro. */
    @SubscribeEvent
    public static void aoCairExperiencia(LivingExperienceDropEvent event) {
        Player p = event.getAttackingPlayer();
        if (p == null || p.level().isClientSide || event.getDroppedExperience() <= 0) return;
        double extra = Encaixes.somaVestida(p, Atributo.SABEDORIA) + soma(naMao(p), Atributo.SABEDORIA);
        if (extra <= 0.0D) return;
        double total = event.getDroppedExperience() * (1.0D + extra / 100.0D);
        int inteiro = (int) total;
        event.setDroppedExperience(inteiro + (p.getRandom().nextDouble() < total - inteiro ? 1 : 0));
    }

    private static boolean pelasCostas(LivingEntity atacante, LivingEntity alvo) {
        Vec3 ate = atacante.position().subtract(alvo.position()).normalize();
        return alvo.getViewVector(1.0F).normalize().dot(ate) < -0.3D;
    }

    // ------------------------------------------------------------------ drops
    /** Usa o proprio sistema de Pilhagem do jogo, que nunca duplica equipamento nem itens guardados na criatura. */
    @SubscribeEvent
    public static void aoCalcularPilhagem(LootingLevelEvent event) {
        if (event.getEntity().level().isClientSide) return;
        if (sorteio(event.getEntity().getRandom(), soma(cartasDoGolpe(event.getDamageSource()), Atributo.PILHAGEM))) {
            event.setLootingLevel(event.getLootingLevel() + 2);
        }
    }

    @SubscribeEvent
    public static void aoCairItens(LivingDropsEvent event) {
        LivingEntity morto = event.getEntity();
        if (morto.getPersistentData().getBoolean(RaceWarrior.NBT_ERGUIDO)) {
            event.setCanceled(true);          // erguido por um Necromante
            return;
        }
        if (morto.level().isClientSide || !event.isRecentlyHit()
                || !morto.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        RandomSource random = morto.getRandom();
        ItemStack ovo = ovo(morto);
        if (!ovo.isEmpty() && sorteio(random, soma(cartasDoGolpe(event.getSource()), Atributo.RAPTO))) soltar(event, ovo);

        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(morto.getType());
        if (id == null || !PovosDoMundo.MOD_ID.equals(id.getNamespace())) return;
        if (morto instanceof RaceWarrior guerreiro) {
            boolean campeao = morto instanceof RaceChampion;
            if (random.nextDouble() < (campeao ? CartasConfig.PECA_CAMPEAO : CartasConfig.PECA_GUERREIRO).get()) {
                ItemStack peca = pecaDoPovo(guerreiro);
                if (!peca.isEmpty()) soltar(event, Encaixes.comRaridade(peca, RaridadeArma.sortear(random, campeao)));
            }
        }
        TipoCarta tipo = TipoCarta.daEntidade(id.getPath());
        if (tipo == null) return;
        NivelCarta nivel = sortear(tipo, random.nextDouble() / (1.0D + soma(cartasDoGolpe(event.getSource()), Atributo.COLECIONADOR) / 100.0D));
        if (nivel != null) soltar(event, new ItemStack(Cartas.item(tipo, nivel)));
    }

    private static void soltar(LivingDropsEvent event, ItemStack item) {
        LivingEntity morto = event.getEntity();
        event.getDrops().add(new ItemEntity(morto.level(), morto.getX(), morto.getY() + 0.5D, morto.getZ(), item));
    }

    /** Ovo da criatura para o Rapto. Chefes (Campeoes, Wither, Dragao e os marcados por outros mods) ficam de fora. */
    static ItemStack ovo(LivingEntity morto) {
        if (morto instanceof RaceChampion || morto instanceof WitherBoss || morto instanceof EnderDragon
                || morto.getType().is(Tags.EntityTypes.BOSSES)) return ItemStack.EMPTY;
        SpawnEggItem ovo = ForgeSpawnEggItem.fromEntityType(morto.getType());
        return ovo == null ? ItemStack.EMPTY : new ItemStack(ovo);
    }

    private static ItemStack pecaDoPovo(RaceWarrior quem) {
        Race raca = quem instanceof RaceChampion c ? c.champion().base.race : quem.warrior() == null ? null : quem.warrior().race;
        if (raca == null) return ItemStack.EMPTY;
        return switch (raca) {
            case GOBLIN -> new ItemStack(ModItems.ESCUDO_GOBLIN.get());
            case KOBOLD -> new ItemStack(ModItems.BOTAS_KOBOLD.get());
            case LIZARDFOLK -> new ItemStack(ModItems.CALCAS_LIZARDFOLK.get());
            case ANAO -> new ItemStack(ModItems.PEITORAL_ANAO.get());
            case ELFO -> new ItemStack(ModItems.CAPACETE_ELFO.get());
            case ORC, MORTO, EXILADO -> ItemStack.EMPTY;      // o set e dos 5 povos do pacto
        };
    }

    /** No maximo uma carta por criatura; o nivel mais raro e testado primeiro. */
    @Nullable
    static NivelCarta sortear(TipoCarta tipo, double r) {
        if (tipo.boss()) return null;      // a deles esta na tabela de itens
        if (tipo.campeao()) {
            return r < CartasConfig.DROP_CAMPEAO.get() ? NivelCarta.CAMPEAO : null;
        }
        if ((r -= CartasConfig.DROP_LENDARIA.get()) < 0.0D) return NivelCarta.LENDARIA;
        if ((r -= CartasConfig.DROP_RARA.get()) < 0.0D) return NivelCarta.RARA;
        if ((r -= CartasConfig.DROP_MEDIA.get()) < 0.0D) return NivelCarta.MEDIA;
        return r < CartasConfig.DROP_COMUM.get() ? NivelCarta.COMUM : null;
    }

    private CartasEventos() {}
}
