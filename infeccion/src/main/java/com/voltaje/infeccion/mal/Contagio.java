package com.voltaje.infeccion.mal;

import org.jetbrains.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.voltaje.infeccion.InfeccionRegistro;
import com.voltaje.infeccion.bicho.Mutado;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Lo enfermo que está alguien: de 0 a 100. Al llegar a 100 se convierte en uno de ellos. */
public class Contagio {

    public static final Codec<Contagio> GUARDAR = RecordCodecBuilder.create(i -> i.group(
            Codec.FLOAT.fieldOf("nivel").forGetter(c -> c.nivel),
            Codec.INT.fieldOf("inmune").forGetter(c -> c.inmune),
            Codec.INT.fieldOf("freno").forGetter(c -> c.freno)).apply(i, Contagio::new));

    /** De 0 a 100. */
    public float nivel;
    /** Los ticks que le quedan sin poder contagiarse (la cura y la vacuna), y con la enfermedad parada (el antiviral). */
    public int inmune, freno;
    /** En los que ve el juego de cada jugador, para que suba poco a poco. */
    public float suave;

    public Contagio() {
        this(0, 0, 0);
    }

    private Contagio(float nivel, int inmune, int freno) {
        this.nivel = nivel;
        this.inmune = inmune;
        this.freno = freno;
    }

    public static Contagio de(LivingEntity e) {
        return e.getData(InfeccionRegistro.CONTAGIO);
    }

    /** Lo mismo, pero sin apuntarle nada a quien está sano. */
    @Nullable
    public static Contagio si(LivingEntity e) {
        return e.hasData(InfeccionRegistro.CONTAGIO) ? e.getData(InfeccionRegistro.CONTAGIO) : null;
    }

    public static float nivel(LivingEntity e) {
        Contagio c = si(e);
        return c == null ? 0 : c.nivel;
    }

    /** Le pega la enfermedad. Dice si le ha hecho algo. */
    public static boolean sumar(LivingEntity e, float cuanto) {
        if (!Enfermedad.puede(e))
            return false;
        Contagio c = de(e);
        if (c.inmune > 0)
            return false;
        c.nivel = Math.min(100, c.nivel + cuanto);
        Enfermedad.avisar(e);
        return true;
    }

    public static void bajar(LivingEntity e, float cuanto, float hasta) {
        Contagio c = si(e);
        if (c == null || c.nivel <= hasta)
            return;
        c.nivel = Math.max(hasta, c.nivel - cuanto);
        Enfermedad.avisar(e);
    }

    /** Cura del todo, y no se puede contagiar durante un rato. */
    public static boolean curar(LivingEntity e, int inmune) {
        if (e instanceof Mutado)
            return false;
        Contagio c = de(e);
        boolean estaba = c.nivel > 0;
        c.nivel = 0;
        c.freno = 0;
        c.inmune = Math.max(c.inmune, inmune);
        Enfermedad.avisar(e);
        return estaba;
    }

    /** Enfermo a medias: los infectados ya no lo atacan, porque lo toman por uno de los suyos. */
    public static boolean parece(LivingEntity e) {
        return e instanceof Player && nivel(e) >= 50;
    }
}
