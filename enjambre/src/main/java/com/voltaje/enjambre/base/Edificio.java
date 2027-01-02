package com.voltaje.enjambre.base;

import java.util.List;
import java.util.Locale;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.ser.Habilidad.Coste;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Lo que el nido sabe levantar sobre su manto: qué nivel pide, cuánta masa se lleva y qué materias. */
public enum Edificio {
    EXTRACTOR(1, 60, new Coste(Materia.HIERRO, 24), new Coste(Materia.COBRE, 12), new Coste(Materia.PIEDRA, 32)),
    MANANTIAL(1, 40, new Coste(Materia.COBRE, 24), new Coste(Materia.CRISTAL, 8), new Coste(Materia.SLIME, 4)),
    FABRICA(2, 150, new Coste(Materia.ACERO, 16), new Coste(Materia.REDSTONE, 24), new Coste(Materia.ORO, 8), new Coste(Materia.CRISTAL, 12));

    public static final Edificio[] TODOS = values();

    public final int nivel, masa;
    public final List<Coste> cuesta;

    Edificio(int nivel, int masa, Coste... cuesta) {
        this.nivel = nivel;
        this.masa = masa;
        this.cuesta = List.of(cuesta);
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Block bloque() {
        return switch (this) {
            case EXTRACTOR -> EnjambreBlocks.EXTRACTOR.get();
            case MANANTIAL -> EnjambreBlocks.MANANTIAL.get();
            case FABRICA -> EnjambreBlocks.FABRICA.get();
        };
    }

    public ItemStack pila() {
        return new ItemStack(bloque());
    }

    public Component texto() {
        return bloque().getName();
    }

    public Component cuenta() {
        return Component.translatable("edificio.voltaje_enjambre." + id());
    }
}
