package com.voltaje.obra;

import java.util.UUID;
import java.util.regex.Pattern;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/** Cada plano escrito se guarda en su propio archivo del mundo; el objeto solo lleva el nombre del archivo. */
public class ArchivoPlano extends SavedData {

    private static final Pattern ID = Pattern.compile("[0-9a-f]{32}");
    private static final SavedData.Factory<ArchivoPlano> FABRICA = new SavedData.Factory<>(ArchivoPlano::new, ArchivoPlano::cargar, null);

    @Nullable
    private Plano plano;

    private static ArchivoPlano cargar(CompoundTag t, HolderLookup.Provider reg) {
        ArchivoPlano a = new ArchivoPlano();
        a.plano = Plano.leer(t, reg);
        return a;
    }

    @Override
    public CompoundTag save(CompoundTag t, HolderLookup.Provider reg) {
        return plano == null ? t : t.merge(plano.escribir(reg, true));
    }

    static String guardar(MinecraftServer s, Plano p) {
        String id = UUID.randomUUID().toString().replace("-", "");
        ArchivoPlano a = new ArchivoPlano();
        a.plano = p;
        a.setDirty();
        s.overworld().getDataStorage().set("voltaje_plano_" + id, a);
        return id;
    }

    @Nullable
    static Plano leer(MinecraftServer s, String id) {
        if (!ID.matcher(id).matches())
            return null;
        ArchivoPlano a = s.overworld().getDataStorage().get(FABRICA, "voltaje_plano_" + id);
        return a == null ? null : a.plano;
    }
}
