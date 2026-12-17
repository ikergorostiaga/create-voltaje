package com.voltaje.tubo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/**
 * Las redes de tubos: qué tubos están unidos y a qué inventarios llegan.
 * Los objetos van al momento del inventario de origen a los de destino, repartiéndose por turnos.
 */
public class TuboRed {

    public static final int MAX_TUBOS = 2048;
    private static final Map<Level, Map<BlockPos, Set<BlockPos>>> CACHE = new WeakHashMap<>();
    /** Redes que están moviendo cosas ahora mismo (para no entrar en bucles). */
    private static final ThreadLocal<Set<Set<BlockPos>>> ACTIVAS =
            ThreadLocal.withInitial(() -> Collections.newSetFromMap(new IdentityHashMap<>()));

    /** Un inventario donde la red puede meter cosas. */
    public record Destino(BlockPos tubo, Direction cara) {
        public BlockPos pos() {
            return tubo.relative(cara);
        }
    }

    public static void invalidar(Level level) {
        CACHE.remove(level);
    }

    public static Set<BlockPos> get(Level level, BlockPos inicio) {
        Map<BlockPos, Set<BlockPos>> porPos = CACHE.computeIfAbsent(level, l -> new HashMap<>());
        Set<BlockPos> red = porPos.get(inicio);
        if (red != null)
            return red;
        red = new HashSet<>();
        ArrayDeque<BlockPos> cola = new ArrayDeque<>();
        red.add(inicio.immutable());
        cola.add(inicio.immutable());
        while (!cola.isEmpty() && red.size() < MAX_TUBOS) {
            BlockPos c = cola.poll();
            BlockState st = level.getBlockState(c);
            if (!(st.getBlock() instanceof TuboBlock))
                continue;
            for (Direction d : Direction.values()) {
                if (st.getValue(TuboBlock.PROPS.get(d)) != ModoTubo.CONECTA)
                    continue;
                BlockPos n = c.relative(d);
                if (red.contains(n) || !level.isLoaded(n))
                    continue;
                BlockState ns = level.getBlockState(n);
                if (ns.getBlock() instanceof TuboBlock && ns.getValue(TuboBlock.PROPS.get(d.getOpposite())) == ModoTubo.CONECTA) {
                    red.add(n);
                    cola.add(n);
                }
            }
        }
        for (BlockPos p : red)
            porPos.put(p, red);
        return red;
    }

    /** Todos los inventarios a los que llega la red (caras "conecta" que no dan a otro tubo). */
    public static List<Destino> destinos(Level level, Set<BlockPos> red) {
        List<Destino> lista = new ArrayList<>();
        for (BlockPos t : red) {
            BlockState st = level.getBlockState(t);
            if (!(st.getBlock() instanceof TuboBlock))
                continue;
            for (Direction d : Direction.values())
                if (st.getValue(TuboBlock.PROPS.get(d)) == ModoTubo.CONECTA
                        && !(level.getBlockState(t.relative(d)).getBlock() instanceof TuboBlock))
                    lista.add(new Destino(t, d));
        }
        // Orden fijo para que el reparto por turnos sea estable
        lista.sort((a, b) -> a.pos().compareTo(b.pos()) != 0 ? a.pos().compareTo(b.pos()) : a.cara().compareTo(b.cara()));
        return lista;
    }

    private static boolean aceptaDestino(Level level, Destino d, ItemStack stack) {
        return !(level.getBlockEntity(d.tubo()) instanceof TuboBlockEntity t) || t.acepta(stack);
    }

    /**
     * Saca hasta {@code max} objetos de {@code fuente} y los reparte por la red.
     * @return cuántos se han movido
     */
    public static int mover(Level level, TuboBlockEntity origen, IItemHandler fuente, BlockPos fuentePos, int max) {
        Set<BlockPos> red = get(level, origen.getBlockPos());
        if (!ACTIVAS.get().add(red))
            return 0;
        try {
            List<Destino> ds = destinos(level, red);
            if (ds.isEmpty())
                return 0;
            int movidos = 0;
            for (int slot = 0; slot < fuente.getSlots() && movidos < max; slot++) {
                ItemStack sim = fuente.extractItem(slot, max - movidos, true);
                if (sim.isEmpty() || !origen.acepta(sim))
                    continue;
                for (int k = 0; k < ds.size() && !sim.isEmpty() && movidos < max; k++) {
                    int idx = (origen.turno + k) % ds.size();
                    Destino d = ds.get(idx);
                    if (d.pos().equals(fuentePos) || !aceptaDestino(level, d, sim))
                        continue;
                    IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, d.pos(), d.cara().getOpposite());
                    if (h == null)
                        continue;
                    ItemStack resto = ItemHandlerHelper.insertItemStacked(h, sim, true);
                    int n = sim.getCount() - resto.getCount();
                    if (n <= 0)
                        continue;
                    ItemStack real = fuente.extractItem(slot, n, false);
                    ItemStack sobra = ItemHandlerHelper.insertItemStacked(h, real, false);
                    if (!sobra.isEmpty()) {
                        sobra = fuente.insertItem(slot, sobra, false);
                        if (!sobra.isEmpty())
                            Block.popResource(level, origen.getBlockPos(), sobra);
                    }
                    movidos += real.getCount() - sobra.getCount();
                    origen.turno = (idx + 1) % ds.size();
                    sim = fuente.extractItem(slot, max - movidos, true);
                }
            }
            return movidos;
        } finally {
            ACTIVAS.get().remove(red);
        }
    }

    /** Cuando un embudo, tolva o tubo de otro mod mete algo en un tubo: se reparte por la red. */
    public static ItemStack meter(Level level, TuboBlockEntity tubo, @Nullable Direction desde, ItemStack stack, boolean simulate) {
        Set<BlockPos> red = get(level, tubo.getBlockPos());
        if (!ACTIVAS.get().add(red))
            return stack;
        try {
            List<Destino> ds = destinos(level, red);
            BlockPos fuente = desde == null ? null : tubo.getBlockPos().relative(desde);
            ItemStack resto = stack.copy();
            for (int k = 0; k < ds.size() && !resto.isEmpty(); k++) {
                int idx = (tubo.turno + k) % ds.size();
                Destino d = ds.get(idx);
                if (d.pos().equals(fuente) || !aceptaDestino(level, d, resto))
                    continue;
                IItemHandler h = level.getCapability(Capabilities.ItemHandler.BLOCK, d.pos(), d.cara().getOpposite());
                if (h == null)
                    continue;
                int antes = resto.getCount();
                resto = ItemHandlerHelper.insertItemStacked(h, resto, simulate);
                if (!simulate && resto.getCount() < antes)
                    tubo.turno = (idx + 1) % ds.size();
            }
            return resto;
        } finally {
            ACTIVAS.get().remove(red);
        }
    }
}
