package com.voltaje.planeta.desastre;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Para saber si hay mar cerca, y por dónde. */
public final class Costa {

    /** Lo más lejos que se busca la orilla, y lo ancho que tiene que ser el mar para que quepa una ola. */
    private static final int LEJOS = 210, MAR = 48;

    private Costa() {
    }

    /** Si ahí hay mar abierto. Se mira el bioma, que se sabe sin cargar el sitio. */
    private static boolean mar(ServerLevel l, double x, double z) {
        return l.getBiome(BlockPos.containing(x, l.getSeaLevel() - 1, z)).is(BiomeTags.IS_OCEAN);
    }

    /** El tsunami que llegaría a ese sitio, o null si el mar queda lejos. */
    @Nullable
    public static Tsunami buscar(ServerLevel l, int fuerza, int espera, Vec3 meta) {
        if (!l.dimensionType().hasSkyLight())
            return null;
        Direction mejor = null;
        double cerca = LEJOS + 1;
        for (Direction d : Direction.Plane.HORIZONTAL) {
            int seguido = 0;
            for (int n = -16; n < LEJOS + MAR; n += 8) {
                seguido = mar(l, meta.x + d.getStepX() * n, meta.z + d.getStepZ() * n) ? seguido + 8 : 0;
                if (seguido >= MAR) {
                    int orilla = n - MAR + 8;
                    if (orilla < cerca) {
                        cerca = orilla;
                        mejor = d;
                    }
                    break;
                }
            }
        }
        return mejor == null ? null : hacia(l, fuerza, espera, meta, mejor, Math.max(cerca, 0));
    }

    /** Una ola que viene de ese lado, con la orilla a esos bloques. */
    public static Tsunami hacia(ServerLevel l, int fuerza, int espera, Vec3 meta, Direction mar, double orilla) {
        double lejos = orilla + Tsunami.SALE;
        Vec3 s = new Vec3(Mth.floor(meta.x + mar.getStepX() * lejos) + 0.5, l.getSeaLevel(), Mth.floor(meta.z + mar.getStepZ() * lejos) + 0.5);
        Direction va = mar.getOpposite();
        return new Tsunami(fuerza, espera, s, meta, Math.atan2(va.getStepZ(), va.getStepX()));
    }
}
