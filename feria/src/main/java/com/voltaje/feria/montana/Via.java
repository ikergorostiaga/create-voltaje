package com.voltaje.feria.montana;

import java.util.List;

import org.joml.Vector3f;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * La vía entera, ya calculada a partir de sus piezas: por dónde pasa, hacia dónde mira y dónde tiene el techo en cada punto. La usan igual el
 * servidor, para mover el tren, y el juego de cada uno, para dibujarla. Las medidas van contadas desde el centro de la estación.
 */
public final class Via {

    /** Lo que mide la estación, y lo que separa dos puntos calculados (más o menos). */
    public static final double ESTACION = 14, PASO = 0.25;
    /** Lo que se inclina la vía en las curvas, en grados. */
    private static final float PERALTE = 48, PERALTE_SUAVE = 40;

    /** Dónde acaba una pieza y empieza la siguiente: el sitio, hacia dónde va (en grados, como en el juego) y cuánto sube. */
    public record Marco(Vec3 p, float giro, float cuesta) {

        public Vec3 recto() {
            double g = Math.toRadians(giro);
            return new Vec3(-Math.sin(g), 0, Math.cos(g));
        }

        public Vec3 derecha() {
            double g = Math.toRadians(giro);
            return new Vec3(-Math.cos(g), 0, -Math.sin(g));
        }
    }

    /** Un punto de la vía. */
    public record Punto(Vec3 p, Vector3f f, Vector3f u, Motor motor) {

        public Vector3f d() {
            return new Vector3f(f).cross(u);
        }

        /** El sitio que queda tanto a la derecha, hacia arriba y hacia delante. */
        public Vec3 en(double derecha, double arriba, double delante) {
            Vector3f d = d();
            return p.add(d.x * derecha + u.x * arriba + f.x * delante, d.y * derecha + u.y * arriba + f.y * delante, d.z * derecha + u.z * arriba + f.z * delante);
        }
    }

    // los puntos: el sitio, la dirección y el techo, el motor, y a cuánto está del principio
    private float[] px = new float[256], py = new float[256], pz = new float[256], fx = new float[256], fy = new float[256], fz = new float[256], ux = new float[256], uy = new float[256], uz = new float[256], a = new float[256];
    private byte[] m = new byte[256];
    private int n = 0;
    /** El primer punto de cada pieza (la primera es la estación). */
    public final int[] empieza;
    public final boolean cerrada;
    /** Cómo acaba lo que hay puesto. */
    public final Marco fin;

    public Via(float giro, List<Tramo> tramos) {
        Marco k = new Marco(new Marco(Vec3.ZERO, giro, 0).recto().scale(-ESTACION / 2), giro, 0);
        empieza = new int[tramos.size() + 2];
        k = recta(k, ESTACION, Motor.NADA);
        boolean cierra = false;
        for (int i = 0; i < tramos.size(); i++) {
            empieza[i + 1] = n - 1;
            Tramo t = tramos.get(i);
            int antes = i > 0 ? tramos.get(i - 1).pieza().lado() : 0, luego = i + 1 < tramos.size() ? tramos.get(i + 1).pieza().lado() : 0;
            if (t.pieza() == Pieza.CIERRE) {
                cierre(k, new Marco(new Marco(Vec3.ZERO, giro, 0).recto().scale(-ESTACION / 2), giro, 0), t.motor());
                k = new Marco(Vec3.ZERO, giro, 0);
                cierra = true;
                empieza[i + 1 + 1] = n;
                for (int j = i + 2; j < empieza.length; j++)
                    empieza[j] = n;
                break;
            }
            k = poner(k, t, antes, luego);
        }
        cerrada = cierra;
        if (!cierra)
            empieza[tramos.size() + 1] = n;
        fin = k;
    }

    public double largo() {
        return a[n - 1];
    }

    public int puntos() {
        return n;
    }

    // ------------------------------------------------------------------ las piezas

    /** Cómo acabaría esa pieza puesta a continuación, sin ponerla. */
    public static Marco siguiente(Marco k, Pieza p) {
        double c = Math.toRadians(k.cuesta);
        Vec3 r = k.recto();
        return switch (p) {
            case RECTA -> new Marco(k.p.add(r.scale(4 * Math.cos(c))).add(0, 4 * Math.sin(c), 0), k.giro, k.cuesta);
            case SUBE, BAJA -> {
                float va = k.cuesta + (p == Pieza.SUBE ? 30 : -30);
                double c1 = Math.toRadians(va), radio = 6 / (c1 - c);
                yield new Marco(k.p.add(r.scale(radio * (Math.sin(c1) - Math.sin(c)))).add(0, radio * (Math.cos(c) - Math.cos(c1)), 0), k.giro, va);
            }
            case IZQUIERDA, DERECHA -> curva(k, p.lado() * 90, 7);
            case SUAVE_IZQUIERDA, SUAVE_DERECHA -> curva(k, p.lado() * 45, 14);
            case LOOPING -> new Marco(k.p.add(r.scale(LB * Math.PI)).add(k.derecha().scale(3)), k.giro, 0);
            case SACACORCHOS -> new Marco(k.p.add(r.scale(28)), k.giro, 0);
            case CIERRE -> k;
        };
    }

    private static Marco curva(Marco k, float grados, double radio) {
        double ancho = radio * Math.toRadians(Math.abs(grados));
        Vec3 centro = k.p.add(k.derecha().scale(Math.signum(grados) * radio));
        Marco q = new Marco(k.p, k.giro + grados, k.cuesta);
        return new Marco(centro.subtract(q.derecha().scale(Math.signum(grados) * radio)).add(0, ancho * Math.tan(Math.toRadians(k.cuesta)), 0), Mth.wrapDegrees(k.giro + grados), k.cuesta);
    }

    /** Si esa pieza puede ir ahí: no se sube ni se baja más de 60 grados, y los loopings se empiezan en llano. */
    public static boolean cabe(Marco k, Pieza p) {
        return switch (p) {
            case SUBE -> k.cuesta < 59;
            case BAJA -> k.cuesta > -59;
            case LOOPING, SACACORCHOS -> Math.abs(k.cuesta) < 1;
            default -> true;
        };
    }

    // la forma del looping: el radio va de grande abajo a pequeño arriba, y así no aplasta a nadie
    private static final double LA = 6.5, LB = 2;

    private Marco poner(Marco k, Tramo t, int antes, int luego) {
        Vec3 r = k.recto(), d = k.derecha();
        double c = Math.toRadians(k.cuesta);
        Pieza p = t.pieza();
        Marco va = siguiente(k, p);
        switch (p) {
            case RECTA -> recta(k, 4, t.motor());
            case SUBE, BAJA -> {
                double c1 = Math.toRadians(va.cuesta), radio = 6 / (c1 - c);
                int pasos = 24;
                for (int i = 1; i <= pasos; i++) {
                    double q = c + (c1 - c) * i / pasos;
                    punto(k.p.add(r.scale(radio * (Math.sin(q) - Math.sin(c)))).add(0, radio * (Math.cos(c) - Math.cos(q)), 0), r.scale(Math.cos(q)).add(0, Math.sin(q), 0), r.scale(-Math.sin(q)).add(0, Math.cos(q), 0), t.motor());
                }
            }
            case IZQUIERDA, DERECHA, SUAVE_IZQUIERDA, SUAVE_DERECHA -> {
                boolean suave = p == Pieza.SUAVE_IZQUIERDA || p == Pieza.SUAVE_DERECHA;
                double radio = suave ? 14 : 7, ancho = radio * Math.toRadians(suave ? 45 : 90);
                int lado = p.lado(), pasos = (int) Math.ceil(ancho / Math.cos(c) / PASO);
                Vec3 centro = k.p.add(d.scale(lado * radio));
                for (int i = 1; i <= pasos; i++) {
                    float x = i / (float) pasos;
                    Marco q = new Marco(k.p, k.giro + lado * (suave ? 45 : 90) * x, 0);
                    Vec3 rq = q.recto(), dq = q.derecha(), f = rq.scale(Math.cos(c)).add(0, Math.sin(c), 0), u = rq.scale(-Math.sin(c)).add(0, Math.cos(c), 0);
                    // se inclina poco a poco, y sigue inclinada si la pieza de al lado gira hacia el mismo sitio
                    float sube = antes == lado ? 1 : suave(x / 0.35f), baja = luego == lado ? 1 : suave((1 - x) / 0.35f);
                    double in = Math.toRadians((suave ? PERALTE_SUAVE : PERALTE) * Math.min(sube, baja)) * lado;
                    punto(centro.subtract(dq.scale(lado * radio)).add(0, ancho * x * Math.tan(c), 0), f, u.scale(Math.cos(in)).add(dq.scale(Math.sin(in))), t.motor());
                }
            }
            case LOOPING -> {
                int pasos = 130;
                double x = 0, y = 0;
                Vec3 ya = k.p;
                for (int i = 1; i <= pasos; i++) {
                    double h = Math.PI * 2 * i / pasos, medio = Math.PI * 2 * (i - 0.5) / pasos, radio = LA + LB * Math.cos(medio), dh = Math.PI * 2 / pasos;
                    x += radio * Math.cos(medio) * dh;
                    y += radio * Math.sin(medio) * dh;
                    float q = i / (float) pasos;
                    Vec3 s = k.p.add(r.scale(x)).add(d.scale(3 * suave(q))).add(0, y, 0);
                    punto(s, s.subtract(ya).normalize(), r.scale(-Math.sin(h)).add(0, Math.cos(h), 0), t.motor());
                    ya = s;
                }
            }
            case SACACORCHOS -> {
                int pasos = 130;
                double alto = 1.5;
                Vec3 ya = k.p;
                for (int i = 1; i <= pasos; i++) {
                    float q = i / (float) pasos;
                    double h = Math.PI * 2 * suave(q);
                    Vec3 s = k.p.add(r.scale(28 * q)).add(d.scale(alto * Math.sin(h))).add(0, alto * (1 - Math.cos(h)), 0);
                    // el techo mira al eje, y la dirección es la de verdad: del punto de antes a este
                    punto(s, s.subtract(ya).normalize(), d.scale(-Math.sin(h)).add(0, Math.cos(h), 0), t.motor());
                    ya = s;
                }
            }
            default -> {
            }
        }
        return va;
    }

    private static float suave(float x) {
        x = Mth.clamp(x, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private Marco recta(Marco k, double largo, Motor motor) {
        double c = Math.toRadians(k.cuesta);
        Vec3 f = k.recto().scale(Math.cos(c)).add(0, Math.sin(c), 0), u = k.recto().scale(-Math.sin(c)).add(0, Math.cos(c), 0);
        int pasos = (int) Math.round(largo / PASO);
        for (int i = n == 0 ? 0 : 1; i <= pasos; i++)
            punto(k.p.add(f.scale(largo * i / pasos)), f, u, motor);
        return new Marco(k.p.add(f.scale(largo)), k.giro, k.cuesta);
    }

    /** De donde se haya quedado la vía a la entrada de la estación, por el camino más suave. */
    private void cierre(Marco k, Marco b, Motor motor) {
        Vec3 f0 = k.recto().scale(Math.cos(Math.toRadians(k.cuesta))).add(0, Math.sin(Math.toRadians(k.cuesta)), 0), f1 = b.recto();
        double lejos = k.p.distanceTo(b.p), fuerza = lejos * 1.15;
        Vec3 t0 = f0.scale(fuerza), t1 = f1.scale(fuerza);
        int pasos = Math.max(4, (int) Math.ceil(lejos * 1.25 / PASO));
        for (int i = 1; i <= pasos; i++) {
            double t = i / (double) pasos, t2 = t * t, t3 = t2 * t;
            Vec3 p = k.p.scale(2 * t3 - 3 * t2 + 1).add(t0.scale(t3 - 2 * t2 + t)).add(b.p.scale(-2 * t3 + 3 * t2)).add(t1.scale(t3 - t2));
            Vec3 f = k.p.scale(6 * t2 - 6 * t).add(t0.scale(3 * t2 - 4 * t + 1)).add(b.p.scale(-6 * t2 + 6 * t)).add(t1.scale(3 * t2 - 2 * t));
            Vec3 g = k.p.scale(12 * t - 6).add(t0.scale(6 * t - 4)).add(b.p.scale(-12 * t + 6)).add(t1.scale(6 * t - 2));
            double v = Math.max(1e-6, f.length());
            f = f.scale(1 / v);
            Vec3 d = f.cross(new Vec3(0, 1, 0));
            d = d.lengthSqr() < 1e-6 ? k.derecha() : d.normalize();
            Vec3 u = d.cross(f);
            // cuanto más cerrada la curva, más se inclina; en las puntas, nada
            double curva = g.dot(d) / (v * v), in = Mth.clamp(curva * 6, -1, 1) * Math.toRadians(PERALTE) * Math.min(suave((float) (t / 0.25)), suave((float) ((1 - t) / 0.25)));
            punto(p, f, u.scale(Math.cos(in)).add(d.scale(Math.sin(in))), motor);
        }
    }

    private void punto(Vec3 p, Vec3 f, Vec3 u, Motor motor) {
        if (n == px.length) {
            int g = n * 2;
            px = java.util.Arrays.copyOf(px, g);
            py = java.util.Arrays.copyOf(py, g);
            pz = java.util.Arrays.copyOf(pz, g);
            fx = java.util.Arrays.copyOf(fx, g);
            fy = java.util.Arrays.copyOf(fy, g);
            fz = java.util.Arrays.copyOf(fz, g);
            ux = java.util.Arrays.copyOf(ux, g);
            uy = java.util.Arrays.copyOf(uy, g);
            uz = java.util.Arrays.copyOf(uz, g);
            a = java.util.Arrays.copyOf(a, g);
            m = java.util.Arrays.copyOf(m, g);
        }
        px[n] = (float) p.x;
        py[n] = (float) p.y;
        pz[n] = (float) p.z;
        fx[n] = (float) f.x;
        fy[n] = (float) f.y;
        fz[n] = (float) f.z;
        ux[n] = (float) u.x;
        uy[n] = (float) u.y;
        uz[n] = (float) u.z;
        m[n] = (byte) motor.ordinal();
        a[n] = n == 0 ? 0 : a[n - 1] + Mth.sqrt(Mth.square(px[n] - px[n - 1]) + Mth.square(py[n] - py[n - 1]) + Mth.square(pz[n] - pz[n - 1]));
        n++;
    }

    // ------------------------------------------------------------------ leer

    /** El punto calculado número i. */
    public Punto punto(int i) {
        i = Mth.clamp(i, 0, n - 1);
        return new Punto(new Vec3(px[i], py[i], pz[i]), new Vector3f(fx[i], fy[i], fz[i]), new Vector3f(ux[i], uy[i], uz[i]), Motor.de(m[i]));
    }

    public float distancia(int i) {
        return a[Mth.clamp(i, 0, n - 1)];
    }

    /** El punto que está a esa distancia del principio de la estación. En un circuito cerrado, da la vuelta. */
    public Punto en(double s) {
        double l = largo();
        s = cerrada ? s - Math.floor(s / l) * l : Mth.clamp(s, 0, l);
        int i = busca((float) s);
        float t = (float) ((s - a[i]) / Math.max(1e-5, a[i + 1] - a[i]));
        Vector3f f = new Vector3f(Mth.lerp(t, fx[i], fx[i + 1]), Mth.lerp(t, fy[i], fy[i + 1]), Mth.lerp(t, fz[i], fz[i + 1])).normalize();
        Vector3f u = new Vector3f(Mth.lerp(t, ux[i], ux[i + 1]), Mth.lerp(t, uy[i], uy[i + 1]), Mth.lerp(t, uz[i], uz[i + 1]));
        // que el techo quede siempre a escuadra
        float k = u.dot(f);
        u.sub(f.x * k, f.y * k, f.z * k).normalize();
        return new Punto(new Vec3(Mth.lerp(t, px[i], px[i + 1]), Mth.lerp(t, py[i], py[i + 1]), Mth.lerp(t, pz[i], pz[i + 1])), f, u, Motor.de(m[i + 1]));
    }

    private int busca(float s) {
        int i = java.util.Arrays.binarySearch(a, 0, n, s);
        return Mth.clamp(i >= 0 ? i : -i - 2, 0, n - 2);
    }

    /** De qué pieza es ese punto (0 es la estación). */
    public int pieza(double s) {
        int i = busca((float) s), p = 0;
        while (p + 1 < empieza.length && empieza[p + 1] <= i)
            p++;
        return p;
    }

    /** Lo más empinado y lo más cerrado de la vía desde ese punto: para saber si el cierre se puede hacer. */
    public boolean razonable(int desde) {
        for (int i = Math.max(1, desde); i < n - 4; i++) {
            if (Math.abs(fy[i]) > 0.9f)
                return false;
            float g = (fx[i] * fx[i + 4] + fy[i] * fy[i + 4] + fz[i] * fz[i + 4]), l = a[i + 4] - a[i];
            // un radio de menos de tres bloques y medio no lo pasa el tren
            if (l > 0.05f && Math.acos(Mth.clamp(g, -1, 1)) / l > 1 / 3.5)
                return false;
        }
        return true;
    }
}
