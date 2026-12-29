package com.voltaje.cromo;

import java.util.Arrays;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Para operadores: /voltaje_cromo poner quien implante [calidad], quitar quien (todo), energia quien [cantidad] y camuflar quien. Valen también con un
 * monstruo.
 */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID)
public final class ComandoCromo {

    private ComandoCromo() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeCromo.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("poner").then(Commands.argument("quien", EntityArgument.entity())
                        .then(Commands.argument("implante", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Implante.values()).map(i -> i.id), b))
                                .executes(c -> poner(c, Calidad.COMUN))
                                .then(Commands.argument("calidad", StringArgumentType.word())
                                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Calidad.values()).map(q -> q.id), b))
                                        .executes(c -> poner(c, calidad(StringArgumentType.getString(c, "calidad"))))))))
                .then(Commands.literal("quitar").then(Commands.argument("quien", EntityArgument.entity()).executes(ComandoCromo::quitar)))
                .then(Commands.literal("camuflar").then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> CuerpoEventos.camuflar(vivo(c)) ? 1 : 0)))
                .then(Commands.literal("energia").then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> Cuerpo.de(vivo(c)).energia())
                        .then(Commands.argument("cantidad", IntegerArgumentType.integer(0)).executes(c -> {
                            Cuerpo x = Cuerpo.de(vivo(c));
                            x.ponerEnergia(IntegerArgumentType.getInteger(c, "cantidad"));
                            x.avisar();
                            return x.energia();
                        })))));
    }

    private static LivingEntity vivo(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        if (EntityArgument.getEntity(c, "quien") instanceof LivingEntity e)
            return e;
        throw EntityArgument.NO_ENTITIES_FOUND.create();
    }

    private static Calidad calidad(String id) {
        for (Calidad q : Calidad.values())
            if (q.id.equalsIgnoreCase(id))
                return q;
        return Calidad.COMUN;
    }

    /** En el primer hueco libre de los suyos, o en el primero si están todos llenos. */
    private static int poner(CommandContext<CommandSourceStack> c, Calidad q) throws CommandSyntaxException {
        LivingEntity e = vivo(c);
        Implante i = Implante.de(StringArgumentType.getString(c, "implante"));
        if (i == null) {
            c.getSource().sendFailure(Component.literal("No existe ese implante"));
            return 0;
        }
        Cuerpo x = Cuerpo.de(e);
        Hueco h = x.donde(i);
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo && x.en(y) == null)
                h = y;
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo)
                h = y;
        boolean primero = x.vacio();
        x.poner(h, new Cuerpo.Puesto(i, q));
        if (primero || i == Implante.COLUMNA_BATERIA)
            x.ponerEnergia(x.capacidad());
        CuerpoEventos.repasar(e, x);
        return 1;
    }

    private static int quitar(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        LivingEntity e = vivo(c);
        Cuerpo x = Cuerpo.de(e);
        int n = x.puestos().size();
        for (Hueco h : Hueco.values())
            x.poner(h, null);
        CuerpoEventos.repasar(e, x);
        return n;
    }
}
