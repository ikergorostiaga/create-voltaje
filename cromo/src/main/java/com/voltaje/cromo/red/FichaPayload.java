package com.voltaje.cromo.red;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a un jugador: su ficha de la ciudad (la policía, la fama y el encargo). */
public record FichaPayload(CompoundTag ficha) implements CustomPacketPayload {

    public static final Type<FichaPayload> TYPE = new Type<>(VoltajeCromo.rl("ficha"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FichaPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, FichaPayload::ficha, FichaPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(FichaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> com.voltaje.cromo.client.ciudad.CiudadCliente.recibir(msg.ficha()));
    }
}
