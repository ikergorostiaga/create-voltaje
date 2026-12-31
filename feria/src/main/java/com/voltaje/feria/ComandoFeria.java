package com.voltaje.feria;

import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.voltaje.feria.carrera.MetaBlockEntity;
import com.voltaje.feria.carrera.PruebaCarreras;
import com.voltaje.feria.montana.EstacionBlockEntity;
import com.voltaje.feria.montana.Ficha;
import com.voltaje.feria.montana.Modelo;
import com.voltaje.feria.montana.Tramo;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Órdenes para administradores: /voltaje_feria modelo x y z 1 (monta gratis esa montaña en la estación), via x y z piezas (una escrita a mano), salir x y z, circuito x y z 1 (un circuito ya hecho para esa torre) y carrera x y z. */
@EventBusSubscriber(modid = VoltajeFeria.MOD_ID)
public final class ComandoFeria {

    private ComandoFeria() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> prueba = Commands.literal("prueba");
        Map<String, ToIntFunction<ServerLevel>> pruebas = Map.of("preparar", PruebaFeria::preparar, "subir", PruebaFeria::subir, "seguir", PruebaFeria::seguir, "mirar", PruebaFeria::mirar, "fin", PruebaFeria::fin);
        pruebas.forEach((n, p) -> prueba.then(Commands.literal(n).executes(c -> p.applyAsInt(c.getSource().getLevel()))));
        LiteralArgumentBuilder<CommandSourceStack> carreras = Commands.literal("carreras");
        Map<String, ToIntFunction<ServerLevel>> otras = Map.of("preparar", PruebaCarreras::preparar, "taller", PruebaCarreras::taller, "correr", PruebaCarreras::correr, "seguir", PruebaCarreras::seguir, "mirar", PruebaCarreras::mirar, "fin", PruebaCarreras::fin);
        otras.forEach((n, p) -> carreras.then(Commands.literal(n).executes(c -> p.applyAsInt(c.getSource().getLevel()))));
        event.getDispatcher().register(Commands.literal(VoltajeFeria.MOD_ID).requires(s -> s.hasPermission(2)).then(prueba).then(carreras)
                .then(Commands.literal("circuito").then(Commands.argument("torre", BlockPosArgument.blockPos()).then(Commands.argument("cual", IntegerArgumentType.integer(0, 1))
                        .executes(c -> PruebaCarreras.montar(c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "torre"), IntegerArgumentType.getInteger(c, "cual"))))))
                .then(Commands.literal("carrera").then(Commands.argument("torre", BlockPosArgument.blockPos()).executes(c -> {
                    if (!(c.getSource().getLevel().getBlockEntity(BlockPosArgument.getLoadedBlockPos(c, "torre")) instanceof MetaBlockEntity m))
                        return 0;
                    String no = m.preparar();
                    if (no != null)
                        c.getSource().sendFailure(Component.literal(no));
                    return no == null ? 1 : 0;
                })))
                .then(Commands.literal("modelo").then(Commands.argument("estacion", BlockPosArgument.blockPos()).then(Commands.argument("cual", IntegerArgumentType.integer(0, Modelo.values().length - 1))
                        .executes(c -> poner(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "estacion"), Modelo.values()[IntegerArgumentType.getInteger(c, "cual")].tramos())))))
                .then(Commands.literal("via").then(Commands.argument("estacion", BlockPosArgument.blockPos()).then(Commands.argument("piezas", StringArgumentType.greedyString())
                        .executes(c -> poner(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "estacion"), Modelo.leer(StringArgumentType.getString(c, "piezas")))))))
                .then(Commands.literal("salir").then(Commands.argument("estacion", BlockPosArgument.blockPos()).executes(c -> {
                    EstacionBlockEntity e = estacion(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "estacion"));
                    if (e == null)
                        return 0;
                    e.salir(true);
                    return 1;
                }))));
    }

    private static EstacionBlockEntity estacion(CommandSourceStack s, BlockPos p) {
        if (s.getLevel().getBlockEntity(p) instanceof EstacionBlockEntity e)
            return e;
        s.sendFailure(Component.literal("Ahí no hay ninguna Estación de montaña rusa"));
        return null;
    }

    private static int poner(CommandSourceStack s, BlockPos p, List<Tramo> l) {
        EstacionBlockEntity e = estacion(s, p);
        if (e == null)
            return 0;
        e.demo(l);
        Ficha f = e.ficha();
        s.sendSuccess(() -> Component.literal(l.size() + " piezas" + (f.completa() ? ", emoción " + String.format("%.1f", f.emocion()) + ", " + Ficha.kmh(f.maxima()) + " km/h" : ", y el tren no da la vuelta entera")), true);
        return l.size();
    }
}
