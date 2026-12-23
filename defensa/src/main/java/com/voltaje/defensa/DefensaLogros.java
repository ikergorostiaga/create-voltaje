package com.voltaje.defensa;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Para dar los logros que no se consiguen cogiendo un objeto (superar una oleada). */
public final class DefensaLogros {

    private DefensaLogros() {
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(ServerPlayer player, String id) {
        if (player.getServer() == null)
            return;
        AdvancementHolder a = player.getServer().getAdvancements()
                .get(ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, id));
        if (a != null)
            player.getAdvancements().award(a, "hecho");
    }
}
