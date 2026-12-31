package com.voltaje.cocina.carta;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.item.ItemStack;

/** Lo que se puede cortar con el cuchillo en la encimera: qué entra, qué sale, cuántos y cuántos golpes hacen falta. */
public record Corte(Ing entra, String sale, int cuantos, int golpes) {

    public static final List<Corte> TODOS = List.of(
            de("tomate", "tomate_rodajas", 2, 3),
            de("lechuga", "lechuga_troceada", 2, 3),
            de("cebolla", "cebolla_picada", 2, 4),
            de("queso", "queso_lonchas", 3, 3),
            de("minecraft:potato", "patatas_cortadas", 2, 4),
            de("minecraft:bread", "pan_cortado", 2, 2),
            de("minecraft:beef", "carne_picada", 2, 5),
            de("minecraft:cod", "filete_pescado", 2, 3),
            de("minecraft:salmon", "filete_pescado", 2, 3),
            de("create:dough", "masa_estirada", 1, 3));

    private static Corte de(String entra, String sale, int cuantos, int golpes) {
        return new Corte(new Ing(entra), sale, cuantos, golpes);
    }

    public ItemStack salida() {
        return new ItemStack(Ing.objeto(sale), cuantos);
    }

    @Nullable
    public static Corte de(ItemStack s) {
        for (Corte c : TODOS)
            if (c.entra.vale(s))
                return c;
        return null;
    }

    /** De dónde sale ese ingrediente cortado, o null si no es de cuchillo. */
    @Nullable
    public static Corte para(String sale) {
        for (Corte c : TODOS)
            if (c.sale.equals(sale))
                return c;
        return null;
    }
}
