package com.voltaje.heroe;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Modulo;
import com.voltaje.heroe.traje.Ordenes;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.traje.TrajeItem;
import com.voltaje.heroe.villano.CentralBlockEntity;
import com.voltaje.heroe.villano.Emergencia;
import com.voltaje.heroe.villano.Fama;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Órdenes para administradores: /voltaje_heroe traje quién modelo (se lo pone ya, con todos los módulos que le caben), emergencia central cuál [dónde], fama quién cuánta. */
@EventBusSubscriber(modid = VoltajeHeroe.MOD_ID)
public final class ComandoHeroe {

    private ComandoHeroe() {
    }

    @SubscribeEvent
    public static void tick(ServerTickEvent.Post event) {
        PruebaHeroe.tick(event.getServer().overworld());
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        LiteralArgumentBuilder<CommandSourceStack> traje = Commands.literal("traje"), orden = Commands.literal("orden"), emergencia = Commands.literal("emergencia");
        var quien = Commands.argument("quien", EntityArgument.player());
        for (Modelo m : Modelo.TODOS)
            quien.then(Commands.literal(m.id).executes(c -> vestir(EntityArgument.getPlayer(c, "quien"), m, Puesto.MALETA, true))
                    .then(Commands.literal("montar").executes(c -> vestir(EntityArgument.getPlayer(c, "quien"), m, Puesto.MALETA, false)))
                    .then(Commands.literal("volando").executes(c -> vestir(EntityArgument.getPlayer(c, "quien"), m, Puesto.VOLANDO, false))));
        quien.then(Commands.literal("nada").executes(c -> {
            Puesto.de(EntityArgument.getPlayer(c, "quien")).suelta();
            return 1;
        }));
        traje.then(quien);
        orden.then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("que", IntegerArgumentType.integer(0, 7)).then(Commands.argument("dato", IntegerArgumentType.integer(0, 512)).executes(c -> {
            Ordenes.cumplir(EntityArgument.getPlayer(c, "quien"), IntegerArgumentType.getInteger(c, "que"), IntegerArgumentType.getInteger(c, "dato"));
            return 1;
        }))));
        var cual = Commands.argument("cual", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(Emergencia.TODAS).map(e -> e.name().toLowerCase(java.util.Locale.ROOT)), b));
        cual.executes(c -> empezar(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "central"), StringArgumentType.getString(c, "cual"), null));
        cual.then(Commands.argument("donde", Vec3Argument.vec3()).executes(c -> empezar(c.getSource(), BlockPosArgument.getLoadedBlockPos(c, "central"), StringArgumentType.getString(c, "cual"), Vec3Argument.getVec3(c, "donde"))));
        emergencia.then(Commands.argument("central", BlockPosArgument.blockPos()).then(cual));
        event.getDispatcher().register(Commands.literal(VoltajeHeroe.MOD_ID).requires(s -> s.hasPermission(2)).then(traje).then(orden).then(emergencia)
                .then(Commands.literal("prueba").executes(c -> PruebaHeroe.empezar(c.getSource().getServer().overworld())))
                .then(Commands.literal("fama").then(Commands.argument("quien", EntityArgument.player()).then(Commands.argument("cuanta", IntegerArgumentType.integer(-1000, 1000)).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "quien");
                    Fama.sumar(p, IntegerArgumentType.getInteger(c, "cuanta"));
                    return Fama.puntos(p);
                })))));
    }

    private static int vestir(ServerPlayer p, Modelo m, int como, boolean ya) {
        ItemStack s = HeroeItems.TRAJES.get(m).get().lleno();
        for (Modulo x : java.util.List.of(Modulo.UNIRRAYO, Modulo.MISILES, Modulo.CENTINELA, Modulo.TURBO, Modulo.ESCUDO, Modulo.REPARACION))
            if (TrajeItem.cuantos(s) < m.modulos)
                TrajeItem.poner(s, x, true);
        Puesto x = Puesto.de(p);
        x.poner(p, s, como, como == Puesto.VOLANDO ? p.position().add(Vec3.directionFromRotation(0, p.getYRot()).scale(14)).add(0, 3, 0) : null);
        if (ya) {
            // quieto en el suelo, aunque viniera volando con otro
            p.getAbilities().flying = false;
            p.onUpdateAbilities();
            x.fase = x.total() - 1;
        }
        return 1;
    }

    private static int empezar(CommandSourceStack s, net.minecraft.core.BlockPos central, String cual, Vec3 donde) {
        if (!(s.getLevel().getBlockEntity(central) instanceof CentralBlockEntity c)) {
            s.sendFailure(Component.literal("Ahí no hay ninguna Central de emergencias"));
            return 0;
        }
        for (Emergencia e : Emergencia.TODAS)
            if (e.name().equalsIgnoreCase(cual)) {
                c.empezar(s.getLevel(), e, donde);
                return 1;
            }
        s.sendFailure(Component.literal("No conozco esa emergencia"));
        return 0;
    }
}
