package com.voltaje.cromo.ciber;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a un jugador: que se le abre la pantalla de romper el código, y qué código es. */
public record CodigoPayload(BlockPos nodo, long codigo, int dificultad) implements CustomPacketPayload {

    public static final Type<CodigoPayload> TYPE = new Type<>(VoltajeCromo.rl("codigo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CodigoPayload> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, CodigoPayload::nodo, ByteBufCodecs.VAR_LONG, CodigoPayload::codigo,
            ByteBufCodecs.VAR_INT, CodigoPayload::dificultad, CodigoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void enviar(ServerPlayer p, Sesion.Intento i) {
        if (p.connection != null && !(p instanceof net.neoforged.neoforge.common.util.FakePlayer))
            PacketDistributor.sendToPlayer(p, new CodigoPayload(i.nodo(), i.codigo(), i.dificultad()));
    }

    public static void manejar(CodigoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> com.voltaje.cromo.client.ciber.CiberCliente.codigo(msg.nodo(), msg.codigo(), msg.dificultad()));
    }
}
