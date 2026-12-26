package com.voltaje.campana;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/** Por dónde va un jugador en la campaña. Se guarda con él y no se pierde al morir. */
public class Progreso {

    /** Cuánto lleva de cada tarea, por misión. */
    final Map<String, int[]> cuenta = new HashMap<>();
    final Set<String> hechas = new HashSet<>(), cobradas = new HashSet<>();
    /** La misión que se ve siempre en pantalla. */
    String fijada = "";
    /** Si ya se le ha dado el libro al entrar. */
    boolean libro = false;

    public int lleva(Mision m, int tarea) {
        if (hechas.contains(m.id()))
            return m.tareas().get(tarea).cantidad();
        int[] c = cuenta.get(m.id());
        return c == null || tarea >= c.length ? 0 : Math.min(c[tarea], m.tareas().get(tarea).cantidad());
    }

    /** Apunta lo que lleva de una tarea. Nunca baja. */
    boolean apuntar(Mision m, int tarea, int cuanto) {
        int tope = Math.min(cuanto, m.tareas().get(tarea).cantidad());
        if (tope <= lleva(m, tarea))
            return false;
        int[] c = cuenta.get(m.id());
        if (c == null || c.length < m.tareas().size()) {
            int[] n = new int[m.tareas().size()];
            if (c != null)
                System.arraycopy(c, 0, n, 0, c.length);
            cuenta.put(m.id(), c = n);
        }
        c[tarea] = tope;
        return true;
    }

    boolean completa(Mision m) {
        for (int i = 0; i < m.tareas().size(); i++)
            if (lleva(m, i) < m.tareas().get(i).cantidad())
                return false;
        return true;
    }

    public boolean hecha(Mision m) {
        return hechas.contains(m.id());
    }

    public boolean cobrada(Mision m) {
        return cobradas.contains(m.id());
    }

    public String fijada() {
        return fijada;
    }

    /** Si ya se puede hacer: lo de antes está hecho (o es de un mod que no está). */
    public boolean abierta(Mision m, Set<String> existen) {
        for (String r : m.requiere())
            if (existen.contains(r) && !hechas.contains(r))
                return false;
        return true;
    }

    public CompoundTag escribir() {
        CompoundTag t = new CompoundTag(), c = new CompoundTag();
        cuenta.forEach((k, v) -> {
            if (!hechas.contains(k))
                c.putIntArray(k, v);
        });
        t.put("Cuenta", c);
        t.put("Hechas", lista(hechas));
        t.put("Cobradas", lista(cobradas));
        t.putString("Fijada", fijada);
        t.putBoolean("Libro", libro);
        return t;
    }

    public static Progreso leer(CompoundTag t) {
        Progreso p = new Progreso();
        CompoundTag c = t.getCompound("Cuenta");
        for (String k : c.getAllKeys())
            p.cuenta.put(k, c.getIntArray(k));
        for (Tag s : t.getList("Hechas", Tag.TAG_STRING))
            p.hechas.add(s.getAsString());
        for (Tag s : t.getList("Cobradas", Tag.TAG_STRING))
            p.cobradas.add(s.getAsString());
        p.fijada = t.getString("Fijada");
        p.libro = t.getBoolean("Libro");
        return p;
    }

    static ListTag lista(Iterable<String> s) {
        ListTag l = new ListTag();
        s.forEach(x -> l.add(StringTag.valueOf(x)));
        return l;
    }

    static List<String> textos(CompoundTag t, String clave) {
        return t.getList(clave, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
    }
}
