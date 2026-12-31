package com.voltaje.cocina.carta;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

/** Algo que se hace en un puesto: un plato de la carta, o un ingrediente que hay que cocinar antes (la carne de la hamburguesa y el queso). */
public record Receta(String id, Puesto puesto, int tarda, List<Ing> lleva, @Nullable Plato plato, int da) {

    public static final List<Receta> TODAS = todas();

    private static List<Receta> todas() {
        List<Receta> l = new ArrayList<>();
        for (Plato p : Plato.TODOS)
            l.add(new Receta(p.id, p.puesto, p.tarda, p.lleva, p, 1));
        l.add(new Receta("carne_burger", Puesto.SARTEN, 140, List.of(new Ing("carne_picada")), null, 1));
        l.add(new Receta("queso", Puesto.OLLA, 200, List.of(new Ing("minecraft:milk_bucket")), null, 2));
        return List.copyOf(l);
    }

    @Nullable
    public static Receta de(String id) {
        for (Receta r : TODAS)
            if (r.id.equals(id))
                return r;
        return null;
    }

    /** Lo que le falta a esa receta con lo que ya hay puesto, o null si algo de lo puesto no es suyo. */
    @Nullable
    public List<Ing> falta(List<ItemStack> hay) {
        List<Ing> f = new ArrayList<>(lleva);
        for (ItemStack s : hay) {
            Ing usa = null;
            for (Ing i : f)
                if (i.vale(s)) {
                    usa = i;
                    break;
                }
            if (usa == null)
                return null;
            f.remove(usa);
        }
        return f;
    }

    /** La receta que se acaba de completar en ese puesto, si alguna. */
    @Nullable
    public static Receta completa(Puesto p, List<ItemStack> hay) {
        if (hay.isEmpty())
            return null;
        for (Receta r : TODAS)
            if (r.puesto == p && r.lleva.size() == hay.size()) {
                List<Ing> f = r.falta(hay);
                if (f != null && f.isEmpty())
                    return r;
            }
        return null;
    }

    /** Lo que todavía puede salir con lo que hay puesto. */
    public static List<Receta> posibles(Puesto p, List<ItemStack> hay) {
        List<Receta> l = new ArrayList<>();
        for (Receta r : TODAS)
            if (r.puesto == p && r.falta(hay) != null)
                l.add(r);
        return l;
    }

    /** Lo que sale, con esas estrellas (de 1 a 3). */
    public ItemStack salida(int estrellas) {
        if (plato != null)
            return plato.hecho(estrellas);
        ItemStack s = new ItemStack(Ing.objeto(id), da);
        // la carne de la hamburguesa se acuerda de lo bien hecha que está; el queso siempre es queso
        if (id.equals("carne_burger"))
            PlatoItem.estrellas(s, estrellas);
        return s;
    }
}
