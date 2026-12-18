package com.voltaje.red;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;

/**
 * El autocrafteo de la red: fabrica lo que le pidas con lo que hay en los cofres de la red, y si falta alguna pieza
 * intermedia (tablones, palos, lingotes de un bloque...) la fabrica también. Trabaja con los objetos de verdad: si a
 * mitad de camino falta algo, devuelve todo a la red tal como estaba.
 */
public final class AutocrafteoRed {

    private AutocrafteoRed() {
    }

    private static final int PROFUNDIDAD = 8;
    private static final int MAX_INTENTOS = 6000;

    private static WeakReference<RecipeManager> indiceDe = new WeakReference<>(null);
    private static Map<Item, List<RecipeHolder<CraftingRecipe>>> indice = Map.of();

    /** Las recetas de la mesa de crafteo, por el objeto que fabrican. */
    public static Map<Item, List<RecipeHolder<CraftingRecipe>>> indice(ServerLevel level) {
        RecipeManager rm = level.getRecipeManager();
        if (indiceDe.get() == rm)
            return indice;
        Map<Item, List<RecipeHolder<CraftingRecipe>>> m = new HashMap<>();
        for (RecipeHolder<CraftingRecipe> r : rm.getAllRecipesFor(RecipeType.CRAFTING)) {
            if (r.value().isSpecial() || r.value().getIngredients().isEmpty())
                continue;
            ItemStack res = r.value().getResultItem(level.registryAccess());
            if (res.isEmpty())
                continue;
            m.computeIfAbsent(res.getItem(), k -> new ArrayList<>()).add(r);
        }
        indice = m;
        indiceDe = new WeakReference<>(rm);
        return m;
    }

    /** Fabrica {@code cantidad} de ese objeto. Lo hecho va al inventario del jugador (o a la red). Devuelve el mensaje. */
    public static Component fabricar(TerminalRedBlockEntity red, ServerPlayer player, ItemStack objetivo, int cantidad, boolean aLaRed) {
        if (!(red.getLevel() instanceof ServerLevel level) || objetivo.isEmpty())
            return Component.empty();
        List<RecipeHolder<CraftingRecipe>> recetas = new ArrayList<>();
        for (RecipeHolder<CraftingRecipe> r : indice(level).getOrDefault(objetivo.getItem(), List.of()))
            if (ItemStack.isSameItemSameComponents(r.value().getResultItem(level.registryAccess()), objetivo))
                recetas.add(r);
        if (recetas.isEmpty())
            recetas.addAll(indice(level).getOrDefault(objetivo.getItem(), List.of()));
        if (recetas.isEmpty())
            return Component.literal("Eso no se hace en una mesa de crafteo").withStyle(ChatFormatting.RED);

        Trabajo t = new Trabajo(red, level);
        int fe = VoltajeConfig.get(VoltajeConfig.AUTOCRAFTEO_RED_FE);
        int hechos = 0;
        boolean sinEnergia = false;
        cantidad = Math.max(1, Math.min(cantidad, 64 * 9));
        while (hechos < cantidad) {
            ItemStack salio = null;
            for (RecipeHolder<CraftingRecipe> r : recetas) {
                Marca m = t.marcar();
                t.enCurso.add(objetivo.getItem());
                ItemStack s = t.craftear(r, 0);
                t.enCurso.remove(objetivo.getItem());
                if (s != null) {
                    if (!player.isCreative() && !red.gastarFe((t.crafteos - m.crafteos()) * fe)) {
                        t.volver(m);
                        sinEnergia = true;
                        break;
                    }
                    salio = s;
                    break;
                }
                t.volver(m);
            }
            if (salio == null)
                break;
            hechos += ItemStack.isSameItem(salio, objetivo) ? salio.getCount() : 0;
            if (salio.getCount() <= 0 || !ItemStack.isSameItem(salio, objetivo))
                break;
        }

        // Lo fabricado, al jugador (o a la red); lo que sobra (piezas de más, cubos vacíos...), de vuelta a la red
        for (ItemStack s : t.buffer) {
            if (s.isEmpty())
                continue;
            if (ItemStack.isSameItem(s, objetivo) && !aLaRed) {
                ItemStack resto = s.copy();
                player.getInventory().add(resto);
                if (!resto.isEmpty())
                    resto = red.meter(resto);
                if (!resto.isEmpty())
                    player.drop(resto, false);
            } else {
                ItemStack resto = red.meter(s.copy());
                if (!resto.isEmpty() && !player.getInventory().add(resto))
                    player.drop(resto, false);
            }
        }
        for (ItemStack s : t.perdidos)
            if (!player.getInventory().add(s))
                player.drop(s, false);

        Component nombre = objetivo.getHoverName();
        if (hechos >= cantidad)
            return Component.literal("Fabricado: " + hechos + " x ").append(nombre).withStyle(ChatFormatting.GREEN);
        String porque = sinEnergia ? "la terminal no tiene energía"
                : t.intentos >= MAX_INTENTOS || t.crafteos >= VoltajeConfig.get(VoltajeConfig.AUTOCRAFTEO_RED_MAX) ? "es demasiado de golpe"
                : null;
        Component falta = porque != null ? Component.literal(porque)
                : t.falta.isEmpty() ? Component.literal("faltan ingredientes") : Component.literal("falta ").append(t.falta.getHoverName());
        if (hechos == 0)
            return Component.literal("No se puede fabricar: ").append(falta).withStyle(ChatFormatting.RED);
        return Component.literal("Fabricado: " + hechos + " de " + cantidad + " x ").append(nombre).append(" (").append(falta).append(")")
                .withStyle(ChatFormatting.YELLOW);
    }

    private record Marca(List<ItemStack> buffer, int sacados, int crafteos) {
    }

    /** Un pedido en marcha: lo sacado de la red y lo fabricado por el camino. */
    private static final class Trabajo {
        final TerminalRedBlockEntity red;
        final ServerLevel level;
        final List<ItemStack> buffer = new ArrayList<>();
        final List<ItemStack> sacadoDeRed = new ArrayList<>();
        final List<ItemStack> perdidos = new ArrayList<>();
        final Set<Item> enCurso = new HashSet<>();
        final int max = VoltajeConfig.get(VoltajeConfig.AUTOCRAFTEO_RED_MAX);
        int crafteos = 0;
        int intentos = 0;
        ItemStack falta = ItemStack.EMPTY;

        Trabajo(TerminalRedBlockEntity red, ServerLevel level) {
            this.red = red;
            this.level = level;
        }

        Marca marcar() {
            List<ItemStack> copia = new ArrayList<>();
            for (ItemStack s : buffer)
                if (!s.isEmpty())
                    copia.add(s.copy());
            return new Marca(copia, sacadoDeRed.size(), crafteos);
        }

        /** Deja todo como estaba en la marca: lo sacado de la red desde entonces vuelve a la red. */
        void volver(Marca m) {
            for (int i = sacadoDeRed.size() - 1; i >= m.sacados(); i--) {
                ItemStack resto = red.meter(sacadoDeRed.remove(i));
                if (!resto.isEmpty())
                    perdidos.add(resto);
            }
            buffer.clear();
            for (ItemStack s : m.buffer())
                buffer.add(s.copy());
            crafteos = m.crafteos();
        }

        /** Coge uno que valga para ese ingrediente: primero de lo ya fabricado, luego de la red. */
        ItemStack tomar(Ingredient ing) {
            for (ItemStack b : buffer)
                if (!b.isEmpty() && ing.test(b))
                    return b.split(1);
            ItemStack s = red.sacarQue(ing, 1);
            if (!s.isEmpty())
                sacadoDeRed.add(s.copy());
            return s;
        }

        /** Hace una vez la receta. Devuelve lo que sale (ya guardado en el buffer) o null si no se puede. */
        ItemStack craftear(RecipeHolder<CraftingRecipe> r, int prof) {
            if (crafteos >= max || ++intentos > MAX_INTENTOS)
                return null;
            CraftingRecipe rec = r.value();
            NonNullList<Ingredient> ings = rec.getIngredients();
            int w = ings.size(), h = 1;
            if (rec instanceof ShapedRecipe sr && sr.getWidth() * sr.getHeight() == ings.size()) {
                w = sr.getWidth();
                h = sr.getHeight();
            }
            List<ItemStack> puestos = new ArrayList<>();
            for (Ingredient ing : ings) {
                if (ing.isEmpty()) {
                    puestos.add(ItemStack.EMPTY);
                    continue;
                }
                ItemStack s = tomar(ing);
                if (s.isEmpty()) {
                    if (!fabricarPieza(ing, prof + 1)) {
                        if (falta.isEmpty() && ing.getItems().length > 0)
                            falta = ing.getItems()[0].copy();
                        return null;
                    }
                    s = tomar(ing);
                    if (s.isEmpty())
                        return null;
                }
                puestos.add(s);
            }
            CraftingInput in = CraftingInput.of(w, h, puestos);
            if (!rec.matches(in, level))
                return null;
            ItemStack res = rec.assemble(in, level.registryAccess());
            if (res.isEmpty())
                return null;
            for (ItemStack x : rec.getRemainingItems(in))
                if (!x.isEmpty())
                    buffer.add(x.copy());
            buffer.add(res.copy());
            crafteos++;
            return res;
        }

        /** Fabrica una tanda de algo que valga para ese ingrediente (con las cosas de la red). */
        boolean fabricarPieza(Ingredient ing, int prof) {
            if (prof > PROFUNDIDAD)
                return false;
            Map<Item, List<RecipeHolder<CraftingRecipe>>> idx = indice(level);
            Set<Item> vistos = new HashSet<>();
            for (ItemStack opcion : ing.getItems()) {
                Item it = opcion.getItem();
                if (!vistos.add(it) || enCurso.contains(it))
                    continue;
                for (RecipeHolder<CraftingRecipe> r : idx.getOrDefault(it, List.of())) {
                    if (!ing.test(r.value().getResultItem(level.registryAccess())))
                        continue;
                    Marca m = marcar();
                    enCurso.add(it);
                    ItemStack s = craftear(r, prof);
                    enCurso.remove(it);
                    if (s != null)
                        return true;
                    volver(m);
                    if (intentos > MAX_INTENTOS)
                        return false;
                }
            }
            return false;
        }
    }
}
