package com.voltaje.almacen;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Lo que manda la pantalla del almacén al servidor.
 * modo 0: coger un montón en el ratón. 1: coger uno. 2: un montón directo al inventario.
 * 3: meter en el almacén lo que llevas en el ratón.
 */
public record AlmacenPayload(BlockPos pos, ItemStack tipo, int modo) implements CustomPacketPayload {

    public static final int COGER = 0, COGER_UNO = 1, AL_INVENTARIO = 2, METER = 3;

    public static final Type<AlmacenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "almacen"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AlmacenPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, AlmacenPayload::pos,
            ItemStack.OPTIONAL_STREAM_CODEC, AlmacenPayload::tipo,
            ByteBufCodecs.VAR_INT, AlmacenPayload::modo,
            AlmacenPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, AlmacenPayload::manejar);
    }

    private static void manejar(AlmacenPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            if (!(player.containerMenu instanceof AlmacenMenu menu) || !menu.pos.equals(msg.pos()))
                return;
            AlmacenBlockEntity a = menu.almacen();
            if (a == null || !a.encendido() || !menu.stillValid(player))
                return;
            ItemStack raton = menu.getCarried();
            switch (msg.modo()) {
                case METER -> {
                    if (!raton.isEmpty())
                        menu.setCarried(a.meter(raton, false));
                }
                case COGER, COGER_UNO -> {
                    if (!raton.isEmpty() || msg.tipo().isEmpty())
                        return;
                    int max = msg.modo() == COGER_UNO ? 1 : msg.tipo().getMaxStackSize();
                    menu.setCarried(a.sacar(msg.tipo(), max, false));
                }
                case AL_INVENTARIO -> {
                    if (msg.tipo().isEmpty())
                        return;
                    ItemStack s = a.sacar(msg.tipo(), msg.tipo().getMaxStackSize(), false);
                    player.getInventory().add(s);
                    if (!s.isEmpty())
                        a.meter(s, false);
                }
                default -> {
                }
            }
            menu.broadcastChanges();
        });
    }
}
