package com.voltaje.defensa.capsula;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.capsula.CascoBunkerBlock.Parte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

/**
 * Cómo es el búnker de la cápsula, casilla a casilla: 7x7 por fuera y 5 de alto contando el suelo, que queda a ras del terreno.
 * {@code x} va a la derecha y {@code z} hacia el fondo; la puerta está en z = -3.
 */
public final class PlanoBunker {

    public static final int R = 3, ALTO = 5;

    /** Una casilla: dónde cae en el mundo y qué lleva. */
    public record Casilla(BlockPos pos, BlockState estado) {
    }

    private PlanoBunker() {
    }

    /** {@code centro} es el bloque del suelo del medio, y {@code puerta}, hacia dónde da la puerta. Van en el orden en que se montan. */
    public static List<Casilla> casillas(BlockPos centro, Direction puerta) {
        List<Casilla> l = new ArrayList<>();
        for (int y = 0; y < ALTO; y++)
            for (int x = -R; x <= R; x++)
                for (int z = -R; z <= R; z++)
                    l.add(new Casilla(lugar(centro, puerta, x, y, z), que(puerta, x, y, z)));
        // de abajo arriba y de fuera adentro; lo que necesita apoyo (la cama, la puerta), al final de su altura
        Comparator<Casilla> c = Comparator.comparingInt(k -> k.pos.getY());
        l.sort(c.thenComparingInt(k -> k.estado.isAir() ? 0 : k.estado.getBlock() instanceof CascoBunkerBlock ? 1 : 2)
                .thenComparingInt(k -> Math.abs(k.pos.getX() - centro.getX()) + Math.abs(k.pos.getZ() - centro.getZ())));
        return l;
    }

    public static BlockPos lugar(BlockPos centro, Direction puerta, int x, int y, int z) {
        return centro.relative(puerta.getOpposite(), z).relative(puerta.getOpposite().getClockWise(), x).above(y);
    }

    public static BlockPos consola(BlockPos centro, Direction puerta) {
        return lugar(centro, puerta, 0, 1, 2);
    }

    /** Todo lo que ocupa, sin contar el suelo. */
    public static AABB volumen(BlockPos centro) {
        return new AABB(centro.offset(-R, 1, -R)).minmax(new AABB(centro.offset(R, ALTO - 1, R)));
    }

    private static BlockState casco(Parte p) {
        return DefensaBlocks.CASCO_BUNKER.getDefaultState().setValue(CascoBunkerBlock.PARTE, p);
    }

    private static BlockState que(Direction puerta, int x, int y, int z) {
        boolean ladoX = Math.abs(x) == R, ladoZ = Math.abs(z) == R;
        Direction fondo = puerta.getOpposite();
        if (y == 0)
            return casco(ladoX || ladoZ ? Parte.ZOCALO : Parte.SUELO);
        if (y == ALTO - 1)
            return casco(ladoX || ladoZ ? Parte.TECHO : Math.abs(x) + Math.abs(z) == 1 ? Parte.LUZ : Parte.TECHO);
        if (ladoX && ladoZ)
            return casco(Parte.ESQUINA);
        if (z == -R && x == 0 && y < 3)
            return DefensaBlocks.PUERTA_BUNKER.getDefaultState().setValue(DoorBlock.FACING, fondo).setValue(DoorBlock.HALF, y == 1 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER);
        if (ladoX || ladoZ) {
            // las troneras, a la altura de los ojos; miran a través del grosor de la pared
            boolean norteSur = (ladoZ ? puerta : puerta.getClockWise()).getAxis() == Direction.Axis.Z;
            if (y == 2 && Math.abs(ladoX ? z : x) == (ladoZ && z < 0 ? 2 : 1))
                return casco(norteSur ? Parte.RENDIJA_X : Parte.RENDIJA_Z);
            return casco(y == 1 ? Parte.ZOCALO : Parte.PARED);
        }
        if (y != 1)
            return Blocks.AIR.defaultBlockState();
        if (x == 0 && z == 2)
            return DefensaBlocks.CONSOLA_BUNKER.getDefaultState().setValue(ConsolaBunkerBlock.FACING, puerta);
        if (x == -2 && z >= 1)
            return Blocks.GRAY_BED.defaultBlockState().setValue(BedBlock.FACING, fondo).setValue(BedBlock.PART, z == 1 ? BedPart.FOOT : BedPart.HEAD);
        if (x == 2 && z == 2)
            return Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        if (x == 2 && z == 1)
            return Blocks.CRAFTING_TABLE.defaultBlockState();
        return Blocks.AIR.defaultBlockState();
    }
}
