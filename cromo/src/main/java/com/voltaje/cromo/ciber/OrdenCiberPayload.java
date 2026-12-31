package com.voltaje.cromo.ciber;

import java.util.List;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** De un jugador al servidor: los botones de la pantalla del sillón (o de la cubierta) y las casillas que ha tocado en un nodo. */
public record OrdenCiberPayload(int accion, int a, long sillon, String quien, List<Integer> casillas) implements CustomPacketPayload {

    public static final int CONECTAR = 0, UNIRSE = 1, MEJORAR = 2, DISCO = 3, RESOLVER = 4;
    /** Sin sillón: la orden viene de la cubierta que lleva en la mano. */
    public static final long PORTATIL = Long.MIN_VALUE;
    public static final int PRECIO_DISCO = 120;

    public static final Type<OrdenCiberPayload> TYPE = new Type<>(VoltajeCromo.rl("orden_ciber"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OrdenCiberPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, OrdenCiberPayload::accion, ByteBufCodecs.VAR_INT, OrdenCiberPayload::a,
            ByteBufCodecs.VAR_LONG, OrdenCiberPayload::sillon, ByteBufCodecs.stringUtf8(64), OrdenCiberPayload::quien, ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(16)), OrdenCiberPayload::casillas, OrdenCiberPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void manejar(OrdenCiberPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer p) || !p.isAlive() || p.isSpectator())
                return;
            if (msg.accion == RESOLVER) {
                Sesiones.resolver(p, msg.casillas);
                return;
            }
            Conexion c = Conexion.de(p);
            if (c.dentro)
                return;
            SillonRedBlockEntity x = null;
            ItemStack mano = p.getMainHandItem().getItem() instanceof CubiertaItem ? p.getMainHandItem() : p.getOffhandItem();
            if (msg.sillon != PORTATIL) {
                BlockPos b = BlockPos.of(msg.sillon);
                if (!p.level().isLoaded(b) || p.distanceToSqr(b.getCenter()) > 100 || !(p.level().getBlockEntity(b) instanceof SillonRedBlockEntity s))
                    return;
                x = s;
            } else if (!(mano.getItem() instanceof CubiertaItem))
                return;
            switch (msg.accion) {
                case CONECTAR, UNIRSE -> {
                    Sesion amigo = null;
                    if (msg.accion == UNIRSE) {
                        for (Sesion s : Sesiones.abiertas())
                            if (s.dueno.toString().equals(msg.quien))
                                amigo = s;
                        if (amigo == null)
                            return;
                    }
                    int nivel = amigo != null ? amigo.nivel : Math.clamp(msg.a, 0, Fortaleza.NIVELES - 1);
                    if (x != null)
                        x.conectar(p, nivel, amigo);
                    else
                        CubiertaItem.conectar(p, nivel, amigo);
                }
                case MEJORAR -> {
                    if (msg.a < 0 || msg.a >= c.niveles.length)
                        return;
                    int cuesta = Programa.precio(c.niveles[msg.a]);
                    if (cuesta < 0 || c.datos < cuesta)
                        return;
                    c.datos -= cuesta;
                    c.niveles[msg.a]++;
                    p.playNotifySound(CromoRegistro.SON_CODIGO_BIEN.get(), SoundSource.PLAYERS, 0.8f, 1);
                    LogrosCromo.dar(p, "programa_mejor");
                    refrescar(p, x, mano);
                }
                case DISCO -> {
                    if (c.datos < PRECIO_DISCO)
                        return;
                    c.datos -= PRECIO_DISCO;
                    p.getInventory().placeItemBackInInventory(CiberItems.DISCO.asStack());
                    p.playNotifySound(CromoRegistro.SON_CAJERO.get(), SoundSource.PLAYERS, 0.8f, 1);
                    refrescar(p, x, mano);
                }
                default -> {
                }
            }
        });
    }

    private static void refrescar(ServerPlayer p, SillonRedBlockEntity x, ItemStack mano) {
        if (x != null)
            CiberPayload.panel(p, x.getBlockPos(), x.fe(), SillonRedBlockEntity.CAPACIDAD, false);
        else
            CiberPayload.panel(p, null, ObjetoConEnergia.energia(mano), CiberItems.CUBIERTA.get().getCapacidad(), true);
    }
}
