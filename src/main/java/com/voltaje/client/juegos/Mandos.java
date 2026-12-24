package com.voltaje.client.juegos;

/** La palanca y los dos botones. Lo de "recién" dura un solo paso del juego. */
public final class Mandos {

    public boolean izq, der, arriba, abajo, a, b;
    public boolean izqYa, derYa, arribaYa, abajoYa, aYa, bYa;

    public void soltarTodo() {
        izq = der = arriba = abajo = a = b = false;
        gastar();
    }

    /** Después de cada paso: lo recién pulsado deja de serlo. */
    public void gastar() {
        izqYa = derYa = arribaYa = abajoYa = aYa = bYa = false;
    }

    public void izq(boolean si) {
        izqYa |= si && !izq;
        izq = si;
    }

    public void der(boolean si) {
        derYa |= si && !der;
        der = si;
    }

    public void arriba(boolean si) {
        arribaYa |= si && !arriba;
        arriba = si;
    }

    public void abajo(boolean si) {
        abajoYa |= si && !abajo;
        abajo = si;
    }

    public void a(boolean si) {
        aYa |= si && !a;
        a = si;
    }

    public void b(boolean si) {
        bYa |= si && !b;
        b = si;
    }
}
