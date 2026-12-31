package com.voltaje.infeccion;

import java.util.Comparator;
import java.util.Map;
import java.util.function.ToIntFunction;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.voltaje.infeccion.bicho.GiganteEntity;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.bicho.MutadoEntity;
import com.voltaje.infeccion.foco.CorazonBlock;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.laboratorio.ConsolaBlock;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Órdenes para administradores: /voltaje_infeccion foco 500, contagiar @p 60, curar @p, y limpiar (cura todos los focos de este mundo). */
@EventBusSubscriber(modid = VoltajeInfeccion.MOD_ID)
public final class ComandoInfeccion {

    private ComandoInfeccion() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> prueba = Commands.literal("prueba");
        Map<String, ToIntFunction<ServerLevel>> pruebas = Map.of("preparar", PruebaInfeccion::preparar, "mirar", PruebaInfeccion::mirar, "jefe", PruebaInfeccion::jefe, "fin", PruebaInfeccion::fin);
        pruebas.forEach((n, p) -> prueba.then(Commands.literal(n).executes(c -> p.applyAsInt(c.getSource().getLevel()))));
        event.getDispatcher().register(Commands.literal(VoltajeInfeccion.MOD_ID).requires(s -> s.hasPermission(2)).then(prueba)
                .then(Commands.literal("foco").then(Commands.argument("bloques", IntegerArgumentType.integer(0, 6000)).executes(c -> foco(c.getSource(), IntegerArgumentType.getInteger(c, "bloques")))))
                .then(Commands.literal("limpiar").executes(c -> limpiar(c.getSource())))
                .then(Commands.literal("contagiar").then(Commands.argument("quien", EntityArgument.entities()).then(Commands.argument("nivel", IntegerArgumentType.integer(0, 100)).executes(c -> {
                    int n = 0;
                    for (Entity e : EntityArgument.getEntities(c, "quien"))
                        if (e instanceof LivingEntity v && !(e instanceof Mutado)) {
                            Contagio.de(v).nivel = IntegerArgumentType.getInteger(c, "nivel");
                            Contagio.de(v).inmune = 0;
                            Enfermedad.avisar(v);
                            n++;
                        }
                    return n;
                }))))
                .then(Commands.literal("curar").then(Commands.argument("quien", EntityArgument.entities()).executes(c -> {
                    int n = 0;
                    for (Entity e : EntityArgument.getEntities(c, "quien"))
                        if (e instanceof MutadoEntity m && m.recibirCura(c.getSource().getLevel(), 100) || e instanceof LivingEntity v && Contagio.curar(v, 0))
                            n++;
                    return n;
                })))
                // para las fotos: el gigante más cercano hace ese gesto, y la consola más cercana se pulsa sola
                .then(Commands.literal("gesto").then(Commands.argument("cual", IntegerArgumentType.integer(0, 9)).executes(c -> {
                    GiganteEntity g = c.getSource().getLevel().getEntitiesOfClass(GiganteEntity.class, AABB.ofSize(c.getSource().getPosition(), 80, 80, 80)).stream()
                            .min(Comparator.comparingDouble(e -> e.distanceToSqr(c.getSource().getPosition()))).orElse(null);
                    if (g == null)
                        return 0;
                    g.pasarA(IntegerArgumentType.getInteger(c, "cual"));
                    return 1;
                })))
                .then(Commands.literal("consola").executes(c -> {
                    ServerLevel l = c.getSource().getLevel();
                    BlockPos p = BlockPos.findClosestMatch(BlockPos.containing(c.getSource().getPosition()), 24, 16, q -> l.getBlockState(q).is(InfeccionBlocks.CONSOLA.get())).orElse(null);
                    if (p == null)
                        return 0;
                    ConsolaBlock.pulsar(l, p, c.getSource().getPlayer());
                    return 1;
                })));
    }

    /** Un corazón aquí mismo (o el que ya haya cerca), que crece de golpe tantos bloques. */
    private static int foco(CommandSourceStack s, int bloques) {
        ServerLevel l = s.getLevel();
        Focos fs = Focos.de(l);
        BlockPos p = BlockPos.containing(s.getPosition());
        Foco f = fs.cerca(p, 40);
        if (f == null) {
            CorazonBlock.despertar(l, p);
            f = fs.en(p);
        }
        int n = f.crecerDeGolpe(l, bloques);
        int e = f.etapa(), t = f.bloques();
        s.sendSuccess(() -> Component.literal("Etapa " + e + ", " + t + " bloques"), true);
        return Math.max(1, n);
    }

    private static int limpiar(CommandSourceStack s) {
        Focos fs = Focos.de(s.getLevel());
        int n = fs.todos().size();
        fs.todos().forEach(f -> f.morir(s.getLevel()));
        fs.setDirty();
        s.sendSuccess(() -> Component.literal("Se curan " + n + " focos"), true);
        return n;
    }
}
