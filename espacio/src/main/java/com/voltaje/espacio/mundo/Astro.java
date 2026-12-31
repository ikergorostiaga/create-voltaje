package com.voltaje.espacio.mundo;

import org.jetbrains.annotations.Nullable;

import com.voltaje.clima.Ambiente;
import com.voltaje.espacio.asteroides.Asteroides;
import com.voltaje.espacio.europa.Europa;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.marte.Marte;
import com.voltaje.espacio.marte.TormentaMarciana;
import com.voltaje.espacio.orbita.Orbita;
import com.voltaje.espacio.venus.Venus;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/** Los mundos entre los que se viaja, y lo que cambia de uno a otro: si hay aire, cuánto pesan las cosas y cuánto calienta el sol. */
public enum Astro implements Ambiente.Mundo {

    TIERRA("la Tierra", Level.OVERWORLD, true, 1, 1, 0),
    LUNA("la Luna", Luna.MUNDO, false, 0.17, 1.3f, 5_000),
    MARTE("Marte", Marte.MUNDO, false, 0.38, 0.45f, 15_000),
    ORBITA("la órbita", Orbita.MUNDO, false, 0, 1.25f, 2_500),
    EUROPA("Europa", Europa.MUNDO, false, 0.13, 0.12f, 20_000),
    ASTEROIDES("el cinturón de asteroides", Asteroides.MUNDO, false, 0, 0.35f, 12_000),
    VENUS("Venus", Venus.MUNDO, false, 0.9, 1.9f, 18_000);

    public final String nombre;
    public final ResourceKey<Level> mundo;
    public final boolean aire;
    /** Cuántas veces la gravedad de la Tierra, y cuántas veces su sol en los paneles. */
    public final double gravedad;
    public final float sol;
    /** La gasolina que cuesta llegar desde la Tierra (o volver), en mB. */
    public final int viaje;

    Astro(String nombre, ResourceKey<Level> mundo, boolean aire, double gravedad, float sol, int viaje) {
        this.nombre = nombre;
        this.mundo = mundo;
        this.aire = aire;
        this.gravedad = gravedad;
        this.sol = sol;
        this.viaje = viaje;
    }

    /** El de ese mundo, o null si es otra dimensión cualquiera. */
    @Nullable
    public static Astro de(@Nullable Level level) {
        if (level != null)
            for (Astro a : values())
                if (level.dimension() == a.mundo)
                    return a;
        return null;
    }

    public static boolean sinAire(@Nullable Level level) {
        Astro a = de(level);
        return a != null && !a.aire;
    }

    public static double gravedad(@Nullable Level level) {
        Astro a = de(level);
        return a == null ? 1 : a.gravedad;
    }

    /** Lo que cuesta ir de uno a otro. */
    public int hasta(Astro otro) {
        return this == TIERRA ? otro.viaje : otro == TIERRA ? viaje : Math.max(viaje, otro.viaje);
    }

    /** "a la Luna", "a Marte", "al cinturón de asteroides". */
    public String a() {
        return ("a " + nombre).replace("a el ", "al ");
    }

    public static Astro numero(int n) {
        return values()[Math.floorMod(n, values().length)];
    }

    // ------------------------------------------------------------------ para los paneles solares y los molinos

    /** En la Luna pega más, porque no hay aire; en Marte está más lejos, y con tormenta casi no llega. */
    @Override
    public float sol(Level level) {
        return sol * (1 - 0.92f * TormentaMarciana.fuerza(level));
    }

    /** En mitad del cinturón nunca se hace de noche. */
    @Override
    public boolean siempreDeDia() {
        return this == ASTEROIDES;
    }

    /** En la Luna no hay. En Venus no para nunca. En Marte el aire es tan fino que apenas empuja, menos en una tormenta. */
    @Override
    public float viento(Level level) {
        return this == VENUS ? 3 : this == MARTE ? 0.35f + 1.9f * TormentaMarciana.fuerza(level) : 0;
    }
}
