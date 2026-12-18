package com.voltaje.inhibidor;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.Voltaje;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Quita de cada explosión los bloques que estén cerca de un inhibidor encendido. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class InhibidorEventos {

    @SubscribeEvent
    public static void alExplotar(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (!(level instanceof ServerLevel server) || event.getAffectedBlocks().isEmpty())
            return;
        var activos = InhibidorBlockEntity.activos(level);
        if (activos.isEmpty())
            return;
        long r = InhibidorBlockEntity.radio();
        long r2 = r * r;
        List<InhibidorBlockEntity> usados = new ArrayList<>();
        for (BlockPos p : new ArrayList<>(activos)) {
            if (!(level.getBlockEntity(p) instanceof InhibidorBlockEntity ib) || !ib.activo())
                continue;
            int antes = event.getAffectedBlocks().size();
            event.getAffectedBlocks().removeIf(b -> b.distSqr(p) <= r2);
            if (event.getAffectedBlocks().size() < antes)
                usados.add(ib);
            if (event.getAffectedBlocks().isEmpty())
                break;
        }
        for (InhibidorBlockEntity ib : usados) {
            ib.pagarExplosion();
            BlockPos p = ib.getBlockPos();
            server.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 1.2, p.getZ() + 0.5, 25, 0.3, 0.4, 0.3, 0.3);
            server.playSound(null, p, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.6f, 1.8f);
        }
    }
}
