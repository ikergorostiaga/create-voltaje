package com.voltaje.espacio.orbita;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.Logro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * La órbita de la Tierra: no hay suelo, ni aire, ni gravedad. Solo la estación, las estrellas y la Tierra debajo, ocupando medio
 * cielo. Quien se deja llevar hacia abajo entra en la atmósfera y cae a la Tierra ardiendo.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Orbita {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("orbita"));
    /** El centro del núcleo de la estación, y el de su plataforma de atraque (el bloque del medio). */
    public static final BlockPos NUCLEO = new BlockPos(0, 128, 0), ATRAQUE = new BlockPos(0, 126, -14);
    /** Desde cuántos bloques por encima llega un cohete: aquí no hay que bajar tanto. */
    public static final int LLEGADA = 90;
    /** Por debajo de esta altura empieza la atmósfera, y por debajo de esta otra ya se cae a la Tierra. */
    public static final int ROCE = 10, CAIDA = -40;
    /** La altura a la que se aparece sobre la Tierra. */
    private static final int CIELO = 600;
    private static final String CAE = "voltaje_espacio:cae";

    private Orbita() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }

    /** De 0 a 1: lo metido en la atmósfera que está algo a esa altura. */
    public static float roce(double y) {
        return (float) Math.clamp((ROCE - y) / (ROCE - CAIDA), 0, 1);
    }

    // ------------------------------------------------------------------ caerse a la Tierra

    @SubscribeEvent
    public static void caer(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (!(e.level() instanceof ServerLevel server))
            return;
        if (e instanceof ServerPlayer p && p.getPersistentData().getBoolean(CAE) && !es(server) && p.tickCount > 40 && (p.onGround() || p.isInWater())) {
            // ha llegado al suelo de una pieza
            p.getPersistentData().remove(CAE);
            if (p.isAlive())
                Logro.dar(p, "salto_orbital");
        }
        if (!es(server) || e.getY() > ROCE || e.isPassenger() || e.isSpectator())
            return;
        // la Tierra tira de todo lo que se acerca demasiado
        e.setDeltaMovement(e.getDeltaMovement().add(0, -0.02 - 0.06 * roce(e.getY()), 0));
        e.hurtMarked = true;
        if (e.getY() < -10 && !(e instanceof ServerPlayer p && p.isCreative()))
            e.igniteForSeconds(5);
        if (e.getY() > CAIDA)
            return;
        ServerLevel tierra = server.getServer().overworld();
        Vec3 v = new Vec3(e.getDeltaMovement().x, -2.5, e.getDeltaMovement().z);
        Entity otro = e.changeDimension(new DimensionTransition(tierra, new Vec3(e.getX(), CIELO, e.getZ()), v, e.getYRot(), e.getXRot(), DimensionTransition.DO_NOTHING));
        if (otro instanceof ServerPlayer p) {
            p.getPersistentData().putBoolean(CAE, true);
            p.displayClientMessage(Component.literal("¡Estás cayendo a la Tierra!").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        }
    }

    /** Quien llega de cualquier otra forma se encuentra también la estación. */
    @SubscribeEvent
    public static void alLlegar(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() == MUNDO && event.getEntity().level() instanceof ServerLevel server)
            Estacion.preparar(server);
    }
}
