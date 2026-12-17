package com.voltaje.teletransporte;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Dónde está cada teletransportador de cada canal (se guarda con el mundo). */
public class RedTeletransporte extends SavedData {

    private final Map<Integer, List<GlobalPos>> canales = new HashMap<>();

    public static RedTeletransporte get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(RedTeletransporte::new, RedTeletransporte::cargar, null), "voltaje_teletransporte");
    }

    public List<GlobalPos> canal(int canal) {
        return canales.getOrDefault(canal, List.of());
    }

    public void poner(int canal, GlobalPos pos) {
        quitar(pos);
        canales.computeIfAbsent(canal, c -> new ArrayList<>()).add(pos);
        setDirty();
    }

    public void quitar(GlobalPos pos) {
        boolean cambio = false;
        for (List<GlobalPos> l : canales.values())
            cambio |= l.remove(pos);
        if (cambio)
            setDirty();
    }

    private static RedTeletransporte cargar(CompoundTag tag, HolderLookup.Provider registries) {
        RedTeletransporte r = new RedTeletransporte();
        ListTag lista = tag.getList("Teletransportadores", Tag.TAG_COMPOUND);
        for (int i = 0; i < lista.size(); i++) {
            CompoundTag t = lista.getCompound(i);
            ResourceKey<net.minecraft.world.level.Level> dim = ResourceKey.create(Registries.DIMENSION,
                    ResourceLocation.parse(t.getString("Dim")));
            r.canales.computeIfAbsent(t.getInt("Canal"), c -> new ArrayList<>())
                    .add(GlobalPos.of(dim, BlockPos.of(t.getLong("Pos"))));
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag lista = new ListTag();
        canales.forEach((canal, l) -> {
            for (GlobalPos g : l) {
                CompoundTag t = new CompoundTag();
                t.putInt("Canal", canal);
                t.putString("Dim", g.dimension().location().toString());
                t.putLong("Pos", g.pos().asLong());
                lista.add(t);
            }
        });
        tag.put("Teletransportadores", lista);
        return tag;
    }
}
