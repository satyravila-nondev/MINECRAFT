package com.povosdomundo.ferramentas;

import com.povosdomundo.ModTiers;
import com.povosdomundo.PovosDoMundo;
import com.povosdomundo.entity.Race;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Uma ferramenta de cada povo. Quem faz amizade aprende a montar a dele. */
public final class Ferramentas {

    private static final DeferredRegister<Block> BLOCOS = DeferredRegister.create(ForgeRegistries.BLOCKS, PovosDoMundo.MOD_ID);
    public static final DeferredRegister<Item> ITENS = DeferredRegister.create(ForgeRegistries.ITEMS, PovosDoMundo.MOD_ID);
    private static final DeferredRegister<RecipeSerializer<?>> RECEITAS = DeferredRegister.create(ForgeRegistries.RECIPE_SERIALIZERS, PovosDoMundo.MOD_ID);

    public static final RegistryObject<Block> TREPADEIRA = BLOCOS.register("trepadeira", TrepadeiraBlock::new);
    public static final RegistryObject<Block> COVA = BLOCOS.register("cova", CovaBlock::new);

    public static final RegistryObject<Item> BONECO = ITENS.register("boneco_sucata", BonecoItem::new);
    public static final RegistryObject<Item> PICARETA = ITENS.register("picareta_eco", () -> new PicaretaEcoItem(ModTiers.KOBOLD, 2, -2.8F, new Item.Properties()));
    public static final RegistryObject<Item> ARPAO = ITENS.register("arpao_corda", () -> new ArpaoItem(new Item.Properties().durability(300)));
    public static final RegistryObject<Item> MARRETA = ITENS.register("marreta_tunel", () -> new MarretaItem(ModTiers.ANAO, 6, -3.2F, new Item.Properties().durability(3300)));
    public static final RegistryObject<Item> SEMENTE = ITENS.register("semente_trepadeira", SementeItem::new);
    public static final RegistryObject<Item> BOLEADEIRA = ITENS.register("boleadeira", BoleadeiraItem::new);
    public static final RegistryObject<Item> PA = ITENS.register("pa_coveiro", () -> new PaCoveiroItem(ModTiers.MORTO, 3.5F, -3.0F, new Item.Properties()));
    public static final RegistryObject<Item> ARPEU = ITENS.register("arpeu_prisma", () -> new ArpeuItem(new Item.Properties().durability(500).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> MAPA = ITENS.register("mapa_charada", MapaCharadaItem::new);

    public static final RegistryObject<RecipeSerializer<ReceitaEnsinada>> ENSINADA = RECEITAS.register("ensinada", ReceitaEnsinada.Leitor::new);

    public static Item de(Race povo) {
        return (switch (povo) {
            case GOBLIN -> BONECO;
            case KOBOLD -> PICARETA;
            case LIZARDFOLK -> ARPAO;
            case ANAO -> MARRETA;
            case ELFO -> SEMENTE;
            case ORC -> BOLEADEIRA;
            case MORTO -> PA;
            case EXILADO -> ARPEU;
        }).get();
    }

    public static MutableComponent texto(String chave, Object... partes) {
        return Component.translatable("ferramentas.povosdomundo." + chave, partes);
    }

    /** Uma das oito direcoes, para os textos: n, ne, l, se, s, so, o, no. O sul do jogo e o z crescente. */
    public static String direcao(double dx, double dz) {
        String[] nomes = {"l", "se", "s", "so", "o", "no", "n", "ne"};
        return nomes[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0D)), 8)];
    }

    public static void iniciar(IEventBus modBus) {
        BLOCOS.register(modBus);
        ITENS.register(modBus);
        RECEITAS.register(modBus);
    }

    private Ferramentas() {}
}
