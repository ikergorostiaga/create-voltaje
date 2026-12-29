package com.voltaje.defensa.guerra;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** Los que defienden un núcleo de guerra. Vive en {@link Guerras}, para saber quién es quién aunque el núcleo no esté cargado. */
public class Equipo {

    final GlobalPos sitio;
    ColorEquipo color = ColorEquipo.AZUL;
    /** Si puede apuntarse cualquiera. */
    boolean abierto = true;
    /** El de los fuertes que se despliegan solos. */
    boolean maquina = false;
    @Nullable
    UUID jefe;
    String nombreJefe = "";
    final Map<UUID, String> miembros = new LinkedHashMap<>();

    /** El último que le ha retado, y los segundos que le quedan para contestar. No se guarda. */
    @Nullable
    GlobalPos retador;
    int caduca = 0;

    Equipo(GlobalPos sitio) {
        this.sitio = sitio;
    }

    public String nombre() {
        return maquina ? "La Máquina" : nombreJefe.isEmpty() ? "Equipo " + color.nombre.toLowerCase(java.util.Locale.ROOT) : "Equipo de " + nombreJefe;
    }

    public ColorEquipo color() {
        return color;
    }

    public boolean es(@Nullable UUID quien) {
        return quien != null && miembros.containsKey(quien);
    }

    // ------------------------------------------------------------------ guardar

    static CompoundTag escribir(GlobalPos p) {
        CompoundTag t = new CompoundTag();
        t.putString("Mundo", p.dimension().location().toString());
        t.putLong("Pos", p.pos().asLong());
        return t;
    }

    static GlobalPos leer(CompoundTag t) {
        return GlobalPos.of(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(t.getString("Mundo"))), BlockPos.of(t.getLong("Pos")));
    }

    CompoundTag guardar() {
        CompoundTag t = escribir(sitio);
        t.putInt("Color", color.ordinal());
        t.putBoolean("Abierto", abierto);
        t.putBoolean("Maquina", maquina);
        t.putString("NombreJefe", nombreJefe);
        if (jefe != null)
            t.putUUID("Jefe", jefe);
        ListTag l = new ListTag();
        miembros.forEach((id, nombre) -> {
            CompoundTag m = new CompoundTag();
            m.putUUID("Id", id);
            m.putString("Nombre", nombre);
            l.add(m);
        });
        t.put("Miembros", l);
        return t;
    }

    static Equipo cargar(CompoundTag t) {
        Equipo e = new Equipo(leer(t));
        e.color = ColorEquipo.de(t.getInt("Color"));
        e.abierto = t.getBoolean("Abierto");
        e.maquina = t.getBoolean("Maquina");
        e.nombreJefe = t.getString("NombreJefe");
        e.jefe = t.hasUUID("Jefe") ? t.getUUID("Jefe") : null;
        ListTag l = t.getList("Miembros", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++)
            e.miembros.put(l.getCompound(i).getUUID("Id"), l.getCompound(i).getString("Nombre"));
        return e;
    }
}
