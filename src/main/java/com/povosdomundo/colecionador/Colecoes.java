package com.povosdomundo.colecionador;

import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.ModEntities;
import com.povosdomundo.ferramentas.Ferramentas;
import com.povosdomundo.item.BussolaItem;
import com.povosdomundo.lugares.Lugar;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import javax.annotation.Nullable;

/** Registro do Colecionador e o caminho ate a casa dele. */
public final class Colecoes {

    /** Em celulas da grade de casas, de 40 chunks. */
    private static final int ALCANCE = 10;
    /** A casa e gerada a partir de um canto: o meio dela fica no maximo a isto. */
    private static final int PERTO = 24;

    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);

    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> VITRINE = BLOCOS.register("vitrine", VitrineBlock::new);
    public static final RegistryObject<Item> BUSSOLA = ITENS.register("bussola_colecionador", BussolaColecionadorItem::new);
    public static final RegistryObject<Item> OVO = ITENS.register("ovo_colecionador", () -> new ForgeSpawnEggItem(ModEntities.COLECIONADOR, 0x5A1030, 0xE8E4DA, new Item.Properties()));

    public static void iniciar(IEventBus modBus) {
        ITENS.register("vitrine", () -> new BlockItem(VITRINE.get(), new Item.Properties()));
        BLOCOS.register(modBus);
        ITENS.register(modBus);
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("colecionador.povosdomundo." + chave, partes);
    }

    /** A casa mais proxima, ou nulo se nao ha nenhuma ou se este nao e o mundo normal. */
    @Nullable
    public static BlockPos procurar(ServerLevel mundo, BlockPos daqui) {
        return mundo.dimension() == Level.OVERWORLD ? BussolaItem.procurar(mundo, Lugar.Tipo.COLECIONADOR, daqui, ALCANCE) : null;
    }

    /** "chave" com os blocos e a direcao ate a casa. */
    public static MutableComponent caminho(String chave, BlockPos daqui, BlockPos casa) {
        double dx = casa.getX() - daqui.getX(), dz = casa.getZ() - daqui.getZ();
        return texto(chave, (int) Math.sqrt(dx * dx + dz * dz), Component.translatable("ferramentas.povosdomundo.direcao." + Ferramentas.direcao(dx, dz)));
    }

    public static boolean chegou(BlockPos daqui, BlockPos casa) {
        return daqui.atY(0).distSqr(casa.atY(0)) <= PERTO * PERTO;
    }

    private Colecoes() {}
}
