package com.voltaje.enjambre.colmena;

import com.voltaje.generador.BloqueConBE;
import com.voltaje.enjambre.EnjambreBlockEntities;
import com.voltaje.enjambre.Logros;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.BlockPos;

/** Un brote de la colmena rival: extiende su manto y suelta crías mientras nadie lo arranque. */
public class BroteBlock extends BloqueConBE<BroteBlockEntity> {

    public BroteBlock(Properties p) {
        super(p, BroteBlockEntity.class, () -> EnjambreBlockEntities.BROTE.get(), Block.box(1, 0, 1, 15, 16, 15));
    }

    @Override
    public BlockState playerWillDestroy(Level l, BlockPos q, BlockState st, Player p) {
        if (p instanceof ServerPlayer s)
            arrancado(s);
        return super.playerWillDestroy(l, q, st, p);
    }

    public static void arrancado(ServerPlayer p) {
        Logros.dar(p, "brote");
    }
}
