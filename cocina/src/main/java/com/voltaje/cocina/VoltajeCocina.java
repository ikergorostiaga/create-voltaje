package com.voltaje.cocina;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.efecto.Efectos;
import com.voltaje.cocina.red.Red;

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
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Cocina. Un mod aparte para cocinar de verdad (cortar, freír, hornear y emplatar platos con efectos) y para llevar un restaurante con sus
 * clientes, su crítico y sus robots. Necesita Create: Voltaje.
 */
@Mod(VoltajeCocina.MOD_ID)
public class VoltajeCocina {

    public static final String MOD_ID = "voltaje_cocina";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("cocina",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_cocina"))
                    .icon(() -> new ItemStack(CocinaItems.PLATOS.get(Plato.HAMBURGUESA).get()))
                    .displayItems((params, sale) -> {
                        sale.accept(CocinaItems.RECETARIO.asStack());
                        for (var b : CocinaBlocks.maquinas())
                            sale.accept(b.asStack());
                        for (ItemEntry<?> i : CocinaItems.utensilios())
                            sale.accept(i.asStack());
                        for (Plato p : Plato.TODOS)
                            sale.accept(p.hecho(3));
                        for (ItemEntry<?> i : CocinaItems.ingredientes())
                            sale.accept(i.asStack());
                        for (var b : CocinaBlocks.muebles())
                            sale.accept(b.asStack());
                    })
                    .build());

    public VoltajeCocina(IEventBus bus, ModContainer contenedor) {
        REGISTRATE.registerEventListeners(bus);
        CocinaBlocks.register();
        CocinaItems.register();
        CocinaBlockEntities.register();
        CocinaRegistro.register(bus);
        Efectos.register(bus);
        bus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.cocina.client.CocinaPartials.init();
        CREATIVE_TABS.register(bus);
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> com.voltaje.cocina.sala.Restaurantes.olvidar());
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
