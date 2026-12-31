package com.voltaje.cromo.red;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Los mensajes entre el juego de cada jugador y el servidor. */
public final class Red {

    private Red() {
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(OrdenPayload.TYPE, OrdenPayload.STREAM_CODEC, OrdenPayload::manejar)
                .playToClient(CuerpoPayload.TYPE, CuerpoPayload.STREAM_CODEC, CuerpoPayload::manejar)
                .playToClient(EnergiaPayload.TYPE, EnergiaPayload.STREAM_CODEC, EnergiaPayload::manejar)
                .playToClient(EfectoPayload.TYPE, EfectoPayload.STREAM_CODEC, EfectoPayload::manejar)
                .playToClient(FichaPayload.TYPE, FichaPayload.STREAM_CODEC, FichaPayload::manejar);
    }
}
