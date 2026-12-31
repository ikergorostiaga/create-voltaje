package com.voltaje.planeta;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.voltaje.planeta.desastre.Costa;
import com.voltaje.planeta.desastre.Desastre;
import com.voltaje.planeta.desastre.Desastres;
import com.voltaje.planeta.desastre.Terremoto;
import com.voltaje.planeta.desastre.Tipo;
import com.voltaje.planeta.desastre.Tornado;
import com.voltaje.planeta.desastre.TornadoEntity;

import java.util.Map;
import java.util.function.ToIntFunction;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Órdenes para administradores: /voltaje_planeta desastre tornado 3 [segundos], y /voltaje_planeta parar. */
@EventBusSubscriber(modid = VoltajePlaneta.MOD_ID)
public final class ComandoPlaneta {

    private ComandoPlaneta() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> d = Commands.literal("desastre"), cerca = Commands.literal("cerca");
        for (Tipo t : Tipo.values()) {
            String n = t.name().toLowerCase(java.util.Locale.ROOT);
            d.then(Commands.literal(n).then(Commands.argument("fuerza", IntegerArgumentType.integer(1, 5))
                    .executes(c -> poner(c.getSource(), t, IntegerArgumentType.getInteger(c, "fuerza"), 30))
                    .then(Commands.argument("segundos", IntegerArgumentType.integer(1, 600))
                            .executes(c -> poner(c.getSource(), t, IntegerArgumentType.getInteger(c, "fuerza"), IntegerArgumentType.getInteger(c, "segundos"))))));
            // para las pruebas y las fotos: nace a esos bloques, y va hacia donde mira quien lo pide
            cerca.then(Commands.literal(n).then(Commands.argument("fuerza", IntegerArgumentType.integer(1, 5)).then(Commands.argument("ticks", IntegerArgumentType.integer(1))
                    .then(Commands.argument("lejos", IntegerArgumentType.integer(0)).executes(c -> cerca(c.getSource(), t, IntegerArgumentType.getInteger(c, "fuerza"),
                            IntegerArgumentType.getInteger(c, "ticks"), IntegerArgumentType.getInteger(c, "lejos")))))));
        }
        LiteralArgumentBuilder<CommandSourceStack> centro = Commands.literal("centro");
        Map<String, ToIntFunction<ServerLevel>> pruebas = Map.of("preparar", PruebaCentro::preparar, "mirar", PruebaCentro::mirar, "fin", PruebaCentro::fin, "mundo", PruebaCentro::mundo, "limpiar", PruebaCentro::limpiar);
        pruebas.forEach((n, p) -> centro.then(Commands.literal(n).executes(c -> p.applyAsInt(c.getSource().getLevel()))));
        LiteralArgumentBuilder<CommandSourceStack> ver = Commands.literal("ver");
        for (String n : EscenaCentro.SITIOS)
            ver.then(Commands.literal(n).then(Commands.argument("cual", IntegerArgumentType.integer(0)).executes(c -> EscenaCentro.ver(c.getSource().getPlayerOrException(), n, IntegerArgumentType.getInteger(c, "cual")))));
        centro.then(ver).then(Commands.literal("despertar").executes(c -> EscenaCentro.despertar(c.getSource().getPlayerOrException())))
                .then(Commands.literal("suelo").executes(c -> EscenaCentro.alSuelo(c.getSource().getPlayerOrException())));
        event.getDispatcher().register(Commands.literal(VoltajePlaneta.MOD_ID).requires(s -> s.hasPermission(2)).then(d).then(cerca).then(centro)
                .then(Commands.literal("embotellado").executes(c -> {
                    TornadoEntity.soltar(c.getSource().getLevel(), c.getSource().getPosition(), Math.toRadians(c.getSource().getRotation().y + 90), c.getSource().getEntity());
                    return 1;
                }))
                .then(Commands.literal("parar").executes(c -> {
                    Desastres x = Desastres.de(c.getSource().getLevel());
                    int n = x.todos.size();
                    x.parar(c.getSource().getLevel());
                    return n;
                }))
                .then(Commands.literal("preparar").executes(c -> PruebaPlaneta.preparar(c.getSource().getLevel())))
                .then(Commands.literal("mirar").executes(c -> PruebaPlaneta.mirar(c.getSource().getLevel())))
                .then(Commands.literal("fin").executes(c -> PruebaPlaneta.fin(c.getSource().getLevel()))));
    }

    private static int poner(CommandSourceStack s, Tipo t, int fuerza, int segundos) {
        Desastre d = Desastres.crear(s.getLevel(), t, fuerza, s.getPosition(), 0, segundos * 20);
        if (d == null) {
            s.sendFailure(Component.literal("Aquí cerca no hay mar abierto"));
            return 0;
        }
        Desastres.de(s.getLevel()).poner(d);
        s.sendSuccess(() -> Component.literal(t.nombre + " " + t.fuerza(fuerza) + " en " + segundos + " segundos"), true);
        return 1;
    }

    private static int cerca(CommandSourceStack s, Tipo t, int fuerza, int ticks, int lejos) {
        ServerLevel l = s.getLevel();
        double r = Math.toRadians(s.getRotation().y + 90);
        Vec3 aqui = s.getPosition(), de = aqui.subtract(Math.cos(r) * lejos, 0, Math.sin(r) * lejos);
        Desastre d;
        switch (t) {
            case TORNADO -> {
                Tornado x = new Tornado(fuerza, ticks, Desastres.suelo(l, de), aqui, r);
                x.cerca();
                d = x;
            }
            case TERREMOTO -> d = new Terremoto(fuerza, ticks, Desastres.suelo(l, aqui), aqui, r);
            default -> {
                d = Costa.hacia(l, fuerza, ticks, aqui, Direction.fromYRot(s.getRotation().y).getOpposite(), lejos);
                d.sitio = new Vec3(d.sitio.x, Math.floor(aqui.y), d.sitio.z);
            }
        }
        Desastres.de(l).poner(d);
        return 1;
    }
}
