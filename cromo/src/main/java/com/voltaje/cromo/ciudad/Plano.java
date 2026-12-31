package com.voltaje.cromo.ciudad;

import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/**
 * El plano de la ciudad: qué hay en cada manzana. No guarda nada: con la semilla del mundo y el sitio sale siempre lo mismo, y así lo usan
 * tanto quien la construye como los encargos, el tráfico y el taxi. Una manzana son 48 bloques justos (tres chunks): 14 de calle, por el
 * oeste y por el norte, y un solar de 34.
 */
public final class Plano {

    public static final int MANZANA = 48, CALLE = 14, SOLAR = MANZANA - CALLE;
    /** El bloque que se pisa en la calle, y lo que sube la planta baja hasta su techo. */
    public static final int SUELO = 40, BAJO = 7, PISO = 5;

    public enum Barrio {
        CENTRO("Centro Financiero", "Trajes caros y cámaras en cada esquina", 0x7FD8FF), COLMENAS("Las Colmenas", "Diez mil vecinos por manzana", 0xFFC46B),
        DESGUACE("El Desguace", "Territorio de los Oxidados", 0xFF7A3D), NEON("Distrito Neón", "Territorio de los Neones", 0xFF4FC3);

        public final String nombre, lema;
        public final int color;

        Barrio(String nombre, String lema, int color) {
            this.nombre = nombre;
            this.lema = lema;
            this.color = color;
        }
    }

    public enum Solar {
        TORRE, PAR, CUATRO, PLAZA, MERCADO, APARCAMIENTO, SEDE
    }

    /** Lo que hay a pie de calle. */
    public enum Local {
        FIDEOS, ARMERIA, ELECTRONICA, BAR_NEON, CLINICA, TIENDA, CONCESIONARIO, BAR_OXIDO, EMPENOS, RECREATIVOS
    }

    public record Manzana(int i, int j, Barrio barrio, Solar solar, int alto, int estilo, int color, long semilla) {

        public int x() {
            return i * MANZANA;
        }

        public int z() {
            return j * MANZANA;
        }

        /** La esquina del solar. */
        public int sx() {
            return x() + CALLE;
        }

        public int sz() {
            return z() + CALLE;
        }

        /** De 0 a 1, siempre el mismo para ese número. */
        public float azar(int n) {
            return (mezcla(semilla, n, 77, 5) >>> 40) / (float) (1 << 24);
        }

        public int azar(int n, int hasta) {
            return (int) Math.min(hasta - 1, azar(n) * hasta);
        }

        public boolean conLocales() {
            return solar == Solar.TORRE || solar == Solar.PAR || solar == Solar.CUATRO;
        }

        /** Los cuatro locales: 0 y 1 dan al norte (oeste y este), 2 y 3 al sur. */
        public Local local(int n) {
            return Local.values()[Math.floorMod(i * 3 + j * 7 + n, 10)];
        }

        /** La acera, delante de la puerta de ese local. */
        public BlockPos puerta(int n) {
            return new BlockPos(sx() + (n % 2 == 0 ? 7 : 27), SUELO + 1, n < 2 ? sz() - 2 : sz() + SOLAR + 1);
        }

        public BlockPos centro() {
            return new BlockPos(sx() + SOLAR / 2, SUELO + 1, sz() + SOLAR / 2);
        }

        /** La caja fuerte de una sede: al fondo de la planta baja. */
        public BlockPos caja() {
            return new BlockPos(sx() + 17, SUELO + 1, sz() + 30);
        }
    }

    private final long semilla;

    public Plano(long semilla) {
        this.semilla = semilla ^ 0x4E30_4E45_4F4EL;
    }

    public static long mezcla(long s, long a, long b, long c) {
        long h = s ^ a * 0x9E3779B97F4A7C15L ^ b * 0xC2B2AE3D27D4EB4FL ^ c * 0x165667B19E3779F9L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return h ^ h >>> 31;
    }

    private float azar(int a, int b, int c) {
        return (mezcla(semilla, a, b, c) >>> 40) / (float) (1 << 24);
    }

    /** Los barrios son manchas: el de cada manzana es el del centro de barrio que le pilla más cerca. */
    public Barrio barrio(int i, int j) {
        // alrededor de la parada del taxi, siempre el Distrito Neón
        if (Math.abs(i) <= 2 && Math.abs(j) <= 2)
            return Barrio.NEON;
        final int g = 7;
        int a = Math.floorDiv(i, g), b = Math.floorDiv(j, g);
        double mejor = 1e9;
        int que = 0;
        for (int p = a - 1; p <= a + 1; p++)
            for (int q = b - 1; q <= b + 1; q++) {
                double dx = (p + 0.15 + 0.7 * azar(p, q, 1)) * g - i, dz = (q + 0.15 + 0.7 * azar(p, q, 2)) * g - j, d = dx * dx + dz * dz;
                if (d < mejor) {
                    mejor = d;
                    // los cuatro se turnan, para que nunca quede uno lejos
                    que = Math.floorMod(p + 2 * q + (int) (azar(p, q, 3) * 1.4f), 4);
                }
            }
        return Barrio.values()[que];
    }

    public Manzana manzana(int i, int j) {
        long s = mezcla(semilla, i, j, 11);
        Barrio b = barrio(i, j);
        float r = azar(i, j, 21), h = azar(i, j, 22);
        Solar solar;
        int alto, estilo;
        switch (b) {
            case CENTRO -> {
                solar = r < 0.64f ? Solar.TORRE : r < 0.80f ? Solar.SEDE : r < 0.90f ? Solar.PAR : r < 0.95f ? Solar.PLAZA : Solar.APARCAMIENTO;
                alto = 85 + (int) (h * h * 95);
                estilo = new int[] { 0, 1, 2, 3, 6, 0, 4 }[(int) (azar(i, j, 23) * 7)];
            }
            case COLMENAS -> {
                solar = r < 0.34f ? Solar.TORRE : r < 0.62f ? Solar.PAR : r < 0.84f ? Solar.CUATRO : r < 0.92f ? Solar.MERCADO : r < 0.96f ? Solar.PLAZA : Solar.APARCAMIENTO;
                alto = 45 + (int) (h * 60);
                estilo = azar(i, j, 23) < 0.7f ? 5 : 3;
            }
            case DESGUACE -> {
                solar = r < 0.16f ? Solar.TORRE : r < 0.36f ? Solar.PAR : r < 0.74f ? Solar.CUATRO : r < 0.82f ? Solar.MERCADO : r < 0.90f ? Solar.SEDE : Solar.APARCAMIENTO;
                alto = 16 + (int) (h * 28);
                estilo = 7;
            }
            default -> {
                solar = r < 0.34f ? Solar.TORRE : r < 0.56f ? Solar.PAR : r < 0.74f ? Solar.CUATRO : r < 0.86f ? Solar.MERCADO : r < 0.93f ? Solar.PLAZA : r < 0.96f ? Solar.SEDE : Solar.APARCAMIENTO;
                alto = 35 + (int) (h * 65);
                estilo = new int[] { 1, 2, 4, 5, 0, 6 }[(int) (azar(i, j, 23) * 6)];
            }
        }
        if (i == 0 && j == 0)
            solar = Solar.PLAZA;
        // siempre hay una sede y un mercado a mano
        else if (i == 2 && j == 1)
            solar = Solar.SEDE;
        else if (i == -1 && j == 0)
            solar = Solar.MERCADO;
        else if (i == 0 && Math.abs(j) == 1 || i == 1 && j == 0)
            solar = Solar.TORRE;
        // pisos enteros
        alto = Math.max(3, alto / PISO) * PISO;
        int color = switch (b) {
            case CENTRO -> new int[] { 0, 7, 0, 2 }[(int) (azar(i, j, 24) * 4)];
            case COLMENAS -> new int[] { 3, 5, 0, 7 }[(int) (azar(i, j, 24) * 4)];
            case DESGUACE -> new int[] { 5, 6, 5, 3 }[(int) (azar(i, j, 24) * 4)];
            default -> new int[] { 1, 0, 2, 4, 1 }[(int) (azar(i, j, 24) * 5)];
        };
        return new Manzana(i, j, b, solar, alto, estilo, color, s);
    }

    public Manzana en(double x, double z) {
        return manzana(Mth.floor(x / MANZANA), Mth.floor(z / MANZANA));
    }

    /** Si una pasarela cruza la calle que hay al oeste de esa manzana, de torre a torre. */
    public boolean pasarela(int i, int j) {
        if (azar(i, j, 31) > 0.45f)
            return false;
        Manzana a = manzana(i - 1, j), b = manzana(i, j);
        return a.solar == Solar.TORRE && b.solar == Solar.TORRE && a.alto >= 40 && b.alto >= 40 && recta(a) && recta(b);
    }

    /** Las que tienen la fachada en su sitio a la altura de la pasarela. */
    private static boolean recta(Manzana m) {
        return m.estilo != 2 && m.estilo != 4 && m.estilo != 6;
    }

    /** La manzana más cercana que cumpla eso, sin contar las que estén a menos de esa distancia. */
    @Nullable
    public Manzana busca(double x, double z, int minimo, int maximo, Predicate<Manzana> como) {
        int ci = Mth.floor(x / MANZANA), cj = Mth.floor(z / MANZANA), n = maximo / MANZANA + 1;
        Manzana mejor = null;
        double d0 = (double) maximo * maximo;
        for (int i = ci - n; i <= ci + n; i++)
            for (int j = cj - n; j <= cj + n; j++) {
                Manzana m = manzana(i, j);
                BlockPos c = m.centro();
                double d = (c.getX() - x) * (c.getX() - x) + (c.getZ() - z) * (c.getZ() - z);
                if (d < d0 && d >= (double) minimo * minimo && como.test(m)) {
                    mejor = m;
                    d0 = d;
                }
            }
        return mejor;
    }

    /** La puerta del local de esa clase que esté más cerca. */
    @Nullable
    public BlockPos local(double x, double z, int minimo, int maximo, Local que) {
        Manzana m = busca(x, z, minimo, maximo, q -> q.conLocales() && cual(q, que) >= 0);
        return m == null ? null : m.puerta(cual(m, que));
    }

    private static int cual(Manzana m, Local que) {
        for (int n = 0; n < 4; n++)
            if (m.local(n) == que)
                return n;
        return -1;
    }
}
