package com.voltaje.cromo.ciudad;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;

/** Un encargo: lo que hay que hacer, para quién y por dónde va. */
public class Encargo {

    public enum Tipo {
        ENTREGA("Entrega", "Lleva el paquete a su dueño antes de que se acabe el tiempo", 0x7FD8FF),
        ROBO("Robo", "Fuerza la caja fuerte de una empresa, despista a la policía y entrega los datos", 0xFFD23E),
        ESCOLTA("Escolta", "Recoge a un cliente y llévalo de una pieza a donde te diga", 0x8CFF6B),
        AJUSTE("Ajuste de cuentas", "Echa a los de la otra banda de donde se han metido", 0xFF5A5A),
        COCHE("Coche por encargo", "Llévate el aerocoche marcado y déjalo en el garaje, sin romperlo", 0xD68CFF);

        public final String nombre, texto;
        public final int color;

        Tipo(String nombre, String texto, int color) {
            this.nombre = nombre;
            this.texto = texto;
            this.color = color;
        }
    }

    public Tipo tipo = Tipo.ENTREGA;
    /** Quién paga: los Neones (0) o los Oxidados (1). */
    public int banda = 0;
    public int paga = 0, fama = 0;
    /** Dónde hay que ir ahora, y dónde después. */
    public BlockPos destino = BlockPos.ZERO, luego = BlockPos.ZERO;
    public int fase = 0;
    /** El tick en el que se acaba el tiempo (0, sin prisa), y cuántos hacen falta o quedan. */
    public long limite = 0;
    public int cuenta = 0;
    /** El cliente, el coche... según cuál sea. */
    @Nullable
    public UUID quien;
    /** Lo que se lee en la pantalla mientras se hace. */
    public String ahora = "";

    public CompoundTag escribir() {
        CompoundTag t = new CompoundTag();
        t.putInt("Tipo", tipo.ordinal());
        t.putInt("Banda", banda);
        t.putInt("Paga", paga);
        t.putInt("Fama", fama);
        t.putLong("Destino", destino.asLong());
        t.putLong("Luego", luego.asLong());
        t.putInt("Fase", fase);
        t.putLong("Limite", limite);
        t.putInt("Cuenta", cuenta);
        t.putString("Ahora", ahora);
        if (quien != null)
            t.putUUID("Quien", quien);
        return t;
    }

    public static Encargo leer(CompoundTag t) {
        Encargo e = new Encargo();
        e.tipo = Tipo.values()[Math.clamp(t.getInt("Tipo"), 0, Tipo.values().length - 1)];
        e.banda = t.getInt("Banda") & 1;
        e.paga = t.getInt("Paga");
        e.fama = t.getInt("Fama");
        e.destino = BlockPos.of(t.getLong("Destino"));
        e.luego = BlockPos.of(t.getLong("Luego"));
        e.fase = t.getInt("Fase");
        e.limite = t.getLong("Limite");
        e.cuenta = t.getInt("Cuenta");
        e.ahora = t.getString("Ahora");
        if (t.hasUUID("Quien"))
            e.quien = t.getUUID("Quien");
        return e;
    }
}
