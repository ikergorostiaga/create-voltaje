package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.annotation.Nullable;

import com.voltaje.enjambre.base.Recetario.Pide;
import com.voltaje.enjambre.base.Recetario.PideLiquido;
import com.voltaje.enjambre.base.Recetario.Receta;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

/** Cómo llegar a una cosa con lo que hay guardado: los pasos en orden y, si no se puede, lo que falta. */
public final class Plan {

    public record Paso(Receta receta, int veces) {
    }

    private static final int HONDO = 24;

    private final Recetario recetario;
    private final Set<Fluid> liquidos;
    private Map<Item, Integer> hay;
    private final Set<Item> enCurso = new HashSet<>();
    /** A cuántos pasos está cada cosa de lo que hay. Lo que no sale aquí no se puede hacer. */
    private Map<Item, Integer> pasosHasta;
    private int intentos = 1_500;

    public final List<Paso> pasos = new ArrayList<>();
    public final Map<Item, Integer> falta = new LinkedHashMap<>();
    public final Set<Fluid> faltaLiquido = new HashSet<>();
    public boolean sale;

    private Plan(Recetario r, Map<Item, Integer> hay, Set<Fluid> liquidos) {
        this.recetario = r;
        this.hay = new HashMap<>(hay);
        this.liquidos = liquidos;
    }

    /** El plan para hacer tantas de una cosa, sin contar las que ya haya. */
    public static Plan para(Recetario r, Map<Item, Integer> hay, Set<Fluid> liquidos, Item que, int cuantas) {
        return para(r, hay, liquidos, medida(r, hay, liquidos, que), que, cuantas);
    }

    /** Qué se puede llegar a hacer con lo que hay, sin contar con esa cosa. Vale para todos los planes que se hagan con lo mismo. */
    public static Map<Item, Integer> medida(Recetario r, Map<Item, Integer> hay, Set<Fluid> liquidos, @Nullable Item que) {
        Plan p = new Plan(r, hay, liquidos);
        if (que != null)
            p.hay.remove(que);
        p.pasosHasta = new HashMap<>();
        p.medir();
        return p.pasosHasta;
    }

    public static Plan para(Recetario r, Map<Item, Integer> hay, Set<Fluid> liquidos, Map<Item, Integer> medida, Item que, int cuantas) {
        Plan p = new Plan(r, hay, liquidos);
        p.pasosHasta = medida;
        p.hay.remove(que);
        p.sale = p.consigue(new Item[] { que }, cuantas, 0);
        // dos pasos iguales seguidos son uno
        for (int i = p.pasos.size() - 1; i > 0; i--)
            if (p.pasos.get(i).receta == p.pasos.get(i - 1).receta)
                p.pasos.set(i - 1, new Paso(p.pasos.get(i).receta, p.pasos.remove(i).veces + p.pasos.get(i - 1).veces));
        if (!p.sale) {
            p.pasos.clear();
            p.enCurso.clear();
            p.hay = new HashMap<>(hay);
            p.hay.remove(que);
            p.intentos = 4_000;
            p.apunta(new Item[] { que }, cuantas, 0);
        }
        return p;
    }

    /** Mira qué se puede llegar a hacer con lo que hay, y a cuántos pasos está. Así no se pierde dando vueltas entre recetas que van y vienen. */
    private void medir() {
        hay.forEach((i, n) -> {
            if (n > 0)
                pasosHasta.put(i, 0);
        });
        List<Receta> quedan = new ArrayList<>(recetario.todas());
        for (int paso = 1; paso <= HONDO; paso++) {
            Map<Item, Integer> nuevas = new HashMap<>();
            for (int k = quedan.size() - 1; k >= 0; k--) {
                Receta r = quedan.get(k);
                if (!pasosHasta.containsKey(r.sale().getItem()) && lejos(r) == Integer.MAX_VALUE)
                    continue;
                nuevas.putIfAbsent(r.sale().getItem(), paso);
                quedan.set(k, quedan.getLast());
                quedan.removeLast();
            }
            boolean algo = false;
            for (var e : nuevas.entrySet())
                algo |= pasosHasta.putIfAbsent(e.getKey(), e.getValue()) == null;
            if (!algo)
                return;
        }
    }

    /** A cuántos pasos está lo más lejano que pide, o nunca. */
    private int lejos(Receta r) {
        int n = 0;
        for (PideLiquido l : r.liquidos())
            if (!liquido(l))
                return Integer.MAX_VALUE;
        for (Pide p : r.pide()) {
            int m = Integer.MAX_VALUE;
            for (Item i : p.vale())
                m = Math.min(m, pasosHasta.getOrDefault(i, Integer.MAX_VALUE));
            if (m == Integer.MAX_VALUE)
                return m;
            n = Math.max(n, m);
        }
        return n;
    }

    /** Las recetas que se pueden hacer: primero las que solo piden cosas más cercanas, que nunca dan vueltas. */
    private List<Receta> posibles(Item i) {
        int yo = pasosHasta.getOrDefault(i, Integer.MAX_VALUE);
        List<Receta> van = new ArrayList<>(), luego = new ArrayList<>();
        for (Receta r : recetario.para(i)) {
            int n = lejos(r);
            if (n < yo)
                van.add(r);
            else if (n < Integer.MAX_VALUE)
                luego.add(r);
        }
        van.addAll(luego);
        return van;
    }

    private int coge(Item[] vale, int n) {
        for (Item i : vale) {
            int q = Math.min(n, hay.getOrDefault(i, 0));
            if (q > 0) {
                hay.merge(i, -q, Integer::sum);
                n -= q;
            }
            if (n <= 0)
                break;
        }
        return n;
    }

    /** Las maneras de conseguirlo, de la más barata a la más cara. */
    private Item[] orden(Item[] vale) {
        if (vale.length < 2)
            return vale;
        Item[] l = vale.clone();
        Arrays.sort(l, Comparator.comparingDouble(recetario::precio));
        return l.length > 5 ? Arrays.copyOf(l, 5) : l;
    }

    /** Lo mismo, pero solo con lo que se puede hacer. */
    private Item[] alcanzables(Item[] vale) {
        return orden(Arrays.stream(vale).filter(pasosHasta::containsKey).toArray(Item[]::new));
    }

    private boolean consigue(Item[] vale, int n, int hondo) {
        n = coge(vale, n);
        if (n <= 0)
            return true;
        if (hondo > HONDO)
            return false;
        for (Item i : alcanzables(vale)) {
            if (!enCurso.add(i))
                continue;
            int probadas = 0;
            for (Receta r : posibles(i)) {
                if (--intentos < 0 || ++probadas > 6)
                    break;
                int veces = Math.ceilDiv(n, r.sale().getCount()), marca = pasos.size();
                Map<Item, Integer> antes = new HashMap<>(hay);
                if (hacer(r, veces, hondo + 1)) {
                    enCurso.remove(i);
                    hay.merge(i, veces * r.sale().getCount() - n, Integer::sum);
                    return true;
                }
                hay = antes;
                while (pasos.size() > marca)
                    pasos.removeLast();
            }
            enCurso.remove(i);
        }
        return false;
    }

    private boolean liquido(PideLiquido l) {
        for (Fluid f : l.vale())
            if (liquidos.contains(f))
                return true;
        return false;
    }

    private boolean hacer(Receta r, int veces, int hondo) {
        for (PideLiquido l : r.liquidos())
            if (!liquido(l))
                return false;
        for (Pide p : r.pide())
            if (!consigue(p.vale(), p.cuanto() * veces, hondo))
                return false;
        for (ItemStack s : r.devuelve())
            hay.merge(s.getItem(), s.getCount() * veces, Integer::sum);
        pasos.add(new Paso(r, veces));
        return true;
    }

    /** Cuando no sale: sigue siempre el camino más barato y apunta lo que no haya. */
    private void apunta(Item[] vale, int n, int hondo) {
        n = coge(vale, n);
        if (n <= 0)
            return;
        Item i = orden(vale)[0];
        List<Receta> rs = recetario.para(i);
        if (hondo > 0 && recetario.basico(i) || rs.isEmpty() || hondo > HONDO || --intentos < 0 || !enCurso.add(i)) {
            falta.merge(i, n, Integer::sum);
            return;
        }
        Receta r = rs.getFirst();
        int veces = Math.ceilDiv(n, r.sale().getCount());
        for (PideLiquido l : r.liquidos())
            if (!liquido(l) && !l.vale().isEmpty())
                faltaLiquido.add(l.vale().getFirst());
        for (Pide p : r.pide())
            apunta(p.vale(), p.cuanto() * veces, hondo + 1);
        hay.merge(i, veces * r.sale().getCount() - n, Integer::sum);
        enCurso.remove(i);
    }
}
