package com.voltaje.red;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Un aviso para la pantalla de la terminal (cómo ha ido un pedido de autocrafteo). */
public record RedAvisoPayload(Component texto) implements CustomPacketPayload {

    public static final Type<RedAvisoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "red_aviso"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RedAvisoPayload> STREAM_CODEC = StreamCodec.composite(
            ComponentSerialization.STREAM_CODEC, RedAvisoPayload::texto,
            RedAvisoPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    static void manejar(RedAvisoPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player().containerMenu instanceof RedMenu menu) {
                menu.aviso = msg.texto();
                menu.avisoHasta = System.currentTimeMillis() + 5000;
            } else
                context.player().displayClientMessage(msg.texto(), true);
        });
    }
}
