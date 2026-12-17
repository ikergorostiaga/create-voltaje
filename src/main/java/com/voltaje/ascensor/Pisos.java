package com.voltaje.ascensor;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Ayudas para recorrer la columna de raíles y encontrar los pisos (los sensores pegados al raíl). */
public final class Pisos {

    private static final int MAX = 384;

    private Pisos() {
    }

    public static boolean esRail(Level level, BlockPos p) {
        return level.getBlockState(p).getBlock() instanceof RailAscensorBlock;
    }

    /** Si hay raíl en todos los bloques entre y1 e y2 (en la columna x, z). */
    public static boolean railContinuo(Level level, int x, int z, int y1, int y2) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
            if (!esRail(level, p.set(x, y, z)))
                return false;
        return true;
    }

    /** El raíl más bajo de la columna. */
    public static BlockPos fondo(Level level, BlockPos rail) {
        BlockPos p = rail;
        for (int i = 0; i < MAX && esRail(level, p.below()); i++)
            p = p.below();
        return p;
    }

    /** Los sensores pegados a los lados de ese raíl. */
    public static List<BlockPos> sensoresDe(Level level, BlockPos rail) {
        List<BlockPos> l = new ArrayList<>();
        BlockState st = level.getBlockState(rail);
        if (!(st.getBlock() instanceof RailAscensorBlock))
            return l;
        Direction f = st.getValue(RailAscensorBlock.FACING);
        for (Direction d : new Direction[] { f.getClockWise(), f.getCounterClockWise() }) {
            BlockPos s = rail.relative(d);
            if (level.getBlockState(s).getBlock() instanceof SensorPisoBlock)
                l.add(s);
        }
        return l;
    }

    /** Las alturas de los pisos (de abajo arriba). */
    public static List<Integer> pisos(Level level, BlockPos rail) {
        List<Integer> l = new ArrayList<>();
        BlockPos p = fondo(level, rail);
        for (int i = 0; i < MAX && esRail(level, p); i++, p = p.above())
            if (!sensoresDe(level, p).isEmpty())
                l.add(p.getY());
        return l;
    }

    /** El siguiente piso por encima (o por debajo) de esa altura, o null si no hay. */
    @Nullable
    public static Integer siguiente(List<Integer> pisos, int desde, boolean subir) {
        Integer mejor = null;
        for (int y : pisos)
            if (subir ? y > desde && (mejor == null || y < mejor) : y < desde && (mejor == null || y > mejor))
                mejor = y;
        return mejor;
    }

    /** Enciende o apaga la señal de los sensores del piso de ese raíl. */
    public static void sensores(Level level, BlockPos rail, boolean activo) {
        for (BlockPos s : sensoresDe(level, rail)) {
            BlockState st = level.getBlockState(s);
            if (st.getValue(SensorPisoBlock.ACTIVO) != activo)
                level.setBlock(s, st.setValue(SensorPisoBlock.ACTIVO, activo), Block.UPDATE_ALL);
        }
    }

    /** El raíl que tiene un sensor (o una botonera) a su lado. */
    @Nullable
    public static BlockPos railJunto(Level level, BlockPos pos) {
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos n = pos.relative(d);
            BlockState st = level.getBlockState(n);
            if (st.getBlock() instanceof RailAscensorBlock && st.getValue(RailAscensorBlock.FACING).getAxis() != d.getAxis())
                return n;
        }
        return null;
    }

    /** Llama al ascensor de esa columna de raíles para que vaya a la altura destY. */
    public static boolean llamar(Level level, BlockPos rail, int destY, @Nullable net.minecraft.world.entity.player.Player player) {
        BlockPos p = fondo(level, rail);
        for (int i = 0; i < MAX && esRail(level, p); i++, p = p.above()) {
            Direction f = level.getBlockState(p).getValue(RailAscensorBlock.FACING);
            if (level.getBlockEntity(p.relative(f)) instanceof MotorAscensorBlockEntity m
                    && m.getBlockState().getValue(MotorAscensorBlock.FACING) == f.getOpposite())
                return m.viajar(destY, player);
        }
        // ¿Está viajando?
        AABB zona = new AABB(rail.getX() - 2, level.getMinBuildHeight(), rail.getZ() - 2, rail.getX() + 3,
                level.getMaxBuildHeight(), rail.getZ() + 3);
        for (AscensorContraptionEntity e : level.getEntitiesOfClass(AscensorContraptionEntity.class, zona)) {
            BlockPos r = e.columnaRail();
            if (r != null && r.getX() == rail.getX() && r.getZ() == rail.getZ())
                return e.cambiarDestino(destY, player);
        }
        if (player != null)
            player.displayClientMessage(net.minecraft.network.chat.Component.literal("No hay ningún motor de ascensor en este raíl"), true);
        return false;
    }
}
