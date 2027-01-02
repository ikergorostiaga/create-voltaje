package com.voltaje.enjambre;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.enjambre.red.Red;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Enjambre. Un mod aparte en el que el jugador es un alien hecho de nanites: cae del cielo, se alimenta de materiales, aprende de ellos y ataca
 * con su propio cuerpo. Necesita Create: Voltaje.
 */
@Mod(VoltajeEnjambre.MOD_ID)
public class VoltajeEnjambre {

    public static final String MOD_ID = "voltaje_enjambre";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("enjambre",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_enjambre"))
                    .icon(() -> new ItemStack(EnjambreItems.SEMILLA.get()))
                    .displayItems((params, sale) -> {
                        sale.accept(EnjambreItems.SEMILLA.asStack());
                        sale.accept(EnjambreItems.NANITES.asStack());
                        sale.accept(EnjambreItems.FEROMONA.asStack());
                        sale.accept(EnjambreItems.MODULO.asStack());
                        sale.accept(EnjambreItems.NUCLEO_REINA.asStack());
                        for (var b : EnjambreBlocks.todos())
                            sale.accept(b.asStack());
                    })
                    .build());

    public VoltajeEnjambre(IEventBus bus, ModContainer contenedor) {
        REGISTRATE.registerEventListeners(bus);
        EnjambreBlocks.register();
        EnjambreItems.register();
        EnjambreBlockEntities.register();
        EnjambreRegistro.register(bus);
        bus.addListener(Red::registrar);
        bus.addListener(EnjambreBlockEntities::capacidades);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.enjambre.client.EnjambrePartials.init();
        CREATIVE_TABS.register(bus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
