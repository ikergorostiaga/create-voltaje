package com.voltaje.feria.red;

import com.voltaje.feria.Ajustable;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.montana.EstacionBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que el juego de cada jugador le pide al servidor, y lo que este le cuenta de la carrera. */
public final class Red {

    private static final StreamCodec<RegistryFriendlyByteBuf, int[]> NUMEROS = StreamCodec.of((b, v) -> b.writeVarIntArray(v), b -> b.readVarIntArray(80_000));

    private Red() {
    }

    /** Un ajuste de una máquina, desde su pantalla. */
    public record Ajuste(BlockPos pos, int campo, int valor) implements CustomPacketPayload {
        public static final Type<Ajuste> TYPE = new Type<>(VoltajeFeria.rl("ajuste"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Ajuste> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Ajuste::pos,
                ByteBufCodecs.VAR_INT, Ajuste::campo, ByteBufCodecs.VAR_INT, Ajuste::valor, Ajuste::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Una orden del constructor de montañas rusas: poner una pieza, quitar la última... */
    public record Obra(BlockPos pos, int que, int valor, boolean excavar) implements CustomPacketPayload {
        public static final Type<Obra> TYPE = new Type<>(VoltajeFeria.rl("obra"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Obra> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Obra::pos,
                ByteBufCodecs.VAR_INT, Obra::que, ByteBufCodecs.VAR_INT, Obra::valor, ByteBufCodecs.BOOL, Obra::excavar, Obra::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El nombre de una montaña rusa. */
    public record Nombre(BlockPos pos, String nombre) implements CustomPacketPayload {
        public static final Type<Nombre> TYPE = new Type<>(VoltajeFeria.rl("nombre"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Nombre> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Nombre::pos,
                ByteBufCodecs.stringUtf8(48), Nombre::nombre, Nombre::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** El dibujo de un circuito y la mejor vuelta, para el mapa y para el fantasma. */
    public record Circuito(BlockPos pos, int[] trazada, int[] fantasma, String tipo, int color, String nombre) implements CustomPacketPayload {
        public static final Type<Circuito> TYPE = new Type<>(VoltajeFeria.rl("circuito"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Circuito> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Circuito::pos, NUMEROS, Circuito::trazada, NUMEROS, Circuito::fantasma,
                ByteBufCodecs.stringUtf8(96), Circuito::tipo, ByteBufCodecs.VAR_INT, Circuito::color, ByteBufCodecs.stringUtf8(48), Circuito::nombre, Circuito::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Cómo va la carrera para uno: los datos de su marcador, y por dónde va cada uno (el sitio y su color). */
    public record Marcador(BlockPos pos, int[] datos, int[] sitios) implements CustomPacketPayload {
        public static final int ESTADO = 0, LUCES = 1, VUELTA = 2, VUELTAS = 3, PUESTO = 4, TOTAL = 5, TIEMPO = 6, ULTIMA = 7, MEJOR = 8, RECORD = 9, AVISOS = 10, CARRERA = 11, YO = 12;
        public static final Type<Marcador> TYPE = new Type<>(VoltajeFeria.rl("marcador"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Marcador> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Marcador::pos, NUMEROS, Marcador::datos, NUMEROS, Marcador::sitios, Marcador::new);

        /** Ya no está corriendo. */
        public static Marcador nada(BlockPos p) {
            return new Marcador(p, new int[0], new int[0]);
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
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
                .playToServer(Obra.TYPE, Obra.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer p && cerca(p, msg.pos()) && p.mayBuild() && p.level().getBlockEntity(msg.pos()) instanceof EstacionBlockEntity e)
                        e.obra(p, msg.que(), msg.valor(), msg.excavar());
                }))
                .playToServer(Nombre.TYPE, Nombre.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
                    Player p = ctx.player();
                    if (cerca(p, msg.pos()) && p.level().getBlockEntity(msg.pos()) instanceof EstacionBlockEntity e)
                        e.llamar(msg.nombre().strip());
                    else if (cerca(p, msg.pos()) && p.level().getBlockEntity(msg.pos()) instanceof MetaBlockEntity m)
                        m.llamar(msg.nombre().strip());
                }))
                .playToClient(Circuito.TYPE, Circuito.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.feria.client.CarreraCliente.circuito(msg)))
                .playToClient(Marcador.TYPE, Marcador.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.feria.client.CarreraCliente.marcador(msg)));
    }
}
