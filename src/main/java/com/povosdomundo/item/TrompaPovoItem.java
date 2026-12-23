package com.povosdomundo.item;

import com.povosdomundo.entity.Race;
import com.povosdomundo.entity.RaceWarrior;
import com.povosdomundo.reputacao.Companheiros;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;

/** So os aliados compram. Chama um guerreiro do povo para andar com o jogador; agachado, ele e dispensado. */
public class TrompaPovoItem extends Item {

    private static final int ESPERA = 60;

    private final Race povo;

    public TrompaPovoItem(Race povo) {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
        this.povo = povo;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player quem, InteractionHand mao) {
        ItemStack trompa = quem.getItemInHand(mao);
        if (!(quem instanceof ServerPlayer p)) return InteractionResultHolder.success(trompa);
        p.getCooldowns().addCooldown(this, ESPERA);
        RaceWarrior atual = Companheiros.de(p);
        if (p.isSecondaryUseActive() && atual != null) {
            Companheiros.dispensar(atual);
            return InteractionResultHolder.consume(trompa);
        }
        return Companheiros.chamar(p, povo) ? InteractionResultHolder.consume(trompa) : InteractionResultHolder.fail(trompa);
    }
}
