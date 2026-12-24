package com.voltaje.recreativa;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Lo que se dicen el que juega y la máquina: abrir la pantalla (del servidor al jugador), lo que se ve en ella (del jugador a los
 * demás), los puntos al acabar y que lo ha dejado.
 */
public record PartidaPayload(BlockPos pos, int que, int juego, int puntos, byte[] foto) implements CustomPacketPayload {

    public static final int ABRIR = 0, FOTO = 1, FIN = 2, SALIR = 3;
    public static final byte[] NADA = new byte[0];
    private static final int MAX_FOTO = 96 * 84 * 2;

    public static final Type<PartidaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "partida"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PartidaPayload> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, PartidaPayload::pos, ByteBufCodecs.VAR_INT, PartidaPayload::que,
            ByteBufCodecs.VAR_INT, PartidaPayload::juego, ByteBufCodecs.VAR_INT, PartidaPayload::puntos, ByteBufCodecs.byteArray(MAX_FOTO), PartidaPayload::foto, PartidaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playBidirectional(TYPE, STREAM_CODEC, PartidaPayload::manejar);
    }

    private static void manejar(PartidaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p)) {
                com.voltaje.client.RecreativaScreen.recibir(msg);
                return;
            }
            if (!p.level().isLoaded(msg.pos) || !(p.level().getBlockEntity(msg.pos) instanceof RecreativaBlockEntity r) || !r.juega(p))
                return;
            switch (msg.que) {
                case FOTO -> r.repartir(p, msg);
                case FIN -> r.acabar(p, msg.juego, msg.puntos);
                case SALIR -> r.soltar();
                default -> {
                }
            }
        });
    }
}
