package com.voltaje.espacio.luna;

import java.util.Arrays;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El terreno de la Luna: mares lisos y tierras altas con colinas, todo lleno de cráteres de tres tamaños, con su borde
 * levantado y, en los más grandes, el pico del centro. Vale más de 0 donde hay roca y menos donde hay vacío.
 */
public record SueloLunar(DensityFunction.NoiseHolder colinas, DensityFunction.NoiseHolder zona) implements DensityFunction {

    public static final MapCodec<SueloLunar> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloLunar::colinas),
            DensityFunction.NoiseHolder.CODEC.fieldOf("zona").forGetter(SueloLunar::zona)).apply(i, SueloLunar::new));
    private static final KeyDispatchDataCodec<SueloLunar> CODEC = KeyDispatchDataCodec.of(MAPA);

    /** Los tres tamaños de cráter: lado de la cuadrícula, radio más pequeño y más grande, cuántos salen y lo hondos que son. */
    private static final double[][] CRATERES = { { 250, 44, 88, 0.55, 0.27 }, { 92, 13, 31, 0.6, 0.3 }, { 36, 4, 10, 0.55, 0.3 } };
    public static final double BASE = 74;

    /** La altura de los 16x16 bloques del último trozo que se ha mirado: se pregunta por cada bloque de la columna. */
    private static final class Memoria {
        Object de;
        long trozo;
        final double[] altura = new double[256];
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    @Override
    public double compute(FunctionContext ctx) {
        return Mth.clamp((altura(ctx.blockX(), ctx.blockZ()) - ctx.blockY()) / 8.0, -1, 1);
    }

    /** La altura del suelo en esa columna. */
    public double altura(int x, int z) {
        Memoria m = MEMORIA.get();
        long trozo = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Object de = colinas.noise();
        if (m.de != de || m.trozo != trozo || de == null) {
            m.de = de;
            m.trozo = trozo;
            Arrays.fill(m.altura, Double.NaN);
        }
        int i = (x & 15) << 4 | z & 15;
        if (Double.isNaN(m.altura[i]))
            m.altura[i] = calcular(x, z);
        return m.altura[i];
    }

    private double calcular(double x, double z) {
        // los mares son llanos y están más bajos; las tierras altas, al revés
        double alto = suave(-0.2, 0.12, zona.getValue(x, 0, z));
        double h = BASE + alto * 13 + colinas.getValue(x * 0.6, 0, z * 0.6) * Mth.lerp(alto, 3.5, 15) + colinas.getValue(x * 3.1 + 900, 0, z * 3.1) * Mth.lerp(alto, 0.8, 2.6);
        long semilla = Double.doubleToLongBits(colinas.getValue(1234.5, 0, -987.5));
        for (int k = 0; k < CRATERES.length; k++)
            h += crateres(CRATERES[k], semilla + k * 7919L, x, z);
        return Mth.clamp(h, 24, 200);
    }

    private static double crateres(double[] c, long semilla, double x, double z) {
        double lado = c[0], suma = 0;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long h = mezcla(semilla ^ i * 341873128712L ^ j * 132897987541L);
                if (parte(h, 0) > c[3])
                    continue;
                double r = Mth.lerp(Math.pow(parte(h, 1), 1.6), c[1], c[2]);
                double dx = x - (i + 0.15 + 0.7 * parte(h, 2)) * lado, dz = z - (j + 0.15 + 0.7 * parte(h, 3)) * lado;
                double d = Math.sqrt(dx * dx + dz * dz) / r;
                if (d < 2)
                    suma += perfil(d, r, c[4]);
            }
        return suma;
    }

    /** El corte de un cráter: el cuenco, el borde levantado y lo que salpicó alrededor. */
    private static double perfil(double d, double r, double hondo) {
        double fondo = r * hondo, borde = r * 0.085;
        double b = borde * (d < 1 ? Math.exp(-Mth.square((d - 1) / 0.16)) : Math.exp(-Mth.square((d - 1) / 0.34)));
        if (d >= 1)
            return b;
        double cuenco = -fondo * (1 - Math.pow(d, 2.6));
        // el pico que queda en medio de los grandes
        if (r > 50)
            cuenco += fondo * 0.42 * Math.exp(-Mth.square(d / 0.13));
        return cuenco + b;
    }

    private static double suave(double a, double b, double v) {
        double t = Mth.clamp((v - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    private static long mezcla(long h) {
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    /** Un número de 0 a 1 sacado de esos bits. */
    private static double parte(long h, int cual) {
        return (h >>> cual * 16 & 0xFFFF) / 65535.0;
    }

    @Override
    public void fillArray(double[] datos, ContextProvider ctx) {
        ctx.fillAllDirectly(datos, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new SueloLunar(visitor.visitNoise(colinas), visitor.visitNoise(zona)));
    }

    @Override
    public double minValue() {
        return -1;
    }

    @Override
    public double maxValue() {
        return 1;
    }

    @Override
    public KeyDispatchDataCodec<? extends DensityFunction> codec() {
        return CODEC;
    }
}
