package com.voltaje.espacio.luna;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/** Cada 12 a 25 minutos con alguien en la Luna, un rato de meteoritos cayendo alrededor. Con /voltaje_espacio meteoritos empieza ya. */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class LluviaMeteoritos {

    /** Ticks hasta la próxima, y los que le quedan a la de ahora. */
    private static int falta = 20 * 60 * 14, queda = 0;

    private LluviaMeteoritos() {
    }

    public static void empezar(ServerLevel luna, int segundos) {
        queda = segundos * 20;
        RandomSource r = luna.random;
        falta = queda + 20 * 60 * (12 + r.nextInt(14));
        for (ServerPlayer p : luna.players()) {
            p.displayClientMessage(Component.literal("¡Lluvia de meteoritos! Ponte a cubierto").withStyle(ChatFormatting.GOLD), true);
            p.playNotifySound(EspacioRegistro.SON_POCO_AIRE.get(), SoundSource.AMBIENT, 1, 0.7f);
        }
    }

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel luna) || !Luna.es(luna) || luna.players().isEmpty())
            return;
        if (--falta <= 0)
            empezar(luna, 40);
        if (queda <= 0)
            return;
        queda--;
        RandomSource r = luna.random;
        if (r.nextInt(12) != 0)
            return;
        ServerPlayer p = luna.players().get(r.nextInt(luna.players().size()));
        double a = r.nextDouble() * Math.PI * 2, d = 9 + r.nextDouble() * 50;
        double x = p.getX() + Math.cos(a) * d, z = p.getZ() + Math.sin(a) * d;
        if (luna.hasChunk((int) Math.floor(x) >> 4, (int) Math.floor(z) >> 4))
            MeteoritoLunarEntity.lanzar(luna, new Vec3(x, luna.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)), z));
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeEspacio.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("meteoritos").executes(c -> lluvia(c.getSource().getServer().getLevel(Luna.MUNDO), 40))
                        .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 600))
                                .executes(c -> lluvia(c.getSource().getServer().getLevel(Luna.MUNDO), IntegerArgumentType.getInteger(c, "segundos")))))
                .then(Commands.literal("meteorito").executes(c -> {
                    MeteoritoLunarEntity.lanzar(c.getSource().getLevel(), c.getSource().getPosition());
                    return 1;
                })));
    }

    private static int lluvia(ServerLevel luna, int segundos) {
        if (luna == null)
            return 0;
        empezar(luna, segundos);
        return 1;
    }
}
