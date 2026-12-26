package com.voltaje.campana;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

/** Una misión del libro: dónde sale en el mapa, qué hay que tener hecho antes, qué pide y qué da. */
public record Mision(String id, String titulo, String texto, ItemStack icono, float x, float y, boolean grande, List<String> requiere,
        List<Tarea> tareas, List<ItemStack> premios, int xp) {

    static Mision leer(String espacio, JsonObject o) {
        List<String> requiere = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "requiere", new com.google.gson.JsonArray()))
            requiere.add(completo(espacio, e.getAsString()));
        List<Tarea> tareas = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "tareas")) {
            Tarea t = Tarea.leer(e.getAsJsonObject());
            if (t.existe())
                tareas.add(t);
            else
                Campana.LOGGER.error("La misión {} pide {}, que no existe", GsonHelper.getAsString(o, "id"), t.id());
        }
        List<ItemStack> premios = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "premios", new com.google.gson.JsonArray())) {
            JsonObject p = e.getAsJsonObject();
            ItemStack s = pila(GsonHelper.getAsString(p, "id"), GsonHelper.getAsInt(p, "cantidad", 1));
            if (!s.isEmpty())
                premios.add(s);
            else
                Campana.LOGGER.error("La misión {} da {}, que no existe", GsonHelper.getAsString(o, "id"), GsonHelper.getAsString(p, "id"));
        }
        return new Mision(completo(espacio, GsonHelper.getAsString(o, "id")), GsonHelper.getAsString(o, "titulo"), GsonHelper.getAsString(o, "texto"),
                pila(GsonHelper.getAsString(o, "icono"), 1), GsonHelper.getAsFloat(o, "x"), GsonHelper.getAsFloat(o, "y"),
                GsonHelper.getAsBoolean(o, "grande", false), List.copyOf(requiere), List.copyOf(tareas), List.copyOf(premios), GsonHelper.getAsInt(o, "xp", 0));
    }

    private static String completo(String espacio, String id) {
        return id.indexOf(':') >= 0 ? id : espacio + ":" + id;
    }

    static ItemStack pila(String id, int cantidad) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)), cantidad);
    }
}
