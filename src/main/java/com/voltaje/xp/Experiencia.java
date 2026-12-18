package com.voltaje.xp;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Cuentas de la experiencia del jugador (niveles y puntos). */
public final class Experiencia {

    private Experiencia() {
    }

    /** Puntos que hacen falta para llegar a ese nivel desde 0. */
    public static long puntosNivel(int nivel) {
        long l = nivel;
        if (nivel <= 16)
            return l * l + 6 * l;
        if (nivel <= 31)
            return (long) (2.5 * l * l - 40.5 * l + 360);
        return (long) (4.5 * l * l - 162.5 * l + 2220);
    }

    /** A qué nivel llegas con esos puntos (y cuántos sobran). */
    public static int nivelCon(long puntos) {
        int n = 0;
        while (n < 100_000 && puntosNivel(n + 1) <= puntos)
            n++;
        return n;
    }

    public static long puntos(Player p) {
        return puntosNivel(p.experienceLevel) + Math.round(p.experienceProgress * p.getXpNeededForNextLevel());
    }

    /** Pone al jugador con exactamente esos puntos. */
    public static void poner(ServerPlayer p, long total) {
        total = Math.max(0, total);
        int nivel = nivelCon(total);
        p.setExperienceLevels(nivel);
        p.setExperiencePoints((int) (total - puntosNivel(nivel)));
        p.totalExperience = (int) Math.min(Integer.MAX_VALUE, total);
    }
}
