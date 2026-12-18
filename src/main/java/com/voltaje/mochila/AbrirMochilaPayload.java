package com.voltaje.mochila;

import com.voltaje.Voltaje;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** El jugador ha pulsado la tecla de la mochila: abre la primera que lleve encima. */
public record AbrirMochilaPayload() implements CustomPacketPayload {

    public static final Type<AbrirMochilaPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "abrir_mochila"));
    public static final StreamCodec<ByteBuf, AbrirMochilaPayload> STREAM_CODEC = StreamCodec.unit(new AbrirMochilaPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, AbrirMochilaPayload::manejar);
    }

    private static void manejar(AbrirMochilaPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer p) || p.containerMenu != p.inventoryMenu)
                return;
            var inv = p.getInventory();
            // Primero la de la mano, luego la otra mano y luego el resto del inventario
            int[] orden = new int[37];
            orden[0] = inv.selected;
            orden[1] = 40;
            int k = 2;
            for (int i = 0; i < 36; i++)
                if (i != inv.selected)
                    orden[k++] = i;
            for (int i : orden)
                if (inv.getItem(i).getItem() instanceof MochilaItem) {
                    MochilaMenu.abrir(p, i);
                    return;
                }
            p.displayClientMessage(net.minecraft.network.chat.Component.literal("No llevas ninguna mochila")
                    .withStyle(net.minecraft.ChatFormatting.GRAY), true);
        });
    }
}
