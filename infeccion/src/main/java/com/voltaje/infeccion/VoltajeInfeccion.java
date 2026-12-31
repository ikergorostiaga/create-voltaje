package com.voltaje.infeccion;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.red.Red;
import com.voltaje.item.ObjetoConEnergia;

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
 * Voltaje: Infección. Un mod aparte con una infección mutante que se come el terreno, contagia a los animales, a la gente y al jugador, y las
 * máquinas para estudiarla y fabricar la cura. Necesita Create: Voltaje.
 */
@Mod(VoltajeInfeccion.MOD_ID)
public class VoltajeInfeccion {

    public static final String MOD_ID = "voltaje_infeccion";

    public static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID).defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("infeccion",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_infeccion"))
                    .icon(InfeccionItems.CURA::asStack)
                    .displayItems((params, output) -> {
                        for (var b : java.util.List.of(InfeccionBlocks.MICROSCOPIO, InfeccionBlocks.CENTRIFUGADORA, InfeccionBlocks.BIORREACTOR, InfeccionBlocks.DIFUSOR, InfeccionBlocks.ARCO))
                            output.accept(b.asStack());
                        output.accept(InfeccionItems.HISOPO.asStack());
                        for (Cepa c : Cepa.values())
                            output.accept(MuestraItem.de(c, 1));
                        for (var i : java.util.List.of(InfeccionItems.ANTICUERPOS, InfeccionItems.FORMULA, InfeccionItems.ANTIVIRAL, InfeccionItems.CURA, InfeccionItems.VACUNA, InfeccionItems.CONCENTRADA,
                                InfeccionItems.GRANADA, InfeccionItems.MASCARA))
                            output.accept(i.asStack());
                        for (var i : java.util.List.of(InfeccionItems.PULVERIZADOR, InfeccionItems.ESCANER)) {
                            output.accept(i.asStack());
                            output.accept(llena(i.asStack()));
                        }
                        for (var i : java.util.List.of(InfeccionItems.BRAZO, InfeccionItems.VIAL, InfeccionItems.TEJIDO, InfeccionItems.BOLA_ESPORAS, InfeccionItems.MASA, InfeccionItems.CORAZON_CERO))
                            output.accept(i.asStack());
                        for (var b : java.util.List.of(InfeccionBlocks.PARED, InfeccionBlocks.SUELO, InfeccionBlocks.LUZ, InfeccionBlocks.CRISTAL, InfeccionBlocks.PANTALLA, InfeccionBlocks.CARTEL, InfeccionBlocks.CONSOLA,
                                InfeccionBlocks.BIOMASA, InfeccionBlocks.MADERA, InfeccionBlocks.MEMBRANA, InfeccionBlocks.VENAS, InfeccionBlocks.TENTACULO, InfeccionBlocks.PUSTULA, InfeccionBlocks.SACO))
                            output.accept(b.asStack());
                        for (var i : java.util.List.of(InfeccionItems.HUEVO_INFECTADO, InfeccionItems.HUEVO_BESTIA, InfeccionItems.HUEVO_TREPADOR, InfeccionItems.HUEVO_HINCHADO, InfeccionItems.HUEVO_MUTANTE,
                                InfeccionItems.HUEVO_CERO))
                            output.accept(i.asStack());
                    })
                    .build());

    public VoltajeInfeccion(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        InfeccionBlocks.register();
        InfeccionItems.register();
        InfeccionBlockEntities.register();
        InfeccionRegistro.register(modEventBus);
        Focos.reglas();
        modEventBus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.infeccion.client.InfeccionPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }

    private static ItemStack llena(ItemStack s) {
        ObjetoConEnergia.setEnergia(s, ((ObjetoConEnergia) s.getItem()).getCapacidad());
        return s;
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
