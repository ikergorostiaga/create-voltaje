package com.voltaje.seguridad;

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

/** Del teclado al servidor: el código que ha escrito el jugador (para abrir, o el nuevo código del dueño). */
public record CodigoPayload(BlockPos pos, String codigo, int modo) implements CustomPacketPayload {

    public static final int ABRIR = 0, NUEVO = 1;

    public static final Type<CodigoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "codigo"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CodigoPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, CodigoPayload::pos,
            ByteBufCodecs.stringUtf8(16), CodigoPayload::codigo,
            ByteBufCodecs.VAR_INT, CodigoPayload::modo,
            CodigoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Del servidor al jugador: abre el teclado de ese bloque. */
    public record Abrir(BlockPos pos, int modo) implements CustomPacketPayload {
        public static final Type<Abrir> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "abrir_teclado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Abrir> STREAM_CODEC = StreamCodec.composite(
                BlockPos.STREAM_CODEC, Abrir::pos,
                ByteBufCodecs.VAR_INT, Abrir::modo,
                Abrir::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToServer(TYPE, STREAM_CODEC, CodigoPayload::manejar);
        r.playToClient(Abrir.TYPE, Abrir.STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> abrirTeclado(msg)));
    }

    private static void abrirTeclado(Abrir msg) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
            com.voltaje.client.TecladoScreen.abrir(msg.pos(), msg.modo());
    }

    private static void manejar(CodigoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || sp.distanceToSqr(msg.pos().getCenter()) > 64)
                return;
            String c = msg.codigo().replaceAll("[^0-9]", "");
            if (c.length() > 8)
                return;
            if (sp.level().getBlockEntity(msg.pos()) instanceof ConCodigo cc)
                cc.codigo(sp, c, msg.modo());
        });
    }
}
