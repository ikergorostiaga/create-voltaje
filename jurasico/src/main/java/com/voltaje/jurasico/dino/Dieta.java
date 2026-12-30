package com.voltaje.jurasico.dino;

import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que come cada dinosaurio. */
public enum Dieta {

    CARNE("carne"), PLANTAS("plantas"), PESCADO("pescado");

    public final String nombre;

    Dieta(String nombre) {
        this.nombre = nombre;
    }

    /** Cuánto le llena un objeto, de 0 (no lo quiere) a 100. */
    public int llena(ItemStack s) {
        if (s.isEmpty())
            return 0;
        var comida = s.get(DataComponents.FOOD);
        return switch (this) {
            case CARNE -> s.is(ItemTags.MEAT) || s.is(Items.ROTTEN_FLESH) ? 6 + (comida == null ? 2 : comida.nutrition()) * 3 : s.is(ItemTags.FISHES) ? 8 : 0;
            case PESCADO -> s.is(ItemTags.FISHES) ? 10 + (comida == null ? 2 : comida.nutrition()) * 3 : s.is(ItemTags.MEAT) ? 10 : 0;
            case PLANTAS -> s.is(Items.HAY_BLOCK) ? 60 : s.is(ItemTags.LEAVES) ? 6 : s.is(Items.WHEAT) || s.is(Items.SUGAR_CANE) || s.is(Items.KELP) || s.is(Items.FERN) || s.is(Items.LARGE_FERN) ? 8
                    : s.is(Items.MELON) || s.is(Items.PUMPKIN) ? 30 : comida != null && !s.is(ItemTags.MEAT) && !s.is(ItemTags.FISHES) ? 6 + comida.nutrition() * 3 : 0;
        };
    }
}
