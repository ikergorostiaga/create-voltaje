package com.voltaje.heroe.client;

import java.util.Map;
import java.util.WeakHashMap;

import com.voltaje.heroe.HeroeRegistro;
import com.voltaje.heroe.traje.Puesto;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

/** El zumbido de los propulsores, que sube de tono al volar deprisa. */
final class PropulsorSonido extends AbstractTickableSoundInstance {

    private static final Map<Player, PropulsorSonido> SUENAN = new WeakHashMap<>();
    private final Player p;

    private PropulsorSonido(Player p) {
        super(HeroeRegistro.SON_PROPULSOR.get(), SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.p = p;
        looping = true;
        delay = 0;
        volume = 0.01f;
        x = p.getX();
        y = p.getY();
        z = p.getZ();
    }

    static void sonar(Player p) {
        PropulsorSonido s = SUENAN.get(p);
        if (s != null && !s.isStopped())
            return;
        s = new PropulsorSonido(p);
        SUENAN.put(p, s);
        Minecraft.getInstance().getSoundManager().play(s);
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        Puesto t = Puesto.si(p);
        if (p.isRemoved() || t == null || t.vuelo <= 0) {
            stop();
            return;
        }
        x = p.getX();
        y = p.getY();
        z = p.getZ();
        volume = t.vuelo * (0.22f + 0.4f * t.tumba);
        pitch = 0.85f + 0.5f * t.tumba;
    }
}
