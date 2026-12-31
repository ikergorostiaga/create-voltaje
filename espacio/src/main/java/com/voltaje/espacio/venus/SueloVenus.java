package com.voltaje.espacio.venus;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.espacio.luna.SueloLunar;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El terreno de Venus: llanuras de basalto con ríos de lava, volcanes anchos con una chimenea que baja hasta la lava, anillos de montes
 * (las coronas), tortitas de lava seca y tierras altas arrugadas, con la cumbre blanca de escarcha de metal. Con "que" se elige lo que
 * devuelve: el terreno ("suelo"), si es tierra alta ("alto") o si es un volcán ("volcan"), que es lo que usan los biomas.
 */
public record SueloVenus(DensityFunction.NoiseHolder colinas, DensityFunction.NoiseHolder zona, DensityFunction.NoiseHolder grietas, String que) implements DensityFunction {

    public static final MapCodec<SueloVenus> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloVenus::colinas),
            DensityFunction.NoiseHolder.CODEC.fieldOf("zona").forGetter(SueloVenus::zona),
            DensityFunction.NoiseHolder.CODEC.fieldOf("grietas").forGetter(SueloVenus::grietas),
            Codec.STRING.optionalFieldOf("que", "suelo").forGetter(SueloVenus::que)).apply(i, SueloVenus::new));
    private static final KeyDispatchDataCodec<SueloVenus> CODEC = KeyDispatchDataCodec.of(MAPA);

    /** La altura de las llanuras. */
    public static final double LLANO = 62;

    private static final class Memoria {
        Object de;
        long trozo;
        final double[] alto = new double[256];
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), y = ctx.blockY(), z = ctx.blockZ();
        if (que.equals("alto"))
            return altas(x, z) > 0.45 ? 1 : 0;
        if (que.equals("volcan"))
            return volcan(x, z)[1] > 0.5 ? 1 : 0;
        Memoria m = MEMORIA.get();
        long trozo = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Object de = colinas.noise();
        if (m.de != de || m.trozo != trozo || de == null) {
            m.de = de;
            m.trozo = trozo;
            Arrays.fill(m.alto, Double.NaN);
        }
        int i = (x & 15) << 4 | z & 15;
        if (Double.isNaN(m.alto[i]))
            m.alto[i] = altura(x, z);
        return Mth.clamp((m.alto[i] - y) / 8, -1, 1);
    }

    private double altura(double x, double z) {
        double a = altas(x, z), c = colinas.getValue(x * 0.4, 0, z * 0.4), fino = colinas.getValue(x * 2.6 + 500, 0, z * 2.6);
        double h = LLANO + c * 11 + fino * 1.6;
        // las tierras altas: crestas que se cruzan en dos direcciones, como una tela arrugada
        if (a > 0) {
            double r1 = 1 - Math.abs(colinas.getValue(x * 0.62 + z * 0.25, 0, z * 0.62 - x * 0.25 + 3000)) * 2.1, r2 = 1 - Math.abs(colinas.getValue(x * 1.15 - 8000, 0, z * 1.15)) * 2.2;
            double cresta = Math.max(0, r1) * 34 + Math.max(0, r2) * 15;
            h += a * (16 + cresta);
        }
        double[] v = volcan(x, z);
        h += v[0] * (1 - 0.6 * a);
        h += corona(x, z) * (1 - a) * (1 - v[1]) + tortita(x, z) * (1 - a) * (1 - v[1]);
        // los ríos de lava: serpentean por las llanuras, con la orilla un poco levantada
        double g = Math.abs(grietas.getValue(x * 1.25, 0, z * 1.25)), abre = SueloLunar.suave(-0.12, 0.06, zona.getValue(x * 1.7 - 900, 0, z * 1.7 + 4100)) * (1 - a) * (1 - v[1]);
        double cauce = (1 - SueloLunar.suave(0.010, 0.022, g)) * abre;
        h += Math.max(0, SueloLunar.suave(0.060, 0.026, g) - cauce) * 2.4 * abre;
        h = Mth.lerp(cauce, h, 38);
        // dentro de la chimenea del volcán no hay suelo hasta la lava
        if (v[2] > 0)
            h = Mth.lerp(v[2], h, 34);
        return Mth.clamp(h, 12, 152);
    }

    /** De 0 (llanura) a 1 (tierras altas). */
    private double altas(double x, double z) {
        return SueloLunar.suave(0.07, 0.20, zona.getValue(x * 0.8, 0, z * 0.8));
    }

    /** El volcán que toca aquí: lo que sube, si está en él (de 0 a 1) y si es su chimenea (de 0 a 1). */
    private double[] volcan(double x, double z) {
        double lado = 430;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        double sube = 0, dentro = 0, hueco = 0;
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 211 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.7)
                    continue;
                double r = Mth.lerp(SueloLunar.parte(s, 1), 80, 135), dx = x - (i + 0.32 + 0.36 * SueloLunar.parte(s, 2)) * lado, dz = z - (j + 0.32 + 0.36 * SueloLunar.parte(s, 3)) * lado;
                double b = Math.sqrt(dx * dx + dz * dz);
                b += colinas.getValue(x * 1.4 + 900, 0, z * 1.4) * 7;
                double d = b / r;
                if (d >= 1)
                    continue;
                // surcos de lava seca que bajan por la ladera
                double surco = Math.abs(Math.sin(Math.atan2(dz, dx) * 5 + b * 0.02)) * 3 * SueloLunar.suave(0.95, 0.5, d);
                double h = r * 0.56 * Math.pow(1 - Math.max(d, 0.16), 1.7) - surco * SueloLunar.suave(0.12, 0.3, d);
                sube = Math.max(sube, h);
                dentro = Math.max(dentro, SueloLunar.suave(0.95, 0.75, d));
                hueco = Math.max(hueco, SueloLunar.suave(0.155, 0.115, d));
            }
        return new double[] { sube, dentro, hueco };
    }

    /** Las coronas: un anillo de montes con el centro hundido. */
    private double corona(double x, double z) {
        double lado = 310, mas = 0;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 389 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.55)
                    continue;
                double r = Mth.lerp(SueloLunar.parte(s, 1), 34, 72), dx = x - (i + 0.25 + 0.5 * SueloLunar.parte(s, 2)) * lado, dz = z - (j + 0.25 + 0.5 * SueloLunar.parte(s, 3)) * lado;
                double d = (Math.sqrt(dx * dx + dz * dz) + colinas.getValue(x + 1700, 0, z) * 8) / r;
                if (d > 1.45)
                    continue;
                double borde = Math.exp(-Mth.square((d - 1) / 0.16)) * 13, doble = Math.exp(-Mth.square((d - 0.72) / 0.09)) * 5;
                mas += borde + doble - 4 * SueloLunar.suave(0.7, 0.3, d);
            }
        return mas;
    }

    /** Las tortitas: gotas enormes de lava espesa, planas por arriba y con el borde cortado. */
    private double tortita(double x, double z) {
        double lado = 170, mas = 0;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = SueloLunar.mezcla(semilla() + 577 ^ i * 341873128712L ^ j * 132897987541L);
                if (SueloLunar.parte(s, 0) > 0.4)
                    continue;
                double r = Mth.lerp(SueloLunar.parte(s, 1), 12, 27), dx = x - (i + 0.25 + 0.5 * SueloLunar.parte(s, 2)) * lado, dz = z - (j + 0.25 + 0.5 * SueloLunar.parte(s, 3)) * lado;
                double d = Math.sqrt(dx * dx + dz * dz) / r;
                if (d < 1)
                    mas = Math.max(mas, r * 0.34 * SueloLunar.suave(1, 0.72, d));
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
        return visitor.apply(new SueloVenus(visitor.visitNoise(colinas), visitor.visitNoise(zona), visitor.visitNoise(grietas), que));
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
