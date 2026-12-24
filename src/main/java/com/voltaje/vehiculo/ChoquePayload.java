package com.voltaje.vehiculo;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** Del que pilota al servidor: la avioneta se ha dado un golpe. La mueve su juego, así que es el único que lo sabe. */
public record ChoquePayload(int avioneta, float golpe) implements CustomPacketPayload {

    public static final Type<ChoquePayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "choque"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ChoquePayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, ChoquePayload::avioneta,
            ByteBufCodecs.FLOAT, ChoquePayload::golpe, ChoquePayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void enviar(AvionetaEntity a, float golpe) {
        PacketDistributor.sendToServer(new ChoquePayload(a.getId(), golpe));
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (msg, ctx) -> ctx.enqueueWork(() -> {
            if (msg.golpe > 0 && ctx.player().getVehicle() instanceof AvionetaEntity a && a.getId() == msg.avioneta && a.getControllingPassenger() == ctx.player())
                a.chocar(msg.golpe);
        }));
    }
}
