package com.voltaje.chunks;

import java.util.ArrayList;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import net.neoforged.neoforge.common.world.chunk.TicketHelper;

/** Los "tickets" con los que el cargador de chunks le dice al juego qué chunks no debe descargar. */
public class CargaChunks {

    public static final TicketController CONTROLADOR = new TicketController(
            ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "cargador_chunks"), CargaChunks::validar);

    public static void registrar(RegisterTicketControllersEvent event) {
        event.register(CONTROLADOR);
    }

    /** Al cargar el mundo: quita los chunks de cargadores que ya no existen. */
    private static void validar(ServerLevel level, TicketHelper helper) {
        for (BlockPos pos : new ArrayList<>(helper.getBlockTickets().keySet()))
            if (!level.getBlockState(pos).is(VoltajeBlocks.CARGADOR_CHUNKS.get()))
                helper.removeAllTickets(pos);
    }
}
