package com.voltaje.red;

import java.util.List;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor al jugador: lo que hay en la red de almacenamiento (un objeto de cada tipo y cuántos hay). */
public record RedContenidoPayload(int menu, boolean encendida, List<ItemStack> tipos, List<Integer> cantidades)
        implements CustomPacketPayload {

    public static final Type<RedContenidoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "red_contenido"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RedContenidoPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RedContenidoPayload::menu,
            ByteBufCodecs.BOOL, RedContenidoPayload::encendida,
            ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), RedContenidoPayload::tipos,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), RedContenidoPayload::cantidades,
            RedContenidoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void manejar(RedContenidoPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof RedMenu m && m.containerId == msg.menu())
                m.recibir(msg);
        });
    }
}
