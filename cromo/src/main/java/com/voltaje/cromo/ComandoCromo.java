package com.voltaje.cromo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.jetbrains.annotations.Nullable;


import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.CuerpoEventos;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.sillon.SillonBlockEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Para operadores: /voltaje_cromo poner quien implante [calidad], quitar quien (todo), energia quien [cantidad], camuflar quien,
 * tumbar sillón quien, operar sillón quien implante calidad, y revisar. Valen también con un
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
                .then(Commands.literal("tumbar").then(Commands.argument("sillon", BlockPosArgument.blockPos()).then(Commands.argument("quien", EntityArgument.entity())
                        .executes(c -> {
                            SillonBlockEntity s = sillon(c);
                            if (s != null)
                                s.tumbar(vivo(c));
                            return s != null && s.paciente() != null ? 1 : 0;
                        }))))
                .then(Commands.literal("operar").then(Commands.argument("sillon", BlockPosArgument.blockPos()).then(Commands.argument("quien", EntityArgument.entity())
                        .then(Commands.argument("implante", StringArgumentType.word()).then(Commands.argument("calidad", StringArgumentType.word()).executes(c -> {
                            SillonBlockEntity s = sillon(c);
                            LivingEntity e = vivo(c);
                            Implante i = Implante.de(StringArgumentType.getString(c, "implante"));
                            return s != null && i != null && s.operar(e, hueco(Cuerpo.de(e), i), ImplanteItem.con(i, calidad(StringArgumentType.getString(c, "calidad")))) ? 1 : 0;
                        }))))))
                .then(Commands.literal("revisar").executes(ComandoCromo::revisar))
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

    @Nullable
    private static SillonBlockEntity sillon(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return c.getSource().getLevel().getBlockEntity(BlockPosArgument.getLoadedBlockPos(c, "sillon")) instanceof SillonBlockEntity s ? s : null;
    }

    /** Donde ya lo lleve; si no, el primer hueco libre de los suyos, o el primero si están todos llenos. */
    private static Hueco hueco(Cuerpo x, Implante i) {
        Hueco h = x.donde(i);
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo && x.en(y) == null)
                h = y;
        for (Hueco y : Hueco.values())
            if (h == null && y.tipo == i.tipo)
                h = y;
        return h;
    }

    /** Comprueba que cada implante se puede fabricar y mejorar, y que salen piezas en los cofres de las ruinas. Devuelve los fallos. */
    private static int revisar(CommandContext<CommandSourceStack> c) {
        ServerLevel server = c.getSource().getLevel();
        List<String> fallos = new ArrayList<>();
        ItemStack placa = CromoItems.PLACA_CROMO.asStack();
        for (Implante i : Implante.values()) {
            if (server.getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING).stream().noneMatch(r -> r.value().getResultItem(server.registryAccess()).is(i.item())))
                fallos.add(i.id + " no se puede fabricar");
            for (Calidad a : new Calidad[] { Calidad.COMUN, Calidad.RARO }) {
                Calidad b = Calidad.de(a.ordinal() + 1);
                ItemStack chip = (a == Calidad.COMUN ? CromoItems.FIRMWARE_RARO : CromoItems.FIRMWARE_LEGENDARIO).asStack();
                SmithingRecipeInput mesa = new SmithingRecipeInput(chip, ImplanteItem.con(i, a), placa);
                ItemStack sale = server.getRecipeManager().getRecipeFor(RecipeType.SMITHING, mesa, server).map(r -> r.value().assemble(mesa, server.registryAccess())).orElse(ItemStack.EMPTY);
                if (!sale.is(i.item()) || ImplanteItem.calidad(sale) != b)
                    fallos.add(i.id + " " + a.id + " no pasa a " + b.id);
            }
        }
        LootTable cofre = server.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.SIMPLE_DUNGEON);
        int piezas = 0;
        for (int n = 0; n < 80; n++)
            for (ItemStack s : cofre.getRandomItems(new LootParams.Builder(server).withParameter(LootContextParams.ORIGIN, c.getSource().getPosition()).create(LootContextParamSets.CHEST)))
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().equals(VoltajeCromo.MOD_ID))
                    piezas++;
        if (piezas == 0 || piezas > 80)
            fallos.add("en 80 cofres de mazmorra salen " + piezas + " piezas de cromo");
        for (String f : fallos)
            c.getSource().sendFailure(Component.literal(f));
        c.getSource().sendSuccess(() -> Component.literal(fallos.isEmpty() ? "Cromo: todo bien" : "Cromo: " + fallos.size() + " fallos"), false);
        return fallos.size();
    }

    private static int poner(CommandContext<CommandSourceStack> c, Calidad q) throws CommandSyntaxException {
        LivingEntity e = vivo(c);
        Implante i = Implante.de(StringArgumentType.getString(c, "implante"));
        if (i == null) {
            c.getSource().sendFailure(Component.literal("No existe ese implante"));
            return 0;
        }
        Cuerpo x = Cuerpo.de(e);
        Hueco h = hueco(x, i);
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
