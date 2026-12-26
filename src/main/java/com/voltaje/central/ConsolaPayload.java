package com.voltaje.central;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** De la pantalla de la consola al servidor: alguien ha pulsado el botón rojo. */
public record ConsolaPayload(BlockPos pos) implements CustomPacketPayload {

    public static final Type<ConsolaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "consola_central"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ConsolaPayload> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, ConsolaPayload::pos, ConsolaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /** Del servidor al jugador: enciende la pantalla, con lo que pasa ahora mismo. */
    public record Abrir(BlockPos pos, int estado) implements CustomPacketPayload {
        public static final Type<Abrir> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "abrir_consola"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Abrir> STREAM_CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Abrir::pos, ByteBufCodecs.VAR_INT, Abrir::estado, Abrir::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToServer(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer p && p.distanceToSqr(msg.pos().getCenter()) < 64 && p.level().getBlockEntity(msg.pos()) instanceof ConsolaCentralBlockEntity c)
                c.encender(p.serverLevel());
        }));
        r.playToClient(Abrir.TYPE, Abrir.STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> abrir(msg)));
    }

    private static void abrir(Abrir msg) {
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient())
            com.voltaje.client.ConsolaScreen.abrir(msg.pos(), msg.estado());
    }
}
