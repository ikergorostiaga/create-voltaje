package com.voltaje.enjambre.ser;

import static com.voltaje.enjambre.ser.Materia.*;

import java.util.List;

import javax.annotation.Nullable;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Lo que se puede aprender en el árbol de evolución. Cada nivel cuesta materias. */
public enum Habilidad {
    // el cuerpo
    DENSIDAD("densidad", 0, 0, null, 0, c(ALEACION, 1, PIEDRA, 12), c(PIEDRA, 48, HIERRO, 8), c(PIEDRA, 96, HIERRO, 24, CARBON, 16), c(ACERO, 16, OBSIDIANA, 6), c(NETHERITA, 1, DIAMANTE, 4)),
    METABOLISMO("metabolismo", 1, 0, "densidad", 1, c(ORGANICO, 24), c(ORGANICO, 64, ORO, 4), c(ORGANICO, 128, ORO, 16)),
    REGENERA("regenera", 2, 0, "metabolismo", 1, c(ORO, 6, CRISTAL, 8), c(ORO, 12, CRISTAL, 24, SLIME, 4), c(ORO, 24, DIAMANTE, 3)),
    CONDUCTOR("conductor", 3, 0, "densidad", 1, c(COBRE, 16, REDSTONE, 8), c(COBRE, 48, REDSTONE, 24)),
    NUCLEO("nucleo", 4, 0, "regenera", 1, c(ALEACION, 6, ORO, 12), c(DIAMANTE, 4, OBSIDIANA, 12), c(NETHERITA, 1, ENDER, 6)),
    // la mano
    GARRA("garra", 0, 1, null, 0, c(ALEACION, 1, PIEDRA, 16), c(HIERRO, 12), c(DIAMANTE, 3), c(NETHERITA, 1, OBSIDIANA, 8)),
    CRIAS("crias", 4, 1, "veta", 1, c(ALEACION, 6, REDSTONE, 24), c(ALEACION, 12, ORO, 12), c(NETHERITA, 1, ALEACION, 20)),
    AREA("area", 1, 1, "garra", 2, c(HIERRO, 24, REDSTONE, 16)),
    VETA("veta", 2, 1, "garra", 2, c(COBRE, 24, CRISTAL, 12)),
    TUNEL("tunel", 3, 1, "area", 1, c(DIAMANTE, 3, OBSIDIANA, 4)),
    // comer
    VORACIDAD("voracidad", 0, 2, null, 0, c(CARBON, 8), c(CARBON, 24, REDSTONE, 12), c(CARBON, 48, FUEGO, 6)),
    ARBOL("arbol", 1, 2, "garra", 1, c(ORGANICO, 32, HIERRO, 4)),
    ALCANCE("alcance", 2, 2, "voracidad", 1, c(SLIME, 4), c(SLIME, 12, COBRE, 24), c(ENDER, 4, SLIME, 12)),
    PIEL("piel", 3, 2, "voracidad", 1, c(ALEACION, 4, CRISTAL, 12), c(ALEACION, 10, DIAMANTE, 4)),
    COPIA("copia", 4, 2, "piel", 1, c(ORGANICO, 80, SLIME, 8), c(ORGANICO, 160, ENDER, 4)),
    // atacar
    FILO("filo", 0, 3, null, 0, c(HIERRO, 8), c(ACERO, 8, HIERRO, 24), c(DIAMANTE, 4)),
    PINCHOS("pinchos", 1, 3, "filo", 1, c(HIERRO, 12, PIEDRA, 24), c(ACERO, 12, DIAMANTE, 2)),
    TENTACULO("tentaculo", 2, 3, "filo", 1, c(COBRE, 12, ORGANICO, 32), c(SLIME, 12, ENDER, 3)),
    MARTILLO("martillo", 3, 3, "pinchos", 1, c(ACERO, 10, OBSIDIANA, 2), c(NETHERITA, 1, FUEGO, 8)),
    NUBE("nube", 4, 3, "tentaculo", 1, c(ALEACION, 4, CARBON, 24), c(ALEACION, 10, ACERO, 16), c(NETHERITA, 1, ENDER, 6)),
    // moverse
    AGIL("agil", 0, 4, null, 0, c(REDSTONE, 12), c(REDSTONE, 32, ORO, 4), c(REDSTONE, 64, ORO, 12)),
    RESORTE("resorte", 1, 4, "agil", 1, c(SLIME, 5), c(SLIME, 16, CRISTAL, 8)),
    VISION("vision", 2, 4, null, 0, c(CRISTAL, 10)),
    LIQUIDO("liquido", 3, 4, "resorte", 1, c(SLIME, 12, REDSTONE, 16), c(SLIME, 24, ENDER, 3)),
    TITAN("titan", 4, 4, "densidad", 3, c(NETHERITA, 2, ALEACION, 24), c(NETHERITA, 4, DIAMANTE, 16));

    public static final Habilidad[] TODAS = values();

    /** Lo que cuesta un nivel. */
    public record Coste(Materia materia, int cuanto) {
    }

    public final String id;
    /** El sitio en la pantalla: la columna y la fila. */
    public final int x, y;
    private final String padre;
    /** El nivel que hace falta de la de antes. */
    public final int nivelPadre;
    private final List<List<Coste>> costes;

    @SafeVarargs
    Habilidad(String id, int x, int y, @Nullable String padre, int nivelPadre, List<Coste>... costes) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.padre = padre;
        this.nivelPadre = nivelPadre;
        this.costes = List.of(costes);
    }

    private static List<Coste> c(Object... q) {
        Coste[] r = new Coste[q.length / 2];
        for (int i = 0; i < r.length; i++)
            r[i] = new Coste((Materia) q[i * 2], (Integer) q[i * 2 + 1]);
        return List.of(r);
    }

    @Nullable
    public Habilidad padre() {
        return padre == null ? null : de(padre);
    }

    @Nullable
    public static Habilidad de(String id) {
        for (Habilidad h : TODAS)
            if (h.id.equals(id))
                return h;
        return null;
    }

    public int niveles() {
        return costes.size();
    }

    /** Lo que cuesta pasar de ese nivel al siguiente. */
    public List<Coste> coste(int nivel) {
        return nivel < costes.size() ? costes.get(nivel) : List.of();
    }

    public MutableComponent texto() {
        return Component.translatable("habilidad.voltaje_enjambre." + id);
    }

    /** Lo que hace, contado para el nivel que se vaya a tener. */
    public MutableComponent explica(int nivel) {
        return Component.translatable("habilidad.voltaje_enjambre." + id + "." + Math.clamp(nivel, 1, niveles()));
    }
}
