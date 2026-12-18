package com.voltaje.tableta;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

/** Una línea de la tableta: una máquina vigilada y cómo está. */
public record Linea(ItemStack icono, Component nombre, BlockPos pos, String dimension, long energia, long capacidad, int estado,
        String extra) {

    public static final int SIN_CARGAR = 0, NO_ESTA = 1, TRABAJANDO = 2, ESPERANDO = 3, APAGADA = 4, SIN_ENERGIA = 5, NORMAL = 6;
    /** El extra que lleva una terminal de la red (la tableta deja abrirla). */
    public static final String TERMINAL = "terminal:";

    public static final StreamCodec<RegistryFriendlyByteBuf, Linea> STREAM_CODEC = StreamCodec.of((buf, l) -> {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, l.icono());
        ComponentSerialization.STREAM_CODEC.encode(buf, l.nombre());
        BlockPos.STREAM_CODEC.encode(buf, l.pos());
        ByteBufCodecs.STRING_UTF8.encode(buf, l.dimension());
        ByteBufCodecs.VAR_LONG.encode(buf, l.energia());
        ByteBufCodecs.VAR_LONG.encode(buf, l.capacidad());
        ByteBufCodecs.VAR_INT.encode(buf, l.estado());
        ByteBufCodecs.STRING_UTF8.encode(buf, l.extra());
    }, buf -> new Linea(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), ComponentSerialization.STREAM_CODEC.decode(buf),
            BlockPos.STREAM_CODEC.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf), ByteBufCodecs.VAR_LONG.decode(buf),
            ByteBufCodecs.VAR_LONG.decode(buf), ByteBufCodecs.VAR_INT.decode(buf), ByteBufCodecs.STRING_UTF8.decode(buf)));

    public boolean esTerminal() {
        return extra.startsWith(TERMINAL);
    }

}
