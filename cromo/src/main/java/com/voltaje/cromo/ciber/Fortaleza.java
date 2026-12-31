package com.voltaje.cromo.ciber;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.cromo.ciudad.Pintor;
import com.voltaje.cromo.ciudad.Plano;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * Un servidor visto desde dentro: salas que flotan en la nada, unidas por puentes de luz. Sale entero de su número y de su nivel, así que quien
 * genera el mundo y quien lleva la partida saben lo mismo sin tener que decírselo. Cada conexión nueva va a una celda sin estrenar.
 */
public final class Fortaleza {

    public static final int CELDA = 1024, NIVELES = 4;
    /** De centro a centro de dos salas vecinas. */
    private static final int PASO = 46;

    public enum Clase {
        ENTRADA, ENJAMBRE, DATOS, SALTOS, LASERES, TESORO, NUCLEO
    }

    /** Una sala: su centro (y es el suelo que se pisa menos uno), lo que mide desde el centro al borde, y de qué sala se viene. */
    public record Sala(int n, Clase clase, int x, int y, int z, int r, int previa, Direction desde, boolean principal) {

        public Vec3 centro() {
            return new Vec3(x + 0.5, y + 1, z + 0.5);
        }

        public BlockPos en(int dx, int dy, int dz) {
            return new BlockPos(x + dx, y + dy, z + dz);
        }

        public boolean dentro(double px, double py, double pz, double margen) {
            return Math.abs(px - x - 0.5) <= r + margen && Math.abs(pz - z - 0.5) <= r + margen && py > y - 6 && py < y + 22;
        }
    }

    /** Lo que se cruza para ir de una sala a otra. */
    public record Puente(int a, int b, Direction d) {
    }

    public final int celda, nivel;
    public final List<Sala> salas = new ArrayList<>();
    public final List<Puente> puentes = new ArrayList<>();
    /** El número del que sale todo: con él, el juego del jugador se hace el mismo plano. */
    public final long semilla;

    private static final java.util.Map<Long, Fortaleza> HECHAS = new java.util.concurrent.ConcurrentHashMap<>();

    /** La de esa celda, o nada si ahí no puede haber ninguna. */
    public static Fortaleza de(long semilla, int celda, int nivel) {
        if (celda < 0 || nivel < 0 || nivel >= NIVELES)
            return null;
        if (HECHAS.size() > 64)
            HECHAS.clear();
        return HECHAS.computeIfAbsent(Plano.mezcla(semilla, celda, nivel, 91), k -> new Fortaleza(k, celda, nivel));
    }

    public static Fortaleza en(long semilla, double x, double z) {
        return de(semilla, Mth.floor(x / CELDA), Mth.floor(z / CELDA));
    }

    public Fortaleza(long semilla, int celda, int nivel) {
        this.semilla = semilla;
        this.celda = celda;
        this.nivel = nivel;
        RandomSource r = RandomSource.create(semilla);
        int cx = celda * CELDA + CELDA / 2, cz = nivel * CELDA + CELDA / 2 - 160;
        int largo = 4 + nivel + (nivel == 3 ? -1 : 0);
        Set<Long> ocupadas = new HashSet<>();
        ocupadas.add(clave(0, 0));
        salas.add(new Sala(0, Clase.ENTRADA, cx, 100, cz, 9, -1, Direction.NORTH, true));
        int gx = 0, gz = 0, y = 100;
        Direction antes = Direction.SOUTH;
        List<Clase> bolsa = new ArrayList<>();
        List<int[]> sitios = new ArrayList<>();
        sitios.add(new int[] { 0, 0 });
        for (int i = 1; i <= largo; i++) {
            boolean fin = i == largo;
            Direction d = antes;
            for (int k = 0; k < 12; k++) {
                Direction q = new Direction[] { Direction.SOUTH, Direction.EAST, Direction.WEST }[r.nextInt(3)];
                // hacia atrás no, y al núcleo se llega siempre por el norte
                if (q == antes.getOpposite() && q != Direction.SOUTH || fin && q != Direction.SOUTH || ocupadas.contains(clave(gx + q.getStepX(), gz + q.getStepZ())))
                    continue;
                d = q;
                break;
            }
            if (ocupadas.contains(clave(gx + d.getStepX(), gz + d.getStepZ())))
                d = Direction.SOUTH;
            gx += d.getStepX();
            gz += d.getStepZ();
            ocupadas.add(clave(gx, gz));
            sitios.add(new int[] { gx, gz });
            y = Mth.clamp(y + r.nextInt(11) - 5, 80, 130);
            Clase c;
            if (fin)
                c = Clase.NUCLEO;
            else if (i == 1)
                c = Clase.ENJAMBRE;
            else {
                if (bolsa.isEmpty()) {
                    bolsa.addAll(List.of(Clase.DATOS, Clase.SALTOS, Clase.LASERES, Clase.DATOS, Clase.ENJAMBRE));
                    net.minecraft.Util.shuffle(bolsa, r);
                }
                c = bolsa.removeFirst();
                if (c == salas.getLast().clase && !bolsa.isEmpty())
                    c = bolsa.removeFirst();
            }
            int radio = switch (c) {
                case NUCLEO -> 19;
                case ENJAMBRE -> 13;
                case SALTOS, LASERES -> 14;
                default -> 11;
            };
            salas.add(new Sala(i, c, cx + gx * PASO, y, cz + gz * PASO + (fin ? 8 : 0), radio, i - 1, d, true));
            puentes.add(new Puente(i - 1, i, d));
            antes = d;
        }
        // los desvíos: siempre hay al menos uno con algo dentro
        int desvios = 0;
        for (int i = 1; i < largo; i++) {
            Sala s = salas.get(i);
            if (s.clase == Clase.SALTOS || s.clase == Clase.LASERES || desvios > 0 && r.nextFloat() > 0.55f)
                continue;
            for (Direction d : Direction.Plane.HORIZONTAL.shuffledCopy(r)) {
                int[] g = sitios.get(i);
                int hx = g[0] + d.getStepX(), hz = g[1] + d.getStepZ();
                // que no toque a la sala del núcleo, que es más grande
                if (d == Direction.NORTH && i == 1 || ocupadas.contains(clave(hx, hz)) || Math.abs(hx - gx) <= 1 && Math.abs(hz - gz) <= 1)
                    continue;
                ocupadas.add(clave(hx, hz));
                int n = salas.size();
                salas.add(new Sala(n, desvios % 2 == 0 ? Clase.TESORO : Clase.DATOS, cx + hx * PASO, Mth.clamp(s.y + r.nextInt(9) - 4, 78, 134), cz + hz * PASO, 9, i, d, false));
                puentes.add(new Puente(i, n, d));
                desvios++;
                break;
            }
        }
    }

    private static long clave(int x, int z) {
        return (long) x << 32 ^ z & 0xFFFFFFFFL;
    }

    public Sala entrada() {
        return salas.getFirst();
    }

    public Sala nucleo() {
        for (Sala s : salas)
            if (s.clase == Clase.NUCLEO)
                return s;
        return salas.getLast();
    }

    /** En qué sala está quien está ahí, o -1. */
    public int sala(Vec3 p) {
        for (Sala s : salas)
            if (s.dentro(p.x, p.y, p.z, 1))
                return s.n;
        return -1;
    }

    /** Una tirada que solo depende de la sala y de un número. */
    public float azar(int sala, int n) {
        return (Plano.mezcla(semilla, sala, n, 7) >>> 40) / (float) (1 << 24);
    }

    /** De la sala a la siguiente del camino, o nada si es la última. */
    public Puente salida(int sala) {
        for (Puente p : puentes)
            if (p.a == sala && salas.get(p.b).principal)
                return p;
        return null;
    }

    // ------------------------------------------------------------------ los sitios de cada cosa

    /** Por donde se entra a esa sala viniendo del principio: es donde se vuelve al caerse. */
    public Vec3 llegada(int sala) {
        Sala s = salas.get(sala);
        int v = s.clase == Clase.ENTRADA ? 0 : s.r - 1;
        return new Vec3(s.x + 0.5 - s.desde.getStepX() * v, s.y + 1, s.z + 0.5 - s.desde.getStepZ() * v);
    }

    /** Si esa fila de láseres está encendida en ese momento: van por turnos, como una ola. */
    public static boolean encendido(int fila, long tiempo) {
        return Math.floorMod(tiempo + fila * 17L, 56) < 34;
    }

    /** El hueco de la barrera que cierra ese puente: 5 de ancho y 5 de alto, en el borde de la sala de la que sale. */
    public List<BlockPos> barrera(Puente p) {
        Sala a = salas.get(p.a);
        List<BlockPos> l = new ArrayList<>();
        Direction lado = p.d.getClockWise();
        for (int k = -2; k <= 2; k++)
            for (int y = 1; y <= 5; y++)
                l.add(new BlockPos(a.x + p.d.getStepX() * (a.r + 1) + lado.getStepX() * k, a.y + y, a.z + p.d.getStepZ() * (a.r + 1) + lado.getStepZ() * k));
        return l;
    }

    /** Si al salir de esa sala por el camino hay que abrir una barrera. */
    public boolean cerrada(int sala) {
        Clase c = salas.get(sala).clase;
        return (c == Clase.ENJAMBRE || c == Clase.DATOS) && salida(sala) != null;
    }

    /** Dónde están los nodos de datos de una sala. */
    public List<BlockPos> nodos(Sala s) {
        return switch (s.clase) {
            case DATOS -> List.of(s.en(-5, 1, 4), s.en(5, 1, -4));
            case TESORO -> List.of(s.en(0, 1, 0));
            case ENJAMBRE -> nivel > 0 ? List.of(s.en(s.n % 2 == 0 ? 7 : -7, 1, 0)) : List.of();
            default -> List.of();
        };
    }

    /** Las filas de láseres: cuatro barreras que cruzan la sala de lado a lado y se encienden por turnos. */
    public List<List<BlockPos>> laseres(Sala s) {
        List<List<BlockPos>> l = new ArrayList<>();
        Direction d = s.desde, lado = d.getClockWise();
        for (int f = 0; f < 5; f++) {
            List<BlockPos> fila = new ArrayList<>();
            int v = -8 + f * 4;
            for (int u = -s.r; u <= s.r; u++)
                for (int y = 1; y <= 3; y++)
                    if (octogono(Math.abs(u), Math.abs(v), s.r - 1))
                        fila.add(s.en(d.getStepX() * v + lado.getStepX() * u, y, d.getStepZ() * v + lado.getStepZ() * u));
            l.add(fila);
        }
        return l;
    }

    /** Las anclas que protegen al del núcleo. */
    public List<BlockPos> anclas() {
        Sala s = nucleo();
        return List.of(s.en(-12, 1, -5), s.en(12, 1, -5), s.en(-9, 1, 11), s.en(9, 1, 11));
    }

    public BlockPos salidaFinal() {
        return nucleo().en(0, 1, -12);
    }

    // ------------------------------------------------------------------ dibujarla

    private static boolean octogono(int dx, int dz, int r) {
        return Math.max(dx, dz) <= r && dx + dz <= r + r / 2 + 1;
    }

    void pintar(Pintor p) {
        for (Puente q : puentes)
            puente(p, q);
        for (Sala s : salas)
            if (p.toca(s.x - s.r - 8, s.z - s.r - 8, s.x + s.r + 8, s.z + s.r + 8))
                sala(p, s);
        for (Puente q : puentes)
            if (cerrada(q.a) && salas.get(q.b).principal)
                for (BlockPos b : barrera(q))
                    p.b(b.getX(), b.getY(), b.getZ(), CiberBlocks.BARRERA.getDefaultState());
    }

    /** El color de cada sala: el azul de siempre, el rojo de lo peligroso, el ámbar de los datos y el morado de lo raro. */
    static int tono(Clase c) {
        return switch (c) {
            case ENTRADA -> 0;
            case ENJAMBRE, LASERES -> 1;
            case DATOS -> 0;
            case TESORO -> 2;
            case SALTOS -> 3;
            case NUCLEO -> 1;
        };
    }

    private void sala(Pintor p, Sala s) {
        int t = tono(s.clase);
        BlockState suelo = CiberBlocks.suelo(t), borde = CiberBlocks.luz(t), cubo = CiberBlocks.CUBO.getDefaultState();
        boolean hueca = s.clase == Clase.SALTOS;
        for (int dx = -s.r; dx <= s.r; dx++)
            for (int dz = -s.r; dz <= s.r; dz++) {
                if (!octogono(Math.abs(dx), Math.abs(dz), s.r))
                    continue;
                boolean canto = !octogono(Math.abs(dx) + 1, Math.abs(dz), s.r) || !octogono(Math.abs(dx), Math.abs(dz) + 1, s.r);
                if (hueca) {
                    // solo queda un trozo delante de cada puente
                    if (!entrada(s, dx, dz))
                        continue;
                } else
                    // por debajo, una pirámide de cubos cada vez más pequeña
                    for (int k = 1; k <= 5; k++)
                        if (octogono(Math.abs(dx), Math.abs(dz), s.r - k * 2) && (k == 1 || azar(s.n, dx * 71 + dz * 13 + k) < 1.05f - k * 0.13f))
                            p.b(s.x + dx, s.y - k, s.z + dz, cubo);
                p.b(s.x + dx, s.y, s.z + dz, canto && !hueca ? borde : suelo);
            }
        // cubos sueltos flotando alrededor
        for (int k = 0; k < 10; k++) {
            double a = azar(s.n, 200 + k) * Mth.TWO_PI, d = s.r + 4 + azar(s.n, 220 + k) * 4;
            int x = s.x + Mth.floor(Math.cos(a) * d), z = s.z + Mth.floor(Math.sin(a) * d), y = s.y - 6 + (int) (azar(s.n, 240 + k) * 20), l = 1 + (int) (azar(s.n, 260 + k) * 2);
            if (!enPuente(x, y, z))
                p.caja(x, y, z, x + l - 1, y + l - 1, z + l - 1, k % 3 == 0 ? borde : cubo);
        }
        switch (s.clase) {
            case ENTRADA -> {
                p.caja(s.x - 2, s.y, s.z - 5, s.x + 2, s.y, s.z - 1, CiberBlocks.luz(0));
                p.b(s.x, s.y + 1, s.z - 3, CiberBlocks.SALIDA.getDefaultState());
                for (int lado = -1; lado <= 1; lado += 2)
                    torre(p, s, lado * 6, -4, 7, 0);
            }
            case ENJAMBRE -> {
                for (int[] q : new int[][] { { -6, -6 }, { 6, -6 }, { -6, 6 }, { 6, 6 } })
                    torre(p, s, q[0], q[1], 2 + (int) (azar(s.n, 300 + q[0] * 3 + q[1]) * 3), 1);
            }
            case DATOS -> {
                for (int[] q : new int[][] { { -8, -3 }, { 8, 3 }, { -3, 8 }, { 3, -8 } })
                    torre(p, s, q[0], q[1], 5 + (int) (azar(s.n, 310 + q[0] * 3 + q[1]) * 5), 0);
            }
            case TESORO -> {
                for (int[] q : new int[][] { { -4, -4 }, { 4, -4 }, { -4, 4 }, { 4, 4 } })
                    torre(p, s, q[0], q[1], 6, 2);
                p.caja(s.x - 1, s.y, s.z - 1, s.x + 1, s.y, s.z + 1, CiberBlocks.luz(2));
            }
            case SALTOS -> saltos(p, s);
            case LASERES -> {
                for (List<BlockPos> f : laseres(s))
                    for (BlockPos b : f)
                        if (b.getY() == s.y + 1)
                            p.b(b.getX(), s.y, b.getZ(), CiberBlocks.luz(1));
            }
            case NUCLEO -> {
                // anillos en el suelo, el pedestal del fondo y columnas muy altas alrededor
                for (int dx = -s.r; dx <= s.r; dx++)
                    for (int dz = -s.r; dz <= s.r; dz++) {
                        int d = Math.round(Mth.sqrt(dx * dx + dz * dz));
                        if (d == 7 || d == 14)
                            p.b(s.x + dx, s.y, s.z + dz, CiberBlocks.luz(d == 7 ? 1 : 2));
                    }
                for (int k = 0; k < 8; k++) {
                    double a = (k + 0.5) * Mth.TWO_PI / 8;
                    torre(p, s, (int) Math.round(Math.cos(a) * 16.6), (int) Math.round(Math.sin(a) * 16.6), 10 + (k * 5 % 7), k % 2 == 0 ? 1 : 2);
                }
                for (BlockPos b : anclas())
                    p.caja(b.getX() - 1, s.y, b.getZ() - 1, b.getX() + 1, s.y, b.getZ() + 1, CiberBlocks.luz(3));
            }
        }
        for (BlockPos b : nodos(s)) {
            p.b(b.getX(), b.getY() - 1, b.getZ(), CiberBlocks.luz(s.clase == Clase.TESORO ? 3 : 2));
            p.b(b.getX(), b.getY(), b.getZ(), CiberBlocks.NODO.getDefaultState().setValue(NodoBlock.BOVEDA, s.clase == Clase.TESORO));
        }
    }

    /** Una columna de datos: cubos con una tira de luz por dentro. */
    private void torre(Pintor p, Sala s, int dx, int dz, int alto, int t) {
        for (int y = 1; y <= alto; y++)
            p.b(s.x + dx, s.y + y, s.z + dz, y % 3 == 0 || y == alto ? CiberBlocks.luz(t) : CiberBlocks.CUBO.getDefaultState());
    }

    /** Si ese punto de una sala hueca es el trozo de suelo de delante de un puente. */
    private boolean entrada(Sala s, int dx, int dz) {
        for (Puente q : puentes) {
            Direction d = q.a == s.n ? q.d : q.b == s.n ? q.d.getOpposite() : null;
            if (d == null)
                continue;
            int v = dx * d.getStepX() + dz * d.getStepZ(), u = dx * d.getStepZ() + dz * d.getStepX();
            if (v >= s.r - 3 && Math.abs(u) <= 2)
                return true;
        }
        return false;
    }

    /** Los cubos por los que se salta: de cada entrada al del medio, sin pedir nunca más de tres de hueco ni más de uno hacia arriba. */
    private void saltos(Pintor p, Sala s) {
        BlockState suelo = CiberBlocks.suelo(3), luz = CiberBlocks.luz(3);
        p.caja(s.x - 2, s.y, s.z - 2, s.x + 2, s.y, s.z + 2, suelo);
        p.b(s.x, s.y, s.z, luz);
        for (Puente q : puentes) {
            Direction d = q.a == s.n ? q.d : q.b == s.n ? q.d.getOpposite() : null;
            if (d == null)
                continue;
            Direction lado = d.getClockWise();
            // entre el borde (r - 3) y el centro (2) caben dos, de 2 por 2, uno a cada lado y a distinta altura
            int[] v = { s.r - 7, 5 };
            for (int k = 0; k < 2; k++) {
                int u = (azar(s.n, 400 + d.get2DDataValue() * 7 + k) < 0.5f ? -1 : 1) * (1 + k), h = k == 0 ? 0 : azar(s.n, 420 + d.get2DDataValue()) < 0.5f ? 1 : 0;
                int x = s.x + d.getStepX() * v[k] + lado.getStepX() * u, z = s.z + d.getStepZ() * v[k] + lado.getStepZ() * u;
                p.caja(x, s.y + h, z, x + 1, s.y + h, z + 1, suelo);
                p.b(x, s.y + h, z, luz);
            }
        }
        // y otros más altos, de adorno, con algo que coger arriba si se tiene el programa de salto
        for (int k = 0; k < 5; k++) {
            double a = azar(s.n, 440 + k) * Mth.TWO_PI, r = 5 + azar(s.n, 450 + k) * 6;
            int x = s.x + (int) (Math.cos(a) * r), z = s.z + (int) (Math.sin(a) * r), y = s.y + 5 + (int) (azar(s.n, 460 + k) * 7);
            p.caja(x, y, z, x + 1, y + 1, z + 1, CiberBlocks.CUBO.getDefaultState());
        }
    }

    private boolean enPuente(int x, int y, int z) {
        for (Puente q : puentes) {
            Sala a = salas.get(q.a), b = salas.get(q.b);
            if (x >= Math.min(a.x, b.x) - 4 && x <= Math.max(a.x, b.x) + 4 && z >= Math.min(a.z, b.z) - 4 && z <= Math.max(a.z, b.z) + 4 && y > Math.min(a.y, b.y) - 4 && y < Math.max(a.y, b.y) + 7)
                return true;
        }
        return false;
    }

    /** Tres de ancho, con los cantos de luz. Sube o baja de bloque en bloque, repartido por todo lo largo. */
    private void puente(Pintor p, Puente q) {
        Sala a = salas.get(q.a), b = salas.get(q.b);
        if (!p.toca(Math.min(a.x, b.x) - 3, Math.min(a.z, b.z) - 3, Math.max(a.x, b.x) + 3, Math.max(a.z, b.z) + 3))
            return;
        int de = a.r + 1, largo = Math.abs(b.x - a.x) + Math.abs(b.z - a.z) - a.r - b.r - 1;
        Direction lado = q.d.getClockWise();
        for (int k = 0; k < largo; k++) {
            // los dos primeros y los dos últimos, llanos
            float f = largo <= 4 ? 1 : Mth.clamp((k - 1) / (float) (largo - 3), 0, 1);
            int y = a.y + Math.round((b.y - a.y) * f);
            for (int u = -2; u <= 2; u++) {
                if (Math.abs(u) == 2 && k > 0)
                    continue;
                int x = a.x + q.d.getStepX() * (de + k) + lado.getStepX() * u, z = a.z + q.d.getStepZ() * (de + k) + lado.getStepZ() * u;
                p.b(x, y, z, u == 0 ? CiberBlocks.suelo(tono(b.clase)) : CiberBlocks.luz(tono(b.clase)));
            }
        }
    }

    static final BlockState NADA = Blocks.AIR.defaultBlockState();
}
