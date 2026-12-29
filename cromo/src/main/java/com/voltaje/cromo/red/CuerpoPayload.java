package com.voltaje.cromo.red;

import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a los jugadores: lo que lleva esa entidad por dentro. */
public record CuerpoPayload(int entidad, CompoundTag cuerpo) implements CustomPacketPayload {

    public static final Type<CuerpoPayload> TYPE = new Type<>(VoltajeCromo.rl("cuerpo"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CuerpoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CuerpoPayload::entidad, ByteBufCodecs.TRUSTED_COMPOUND_TAG, CuerpoPayload::cuerpo, CuerpoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(CuerpoPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().level().getEntity(msg.entidad()) instanceof LivingEntity e)
                Cuerpo.de(e).leer(msg.cuerpo());
        });
    }
}
