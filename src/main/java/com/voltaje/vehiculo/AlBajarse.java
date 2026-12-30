package com.voltaje.vehiculo;

import java.util.Map;
import java.util.WeakHashMap;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import com.voltaje.Voltaje;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityMountEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Al bajarse, el vehículo se queda donde está. Mientras uno conduce, su juego no hace caso de los avisos de "se ha movido tanto" que le
 * manda el servidor, pero tampoco los apunta; al bajarse, el siguiente aviso lo sumaba a un sitio viejo y el vehículo aparecía
 * bloques atrás. La forma de que el servidor mande el sitio entero es que cambie si está en el suelo o no: aquí se le cambia un momento.
 */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public final class AlBajarse {

    /** Más de lo que tarda en mandarse la posición de cualquiera de ellos. */
    private static final int TICKS = 4;

    private record Parado(boolean suelo, int quedan) {
    }

    private static final Map<Entity, Parado> RECIENTES = new WeakHashMap<>();

    private AlBajarse() {
    }

    @SubscribeEvent
    public static void alBajar(EntityMountEvent event) {
        Entity v = event.getEntityBeingMounted();
        if (event.isDismounting() && v != null && !event.getLevel().isClientSide && event.getEntityMounting() instanceof Player && !(v instanceof AbstractContraptionEntity)
                && BuiltInRegistries.ENTITY_TYPE.getKey(v.getType()).getNamespace().startsWith(Voltaje.MOD_ID))
            RECIENTES.put(v, new Parado(v.onGround(), TICKS));
    }

    @SubscribeEvent
    public static void cadaTick(EntityTickEvent.Post event) {
        Entity v = event.getEntity();
        if (RECIENTES.isEmpty() || v.level().isClientSide)
            return;
        Parado p = RECIENTES.get(v);
        if (p == null)
            return;
        if (p.quedan > 0) {
            v.setOnGround(!p.suelo);
            RECIENTES.put(v, new Parado(p.suelo, p.quedan - 1));
        } else {
            v.setOnGround(p.suelo);
            RECIENTES.remove(v);
        }
    }
}
