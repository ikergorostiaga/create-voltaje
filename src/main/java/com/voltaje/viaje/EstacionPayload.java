package com.voltaje.viaje;

import java.util.List;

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

/** Del servidor al jugador que le ha dado a una estación: a dónde puede ir. */
public record EstacionPayload(BlockPos pos, String nombre, int energia, List<Linea> destinos) implements CustomPacketPayload {

    public record Linea(BlockPos pos, String nombre, int bloques) {
        static final StreamCodec<RegistryFriendlyByteBuf, Linea> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Linea::pos, ByteBufCodecs.stringUtf8(64), Linea::nombre,
                ByteBufCodecs.VAR_INT, Linea::bloques, Linea::new);
    }

    public static final Type<EstacionPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "estacion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EstacionPayload> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, EstacionPayload::pos,
            ByteBufCodecs.stringUtf8(64), EstacionPayload::nombre, ByteBufCodecs.VAR_INT, EstacionPayload::energia,
            Linea.STREAM_CODEC.apply(ByteBufCodecs.list()), EstacionPayload::destinos, EstacionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** De la pantalla al servidor: el nombre nuevo de la estación y a dónde ir (a sí misma = a ningún sitio). */
    public record Accion(BlockPos pos, String nombre, BlockPos destino) implements CustomPacketPayload {
        public static final Type<Accion> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "estacion_accion"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Accion> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Accion::pos, ByteBufCodecs.stringUtf8(64),
                Accion::nombre, BlockPos.STREAM_CODEC, Accion::destino, Accion::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.client.EstacionScreen.abrir(msg)));
        r.playToServer(Accion.TYPE, Accion.STREAM_CODEC, EstacionPayload::manejar);
    }

    private static void manejar(Accion msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || sp.distanceToSqr(msg.pos().getCenter()) > 100 || !(sp.level().getBlockEntity(msg.pos()) instanceof EstacionTuboBlockEntity e))
                return;
            if (!msg.nombre().strip().equals(e.getNombre()))
                e.nombrar(msg.nombre());
            if (!msg.destino().equals(msg.pos()))
                e.viajar(sp, msg.destino());
        });
    }
}
