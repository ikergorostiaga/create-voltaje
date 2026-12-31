package com.voltaje.planeta.red;

import java.util.List;

import com.voltaje.planeta.Ajustable;
import com.voltaje.planeta.VoltajePlaneta;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Los avisos entre el juego de cada jugador y el servidor. */
public final class Red {

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajePlaneta.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que saben las estaciones que cubren a este jugador. */
    public record Avisos(List<Aviso> todos) implements CustomPacketPayload {
        public static final Type<Avisos> TYPE = new Type<>(VoltajePlaneta.rl("avisos"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Avisos> CODEC = StreamCodec.composite(Aviso.CODEC.apply(ByteBufCodecs.list(16)), Avisos::todos, Avisos::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El suelo tiembla: con qué fuerza, cuánto tiempo, desde dónde y hasta qué distancia se nota. */
    public record Temblor(Vec3 donde, float fuerza, int ticks, float alcance) implements CustomPacketPayload {
        public static final Type<Temblor> TYPE = new Type<>(VoltajePlaneta.rl("temblor"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Temblor> CODEC = StreamCodec.composite(ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f), Temblor::donde,
                ByteBufCodecs.FLOAT, Temblor::fuerza, ByteBufCodecs.VAR_INT, Temblor::ticks, ByteBufCodecs.FLOAT, Temblor::alcance, Temblor::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Un bloque que se ha llevado el tornado: se queda dando vueltas en él. */
    public record Escombro(int tornado, int bloque, BlockPos desde) implements CustomPacketPayload {
        public static final Type<Escombro> TYPE = new Type<>(VoltajePlaneta.rl("escombro"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Escombro> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Escombro::tornado, ByteBufCodecs.VAR_INT, Escombro::bloque,
                BlockPos.STREAM_CODEC, Escombro::desde, Escombro::new);

        public Escombro(int tornado, BlockState st, BlockPos desde) {
            this(tornado, Block.getId(st), desde);
        }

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
                .playToClient(Avisos.TYPE, Avisos.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.planeta.client.DesastresCliente.saber(msg.todos())))
                .playToClient(Temblor.TYPE, Temblor.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.planeta.client.TemblorCliente.sumar(msg.donde(), msg.fuerza(), msg.ticks(), msg.alcance())))
                .playToClient(Escombro.TYPE, Escombro.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.planeta.client.DesastresCliente.escombro(msg.tornado(), msg.bloque(), msg.desde())));
    }
}
