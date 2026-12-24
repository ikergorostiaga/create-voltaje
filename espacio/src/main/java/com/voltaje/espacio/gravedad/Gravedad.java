package com.voltaje.espacio.gravedad;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.Zonas;
import com.voltaje.espacio.luna.Luna;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Cuánto se cae en cada sitio: en la Luna, la sexta parte; y cerca de un generador de gravedad, lo que él diga. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Gravedad {

    public static final double LUNA = 0.17;
    /** Las esferas de los generadores. Su valor es cuántas veces la gravedad normal. */
    public static final Zonas ZONAS = new Zonas();
    private static final ResourceLocation ID = VoltajeEspacio.rl("gravedad");

    private Gravedad() {
    }

    /** Cuántas veces la gravedad de la Tierra hay en ese sitio. */
    public static double en(Level level, Vec3 p) {
        Zonas.Zona z = ZONAS.en(level, p);
        return z != null ? z.valor() : Luna.es(level) ? LUNA : 1;
    }

    @SubscribeEvent
    public static void cadaTick(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        Level level = e.level();
        boolean rara = Luna.es(level) || ZONAS.hay(level);
        if (e instanceof LivingEntity v) {
            // el atributo viaja solo al jugador, así que basta con ponerlo en el servidor
            if (!level.isClientSide && (e.tickCount + e.getId()) % 4 == 0)
                poner(v, rara ? en(level, e.getBoundingBox().getCenter()) : 1);
            return;
        }
        if (!rara || e.isNoGravity() || e.onGround())
            return;
        // los objetos, la dinamita, las flechas...: se les devuelve lo que han caído de más
        double g = e.getGravity(), f = en(level, e.position());
        if (g > 0 && f != 1)
            e.setDeltaMovement(e.getDeltaMovement().add(0, g * (1 - f), 0));
    }

    private static void poner(LivingEntity v, double f) {
        AttributeInstance a = v.getAttribute(Attributes.GRAVITY);
        if (a == null)
            return;
        AttributeModifier m = a.getModifier(ID);
        if (f == 1) {
            if (m != null)
                a.removeModifier(ID);
        } else if (m == null || Math.abs(m.amount() - (f - 1)) > 1e-4)
            a.addOrUpdateTransientModifier(new AttributeModifier(ID, f - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** Con poca gravedad se llega despacio al suelo: la misma altura hace mucho menos daño (y con mucha, más). */
    @SubscribeEvent
    public static void alCaer(LivingFallEvent event) {
        LivingEntity v = event.getEntity();
        double f = en(v.level(), v.getBoundingBox().getCenter());
        if (f != 1)
            event.setDistance((float) (event.getDistance() * f));
    }
}
