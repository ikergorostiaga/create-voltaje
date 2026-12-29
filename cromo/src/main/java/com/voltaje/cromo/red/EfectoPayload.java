package com.voltaje.cromo.red;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a los que lo ven: algo que solo es para la vista (un destello, el arranque de un implante...). */
public record EfectoPayload(int entidad, int que, int dato) implements CustomPacketPayload {

    /** ARRANQUE: el dato es el número del implante recién puesto. CAMUFLAJE: 1 al encenderlo y 0 al apagarlo. CAIDA: los bloques. */
    public static final int ARRANQUE = 0, SUPERSALTO = 1, CAIDA = 2, CAMUFLAJE = 3, CORAZON = 4;

    public static final Type<EfectoPayload> TYPE = new Type<>(VoltajeCromo.rl("efecto"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EfectoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EfectoPayload::entidad, ByteBufCodecs.VAR_INT, EfectoPayload::que, ByteBufCodecs.VAR_INT, EfectoPayload::dato, EfectoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void enviar(LivingEntity e, int que, int dato) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(e, new EfectoPayload(e.getId(), que, dato));
    }

    public static void manejar(EfectoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getEntity(msg.entidad()) instanceof LivingEntity e)
                com.voltaje.cromo.client.EfectosCliente.recibir(e, msg.que(), msg.dato());
        });
    }
}
