package com.voltaje.cromo.ciudad;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/** El mundo de la ciudad y lo que se le pregunta. */
public final class Ciudad {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeCromo.rl("ciudad"));
    /** La altura a la que se pisa la calle. */
    public static final int CALLE = Plano.SUELO + 1;
    /** Donde aterriza el taxi, en la plaza del principio. */
    public static final BlockPos PARADA = new BlockPos(Plano.CALLE + 28, CALLE, Plano.CALLE + 5);

    private Ciudad() {
    }

    public static boolean es(Level level) {
        return level.dimension() == MUNDO;
    }

    /** El plano, si ese mundo es la ciudad. */
    @Nullable
    public static Plano plano(ServerLevel level) {
        return level.getChunkSource().getGenerator() instanceof CiudadGenerador g ? g.plano() : null;
    }
}
