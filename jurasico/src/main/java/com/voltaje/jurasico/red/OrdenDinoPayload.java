package com.voltaje.jurasico.red;

import com.voltaje.jurasico.VoltajeJurasico;
import com.voltaje.jurasico.dino.DinoEntity;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** De un jugador a su dinosaurio: un botón de su pantalla (0 libre, 1 seguir, 2 quieto) o el mordisco del que va montado. */
public record OrdenDinoPayload(int dino, int que) implements CustomPacketPayload {

    public static final int MORDER = 3;

    public static final Type<OrdenDinoPayload> TYPE = new Type<>(VoltajeJurasico.rl("orden_dino"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OrdenDinoPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OrdenDinoPayload::dino, ByteBufCodecs.VAR_INT,
            OrdenDinoPayload::que, OrdenDinoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(OrdenDinoPayload m, IPayloadContext c) {
        c.enqueueWork(() -> {
            if (!(c.player() instanceof ServerPlayer p) || !p.isAlive() || !(p.level().getEntity(m.dino) instanceof DinoEntity d) || !d.isOwnedBy(p) || p.distanceTo(d) > 24)
                return;
            if (m.que == MORDER) {
                if (d.getControllingPassenger() == p)
                    d.morderMontado(p);
            } else if (m.que >= DinoEntity.LIBRE && m.que <= DinoEntity.QUIETO && !d.suelto())
                d.ordenar(m.que);
        });
    }
}
