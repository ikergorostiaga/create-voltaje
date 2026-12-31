package com.voltaje.planeta.compat;

import com.voltaje.planeta.PlanetaBlocks;
import com.voltaje.planeta.PlanetaItems;
import com.voltaje.planeta.VoltajePlaneta;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Planeta (solo se carga si JEI está instalado). */
@JeiPlugin
public class PlanetaJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajePlaneta.rl("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, PlanetaBlocks.ESTACION.get(), "Mide el viento y avisa de los desastres antes de que lleguen: qué es, su fuerza, y por dónde viene. 30 FE/t. Hace sonar las sirenas a 64 bloques o menos, y da señal de redstone mientras dura la alerta. "
                + "Los desastres naturales solo pasan cerca de una estación encendida, y se pueden apagar en su pantalla.");
        info(r, PlanetaBlocks.SISMOGRAFO.get(), "Siente los terremotos y las explosiones, y da una señal al comparador según lo fuerte que tiemble. Al lado de una Estación de alertas (a 16 bloques o menos), los terremotos se saben desde mucho más lejos.");
        info(r, PlanetaBlocks.ESTABILIZADOR.get(), "Dentro de su zona, ningún desastre rompe nada: ni tornados, ni grietas, ni olas. Gasta poco en reposo, y seis veces más mientras aguanta uno. Redstone para apagarlo.");
        info(r, PlanetaBlocks.GENERADOR.get(), "Llama a un tornado, a un terremoto o a un tsunami. Cuanto más fuerte, más energía. Se lanza desde su pantalla o con un pulso de redstone. El tsunami necesita mar abierto cerca.");
        info(r, PlanetaBlocks.HORMIGON.get(), "Ningún desastre puede con él: sirve para hacer refugios. También hay escaleras y losas.");
        info(r, PlanetaBlocks.CUMULO.get(), "Crece en las paredes de las grietas que abren los terremotos. Al picarlo suelta cristales sísmicos.");
        info(r, PlanetaItems.CRISTAL.get(), "Sale de los cúmulos sísmicos, en las paredes de las grietas que abren los terremotos. Si no pasa ninguno cerca, se puede provocar uno.");
        info(r, PlanetaBlocks.CAJA.get(), "La deja un tsunami en la orilla cuando se retira. Rómpela para ver lo que trae.");
        info(r, PlanetaItems.SONDA.get(), "Déjala en el suelo, en el camino de un tornado. Cuando lleve unos segundos dentro, manda sus datos. Con un golpe la recoges.");
        info(r, PlanetaItems.DATOS.get(), "Los consigue la Sonda de tornados dentro de un tornado: uno más de lo que marque su fuerza (EF1 da 2, EF5 da 6).");
        info(r, PlanetaItems.TORNADO.get(), "Lánzalo y saldrá un tornado pequeño que persigue a los monstruos durante trece segundos. No rompe bloques.");
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
