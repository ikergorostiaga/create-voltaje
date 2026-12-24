package com.voltaje.espacio.red;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.CoheteLunarEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Los avisos del juego de cada jugador al servidor: los botones de las máquinas y la tecla de despegar. */
public final class Red {

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeEspacio.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El piloto quiere despegar. */
    public record Despegue(int cohete) implements CustomPacketPayload {
        public static final Type<Despegue> TYPE = new Type<>(VoltajeEspacio.rl("despegue"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Despegue> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Despegue::cohete, Despegue::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(Ajuste.TYPE, Ajuste.CODEC, Red::ajustar).playToServer(Despegue.TYPE, Despegue.CODEC, Red::despegar);
    }

    private static void ajustar(Ajuste msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var p = ctx.player();
            if (p.level().isLoaded(msg.pos()) && p.distanceToSqr(msg.pos().getCenter()) < 100 && p.level().getBlockEntity(msg.pos()) instanceof AparatoBlockEntity a)
                a.ajustar(p, msg.campo(), msg.valor());
        });
    }

    private static void despegar(Despegue msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().getVehicle() instanceof CoheteLunarEntity c && c.getId() == msg.cohete())
                c.despegar(ctx.player());
        });
    }
}
