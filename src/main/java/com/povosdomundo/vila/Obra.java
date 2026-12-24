package com.povosdomundo.vila;

import com.povosdomundo.entity.Race;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Uma construcao da vila: o lugar, o que ja foi entregue e quanto o construtor ja fez. */
public final class Obra {

    public final Construcao oque;
    public final BlockPos canto;
    public final int giro;
    /** Itens de cada material: o que precisa e o que ja veio. */
    public final int[] precisa, tem;
    /** O que foi entregue, para devolver se desistirem antes do comeco. */
    final Map<Item, Integer> entregues = new LinkedHashMap<>();
    int pago;
    int passo;
    boolean pronta;
    /** Quem mora aqui, se for casa e ja tiver alguem. */
    @Nullable
    UUID morador;
    @Nullable
    Race povoDoMorador;
    /** Nulo em quem chegou antes de os moradores terem nome, ate alguem precisar dele. */
    @Nullable
    String nomeDoMorador;

    Obra(Construcao oque, BlockPos canto, int giro, int[] precisa, int pago) {
        this.oque = oque;
        this.canto = canto.immutable();
        this.giro = giro & 3;
        this.precisa = precisa;
        this.tem = new int[precisa.length];
        this.pago = pago;
    }

    public Planta planta() {
        return Planta.de(oque, giro);
    }

    public BoundingBox caixa() {
        return planta().caixa(canto);
    }

    public boolean pronta() {
        return pronta;
    }

    @Nullable
    public Race povoDoMorador() {
        return morador == null ? null : povoDoMorador;
    }

    public boolean completa() {
        for (int i = 0; i < precisa.length; i++) if (tem[i] < precisa[i]) return false;
        return true;
    }

    /** Limpar o terreno e firmar a base contam pouco; o resto e o predio. */
    public int porcento() {
        if (pronta) return 100;
        Planta p = planta();
        int antes = Construtor.limpeza(p) + Construtor.base(p);
        return passo < antes ? passo * 8 / antes : 8 + (passo - antes) * 91 / Math.max(1, p.blocos.size());
    }

    CompoundTag gravar() {
        CompoundTag t = new CompoundTag();
        t.putString("Oque", oque.id());
        t.put("Canto", NbtUtils.writeBlockPos(canto));
        t.putInt("Giro", giro);
        t.putIntArray("Precisa", precisa);
        t.putIntArray("Tem", tem);
        t.putInt("Pago", pago);
        t.putInt("Passo", passo);
        t.putBoolean("Pronta", pronta);
        if (morador != null && povoDoMorador != null) {
            t.putUUID("Morador", morador);
            t.putString("PovoDoMorador", povoDoMorador.name());
            if (nomeDoMorador != null) t.putString("NomeDoMorador", nomeDoMorador);
        }
        CompoundTag itens = new CompoundTag();
        entregues.forEach((i, n) -> itens.putInt(BuiltInRegistries.ITEM.getKey(i).toString(), n));
        t.put("Entregues", itens);
        return t;
    }

    static Obra ler(CompoundTag t) {
        int[] precisa = java.util.Arrays.copyOf(t.getIntArray("Precisa"), Material.values().length), tem = t.getIntArray("Tem");
        Obra o = new Obra(Construcao.valueOf(t.getString("Oque").toUpperCase(java.util.Locale.ROOT)), NbtUtils.readBlockPos(t.getCompound("Canto")), t.getInt("Giro"), precisa, t.getInt("Pago"));
        System.arraycopy(tem, 0, o.tem, 0, Math.min(tem.length, o.tem.length));
        o.passo = t.getInt("Passo");
        o.pronta = t.getBoolean("Pronta");
        if (t.hasUUID("Morador")) {
            o.morador = t.getUUID("Morador");
            o.povoDoMorador = Race.valueOf(t.getString("PovoDoMorador"));
            if (t.contains("NomeDoMorador")) o.nomeDoMorador = t.getString("NomeDoMorador");
        }
        CompoundTag itens = t.getCompound("Entregues");
        for (String k : itens.getAllKeys()) o.entregues.put(BuiltInRegistries.ITEM.get(new ResourceLocation(k)), itens.getInt(k));
        return o;
    }
}
