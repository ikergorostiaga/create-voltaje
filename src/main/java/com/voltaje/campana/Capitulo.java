package com.voltaje.campana;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;

/** Un capítulo de la campaña: un archivo de {@code data/<mod>/campana/}. Cada mod trae los suyos. */
public record Capitulo(ResourceLocation id, int orden, String titulo, String texto, ItemStack icono, int color, List<Mision> misiones) {

    static Capitulo leer(ResourceLocation id, JsonObject o) {
        List<Mision> l = new ArrayList<>();
        for (JsonElement e : GsonHelper.getAsJsonArray(o, "misiones")) {
            Mision m = Mision.leer(id.getNamespace(), e.getAsJsonObject());
            // sin nada que hacer (porque falta otro mod) no sale
            if (!m.tareas().isEmpty())
                l.add(m);
        }
        return new Capitulo(id, GsonHelper.getAsInt(o, "orden", 100), GsonHelper.getAsString(o, "titulo"), GsonHelper.getAsString(o, "texto", ""),
                Mision.pila(GsonHelper.getAsString(o, "icono"), 1), 0xFF000000 | Integer.parseInt(GsonHelper.getAsString(o, "color", "4FD8E8"), 16), List.copyOf(l));
    }
}
