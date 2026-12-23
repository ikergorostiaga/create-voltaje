package com.voltaje.defensa.torreta;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del jugador al servidor: "estoy sentado en una torreta y tengo apretado el gatillo". */
public record DisparoPayload() implements CustomPacketPayload {

    public static final DisparoPayload UNICO = new DisparoPayload();
    public static final Type<DisparoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "disparo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DisparoPayload> STREAM_CODEC = StreamCodec.unit(UNICO);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(DisparoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof AsientoTorretaEntity a
                    && a.level().getBlockEntity(a.blockPosition()) instanceof TripuladaBlockEntity t)
                t.apretar(ctx.player());
        });
    }
}
