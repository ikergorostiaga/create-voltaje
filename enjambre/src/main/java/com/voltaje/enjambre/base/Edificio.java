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
    FABRICA(2, 150, new Coste(Materia.ACERO, 16), new Coste(Materia.REDSTONE, 24), new Coste(Materia.ORO, 8), new Coste(Materia.CRISTAL, 12)),
    ESTOMAGO(1, 50, new Coste(Materia.PIEDRA, 24), new Coste(Materia.SLIME, 6), new Coste(Materia.ORGANICO, 16)),
    HORMIGUERO(1, 60, new Coste(Materia.HIERRO, 16), new Coste(Materia.REDSTONE, 8), new Coste(Materia.ORGANICO, 12)),
    TENTACULO(1, 45, new Coste(Materia.HIERRO, 20), new Coste(Materia.SLIME, 6)),
    ESCUPIDOR(2, 80, new Coste(Materia.ACERO, 10), new Coste(Materia.SLIME, 10), new Coste(Materia.REDSTONE, 12)),
    MURO(1, 16, 16, new Coste(Materia.PIEDRA, 24), new Coste(Materia.HIERRO, 4)),
    PUERTA(1, 12, 4, new Coste(Materia.HIERRO, 8), new Coste(Materia.REDSTONE, 4)),
    MEMBRANA(1, 12, 16, new Coste(Materia.CRISTAL, 12), new Coste(Materia.SLIME, 4)),
    TRONO(3, 300, new Coste(Materia.ORO, 32), new Coste(Materia.ORGANICO, 64), new Coste(Materia.NETHERITA, 2)),
    // estas dos no se plantan: las levanta el nido él solo, pieza a pieza
    MURALLA(2, 120, new Coste(Materia.PIEDRA, 160), new Coste(Materia.HIERRO, 40)),
    CUPULA(5, 600, new Coste(Materia.ACERO, 64), new Coste(Materia.CRISTAL, 96), new Coste(Materia.PIEDRA, 200));

    public static final Edificio[] TODOS = values();

    /** El nivel de nido que pide, la masa que se lleva y cuántos salen de una vez. */
    public final int nivel, masa, cuantos;
    public final List<Coste> cuesta;

    Edificio(int nivel, int masa, Coste... cuesta) {
        this(nivel, masa, 1, cuesta);
    }

    Edificio(int nivel, int masa, int cuantos, Coste... cuesta) {
        this.nivel = nivel;
        this.masa = masa;
        this.cuantos = cuantos;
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
            case ESTOMAGO -> EnjambreBlocks.ESTOMAGO.get();
            case HORMIGUERO -> EnjambreBlocks.HORMIGUERO.get();
            case TENTACULO -> EnjambreBlocks.TENTACULO.get();
            case ESCUPIDOR -> EnjambreBlocks.ESCUPIDOR.get();
            case MURO -> EnjambreBlocks.MURO.get();
            case PUERTA -> EnjambreBlocks.PUERTA.get();
            case MEMBRANA, CUPULA -> EnjambreBlocks.MEMBRANA.get();
            case TRONO -> EnjambreBlocks.TRONO.get();
            case MURALLA -> EnjambreBlocks.MURO.get();
        };
    }

    /** Los muros y las puertas van sueltos: no crecen sobre el manto ni tienen vena. */
    public boolean suelto() {
        return this == MURO || this == PUERTA || this == MEMBRANA;
    }

    /** Las que levanta el nido, sin nada que colocar. */
    public boolean obra() {
        return this == MURALLA || this == CUPULA;
    }

    /** Para sentar a una reina hace falta el núcleo de otra. */
    public boolean nucleo() {
        return this == TRONO;
    }

    public ItemStack pila() {
        return new ItemStack(bloque(), cuantos);
    }

    public Component texto() {
        return obra() ? Component.translatable("edificio.voltaje_enjambre." + id() + ".nombre") : bloque().getName();
    }

    public Component cuenta() {
        return Component.translatable("edificio.voltaje_enjambre." + id());
    }
}
