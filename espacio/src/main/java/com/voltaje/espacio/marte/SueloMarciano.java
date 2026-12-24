package com.voltaje.espacio.marte;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.espacio.luna.SueloLunar;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El terreno de Marte: llanuras con dunas, mesetas con escalones, cañones hondos de paredes escalonadas, volcanes enormes y
 * cráteres viejos medio borrados. Con "que" se elige lo que devuelve: el terreno ("suelo", más de 0 donde hay roca), o si ese
 * sitio es de un volcán o de un cañón (de 0 a 1), que es lo que usan los biomas.
 */
public record SueloMarciano(DensityFunction.NoiseHolder colinas, DensityFunction.NoiseHolder zona, DensityFunction.NoiseHolder canones, String que) implements DensityFunction {

    public static final MapCodec<SueloMarciano> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloMarciano::colinas),
            DensityFunction.NoiseHolder.CODEC.fieldOf("zona").forGetter(SueloMarciano::zona),
            DensityFunction.NoiseHolder.CODEC.fieldOf("canones").forGetter(SueloMarciano::canones),
            Codec.STRING.optionalFieldOf("que", "suelo").forGetter(SueloMarciano::que)).apply(i, SueloMarciano::new));
    private static final KeyDispatchDataCodec<SueloMarciano> CODEC = KeyDispatchDataCodec.of(MAPA);

    private static final double[][] CRATERES = { { 340, 34, 72, 0.3, 0.15 }, { 120, 8, 22, 0.35, 0.17 } };
    public static final double BASE = 80;
    /** Los volcanes: lado de la cuadrícula, radio más pequeño y más grande, y cuántos salen. */
    private static final double LADO = 1300, CHICO = 190, GRANDE = 295, SALEN = 0.7;
    /** Lo hondo que es un cañón y el alto de cada escalón de sus paredes. */
    private static final double HONDO = 50, ESCALON = 9;

    private static final class Memoria {
        Object de;
        long trozo;
        final double[] altura = new double[256];
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), z = ctx.blockZ();
        return switch (que) {
            case "volcan" -> volcan(x, z, false) > 0 ? 1 : 0;
            case "canon" -> canon(x, z) > 0.12 ? 1 : 0;
            default -> Mth.clamp((altura(x, z) - ctx.blockY()) / 8.0, -1, 1);
        };
    }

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
        double alto = SueloLunar.suave(-0.08, 0.16, zona.getValue(x, 0, z)), loma = colinas.getValue(x * 0.5, 0, z * 0.5);
        double h = BASE + loma * Mth.lerp(alto, 6, 13) + colinas.getValue(x * 2.7 + 700, 0, z * 2.7) * 1.6;
        h += dunas(x, z, loma) * (1 - alto);
        // las mesetas suben a escalones
        double sube = alto * 34;
        h += escalones(sube, 8.5);
        for (int k = 0; k < CRATERES.length; k++)
            h += SueloLunar.crateres(CRATERES[k], semilla() + k * 7919L, x, z);
        double v = volcan(x, z, true);
        h += v;
        double c = canon(x, z);
        if (c > 0)
            // cuanto más alto el terreno, más hondo el cañón: todos acaban al mismo nivel
            h -= escalones(c * (HONDO + alto * 26), ESCALON) * (1 - Mth.clamp(v / 14, 0, 1));
        return Mth.clamp(h, 14, 296);
    }

    /** Dunas que avanzan con el viento: por un lado suben poco a poco y por el otro caen de golpe. */
    private double dunas(double x, double z, double loma) {
        double cuantas = SueloLunar.suave(-0.12, 0.25, colinas.getValue(x * 0.22 - 3000, 0, z * 0.22 + 1500));
        if (cuantas <= 0)
            return 0;
        double d = (x * 0.86 + z * 0.51) / 41 + loma * 1.4 + colinas.getValue(x * 0.9 + 400, 0, z * 0.9) * 0.7, f = d - Math.floor(d);
        double corte = f < 0.72 ? SueloLunar.suave(0, 0.72, f) : 1 - SueloLunar.suave(0.72, 1, f);
        return cuantas * 7.5 * corte;
    }

    /** Lo mismo, pero a escalones: casi llano y, de pronto, la pared. */
    private static double escalones(double h, double paso) {
        double e = Math.floor(h / paso), f = h / paso - e;
        return (e + SueloLunar.suave(0.62, 0.98, f)) * paso + (f < 0.62 ? f * 0.9 : 0.558);
    }

    /** De 0 (fuera) a 1 (el fondo). */
    private double canon(double x, double z) {
        double hay = SueloLunar.suave(-0.08, 0.12, canones.getValue(x * 0.3 + 5000, 0, z * 0.3 - 2000));
        if (hay <= 0)
            return 0;
        double cauce = Math.abs(canones.getValue(x, 0, z) + colinas.getValue(x * 1.3, 0, z * 1.3) * 0.02);
        return hay * (1 - SueloLunar.suave(0.022, 0.085, cauce));
    }

    /** Lo que sube un volcán en ese sitio (o, si no se pide la altura, 1 dentro de él). */
    private double volcan(double x, double z, boolean altura) {
        int cx = Mth.floor(x / LADO), cz = Mth.floor(z / LADO);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 977 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > SALEN)
                    continue;
                double r = Mth.lerp(SueloLunar.parte(s, 1), CHICO, GRANDE);
                double dx = x - (i + 0.25 + 0.5 * SueloLunar.parte(s, 2)) * LADO, dz = z - (j + 0.25 + 0.5 * SueloLunar.parte(s, 3)) * LADO;
                if (dx * dx + dz * dz > r * r * 1.25)
                    continue;
                // el borde no es un círculo perfecto
                double a = Math.atan2(dz, dx), d = Math.sqrt(dx * dx + dz * dz) / r * (1 + 0.05 * Math.sin(a * 5 + s % 7) + 0.03 * Math.sin(a * 11));
                if (d >= 1)
                    continue;
                if (!altura)
                    return 1;
                // un acantilado alrededor, una cuesta larga y, arriba, la caldera hundida
                double cumbre = r * 0.42, h = 16 * SueloLunar.suave(1, 0.955, d) + (cumbre - 16) * Math.pow(1 - Math.max(d, 0.17), 1.25);
                h += colinas.getValue(x * 1.8, 0, z * 1.8) * 3 * SueloLunar.suave(1, 0.9, d);
                if (d < 0.17)
                    h -= 30 * SueloLunar.suave(0.165, 0.125, d);
                return h;
            }
        return 0;
    }

    private long semilla() {
        return Double.doubleToLongBits(colinas.getValue(4321.5, 0, -876.5));
    }

    @Override
    public void fillArray(double[] datos, ContextProvider ctx) {
        ctx.fillAllDirectly(datos, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new SueloMarciano(visitor.visitNoise(colinas), visitor.visitNoise(zona), visitor.visitNoise(canones), que));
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
