package com.voltaje.campana;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.voltaje.Voltaje;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * La campaña: los capítulos se leen de {@code data/<mod>/campana/*.json} (cada mod trae los suyos, y se pueden cambiar con un
 * datapack) y se mandan al juego de cada uno al entrar.
 */
public class Campana extends SimpleJsonResourceReloadListener {

    static final org.slf4j.Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    public static final DeferredRegister<AttachmentType<?>> DATOS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Voltaje.MOD_ID);
    public static final Supplier<AttachmentType<Progreso>> PROGRESO = DATOS.register("campana",
            () -> AttachmentType.builder(Progreso::new).serialize(new IAttachmentSerializer<CompoundTag, Progreso>() {
                @Override
                public Progreso read(IAttachmentHolder holder, CompoundTag tag, HolderLookup.Provider provider) {
                    return Progreso.leer(tag);
                }

                @Override
                public CompoundTag write(Progreso p, HolderLookup.Provider provider) {
                    return p.escribir();
                }
            }).copyOnDeath().build());

    /** Los del servidor. Los del juego de cada uno están en CampanaCliente. */
    private static volatile List<Capitulo> capitulos = List.of();
    private static volatile Set<String> existen = Set.of();
    private static volatile byte[] paquete = new byte[0];

    public Campana() {
        super(GSON, "campana");
    }

    public static void register(IEventBus bus) {
        DATOS.register(bus);
    }

    public static List<Capitulo> capitulos() {
        return capitulos;
    }

    public static Set<String> existen() {
        return existen;
    }

    static byte[] paquete() {
        return paquete;
    }

    public static Mision mision(String id) {
        for (Capitulo c : capitulos)
            for (Mision m : c.misiones())
                if (m.id().equals(id))
                    return m;
        return null;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> archivos, ResourceManager manager, ProfilerFiller profiler) {
        JsonObject todo = new JsonObject();
        archivos.forEach((id, j) -> todo.add(id.toString(), j));
        capitulos = leer(todo);
        existen = ids(capitulos);
        paquete = apretar(todo);
        LOGGER.info("Campaña: {} capítulos y {} misiones", capitulos.size(), existen.size());
    }

    public static Set<String> ids(List<Capitulo> l) {
        Set<String> s = new HashSet<>();
        for (Capitulo c : l)
            for (Mision m : c.misiones())
                s.add(m.id());
        return s;
    }

    private static List<Capitulo> leer(JsonObject todo) {
        List<Capitulo> l = new ArrayList<>();
        for (Map.Entry<String, JsonElement> e : todo.entrySet())
            try {
                l.add(Capitulo.leer(ResourceLocation.parse(e.getKey()), e.getValue().getAsJsonObject()));
            } catch (RuntimeException ex) {
                LOGGER.error("El capítulo {} de la campaña está mal", e.getKey(), ex);
            }
        l.sort(Comparator.comparingInt(Capitulo::orden));
        return List.copyOf(l);
    }

    private static byte[] apretar(JsonObject o) {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        try (GZIPOutputStream z = new GZIPOutputStream(b)) {
            z.write(GSON.toJson(o).getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return b.toByteArray();
    }

    /** En el juego: los capítulos que ha mandado el servidor. */
    public static List<Capitulo> desapretar(byte[] datos) {
        try (GZIPInputStream z = new GZIPInputStream(new ByteArrayInputStream(datos))) {
            return leer(JsonParser.parseString(new String(z.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject());
        } catch (IOException e) {
            LOGGER.error("No se ha podido leer la campaña", e);
            return List.of();
        }
    }
}
