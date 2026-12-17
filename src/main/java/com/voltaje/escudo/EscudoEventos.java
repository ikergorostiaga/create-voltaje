package com.voltaje.escudo;

import com.voltaje.Voltaje;

import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/** No deja que aparezcan monstruos dentro de un escudo de energía encendido (sí los de huevo y generador). */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public class EscudoEventos {

    @SubscribeEvent
    public static void alAparecer(FinalizeSpawnEvent event) {
        if (!(event.getEntity() instanceof Enemy))
            return;
        MobSpawnType tipo = event.getSpawnType();
        if (tipo != MobSpawnType.NATURAL && tipo != MobSpawnType.CHUNK_GENERATION && tipo != MobSpawnType.REINFORCEMENT
                && tipo != MobSpawnType.PATROL && tipo != MobSpawnType.EVENT)
            return;
        Level level = event.getLevel().getLevel();
        if (EscudoBlockEntity.protege(level, event.getX(), event.getY(), event.getZ()))
            event.setSpawnCancelled(true);
    }
}
