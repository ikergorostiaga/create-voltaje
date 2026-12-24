package com.voltaje.client;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;

/** Los ticks para las animaciones. En las escenas de Ponder el reloj del mundo está parado, así que allí se usa el suyo. */
public final class Reloj {

    private Reloj() {
    }

    public static long de(Level level) {
        return level == Minecraft.getInstance().level ? level.getGameTime() : AnimationTickHolder.getTicks(level);
    }
}
