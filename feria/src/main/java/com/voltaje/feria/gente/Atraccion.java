package com.voltaje.feria.gente;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** Algo del parque a lo que pueden ir los visitantes. */
public interface Atraccion {

    enum Clase {
        MONTANA("Montaña rusa"), NORIA("Noria"), CHOQUE("Coches de choque"), PUESTO("Puesto de algodón"), MARTILLO("Martillo de fuerza"), CARRERAS("Circuito de carreras");

        public final String nombre;

        Clase(String nombre) {
            this.nombre = nombre;
        }
    }

    Clase clase();

    /** Si está abierta: con energía y terminada. */
    boolean funciona();

    /** Lo que gusta, de 0 a 10. */
    float gusta();

    /** Dónde se espera. */
    Vec3 cola();

    /** Intenta subir a ese visitante. Dice si ha podido. */
    boolean subir(Entity e);

    /** Lo que tarda en usarse cuando no hay que subirse a nada, en ticks. */
    default int dura() {
        return 60;
    }
}
