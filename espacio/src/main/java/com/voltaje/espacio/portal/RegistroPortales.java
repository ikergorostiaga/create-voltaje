package com.voltaje.espacio.portal;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** Los portales estelares de todos los mundos: así desde uno se puede marcar cualquier otro, aunque esté sin cargar. */
public final class RegistroPortales extends SavedData {

    /** Mantiene cargados los dos lados mientras están abiertos. Al abrir la partida no hay ninguno abierto, así que se quitan todos. */
    public static final TicketController CONTROLADOR = new TicketController(VoltajeEspacio.rl("portales"),
            (level, ayuda) -> List.copyOf(ayuda.getBlockTickets().keySet()).forEach(ayuda::removeAllTickets));

    public record Portal(UUID id, ResourceKey<Level> mundo, BlockPos pos, String nombre) {
    }

    private final Map<UUID, Portal> portales = new LinkedHashMap<>();

    public static RegistroPortales de(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(RegistroPortales::new, RegistroPortales::leer, null), "voltaje_espacio_portales");
    }

    @Nullable
    public Portal portal(@Nullable UUID id) {
        return id == null ? null : portales.get(id);
    }

    public void apuntar(UUID id, ServerLevel level, BlockPos pos, String nombre) {
        Portal p = new Portal(id, level.dimension(), pos.immutable(), nombre);
        if (!p.equals(portales.put(id, p)))
            setDirty();
    }

    public void borrar(UUID id) {
        if (portales.remove(id) != null)
            setDirty();
    }

    /** A los que se puede ir desde ese. */
    public List<Portal> destinos(UUID desde) {
        return portales.values().stream().filter(p -> !p.id.equals(desde)).toList();
    }

    public boolean hay(String nombre) {
        return portales.values().stream().anyMatch(p -> p.nombre.equals(nombre));
    }

    private static RegistroPortales leer(CompoundTag tag, HolderLookup.Provider registries) {
        RegistroPortales r = new RegistroPortales();
        for (Tag x : tag.getList("Portales", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            UUID id = c.getUUID("Id");
            r.portales.put(id, new Portal(id, ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(c.getString("Mundo"))), BlockPos.of(c.getLong("Pos")), c.getString("Nombre")));
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag l = new ListTag();
        for (Portal p : portales.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", p.id);
            c.putString("Mundo", p.mundo.location().toString());
            c.putLong("Pos", p.pos.asLong());
            c.putString("Nombre", p.nombre);
            l.add(c);
        }
        tag.put("Portales", l);
        return tag;
    }
}
