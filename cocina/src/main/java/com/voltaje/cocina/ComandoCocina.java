package com.voltaje.cocina;

import java.util.Map;
import java.util.function.ToIntFunction;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.ClienteEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Órdenes para administradores: /voltaje_cocina cliente x y z (trae uno a la caja que hay ahí), critico x y z, sentados x y z (llena todas las sillas de golpe). */
@EventBusSubscriber(modid = VoltajeCocina.MOD_ID)
public final class ComandoCocina {

    private ComandoCocina() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> prueba = Commands.literal("prueba");
        Map<String, ToIntFunction<ServerLevel>> pruebas = Map.of("preparar", PruebaCocina::preparar, "seguir", PruebaCocina::seguir, "platos", PruebaCocina::platos, "mirar", PruebaCocina::mirar, "fin", PruebaCocina::fin);
        pruebas.forEach((n, p) -> prueba.then(Commands.literal(n).executes(c -> p.applyAsInt(c.getSource().getLevel()))));
        event.getDispatcher().register(Commands.literal(VoltajeCocina.MOD_ID).requires(s -> s.hasPermission(2)).then(prueba)
                .then(Commands.literal("cliente").then(Commands.argument("caja", BlockPosArgument.blockPos()).executes(c -> traer(c.getSource(), caja(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "caja")), false))))
                .then(Commands.literal("critico").then(Commands.argument("caja", BlockPosArgument.blockPos()).executes(c -> traer(c.getSource(), caja(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "caja")), true))))
                .then(Commands.literal("sentados").then(Commands.argument("caja", BlockPosArgument.blockPos()).then(Commands.argument("cuantos", IntegerArgumentType.integer(1, 40))
                        .executes(c -> sentar(c.getSource(), caja(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "caja")), IntegerArgumentType.getInteger(c, "cuantos")))))));
    }

    private static CajaBlockEntity caja(CommandSourceStack s, net.minecraft.core.BlockPos p) {
        if (s.getLevel().getBlockEntity(p) instanceof CajaBlockEntity c) {
            c.contar();
            return c;
        }
        s.sendFailure(Component.literal("Ahí no hay ninguna Caja registradora"));
        return null;
    }

    private static int traer(CommandSourceStack s, CajaBlockEntity c, boolean critico) {
        if (c == null)
            return 0;
        var libres = c.losSitios().stream().filter(x -> !com.voltaje.cocina.sala.SillaBlock.ocupada(s.getLevel(), x.silla()) && c.clientes().stream().noneMatch(k -> x.silla().equals(k.silla()))).toList();
        return libres.isEmpty() || c.traer(s.getLevel(), libres.get(s.getLevel().random.nextInt(libres.size())), critico) == null ? 0 : 1;
    }

    /** Los primeros, ya sentados cada uno en su sitio. */
    private static int sentar(CommandSourceStack s, CajaBlockEntity c, int cuantos) {
        int n = 0;
        if (c != null)
            for (var x : c.losSitios()) {
                if (n >= cuantos)
                    break;
                ClienteEntity e = CocinaRegistro.CLIENTE.get().create(s.getLevel());
                e.moveTo(x.silla().getX() + 0.5, x.silla().getY() + 0.6, x.silla().getZ() + 0.5);
                e.cara(n % ClienteEntity.CARAS);
                e.entra(c.getBlockPos(), x.silla(), x.mesa());
                e.salida(c.getBlockPos().getCenter().add(12, 0, 0));
                s.getLevel().addFreshEntity(e);
                n++;
            }
        return n;
    }

}
