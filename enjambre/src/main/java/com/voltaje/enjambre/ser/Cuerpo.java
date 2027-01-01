package com.voltaje.enjambre.ser;

import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

import com.voltaje.enjambre.EnjambreRegistro;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.attachment.IAttachmentSerializer;

/** Lo que es un jugador: humano, o un enjambre de nanites con su masa, sus materias y lo que ha aprendido. */
public class Cuerpo {

    public static final int SIN_ELEGIR = 0, HUMANO = 1, ALIEN = 2;
    /** Los ticks que tarda en formarse. */
    public static final int FORMAR = 70;
    /** La masa con la que se empieza, y con la que se vuelve después de morir. */
    public static final float AL_NACER = 60, AL_VOLVER = 40;
    /** La masa que se va por cada punto de daño. */
    public static final float POR_GOLPE = 3;
    public static final int[] COLORES = { 0x3CE8FF, 0x4CFF8E, 0xB45CFF, 0xFF4C5E, 0xFFA02C, 0xFFE84C, 0xFF6CD8, 0xF2F6FF };
    /** Los tonos del metal de las piezas. */
    public static final int[] TONOS = { 0xFFFFFF, 0xC8B08A, 0x8EA6D8, 0xE8E8F0 };
    /** Lo que dura el golpe de martillo, y el tick en el que pega. */
    public static final int GOLPE = 26, PEGA = 13;

    public int ser = SIN_ELEGIR;
    public float masa = AL_NACER;
    public final int[] materias = new int[Materia.TODAS.length], niveles = new int[Habilidad.TODAS.length];
    /** Las materias que ya conoce, un bit cada una. */
    public int vistas = 0;
    public int color = COLORES[0], tono = 0;
    /** El modo de devorar, el ataque del botón derecho y si tiene puesta la vista. */
    public int modo = 0, ataque = 0;
    public boolean vista = false;
    /** Por dónde va al formarse: los ticks que lleva. */
    public int forma = FORMAR;
    /** Dónde va a caer su cápsula, mientras cae. */
    @Nullable
    public BlockPos llega;
    public int perdido = 0;
    // lo que está haciendo
    public boolean absorbe = false;
    @Nullable
    public BlockPos blanco;
    public int cara = 0, avance = 0, total = 1;
    /** Lleva algo en la mano y se lo está comiendo; o saca energía de una máquina. */
    public boolean comiendo = false, enchufado = false;
    /** El golpe de martillo: los ticks que lleva. */
    public int golpe = 0;
    public final int[] enfria = new int[Ataque.TODOS.length];
    /** Lo que tiene cogido con el tentáculo, o el sitio al que se ha agarrado. */
    public int presa = -1, presaTicks = 0;
    @Nullable
    public Vec3 agarre;
    /** Los pinchos que están por salir, y a cuántos han dado. */
    int pinchados = 0;
    final List<Ataques.Brote> brotes = new ArrayList<>();
    /** Lo que va a decir el enjambre: a los cuántos ticks y qué. */
    public final List<Frase> frases = new ArrayList<>();
    boolean cambiado = false, puesto = false;
    /** Ya se le ha preguntado qué quiere ser. */
    public boolean preguntado = false;
    float contada = -1;
    int avisada = 0;
    // lo del dibujo, que solo cambia en el juego de cada uno
    public float brazo = 0, brazoAntes = 0, tira = 0, tiraAntes = 0, pulso = 0, pulsoAntes = 0, ve = AL_NACER, veAntes = AL_NACER;
    public int ataca = 0;

    public record Frase(int cuando, Component que) {
    }

    @Nullable
    public static Cuerpo si(@Nullable Entity e) {
        return e != null && e.hasData(EnjambreRegistro.CUERPO.get()) ? e.getData(EnjambreRegistro.CUERPO.get()) : null;
    }

    public static Cuerpo de(Player p) {
        return p.getData(EnjambreRegistro.CUERPO.get());
    }

    /** El cuerpo de ese jugador si es un enjambre. */
    @Nullable
    public static Cuerpo alien(@Nullable Entity e) {
        Cuerpo c = si(e);
        return c != null && c.ser == ALIEN ? c : null;
    }

    public boolean formado() {
        return forma >= FORMAR;
    }

    public float formado(float pt) {
        return Mth.clamp((forma + (forma < FORMAR ? pt : 0)) / FORMAR, 0, 1);
    }

    // ------------------------------------------------------------------ la masa

    private static final float[] TOPES = { 100, 150, 210, 290, 390, 500 };

    public float max() {
        return TOPES[nivel(Habilidad.DENSIDAD)] + 5 * Integer.bitCount(vistas);
    }

    public void ganar(float n) {
        masa = Mth.clamp(masa + n, 0, max());
    }

    /** Gasta masa si la hay. */
    public boolean gastar(float n) {
        if (masa < n)
            return false;
        masa -= n;
        return true;
    }

    /** Se encoge al perderla y crece al ganarla. Nunca tanto como para no caber por una puerta. */
    public float talla() {
        return Mth.clamp(0.5f + 0.5f * Math.min(1, masa / 100) + 0.08f * Mth.clamp((masa - 100) / 400, 0, 1), 0.5f, 1.08f);
    }

    // ------------------------------------------------------------------ lo que sabe

    public int nivel(Habilidad h) {
        return niveles[h.ordinal()];
    }

    public boolean sabe(Habilidad h) {
        return nivel(h) > 0;
    }

    public int tiene(Materia m) {
        return materias[m.ordinal()];
    }

    public boolean conoce(Materia m) {
        return (vistas & m.bit()) != 0;
    }

    /** ¿Ya se puede aprender? (aunque no llegue para pagarlo) */
    public boolean abierta(Habilidad h) {
        Habilidad p = h.padre();
        return p == null || nivel(p) >= h.nivelPadre;
    }

    public boolean alcanza(Habilidad h) {
        if (nivel(h) >= h.niveles())
            return false;
        for (Habilidad.Coste c : h.coste(nivel(h)))
            if (tiene(c.materia()) < c.cuanto())
                return false;
        return true;
    }

    /** ¿Hay algo que se pueda aprender ya mismo? */
    public boolean puedeEvolucionar() {
        for (Habilidad h : Habilidad.TODAS)
            if (abierta(h) && alcanza(h))
                return true;
        return false;
    }

    // ------------------------------------------------------------------ mandarlo y guardarlo

    public void avisar() {
        cambiado = true;
    }

    /** El enjambre dice algo dentro de un rato. */
    public void decir(int dentroDe, String que) {
        frases.add(new Frase(dentroDe, Component.literal(que)));
    }

    public static void decir(Player p, String que) {
        Red.decir(p, Component.literal(que));
    }

    public static void decir(Player p, Component que) {
        Red.decir(p, que);
    }

    public CompoundTag guardar(boolean todo) {
        CompoundTag t = new CompoundTag();
        t.putInt("Ser", ser);
        t.putFloat("Masa", masa);
        t.putInt("Vistas", vistas);
        t.putInt("Color", color);
        t.putInt("Tono", tono);
        t.putInt("Modo", modo);
        t.putInt("Ataque", ataque);
        t.putBoolean("Vista", vista);
        t.putInt("Forma", forma);
        CompoundTag m = new CompoundTag(), n = new CompoundTag();
        for (Materia x : Materia.TODAS)
            if (tiene(x) > 0)
                m.putInt(x.id, tiene(x));
        for (Habilidad x : Habilidad.TODAS)
            if (sabe(x))
                n.putInt(x.id, nivel(x));
        t.put("Materias", m);
        t.put("Niveles", n);
        if (llega != null)
            t.putLong("Llega", llega.asLong());
        if (!todo)
            return t;
        // lo que está haciendo ahora mismo, que no se guarda en el disco
        t.putByte("Si", (byte) ((absorbe ? 1 : 0) | (comiendo ? 2 : 0) | (enchufado ? 4 : 0)));
        if (blanco != null) {
            t.putLong("Blanco", blanco.asLong());
            t.putInt("Cara", cara);
            t.putInt("Avance", avance);
            t.putInt("Total", total);
        }
        t.putIntArray("Enfria", enfria);
        t.putInt("Golpe", golpe);
        t.putInt("Presa", presa);
        if (agarre != null) {
            t.putDouble("X", agarre.x);
            t.putDouble("Y", agarre.y);
            t.putDouble("Z", agarre.z);
        }
        return t;
    }

    public void leer(CompoundTag t) {
        ser = t.getInt("Ser");
        masa = t.getFloat("Masa");
        vistas = t.getInt("Vistas");
        color = t.getInt("Color");
        tono = Math.floorMod(t.getInt("Tono"), TONOS.length);
        modo = t.getInt("Modo");
        ataque = Math.floorMod(t.getInt("Ataque"), Ataque.TODOS.length);
        vista = t.getBoolean("Vista");
        forma = t.getInt("Forma");
        CompoundTag m = t.getCompound("Materias"), n = t.getCompound("Niveles");
        for (Materia x : Materia.TODAS)
            materias[x.ordinal()] = m.getInt(x.id);
        for (Habilidad x : Habilidad.TODAS)
            niveles[x.ordinal()] = Math.clamp(n.getInt(x.id), 0, x.niveles());
        llega = t.contains("Llega") ? BlockPos.of(t.getLong("Llega")) : null;
        int si = t.getByte("Si");
        absorbe = (si & 1) != 0;
        comiendo = (si & 2) != 0;
        enchufado = (si & 4) != 0;
        blanco = t.contains("Blanco") ? BlockPos.of(t.getLong("Blanco")) : null;
        cara = t.getInt("Cara");
        avance = t.getInt("Avance");
        total = Math.max(1, t.getInt("Total"));
        int[] f = t.getIntArray("Enfria");
        for (int i = 0; i < enfria.length; i++)
            enfria[i] = i < f.length ? f[i] : 0;
        golpe = t.getInt("Golpe");
        presa = t.contains("Presa") ? t.getInt("Presa") : -1;
        agarre = t.contains("X") ? new Vec3(t.getDouble("X"), t.getDouble("Y"), t.getDouble("Z")) : null;
    }

    /** Lo que se ve de él, a todos los que le ven. */
    void contar(ServerPlayer p) {
        cambiado = false;
        contada = masa;
        if (p.connection != null)
            Red.contar(p, this);
    }

    public static final IAttachmentSerializer<CompoundTag, Cuerpo> GUARDAR = new IAttachmentSerializer<>() {
        @Override
        public Cuerpo read(IAttachmentHolder dueno, CompoundTag t, HolderLookup.Provider r) {
            Cuerpo c = new Cuerpo();
            c.leer(t);
            return c;
        }

        @Override
        @Nullable
        public CompoundTag write(Cuerpo c, HolderLookup.Provider r) {
            return c.ser == SIN_ELEGIR && c.llega == null ? null : c.guardar(false);
        }
    };
}
