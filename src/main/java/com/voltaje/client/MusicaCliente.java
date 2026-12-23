package com.voltaje.client;

import java.util.HashMap;
import java.util.Map;

import com.voltaje.mueble.EquipoSonidoBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.phys.Vec3;

/** Pone en este juego la música de cada equipo de sonido, y la va cambiando al altavoz que se tenga más cerca. */
public class MusicaCliente {

    private static final Map<BlockPos, Musica> PUESTAS = new HashMap<>();

    /** Lo llama cada tick el equipo, en el cliente. */
    public static void mirar(EquipoSonidoBlockEntity e) {
        // en el Ponder no suena
        if (e.getLevel() != Minecraft.getInstance().level)
            return;
        Musica m = PUESTAS.get(e.getBlockPos());
        if (m != null && (m.isStopped() || !m.vale(e))) {
            m.fuera();
            PUESTAS.remove(e.getBlockPos());
            m = null;
        }
        if (m != null || !e.sonando())
            return;
        Holder<JukeboxSong> c = e.cancion();
        Minecraft mc = Minecraft.getInstance();
        if (c == null || mc.player == null)
            return;
        Vec3 donde = cerca(e, mc.player.getEyePosition());
        m = new Musica(e, c.value().soundEvent().value(), donde);
        PUESTAS.put(e.getBlockPos().immutable(), m);
        mc.getSoundManager().play(m);
        // si se oye, dice qué canción es y calla la música de fondo del juego
        if (donde.distanceTo(mc.player.getEyePosition()) < 16 * Math.max(1, volumen(e))) {
            mc.gui.setNowPlaying(c.value().description());
            mc.getMusicManager().stopPlaying();
        }
    }

    private static float volumen(EquipoSonidoBlockEntity e) {
        return switch (e.getVolumen()) {
            case 1 -> 0.25f;
            case 2 -> 0.5f;
            case 3 -> 1;
            case 4 -> 1.5f;
            case 5 -> 2;
            default -> 3;
        };
    }

    /** El altavoz más cercano, o el propio equipo si no tiene. */
    private static Vec3 cerca(EquipoSonidoBlockEntity e, Vec3 yo) {
        Vec3 mejor = e.getBlockPos().getCenter();
        if (e.altavoces().isEmpty())
            return mejor;
        double d = Double.MAX_VALUE;
        for (BlockPos p : e.altavoces()) {
            double x = p.getCenter().distanceToSqr(yo);
            if (x < d) {
                d = x;
                mejor = p.getCenter();
            }
        }
        return mejor;
    }

    private static class Musica extends AbstractTickableSoundInstance {
        private final EquipoSonidoBlockEntity equipo;
        private final int vez;

        Musica(EquipoSonidoBlockEntity e, SoundEvent sonido, Vec3 donde) {
            super(sonido, SoundSource.RECORDS, SoundInstance.createUnseededRandom());
            equipo = e;
            vez = e.getVez();
            x = donde.x;
            y = donde.y;
            z = donde.z;
            volume = volumen(e);
        }

        boolean vale(EquipoSonidoBlockEntity e) {
            return e == equipo && e.sonando() && e.getVez() == vez;
        }

        void fuera() {
            stop();
        }

        @Override
        public void tick() {
            Minecraft mc = Minecraft.getInstance();
            if (equipo.isRemoved() || equipo.getLevel() != mc.level || mc.player == null || !vale(equipo)) {
                stop();
                return;
            }
            // pasa de un altavoz a otro poco a poco, sin que se note el salto
            Vec3 v = cerca(equipo, mc.player.getEyePosition());
            x += (v.x - x) * 0.25;
            y += (v.y - y) * 0.25;
            z += (v.z - z) * 0.25;
            volume = volumen(equipo);
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }
}
