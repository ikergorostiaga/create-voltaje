package com.voltaje.heroe.traje;

import net.minecraft.world.item.ItemStack;

/** Un sitio donde se guardan trajes: la Plataforma de montaje y la Vitrina. De ahí salen volando cuando se les llama. */
public interface GuardaTraje {

    /** El traje que saldría si se le llama ahora; vacío si no hay ninguno que funcione. */
    ItemStack elTraje();

    ItemStack sacarTraje();

    /** Dice si ha cabido. */
    boolean meterTraje(ItemStack s);
}
