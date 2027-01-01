package com.voltaje.heroe;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import com.voltaje.heroe.red.Red;
import com.voltaje.heroe.traje.Modelo;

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
 * Voltaje: Héroe. Un mod aparte con trajes de superhéroe que se montan pieza a pieza, vuelan y disparan rayos por las manos, y con emergencias y
 * villanos para usarlos. Necesita Create: Voltaje.
 */
@Mod(VoltajeHeroe.MOD_ID)
public class VoltajeHeroe {

    public static final String MOD_ID = "voltaje_heroe";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("heroe",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_heroe"))
                    .icon(() -> new ItemStack(HeroeItems.TRAJES.get(Modelo.CLASICO).get()))
                    .displayItems((params, sale) -> {
                        for (Modelo m : Modelo.TODOS)
                            sale.accept(HeroeItems.TRAJES.get(m).get().lleno());
                        sale.accept(HeroeItems.BRAZALETE.asStack());
                        for (var b : HeroeBlocks.todos())
                            sale.accept(b.asStack());
                        for (ItemEntry<?> i : HeroeItems.MODULOS.values())
                            sale.accept(i.asStack());
                        for (ItemEntry<?> i : HeroeItems.piezas())
                            sale.accept(i.asStack());
                    })
                    .build());

    public VoltajeHeroe(IEventBus bus, ModContainer contenedor) {
        REGISTRATE.registerEventListeners(bus);
        HeroeBlocks.register();
        HeroeItems.register();
        HeroeBlockEntities.register();
        HeroeRegistro.register(bus);
        bus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.heroe.client.HeroePartials.init();
        CREATIVE_TABS.register(bus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
