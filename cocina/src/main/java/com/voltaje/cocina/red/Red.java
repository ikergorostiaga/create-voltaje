package com.voltaje.cocina.red;

import com.voltaje.cocina.Ajustable;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.efecto.ComidaLoca;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que el juego de cada jugador le pide al servidor, y los dibujos que el servidor les manda a los que están cerca. */
public final class Red {

    private static final StreamCodec<RegistryFriendlyByteBuf, Vec3> SITIO = StreamCodec.of((b, v) -> b.writeVec3(v), b -> b.readVec3());

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeCocina.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Ha vuelto a saltar en el aire después de comer el cocido. */
    public record Gas() implements CustomPacketPayload {
        public static final Type<Gas> TYPE = new Type<>(VoltajeCocina.rl("gas"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Gas> CODEC = StreamCodec.unit(new Gas());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Algo que va de un sitio a otro: un rayo (cuantas es 0) o las esmeraldas que paga un cliente. */
    public record Vuelo(Vec3 de, Vec3 a, int cuantas) implements CustomPacketPayload {
        public static final Type<Vuelo> TYPE = new Type<>(VoltajeCocina.rl("vuelo"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Vuelo> CODEC = StreamCodec.composite(SITIO, Vuelo::de, SITIO, Vuelo::a, ByteBufCodecs.VAR_INT, Vuelo::cuantas, Vuelo::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void rayo(ServerLevel l, Vec3 de, Vec3 a) {
        PacketDistributor.sendToPlayersNear(l, null, a.x, a.y, a.z, 48, new Vuelo(de, a, 0));
    }

    public static void esmeraldas(ServerLevel l, Vec3 de, Vec3 a, int cuantas) {
        PacketDistributor.sendToPlayersNear(l, null, a.x, a.y, a.z, 40, new Vuelo(de, a, Math.max(1, cuantas)));
    }

    private static boolean cerca(Player p, BlockPos pos) {
        return p.level().isLoaded(pos) && p.distanceToSqr(pos.getCenter()) < 100 && p.isAlive() && !p.isSpectator();
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1")
                .playToServer(Ajuste.TYPE, Ajuste.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    Player p = ctx.player();
                    if (cerca(p, msg.pos()) && p.level().getBlockEntity(msg.pos()) instanceof Ajustable a)
                        a.ajustar(p, msg.campo(), msg.valor());
                }))
                .playToServer(Gas.TYPE, Gas.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p)
                        ComidaLoca.gas(p);
                }))
                .playToClient(Vuelo.TYPE, Vuelo.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.cocina.client.VuelosCliente.nuevo(msg)));
    }
}
