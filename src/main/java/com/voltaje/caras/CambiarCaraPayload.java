package com.voltaje.caras;

import com.voltaje.Voltaje;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Mensaje que manda la pantalla de caras al servidor: "en el bloque de esta posición,
 * pon la salida (o la entrada) en esta cara".
 */
public record CambiarCaraPayload(BlockPos pos, Direction cara, boolean entrada) implements CustomPacketPayload {

    public static final Type<CambiarCaraPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "cambiar_cara"));

    private static final StreamCodec<ByteBuf, Direction> DIRECCION =
            ByteBufCodecs.VAR_INT.map(Direction::from3DDataValue, Direction::get3DDataValue);

    public static final StreamCodec<ByteBuf, CambiarCaraPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CambiarCaraPayload::pos,
            DIRECCION, CambiarCaraPayload::cara,
            ByteBufCodecs.BOOL, CambiarCaraPayload::entrada,
            CambiarCaraPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, CambiarCaraPayload::manejar);
    }

    private static void manejar(CambiarCaraPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            Level level = player.level();
            BlockPos pos = msg.pos();
            // Solo si el bloque está cargado y el jugador está cerca
            if (!level.isLoaded(pos) || player.distanceToSqr(Vec3.atCenterOf(pos)) > 64)
                return;
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof ConCaras bloque))
                return;
            if (bloque.caraPorCara()) {
                bloque.ciclar(level, pos, state, msg.cara(), msg.entrada());
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.8f, 1.3f);
                return;
            }
            if (msg.entrada() && !bloque.entradaUnica())
                return;
            Direction salida = msg.entrada() ? msg.cara().getOpposite() : msg.cara();
            if (bloque.salida(state) == salida)
                return;
            bloque.ponerSalida(level, pos, state, salida);
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ROTATE_ITEM, SoundSource.BLOCKS, 0.8f, 1.0f);
        });
    }
}
