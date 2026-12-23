package com.voltaje.defensa.barrera;

import java.util.ArrayList;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Las explosiones agrietan los muros blindados en vez de romperlos. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class BarreraEventos {

    @SubscribeEvent
    public static void alExplotar(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel server))
            return;
        for (BlockPos p : new ArrayList<>(event.getAffectedBlocks())) {
            BlockState st = server.getBlockState(p);
            if (st.getBlock() instanceof MuroBlindadoBlock && st.getValue(MuroBlindadoBlock.GRIETAS) < 3) {
                event.getAffectedBlocks().remove(p);
                MuroBlindadoBlock.agrietar(server, p);
            }
        }
    }
}
