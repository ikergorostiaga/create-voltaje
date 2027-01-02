package com.voltaje.enjambre.nido;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Lo que el nido sabe levantar él solo, pieza a pieza: la cúpula de la colmena gigante y una muralla alrededor de la base. */
public final class Plano {

    /** De qué es cada pieza. Hueco: quita la tierra y la piedra que estorben por dentro. */
    public static final byte MURO = 0, PUERTA_X = 1, PUERTA_Z = 2, MEMBRANA = 3, HUECO = 4;
    public static final int NADA = 0, CUPULA = 1, MURALLA = 2;
    /** La cúpula: lo ancha y lo alta que es, y a qué altura va la galería de dentro. */
    public static final int RADIO = 12, ALTO = 14, GALERIA = 6;
    public static final int MIN = 12, MAX = 40;

    public record Pieza(BlockPos sitio, byte que) {
    }

    private Plano() {
    }

    public static BlockState estado(byte que) {
        return switch (que) {
            case PUERTA_X -> EnjambreBlocks.PUERTA.getDefaultState().setValue(PuertaBlock.EJE, Direction.Axis.X);
            case PUERTA_Z -> EnjambreBlocks.PUERTA.getDefaultState().setValue(PuertaBlock.EJE, Direction.Axis.Z);
            case MEMBRANA -> EnjambreBlocks.MEMBRANA.getDefaultState().setValue(MuroBlock.BROTE, 0);
            case HUECO -> Blocks.AIR.defaultBlockState();
            default -> EnjambreBlocks.MURO.getDefaultState().setValue(MuroBlock.BROTE, 0);
        };
    }

    /** ¿Es de esa clase lo que hay puesto ahí? */
    public static boolean puesta(BlockState st, byte que) {
        return switch (que) {
            case PUERTA_X, PUERTA_Z -> st.getBlock() instanceof PuertaBlock;
            case HUECO -> st.isAir();
            default -> st.getBlock() instanceof MuroBlock;
        };
    }

    /** Tierra, piedra y hojas: lo único que se puede llevar por delante. */
    public static boolean natural(BlockState st) {
        return st.canBeReplaced() && st.getFluidState().isEmpty() || st.is(BlockTags.DIRT) || st.is(BlockTags.BASE_STONE_OVERWORLD) || st.is(BlockTags.SAND) || st.is(BlockTags.LEAVES) || st.is(BlockTags.SNOW) || st.is(Blocks.GRAVEL) || st.is(Blocks.SANDSTONE) || st.is(Blocks.CLAY) || st.is(BlockTags.TERRACOTTA);
    }

    // ------------------------------------------------------------------ la cúpula

    private static double forma(double x, double y, double z) {
        return Math.pow(Math.hypot(x, z) / (RADIO + 0.5), 2.7) + Math.pow(Math.max(0, y) / (ALTO + 0.5), 2.7);
    }

    private static boolean dentro(int x, int y, int z) {
        return forma(x, y, z) <= 1;
    }

    /** Ocho costillas gordas y, entre ellas, membrana que deja pasar la luz; cuatro puertas grandes, una galería por dentro y la rampa para subir. */
    public static List<Pieza> cupula(BlockPos casa) {
        List<Pieza> l = new ArrayList<>();
        for (int y = 0; y <= ALTO; y++)
            for (int x = -RADIO; x <= RADIO; x++)
                for (int z = -RADIO; z <= RADIO; z++) {
                    if (!dentro(x, y, z))
                        continue;
                    BlockPos q = casa.offset(x, y, z);
                    double r = Math.hypot(x, z), a = Math.atan2(z, x);
                    boolean piel = !dentro(x + 1, y, z) || !dentro(x - 1, y, z) || !dentro(x, y, z + 1) || !dentro(x, y, z - 1) || !dentro(x, y + 1, z);
                    if (piel) {
                        // el ojo de arriba se queda abierto
                        if (y > ALTO - 3 && r < 2.3) {
                            l.add(new Pieza(q, HUECO));
                            continue;
                        }
                        int ax = Math.abs(x), az = Math.abs(z);
                        boolean puerta = y < 4 && (ax <= 1 && az > RADIO - 3 || az <= 1 && ax > RADIO - 3);
                        if (puerta) {
                            // solo una capa de puerta, y por delante y por detrás, libre
                            boolean fuera = ax <= 1 ? az == RADIO : ax == RADIO;
                            l.add(new Pieza(q, fuera ? ax <= 1 ? PUERTA_Z : PUERTA_X : HUECO));
                            continue;
                        }
                        double k = a * 8 / (Math.PI * 2) + 0.5, costilla = Math.abs(k - Math.round(k)) * Math.PI * 2 / 8 * r;
                        boolean marco = y <= 5 && (ax <= 2 && az > RADIO - 4 || az <= 2 && ax > RADIO - 4);
                        boolean anillo = y < 2 || y == GALERIA || y == GALERIA + 5 || y > ALTO - 2;
                        l.add(new Pieza(q, marco || anillo || costilla < 1.05 ? MURO : MEMBRANA));
                        continue;
                    }
                    // la galería, con su barandilla baja de membrana, y la rampa que da media vuelta hasta ella
                    double g = Math.toDegrees(a) + 180;
                    boolean hueco = g > 12 && g < 78;
                    if (y == GALERIA && r >= RADIO - 4.4 && !hueco) {
                        l.add(new Pieza(q, MURO));
                        continue;
                    }
                    if (y == GALERIA + 1 && r >= RADIO - 4.4 && r < RADIO - 3.5 && !hueco) {
                        l.add(new Pieza(q, MEMBRANA));
                        continue;
                    }
                    if (r >= RADIO - 4.2 && r < RADIO - 1.2 && y < GALERIA && rampa(g) == y) {
                        l.add(new Pieza(q, MURO));
                        continue;
                    }
                    l.add(new Pieza(q, HUECO));
                }
        // crece de abajo arriba, dando la vuelta
        l.sort(Comparator.comparingDouble(p -> p.sitio.getY() * 10 + Math.atan2(p.sitio.getZ() - casa.getZ(), p.sitio.getX() - casa.getX()) * 1.55 + (p.que == HUECO ? -6 : 0)));
        return l;
    }

    /** La altura de la rampa según el ángulo: sube un bloque cada once grados y pico. Fuera de ella, nada. */
    private static int rampa(double g) {
        double k = (g - 8) / 11.6;
        return k < 0 || k >= GALERIA ? -1 : (int) k;
    }

    // ------------------------------------------------------------------ la muralla

    /** Un anillo de muro de tres bloques de alto que sigue el terreno, con almenas y cuatro puertas. */
    public static List<Pieza> muralla(Level l, BlockPos casa, int radio) {
        List<Pieza> s = new ArrayList<>();
        it.unimi.dsi.fastutil.longs.LongOpenHashSet ya = new it.unimi.dsi.fastutil.longs.LongOpenHashSet();
        int vueltas = radio * 8;
        List<int[]> anillo = new ArrayList<>();
        for (int i = 0, px = radio, pz = 0; i <= vueltas; i++) {
            double a = i * Math.PI * 2 / vueltas;
            int x = (int) Math.round(Math.cos(a) * radio), z = (int) Math.round(Math.sin(a) * radio);
            // de una esquina a otra, también la de en medio: que no quede ni una rendija
            if (x != px && z != pz)
                anillo.add(Math.abs(px) + Math.abs(z) > Math.abs(x) + Math.abs(pz) ? new int[] { px, z } : new int[] { x, pz });
            anillo.add(new int[] { x, z });
            px = x;
            pz = z;
        }
        for (int[] xz : anillo) {
            int x = xz[0], z = xz[1];
            BlockPos c = casa.offset(x, 0, z);
            if (!ya.add(c.asLong()) || !l.hasChunkAt(c))
                continue;
            int y = suelo(l, c.getX(), c.getZ(), casa.getY());
            int ax = Math.abs(x), az = Math.abs(z);
            boolean puerta = ax <= 1 || az <= 1;
            if (puerta)
                y = suelo(l, casa.getX() + (ax <= 1 ? 0 : x), casa.getZ() + (ax <= 1 ? z : 0), casa.getY());
            boolean poste = (ax == 2 || az == 2) && Math.min(ax, az) == 2;
            int alto = puerta ? 4 : poste ? 5 : 3 + ((x * 31 + z * 17 & 3) == 0 ? 1 : 0);
            for (int k = puerta ? 0 : -3; k < alto; k++) {
                BlockPos q = new BlockPos(c.getX(), y + k, c.getZ());
                // por debajo solo si hay un hueco que tapar
                if (k < 0 && !l.getBlockState(q).canBeReplaced())
                    continue;
                s.add(new Pieza(q, puerta && k < 3 ? ax <= 1 ? PUERTA_Z : PUERTA_X : MURO));
            }
        }
        return s;
    }

    /** El suelo de verdad, sin contar árboles ni plantas. */
    public static int suelo(Level l, int x, int z, int cerca) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(x, Mth.clamp(l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), cerca - 24, cerca + 24), z);
        while (q.getY() > l.getMinBuildHeight() + 2) {
            BlockState st = l.getBlockState(q.below());
            if (!st.isAir() && !st.is(BlockTags.LOGS) && !st.is(BlockTags.LEAVES) && !st.canBeReplaced() && !(st.getBlock() instanceof MuroBlock) && !(st.getBlock() instanceof PuertaBlock))
                break;
            q.move(0, -1, 0);
        }
        return q.getY();
    }
}
