package com.voltaje;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** Para dar logros que no se consiguen cogiendo un objeto (lanzar un satélite, ver fundirse un reactor...). */
public final class Logros {

    private Logros() {
    }

    /** El logro tiene que tener un criterio "hecho" con el disparador minecraft:impossible. */
    public static void dar(ServerPlayer player, String id) {
        if (player.getServer() == null)
            return;
        AdvancementHolder a = player.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, id));
        if (a != null)
            player.getAdvancements().award(a, "hecho");
    }
}
