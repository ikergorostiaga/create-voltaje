package com.voltaje.espacio.marte;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.red.Red;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Las tormentas de polvo de Marte: cada 10 a 20 minutos, un par de minutos sin ver casi nada, con un viento que empuja, los
 * paneles solares casi parados y los molinos a tope. Con /voltaje_espacio tormenta empieza ya.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class TormentaMarciana {

    /** Los ticks que tarda en llegar y en irse. */
    private static final int LLEGA = 240;
    private static int falta = 20 * 60 * 9, queda = 0, dura = 1;
    private static float rumbo = 0.7f;
    /** Lo mismo en el juego del jugador: se lo va contando el servidor. */
    private static float vista = 0, vistaRumbo = 0;

    private TormentaMarciana() {
    }

    /** De 0 (en calma) a 1 (en lo peor). Vale en el servidor y en el juego del jugador. */
    public static float fuerza(Level level) {
        if (!Marte.es(level))
            return 0;
        return level.isClientSide ? vista : queda <= 0 ? 0 : Mth.clamp(Math.min(queda, dura - queda) / (float) LLEGA, 0, 1);
    }

    /** Hacia dónde sopla el viento. */
    public static Vec3 viento(Level level) {
        float r = level.isClientSide ? vistaRumbo : rumbo;
        return new Vec3(Mth.cos(r), 0, Mth.sin(r));
    }

    /** Lo que ha contado el servidor. */
    public static void ver(float fuerza, float haciaDonde) {
        vista = fuerza;
        vistaRumbo = haciaDonde;
    }

    public static void empezar(ServerLevel marte, int segundos) {
        dura = queda = Math.max(30, segundos) * 20;
        falta = queda + 20 * 60 * (10 + marte.random.nextInt(11));
        rumbo = marte.random.nextFloat() * Mth.TWO_PI;
        for (ServerPlayer p : marte.players()) {
            p.displayClientMessage(Component.literal("¡Se acerca una tormenta de polvo!").withStyle(ChatFormatting.GOLD), true);
            p.playNotifySound(EspacioRegistro.SON_POCO_AIRE.get(), SoundSource.AMBIENT, 1, 0.6f);
        }
    }

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel marte) || !Marte.es(marte) || marte.players().isEmpty())
            return;
        if (--falta <= 0)
            empezar(marte, 110 + marte.random.nextInt(80));
        if (queda > 0)
            queda--;
        if (marte.getGameTime() % 10 != 0)
            return;
        float f = fuerza(marte);
        PacketDistributor.sendToPlayersInDimension(marte, new Red.Tormenta(f, rumbo));
        if (f > 0.9f && marte.getGameTime() % 40 == 0)
            for (ServerPlayer p : marte.players())
                if (azota(p))
                    Logro.dar(p, "tormenta");
    }

    /** Si a algo le da el viento: no hay nada encima ni es demasiado grande para moverlo. */
    public static boolean azota(Entity e) {
        return e.level().canSeeSky(BlockPos.containing(e.getX(), e.getEyeY(), e.getZ()));
    }

    /** Los objetos sueltos se los lleva el viento. A los jugadores los empuja su propio juego. */
    @SubscribeEvent
    public static void empujar(EntityTickEvent.Post event) {
        Entity e = event.getEntity();
        if (!(e instanceof ItemEntity) || e.level().isClientSide)
            return;
        float f = fuerza(e.level());
        if (f > 0.3f && azota(e))
            e.setDeltaMovement(e.getDeltaMovement().add(viento(e.level()).scale(0.022 * f)));
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeEspacio.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("tormenta").executes(c -> orden(c.getSource().getServer().getLevel(Marte.MUNDO), 120))
                        .then(Commands.argument("segundos", IntegerArgumentType.integer(0, 1200))
                                .executes(c -> orden(c.getSource().getServer().getLevel(Marte.MUNDO), IntegerArgumentType.getInteger(c, "segundos"))))));
    }

    private static int orden(ServerLevel marte, int segundos) {
        if (marte == null)
            return 0;
        if (segundos == 0)
            // se va en vez de cortarse de golpe
            queda = Math.min(queda, LLEGA);
        else
            empezar(marte, segundos);
        return 1;
    }
}
