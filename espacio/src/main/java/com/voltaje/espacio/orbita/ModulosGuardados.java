package com.voltaje.espacio.orbita;

import javax.annotation.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Lo que llevan dentro los módulos que alguien ha recogido: el objeto solo lleva un número, y aquí está el módulo entero. */
class ModulosGuardados extends SavedData {

    private CompoundTag todos = new CompoundTag();

    static ModulosGuardados de(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(ModulosGuardados::new, (t, r) -> {
            ModulosGuardados m = new ModulosGuardados();
            m.todos = t.getCompound("Modulos");
            return m;
        }), "voltaje_espacio_modulos");
    }

    String poner(CompoundTag que) {
        String n = java.util.UUID.randomUUID().toString();
        todos.put(n, que);
        setDirty();
        return n;
    }

    @Nullable
    CompoundTag leer(String n) {
        return todos.contains(n) ? todos.getCompound(n) : null;
    }

    void quitar(String n) {
        if (!n.isEmpty() && todos.contains(n)) {
            todos.remove(n);
            setDirty();
        }
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider registries) {
        t.put("Modulos", todos);
        return t;
    }
}
