package com.voltaje.defensa.arma;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.client.ArmasCliente;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Al que dispara: le has dado (y si ha caído). */
public record ImpactoPayload(boolean muerto) implements CustomPacketPayload {

    public static final Type<ImpactoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "impacto"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ImpactoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ImpactoPayload::muerto, ImpactoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(ImpactoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ArmasCliente.impacto(msg.muerto()));
    }
}
