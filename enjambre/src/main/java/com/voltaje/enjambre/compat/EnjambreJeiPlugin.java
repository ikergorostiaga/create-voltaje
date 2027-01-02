package com.voltaje.enjambre.compat;

import com.voltaje.enjambre.EnjambreBlocks;
import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.VoltajeEnjambre;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Enjambre en JEI: qué da cada cosa al absorberla y una página de información por objeto (solo se carga si JEI está instalado). */
@JeiPlugin
public class EnjambreJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeEnjambre.rl("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration r) {
        r.addRecipeCategories(new AbsorberCategoria(r.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        r.addRecipeCatalyst(EnjambreItems.SEMILLA.asStack(), AbsorberCategoria.TIPO);
        r.addRecipeCatalyst(EnjambreItems.NANITES.asStack(), AbsorberCategoria.TIPO);
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        r.addRecipes(AbsorberCategoria.TIPO, AbsorberCategoria.todos());
        info(r, EnjambreItems.SEMILLA.get(), "Mantén pulsado el clic derecho y te conviertes en un enjambre de nanites. Úsala otra vez para volver a ser humano: lo aprendido no se olvida. No se gasta.");
        for (com.voltaje.enjambre.base.Edificio e : com.voltaje.enjambre.base.Edificio.TODOS)
            if (!e.obra())
                info(r, e.bloque(), e.cuenta().getString() + ". Se compra en la pantalla del nido, en la pestaña Edificios (nido de nivel " + e.nivel + (e.suelto() ? "). Se coloca donde quieras, cerca del nido." : "), y se planta sobre el manto."));
        info(r, EnjambreBlocks.BROTE.get(), "Lo planta la otra colmena cerca de tu nido después de cada ataque. Tiñe el suelo de rojo y suelta crías. Al arrancarlo da nanites y algo bueno");
        info(r, EnjambreBlocks.CORAZON.get(), "Late en medio de la otra colmena, y de él sale su reina. Cuando ella cae se apaga: haz clic derecho y la colmena pasa a ser tuya. Cada minuto manda mineral, masa y energía a tu nido");
        info(r, EnjambreItems.FEROMONA.get(), "El rastro que siguen las hormigas del Hormiguero. Clic derecho en el cofre o la máquina de donde cogen, y otro clic en donde lo dejan. El Hormiguero también te da una con su botón.");
        info(r, EnjambreItems.NANITES.get(), "Un puñado de nanites dormidas. Sirven para hacer Aleación viva y la Semilla. Si eres un enjambre, mantén la R para absorberlas.");
        info(r, EnjambreBlocks.ALEACION.get(), "El metal de la nave. Aparece en el cráter donde cae la cápsula. Al absorberlo se aprende la materia Aleación, con la que empieza el árbol de evolución.");
        info(r, EnjambreBlocks.CAPSULA.get(), "La cápsula en la que llega el alien. Guarda hasta 200 de masa: con la mano vacía se coge. Si le llega energía por cable, fabrica 1 de masa por cada 1.000 FE.");
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
