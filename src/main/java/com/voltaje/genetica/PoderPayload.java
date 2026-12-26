package com.voltaje.genetica;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Quien va montado en su quimera le manda usar su poder hacia donde mira. */
public record PoderPayload() implements CustomPacketPayload {

    public static final Type<PoderPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "poder_quimera"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PoderPayload> STREAM_CODEC = StreamCodec.unit(new PoderPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof QuimeraEntity q && q.getControllingPassenger() == ctx.player())
                q.usarPoder(ctx.player().getLookAngle());
        }));
    }
}
