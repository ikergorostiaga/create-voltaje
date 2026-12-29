package com.voltaje.defensa.mando;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.arma.ArmaPayload;
import com.voltaje.defensa.arma.ImpactoPayload;
import com.voltaje.defensa.arma.OndaPayload;
import com.voltaje.defensa.arma.TiroPayload;
import com.voltaje.defensa.guerra.NucleoGuerraBlockEntity;
import com.voltaje.defensa.mar.BocinaPayload;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.ovni.TransmisorBlockEntity;
import com.voltaje.defensa.silo.SiloBlockEntity;
import com.voltaje.defensa.torreta.DisparoPayload;
import com.voltaje.defensa.vehiculo.GatilloPayload;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * De las pantallas propias al servidor: un botón del núcleo o una orden del centro de mando. {@code torreta} es a cuál
 * va la orden, o el propio bloque para "todas".
 */
public record MandoPayload(BlockPos pos, BlockPos torreta, int accion) implements CustomPacketPayload {

    public static final int ENCENDER = 0, APAGAR = 1, MODO = 2;

    public static final Type<MandoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "mando"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MandoPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, MandoPayload::pos,
            BlockPos.STREAM_CODEC, MandoPayload::torreta,
            ByteBufCodecs.VAR_INT, MandoPayload::accion,
            MandoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, MandoPayload::manejar)
                .playToServer(DisparoPayload.TYPE, DisparoPayload.STREAM_CODEC, DisparoPayload::manejar)
                .playToServer(GatilloPayload.TYPE, GatilloPayload.STREAM_CODEC, GatilloPayload::manejar)
                .playToServer(BocinaPayload.TYPE, BocinaPayload.STREAM_CODEC, BocinaPayload::manejar)
                .playToServer(ArmaPayload.TYPE, ArmaPayload.STREAM_CODEC, ArmaPayload::manejar)
                .playToClient(TiroPayload.TYPE, TiroPayload.STREAM_CODEC, TiroPayload::manejar)
                .playToClient(ImpactoPayload.TYPE, ImpactoPayload.STREAM_CODEC, ImpactoPayload::manejar)
                .playToClient(OndaPayload.TYPE, OndaPayload.STREAM_CODEC, OndaPayload::manejar);
    }

    private static void manejar(MandoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || !sp.level().isLoaded(msg.pos())
                    || sp.distanceToSqr(msg.pos().getCenter()) > 64)
                return;
            var be = sp.level().getBlockEntity(msg.pos());
            if (be instanceof NucleoBlockEntity n)
                n.boton(sp, msg.accion());
            else if (be instanceof CentroMandoBlockEntity c)
                c.orden(msg.torreta().equals(msg.pos()) ? null : msg.torreta(), msg.accion());
            else if (be instanceof SiloBlockEntity s)
                s.orden(sp, msg.torreta(), msg.accion());
            else if (be instanceof NucleoGuerraBlockEntity g)
                g.boton(sp, msg.torreta(), msg.accion());
            else if (be instanceof TransmisorBlockEntity t)
                t.boton(sp);
        });
    }
}
