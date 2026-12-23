package com.voltaje.defensa.nucleo;

import com.voltaje.defensa.VoltajeDefensa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/** Enseña a los enemigos de las oleadas a ir al núcleo, y avisa al núcleo cuando mueren. */
@EventBusSubscriber(modid = VoltajeDefensa.MOD_ID)
public class NucleoEventos {

    /** También al volver a cargar el mundo: los objetivos de los monstruos no se guardan. */
    @SubscribeEvent
    public static void alAparecer(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide || !(event.getEntity() instanceof PathfinderMob m))
            return;
        if (m.getPersistentData().contains(Oleadas.ETIQUETA))
            m.goalSelector.addGoal(3, new IrAlNucleoGoal(m, BlockPos.of(m.getPersistentData().getLong(Oleadas.ETIQUETA))));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void alMorir(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getEntity() instanceof Mob m)
                || !m.getPersistentData().contains(Oleadas.ETIQUETA))
            return;
        BlockPos p = BlockPos.of(m.getPersistentData().getLong(Oleadas.ETIQUETA));
        if (m.level().isLoaded(p) && m.level().getBlockEntity(p) instanceof NucleoBlockEntity n)
            n.haCaido(m);
    }

    /** Las explosiones pegadas al núcleo (los zapadores) le quitan vida, aunque no lo rompan. */
    @SubscribeEvent
    public static void alExplotar(ExplosionEvent.Detonate event) {
        if (event.getLevel().isClientSide)
            return;
        var c = event.getExplosion().center();
        for (BlockPos p : NucleoBlockEntity.activos(event.getLevel()).toArray(new BlockPos[0]))
            if (p.getCenter().distanceToSqr(c) < 36 && event.getLevel().getBlockEntity(p) instanceof NucleoBlockEntity n && n.enCurso())
                n.danar(20);
    }
}
