package com.voltaje.espacio.asteroides;

import java.util.ArrayList;
import java.util.List;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.espacio.luna.SueloLunar;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El cinturón de asteroides: vacío con rocas sueltas. Cada una es una patata con bultos y cráteres, de tres clases: de carbono, de metal o
 * de hielo. Hay muchas pequeñas y, muy separadas, unas pocas enormes con algo valioso en el centro. "que" elige lo que se calcula: el
 * terreno, o la clase de la más cercana (de ahí salen los biomas).
 */
public record SueloAsteroides(DensityFunction.NoiseHolder colinas, String que) implements DensityFunction {

    public static final MapCodec<SueloAsteroides> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloAsteroides::colinas),
            Codec.STRING.optionalFieldOf("que", "suelo").forGetter(SueloAsteroides::que)).apply(i, SueloAsteroides::new));
    private static final KeyDispatchDataCodec<SueloAsteroides> CODEC = KeyDispatchDataCodec.of(MAPA);

    /** Las clases, que son también los biomas. */
    public static final int CARBONO = -1, METAL = 0, HIELO = 1;
    /** El plano del cinturón: por aquí es por donde más hay. */
    public static final double MEDIO = 160;
    /** A partir de este radio tienen corazón. */
    public static final double GRANDE = 22;
    private static final double LADO = 44, LADO_GRANDE = 176;

    /** Un asteroide: dónde está su centro, su radio, lo aplastado que está y su semilla. */
    public record Roca(double x, double y, double z, double r, double ex, double ey, double ez, double giro, int clase, long semilla) {

        /** Lo más lejos del centro a lo que puede llegar. */
        double tope() {
            return r * 1.7;
        }
    }

    private static final class Memoria {
        Object de;
        long trozo;
        List<Roca> rocas = List.of();
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), y = ctx.blockY(), z = ctx.blockZ();
        Memoria m = MEMORIA.get();
        long trozo = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Object de = colinas.noise();
        if (m.de != de || m.trozo != trozo || de == null) {
            m.de = de;
            m.trozo = trozo;
            m.rocas = cerca(x >> 4, z >> 4);
        }
        if (que.equals("clase")) {
            double mejor = 1e9;
            int clase = CARBONO;
            for (Roca a : m.rocas) {
                double d = Math.sqrt(Mth.square(x - a.x) + Mth.square(y - a.y) + Mth.square(z - a.z)) - a.r;
                if (d < mejor) {
                    mejor = d;
                    clase = a.clase;
                }
            }
            return clase;
        }
        double mas = -1;
        for (Roca a : m.rocas) {
            double dy = y - a.y, tope = a.tope();
            if (Math.abs(dy) > tope)
                continue;
            double dx = x - a.x, dz = z - a.z, d2 = dx * dx + dy * dy + dz * dz;
            if (d2 > tope * tope)
                continue;
            if (d2 < a.r * a.r * 0.16)
                return 1;
            mas = Math.max(mas, dentro(a, dx, dy, dz) / 6);
        }
        return Mth.clamp(mas, -1, 1);
    }

    /** Los bloques que hay hasta la superficie de ese asteroide: más de cero, dentro. */
    private double dentro(Roca a, double dx, double dy, double dz) {
        double c = Math.cos(a.giro), s = Math.sin(a.giro), x = (dx * c + dz * s) / a.ex, y = dy / a.ey, z = (dz * c - dx * s) / a.ez;
        double d = Math.sqrt(x * x + y * y + z * z);
        if (d < 1e-3)
            return a.r;
        double ux = x / d, uy = y / d, uz = z / d, mueve = (a.semilla & 1023) * 37;
        // bultos grandes y, encima, rugosidad
        double r = a.r * (1 + 0.24 * colinas.getValue(ux * 34 + mueve, uy * 34, uz * 34) + 0.05 * colinas.getValue(ux * 130, uy * 130 + mueve, uz * 130));
        int n = 3 + (int) (a.r / 5);
        for (int k = 0; k < n; k++) {
            long q = SueloLunar.mezcla(a.semilla + 1000 + k);
            double alto = SueloLunar.parte(q, 0) * 2 - 1, vuelta = SueloLunar.parte(q, 1) * Math.PI * 2, plano = Math.sqrt(1 - alto * alto);
            double cos = ux * plano * Math.cos(vuelta) + uy * alto + uz * plano * Math.sin(vuelta), ancho = 0.18 + 0.42 * Mth.square(SueloLunar.parte(q, 2));
            if (cos < Math.cos(ancho * 1.35))
                continue;
            double t = Math.acos(Math.min(1, cos)) / ancho;
            // el cuenco, y su borde levantado
            r += a.r * ancho * (t < 1 ? -0.42 * (1 - t * t) + 0.07 * t * t : 0.07 * (1.35 - t) / 0.35);
        }
        return r - d;
    }

    /** Los que tocan ese trozo del mundo (o pasan cerca). */
    public List<Roca> cerca(int trozoX, int trozoZ) {
        List<Roca> l = new ArrayList<>();
        double x0 = trozoX * 16 - 24, x1 = x0 + 64, z0 = trozoZ * 16 - 24, z1 = z0 + 64;
        // el del puesto minero, siempre el mismo y siempre ahí
        poner(l, new Roca(0, Asteroides.PUESTO.getY() - 27, 0, 23, 1.05, 0.85, 1, 0.6, METAL, 4242), x0, x1, z0, z1);
        long sem = Double.doubleToLongBits(colinas.getValue(2345.5, 0, -765.5));
        double margen = LADO_GRANDE / 2;
        for (int i = Mth.floor((x0 - margen) / LADO_GRANDE); i <= Mth.floor((x1 + margen) / LADO_GRANDE); i++)
            for (int k = Mth.floor((z0 - margen) / LADO_GRANDE); k <= Mth.floor((z1 + margen) / LADO_GRANDE); k++) {
                long s = SueloLunar.mezcla(sem + 5 ^ i * 341873128712L ^ k * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.7)
                    continue;
                long q = SueloLunar.mezcla(s + 1);
                double r = 24 + 20 * SueloLunar.parte(q, 0) * SueloLunar.parte(q, 0);
                double x = (i + 0.3 + 0.4 * SueloLunar.parte(s, 1)) * LADO_GRANDE, z = (k + 0.3 + 0.4 * SueloLunar.parte(s, 2)) * LADO_GRANDE;
                if (x * x + z * z > 105 * 105)
                    poner(l, hacer(x, MEDIO + (SueloLunar.parte(s, 3) - 0.5) * 130, z, r, q), x0, x1, z0, z1);
            }
        margen = LADO / 2;
        for (int i = Mth.floor((x0 - margen) / LADO); i <= Mth.floor((x1 + margen) / LADO); i++)
            for (int k = Mth.floor((z0 - margen) / LADO); k <= Mth.floor((z1 + margen) / LADO); k++)
                for (int j = 0; j < 7; j++) {
                    long s = SueloLunar.mezcla(sem + 9 + j * 7919L ^ i * 341873128712L ^ k * 132897987541L);
                    double y = (j + 0.25 + 0.5 * SueloLunar.parte(s, 3)) * LADO + 6;
                    if (SueloLunar.parte(s, 0) > 0.42 * Math.exp(-Mth.square((y - MEDIO) / 85)))
                        continue;
                    long q = SueloLunar.mezcla(s + 1);
                    double r = 3 + 8.5 * SueloLunar.parte(q, 0) * SueloLunar.parte(q, 0);
                    double x = (i + 0.25 + 0.5 * SueloLunar.parte(s, 1)) * LADO, z = (k + 0.25 + 0.5 * SueloLunar.parte(s, 2)) * LADO;
                    if (x * x + z * z > 52 * 52)
                        poner(l, hacer(x, y, z, r, q), x0, x1, z0, z1);
                }
        return l;
    }

    private static Roca hacer(double x, double y, double z, double r, long q) {
        long t = SueloLunar.mezcla(q + 3);
        double c = SueloLunar.parte(q, 1);
        return new Roca(x, y, z, r, 0.8 + 0.4 * SueloLunar.parte(q, 2), 0.7 + 0.3 * SueloLunar.parte(q, 3), 0.75 + 0.3 * SueloLunar.parte(t, 0), SueloLunar.parte(t, 1) * Math.PI,
                c < 0.44 ? CARBONO : c < 0.76 ? METAL : HIELO, t);
    }

    private static void poner(List<Roca> l, Roca a, double x0, double x1, double z0, double z1) {
        double t = a.tope();
        if (a.x + t > x0 && a.x - t < x1 && a.z + t > z0 && a.z - t < z1)
            l.add(a);
    }

    @Override
    public void fillArray(double[] datos, ContextProvider ctx) {
        ctx.fillAllDirectly(datos, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new SueloAsteroides(visitor.visitNoise(colinas), que));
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
