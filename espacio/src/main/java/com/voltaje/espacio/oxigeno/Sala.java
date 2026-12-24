package com.voltaje.espacio.oxigeno;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.VoltajeEspacio;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import it.unimi.dsi.fastutil.longs.LongSets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * El hueco cerrado donde está un generador de oxígeno: se recorre el aire desde sus lados hasta las paredes. Las habitaciones
 * que se tocan por una puerta cerrada cuentan juntas, y si dentro hay varios generadores se reparten los bloques.
 */
public final class Sala {

    /** Los bloques de aire que llena cada generador, y lo más grande que puede ser una base. */
    public static final int POR_GENERADOR = 200, MAX = 6_000;
    /** Los que no dejan pasar el aire aunque no llenen su hueco (cables, tubos, cristales finos...). */
    private static final TagKey<Block> ESTANCO = BlockTags.create(VoltajeEspacio.rl("estanco"));
    /** Los que se cruzan andando y aun así paran el aire (el muro de energía). */
    private static final TagKey<Block> CORTINA = BlockTags.create(VoltajeEspacio.rl("cortina_de_aire"));
    /** Las puertas: cerradas, unen las habitaciones de los dos lados. */
    private static final TagKey<Block> PUERTA = BlockTags.create(VoltajeEspacio.rl("puertas"));
    private static final Direction[] LADOS = Direction.values();
    private static final Map<Level, List<Sala>> VISTAS = new WeakHashMap<>();

    private final LongOpenHashSet dentro = new LongOpenHashSet();
    private final List<BlockPos> generadores = new ArrayList<>();
    private final Map<BlockPos, LongOpenHashSet> reparto = new HashMap<>();
    private final long caduca;
    @Nullable
    private BlockPos fuga;

    /** Lo que se recorre de una vez, sin cruzar puertas cerradas. */
    private static class Trozo {
        final LongOpenHashSet celdas = new LongOpenHashSet();
        final List<BlockPos> puertas = new ArrayList<>(), generadores = new ArrayList<>();
        boolean abierto;
        @Nullable
        BlockPos fuga;
    }

    /** La sala de ese generador. Si ya la ha mirado hace poco otro de los suyos, es la misma. */
    static Sala de(ServerLevel level, BlockPos generador) {
        List<Sala> vistas = VISTAS.computeIfAbsent(level, l -> new ArrayList<>());
        long ahora = level.getGameTime();
        vistas.removeIf(s -> s.caduca <= ahora || s.caduca > ahora + 200);
        for (Sala s : vistas)
            if (s.generadores.contains(generador))
                return s;
        Sala s = new Sala(level, generador.immutable());
        vistas.add(s);
        return s;
    }

    /** Han puesto o quitado un generador: hay que volver a mirar. */
    static void olvidar(Level level) {
        List<Sala> vistas = VISTAS.get(level);
        if (vistas != null)
            vistas.clear();
    }

    private Sala(ServerLevel level, BlockPos generador) {
        LongOpenHashSet fuera = new LongOpenHashSet();
        ArrayDeque<BlockPos> probar = new ArrayDeque<>();
        boolean grande = false;
        generadores.add(generador);
        alrededor(generador, probar);
        while (!probar.isEmpty()) {
            BlockPos desde = probar.poll();
            if (dentro.contains(desde.asLong()) || fuera.contains(desde.asLong()) || !cabe(level, desde))
                continue;
            Trozo t = recorrer(level, desde, MAX - dentro.size());
            if (t.abierto) {
                fuera.addAll(t.celdas);
                grande |= t.fuga == null;
                if (fuga == null)
                    fuga = t.fuga;
                continue;
            }
            dentro.addAll(t.celdas);
            probar.addAll(t.puertas);
            for (BlockPos g : t.generadores)
                if (!generadores.contains(g)) {
                    generadores.add(g);
                    alrededor(g, probar);
                }
        }
        // un rincón de nada debajo o detrás del generador no es una habitación si por otro lado da al exterior
        if (dentro.size() < 4 && !fuera.isEmpty()) {
            dentro.clear();
            generadores.clear();
            generadores.add(generador);
        }
        if (cerrada()) {
            fuga = null;
            repartir(level);
        }
        caduca = level.getGameTime() + (grande ? 60 : 20 + dentro.size() / 100);
    }

    private static void alrededor(BlockPos generador, ArrayDeque<BlockPos> probar) {
        for (Direction d : LADOS)
            probar.add(generador.relative(d));
    }

    // ------------------------------------------------------------------ por dónde pasa el aire

    private static boolean estanco(BlockState st, VoxelShape forma) {
        return !st.getFluidState().isEmpty() || st.is(CORTINA) || !forma.isEmpty() && st.is(ESTANCO);
    }

    /** Si en ese hueco puede haber aire. */
    private static boolean cabe(Level level, BlockPos p) {
        if (level.isOutsideBuildHeight(p) || !level.isLoaded(p))
            return false;
        BlockState st = level.getBlockState(p);
        if (st.isAir())
            return true;
        VoxelShape forma = st.getCollisionShape(level, p);
        return !estanco(st, forma) && !Block.isShapeFullBlock(forma);
    }

    /** Si el aire de ese hueco puede salir (o entrar) por ese lado suyo. */
    private static boolean pasa(Level level, BlockPos p, Direction lado) {
        BlockState st = level.getBlockState(p);
        if (st.isAir())
            return true;
        VoxelShape forma = st.getCollisionShape(level, p);
        return !estanco(st, forma) && !Block.isFaceFull(forma, lado);
    }

    /** Si el aire puede pasar de un hueco al de al lado. */
    public static boolean pasa(Level level, BlockPos de, BlockPos a, Direction hacia) {
        return pasa(level, de, hacia) && pasa(level, a, hacia.getOpposite());
    }

    /** Si encima de ese hueco no hay nada que tape el cielo. */
    private static boolean alCielo(Level level, BlockPos p) {
        if (p.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()))
            return false;
        // el mapa de alturas no cuenta los bloques finos, como un cable en el techo
        BlockPos.MutableBlockPos q = p.mutable();
        for (int i = 0; i < 48; i++) {
            if (!pasa(level, q, Direction.UP))
                return false;
            q.move(Direction.UP);
            if (level.isOutsideBuildHeight(q))
                return true;
            if (!pasa(level, q, Direction.DOWN))
                return false;
        }
        return true;
    }

    private static Trozo recorrer(Level level, BlockPos desde, int max) {
        Trozo t = new Trozo();
        LongArrayFIFOQueue cola = new LongArrayFIFOQueue();
        t.celdas.add(desde.asLong());
        cola.enqueue(desde.asLong());
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(), q = new BlockPos.MutableBlockPos();
        while (!cola.isEmpty()) {
            p.set(cola.dequeueLong());
            if (alCielo(level, p)) {
                t.abierto = true;
                t.fuga = p.immutable();
                return t;
            }
            for (Direction d : LADOS) {
                q.setWithOffset(p, d);
                long clave = q.asLong();
                // lo que no está cargado cuenta como pared: allí no hay nadie
                if (t.celdas.contains(clave) || level.isOutsideBuildHeight(q) || !level.isLoaded(q))
                    continue;
                BlockState st = level.getBlockState(q);
                if (EspacioBlocks.GENERADOR_OXIGENO.has(st)) {
                    t.generadores.add(q.immutable());
                    continue;
                }
                if (!pasa(level, p, q, d)) {
                    if (st.is(PUERTA) || level.getBlockState(p).is(PUERTA)) {
                        t.puertas.add(q.immutable());
                        t.puertas.add(q.relative(d));
                    }
                    continue;
                }
                if (t.celdas.size() >= max) {
                    t.abierto = true;
                    return t;
                }
                t.celdas.add(clave);
                cola.enqueue(clave);
            }
        }
        return t;
    }

    // ------------------------------------------------------------------ el reparto

    /** A cada generador que puede trabajar le tocan los bloques que tiene más cerca, por turnos y hasta 200. */
    private void repartir(ServerLevel level) {
        List<BlockPos> vivos = generadores.stream().filter(g -> level.getBlockEntity(g) instanceof GeneradorOxigenoBlockEntity o && o.puede())
                .sorted(Comparator.comparingLong(BlockPos::asLong)).toList();
        LongOpenHashSet libres = new LongOpenHashSet(dentro);
        List<LongArrayFIFOQueue> colas = new ArrayList<>();
        for (BlockPos g : vivos) {
            LongArrayFIFOQueue cola = new LongArrayFIFOQueue();
            vecinas(g.asLong(), libres, cola);
            colas.add(cola);
            reparto.put(g, new LongOpenHashSet());
        }
        for (boolean sigue = true; sigue;) {
            sigue = false;
            for (int i = 0; i < vivos.size(); i++) {
                LongOpenHashSet suyas = reparto.get(vivos.get(i));
                LongArrayFIFOQueue cola = colas.get(i);
                while (suyas.size() < POR_GENERADOR && !cola.isEmpty()) {
                    long c = cola.dequeueLong();
                    if (!libres.remove(c))
                        continue;
                    suyas.add(c);
                    vecinas(c, libres, cola);
                    sigue = true;
                    break;
                }
            }
        }
        // a los que se han quedado encajonados entre otros les toca lo que falte, aunque les pille lejos
        LongArrayFIFOQueue cola = new LongArrayFIFOQueue();
        for (LongOpenHashSet suyas : reparto.values())
            for (LongIterator it = suyas.iterator(); it.hasNext();)
                vecinas(it.nextLong(), libres, cola);
        for (BlockPos g : vivos) {
            LongOpenHashSet suyas = reparto.get(g);
            while (suyas.size() < POR_GENERADOR && !libres.isEmpty()) {
                long c = cola.isEmpty() ? libres.iterator().nextLong() : cola.dequeueLong();
                if (!libres.remove(c))
                    continue;
                suyas.add(c);
                vecinas(c, libres, cola);
            }
        }
    }

    private static void vecinas(long celda, LongSet libres, LongArrayFIFOQueue cola) {
        for (Direction d : LADOS) {
            long v = BlockPos.offset(celda, d);
            if (libres.contains(v))
                cola.enqueue(v);
        }
    }

    // ------------------------------------------------------------------ lo que se sabe de ella

    boolean cerrada() {
        return !dentro.isEmpty();
    }

    /** Los bloques de aire que tiene. */
    int volumen() {
        return dentro.size();
    }

    /** Los generadores que hay dentro con agua y energía. */
    int activos() {
        return reparto.size();
    }

    /** Lo que le toca llenar a ese generador. */
    LongSet celdas(BlockPos generador) {
        LongSet s = reparto.get(generador);
        return s == null ? LongSets.EMPTY_SET : s;
    }

    /** Por dónde se escapa el aire, o null si no se sabe (es demasiado grande) o está cerrada. */
    @Nullable
    BlockPos fuga() {
        return fuga;
    }

    static int hacenFalta(int volumen) {
        return (volumen + POR_GENERADOR - 1) / POR_GENERADOR;
    }
}
