package com.voltaje.espacio.europa;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.espacio.luna.SueloLunar;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El terreno de Europa. Arriba, una corteza de hielo de unos 30 bloques, con llanuras, largas grietas de doble borde (algunas abiertas
 * hasta el agua) y zonas de caos, donde el hielo se ha roto en placas torcidas. Debajo, el océano, con agujas de hielo que cuelgan del
 * techo, y al fondo roca con montañas y fosas. Con "que" se elige lo que devuelve: el terreno ("suelo", más de 0 donde no hay agua ni
 * aire), si es zona de caos ("caos") o si está por debajo del hielo ("hondo"), que es lo que usan los biomas.
 */
public record SueloEuropa(DensityFunction.NoiseHolder colinas, DensityFunction.NoiseHolder zona, DensityFunction.NoiseHolder grietas, String que) implements DensityFunction {

    public static final MapCodec<SueloEuropa> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloEuropa::colinas),
            DensityFunction.NoiseHolder.CODEC.fieldOf("zona").forGetter(SueloEuropa::zona),
            DensityFunction.NoiseHolder.CODEC.fieldOf("grietas").forGetter(SueloEuropa::grietas),
            Codec.STRING.optionalFieldOf("que", "suelo").forGetter(SueloEuropa::que)).apply(i, SueloEuropa::new));
    private static final KeyDispatchDataCodec<SueloEuropa> CODEC = KeyDispatchDataCodec.of(MAPA);

    /** La altura de las llanuras, y la del fondo del mar. */
    public static final double LLANO = 164, FONDO = 46;
    /** El ancho de una grieta, en unidades de su ruido. */
    public static final double ANCHO = 0.03;

    private static final class Memoria {
        Object de;
        long trozo;
        final double[] arriba = new double[256], abajo = new double[256], fondo = new double[256];
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), y = ctx.blockY(), z = ctx.blockZ();
        if (que.equals("hondo"))
            return y < Europa.HIELO - 2 ? 1 : 0;
        if (que.equals("caos"))
            return caos(x, z) > 0.5 ? 1 : 0;
        Memoria m = MEMORIA.get();
        long trozo = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Object de = colinas.noise();
        if (m.de != de || m.trozo != trozo || de == null) {
            m.de = de;
            m.trozo = trozo;
            Arrays.fill(m.arriba, Double.NaN);
        }
        int i = (x & 15) << 4 | z & 15;
        if (Double.isNaN(m.arriba[i]))
            calcular(x, z, m, i);
        double hielo = Math.min(m.arriba[i] - y, y - m.abajo[i]);
        return Mth.clamp(Math.max(hielo, m.fondo[i] - y) / 8, -1, 1);
    }

    private void calcular(double x, double z, Memoria m, int i) {
        double c = caos(x, z), h = LLANO + colinas.getValue(x * 0.45, 0, z * 0.45) * 11 + colinas.getValue(x * 2.9 + 500, 0, z * 2.9) * 1.3;
        double bajo = Europa.HIELO + colinas.getValue(x * 0.8 - 4000, 0, z * 0.8) * 7;
        // las grietas: dos bordes levantados y un surco en medio. Donde "abierta" manda, el surco llega hasta el agua
        double g = grietas.getValue(x, 0, z), h1 = borde(g), h2 = borde(grietas.getValue(x * 1.9 + 7000, 0, z * 1.9 - 3000)) * 0.6,
                h3 = borde(grietas.getValue(x * 3.3 - 11000, 0, z * 3.3 + 5000)) * 0.3;
        h += Math.max(h1, Math.max(h2, h3)) * 6.5 * (1 - c) - surco(g) * 6 * (1 - c);
        double abierta = SueloLunar.suave(0.02, 0.10, zona.getValue(x * 2.3 + 1300, 0, z * 2.3)) * surco(g) * (1 - c);
        if (c > 0) {
            double[] p = placa(x, z);
            // las placas salen a alturas distintas y torcidas; entre ellas queda agua helada a medias
            h = Mth.lerp(c, h, p[1] < 0.9 ? Europa.MAR - 1 + p[1] * 2 : h - 6 + p[0]);
            if (p[1] < 0.35 && c > 0.8)
                abierta = 1;
        }
        // agujas de hielo que cuelgan del techo
        bajo -= agujas(x, z);
        if (abierta > 0.3) {
            h = 0;
            bajo = 400;
        }
        double monte = colinas.getValue(x * 0.3 + 9000, 0, z * 0.3), f = FONDO + monte * 46 + colinas.getValue(x * 1.6 - 800, 0, z * 1.6) * 7 + montana(x, z);
        double fosa = Math.abs(zona.getValue(x * 1.2 - 6000, 0, z * 1.2 + 2500));
        f -= 34 * (1 - SueloLunar.suave(0.012, 0.06, fosa)) * SueloLunar.suave(-0.1, 0.1, colinas.getValue(x * 0.2, 0, z * 0.2 + 7000));
        m.arriba[i] = Math.min(h, 215);
        m.abajo[i] = abierta > 0.3 ? bajo : Math.max(bajo, 113);
        m.fondo[i] = Mth.clamp(f, 9, 109);
    }

    /** De 0 (hielo liso) a 1 (hielo roto en placas). */
    private double caos(double x, double z) {
        return SueloLunar.suave(0.10, 0.17, zona.getValue(x, 0, z));
    }

    private static double borde(double g) {
        double d = Math.abs(g) / ANCHO;
        return d > 1 ? 0 : Math.sin(Math.PI * SueloLunar.suave(0.16, 1, d));
    }

    private static double surco(double g) {
        return 1 - SueloLunar.suave(0.10, 0.34, Math.abs(g) / ANCHO);
    }

    /** La placa de hielo que toca aquí: lo que sube (con su inclinación) y lo lejos que está el borde, en bloques. */
    private double[] placa(double x, double z) {
        double lado = 23, cerca = 1e9, segunda = 1e9, alto = 0;
        x += colinas.getValue(x * 3, 0, z * 3) * 5;
        z += colinas.getValue(x * 3 + 300, 0, z * 3) * 5;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 31 ^ i * 341873128712L ^ j * 132897987541L);
                double dx = x - (i + 0.15 + 0.7 * SueloLunar.parte(s, 0)) * lado, dz = z - (j + 0.15 + 0.7 * SueloLunar.parte(s, 1)) * lado, d = Math.sqrt(dx * dx + dz * dz);
                if (d < cerca) {
                    segunda = cerca;
                    cerca = d;
                    double a = SueloLunar.parte(s, 2) * Math.PI * 2, k = 0.05 + 0.42 * Math.pow(SueloLunar.parte(s, 3), 2);
                    alto = SueloLunar.parte(s, 3) * 9 + (dx * Math.cos(a) + dz * Math.sin(a)) * k;
                } else if (d < segunda)
                    segunda = d;
            }
        return new double[] { alto, (segunda - cerca) / 2 };
    }

    private double agujas(double x, double z) {
        double lado = 9, mas = 0;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 77 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.45)
                    continue;
                double r = 1.6 + 2.6 * SueloLunar.parte(s, 1), dx = x - (i + 0.2 + 0.6 * SueloLunar.parte(s, 2)) * lado, dz = z - (j + 0.2 + 0.6 * SueloLunar.parte(s, 3)) * lado;
                double d = Math.sqrt(dx * dx + dz * dz) / r;
                if (d < 1)
                    mas = Math.max(mas, Math.pow(1 - d, 1.4) * r * (2.5 + 3.4 * SueloLunar.parte(s, 1)));
            }
        return mas;
    }

    /** Montañas submarinas: volcanes apagados que casi llegan al hielo. */
    private double montana(double x, double z) {
        double lado = 320;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        double mas = 0;
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 113 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.6)
                    continue;
                double r = Mth.lerp(SueloLunar.parte(s, 1), 55, 100), dx = x - (i + 0.2 + 0.6 * SueloLunar.parte(s, 2)) * lado, dz = z - (j + 0.2 + 0.6 * SueloLunar.parte(s, 3)) * lado;
                double d = Math.sqrt(dx * dx + dz * dz) / r;
                if (d >= 1)
                    continue;
                double h = r * 0.62 * Math.pow(1 - Math.max(d, 0.13), 1.4);
                if (d < 0.13)
                    h -= 12 * SueloLunar.suave(0.13, 0.08, d);
                mas = Math.max(mas, h);
            }
        return mas;
    }

    private long semilla() {
        return Double.doubleToLongBits(colinas.getValue(2345.5, 0, -765.5));
    }

    @Override
    public void fillArray(double[] datos, ContextProvider ctx) {
        ctx.fillAllDirectly(datos, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new SueloEuropa(visitor.visitNoise(colinas), visitor.visitNoise(zona), visitor.visitNoise(grietas), que));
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
