package com.voltaje.cromo;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.voltaje.cromo.ciber.CiberBlocks;
import com.voltaje.cromo.ciber.CiberItems;
import com.voltaje.cromo.ciber.Programa;
import com.voltaje.cromo.ciber.ProgramaItem;
import com.voltaje.cromo.ciudad.AerococheEntity;
import com.voltaje.cromo.ciudad.CiudadBlocks;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;
import com.voltaje.cromo.red.Red;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Voltaje: Cromo. Un mod aparte para cambiarse el cuerpo por piezas: el sillón de operaciones, los implantes con sus tres calidades y la
 * batería que llevas dentro. Necesita Create: Voltaje (su energía y sus piezas).
 */
@Mod(VoltajeCromo.MOD_ID)
public class VoltajeCromo {

    public static final String MOD_ID = "voltaje_cromo";

    public static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MOD_ID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null);

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_TABS.register("cromo",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.voltaje_cromo"))
                    .icon(() -> ImplanteItem.con(Implante.OJO_TACTICO, Calidad.LEGENDARIO))
                    .displayItems((params, output) -> {
                        output.accept(CromoBlocks.SILLON.asStack());
                        output.accept(CromoItems.INYECTOR.asStack());
                        output.accept(CromoItems.inyectorLleno());
                        output.accept(CromoItems.INHIBIDOR.asStack());
                        output.accept(CromoItems.motoLlena());
                        output.accept(CromoItems.pistolaLlena());
                        output.accept(CromoItems.KATANA.asStack());
                        output.accept(CromoItems.CONTACTO.asStack());
                        output.accept(CromoItems.CONTRATO.asStack());
                        // cada implante, en sus tres calidades
                        for (Implante i : Implante.values())
                            for (Calidad c : Calidad.values())
                                output.accept(ImplanteItem.con(i, c));
                        for (var i : java.util.List.of(CromoItems.LINGOTE_CROMO, CromoItems.PLACA_CROMO, CromoItems.CHASIS, CromoItems.CHIP_NEURAL,
                                CromoItems.FIRMWARE_RARO, CromoItems.FIRMWARE_LEGENDARIO))
                            output.accept(i.asStack());
                        output.accept(CromoBlocks.BLOQUE_CROMO.asStack());
                        // la ciudad
                        output.accept(CiudadItems.TELEFONO.asStack());
                        output.accept(CiudadItems.CREDITO.asStack());
                        for (int i = 0; i < 3; i++)
                            output.accept(CiudadItems.coche(i, new DyeColor[] { DyeColor.MAGENTA, DyeColor.CYAN, DyeColor.ORANGE }[i], AerococheEntity.CAPACIDAD));
                        for (var i : java.util.List.of(CiudadItems.PARAGUAS, CiudadItems.FIDEOS, CiudadItems.REFRESCO, CiudadItems.PAQUETE, CiudadItems.CHIP_DATOS))
                            output.accept(i.asStack());
                        for (var b : CiudadBlocks.LUZ.values())
                            output.accept(b.asStack());
                        for (var b : java.util.List.of(CiudadBlocks.VENTANA_OFICINA, CiudadBlocks.VENTANA_VIVIENDA, CiudadBlocks.VENTANA_NAVE, CiudadBlocks.PANEL, CiudadBlocks.HORMIGON, CiudadBlocks.CHAPA, CiudadBlocks.ACERA,
                                CiudadBlocks.ASFALTO, CiudadBlocks.REJILLA, CiudadBlocks.ANUNCIO, CiudadBlocks.BEBIDAS, CiudadBlocks.CAJERO, CiudadBlocks.ELEVADOR))
                            output.accept(b.asStack());
                        // el ciberespacio
                        output.accept(CiberBlocks.SILLON.asStack());
                        output.accept(CiberItems.cubiertaLlena());
                        output.accept(CiberItems.DISCO.asStack());
                        output.accept(CiberItems.MASCOTA.asStack());
                        for (Programa q : Programa.values())
                            output.accept(ProgramaItem.de(q, Programa.NIVELES - 1));
                        for (var b : CiberBlocks.deCasa())
                            output.accept(b.asStack());
                    })
                    .build());

    public VoltajeCromo(IEventBus modEventBus, ModContainer modContainer) {
        REGISTRATE.registerEventListeners(modEventBus);
        CromoBlocks.register();
        CromoItems.register();
        com.voltaje.cromo.ciudad.CiudadBlocks.register();
        com.voltaje.cromo.ciudad.CiudadItems.register();
        CiberBlocks.register();
        CiberItems.register();
        CromoBlockEntities.register();
        CromoRegistro.register(modEventBus);
        modEventBus.addListener(Red::registrar);
        if (FMLEnvironment.dist.isClient())
            com.voltaje.cromo.client.CromoPartials.init();
        CREATIVE_TABS.register(modEventBus);
    }

    public static ResourceLocation rl(String ruta) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, ruta);
    }
}
