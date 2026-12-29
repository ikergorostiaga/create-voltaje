package com.voltaje.cromo.red;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a un jugador: lo que le queda de batería en el cuerpo. */
public record EnergiaPayload(int fe) implements CustomPacketPayload {

    public static final Type<EnergiaPayload> TYPE = new Type<>(VoltajeCromo.rl("energia"));
    public static final StreamCodec<RegistryFriendlyByteBuf, EnergiaPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, EnergiaPayload::fe, EnergiaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(EnergiaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> Cuerpo.de(ctx.player()).ponerEnergia(msg.fe()));
    }
}
