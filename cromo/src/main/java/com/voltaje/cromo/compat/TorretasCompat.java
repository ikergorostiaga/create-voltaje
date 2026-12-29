package com.voltaje.cromo.compat;

import com.voltaje.defensa.torreta.TorretaBase;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Las torretas de Voltaje: Defensa, que se pueden hackear. Solo se carga si ese mod está. */
public final class TorretasCompat {

    private TorretasCompat() {
    }

    public static boolean torreta(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TorretaBase;
    }

    public static boolean apagada(Level level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof TorretaBase t && t.saboteada();
    }

    public static void apagar(Level level, BlockPos pos, int ticks) {
        if (level.getBlockEntity(pos) instanceof TorretaBase t)
            t.sabotear(ticks);
    }
}
