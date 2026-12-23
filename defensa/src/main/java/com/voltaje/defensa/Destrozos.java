package com.voltaje.defensa;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.inhibidor.InhibidorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

/** Qué aguanta lo que rompe bloques de verdad: el rayo orbital, los misiles del silo y los meteoritos. */
public final class Destrozos {

    private Destrozos() {
    }

    /** El blindaje, la obsidiana, las máquinas de Voltaje y lo que protege un inhibidor de explosiones aguantan. */
    public static boolean aguanta(ServerLevel server, BlockPos p, BlockState st, List<BlockPos> quietos) {
        if (st.getDestroySpeed(server, p) < 0 || st.getBlock().getExplosionResistance() >= 1200)
            return true;
        if (BuiltInRegistries.BLOCK.getKey(st.getBlock()).getNamespace().startsWith("voltaje") && !st.is(Tags.Blocks.ORES))
            return true;
        int r = InhibidorBlockEntity.radio();
        for (BlockPos q : quietos)
            if (q.distSqr(p) <= (double) r * r)
                return true;
        return false;
    }

    /** Los inhibidores encendidos que protegen algo a menos de {@code radio} bloques de ahí. */
    public static List<BlockPos> inhibidores(ServerLevel server, Vec3 donde, double radio) {
        List<BlockPos> l = new ArrayList<>();
        double r = InhibidorBlockEntity.radio() + radio;
        for (BlockPos q : InhibidorBlockEntity.activos(server))
            if (q.getCenter().subtract(donde).horizontalDistance() <= r && server.isLoaded(q)
                    && server.getBlockEntity(q) instanceof InhibidorBlockEntity be && be.activo())
                l.add(q);
        return l;
    }
}
