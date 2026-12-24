package br.akujo.realm;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.world.level.levelgen.DensityFunction;

/** Envolve um parâmetro do relevo do jogo e o ajusta dentro do reino. Fora dele, ou em mundos sem reino, não muda nada. */
public record RealmDensity(DensityFunction argument, String channel) implements DensityFunction {
    public static final MapCodec<RealmDensity> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.HOLDER_HELPER_CODEC.fieldOf("argument").forGetter(RealmDensity::argument),
            Codec.STRING.fieldOf("channel").forGetter(RealmDensity::channel)).apply(i, RealmDensity::new));
    private static final KeyDispatchDataCodec<RealmDensity> KEY = KeyDispatchDataCodec.of(CODEC);

    @Override public double compute(FunctionContext c) {
        double v = argument.compute(c);
        Realm r = Realm.active();
        return r == null ? v : r.shape(channel, c.blockX(), c.blockZ(), v);
    }

    @Override public void fillArray(double[] a, ContextProvider p) { p.fillAllDirectly(a, this); }
    @Override public DensityFunction mapAll(Visitor v) { return v.apply(new RealmDensity(argument.mapAll(v), channel)); }
    @Override public double minValue() { return Math.min(-1, argument.minValue()); }
    @Override public double maxValue() { return Math.max(1, argument.maxValue()); }
    @Override public KeyDispatchDataCodec<? extends DensityFunction> codec() { return KEY; }
}
