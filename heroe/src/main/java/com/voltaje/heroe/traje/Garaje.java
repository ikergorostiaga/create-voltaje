package com.voltaje.heroe.traje;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Dónde hay trajes guardados en este mundo, para poder llamarlos desde lejos. */
public class Garaje extends SavedData {

    private final Set<BlockPos> sitios = new LinkedHashSet<>();

    public static Garaje de(ServerLevel l) {
        return l.getDataStorage().computeIfAbsent(new Factory<>(Garaje::new, Garaje::leer, null), "voltaje_heroe_garaje");
    }

    private static Garaje leer(CompoundTag t, HolderLookup.Provider r) {
        Garaje g = new Garaje();
        Arrays.stream(t.getLongArray("Sitios")).forEach(x -> g.sitios.add(BlockPos.of(x)));
        return g;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider r) {
        t.putLongArray("Sitios", sitios.stream().mapToLong(BlockPos::asLong).toArray());
        return t;
    }

    public void apuntar(BlockPos p, boolean hay) {
        if (hay ? sitios.add(p.immutable()) : sitios.remove(p))
            setDirty();
    }

    /** El más cercano que tenga un traje que funcione. Carga su trozo de mundo si hace falta. */
    @Nullable
    public BlockPos buscar(ServerLevel l, BlockPos desde) {
        List<BlockPos> todos = new ArrayList<>(sitios);
        todos.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(desde)));
        for (BlockPos p : todos) {
            if (l.getChunkAt(p).getBlockEntity(p) instanceof GuardaTraje g) {
                if (!g.elTraje().isEmpty())
                    return p;
            } else
                apuntar(p, false);
        }
        return null;
    }
}
