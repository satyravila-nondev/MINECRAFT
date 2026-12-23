package com.povosdomundo.moeda;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.Sons;
import com.povosdomundo.alfa.Alfas;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.contrato.Contratos;
import com.povosdomundo.entity.boss.Guardiao;
import com.povosdomundo.entity.RaceChampion;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.reputacao.Reputacao;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * O Dobrao: a moeda de todos os povos, no lugar da esmeralda. Vem de missoes, contratos, peles, trocas e de quem o jogador vence em luta.
 * Nao ha receita nem troca por esmeralda, e as fontes repetiveis tem limite por dia, para que nenhuma fazenda vire dinheiro.
 */
@Mod.EventBusSubscriber(modid = PovosDoMundo.MOD_ID)
public final class Moedas {

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    /** Na v0.43.0 ele se chamava Vintem. O id ficou o mesmo para ninguem perder as moedas que ja tinha. */
    public static final RegistryObject<Item> DOBRAO = ITENS.register("vintem", () -> new Item(new Item.Properties()));

    public static void iniciar(IEventBus modBus) {
        ITENS.register(modBus);
    }

    public static ItemStack dobroes(int quantos) {
        return new ItemStack(DOBRAO.get(), quantos);
    }

    /** Entrega o dinheiro na mochila; o que nao couber cai no chao. */
    public static void pagar(ServerPlayer p, int quantos) {
        if (quantos <= 0) return;
        for (int falta = quantos; falta > 0; falta -= 64) p.getInventory().placeItemBackInInventory(dobroes(Math.min(64, falta)));
        p.level().playSound(null, p.blockPosition(), Sons.MOEDAS.get(), SoundSource.PLAYERS, 0.8F, 1.0F);
    }

    // ------------------------------------------------------------------ o que cada um deixa
    /** Quem e raro ou dificil sempre deixa, e nao entra no limite do dia. */
    public static boolean especial(LivingEntity m) {
        return m instanceof RaceChampion || boss(m) != null || m instanceof Guardiao || Alfas.alfa(m) || Contratos.fera(m) != null || m.getMaxHealth() >= 80.0F && !doMod(m);
    }

    /** Quantos dobroes esta criatura deixa desta vez. Zero para bichos mansos e para quem luta ao lado de alguem. */
    public static int quanto(LivingEntity m, RandomSource sorte) {
        if (m instanceof RaceWarrior w && w.dono() != null || m instanceof Player) return 0;
        TipoCarta boss = boss(m);
        if (boss != null) return boss == TipoCarta.INVOCADOR ? 48 : 20 + sorte.nextInt(9);
        if (m instanceof Guardiao) return 24 + sorte.nextInt(9);
        if (m instanceof RaceChampion) return 10 + sorte.nextInt(5);
        if (Contratos.fera(m) != null) return 6 + sorte.nextInt(5);
        boolean briga = m instanceof Enemy || m instanceof RaceWarrior || Alfas.especie(m);
        if (!briga || m instanceof Animal && !Alfas.alfa(m) || m.getMaxHealth() < 8.0F) return 0;
        if (Alfas.alfa(m)) return Math.round((3 + sorte.nextInt(3)) * Alfas.tamanho(m));
        if (!doMod(m)) return m.getMaxHealth() >= 80.0F ? 6 + sorte.nextInt(5) : sorte.nextDouble() < MoedaConfig.CHANCE_JOGO.get() ? 1 : 0;
        return sorte.nextDouble() < MoedaConfig.CHANCE_MOD.get() ? 1 + sorte.nextInt(2 + Mth.floor(m.getMaxHealth() / 40.0F)) : 0;
    }

    @javax.annotation.Nullable
    private static TipoCarta boss(LivingEntity m) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(m.getType());
        TipoCarta t = id == null || !PovosDoMundo.MOD_ID.equals(id.getNamespace()) ? null : TipoCarta.daEntidade(id.getPath());
        return t != null && t.boss() ? t : null;
    }

    private static boolean doMod(LivingEntity m) {
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(m.getType());
        return id != null && PovosDoMundo.MOD_ID.equals(id.getNamespace());
    }

    /** So para quem o jogador venceu de verdade: maquina, gerador de monstros e queda sozinha nao rendem nada. */
    @SubscribeEvent
    public static void aoCair(LivingDropsEvent event) {
        LivingEntity morto = event.getEntity();
        if (morto.level().isClientSide || !event.isRecentlyHit() || !morto.level().getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) return;
        if (!(morto.getKillCredit() instanceof ServerPlayer p) || p instanceof FakePlayer) return;
        if (morto instanceof Mob m && m.getSpawnType() == MobSpawnType.SPAWNER) return;
        int n = quanto(morto, morto.getRandom());
        if (n <= 0 || !especial(morto) && !Reputacao.cota(p, "vintem", MoedaConfig.POR_DIA.get())) return;
        event.getDrops().add(new ItemEntity(morto.level(), morto.getX(), morto.getY() + 0.5D, morto.getZ(), dobroes(Math.min(64, n))));
    }

    // ------------------------------------------------------------------ mundos de antes da moeda
    /** Morador que ja existia guardou precos em esmeralda, ou compra maca, que aldeao vende por esmeralda: a lista dele precisa ser refeita. */
    public static boolean antigas(MerchantOffers ofertas) {
        for (MerchantOffer o : ofertas) if (o.getBaseCostA().is(net.minecraft.world.item.Items.EMERALD) || o.getResult().is(net.minecraft.world.item.Items.EMERALD)
                || o.getBaseCostA().is(net.minecraft.world.item.Items.APPLE)) return true;
        return false;
    }

    private Moedas() {}
}
