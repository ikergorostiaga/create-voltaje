package com.voltaje.defensa.arma;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del jugador al servidor: dispara (apuntando o no) o recarga el arma que lleva en la mano. */
public record ArmaPayload(int accion) implements CustomPacketPayload {

    public static final int DISPARA = 0, DISPARA_APUNTANDO = 1, RECARGA = 2;

    public static final Type<ArmaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "arma"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ArmaPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ArmaPayload::accion, ArmaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(ArmaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p))
                return;
            if (msg.accion() == RECARGA)
                ArmaItem.recargar(p);
            else
                ArmaItem.disparar(p, msg.accion() == DISPARA_APUNTANDO);
        });
    }
}
