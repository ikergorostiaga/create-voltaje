package com.voltaje.pantalla;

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

/** De la pantalla de edición al servidor: el texto, el color y la velocidad para todo el grupo de pantallas. */
public record PantallaLedPayload(BlockPos pos, String texto, int color, int velocidad) implements CustomPacketPayload {

    public static final Type<PantallaLedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "pantalla_led"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PantallaLedPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, PantallaLedPayload::pos,
            ByteBufCodecs.stringUtf8(256), PantallaLedPayload::texto,
            ByteBufCodecs.INT, PantallaLedPayload::color,
            ByteBufCodecs.VAR_INT, PantallaLedPayload::velocidad,
            PantallaLedPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, PantallaLedPayload::manejar);
    }

    private static void manejar(PantallaLedPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || sp.distanceToSqr(msg.pos().getCenter()) > 400)
                return;
            if (!(sp.level().getBlockEntity(msg.pos()) instanceof PantallaLedBlockEntity))
                return;
            String t = msg.texto().replaceAll("[\\p{Cntrl}§]", "");
            for (BlockPos p : PantallaLedBlockEntity.grupo(sp.level(), msg.pos()))
                if (sp.level().getBlockEntity(p) instanceof PantallaLedBlockEntity be)
                    be.aplicar(t, msg.color(), msg.velocidad());
        });
    }
}
