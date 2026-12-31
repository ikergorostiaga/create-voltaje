package com.voltaje.feria.carrera;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * El recorrido de un circuito: la vuelta que dio quien lo grabó, repartida en puntos iguales y suavizada. Empieza y acaba en la meta, y todo se
 * mide en bloques desde ella siguiendo la pista.
 */
public final class Trazada {

    /** Lo que hay más o menos entre dos puntos, y el circuito más corto y más largo que se puede grabar. */
    public static final double PASO = 2, CORTO = 60, LARGO = 3000;

    private final double[] x, y, z, tx, tz, curva;
    private final int n;
    private final double paso;

    private Trazada(double[] x, double[] y, double[] z) {
        this.x = x;
        this.y = y;
        this.z = z;
        n = x.length;
        double suma = 0;
        tx = new double[n];
        tz = new double[n];
        curva = new double[n];
        for (int i = 0; i < n; i++) {
            int a = (i + n - 1) % n, b = (i + 1) % n;
            suma += Math.sqrt(Mth.square(x[b] - x[i]) + Mth.square(y[b] - y[i]) + Mth.square(z[b] - z[i]));
            double dx = x[b] - x[a], dz = z[b] - z[a], l = Math.max(1e-6, Math.hypot(dx, dz));
            tx[i] = dx / l;
            tz[i] = dz / l;
        }
        paso = suma / n;
        for (int i = 0; i < n; i++) {
            int a = (i + n - 1) % n, b = (i + 1) % n;
            double g = Math.atan2(tx[a] * tz[b] - tz[a] * tx[b], tx[a] * tx[b] + tz[a] * tz[b]);
            curva[i] = g / (2 * paso);
        }
    }

    /** De los sitios por los que pasó el que grababa. Nada si es demasiado corta o demasiado larga. */
    @Nullable
    public static Trazada de(List<Vec3> crudos) {
        List<Vec3> l = new ArrayList<>(crudos);
        if (l.size() < 8)
            return null;
        l.add(l.get(0));
        double largo = 0;
        for (int i = 1; i < l.size(); i++)
            largo += l.get(i).distanceTo(l.get(i - 1));
        if (largo < CORTO || largo > LARGO)
            return null;
        int n = (int) Math.round(largo / PASO);
        double[] x = new double[n], y = new double[n], z = new double[n];
        double quiere = 0, lleva = 0, cada = largo / n;
        for (int i = 1, k = 0; i < l.size() && k < n; i++) {
            Vec3 a = l.get(i - 1), b = l.get(i);
            double d = b.distanceTo(a);
            while (k < n && quiere <= lleva + d) {
                Vec3 p = d < 1e-6 ? a : a.lerp(b, (quiere - lleva) / d);
                x[k] = p.x;
                y[k] = p.y;
                z[k++] = p.z;
                quiere += cada;
            }
            lleva += d;
        }
        for (int v = 0; v < 3; v++) {
            x = suave(x, 2);
            z = suave(z, 2);
            y = suave(y, 1);
        }
        return new Trazada(x, y, z);
    }

    private static double[] suave(double[] v, int lado) {
        int n = v.length;
        double[] r = new double[n];
        for (int i = 0; i < n; i++) {
            double s = 0, p = 0;
            for (int k = -lado; k <= lado; k++) {
                double w = lado + 1 - Math.abs(k);
                s += v[Math.floorMod(i + k, n)] * w;
                p += w;
            }
            r[i] = s / p;
        }
        return r;
    }

    // ------------------------------------------------------------------ preguntas

    public double largo() {
        return n * paso;
    }

    public int puntos() {
        return n;
    }

    public Vec3 punto(int i) {
        i = Math.floorMod(i, n);
        return new Vec3(x[i], y[i], z[i]);
    }

    /** El sitio a tantos bloques de la meta y tantos hacia la derecha. */
    public Vec3 en(double s, double derecha) {
        double k = s / paso;
        int i = Mth.floor(k), a = Math.floorMod(i, n), b = Math.floorMod(i + 1, n);
        double f = k - i, dx = Mth.lerp(f, tx[a], tx[b]), dz = Mth.lerp(f, tz[a], tz[b]);
        return new Vec3(Mth.lerp(f, x[a], x[b]) - dz * derecha, Mth.lerp(f, y[a], y[b]), Mth.lerp(f, z[a], z[b]) + dx * derecha);
    }

    /** Hacia dónde va la pista ahí, en grados. */
    public float rumbo(double s) {
        double k = s / paso;
        int i = Mth.floor(k), a = Math.floorMod(i, n), b = Math.floorMod(i + 1, n);
        double f = k - i;
        return (float) Math.toDegrees(Math.atan2(-Mth.lerp(f, tx[a], tx[b]), Mth.lerp(f, tz[a], tz[b])));
    }

    /** Lo cerrada que es la curva: positivo a la derecha, y 1 entre el radio. */
    public double curva(double s) {
        return curva[Math.floorMod((int) Math.round(s / paso), n)];
    }

    /** El punto de la pista más cercano, buscando desde ese sitio unos bloques atrás y otros delante. Devuelve los bloques desde la meta (sin dar la vuelta) y la distancia. */
    public double[] busca(Vec3 p, double desde, double atras, double delante) {
        int de = Mth.floor((desde - atras) / paso), a = Mth.ceil((desde + delante) / paso);
        double mejor = 1e18, s = desde;
        for (int i = de; i < a; i++) {
            int u = Math.floorMod(i, n), v = Math.floorMod(i + 1, n);
            double ex = x[v] - x[u], ez = z[v] - z[u], l2 = ex * ex + ez * ez, k = l2 < 1e-9 ? 0 : Mth.clamp(((p.x - x[u]) * ex + (p.z - z[u]) * ez) / l2, 0, 1);
            double dy = (p.y - y[u]) * 0.5, d = Mth.square(p.x - x[u] - ex * k) + Mth.square(p.z - z[u] - ez * k) + dy * dy;
            if (d < mejor) {
                mejor = d;
                s = (i + k) * paso;
            }
        }
        return new double[] { s, Math.sqrt(mejor) };
    }

    /** El más cercano de toda la pista. */
    public double[] busca(Vec3 p) {
        return busca(p, largo() / 2, largo() / 2, largo() / 2);
    }

    /**
     * Lo deprisa que se puede ir en cada punto: en las curvas, lo que aguantan las ruedas; y en las rectas, lo que da de sí el motor saliendo de
     * una curva y frenando para la siguiente. En bloques por tick.
     */
    public double[] velocidades(double maxima, double agarre, double acelera, double frena) {
        double[] v = new double[n];
        for (int i = 0; i < n; i++)
            v[i] = Math.min(maxima, Math.sqrt(agarre / Math.max(1e-6, Math.abs(curva[i]))));
        for (int vuelta = 0; vuelta < 2; vuelta++) {
            for (int i = 0; i < n; i++)
                v[(i + 1) % n] = Math.min(v[(i + 1) % n], Math.sqrt(v[i] * v[i] + 2 * acelera * paso));
            for (int i = n - 1; i >= 0; i--)
                v[i] = Math.min(v[i], Math.sqrt(v[(i + 1) % n] * v[(i + 1) % n] + 2 * frena * paso));
        }
        return v;
    }

    public double velocidad(double[] v, double s) {
        return v[Math.floorMod((int) Math.round(s / paso), n)];
    }

    // ------------------------------------------------------------------ guardar

    /** En dieciseisavos de bloque desde la meta. */
    public int[] guardar(BlockPos meta) {
        int[] r = new int[n * 3];
        for (int i = 0; i < n; i++) {
            r[i * 3] = (int) Math.round((x[i] - meta.getX()) * 16);
            r[i * 3 + 1] = (int) Math.round((y[i] - meta.getY()) * 16);
            r[i * 3 + 2] = (int) Math.round((z[i] - meta.getZ()) * 16);
        }
        return r;
    }

    @Nullable
    public static Trazada leer(int[] d, BlockPos meta) {
        int n = d.length / 3;
        if (n < 8)
            return null;
        double[] x = new double[n], y = new double[n], z = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = d[i * 3] / 16.0 + meta.getX();
            y[i] = d[i * 3 + 1] / 16.0 + meta.getY();
            z[i] = d[i * 3 + 2] / 16.0 + meta.getZ();
        }
        return new Trazada(x, y, z);
    }
}
