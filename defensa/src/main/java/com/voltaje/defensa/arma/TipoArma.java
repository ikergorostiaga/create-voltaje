package com.voltaje.defensa.arma;

import java.util.function.Supplier;

import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

/** Lo que cambia de un arma de mano a otra. */
public enum TipoArma {

    /** Un disparo por clic, precisa. */
    PISTOLA(6, 5, 20, 10, 48, 1, 0.9f, false, 24, 1.2f, 0.18f),
    /** Dispara seguido mientras se aprieta. */
    FUSIL(5, 2, 30, 10, 72, 1, 1.8f, true, 34, 0.7f, 0.42f),
    /** Ocho perdigones: de cerca, demoledora. */
    ESCOPETA(4, 16, 6, 3, 20, 8, 5.5f, false, 36, 4.5f, 0.12f),
    /** Un cohete que estalla sin romper bloques. */
    LANZACOHETES(36, 14, 1, 1, 96, 0, 0, false, 40, 5, 0.3f),
    /** Bolas de plasma: el cargador es su batería. */
    PLASMA(11, 4, 300, 0, 96, 1, 0.8f, true, 20, 0.6f, 0.3f),
    /** El de los piratas: un solo tiro, pero de cerca lo barre todo. */
    TRABUCO(5.5f, 10, 1, 1, 15, 10, 9, false, 30, 8, 0.1f);

    public final float dano;
    /** Ticks entre disparos. */
    public final int cadencia;
    public final int cargador;
    /** Disparos que salen de cada caja de balas (o de cada misil). */
    public final int porCaja;
    public final double alcance;
    public final int perdigones;
    /** Lo que se abren los disparos, en grados. */
    public final float dispersion;
    public final boolean seguido;
    /** Ticks que tarda en recargar. */
    public final int recarga;
    public final float retroceso;
    /** Cuánto acerca la vista al apuntar. */
    public final float zoom;

    TipoArma(float dano, int cadencia, int cargador, int porCaja, double alcance, int perdigones, float dispersion, boolean seguido, int recarga, float retroceso, float zoom) {
        this.dano = dano;
        this.cadencia = cadencia;
        this.cargador = cargador;
        this.porCaja = porCaja;
        this.alcance = alcance;
        this.perdigones = perdigones;
        this.dispersion = dispersion;
        this.seguido = seguido;
        this.recarga = recarga;
        this.retroceso = retroceso;
        this.zoom = zoom;
    }

    public Item municion() {
        return this == LANZACOHETES ? DefensaItems.MISIL.get() : this == PLASMA ? DefensaItems.NUCLEO_PLASMA.get() : DefensaItems.BALAS.get();
    }

    public SoundEvent sonido() {
        Supplier<SoundEvent> s = switch (this) {
            case PISTOLA -> DefensaRegistro.SON_PISTOLA;
            case FUSIL -> DefensaRegistro.SON_FUSIL;
            case ESCOPETA -> DefensaRegistro.SON_ESCOPETA;
            case LANZACOHETES -> DefensaRegistro.SON_MISIL;
            case PLASMA -> DefensaRegistro.SON_PLASMA;
            case TRABUCO -> DefensaRegistro.SON_TRABUCO;
        };
        return s.get();
    }
}
