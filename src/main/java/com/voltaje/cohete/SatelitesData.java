package com.voltaje.cohete;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Los satélites que hay en órbita (los mismos para todo el mundo) y qué antenas los usan: cada satélite manda
 * su energía a una antena. Las antenas van por orden de llegada.
 */
public class SatelitesData extends SavedData {

    private int lanzados = 0;
    private final List<String> antenas = new ArrayList<>();

    public static SatelitesData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(SatelitesData::new, SatelitesData::cargar, null), "voltaje_satelites");
    }

    private static SatelitesData cargar(CompoundTag tag, HolderLookup.Provider registries) {
        SatelitesData d = new SatelitesData();
        d.lanzados = tag.getInt("Lanzados");
        ListTag l = tag.getList("Antenas", Tag.TAG_STRING);
        for (int i = 0; i < l.size(); i++)
            d.antenas.add(l.getString(i));
        return d;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        tag.putInt("Lanzados", lanzados);
        ListTag l = new ListTag();
        for (String s : antenas)
            l.add(StringTag.valueOf(s));
        tag.put("Antenas", l);
        return tag;
    }

    public int lanzados() {
        return lanzados;
    }

    public void lanzar() {
        lanzados++;
        setDirty();
    }

    private static String clave(Level level, BlockPos pos) {
        return level.dimension().location() + "|" + pos.asLong();
    }

    /** Qué número de antena es (0 la primera). Si no estaba apuntada, la apunta al final. */
    public int numero(Level level, BlockPos pos) {
        String k = clave(level, pos);
        int i = antenas.indexOf(k);
        if (i < 0) {
            antenas.add(k);
            setDirty();
            i = antenas.size() - 1;
        }
        return i;
    }

    public void quitar(Level level, BlockPos pos) {
        if (antenas.remove(clave(level, pos)))
            setDirty();
    }
}
