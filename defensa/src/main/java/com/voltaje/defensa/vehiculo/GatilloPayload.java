package com.voltaje.defensa.vehiculo;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Montado en un mecha o un tanque, el jugador tiene apretado el botón izquierdo o el derecho del ratón. */
public record GatilloPayload(boolean derecho) implements CustomPacketPayload {

    public static final Type<GatilloPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "gatillo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GatilloPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, GatilloPayload::derecho, GatilloPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(GatilloPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof VehiculoBlindado v)
                v.apretar(ctx.player(), msg.derecho());
        });
    }
}
