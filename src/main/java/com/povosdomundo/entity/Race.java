package com.povosdomundo.entity;

import com.povosdomundo.cartas.CartaItem;
import com.povosdomundo.cartas.Cartas;
import com.povosdomundo.cartas.NivelCarta;
import com.povosdomundo.cartas.TipoCarta;
import com.povosdomundo.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;

/**
 * Racas dos povos. Trocas PROVISORIAS (validar balanceamento):
 * cada raca compra um material tipico e vende materiais da propria cultura.
 */
public enum Race implements net.minecraft.util.StringRepresentable {
    GOBLIN,
    KOBOLD,
    LIZARDFOLK,
    ANAO,
    ELFO,
    ORC,
    MORTO,
    EXILADO;

    @Override
    public String getSerializedName() {
        return name().toLowerCase(java.util.Locale.ROOT);
    }

    /** Ataca jogadores e os outros povos sem ser provocado. */
    public boolean hostil() {
        return this == MORTO;
    }

    public void addTrades(MerchantOffers offers) {
        trocasDoJogo(offers);
        vendasDoPovo(offers);
    }

    private void trocasDoJogo(MerchantOffers offers) {
        switch (this) {
            case GOBLIN -> {
                offers.add(buy(new ItemStack(Items.ROTTEN_FLESH, 12), 1));
                offers.add(sell(2, new ItemStack(Items.ARROW, 8)));
                offers.add(sell(3, new ItemStack(Items.LEATHER, 4)));
            }
            case KOBOLD -> {
                offers.add(buy(new ItemStack(Items.COAL, 12), 1));
                offers.add(sell(2, new ItemStack(Items.AMETHYST_SHARD, 4)));
                offers.add(sell(4, new ItemStack(Items.COPPER_INGOT, 8)));
                offers.add(sell(10, carta(TipoCarta.RATAZANA)));
            }
            case LIZARDFOLK -> {
                offers.add(buy(new ItemStack(Items.COD, 6), 1));
                offers.add(sell(2, new ItemStack(Items.SLIME_BALL, 4)));
                offers.add(sell(1, new ItemStack(Items.LILY_PAD, 3)));
            }
            case ANAO -> {
                offers.add(buy(new ItemStack(Items.IRON_INGOT, 4), 1));
                offers.add(sell(4, new ItemStack(Items.GOLD_INGOT, 2)));
                offers.add(sell(12, new ItemStack(Items.DIAMOND, 1)));
                offers.add(sell(10, carta(TipoCarta.ESCORPIAO)));
            }
            case ELFO -> {
                offers.add(buy(new ItemStack(Items.SWEET_BERRIES, 12), 1));
                offers.add(sell(3, new ItemStack(Items.ARROW, 16)));
                offers.add(sell(2, new ItemStack(Items.FEATHER, 6)));
            }
            case ORC -> {
                offers.add(buy(new ItemStack(Items.PORKCHOP, 6), 1));
                offers.add(sell(2, new ItemStack(Items.LEATHER, 6)));
                offers.add(sell(1, new ItemStack(Items.BONE, 8)));
                offers.add(sell(3, new ItemStack(Items.QUARTZ, 8)));
            }
            case MORTO -> {
                offers.add(buy(new ItemStack(Items.ROTTEN_FLESH, 16), 1));
                offers.add(sell(1, new ItemStack(Items.BONE_MEAL, 12)));
                offers.add(sell(2, new ItemStack(Items.SOUL_SAND, 6)));
                offers.add(sell(6, new ItemStack(Items.EXPERIENCE_BOTTLE, 3)));
                offers.add(sell(10, new ItemStack(com.povosdomundo.ferramentas.Ferramentas.MAPA.get())));
            }
            case EXILADO -> {
                offers.add(buy(new ItemStack(Items.AMETHYST_SHARD, 8), 1));
                offers.add(sell(2, new ItemStack(Items.GLOWSTONE_DUST, 8)));
                offers.add(sell(4, new ItemStack(Items.END_ROD, 4)));
                offers.add(sell(10, new ItemStack(Items.ENDER_PEARL, 2)));
            }
        }
    }

    private static ItemStack carta(TipoCarta tipo) {
        return new ItemStack(Cartas.item(tipo, NivelCarta.COMUM));
    }

    /** Morador de antes das cartas de mina: falta a carta na lista dele. */
    public boolean faltaCarta(MerchantOffers offers) {
        return (this == KOBOLD || this == ANAO) && offers.stream().noneMatch(o -> o.getResult().getItem() instanceof CartaItem);
    }

    /** O material do povo e a bussola do povo seguinte na jornada. */
    private void vendasDoPovo(MerchantOffers offers) {
        offers.add(sell(3, new ItemStack(ModItems.MATERIAIS.get(this).get())));
        offers.add(sell(8, new ItemStack(ModItems.BUSSOLAS.get(values()[(ordinal() + 1) % values().length]).get())));
    }

    /** O jogador entrega o item e recebe dobroes. Poucas vezes por dia, para que fazenda nenhuma vire dinheiro. */
    private static MerchantOffer buy(ItemStack cost, int dobroes) {
        return new MerchantOffer(cost, com.povosdomundo.moeda.Moedas.dobroes(dobroes), com.povosdomundo.moeda.MoedaConfig.COMPRAS_DIA.get(), 2, 0.05F);
    }

    /** O jogador paga dobroes e recebe o item. */
    private static MerchantOffer sell(int dobroes, ItemStack result) {
        return new MerchantOffer(com.povosdomundo.moeda.Moedas.dobroes(dobroes), result, 8, 3, 0.05F);
    }
}
