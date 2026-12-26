package com.voltaje.espacio.europa;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

/** La dimensión de Europa: una luna de Júpiter con el suelo de hielo y, debajo, un océano a oscuras. */
public final class Europa {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("europa"));
    /** Hasta dónde llega el agua, y dónde acaba más o menos el hielo por debajo. */
    public static final int MAR = 150, HIELO = 134;

    /** Todo el hielo de Europa: lo que funde el batiscafo. */
    public static final TagKey<Block> HIELOS = TagKey.create(Registries.BLOCK, VoltajeEspacio.rl("hielo_europa"));

    private Europa() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }

    /** Los bloques de océano que hay por encima, sin contar el hielo. Fuera del agua de Europa, 0. */
    public static double hondura(Level level, double y) {
        return es(level) ? Math.max(0, HIELO - y) : 0;
    }
}
