package com.voltaje.cromo.ciber;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.VoltajeCromo;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del servidor a un jugador: cómo va la partida, o lo que enseña la pantalla del sillón. */
public record CiberPayload(CompoundTag t) implements CustomPacketPayload {

    public static final Type<CiberPayload> TYPE = new Type<>(VoltajeCromo.rl("ciber"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CiberPayload> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.TRUSTED_COMPOUND_TAG, CiberPayload::t, CiberPayload::new);
    public static final int PARTIDA = 0, FUERA = 1, PANEL = 2;

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    private static boolean deVerdad(ServerPlayer p) {
        return p.connection != null && !(p instanceof net.neoforged.neoforge.common.util.FakePlayer);
    }

    /** Cómo va, o que ya está fuera si no hay partida. */
    public static void enviar(ServerPlayer p, @Nullable Sesion s) {
        if (!deVerdad(p))
            return;
        CompoundTag t = new CompoundTag();
        t.putInt("Tipo", s == null ? FUERA : PARTIDA);
        if (s != null) {
            Conexion c = Conexion.de(p);
            t.putLong("Semilla", s.plano.semilla);
            t.putInt("Celda", s.plano.celda);
            t.putInt("Nivel", s.nivel);
            t.putFloat("Rastro", s.rastro);
            t.putInt("Datos", s.datos);
            t.putFloat("Memoria", c.memoria);
            t.putInt("Sala", c.sala);
            t.putInt("Saliendo", c.saliendo);
            t.putIntArray("Estado", s.estado.clone());
            t.putBoolean("Ganada", s.ganada);
            t.putString("Objetivo", s.objetivo(c.sala));
        }
        PacketDistributor.sendToPlayer(p, new CiberPayload(t));
    }

    /** Abre (o refresca) la pantalla del sillón o de la cubierta. */
    public static void panel(ServerPlayer p, @Nullable BlockPos sillon, int fe, int capacidad, boolean portatil) {
        if (!deVerdad(p))
            return;
        Conexion c = Conexion.de(p);
        CompoundTag t = new CompoundTag();
        t.putInt("Tipo", PANEL);
        if (sillon != null)
            t.putLong("Sillon", sillon.asLong());
        t.putBoolean("Portatil", portatil);
        t.putInt("Energia", fe);
        t.putInt("Capacidad", capacidad);
        t.putInt("Coste", portatil ? CubiertaItem.FE_CONEXION : Sesiones.FE_CONEXION);
        t.putInt("Datos", c.datos);
        t.putIntArray("Niveles", c.niveles.clone());
        t.putInt("Desbloqueado", c.desbloqueado);
        t.putInt("Abiertos", c.abiertos);
        ListTag l = new ListTag();
        for (Sesion s : Sesiones.abiertas()) {
            var d = p.server.getPlayerList().getPlayer(s.dueno);
            if (d == null || s.ganada || s.cerrada)
                continue;
            CompoundTag x = new CompoundTag();
            x.putUUID("Dueno", s.dueno);
            x.putString("Nombre", d.getGameProfile().getName());
            x.putInt("Nivel", s.nivel);
            x.putInt("Gente", s.jugadores.size());
            l.add(x);
        }
        t.put("Partidas", l);
        PacketDistributor.sendToPlayer(p, new CiberPayload(t));
    }

    public static void manejar(CiberPayload msg, IPayloadContext ctx) {
        ctx.enqueueWork(() -> com.voltaje.cromo.client.ciber.CiberCliente.recibir(msg.t()));
    }
}
