package com.voltaje.tableta;

import java.util.List;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a la pantalla de la tableta: cómo está cada máquina vigilada. */
public record TabletaDatosPayload(int menu, List<Linea> lineas) implements CustomPacketPayload {

    public static final Type<TabletaDatosPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "tableta_datos"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TabletaDatosPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TabletaDatosPayload::menu,
            Linea.STREAM_CODEC.apply(ByteBufCodecs.list()), TabletaDatosPayload::lineas,
            TabletaDatosPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** De la pantalla al servidor: abrir la terminal de una línea, o quitarla. */
    public record Accion(int indice, int accion) implements CustomPacketPayload {
        public static final Type<Accion> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "tableta_accion"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Accion> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Accion::indice,
                ByteBufCodecs.VAR_INT, Accion::accion,
                Accion::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof TabletaMenu m && m.containerId == msg.menu())
                m.recibir(msg.lineas());
        }));
        r.playToServer(Accion.TYPE, Accion.STREAM_CODEC, TabletaDatosPayload::manejar);
    }

    private static void manejar(Accion msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof TabletaMenu m && m.stillValid(sp))
                m.accion(sp, msg.indice(), msg.accion());
        });
    }
}
