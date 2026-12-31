package com.voltaje.infeccion.red;

import com.voltaje.infeccion.Ajustable;
import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Los avisos entre el juego de cada jugador y el servidor. */
public final class Red {

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeInfeccion.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El foco que hay cerca: dónde, en qué etapa (0 si se está curando), hasta dónde llega, y por dónde va la onda que lo cura (o -1). */
    public record Cerca(BlockPos centro, int etapa, int radio, float onda) implements CustomPacketPayload {
        public static final Type<Cerca> TYPE = new Type<>(VoltajeInfeccion.rl("cerca"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Cerca> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Cerca::centro,
                ByteBufCodecs.VAR_INT, Cerca::etapa, ByteBufCodecs.VAR_INT, Cerca::radio, ByteBufCodecs.FLOAT, Cerca::onda, Cerca::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Cómo de enfermo está un jugador. */
    public record Enfermo(int id, float nivel, int inmune, int freno) implements CustomPacketPayload {
        public static final Type<Enfermo> TYPE = new Type<>(VoltajeInfeccion.rl("enfermo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Enfermo> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Enfermo::id,
                ByteBufCodecs.FLOAT, Enfermo::nivel, ByteBufCodecs.VAR_INT, Enfermo::inmune, ByteBufCodecs.VAR_INT, Enfermo::freno, Enfermo::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que ve el escáner: el corazón más cercano (etapa 0 si no hay), sus bloques, y a quién apunta (o -1) con lo enfermo que está. */
    public record Lectura(BlockPos corazon, int etapa, int bloques, int avance, int quien, float nivel) implements CustomPacketPayload {
        public static final Type<Lectura> TYPE = new Type<>(VoltajeInfeccion.rl("lectura"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Lectura> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Lectura::corazon,
                ByteBufCodecs.VAR_INT, Lectura::etapa, ByteBufCodecs.VAR_INT, Lectura::bloques, ByteBufCodecs.VAR_INT, Lectura::avance, ByteBufCodecs.VAR_INT, Lectura::quien,
                ByteBufCodecs.FLOAT, Lectura::nivel, Lectura::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El suelo tiembla: con qué fuerza, cuánto tiempo, desde dónde y hasta qué distancia se nota. */
    public record Temblor(Vec3 donde, float fuerza, int ticks, float alcance) implements CustomPacketPayload {
        public static final Type<Temblor> TYPE = new Type<>(VoltajeInfeccion.rl("temblor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Temblor> CODEC = StreamCodec.composite(ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f), Temblor::donde,
                ByteBufCodecs.FLOAT, Temblor::fuerza, ByteBufCodecs.VAR_INT, Temblor::ticks, ByteBufCodecs.FLOAT, Temblor::alcance, Temblor::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void temblar(ServerLevel l, Vec3 donde, float fuerza, int ticks, float alcance) {
        PacketDistributor.sendToPlayersNear(l, null, donde.x, donde.y, donde.z, alcance * 1.2, new Temblor(donde, fuerza, ticks, alcance));
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(Ajuste.TYPE, Ajuste.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    var p = ctx.player();
                    if (p.level().isLoaded(msg.pos()) && p.distanceToSqr(msg.pos().getCenter()) < 100 && p.level().getBlockEntity(msg.pos()) instanceof Ajustable a)
                        a.ajustar(p, msg.campo(), msg.valor());
                }))
                .playToClient(Cerca.TYPE, Cerca.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.infeccion.client.NieblaCliente.saber(msg)))
                .playToClient(Enfermo.TYPE, Enfermo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.infeccion.client.EnfermoCliente.saber(msg)))
                .playToClient(Lectura.TYPE, Lectura.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.infeccion.client.EscanerCliente.saber(msg)))
                .playToClient(Temblor.TYPE, Temblor.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.infeccion.client.TemblorCliente.sumar(msg.donde(), msg.fuerza(), msg.ticks(), msg.alcance())));
    }
}
