package com.voltaje.espacio.carga;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Las torres de carga de todos los mundos y los cohetes que van de camino. Un cohete de viaje no es de ningún mundo: se guarda
 * aquí lo que lleva y, cuando llega la hora, se carga el sitio de destino y aparece bajando.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class RegistroCarga extends SavedData {

    /** Mantiene cargadas las plataformas mientras hay un cohete de carga trabajando en ellas, aunque no haya nadie en ese mundo. */
    public static final TicketController CONTROLADOR = new TicketController(VoltajeEspacio.rl("carga"));
    /** Los ticks que se tarda de un mundo a otro, además de subir y bajar. */
    public static final int VIAJE = 160;

    public static final class Torre {
        public final UUID id;
        public ResourceKey<Level> mundo;
        public BlockPos pos, plataforma;
        public String nombre;
        /** Si hay un cohete, del tipo que sea, encima de su plataforma. */
        public boolean ocupada;

        Torre(UUID id) {
            this.id = id;
        }
    }

    /** Un cohete de camino: lo que lleva, adónde va y a qué hora llega. */
    private record Vuelo(NonNullList<ItemStack> carga, int gasolina, String nombre, @Nullable UUID torre, ResourceKey<Level> mundo, BlockPos plataforma, long llega) {
    }

    private final Map<UUID, Torre> torres = new LinkedHashMap<>();
    private final List<Vuelo> vuelos = new ArrayList<>();
    /** Hasta cuándo está pedida una plataforma: hay un cohete despegando hacia ella. */
    private final Map<UUID, Long> pedidas = new HashMap<>();

    public static RegistroCarga de(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(RegistroCarga::new, RegistroCarga::leer, null), "voltaje_espacio_carga");
    }

    // ------------------------------------------------------------------ las torres

    @Nullable
    public Torre torre(@Nullable UUID id) {
        return id == null ? null : torres.get(id);
    }

    public Torre apuntar(UUID id, ServerLevel level, BlockPos pos, @Nullable BlockPos plataforma, String nombre, boolean ocupada) {
        Torre t = torres.computeIfAbsent(id, Torre::new);
        t.mundo = level.dimension();
        t.pos = pos;
        t.plataforma = plataforma;
        t.nombre = nombre;
        t.ocupada = ocupada;
        setDirty();
        return t;
    }

    public void borrar(UUID id) {
        if (torres.remove(id) != null)
            setDirty();
    }

    /** A las que se puede ir desde esa: todas las demás que tengan plataforma. */
    public List<Torre> destinos(UUID desde) {
        return torres.values().stream().filter(t -> !t.id.equals(desde) && t.plataforma != null).toList();
    }

    /** Si ya hay un cohete en esa plataforma o yendo hacia ella. */
    public boolean ocupada(Torre t, long hora) {
        return t.ocupada || vieneAlguien(t.id, hora);
    }

    public boolean vieneAlguien(UUID id, long hora) {
        return pedidas.getOrDefault(id, 0L) > hora || vuelos.stream().anyMatch(v -> id.equals(v.torre));
    }

    public void pedir(UUID id, long hasta) {
        pedidas.put(id, hasta);
    }

    // ------------------------------------------------------------------ los viajes

    void salir(NonNullList<ItemStack> carga, int gasolina, String nombre, Torre va, long hora) {
        vuelos.add(new Vuelo(carga, gasolina, nombre, va.id, va.mundo, va.plataforma, hora + VIAJE));
        pedidas.remove(va.id);
        setDirty();
    }

    @SubscribeEvent
    public static void cadaTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        if (server.getTickCount() % 5 != 0)
            return;
        RegistroCarga r = de(server);
        if (r.vuelos.isEmpty())
            return;
        long hora = server.overworld().getGameTime();
        for (Vuelo v : List.copyOf(r.vuelos)) {
            ServerLevel level = server.getLevel(v.mundo);
            if (level == null || v.llega > hora)
                continue;
            BlockPos p = v.plataforma;
            CONTROLADOR.forceChunk(level, p, p.getX() >> 4, p.getZ() >> 4, true, true);
            if (!level.isPositionEntityTicking(p))
                continue;
            CoheteCargaEntity c = EspacioRegistro.COHETE_CARGA.get().create(level);
            if (c != null) {
                c.llegar(p, v.carga, v.gasolina, v.nombre);
                level.addFreshEntity(c);
            }
            r.vuelos.remove(v);
            // hasta que se pose, la plataforma sigue pedida
            if (v.torre != null)
                r.pedir(v.torre, hora + 20 * 30);
            r.setDirty();
        }
    }

    // ------------------------------------------------------------------ guardar

    private static ResourceKey<Level> mundo(String s) {
        return ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(s));
    }

    private static RegistroCarga leer(CompoundTag tag, HolderLookup.Provider registries) {
        RegistroCarga r = new RegistroCarga();
        for (Tag x : tag.getList("Torres", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            Torre t = new Torre(c.getUUID("Id"));
            t.mundo = mundo(c.getString("Mundo"));
            t.pos = BlockPos.of(c.getLong("Pos"));
            t.plataforma = c.contains("Plataforma") ? BlockPos.of(c.getLong("Plataforma")) : null;
            t.nombre = c.getString("Nombre");
            t.ocupada = c.getBoolean("Ocupada");
            r.torres.put(t.id, t);
        }
        for (Tag x : tag.getList("Vuelos", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            NonNullList<ItemStack> carga = NonNullList.withSize(CoheteCargaEntity.HUECOS, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(c.getCompound("Carga"), carga, registries);
            r.vuelos.add(new Vuelo(carga, c.getInt("Gasolina"), c.getString("Nombre"), c.hasUUID("Torre") ? c.getUUID("Torre") : null, mundo(c.getString("Mundo")),
                    BlockPos.of(c.getLong("Plataforma")), c.getLong("Llega")));
        }
        return r;
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag l = new ListTag();
        for (Torre t : torres.values()) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", t.id);
            c.putString("Mundo", t.mundo.location().toString());
            c.putLong("Pos", t.pos.asLong());
            if (t.plataforma != null)
                c.putLong("Plataforma", t.plataforma.asLong());
            c.putString("Nombre", t.nombre);
            c.putBoolean("Ocupada", t.ocupada);
            l.add(c);
        }
        tag.put("Torres", l);
        ListTag w = new ListTag();
        for (Vuelo v : vuelos) {
            CompoundTag c = new CompoundTag();
            c.put("Carga", ContainerHelper.saveAllItems(new CompoundTag(), v.carga, registries));
            c.putInt("Gasolina", v.gasolina);
            c.putString("Nombre", v.nombre);
            if (v.torre != null)
                c.putUUID("Torre", v.torre);
            c.putString("Mundo", v.mundo.location().toString());
            c.putLong("Plataforma", v.plataforma.asLong());
            c.putLong("Llega", v.llega);
            w.add(c);
        }
        tag.put("Vuelos", w);
        return tag;
    }
}
