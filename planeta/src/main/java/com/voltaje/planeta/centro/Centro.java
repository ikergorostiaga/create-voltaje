package com.voltaje.planeta.centro;

import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** El Centro de la Tierra: dónde está, y cómo se entra y se sale. */
public final class Centro {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajePlaneta.rl("centro"));
    /** El techo del mundo de abajo, y la altura a la que se llega: dentro de la roca que hay encima de las cavernas. */
    public static final int ALTO = 256;
    public static final double LLEGADA = 238;

    private Centro() {
    }

    public static boolean es(Level l) {
        return l.dimension() == MUNDO;
    }

    /** La piedra base que la Tuneladora puede atravesar: la de abajo de la superficie y la del techo del Centro. La última capa no se toca. */
    public static boolean sePasa(Level l, BlockPos p) {
        return l.dimension() == Level.OVERWORLD && p.getY() > l.getMinBuildHeight() && p.getY() <= l.getMinBuildHeight() + 6 || es(l) && p.getY() < ALTO - 1 && p.getY() >= ALTO - 7;
    }

    /** Un hueco en la roca, para que quepa lo que llega. */
    public static void hueco(ServerLevel l, BlockPos c, int radio, int alto) {
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-radio, 0, -radio), c.offset(radio, alto, radio))) {
            BlockState st = l.getBlockState(p);
            if (l.isOutsideBuildHeight(p) || p.getY() == l.getMinBuildHeight() || p.getY() == l.getMaxBuildHeight() - 1 || st.hasBlockEntity())
                continue;
            if (!st.isAir())
                l.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
        }
    }
}
