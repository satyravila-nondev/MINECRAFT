package com.povosdomundo.mina;

import com.google.common.base.Suppliers;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.cartas.Atributo;
import com.povosdomundo.cartas.Encaixes;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Supplier;

/**
 * Atributo VEIO das cartas: chance de um minerio render em dobro. So para jogador de verdade e minerio que nasceu ali.
 * O detrito ancestral, que cai inteiro, rende uma sucata de netherita a mais: ela nao pode ser posta de volta na pedra.
 */
public final class Veio extends LootModifier {

    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> TIPOS = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, PovosDoMundo.MOD_ID);
    private static final Supplier<Codec<Veio>> CODEC = Suppliers.memoize(() -> RecordCodecBuilder.create(i -> codecStart(i).apply(i, Veio::new)));

    static {
        TIPOS.register("veio", CODEC);
    }

    public static void iniciar(IEventBus modBus) {
        TIPOS.register(modBus);
    }

    public Veio(LootItemCondition[] condicoes) {
        super(condicoes);
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }

    /** Em porcentagem. As pecas somam, mas o minerio nunca rende mais que o dobro. */
    public static double chance(LivingEntity quem) {
        return Math.min(100.0D, Encaixes.somaVestida(quem, Atributo.VEIO));
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> saque, LootContext contexto) {
        BlockState bloco = contexto.getParamOrNull(LootContextParams.BLOCK_STATE);
        Vec3 onde = contexto.getParamOrNull(LootContextParams.ORIGIN);
        if (bloco == null || onde == null || !bloco.is(Tags.Blocks.ORES)) return saque;
        if (!(contexto.getParamOrNull(LootContextParams.THIS_ENTITY) instanceof Player p) || p instanceof FakePlayer) return saque;
        double chance = chance(p);
        BlockPos pos = BlockPos.containing(onde);
        if (chance <= 0.0D || contexto.getRandom().nextDouble() * 100.0D >= chance || Recolocados.em(contexto.getLevel()).tem(pos)) return saque;
        ObjectArrayList<ItemStack> mais = new ObjectArrayList<>();
        for (ItemStack s : saque) {
            if (s.is(Items.ANCIENT_DEBRIS) && bloco.is(Blocks.ANCIENT_DEBRIS)) mais.add(new ItemStack(Items.NETHERITE_SCRAP));
            else if (!(s.getItem() instanceof BlockItem b) || !b.getBlock().defaultBlockState().is(Tags.Blocks.ORES)) mais.add(s.copy());      // toque suave nao rende
        }
        if (mais.isEmpty()) return saque;
        saque.addAll(mais);
        contexto.getLevel().sendParticles(ParticleTypes.WAX_ON, onde.x, onde.y, onde.z, 10, 0.35D, 0.35D, 0.35D, 0.5D);
        return saque;
    }
}
