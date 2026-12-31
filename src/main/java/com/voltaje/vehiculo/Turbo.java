package com.voltaje.vehiculo;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

/** El depósito del turbo de un vehículo. Lo lleva el juego del que conduce: se gasta apretando la tecla de correr y se llena solo. */
public final class Turbo {

    private static final int[] DURA = { 0, 40, 70, 110 };
    /** Lo que tarda en llenarse entero, en ticks. */
    private static final int LLENA = 240;

    public float lleno = 1, llenoAntes = 1;
    /** Mientras se usa, y hasta que se suelta la tecla si se ha vaciado. */
    public boolean dando = false;
    private boolean seco = false;

    /** Un tick. Dice si ahora mismo está empujando. */
    public boolean tick(LivingEntity piloto, int nivel, boolean puede) {
        llenoAntes = lleno;
        boolean pide = piloto.level().isClientSide && com.voltaje.client.TurboCliente.pide(piloto);
        if (!pide)
            seco = false;
        dando = nivel > 0 && pide && puede && !seco && lleno > 0;
        if (dando) {
            lleno = Math.max(0, lleno - 1f / DURA[Mth.clamp(nivel, 1, 3)]);
            seco = lleno <= 0;
        } else
            lleno = Math.min(1, lleno + 1f / LLENA);
        return dando;
    }
}
