package com.voltaje.defensa.silo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.DefensaItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Las cabezas que puede llevar un misil del silo. */
public enum TipoMisil {
    EXPLOSIVA("Explosiva", 10, 0xFFFFA040),
    INCENDIARIA("Incendiaria", 11, 0xFFFF6030),
    NUCLEAR("Nuclear", 46, 0xFF8CFF50);

    public final String nombre;
    /** Hasta dónde hace daño, en bloques. */
    public final int radio;
    public final int color;

    TipoMisil(String nombre, int radio, int color) {
        this.nombre = nombre;
        this.radio = radio;
        this.color = color;
    }

    public Item objeto() {
        return switch (this) {
            case EXPLOSIVA -> DefensaItems.MISIL_EXPLOSIVO.get();
            case INCENDIARIA -> DefensaItems.MISIL_INCENDIARIO.get();
            case NUCLEAR -> DefensaItems.MISIL_NUCLEAR.get();
        };
    }

    public static TipoMisil de(int i) {
        return values()[Math.floorMod(i, values().length)];
    }

    @Nullable
    public static TipoMisil de(ItemStack stack) {
        for (TipoMisil t : values())
            if (stack.is(t.objeto()))
                return t;
        return null;
    }
}
