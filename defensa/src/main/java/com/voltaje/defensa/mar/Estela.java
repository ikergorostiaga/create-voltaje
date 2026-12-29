package com.voltaje.defensa.mar;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.world.entity.Entity;

/** Por dónde ha pasado un barco: con eso se dibuja la espuma que deja detrás. Solo se usa en el juego de cada jugador. */
public class Estela {

    /** Un barco con estela. */
    public interface Barco {

        Estela estela();

        /** De la proa al centro y del centro a la popa, media manga y a qué altura le llega el agua, en bloques. */
        float proa();

        float popa();

        float mangas();

        double calado();
    }

    /** x, z, hacia dónde iba (en radianes), lo rápido que iba y en qué tick. */
    public record Punto(double x, double z, float rumbo, float fuerza, int tick) {
    }

    public static final int DURA = 70, CADA = 2;
    public final Deque<Punto> puntos = new ArrayDeque<>();
    private double xAntes = Double.NaN, zAntes;
    /** Lo que se ha movido en este tick, en bloques. */
    public float rapidez;

    public void tick(Entity e, boolean enAgua) {
        if (Double.isNaN(xAntes) || e.distanceToSqr(xAntes, e.getY(), zAntes) > 16) {
            puntos.clear();
            xAntes = e.getX();
            zAntes = e.getZ();
        }
        double dx = e.getX() - xAntes, dz = e.getZ() - zAntes;
        rapidez += ((float) Math.sqrt(dx * dx + dz * dz) - rapidez) * 0.3f;
        xAntes = e.getX();
        zAntes = e.getZ();
        while (!puntos.isEmpty() && e.tickCount - puntos.peekLast().tick > DURA)
            puntos.removeLast();
        if (e.tickCount % CADA == 0)
            puntos.addFirst(new Punto(e.getX(), e.getZ(), e.getYRot() * ((float) Math.PI / 180), enAgua ? Math.min(1, rapidez * 5) : 0, e.tickCount));
    }
}
