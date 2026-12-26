package com.voltaje.obra;

import com.voltaje.Voltaje;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** El juego pide un plano por su nombre de archivo (para dibujar el holograma) y el servidor se lo manda, apretado. */
public record PlanoPayload(String id, byte[] datos) implements CustomPacketPayload {

    public static final Type<PlanoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "plano"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PlanoPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(32), PlanoPayload::id,
            ByteBufCodecs.byteArray(1_000_000), PlanoPayload::datos, PlanoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public record Pedir(String id) implements CustomPacketPayload {
        public static final Type<Pedir> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "plano_pedir"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pedir> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.stringUtf8(32), Pedir::id, Pedir::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.client.ObraCliente.recibir(msg.id, msg.datos)));
        r.playToServer(Pedir.TYPE, Pedir.STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p))
                return;
            Plano plano = ArchivoPlano.leer(p.server, msg.id);
            if (plano != null)
                PacketDistributor.sendToPlayer(p, new PlanoPayload(msg.id, apretar(plano.escribir(p.registryAccess(), false))));
        }));
    }

    private static byte[] apretar(CompoundTag t) {
        var b = new java.io.ByteArrayOutputStream();
        try {
            net.minecraft.nbt.NbtIo.writeCompressed(t, b);
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
        return b.toByteArray();
    }
}
