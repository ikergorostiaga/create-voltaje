package com.voltaje.infeccion.bicho;

import com.mojang.serialization.Codec;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import io.netty.buffer.ByteBuf;

/** Las variantes del virus: hacen falta las cuatro primeras para sacar la fórmula de la cura. */
public enum Cepa implements StringRepresentable {

    INFECTADO("infectado", "Cepa humana", 0x9CD22E), BESTIA("bestia", "Cepa animal", 0xE0A83A), TREPADOR("trepador", "Cepa trepadora", 0xD8486A), HINCHADO("hinchado", "Cepa de esporas", 0x5ED0A0), MUTANTE("mutante", "Cepa mutante", 0xB04AE0);

    /** Las que piden el microscopio para la fórmula. */
    public static final int NECESARIAS = 4;
    public static final Codec<Cepa> CODEC = StringRepresentable.fromEnum(Cepa::values);
    public static final StreamCodec<ByteBuf, Cepa> RED = ByteBufCodecs.VAR_INT.map(i -> values()[Math.floorMod(i, values().length)], Cepa::ordinal);

    public final String id, nombre;
    public final int color;

    Cepa(String id, String nombre, int color) {
        this.id = id;
        this.nombre = nombre;
        this.color = color;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
