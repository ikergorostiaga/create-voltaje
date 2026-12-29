package com.voltaje.defensa.mar;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** El capitán del barco de guerra toca la bocina. */
public record BocinaPayload() implements CustomPacketPayload {

    public static final Type<BocinaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "bocina"));
    public static final StreamCodec<RegistryFriendlyByteBuf, BocinaPayload> STREAM_CODEC = StreamCodec.unit(new BocinaPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(BocinaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof BarcoGuerraEntity b)
                b.bocina(ctx.player());
        });
    }
}
