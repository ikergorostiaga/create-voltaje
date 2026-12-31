package com.voltaje.planeta.desastre;

import java.util.HashSet;
import java.util.Set;

import com.voltaje.planeta.red.Aviso;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/** Un desastre, desde que se ve venir hasta que se acaba. Lo lleva el servidor. */
public abstract class Desastre {

    public final Tipo tipo;
    /** De 1 a 5. */
    public final int fuerza;
    public int id;
    /** Los ticks que faltan para que empiece, y los que lleva desde que empezó. */
    public int espera, edad = 0;
    /** Dónde está ahora (o dónde va a empezar) y hacia dónde va, en radianes. */
    public Vec3 sitio;
    public double rumbo;
    /** A qué iba: lo que está en peligro. */
    public Vec3 meta;
    /** Las estaciones que ya han dado la voz de alarma. */
    public final Set<BlockPos> avisadas = new HashSet<>();

    protected Desastre(Tipo tipo, int fuerza, int espera, Vec3 sitio, Vec3 meta, double rumbo) {
        this.tipo = tipo;
        this.fuerza = Math.clamp(fuerza, 1, 5);
        this.espera = espera;
        this.sitio = sitio;
        this.meta = meta;
        this.rumbo = rumbo;
    }

    public boolean empezado() {
        return espera <= 0;
    }

    /** Un tick. Dice si ya se ha acabado. */
    public final boolean tick(ServerLevel l) {
        if (espera > 0) {
            espera--;
            antes(l);
            if (espera == 0)
                empezar(l);
            return false;
        }
        edad++;
        return seguir(l);
    }

    /** Mientras se acerca: lo que se nota antes de que empiece. */
    protected void antes(ServerLevel l) {
    }

    protected void empezar(ServerLevel l) {
    }

    /** Dice si se ha acabado. */
    protected abstract boolean seguir(ServerLevel l);

    /** Si lo paran a mano, o se apaga el mundo. */
    public void quitar(ServerLevel l) {
    }

    /** Hasta dónde se nota, desde donde está. */
    public abstract double alcance();

    public Aviso aviso() {
        return new Aviso(id, tipo, fuerza, espera, (float) sitio.x, (float) sitio.y, (float) sitio.z, (float) rumbo, (float) alcance());
    }

    public CompoundTag guardar() {
        CompoundTag t = new CompoundTag();
        t.putInt("Tipo", tipo.ordinal());
        t.putInt("Fuerza", fuerza);
        t.putInt("Espera", espera);
        t.putDouble("X", sitio.x);
        t.putDouble("Y", sitio.y);
        t.putDouble("Z", sitio.z);
        t.putDouble("MX", meta.x);
        t.putDouble("MY", meta.y);
        t.putDouble("MZ", meta.z);
        t.putDouble("Rumbo", rumbo);
        return t;
    }

    public static Desastre leer(CompoundTag t) {
        Vec3 s = new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z")), m = new Vec3(t.getDouble("MX"), t.getDouble("MY"), t.getDouble("MZ"));
        int f = t.getInt("Fuerza"), e = Math.max(1, t.getInt("Espera"));
        double r = t.getDouble("Rumbo");
        return switch (Tipo.de(t.getInt("Tipo"))) {
            case TORNADO -> new Tornado(f, e, s, m, r);
            case TERREMOTO -> new Terremoto(f, e, s, m, r);
            case TSUNAMI -> new Tsunami(f, e, s, m, r);
        };
    }
}
