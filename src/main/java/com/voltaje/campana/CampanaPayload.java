package com.voltaje.campana;

import com.voltaje.Voltaje;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Lo que se dicen el juego y el servidor sobre la campaña: los capítulos, el progreso y lo que pulsa el jugador. */
public final class CampanaPayload {

    private CampanaPayload() {
    }

    /** Del servidor: todos los capítulos, apretados. */
    public record Capitulos(byte[] datos) implements CustomPacketPayload {
        public static final Type<Capitulos> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "campana_capitulos"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Capitulos> CODEC = StreamCodec.composite(ByteBufCodecs.byteArray(900_000), Capitulos::datos, Capitulos::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** Del servidor: por dónde va, y en "Nuevas" las misiones que acaba de completar. */
    public record Estado(CompoundTag progreso) implements CustomPacketPayload {
        public static final Type<Estado> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "campana_estado"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, Estado::progreso, Estado::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public enum Que {
        COBRAR, COBRAR_TODO, ENTREGAR, LEER, FIJAR
    }

    /** Del jugador: lo que ha pulsado en el libro. */
    public record Pulsa(int que, String mision, int tarea) implements CustomPacketPayload {
        public static final Type<Pulsa> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "campana_pulsa"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pulsa> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Pulsa::que,
                ByteBufCodecs.stringUtf8(200), Pulsa::mision, ByteBufCodecs.VAR_INT, Pulsa::tarea, Pulsa::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToClient(Capitulos.TYPE, Capitulos.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.client.CampanaCliente.capitulos(msg.datos())));
        r.playToClient(Estado.TYPE, Estado.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> com.voltaje.client.CampanaCliente.estado(msg.progreso())));
        r.playToServer(Pulsa.TYPE, Pulsa.CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer p && msg.que() >= 0 && msg.que() < Que.values().length)
                CampanaEventos.pulsar(p, Que.values()[msg.que()], msg.mision(), msg.tarea());
        }));
    }
}
