package com.voltaje.defensa.mar;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Cuentas del agua para los barcos: dónde está la superficie, qué es tierra y dónde hay mar de verdad. */
public final class Mar {

    private Mar() {
    }

    /** La altura de la superficie del agua en ese sitio, buscando un poco por encima y por debajo de y; NaN si no hay. */
    public static double superficie(Level level, double x, double y, double z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        int alto = Mth.floor(y);
        for (int d = 3; d >= -3; d--) {
            p.set(Mth.floor(x), alto + d, Mth.floor(z));
            FluidState f = level.getFluidState(p);
            if (f.is(FluidTags.WATER))
                return p.getY() + f.getHeight(level, p);
        }
        return Double.NaN;
    }

    /** Lo que un barco rompe al pasar: el hielo y los nenúfares. */
    public static boolean rompible(BlockState s) {
        return s.is(BlockTags.ICE) || s.is(Blocks.LILY_PAD);
    }

    /** Si ahí hay algo sólido contra lo que choca un casco. */
    public static boolean tierra(Level level, double x, double y, double z) {
        BlockPos p = BlockPos.containing(x, y, z);
        BlockState s = level.getBlockState(p);
        return !s.isAir() && !rompible(s) && !s.getCollisionShape(level, p).isEmpty();
    }

    /** Cuánta agua hay de la superficie al fondo (hasta 12). La superficie, si no se da, se busca. */
    public static int fondo(Level level, int x, int techo, int z) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int n = 0; n < 12; n++)
            if (!level.getFluidState(p.set(x, techo - n, z)).is(FluidTags.WATER))
                return n;
        return 12;
    }

    /** El bloque de agua más alto de esa columna si por ahí puede pasar un barco grande, o null. */
    @Nullable
    public static BlockPos navegable(ServerLevel level, int x, int z, int hondo) {
        if (!level.isLoaded(new BlockPos(x, 0, z)))
            return null;
        int techo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1;
        BlockPos p = new BlockPos(x, techo, z);
        // el hielo se rompe, pero debajo tiene que haber agua
        if (level.getBlockState(p).is(BlockTags.ICE))
            p = p.below();
        return fondo(level, x, p.getY(), z) >= hondo ? p : null;
    }

    /** Un sitio del mar por donde pueda llegar un barco a ese punto: cerca, pero no encima. Con sitio alrededor para dar la vuelta. */
    @Nullable
    public static Vec3 entrada(ServerLevel level, Vec3 c, double cerca, double lejos) {
        Vec3 mejor = null;
        double nota = -1;
        for (int i = 0; i < 60; i++) {
            double a = level.random.nextDouble() * Mth.TWO_PI, r = cerca + level.random.nextDouble() * (lejos - cerca);
            int x = Mth.floor(c.x + Math.cos(a) * r), z = Mth.floor(c.z + Math.sin(a) * r);
            BlockPos p = navegable(level, x, z, 3);
            if (p == null || Math.abs(p.getY() - c.y) > 40)
                continue;
            int libres = 0;
            for (int k = 0; k < 8; k++) {
                BlockPos q = navegable(level, x + Mth.floor(Math.cos(k * Mth.PI / 4) * 11), z + Mth.floor(Math.sin(k * Mth.PI / 4) * 11), 2);
                if (q != null && q.getY() == p.getY())
                    libres++;
            }
            // cuanto más lejos mejor, para que se le vea venir
            double n = libres < 5 ? -1 : libres + r / lejos * 3;
            if (n > nota) {
                nota = n;
                mejor = new Vec3(x + 0.5, p.getY() + 0.9, z + 0.5);
            }
        }
        return mejor;
    }
}
