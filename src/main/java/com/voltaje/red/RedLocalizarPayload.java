package com.voltaje.red;

import java.util.List;

import com.voltaje.Voltaje;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor al jugador: los cofres de la red donde está el objeto que ha buscado, para marcarlos. */
public record RedLocalizarPayload(List<BlockPos> sitios) implements CustomPacketPayload {

    public static final Type<RedLocalizarPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "red_localizar"));

    public static final StreamCodec<ByteBuf, RedLocalizarPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list(256)), RedLocalizarPayload::sitios,
            RedLocalizarPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void manejar(RedLocalizarPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> com.voltaje.client.RadarCliente.marcar(msg.sitios(), 0x40E8FF, 300));
    }
}
