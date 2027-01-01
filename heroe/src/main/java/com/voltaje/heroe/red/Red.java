package com.voltaje.heroe.red;

import com.voltaje.heroe.Ajustable;
import com.voltaje.heroe.VoltajeHeroe;
import com.voltaje.heroe.traje.Ordenes;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que el juego de cada jugador le pide al servidor, y lo que el servidor les cuenta a los que están cerca. */
public final class Red {

    private static final StreamCodec<RegistryFriendlyByteBuf, Vec3> SITIO = StreamCodec.of((b, v) -> b.writeVec3(v), b -> b.readVec3());

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeHeroe.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos, ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Una tecla del traje (ver {@link Ordenes}). */
    public record Orden(int que, int dato) implements CustomPacketPayload {
        public static final Type<Orden> TYPE = new Type<>(VoltajeHeroe.rl("orden"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Orden> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Orden::que, ByteBufCodecs.VAR_INT, Orden::dato, Orden::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Todo lo que se ve del traje de alguien. */
    public record Estado(int quien, CompoundTag que) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(VoltajeHeroe.rl("estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Estado::quien, ByteBufCodecs.TRUSTED_COMPOUND_TAG, Estado::que, Estado::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que marcan los relojes del traje propio. */
    public record Relojes(int energia, int chapa, float calor) implements CustomPacketPayload {
        public static final Type<Relojes> TYPE = new Type<>(VoltajeHeroe.rl("relojes"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Relojes> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Relojes::energia, ByteBufCodecs.VAR_INT, Relojes::chapa, ByteBufCodecs.FLOAT, Relojes::calor, Relojes::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static final int RAYO_D = 0, RAYO_I = 1, LLAMA = 2, ONDA = 3, ESTALLIDO = 4, ESCUDO = 5, BOOM = 6;

    /** Un dibujo: de quién sale, hasta dónde llega y con cuánta fuerza. El color es el de la luz de su traje. */
    public record Efecto(int que, int quien, Vec3 a, float fuerza, int color) implements CustomPacketPayload {
        public static final Type<Efecto> TYPE = new Type<>(VoltajeHeroe.rl("efecto"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Efecto> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Efecto::que, ByteBufCodecs.VAR_INT, Efecto::quien, SITIO, Efecto::a, ByteBufCodecs.FLOAT, Efecto::fuerza, ByteBufCodecs.INT,
                Efecto::color, Efecto::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Lo que dice la voz del casco. */
    public record Voz(String que, int color) implements CustomPacketPayload {
        public static final Type<Voz> TYPE = new Type<>(VoltajeHeroe.rl("voz"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Voz> CODEC = StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Voz::que, ByteBufCodecs.INT, Voz::color, Voz::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Dónde está la emergencia y los segundos que quedan; con tipo -1, se acabó. */
    public record Marca(int tipo, Vec3 sitio, int segundos) implements CustomPacketPayload {
        public static final Type<Marca> TYPE = new Type<>(VoltajeHeroe.rl("marca"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Marca> CODEC = StreamCodec.composite(ByteBufCodecs.INT, Marca::tipo, SITIO, Marca::sitio, ByteBufCodecs.VAR_INT, Marca::segundos, Marca::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void efecto(ServerLevel l, int que, Entity quien, Vec3 a, float fuerza, int color) {
        PacketDistributor.sendToPlayersNear(l, null, quien.getX(), quien.getY(), quien.getZ(), 96, new Efecto(que, quien.getId(), a, fuerza, color));
    }

    public static void decir(Player p, String que, int color) {
        if (p instanceof ServerPlayer sp && sp.connection != null)
            PacketDistributor.sendToPlayer(sp, new Voz(que, color));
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
                .playToServer(Orden.TYPE, Orden.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p)
                        Ordenes.cumplir(p, msg.que(), msg.dato());
                }))
                .playToClient(Estado.TYPE, Estado.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player().level().getEntity(msg.quien()) instanceof Player p)
                        Puesto.de(p).leer(msg.que(), p.registryAccess());
                }))
                .playToClient(Relojes.TYPE, Relojes.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.heroe.client.TrajeCliente.relojes(msg)))
                .playToClient(Voz.TYPE, Voz.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.heroe.client.HeroeHud.voz(msg.que(), msg.color())))
                .playToClient(Marca.TYPE, Marca.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.heroe.client.HeroeHud.marca(msg)))
                .playToClient(Efecto.TYPE, Efecto.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.heroe.client.RayosCliente.nuevo(msg)));
    }
}
