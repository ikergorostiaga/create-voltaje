package com.voltaje.infeccion.cura;

import java.util.List;
import java.util.function.Supplier;

import com.voltaje.infeccion.InfeccionItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que sabe hacer el biorreactor. El antiviral no necesita la fórmula. */
public enum Mezcla {

    ANTIVIRAL("Antiviral", false, 200, 0xFFD9A93A, () -> InfeccionItems.ANTIVIRAL.asStack(2), List.of(new Parte(InfeccionItems.ANTICUERPOS::get, 1), new Parte(() -> Items.GLASS_BOTTLE, 1), new Parte(() -> Items.SUGAR, 1))),
    CURA("Cura", true, 300, 0xFF46D8F0, () -> InfeccionItems.CURA.asStack(3), List.of(new Parte(InfeccionItems.ANTICUERPOS::get, 3), new Parte(() -> Items.GLASS_BOTTLE, 3), new Parte(() -> Items.GOLDEN_APPLE, 1))),
    VACUNA("Vacuna", true, 400, 0xFF7CF08A, () -> InfeccionItems.VACUNA.asStack(1), List.of(new Parte(InfeccionItems.ANTICUERPOS::get, 4), new Parte(() -> Items.GLASS_BOTTLE, 1), new Parte(() -> Items.GOLDEN_CARROT, 1))),
    CONCENTRADA("Cura concentrada", true, 600, 0xFFB070FF, () -> InfeccionItems.CONCENTRADA.asStack(1), List.of(new Parte(InfeccionItems.CURA::get, 4), new Parte(InfeccionItems.MASA::get, 1), new Parte(() -> Items.DIAMOND, 1)));

    public record Parte(Supplier<? extends Item> que, int cuantos) {
        public ItemStack pila() {
            return new ItemStack(que.get(), cuantos);
        }
    }

    public final String nombre;
    /** Si hace falta la fórmula del microscopio. */
    public final boolean formula;
    public final int tarda, color;
    private final Supplier<ItemStack> sale;
    public final List<Parte> partes;

    Mezcla(String nombre, boolean formula, int tarda, int color, Supplier<ItemStack> sale, List<Parte> partes) {
        this.nombre = nombre;
        this.formula = formula;
        this.tarda = tarda;
        this.color = color;
        this.sale = sale;
        this.partes = partes;
    }

    public ItemStack sale() {
        return sale.get();
    }

    public static Mezcla de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    /** Si eso se usa en alguna. */
    public static boolean usa(ItemStack s) {
        for (Mezcla m : values())
            for (Parte p : m.partes)
                if (s.is(p.que.get()))
                    return true;
        return false;
    }
}
