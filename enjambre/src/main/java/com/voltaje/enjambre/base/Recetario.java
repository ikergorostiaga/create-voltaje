package com.voltaje.enjambre.base;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.deployer.ItemApplicationRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedAssemblyRecipe;
import com.simibubi.create.content.processing.sequenced.SequencedRecipe;
import com.voltaje.VoltajeItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

/** Todas las recetas que la fábrica sabe hacer, las de siempre y las de Create, ordenadas por lo que cuestan. */
public final class Recetario {

    /** Cómo se hace: decide lo que tarda, lo que gasta y cómo se mueve la fábrica. */
    public enum Modo {
        MESA(10, 200, 0), HORNO(40, 800, 1), PRENSA(20, 500, 2), MEZCLA(36, 900, 3), CORTE(20, 500, 4), TRITURA(40, 1_000, 2), LAVA(30, 500, 3), MONTA(24, 600, 5), GRANDE(60, 2_500, 5), SERIE(160, 9_000, 5);

        public final int tarda, fe, dibujo;

        Modo(int tarda, int fe, int dibujo) {
            this.tarda = tarda;
            this.fe = fe;
            this.dibujo = dibujo;
        }

        public Component texto() {
            return Component.translatable("modo.voltaje_enjambre." + name().toLowerCase(java.util.Locale.ROOT));
        }
    }

    /** Una de las cosas que pide una receta: vale cualquiera de esas, y hacen falta tantas. */
    public record Pide(Item[] vale, int cuanto) {
    }

    public record PideLiquido(List<Fluid> vale, int cuanto) {
    }

    public record Receta(ResourceLocation id, Modo modo, int calor, List<Pide> pide, List<PideLiquido> liquidos, ItemStack sale, List<ItemStack> devuelve, List<ProcessingOutput> extra, float suerte, List<ProcessingOutput> sobras) {
        public int fe() {
            return modo.fe * (calor == 2 ? 5 : calor == 1 ? 2 : 1);
        }

        /** Lo que sale de más, echándolo a suertes. */
        public List<ItemStack> echa(RandomSource r, int veces) {
            List<ItemStack> l = new ArrayList<>();
            for (ProcessingOutput o : extra)
                for (int i = 0; i < veces; i++) {
                    ItemStack s = o.rollOutput(r);
                    if (!s.isEmpty())
                        l.add(s);
                }
            return l;
        }
    }

    private static final Map<RecipeManager, Recetario> HECHOS = new WeakHashMap<>();

    private final Map<Item, List<Receta>> recetas = new HashMap<>();
    private List<Receta> todas;
    private final Map<Item, Float> precios = new HashMap<>();
    private final Set<Item> basicos = new HashSet<>();

    public static Recetario de(Level l) {
        synchronized (HECHOS) {
            return HECHOS.computeIfAbsent(l.getRecipeManager(), x -> new Recetario(x, l.registryAccess()));
        }
    }

    /** Las recetas han cambiado (al recargar los datos). */
    public static void olvidar() {
        synchronized (HECHOS) {
            HECHOS.clear();
        }
    }

    private Recetario(RecipeManager m, HolderLookup.Provider r) {
        for (RecipeHolder<?> h : m.getRecipes())
            try {
                leer(h, r);
            } catch (RuntimeException e) {
                // una receta rara de otro mod no puede estropear las demás
            }
        // lo del horno de arco, que no tiene receta escrita
        poner(new Receta(ResourceLocation.fromNamespaceAndPath("voltaje", "horno_arco"), Modo.HORNO, 1, List.of(new Pide(new Item[] { Items.IRON_INGOT }, 1), new Pide(new Item[] { Items.COAL, Items.CHARCOAL }, 1)), List.of(),
                new ItemStack(VoltajeItems.LINGOTE_ACERO.get()), List.of(), List.of(), 1, List.of()));
        tasar();
        Comparator<Receta> barata = Comparator.comparingDouble(this::precio);
        for (List<Receta> l : recetas.values())
            l.sort(barata);
    }

    private void poner(Receta r) {
        if (r.sale.isEmpty() || !Almacen.normal(r.sale))
            return;
        for (Pide p : r.pide)
            if (p.vale.length == 0 || p.vale.length == 1 && p.vale[0] == r.sale.getItem())
                return;
        recetas.computeIfAbsent(r.sale.getItem(), x -> new ArrayList<>()).add(r);
    }

    private static List<Pide> juntar(Iterable<Ingredient> is, int veces) {
        List<Pide> l = new ArrayList<>();
        for (Ingredient i : is) {
            if (i.isEmpty())
                continue;
            Item[] v = Arrays.stream(i.getItems()).filter(Almacen::normal).map(ItemStack::getItem).distinct().toArray(Item[]::new);
            boolean ya = false;
            for (int k = 0; k < l.size() && !ya; k++)
                if (Arrays.equals(l.get(k).vale, v)) {
                    l.set(k, new Pide(v, l.get(k).cuanto + veces));
                    ya = true;
                }
            if (!ya)
                l.add(new Pide(v, veces));
        }
        return l;
    }

    private static void liquidos(List<PideLiquido> l, ProcessingRecipe<?, ?> p, int veces) {
        for (SizedFluidIngredient f : p.getFluidIngredients())
            l.add(new PideLiquido(Arrays.stream(f.getFluids()).map(FluidStack::getFluid).distinct().toList(), f.amount() * veces));
    }

    @Nullable
    private static Modo modo(RecipeType<?> t) {
        if (t == RecipeType.SMELTING || t == RecipeType.BLASTING)
            return Modo.HORNO;
        if (t == RecipeType.STONECUTTING || t == AllRecipeTypes.CUTTING.getType())
            return Modo.CORTE;
        if (t == AllRecipeTypes.PRESSING.getType() || t == AllRecipeTypes.COMPACTING.getType())
            return Modo.PRENSA;
        if (t == AllRecipeTypes.MIXING.getType())
            return Modo.MEZCLA;
        if (t == AllRecipeTypes.CRUSHING.getType() || t == AllRecipeTypes.MILLING.getType())
            return Modo.TRITURA;
        if (t == AllRecipeTypes.SPLASHING.getType() || t == AllRecipeTypes.HAUNTING.getType())
            return Modo.LAVA;
        if (t == AllRecipeTypes.DEPLOYING.getType() || t == AllRecipeTypes.ITEM_APPLICATION.getType() || t == AllRecipeTypes.FILLING.getType() || t == AllRecipeTypes.SANDPAPER_POLISHING.getType())
            return Modo.MONTA;
        return null;
    }

    private void leer(RecipeHolder<?> h, HolderLookup.Provider r) {
        Recipe<?> x = h.value();
        RecipeType<?> t = x.getType();
        if (x instanceof SequencedAssemblyRecipe s) {
            serie(h.id(), s, r);
            return;
        }
        if (x.isSpecial() && !(x instanceof ProcessingRecipe<?, ?>))
            return;
        if (x instanceof ProcessingRecipe<?, ?> p) {
            Modo m = modo(t);
            if (m == null)
                return;
            List<ProcessingOutput> extra = new ArrayList<>();
            ItemStack sale = ItemStack.EMPTY;
            for (ProcessingOutput o : p.getRollableResults())
                if (sale.isEmpty() && o.getChance() >= 1)
                    sale = o.getStack().copy();
                else
                    extra.add(o);
            List<Ingredient> is = new ArrayList<>(p.getIngredients());
            // lo que sujeta el desplegador y no se gasta no hace falta tenerlo
            if (x instanceof ItemApplicationRecipe a && a.shouldKeepHeldItem() && is.size() > 1)
                is.remove(1);
            List<PideLiquido> ls = new ArrayList<>();
            liquidos(ls, p, 1);
            int calor = p.getRequiredHeat() == HeatCondition.SUPERHEATED ? 2 : p.getRequiredHeat() == HeatCondition.HEATED ? 1 : 0;
            poner(new Receta(h.id(), m, calor, juntar(is, 1), ls, sale, List.of(), extra, 1, List.of()));
            return;
        }
        Modo m = t == RecipeType.CRAFTING ? Modo.MESA : t == AllRecipeTypes.MECHANICAL_CRAFTING.getType() ? Modo.GRANDE : modo(t);
        if (m == null)
            return;
        List<Pide> pide = juntar(x.getIngredients(), 1);
        if (pide.isEmpty())
            return;
        List<ItemStack> devuelve = new ArrayList<>();
        if (m == Modo.MESA)
            for (Pide p : pide)
                if (p.vale.length == 1 && p.vale[0].hasCraftingRemainingItem())
                    devuelve.add(new ItemStack(p.vale[0].getCraftingRemainingItem(), p.cuanto));
        poner(new Receta(h.id(), m, 0, pide, List.of(), x.getResultItem(r).copy(), devuelve, List.of(), 1, List.of()));
    }

    /** Un montaje en serie, con todas sus vueltas de una vez. */
    private void serie(ResourceLocation id, SequencedAssemblyRecipe s, HolderLookup.Provider r) {
        NonNullList<Ingredient> uno = NonNullList.create();
        uno.add(s.getIngredient());
        List<Pide> pide = new ArrayList<>(juntar(uno, 1));
        List<Ingredient> cada = new ArrayList<>();
        List<PideLiquido> ls = new ArrayList<>();
        for (SequencedRecipe<?> q : s.getSequence()) {
            ProcessingRecipe<?, ?> p = q.getRecipe();
            if (!(p instanceof ItemApplicationRecipe a && a.shouldKeepHeldItem()))
                for (int i = 1; i < p.getIngredients().size(); i++)
                    cada.add(p.getIngredients().get(i));
            liquidos(ls, p, s.getLoops());
        }
        pide.addAll(juntar(cada, s.getLoops()));
        float suma = 0;
        for (ProcessingOutput o : s.resultPool)
            suma += o.getChance();
        ProcessingOutput uno0 = s.resultPool.get(0);
        poner(new Receta(id, Modo.SERIE, 0, pide, ls, uno0.getStack().copy(), List.of(), List.of(), suma <= 0 ? 1 : uno0.getChance() / suma, List.copyOf(s.resultPool.subList(1, s.resultPool.size()))));
    }

    // ------------------------------------------------------------------ cuánto cuesta cada cosa

    private void fijo(TagKey<Item> t, float n) {
        BuiltInRegistries.ITEM.getTag(t).ifPresent(x -> x.forEach(i -> {
            basicos.add(i.value());
            precios.merge(i.value(), n, Math::min);
        }));
    }

    private void tasar() {
        fijo(Tags.Items.RAW_MATERIALS, 2);
        fijo(ItemTags.LOGS, 1);
        fijo(Tags.Items.COBBLESTONES, 0.5f);
        fijo(Tags.Items.STONES, 0.6f);
        fijo(ItemTags.DIRT, 0.5f);
        fijo(Tags.Items.SANDS, 0.5f);
        fijo(Tags.Items.GRAVELS, 0.5f);
        fijo(Tags.Items.GEMS, 5);
        fijo(Tags.Items.DUSTS_REDSTONE, 2);
        fijo(Tags.Items.DUSTS_GLOWSTONE, 3);
        fijo(ItemTags.COALS, 2);
        fijo(Tags.Items.ORES, 4);
        fijo(Tags.Items.CROPS, 2);
        fijo(Tags.Items.STRINGS, 3);
        fijo(Tags.Items.LEATHERS, 3);
        precios.merge(Items.DIAMOND, 20f, (a, b) -> b);
        precios.merge(Items.EMERALD, 20f, (a, b) -> b);
        Set<Item> usados = new HashSet<>();
        for (List<Receta> l : recetas.values())
            for (Receta q : l)
                for (Pide p : q.pide)
                    usados.addAll(Arrays.asList(p.vale));
        for (Item i : usados)
            if (!recetas.containsKey(i))
                precios.putIfAbsent(i, 9f);
        for (int vuelta = 0; vuelta < 14; vuelta++) {
            boolean cambia = false;
            for (var e : recetas.entrySet())
                for (Receta q : e.getValue()) {
                    float n = precio(q);
                    if (n < precios.getOrDefault(e.getKey(), Float.MAX_VALUE) - 1e-3f) {
                        precios.put(e.getKey(), n);
                        cambia = true;
                    }
                }
            if (!cambia)
                break;
        }
        // un lingote que se saca fundiendo lo que da la mina no hace falta explicarlo más
        for (var e : recetas.entrySet()) {
            Item i = e.getKey();
            if (i.builtInRegistryHolder().is(Tags.Items.INGOTS) && e.getValue().stream().min(Comparator.comparingDouble(this::precio)).filter(q -> q.modo == Modo.HORNO && q.calor == 0).isPresent())
                basicos.add(i);
        }
    }

    public float precio(Item i) {
        return precios.getOrDefault(i, Float.MAX_VALUE);
    }

    private float precio(Receta r) {
        float n = 0.1f + 0.02f * r.modo.tarda / 10f + r.calor * 0.5f;
        for (Pide p : r.pide) {
            float m = Float.MAX_VALUE;
            for (Item i : p.vale)
                m = Math.min(m, precio(i));
            if (m == Float.MAX_VALUE)
                return m;
            n += m * p.cuanto;
        }
        for (PideLiquido l : r.liquidos)
            n += l.cuanto / 500f;
        return n / (r.sale.getCount() * Math.max(0.01f, r.suerte));
    }

    // ------------------------------------------------------------------ preguntar

    /** Todas las recetas, una detrás de otra. */
    public List<Receta> todas() {
        if (todas == null)
            todas = recetas.values().stream().flatMap(List::stream).toList();
        return todas;
    }

    public List<Receta> para(Item i) {
        return recetas.getOrDefault(i, List.of());
    }

    /** ¿Es de lo que se saca de la mina o del campo, y no hace falta decir con qué se hace? */
    public boolean basico(Item i) {
        return basicos.contains(i) || !recetas.containsKey(i);
    }

    /** Todo lo que se puede pedir. */
    public List<Item> todo() {
        List<Item> l = new ArrayList<>();
        for (Item i : BuiltInRegistries.ITEM)
            if (recetas.containsKey(i) && precio(i) < Float.MAX_VALUE)
                l.add(i);
        return l;
    }

    public int cuantas() {
        Map<Receta, Boolean> v = new IdentityHashMap<>();
        for (List<Receta> l : recetas.values())
            for (Receta r : l)
                v.put(r, true);
        return v.size();
    }
}
