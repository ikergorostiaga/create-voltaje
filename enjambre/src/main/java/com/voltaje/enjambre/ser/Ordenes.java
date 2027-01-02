package com.voltaje.enjambre.ser;

import com.voltaje.enjambre.llegada.Llegada;

import net.minecraft.server.level.ServerPlayer;

/** Lo que pide el jugador con las teclas y las pantallas. */
public final class Ordenes {

    public static final int ABSORBER = 0, ATACAR = 1, EVOLUCIONAR = 2, COLOR = 3, TONO = 4, MODO = 5, ELEGIR_ATAQUE = 6, SER = 7, VISTA = 8, LIQUIDO = 9, PIEL = 10, CRIATURA = 11, FILTRAR = 12, CRIA_HACER = 13, CRIA_TODAS = 14, CRIA_UNA = 15, TITAN = 16, PISAR = 17;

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
        // mientras no sea más que un núcleo, o se esté juntando, no puede hacer nada
        if (c.ser != Cuerpo.ALIEN || p.isSpectator() || c.nucleo > 0 && que != ABSORBER)
            return;
        switch (que) {
            case ABSORBER -> c.absorbe = dato != 0 && c.calambre <= 0;
            case CRIA_HACER -> Crias.hacer(p, c);
            case CRIA_TODAS -> Crias.todas(p, c, dato);
            case CRIA_UNA -> Crias.una(p, c, dato);
            case TITAN -> Titan.cambiar(p, c);
            case PISAR -> {
                if (p.getVehicle() instanceof com.voltaje.enjambre.nido.AndanteEntity b)
                    b.pisar(p);
            }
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
            case LIQUIDO -> Liquido.cambiar(p, c);
            case FILTRAR -> Liquido.filtrar(p, c, net.minecraft.core.Direction.from3DDataValue(dato));
            case PIEL -> Piel.poner(p, c, dato < 0 || dato >= Materia.TODAS.length ? null : Materia.TODAS[dato]);
            case CRIATURA -> Formas.convertir(p, c, dato < 0 || dato >= c.criaturas.size() ? "" : c.criaturas.get(dato));
            default -> {
                return;
            }
        }
        c.avisar();
    }
}
