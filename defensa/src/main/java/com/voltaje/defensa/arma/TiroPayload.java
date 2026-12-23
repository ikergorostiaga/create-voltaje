package com.voltaje.defensa.arma;

import java.util.List;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.client.ArmasCliente;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a los que están cerca: alguien ha disparado, y dónde han dado sus balas (para dibujar las estelas). */
public record TiroPayload(int quien, List<Vec3> fines, int arma) implements CustomPacketPayload {

    public static final Type<TiroPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "tiro"));
    private static final StreamCodec<FriendlyByteBuf, Vec3> PUNTO = StreamCodec.of((b, v) -> b.writeVec3(v), FriendlyByteBuf::readVec3);
    public static final StreamCodec<RegistryFriendlyByteBuf, TiroPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, TiroPayload::quien,
            PUNTO.<RegistryFriendlyByteBuf>cast().apply(ByteBufCodecs.list(32)), TiroPayload::fines,
            ByteBufCodecs.VAR_INT, TiroPayload::arma,
            TiroPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(TiroPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> ArmasCliente.tiro(msg));
    }
}
