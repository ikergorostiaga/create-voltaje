package com.voltaje.defensa.arma;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.client.TemblorCliente;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a los jugadores: ahí ha temblado el suelo. */
public record OndaPayload(Vec3 donde) implements CustomPacketPayload {

    public static final Type<OndaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "onda"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OndaPayload> STREAM_CODEC = StreamCodec.of(
            (b, m) -> b.writeVec3(m.donde), b -> new OndaPayload(b.readVec3()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(OndaPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> TemblorCliente.sumar(msg.donde, 1.4f, 14, 40));
    }
}
