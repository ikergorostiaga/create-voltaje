package com.voltaje.infeccion.compat;

import com.voltaje.infeccion.InfeccionBlocks;
import com.voltaje.infeccion.InfeccionItems;
import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.cura.ArcoBlockEntity;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Infección (solo se carga si JEI está instalado). */
@JeiPlugin
public class InfeccionJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeInfeccion.rl("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, InfeccionItems.HISOPO.get(), "Clic derecho en un infectado vivo: sale una muestra de su cepa.");
        info(r, InfeccionItems.MUESTRA.get(), "Se saca con el Kit de muestras. En el Microscopio sirve para aislar la cepa, y en la Centrifugadora da 2 anticuerpos.");
        info(r, InfeccionItems.TEJIDO.get(), "Lo sueltan los infectados al morir, y la biomasa al romperla.");
        info(r, InfeccionItems.BOLA_ESPORAS.get(), "Sale de las pústulas y de los sacos al romperlos. Ponte la máscara de gas.");
        info(r, InfeccionItems.MASA.get(), "La suelta el Mutante, que sale en los focos de la tercera etapa en adelante. El Paciente Cero suelta más.");
        info(r, InfeccionItems.CORAZON_CERO.get(), "Lo suelta el Paciente Cero. Sale de un corazón de la tercera etapa o más al ponerle una Cura concentrada.");
        info(r, InfeccionItems.ANTICUERPOS.get(), "Centrifugadora: 1 muestra de cualquier cepa da 2 anticuerpos.");
        info(r, InfeccionItems.FORMULA.get(), "La imprime el Microscopio cuando tiene aisladas las cuatro cepas: humana, animal, trepadora y de esporas. Se pone en el Biorreactor y no se gasta.");
        info(r, InfeccionItems.ANTIVIRAL.get(), "Biorreactor (sin fórmula): 1 anticuerpo, 1 frasco de cristal y 1 azúcar dan 2. Baja la infección 30 puntos y la para cinco minutos.");
        info(r, InfeccionItems.CURA.get(), "Biorreactor (con la fórmula): 3 anticuerpos, 3 frascos de cristal y 1 manzana dorada dan 3. Te cura del todo, y a un infectado lo devuelve a lo que era. También la usan el Difusor y el Pulverizador.");
        info(r, InfeccionItems.VACUNA.get(), "Biorreactor (con la fórmula): 4 anticuerpos, 1 frasco de cristal y 1 zanahoria dorada. No te puedes contagiar en tres días. Hay que estar sano, o por debajo del 40 %.");
        info(r, InfeccionItems.CONCENTRADA.get(), "Biorreactor (con la fórmula): 4 curas, 1 masa mutante y 1 diamante. Es lo único que mata a un Corazón mutante.");
        info(r, InfeccionBlocks.MICROSCOPIO.get(), "Pon una muestra y dale a Mirar: hay que cazar todos los virus con el ratón antes de que se acabe el tiempo. Con las cuatro cepas aisladas imprime la fórmula de la cura.");
        info(r, InfeccionBlocks.CENTRIFUGADORA.get(), "Separa los anticuerpos de las muestras. 60 FE/t, 8 segundos cada una.");
        info(r, InfeccionBlocks.BIORREACTOR.get(), "Hace antivirales, curas, vacunas y curas concentradas. Se elige en su pantalla. 120 FE/t.");
        info(r, InfeccionBlocks.DIFUSOR.get(), "Echa niebla de cura hasta 40 bloques: limpia el terreno, cura a los enfermos y a los infectados. Una cura dura cinco minutos. Cuanto más lejos llega, más energía gasta.");
        info(r, InfeccionBlocks.ARCO.get(), "Al pasar por debajo te quita la infección, si no llega al " + ArcoBlockEntity.HASTA + " %, y las esporas. Solo gasta cuando pasa alguien.");
        info(r, InfeccionItems.PULVERIZADOR.get(), "Echa un chorro de cura que limpia el suelo y cura a los infectados. Necesita energía, y coge las curas de tu inventario: cada una da veinte segundos.");
        info(r, InfeccionItems.GRANADA.get(), "Donde cae deja una nube de cura de 5 bloques.");
        info(r, InfeccionItems.MASCARA.get(), "Las esporas no te hacen nada. El filtro se gasta y se arregla con carbón en un yunque.");
        info(r, InfeccionItems.ESCANER.get(), "En la mano, señala el corazón más cercano y dice en qué etapa va y lo enfermo que está quien tengas delante.");
        info(r, InfeccionItems.VIAL.get(), "Agáchate y clic derecho en el suelo: planta un Corazón mutante y empieza una infección. No lo hagas cerca de tu casa.");
        info(r, InfeccionItems.BRAZO.get(), "Clic derecho: latigazo que engancha. Agachado: puñetazo en el suelo. Da hambre.");
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
