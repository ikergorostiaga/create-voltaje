package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.llegada.Llegada;

import net.minecraft.server.level.ServerPlayer;

/** Lo que pide el jugador con las teclas y las pantallas. */
public final class Ordenes {

    public static final int ABSORBER = 0, ATACAR = 1, EVOLUCIONAR = 2, COLOR = 3, TONO = 4, MODO = 5, ELEGIR_ATAQUE = 6, SER = 7, VISTA = 8;

    private Ordenes() {
    }

    public static void cumplir(ServerPlayer p, int que, int dato) {
        Cuerpo c = Cuerpo.de(p);
        if (que == SER) {
            if (c.ser != Cuerpo.SIN_ELEGIR || c.llega != null)
                return;
            if (dato == Cuerpo.ALIEN)
                Llegada.empezar(p, c);
            else {
                c.ser = Cuerpo.HUMANO;
                c.avisar();
            }
            return;
        }
        if (c.ser != Cuerpo.ALIEN || p.isSpectator())
            return;
        switch (que) {
            case ABSORBER -> c.absorbe = dato != 0;
            case ATACAR -> Ataques.usar(p, c);
            case EVOLUCIONAR -> {
                if (dato >= 0 && dato < Habilidad.TODAS.length)
                    Evolucion.aprender(p, c, Habilidad.TODAS[dato]);
            }
            case COLOR -> c.color = Cuerpo.COLORES[Math.floorMod(dato, Cuerpo.COLORES.length)];
            case TONO -> c.tono = Math.floorMod(dato, Cuerpo.TONOS.length);
            case MODO -> {
                if (dato >= 0 && dato < Devorar.TODOS.length && Devorar.TODOS[dato].sabido(c))
                    c.modo = dato;
            }
            case ELEGIR_ATAQUE -> {
                if (dato >= 0 && dato < Ataque.TODOS.length && c.sabe(Ataque.TODOS[dato].habilidad))
                    c.ataque = dato;
            }
            case VISTA -> {
                c.vista = !c.vista && c.sabe(Habilidad.VISION);
                if (!c.vista)
                    p.removeEffect(net.minecraft.world.effect.MobEffects.NIGHT_VISION);
            }
            default -> {
                return;
            }
        }
        c.avisar();
    }
}
