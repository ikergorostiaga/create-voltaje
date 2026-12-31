package com.voltaje.planeta.centro;

import java.util.Arrays;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.util.KeyDispatchDataCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.DensityFunction;

/**
 * El Centro de la Tierra: cavernas enormes con suelo y techo, separadas por paredes de roca y sujetas por pilares que se abren por los dos
 * lados. Donde el suelo baja está el mar de magma. Con "que" se elige lo que devuelve: el terreno ("suelo"), si hay magma ("magma") o si es
 * tierra de cristales ("cristal"), que es lo que usan los biomas.
 */
public record SueloCentro(DensityFunction.NoiseHolder colinas, DensityFunction.NoiseHolder zona, DensityFunction.NoiseHolder paredes, String que) implements DensityFunction {

    public static final MapCodec<SueloCentro> MAPA = RecordCodecBuilder.mapCodec(i -> i.group(
            DensityFunction.NoiseHolder.CODEC.fieldOf("colinas").forGetter(SueloCentro::colinas),
            DensityFunction.NoiseHolder.CODEC.fieldOf("zona").forGetter(SueloCentro::zona),
            DensityFunction.NoiseHolder.CODEC.fieldOf("paredes").forGetter(SueloCentro::paredes),
            Codec.STRING.optionalFieldOf("que", "suelo").forGetter(SueloCentro::que)).apply(i, SueloCentro::new));
    private static final KeyDispatchDataCodec<SueloCentro> CODEC = KeyDispatchDataCodec.of(MAPA);

    /** La altura del suelo llano, la del mar de magma y la del techo. */
    public static final int LLANO = 66, MAGMA = 48, TECHO = 178;

    private static final class Memoria {
        Object de;
        long trozo;
        final double[] suelo = new double[256], techo = new double[256];
    }

    private static final ThreadLocal<Memoria> MEMORIA = ThreadLocal.withInitial(Memoria::new);

    public static double suave(double a, double b, double v) {
        double t = Mth.clamp((v - a) / (b - a), 0, 1);
        return t * t * (3 - 2 * t);
    }

    public static long mezcla(long h) {
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    /** Un número de 0 a 1 sacado de esos bits. */
    public static double parte(long h, int cual) {
        return (h >>> cual * 16 & 0xFFFF) / 65535.0;
    }

    @Override
    public double compute(FunctionContext ctx) {
        int x = ctx.blockX(), y = ctx.blockY(), z = ctx.blockZ();
        if (que.equals("magma"))
            return magma(x, z) > 0.5 ? 1 : 0;
        if (que.equals("cristal"))
            return cristal(x, z) > 0.5 ? 1 : 0;
        Memoria m = MEMORIA.get();
        long trozo = (long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL;
        Object de = colinas.noise();
        if (m.de != de || m.trozo != trozo || de == null) {
            m.de = de;
            m.trozo = trozo;
            Arrays.fill(m.suelo, Double.NaN);
        }
        int i = (x & 15) << 4 | z & 15;
        if (Double.isNaN(m.suelo[i]))
            alturas(x, z, m, i);
        // unas repisas en las paredes, para que no sean lisas
        double rugoso = colinas.getValue(x * 3.1, y * 2.2, z * 3.1) * 2.4;
        double abajo = m.suelo[i] - y, arriba = y - m.techo[i];
        return Mth.clamp((Math.max(abajo, arriba) + rugoso * suave(0, 14, m.techo[i] - m.suelo[i])) / 8, -1, 1);
    }

    private void alturas(double x, double z, Memoria m, int i) {
        double g = magma(x, z), c = cristal(x, z), n = colinas.getValue(x * 0.5, 0, z * 0.5), fino = colinas.getValue(x * 2.4 + 700, 0, z * 2.4);
        double suelo = LLANO + n * 15 + fino * 2.2, techo = TECHO + colinas.getValue(x * 0.42 - 4000, 0, z * 0.42) * 30 + colinas.getValue(x * 1.9, 0, z * 1.9 - 900) * 7;
        // entre los cristales el suelo es más abrupto, con escalones
        if (c > 0) {
            double paso = 7, h = suelo + Math.abs(n) * 14;
            double q = Math.floor(h / paso) * paso + paso * suave(0.55, 1, h / paso - Math.floor(h / paso));
            suelo = Mth.lerp(c * 0.85, suelo, q);
        }
        // el mar de magma, con islas
        if (g > 0) {
            double isla = suave(0.20, 0.42, colinas.getValue(x * 1.1 + 2600, 0, z * 1.1 - 1300));
            suelo = Mth.lerp(g, suelo, MAGMA - 9 + n * 5 + isla * 17);
        }
        // las paredes que separan una caverna de otra, y los pasos entre ellas
        double p = Math.abs(paredes.getValue(x, 0, z)), pared = (1 - suave(0.035, 0.115, p)) * suave(-0.32, -0.06, zona.getValue(x * 2.1 + 5200, 0, z * 2.1));
        double junta = pilar(x, z);
        double cierra = Math.max(pared, junta), medio = (suelo + techo) / 2 + n * 18;
        if (cierra > 0) {
            suelo = Mth.lerp(cierra, suelo, medio + 14);
            techo = Mth.lerp(cierra, techo, medio - 14);
        }
        m.suelo[i] = Mth.clamp(suelo, 14, 240);
        m.techo[i] = Mth.clamp(techo, 20, 226);
    }

    /** De 0 a 1: la orilla y el mar de magma. */
    private double magma(double x, double z) {
        return suave(0.10, 0.20, zona.getValue(x, 0, z));
    }

    /** De 0 a 1: las cuevas de los cristales gigantes. */
    private double cristal(double x, double z) {
        return suave(-0.04, -0.12, zona.getValue(x, 0, z));
    }

    /** Los pilares: uno en casi la mitad de las casillas, finos por el medio y anchos por los dos lados. */
    private double pilar(double x, double z) {
        double lado = 128, mas = 0;
        int cx = Mth.floor(x / lado), cz = Mth.floor(z / lado);
        for (int i = cx - 1; i <= cx + 1; i++)
            for (int j = cz - 1; j <= cz + 1; j++) {
                long s = mezcla(semilla() + 97 ^ i * 341873128712L ^ j * 132897987541L);
                if (parte(s, 0) > 0.55)
                    continue;
                double r = Mth.lerp(parte(s, 1), 9, 21), dx = x - (i + 0.2 + 0.6 * parte(s, 2)) * lado, dz = z - (j + 0.2 + 0.6 * parte(s, 3)) * lado;
                double d = Math.sqrt(dx * dx + dz * dz) + colinas.getValue(x * 2 + 40, 0, z * 2) * 3;
                if (d < r * 3.4)
                    mas = Math.max(mas, d < r ? 1 : Math.pow(1 - (d - r) / (r * 2.4), 3) * 0.86);
            }
        return mas;
    }

    private long semilla() {
        return Double.doubleToLongBits(colinas.getValue(1964.5, 0, -1864.5));
    }

    @Override
    public void fillArray(double[] datos, ContextProvider ctx) {
        ctx.fillAllDirectly(datos, this);
    }

    @Override
    public DensityFunction mapAll(Visitor visitor) {
        return visitor.apply(new SueloCentro(visitor.visitNoise(colinas), visitor.visitNoise(zona), visitor.visitNoise(paredes), que));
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
