package com.voltaje.planeta.red;

import com.voltaje.planeta.desastre.Tipo;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/** Lo que cuenta una estación de un desastre: cuál es, lo que falta (en ticks), dónde está, hacia dónde va y hasta dónde llega. */
public record Aviso(int id, Tipo tipo, int fuerza, int espera, float x, float y, float z, float rumbo, float alcance) {

    public static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODEC = StreamCodec.of((b, a) -> {
        b.writeVarInt(a.id).writeVarInt(a.tipo.ordinal()).writeVarInt(a.fuerza).writeVarInt(a.espera);
        b.writeFloat(a.x).writeFloat(a.y).writeFloat(a.z).writeFloat(a.rumbo).writeFloat(a.alcance);
    }, b -> new Aviso(b.readVarInt(), Tipo.de(b.readVarInt()), b.readVarInt(), b.readVarInt(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat(), b.readFloat()));
}
