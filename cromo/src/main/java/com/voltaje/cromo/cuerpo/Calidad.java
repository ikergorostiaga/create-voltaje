package com.voltaje.cromo.cuerpo;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

/** Lo bueno que es un implante: cambia sus números y el color de su luz. */
public enum Calidad implements StringRepresentable {

    COMUN("comun", "Común", 0xAEBCC8), RARO("raro", "Raro", 0x35C4FF), LEGENDARIO("legendario", "Legendario", 0xFFB52E);

    public static final Codec<Calidad> CODEC = StringRepresentable.fromEnum(Calidad::values);
    public static final StreamCodec<ByteBuf, Calidad> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Calidad::de, Calidad::ordinal);

    public final String id, nombre;
    public final int color;

    Calidad(String id, String nombre, int color) {
        this.id = id;
        this.nombre = nombre;
        this.color = color;
    }

    /** La de ese número; si no existe, la común. */
    public static Calidad de(int n) {
        return n >= 0 && n < values().length ? values()[n] : COMUN;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
