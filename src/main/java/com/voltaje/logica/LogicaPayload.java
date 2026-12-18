package com.voltaje.logica;

import com.voltaje.Voltaje;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Mensaje de la pantalla del controlador lógico al servidor: "en la regla R, pon el campo C a este valor". */
public record LogicaPayload(BlockPos pos, int regla, int campo, int valor) implements CustomPacketPayload {

    public static final Type<LogicaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "logica"));

    public static final StreamCodec<ByteBuf, LogicaPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, LogicaPayload::pos,
            ByteBufCodecs.VAR_INT, LogicaPayload::regla,
            ByteBufCodecs.VAR_INT, LogicaPayload::campo,
            ByteBufCodecs.VAR_INT, LogicaPayload::valor,
            LogicaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, LogicaPayload::manejar);
    }

    private static void manejar(LogicaPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!player.level().isLoaded(msg.pos()) || player.distanceToSqr(Vec3.atCenterOf(msg.pos())) > 64)
                return;
            if (player.level().getBlockEntity(msg.pos()) instanceof LogicaBlockEntity be)
                be.cambiar(msg.regla(), msg.campo(), msg.valor());
        });
    }
}
