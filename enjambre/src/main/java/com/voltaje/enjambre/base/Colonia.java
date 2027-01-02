package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.nido.NidoBlockEntity;

import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Lo que hay unido al nido por su manto: las baldosas, los edificios y por dónde va la vena de cada uno. Solo en el servidor. */
public final class Colonia {

    /** Hasta dónde llega la red y hasta dónde se extiende el manto él solo, según el nivel. */
    private static final int[] LEJOS = { 16, 28, 44, 56, 64 }, SOLO = { 5, 8, 11, 15, 19 };
    private static final int MAXIMO = 4000;
    private static final long NADA = Long.MIN_VALUE;

    private final NidoBlockEntity nido;
    private final Long2LongOpenHashMap padres = new Long2LongOpenHashMap();
    private final LongArrayList baldosas = new LongArrayList();
    public final List<EdificioBlockEntity> edificios = new ArrayList<>();
    private int falta = 5;

    public Colonia(NidoBlockEntity nido) {
        this.nido = nido;
        padres.defaultReturnValue(NADA);
    }

    public static boolean es(BlockState st) {
        return st.is(EnjambreBlocks.MANTO.get()) || st.getBlock() instanceof EdificioBlock<?>;
    }

    /** ¿Hay manto en ese sitio o justo al lado? */
    public static boolean manto(Level l, BlockPos q) {
        if (l.getBlockState(q).is(EnjambreBlocks.MANTO.get()))
            return true;
        for (Direction d : Direction.Plane.HORIZONTAL)
            for (int y = 1; y >= -1; y--)
                if (l.getBlockState(q.relative(d).above(y)).is(EnjambreBlocks.MANTO.get()))
                    return true;
        return false;
    }

    /** Pone una baldosa de manto si se puede. */
    public static boolean pon(ServerLevel l, BlockPos q) {
        if (!cabeManto(l, q))
            return false;
        l.setBlockAndUpdate(q, EnjambreBlocks.MANTO.getDefaultState());
        return true;
    }

    private static boolean cabeManto(ServerLevel l, BlockPos q) {
        if (!l.hasChunkAt(q))
            return false;
        BlockState st = l.getBlockState(q), m = EnjambreBlocks.MANTO.getDefaultState();
        return !st.is(m.getBlock()) && (st.isAir() || st.canBeReplaced() && st.getFluidState().isEmpty()) && m.canSurvive(l, q) && !es(l.getBlockState(q.below()));
    }

    public int lejos() {
        return LEJOS[Math.clamp(nido.nivel, 1, LEJOS.length) - 1];
    }

    public int solo() {
        return SOLO[Math.clamp(nido.nivel, 1, SOLO.length) - 1];
    }

    private static boolean dentro(BlockPos a, BlockPos b, int r) {
        int x = a.getX() - b.getX(), z = a.getZ() - b.getZ();
        return x * x + z * z <= r * r && Math.abs(a.getY() - b.getY()) <= r;
    }

    public boolean cabe(BlockPos q) {
        return dentro(q, nido.getBlockPos(), lejos());
    }

    public boolean tiene(BlockPos q) {
        return padres.containsKey(q.asLong());
    }

    /** ¿Toca la red, aunque él mismo todavía no esté? */
    public boolean toca(BlockPos q) {
        if (tiene(q))
            return true;
        for (Direction d : Direction.Plane.HORIZONTAL)
            for (int y = 1; y >= -1; y--)
                if (tiene(q.relative(d).above(y)))
                    return true;
        return false;
    }

    /** Una baldosa cualquiera, para quien pasee por ella. */
    @Nullable
    public BlockPos alguna(RandomSource r) {
        return baldosas.isEmpty() ? null : BlockPos.of(baldosas.getLong(r.nextInt(baldosas.size())));
    }

    /** Un sitio junto al manto donde cabe otra baldosa, sin pasarse de esa distancia. Sale antes cuanto más cerca del nido. */
    @Nullable
    public BlockPos borde(ServerLevel l, int hasta) {
        BlockPos mejor = null, casa = nido.getBlockPos();
        for (int i = 0; i < 24 && !baldosas.isEmpty(); i++) {
            BlockPos q = BlockPos.of(baldosas.getLong(l.random.nextInt(baldosas.size()))).relative(Direction.Plane.HORIZONTAL.getRandomDirection(l.random));
            for (int y = 1; y >= -1; y--) {
                BlockPos a = q.above(y);
                if (dentro(a, casa, hasta) && cabeManto(l, a) && (mejor == null || a.distSqr(casa) < mejor.distSqr(casa)))
                    mejor = a;
            }
        }
        return mejor;
    }

    /** Las que están a menos de esa distancia, de la más cercana a la más lejana. */
    public List<BlockPos> cerca(int r) {
        BlockPos casa = nido.getBlockPos();
        List<BlockPos> l = new ArrayList<>();
        for (int i = 0; i < baldosas.size(); i++)
            if (dentro(BlockPos.of(baldosas.getLong(i)), casa, r))
                l.add(BlockPos.of(baldosas.getLong(i)));
        l.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(casa)));
        return l;
    }

    public int baldosas() {
        return baldosas.size();
    }

    /** Que se mire la red otra vez enseguida. */
    public void pronto() {
        falta = Math.min(falta, 2);
    }

    public void tick(ServerLevel l) {
        if (--falta <= 0) {
            falta = 50;
            revisar(l);
        }
        if (nido.ajuste(NidoBlockEntity.CRECE) && nido.ticks % 8 == 0)
            extender(l);
    }

    /** Recorre el manto desde el nido, baldosa a baldosa. */
    public void revisar(ServerLevel l) {
        padres.clear();
        baldosas.clear();
        List<EdificioBlockEntity> antes = new ArrayList<>(edificios);
        edificios.clear();
        LongArrayFIFOQueue cola = new LongArrayFIFOQueue();
        BlockPos casa = nido.getBlockPos();
        padres.put(casa.asLong(), casa.asLong());
        cola.enqueue(casa.asLong());
        int r = lejos();
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        while (!cola.isEmpty() && padres.size() < MAXIMO) {
            long de = cola.dequeueLong();
            for (Direction d : Direction.Plane.HORIZONTAL)
                for (int y = 0; y < 3; y++) {
                    q.set(de).move(d).move(0, y == 2 ? -1 : y, 0);
                    long k = q.asLong();
                    if (padres.containsKey(k) || !dentro(q, casa, r) || !l.hasChunkAt(q))
                        continue;
                    BlockState st = l.getBlockState(q);
                    if (!es(st))
                        continue;
                    if (st.getBlock() instanceof EdificioBlock<?>) {
                        if (!(l.getBlockEntity(q) instanceof EdificioBlockEntity e) || e.dueno != null && !e.dueno.equals(nido.dueno))
                            continue;
                        edificios.add(e);
                    } else
                        baldosas.add(k);
                    padres.put(k, de);
                    cola.enqueue(k);
                    break;
                }
        }
        for (EdificioBlockEntity e : edificios)
            e.conectar(nido, camino(e.getBlockPos()));
        for (EdificioBlockEntity e : antes)
            if (!e.isRemoved() && !edificios.contains(e))
                e.soltar(nido);
    }

    /** De ese sitio al nido, pisando solo manto. */
    private long[] camino(BlockPos q) {
        LongArrayList l = new LongArrayList();
        long k = q.asLong(), casa = nido.getBlockPos().asLong();
        while (k != NADA && l.size() < 200) {
            l.add(k);
            if (k == casa)
                break;
            k = padres.get(k);
        }
        return l.toLongArray();
    }

    /** El manto se va extendiendo por el suelo, una baldosa cada vez. */
    private void extender(ServerLevel l) {
        RandomSource r = l.random;
        BlockPos casa = nido.getBlockPos();
        for (int i = 0; i < 5; i++) {
            BlockPos de = baldosas.isEmpty() || r.nextInt(6) == 0 ? casa : BlockPos.of(baldosas.getLong(r.nextInt(baldosas.size())));
            BlockPos q = de.relative(Direction.Plane.HORIZONTAL.getRandomDirection(r));
            if (!dentro(q, casa, solo()))
                continue;
            boolean cerca = dentro(q, casa, 1 + 2 * nido.nivel);
            if (!cerca && nido.masa < 15)
                return;
            for (int y = 1; y >= -1; y--)
                if (pon(l, q.above(y))) {
                    if (!cerca)
                        nido.ganar(-0.15f);
                    long k = q.above(y).asLong();
                    padres.put(k, de.asLong());
                    baldosas.add(k);
                    return;
                }
        }
    }

    /** El primer edificio de una clase que valga. */
    @Nullable
    public <T extends EdificioBlockEntity> T busca(Class<T> clase, java.util.function.Predicate<T> vale) {
        for (EdificioBlockEntity e : edificios)
            if (clase.isInstance(e) && !e.isRemoved() && e.listo() && vale.test(clase.cast(e)))
                return clase.cast(e);
        return null;
    }
}
