package com.voltaje.red;

import com.voltaje.Voltaje;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * De la pantalla de la terminal al servidor.
 * 0: coger un montón en el ratón. 1: coger uno. 2: un montón directo al inventario. 3: meter lo del ratón en la red.
 * 4: devolver la mesa de crafteo a la red. 5: meter uno de lo que llevas en el ratón.
 * 6: fabricar {@code cantidad} (al inventario). 7: fabricar {@code cantidad} y guardarlo en la red.
 * 8: marcar en el mundo dónde está ese objeto.
 */
public record RedPayload(ItemStack tipo, int modo, int cantidad) implements CustomPacketPayload {

    public static final int COGER = 0, COGER_UNO = 1, AL_INVENTARIO = 2, METER = 3, VACIAR_MESA = 4, METER_UNO = 5,
            FABRICAR = 6, FABRICAR_RED = 7, LOCALIZAR = 8;

    public RedPayload(ItemStack tipo, int modo) {
        this(tipo, modo, 0);
    }

    public static final Type<RedPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "red"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RedPayload> STREAM_CODEC = StreamCodec.composite(
            ItemStack.OPTIONAL_STREAM_CODEC, RedPayload::tipo,
            ByteBufCodecs.VAR_INT, RedPayload::modo,
            ByteBufCodecs.VAR_INT, RedPayload::cantidad,
            RedPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1");
        r.playToServer(TYPE, STREAM_CODEC, RedPayload::manejar);
        r.playToClient(RedContenidoPayload.TYPE, RedContenidoPayload.STREAM_CODEC, RedContenidoPayload::manejar);
        r.playToClient(RedAvisoPayload.TYPE, RedAvisoPayload.STREAM_CODEC, RedAvisoPayload::manejar);
        r.playToClient(RedLocalizarPayload.TYPE, RedLocalizarPayload.STREAM_CODEC, RedLocalizarPayload::manejar);
    }

    private static void manejar(RedPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player) || !(player.containerMenu instanceof RedMenu menu)
                    || !menu.stillValid(player))
                return;
            if (msg.modo() == VACIAR_MESA) {
                menu.vaciarMesa(player);
                menu.mandarLista(player, true);
                menu.broadcastChanges();
                return;
            }
            TerminalRedBlockEntity t = menu.terminalEncendida();
            if (t == null)
                return;
            ItemStack raton = menu.getCarried();
            switch (msg.modo()) {
                case METER -> {
                    if (!raton.isEmpty())
                        menu.setCarried(t.meter(raton));
                }
                case METER_UNO -> {
                    if (!raton.isEmpty()) {
                        ItemStack resto = t.meter(raton.copyWithCount(1));
                        if (resto.isEmpty())
                            raton.shrink(1);
                        menu.setCarried(raton);
                    }
                }
                case COGER, COGER_UNO -> {
                    if (msg.tipo().isEmpty())
                        return;
                    if (!raton.isEmpty()) {
                        // Con lo mismo en el ratón, coge más hasta llenar el montón
                        if (!ItemStack.isSameItemSameComponents(raton, msg.tipo()) || raton.getCount() >= raton.getMaxStackSize())
                            return;
                        int max = msg.modo() == COGER_UNO ? 1 : raton.getMaxStackSize() - raton.getCount();
                        ItemStack s = t.sacar(msg.tipo(), max);
                        raton.grow(s.getCount());
                        menu.setCarried(raton);
                        return;
                    }
                    int max = msg.modo() == COGER_UNO ? 1 : msg.tipo().getMaxStackSize();
                    menu.setCarried(t.sacar(msg.tipo(), max));
                }
                case FABRICAR, FABRICAR_RED -> {
                    if (msg.tipo().isEmpty())
                        return;
                    net.minecraft.network.chat.Component aviso = AutocrafteoRed.fabricar(t, player, msg.tipo().copyWithCount(1),
                            Math.max(1, Math.min(576, msg.cantidad())), msg.modo() == FABRICAR_RED);
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new RedAvisoPayload(aviso));
                }
                case LOCALIZAR -> {
                    if (msg.tipo().isEmpty())
                        return;
                    java.util.List<net.minecraft.core.BlockPos> donde = t.dondeEsta(msg.tipo());
                    net.minecraft.network.chat.Component aviso;
                    if (donde.isEmpty())
                        aviso = net.minecraft.network.chat.Component.literal("No está en ningún cofre de la red")
                                .withStyle(net.minecraft.ChatFormatting.RED);
                    else if (!t.gastarFe(com.voltaje.VoltajeConfig.get(com.voltaje.VoltajeConfig.LOCALIZAR_FE)))
                        aviso = net.minecraft.network.chat.Component.literal("A la terminal le falta energía para buscar")
                                .withStyle(net.minecraft.ChatFormatting.RED);
                    else {
                        aviso = net.minecraft.network.chat.Component.literal(msg.tipo().getHoverName().getString() + ": "
                                + (donde.size() == 1 ? "marcado el sitio donde está" : "marcados los " + donde.size() + " sitios donde está")
                                + " (15 s)").withStyle(net.minecraft.ChatFormatting.AQUA);
                        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new RedLocalizarPayload(donde));
                    }
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new RedAvisoPayload(aviso));
                    return;
                }
                case AL_INVENTARIO -> {
                    if (msg.tipo().isEmpty())
                        return;
                    ItemStack s = t.sacar(msg.tipo(), msg.tipo().getMaxStackSize());
                    player.getInventory().add(s);
                    if (!s.isEmpty())
                        s = t.meter(s);
                    if (!s.isEmpty())
                        player.drop(s, false);
                }
                default -> {
                }
            }
            menu.mandarLista(player, true);
            menu.broadcastChanges();
        });
    }
}
