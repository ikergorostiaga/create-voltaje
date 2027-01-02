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

import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;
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
        PruebaColmena.tick(event.getServer().overworld());
        PruebaBase.tick(event.getServer().overworld());
        PruebaVida.tick(event.getServer().overworld());
        PruebaCorte.tick(event.getServer().overworld());
    }

    private static ServerPlayer quien(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return EntityArgument.getPlayer(c, "quien");
    }

    /** El nido de ese jugador, aunque lo haya puesto otra orden y él no lo sepa. */
    private static com.voltaje.enjambre.nido.NidoBlockEntity suyo(ServerPlayer p) {
        var n = com.voltaje.enjambre.nido.NidoBlockEntity.suyo(p, Cuerpo.de(p));
        return n != null ? n : com.voltaje.enjambre.nido.NidoBlockEntity.cerca(p.level(), p.blockPosition(), p, 64);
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
        // lo que han notado los cazadores, y que vengan ya
        raiz.then(Commands.literal("atencion").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("cuanta", FloatArgumentType.floatArg(0, 100)).executes(c -> {
            ServerPlayer p = quien(c);
            Cuerpo x = Cuerpo.de(p);
            x.atencion = FloatArgumentType.getFloat(c, "cuanta");
            x.tregua = 0;
            return listo(p, x);
        }))));
        raiz.then(Commands.literal("cazadores").then(Commands.argument("quien", EntityArgument.player()).executes(c -> com.voltaje.enjambre.caza.Caza.venir(quien(c), Cuerpo.de(quien(c))).size())));
        // otra colmena, aquí mismo
        raiz.then(Commands.literal("colmena").then(Commands.argument("donde", BlockPosArgument.blockPos()).executes(c -> {
            BlockPos q = com.voltaje.enjambre.colmena.Colmena.plantar(c.getSource().getLevel(), BlockPosArgument.getLoadedBlockPos(c, "donde"));
            c.getSource().sendSuccess(() -> Component.literal("El corazón está en " + q.toShortString()), true);
            return q.getY();
        })));
        // la guerra, sin esperar: que vengan ya, que planten un brote o quedarse con una colmena sin reina
        raiz.then(Commands.literal("guerra").then(Commands.argument("quien", EntityArgument.player()).then(Commands.literal("ataque").executes(c -> {
            // por el lado al que mira
            var n = suyo(quien(c));
            return n == null ? 0 : n.guerra.empezar(quien(c).serverLevel(), quien(c), Math.toRadians(quien(c).getYRot() + 90));
        })).then(Commands.literal("brote").executes(c -> {
            var n = suyo(quien(c));
            BlockPos q = n == null ? null : n.guerra.sembrar(quien(c).serverLevel(), quien(c));
            if (q == null)
                return 0;
            c.getSource().sendSuccess(() -> Component.literal("El brote está en " + q.toShortString()), true);
            return 1;
        }))));
        // la base de quien sea, sin esperar: la muralla y la colmena gigante ya hechas (o recogidas), y que eche a andar
        raiz.then(Commands.literal("base").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("que", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.List.of("muralla", "cupula", "andar", "plantar"), b)).executes(c -> {
            ServerPlayer p = quien(c);
            String que = StringArgumentType.getString(c, "que");
            if (que.equals("plantar"))
                return p.level().getEntitiesOfClass(com.voltaje.enjambre.nido.AndanteEntity.class, p.getBoundingBox().inflate(40), a -> a.es(p)).stream().anyMatch(a -> a.plantar(p)) ? 1 : 0;
            var n = suyo(p);
            if (n == null)
                return 0;
            if (que.equals("andar"))
                return com.voltaje.enjambre.nido.AndanteEntity.levantar(p.serverLevel(), n, p) == null ? 0 : 1;
            n.obra(que.equals("cupula") ? com.voltaje.enjambre.nido.Plano.CUPULA : com.voltaje.enjambre.nido.Plano.MURALLA, 14);
            n.deGolpe();
            return 1;
        }))));
        // quedarse con una colmena sin pelear con su reina
        raiz.then(Commands.literal("conquista").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("donde", BlockPosArgument.blockPos()).executes(c -> {
            ServerPlayer p = quien(c);
            for (BlockPos q : BlockPos.withinManhattan(BlockPosArgument.getLoadedBlockPos(c, "donde"), 6, 12, 6))
                if (p.level().getBlockEntity(q) instanceof com.voltaje.enjambre.colmena.CorazonBlockEntity k) {
                    com.voltaje.enjambre.colmena.Colmena.muere(p.serverLevel(), k.getBlockPos());
                    return k.tomar(p) ? 1 : 0;
                }
            return 0;
        }))));
        // el ataque que empieza la reina que esté más cerca
        raiz.then(Commands.literal("reina").then(Commands.argument("ataque", IntegerArgumentType.integer(0, 5)).executes(c -> {
            var v = c.getSource().getLevel().getEntitiesOfClass(com.voltaje.enjambre.colmena.ReinaEntity.class, net.minecraft.world.phys.AABB.ofSize(c.getSource().getPosition(), 80, 80, 80));
            v.forEach(r -> r.atacar(IntegerArgumentType.getInteger(c, "ataque")));
            return v.size();
        })));
        raiz.then(Commands.literal("sabe").then(Commands.literal("titan").then(Commands.argument("quien", EntityArgument.player()).executes(c -> {
            ServerPlayer p = quien(c);
            Cuerpo.de(p).reina = true;
            return listo(p, Cuerpo.de(p));
        }))));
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
