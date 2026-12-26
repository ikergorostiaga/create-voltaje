package com.voltaje.clima;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * El sol y el viento que hay en cada mundo, para los paneles solares y los molinos. En los de siempre depende del día y de la
 * lluvia; los otros mods de la familia dicen aquí cómo es en los suyos (en la Luna no hay viento, por ejemplo).
 */
public final class Ambiente {

    /** Lo que cambia en un mundo: 1 es como en la Tierra un día despejado, y 0 es que no hay. */
    public interface Mundo {
        /** Lo que calienta el sol de día. De noche ya se sabe que nada. */
        float sol(Level level);

        float viento(Level level);

        /** Lo que sostiene el aire a unas alas. Donde no sopla nada de viento es que no hay aire. */
        default float aire(Level level) {
            return viento(level) > 0 ? 1 : 0;
        }

        /** Donde nunca se pone el sol, como en mitad del espacio. */
        default boolean siempreDeDia() {
            return false;
        }
    }

    private static final Map<ResourceKey<Level>, Mundo> MUNDOS = new HashMap<>();

    private Ambiente() {
    }

    public static void registrar(ResourceKey<Level> donde, Mundo como) {
        MUNDOS.put(donde, como);
    }

    /** Si es de día. Vale también en el juego del jugador, donde Level.isDay siempre dice que sí. */
    public static boolean deDia(Level level) {
        Mundo m = MUNDOS.get(level.dimension());
        if (m != null && m.siempreDeDia())
            return true;
        return !level.dimensionType().hasFixedTime() && Mth.cos(level.getTimeOfDay(1) * Mth.TWO_PI) > 0.068f;
    }

    /** Cuántas veces el sol de la Tierra (0: de noche o lloviendo). Falta mirar si hay techo. */
    public static float sol(Level level) {
        if (!deDia(level))
            return 0;
        Mundo m = MUNDOS.get(level.dimension());
        return m != null ? m.sol(level) : level.isRaining() ? 0 : 1;
    }

    /** Cuántas veces el viento de la Tierra. Con lluvia sopla más, y con tormenta, más todavía. */
    public static float viento(Level level) {
        Mundo m = MUNDOS.get(level.dimension());
        return m != null ? m.viento(level) : level.isThundering() ? 1.5f : level.isRaining() ? 1.25f : 1;
    }

    /** Lo que el aire sostiene a unas alas: 1 en la Tierra y 0 donde no hay. */
    public static float aire(Level level) {
        Mundo m = MUNDOS.get(level.dimension());
        return m != null ? m.aire(level) : 1;
    }
}
