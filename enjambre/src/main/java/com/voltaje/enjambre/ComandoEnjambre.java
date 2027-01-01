package com.voltaje.enjambre;

import java.util.Arrays;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.voltaje.enjambre.llegada.Llegada;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Forma;
import com.voltaje.enjambre.ser.Formas;
import com.voltaje.enjambre.ser.Habilidad;
import com.voltaje.enjambre.ser.Materia;
import com.voltaje.enjambre.ser.Ordenes;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** /voltaje_enjambre: convertir, dar materias y habilidades, poner la masa y hacer caer la cápsula. Sirve para probar y para quien monta mapas. */
@EventBusSubscriber(modid = VoltajeEnjambre.MOD_ID)
public final class ComandoEnjambre {

    private ComandoEnjambre() {
    }

    @SubscribeEvent
    public static void cadaTick(ServerTickEvent.Post event) {
        PruebaEnjambre.tick(event.getServer().overworld());
        PruebaFormas.tick(event.getServer().overworld());
    }

    private static ServerPlayer quien(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return EntityArgument.getPlayer(c, "quien");
    }

    private static int listo(ServerPlayer p, Cuerpo c) {
        c.avisar();
        return 1;
    }

    private static int criatura(CommandContext<CommandSourceStack> q, boolean ya) throws CommandSyntaxException {
        ServerPlayer p = quien(q);
        Cuerpo c = Cuerpo.de(p);
        Forma f = Forma.de(ResourceLocationArgument.getId(q, "cual").toString(), p.level());
        if (f == null)
            return 0;
        if (!c.criaturas.contains(f.id))
            c.criaturas.add(f.id);
        boolean bien = !ya || Formas.convertir(p, c, f.id);
        c.avisar();
        return bien ? 1 : 0;
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        var raiz = Commands.literal(VoltajeEnjambre.MOD_ID).requires(s -> s.hasPermission(2)).then(Commands.literal("prueba").executes(c -> PruebaEnjambre.empezar(c.getSource().getServer().overworld())));
        raiz.then(Commands.literal("ser").then(Commands.argument("quien", EntityArgument.player()).then(Commands.literal("alien").executes(c -> {
            ServerPlayer p = quien(c);
            Evolucion.convertir(p, Cuerpo.de(p));
            return 1;
        }).then(Commands.literal("ya").executes(c -> {
            ServerPlayer p = quien(c);
            Evolucion.convertir(p, Cuerpo.de(p));
            Cuerpo.de(p).forma = Cuerpo.FORMAR;
            return 1;
        }))).then(Commands.literal("humano").executes(c -> {
            ServerPlayer p = quien(c);
            Evolucion.humano(p, Cuerpo.de(p));
            return 1;
        })).then(Commands.literal("nuevo").executes(c -> {
            // como si no hubiera elegido ni aprendido nada
            ServerPlayer p = quien(c);
            Cuerpo x = Cuerpo.de(p);
            Evolucion.humano(p, x);
            x.leer(new Cuerpo().guardar(true));
            x.preguntado = false;
            p.getStats().setValue(p, net.minecraft.stats.Stats.CUSTOM.get(net.minecraft.stats.Stats.PLAY_TIME), 0);
            return listo(p, x);
        }))));
        raiz.then(Commands.literal("masa").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("cuanta", FloatArgumentType.floatArg(0)).executes(c -> {
            ServerPlayer p = quien(c);
            Cuerpo x = Cuerpo.de(p);
            x.masa = Math.min(x.max(), FloatArgumentType.getFloat(c, "cuanta"));
            listo(p, x);
            return Math.round(x.masa);
        }))));
        raiz.then(Commands.literal("materia").then(Commands.argument("quien", EntityArgument.player())
                .then(Commands.argument("cual", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Materia.TODAS).map(m -> m.id), b)).then(Commands.argument("cuanta", IntegerArgumentType.integer(0, 99_999)).executes(c -> {
                    ServerPlayer p = quien(c);
                    Cuerpo x = Cuerpo.de(p);
                    String cual = StringArgumentType.getString(c, "cual");
                    for (Materia m : Materia.TODAS)
                        if (m.id.equals(cual) || cual.equals("todas")) {
                            x.materias[m.ordinal()] = IntegerArgumentType.getInteger(c, "cuanta");
                            x.vistas |= m.bit();
                        }
                    return listo(p, x);
                })))));
        raiz.then(Commands.literal("habilidad").then(Commands.argument("quien", EntityArgument.player())
                .then(Commands.argument("cual", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Habilidad.TODAS).map(h -> h.id), b)).then(Commands.argument("nivel", IntegerArgumentType.integer(0, 9)).executes(c -> {
                    ServerPlayer p = quien(c);
                    Cuerpo x = Cuerpo.de(p);
                    String cual = StringArgumentType.getString(c, "cual");
                    for (Habilidad h : Habilidad.TODAS)
                        if (h.id.equals(cual) || cual.equals("todas"))
                            x.niveles[h.ordinal()] = Math.min(h.niveles(), IntegerArgumentType.getInteger(c, "nivel"));
                    return listo(p, x);
                })))));
        raiz.then(Commands.literal("orden").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("que", IntegerArgumentType.integer(0, 20)).then(Commands.argument("dato", IntegerArgumentType.integer(-1, 512)).executes(c -> {
            Ordenes.cumplir(quien(c), IntegerArgumentType.getInteger(c, "que"), IntegerArgumentType.getInteger(c, "dato"));
            return 1;
        })))));
        raiz.then(Commands.literal("reserva").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("cuanta", FloatArgumentType.floatArg(0)).executes(c -> {
            ServerPlayer p = quien(c);
            Cuerpo x = Cuerpo.de(p);
            x.reserva = Math.min(x.maxReserva(), FloatArgumentType.getFloat(c, "cuanta"));
            listo(p, x);
            return Math.round(x.reserva);
        }))));
        // que sepa ser una criatura, y con «ya», que lo sea
        raiz.then(Commands.literal("criatura").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("cual", ResourceLocationArgument.id()).suggests(net.minecraft.commands.synchronization.SuggestionProviders.SUMMONABLE_ENTITIES).executes(c -> criatura(c, false)).then(Commands.literal("ya").executes(c -> criatura(c, true))))));
        raiz.then(Commands.literal("caer").then(Commands.argument("quien", EntityArgument.player()).executes(c -> {
            ServerPlayer p = quien(c);
            Llegada.empezar(p, Cuerpo.de(p));
            return 1;
        }).then(Commands.argument("donde", BlockPosArgument.blockPos()).executes(c -> {
            ServerPlayer p = quien(c);
            Llegada.caer(p, Cuerpo.de(p), BlockPosArgument.getLoadedBlockPos(c, "donde"), 0);
            return 1;
        }))));
        event.getDispatcher().register(raiz);
    }
}
