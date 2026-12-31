package com.voltaje.feria.red;

import com.voltaje.feria.Ajustable;
import com.voltaje.feria.VoltajeFeria;
import com.voltaje.feria.montana.EstacionBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que el juego de cada jugador le pide al servidor. */
public final class Red {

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
                }));
    }
}
