package com.voltaje.obra;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeItems;

import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** /voltaje_plano desde hasta base: copia un edificio y mete el plano en una Base constructora. Para operadores y para las pruebas. */
@EventBusSubscriber(modid = Voltaje.MOD_ID)
public final class ObraComando {

    private ObraComando() {
    }

    @SubscribeEvent
    public static void alRegistrar(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("voltaje_plano").requires(s -> s.hasPermission(2))
                .then(Commands.argument("desde", BlockPosArgument.blockPos()).then(Commands.argument("hasta", BlockPosArgument.blockPos())
                        .then(Commands.argument("base", BlockPosArgument.blockPos()).executes(c -> {
                            BlockPos a = BlockPosArgument.getLoadedBlockPos(c, "desde"), b = BlockPosArgument.getLoadedBlockPos(c, "hasta");
                            if (!(c.getSource().getLevel().getBlockEntity(BlockPosArgument.getLoadedBlockPos(c, "base")) instanceof ConstructoraBlockEntity base)) {
                                c.getSource().sendFailure(Component.literal("Ahí no hay una Base constructora"));
                                return 0;
                            }
                            Plano p = Plano.copiar(c.getSource().getLevel(), a, b);
                            if (p.cuantos() == 0) {
                                c.getSource().sendFailure(Component.literal("Ahí no hay nada que copiar"));
                                return 0;
                            }
                            ItemStack s = new ItemStack(VoltajeItems.PLANO_CONSTRUCCION.get());
                            s.set(VoltajeComponents.PLANO.get(), new PlanoItem.Ficha(ArchivoPlano.guardar(c.getSource().getServer(), p), p.tam.getX(), p.tam.getY(), p.tam.getZ(), p.cuantos()));
                            base.meterPlano(s);
                            c.getSource().sendSuccess(() -> Component.literal("Copiados " + p.cuantos() + " bloques"), true);
                            return p.cuantos();
                        })))));
    }
}
