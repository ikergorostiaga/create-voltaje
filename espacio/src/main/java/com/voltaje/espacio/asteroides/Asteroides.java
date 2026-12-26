package com.voltaje.espacio.asteroides;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.orbita.Estacion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** El cinturón de asteroides: rocas sueltas en el vacío, sin peso y sin aire, con lo más raro que se puede picar. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Asteroides {

    public static final ResourceKey<Level> MUNDO = ResourceKey.create(Registries.DIMENSION, VoltajeEspacio.rl("asteroides"));
    /** El suelo del puesto minero, en medio de su pista: ahí llega el cohete la primera vez. */
    public static final BlockPos PUESTO = new BlockPos(0, 128, 0);
    /** La roca de los asteroides, de cualquier clase. */
    public static final TagKey<Block> ROCAS = TagKey.create(Registries.BLOCK, VoltajeEspacio.rl("asteroide"));
    /** Más allá de aquí no hay nada: se devuelve despacio a quien se va. */
    private static final int BAJO = -20, ALTO = 345;

    private Asteroides() {
    }

    public static boolean es(Level level) {
        return level != null && level.dimension() == MUNDO;
    }

    /** El puesto minero está ahí desde antes de que llegue nadie. El centro de su pista es el (15, 14, 8) de la estructura. */
    public static void preparar(ServerLevel level) {
        Estacion.unaVez(level, "puesto_minero", PUESTO.offset(-15, -14, -8));
    }

    @SubscribeEvent
    public static void alLlegar(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getTo() == MUNDO && event.getEntity().level() instanceof ServerLevel server)
            preparar(server);
    }

    /** Sin suelo ni techo, alguien podría irse para siempre: una corriente suave lo devuelve. */
    @SubscribeEvent
    public static void volver(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (!es(e.level()) || e.isPassenger() || e.isSpectator() || e.getY() > BAJO && e.getY() < ALTO)
            return;
        e.setDeltaMovement(e.getDeltaMovement().add(0, e.getY() < BAJO ? 0.06 : -0.06, 0));
        e.hurtMarked = true;
        if (e instanceof ServerPlayer p && p.tickCount % 60 == 0)
            p.displayClientMessage(Component.literal("Por aquí no hay más asteroides").withStyle(ChatFormatting.GRAY), true);
    }
}
