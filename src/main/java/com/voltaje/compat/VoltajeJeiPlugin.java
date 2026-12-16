package com.voltaje.compat;

import java.util.List;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeItems;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * Integración con JEI (solo se carga si JEI está instalado):
 * - El horno eléctrico sale como máquina en las recetas de fundir.
 * - La trituradora sale en las recetas de triturar y moler de Create.
 * - El generador sale en la lista de combustibles.
 * - Cada bloque y objeto del mod tiene una página de información.
 */
@JeiPlugin
public class VoltajeJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "jei");
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(VoltajeBlocks.HORNO.get()), RecipeTypes.SMELTING);
        registration.addRecipeCatalyst(new ItemStack(VoltajeBlocks.GENERADOR.get()), RecipeTypes.FUELING);
        // Las categorías de Create se identifican por su nombre (create:crushing, create:milling)
        registration.addRecipeCatalyst(new ItemStack(VoltajeBlocks.TRITURADORA.get()),
                RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath("create", "crushing")));
        registration.addRecipeCatalyst(new ItemStack(VoltajeBlocks.TRITURADORA.get()),
                RecipeType.createRecipeHolderType(ResourceLocation.fromNamespaceAndPath("create", "milling")));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        info(registration, VoltajeBlocks.DINAMO.get(), "Convierte la rotación de Create en FE: 1 FE/t por cada RPM. Consume 8 SU por RPM.");
        info(registration, VoltajeBlocks.MOTOR_ELECTRICO.get(), "Gasta FE para generar rotación: 2 FE/t por cada RPM. Aporta 8 SU por RPM. La velocidad se elige en sus laterales.");
        info(registration, VoltajeBlocks.CABLE.get(), "Lleva energía entre máquinas. Hasta 10.000 FE/t por cada entrada.");
        info(registration, VoltajeBlocks.CABLE_ORO.get(), "Cable rápido: hasta 50.000 FE/t por cada entrada. Se une a los demás cables.");
        info(registration, VoltajeBlocks.CABLE_SUPER.get(), "Cable de final de partida: hasta 1.000.000 FE/t por cada entrada.");
        info(registration, VoltajeBlocks.CALENTADOR.get(), "Calienta la cubeta de Create que tenga encima. Calentado: 30 FE/t. Supercalentado: 120 FE/t (clic derecho para cambiar).");
        info(registration, VoltajeBlocks.BATERIA.get(), "Guarda 1.000.000 FE. Entra por cualquier cara y sale por la del borne de cobre. Conserva la energía al romperla.");
        info(registration, VoltajeBlocks.MEDIDOR.get(), "Mide los FE/t que pasan por él. Entra por detrás y sale por la flecha. Da señal a un comparador.");
        info(registration, VoltajeBlocks.HORNO.get(), "Funde como un horno normal, el doble de rápido, gastando 20 FE/t.");
        info(registration, VoltajeBlocks.TESLA.get(), "Lanza rayos a los monstruos cercanos (2.000 FE cada uno) y carga los objetos eléctricos de los jugadores. Con redstone se apaga.");
        info(registration, VoltajeBlocks.PANEL_SOLAR.get(), "Genera 20 FE/t de día, sin lluvia y viendo el cielo.");
        info(registration, VoltajeBlocks.LAMPARA.get(), "Da luz mientras le llega energía. Gasta 2 FE/t.");
        info(registration, VoltajeBlocks.ELECTROIMAN.get(), "Atrae los objetos del suelo a 6 bloques y los mete en el inventario que tenga pegado. Gasta 10 FE/t.");
        info(registration, VoltajeBlocks.TRITURADORA.get(), "Hace las recetas de las ruedas trituradoras de Create con 40 FE/t.");
        info(registration, VoltajeBlocks.GENERADOR.get(), "Quema combustible (carbón, madera, lava...) y genera 40 FE/t mientras arde.");
        info(registration, VoltajeBlocks.ANTENA.get(), "Manda energía sin cables a las antenas receptoras del mismo canal. Clic derecho: cambiar canal. Agachado + clic derecho: emisora/receptora.");
        info(registration, VoltajeBlocks.CARGADOR.get(), "Carga la herramienta eléctrica que pongas en su hueco: 2.000 FE/t.");
        info(registration, VoltajeBlocks.BATERIA_CREATIVA.get(), "Energía infinita, solo para el modo creativo.");
        info(registration, VoltajeItems.BATERIA_PORTATIL.get(), "Guarda 200.000 FE. Clic derecho para activarla: entonces recarga las herramientas eléctricas de tu inventario.");
        info(registration, VoltajeItems.TALADRO.get(), "Pico y pala a la vez, más rápido que uno de diamante. Gasta 50 FE por bloque en vez de desgastarse.");
        info(registration, VoltajeItems.BOBINA_COBRE.get(), "Se hace compactando 3 láminas de cobre en una cubeta con prensa mecánica.");
        info(registration, VoltajeItems.CIRCUITO.get(), "Se hace con montaje secuencial sobre una lámina de latón: redstone, pepita de cobre y prensa, 2 vueltas.");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String text) {
        registration.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(text));
    }
}
