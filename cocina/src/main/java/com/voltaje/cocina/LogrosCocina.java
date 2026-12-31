package com.voltaje.cocina;

import com.voltaje.cocina.carta.Plato;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Para dar los logros que no se consiguen cogiendo un objeto. */
public final class LogrosCocina {

    private LogrosCocina() {
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(ServerPlayer p, String id) {
        AdvancementHolder a = p.server.getAdvancements().get(VoltajeCocina.rl(id));
        if (a != null)
            p.getAdvancements().award(a, "hecho");
    }

    /** Ha hecho un plato con sus manos: 3 estrellas es que está en su punto. */
    public static void hecho(ServerPlayer p, Plato plato, int estrellas) {
        dar(p, "cocinero");
        if (estrellas >= 3)
            dar(p, "perfecto");
        if (apuntar(p, "Hechos", plato))
            dar(p, "carta");
    }

    public static void comido(ServerPlayer p, Plato plato) {
        if (plato == Plato.HAMBURGUESA)
            dar(p, "gigante");
        if (plato == Plato.CURRY)
            dar(p, "dragon");
        if (apuntar(p, "Comidos", plato))
            dar(p, "gourmet");
    }

    /** Apunta el plato en la lista del jugador, que no se pierde al morir. Dice si ya los tiene todos. */
    private static boolean apuntar(ServerPlayer p, String lista, Plato plato) {
        CompoundTag d = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG), c = d.getCompound(VoltajeCocina.MOD_ID);
        int hay = c.getInt(lista) | 1 << plato.ordinal();
        c.putInt(lista, hay);
        d.put(VoltajeCocina.MOD_ID, c);
        p.getPersistentData().put(Player.PERSISTED_NBT_TAG, d);
        return hay == (1 << Plato.TODOS.length) - 1;
    }
}
