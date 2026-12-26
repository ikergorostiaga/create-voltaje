package com.voltaje.campana;

import java.util.List;

import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Una de las cosas que pide una misión. {@code id} es el objeto (o una etiqueta con #), el bicho, la dimensión o el logro, según
 * el tipo.
 */
public record Tarea(Tipo tipo, String id, int cantidad, String texto) {

    public enum Tipo {
        /** Tenerlo encima, haberlo fabricado o haberlo puesto. */
        TENER("Consigue"),
        /** Darlo: se gasta al pulsar el botón. */
        ENTREGAR("Entrega"),
        /** Que muera cerca de ti, aunque lo mate una torreta. */
        MATAR("Derrota"),
        /** Estar en una dimensión. */
        VIAJAR("Viaja a"),
        /** Tener un logro. */
        LOGRO(""),
        /** Colocar el bloque en el mundo. */
        PONER("Coloca"),
        /** Solo leer y pulsar el botón. */
        LEER("");

        public final String verbo;

        Tipo(String verbo) {
            this.verbo = verbo;
        }
    }

    static Tarea leer(JsonObject o) {
        return new Tarea(Tipo.valueOf(GsonHelper.getAsString(o, "tipo").toUpperCase(java.util.Locale.ROOT)), GsonHelper.getAsString(o, "id", ""),
                Math.max(1, GsonHelper.getAsInt(o, "cantidad", 1)), GsonHelper.getAsString(o, "texto", ""));
    }

    /** Si nombra algo de un mod que no está puesto, la tarea no se puede hacer y se quita. */
    boolean existe() {
        return switch (tipo) {
            case TENER, ENTREGAR, PONER -> id.startsWith("#") || BuiltInRegistries.ITEM.containsKey(ResourceLocation.parse(id));
            case MATAR -> BuiltInRegistries.ENTITY_TYPE.containsKey(ResourceLocation.parse(id));
            default -> true;
        };
    }

    public boolean vale(ItemStack s) {
        if (s.isEmpty())
            return false;
        return id.startsWith("#") ? s.is(TagKey.create(Registries.ITEM, ResourceLocation.parse(id.substring(1)))) : s.is(item());
    }

    /** El objeto que pide (de una etiqueta, el primero que tenga). */
    public Item item() {
        if (tipo != Tipo.TENER && tipo != Tipo.ENTREGAR && tipo != Tipo.PONER)
            return Items.AIR;
        List<Item> l = items();
        return l.isEmpty() ? Items.AIR : l.get(0);
    }

    public List<Item> items() {
        if (!id.startsWith("#"))
            return List.of(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
        return BuiltInRegistries.ITEM.getTag(TagKey.create(Registries.ITEM, ResourceLocation.parse(id.substring(1))))
                .map(t -> t.stream().map(h -> h.value()).toList()).orElse(List.of());
    }

    /** Lo que se lee en la lista de tareas. */
    public String nombre() {
        if (!texto.isEmpty())
            return texto;
        return switch (tipo) {
            case TENER, ENTREGAR, PONER -> tipo.verbo + " " + item().getDescription().getString();
            case MATAR -> tipo.verbo + " " + BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(id)).getDescription().getString();
            default -> tipo.verbo + " " + id;
        };
    }
}
