package com.voltaje.espacio.compat;

import java.util.List;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.VoltajeEspacio;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Espacio (solo se carga si JEI está instalado). */
@JeiPlugin
public class EspacioJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeEspacio.rl("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, EspacioItems.COHETE.get(), "Ponlo en una Plataforma de lanzamiento de Voltaje. Se llena solo de su gasolina: caben 12.000 mB, y para salir de la Tierra pide 10.000 (ida y vuelta). Clic derecho para subir (2 plazas) y la tecla de saltar para despegar. Al bajar se mueve con las teclas de andar. Agachado y clic derecho lo guarda.");
        info(r, EspacioItems.COHETE_MARCIANO.get(), "El grande: llega a la Luna y a Marte, con 4 plazas y una bodega de 54 huecos. Caben 40.000 mB de gasolina. Dentro, las teclas de izquierda y derecha eligen el destino, y la de saltar despega. Sale de la Tierra con dos propulsores que se sueltan por el camino; al volver a la plataforma le ponen otros. Agachado y clic derecho abre la bodega, y un golpe lo guarda.");
        info(r, EspacioItems.COHETE_CARGA.get(), "Va solo de una Torre de carga a otra, en el mismo mundo o en otro, con 27 huecos de objetos. Ponlo en una Plataforma de lanzamiento con una torre al lado. De la Tierra a la Luna gasta 2.000 mB, y a Marte 6.000.");
        info(r, EspacioBlocks.TORRE_CARGA.get(), "Ponla pegada a una Plataforma de lanzamiento. Lo que le metas (con tolvas, tubos o a mano) lo carga en el cohete, y lo que llega de fuera se saca igual. En su pantalla se elige a qué otra torre va y cuándo sale. Con una señal de redstone sale enseguida. Usa 200 FE por cada montón.");
        info(r, EspacioItems.WOLFRAMIO_BRUTO.get(), "Sale de la mena de wolframio, que solo está en Marte: sobre todo en los volcanes y en lo hondo. Pide un pico de diamante o de titanio.");
        info(r, EspacioBlocks.MENA_WOLFRAMIO.get(), "Solo en Marte: en los volcanes y por debajo de la altura 60. Pide un pico de diamante o de titanio.");
        info(r, EspacioItems.LINGOTE_WOLFRAMIO.get(), "Blinda el traje espacial en una mesa de herrería: olivino, la pieza y un lingote. La pieza guarda su aire, sus propulsores y sus encantamientos, y protege como la netherita.");
        info(r, EspacioItems.OLIVINO.get(), "Un cristal verde de Marte. Es la plantilla para blindar el traje espacial con wolframio.");
        info(r, EspacioBlocks.HIELO_SECO.get(), "En los polos de Marte. Es dióxido de carbono helado: no da agua. Para el oxígeno busca hielo compacto bajo la arena.");
        info(r, EspacioItems.ROVER.get(), "Un coche de seis ruedas para dos, con aire dentro: no hace falta el traje. El aire dura media hora para uno y se rellena donde lo haya o con una Bombona. Se carga con el sol o en un Poste de carga. Sube escalones de un bloque y la tecla de saltar le da un impulso. Agachado y clic derecho abre el maletero, y un golpe lo guarda con todo.");
        info(r, EspacioItems.PROPULSORES.get(), "Con la mochila espacial puesta, clic derecho para montarlos en ella. Salta dos veces para volar. La mochila se carga como cualquier objeto eléctrico: guarda 400.000 FE y gasta 25 FE/t con poca gravedad y 100 en la Tierra.");
        info(r, EspacioItems.CASCO.get(), "Con las cuatro piezas del traje puestas se respira en la Luna y debajo del agua mientras quede oxígeno en la mochila.");
        info(r, EspacioItems.PECHERA.get(), "Lleva 15 minutos de oxígeno. Se llena con bombonas o donde llegue el aire de un Generador de oxígeno.");
        info(r, EspacioItems.PANTALONES.get(), "Parte del traje espacial: hacen falta las cuatro piezas para respirar en la Luna.");
        info(r, EspacioItems.BOTAS.get(), "Parte del traje espacial: hacen falta las cuatro piezas para respirar en la Luna.");
        info(r, EspacioItems.BOMBONA.get(), "Clic derecho para pasar 10 minutos de oxígeno a la mochila. Vacía se vuelve a llenar llevándola encima donde llegue el aire de un Generador de oxígeno.");
        info(r, EspacioBlocks.GENERADOR_OXIGENO.get(), "Con energía y agua (o hielo) llena de aire el sitio cerrado donde está: 200 bloques cada generador, y si es más grande se ponen varios. Las habitaciones unidas por puertas cuentan juntas. Si se abre al exterior, el aire aguanta 10 segundos. Al aire libre solo hace una burbuja de hasta 6 bloques. Llena los trajes y las bombonas, y deshace los meteoritos que se acercan.");
        info(r, EspacioBlocks.HUERTO.get(), "Clic derecho con semillas, zanahorias o patatas para plantarlas. Con 40 FE/t la planta da aire a 100 bloques de la habitación cerrada, sin agua, y se suma a los generadores. Cuando madura, la cosecha y la vuelve a plantar solo: recógela en su pantalla o con una tolva.");
        info(r, EspacioBlocks.COMPUERTA.get(), "Se pone como un muro, de 2 a 5 bloques de alto y hasta 5 de ancho, y todo junto es una puerta que se abre sola. Dos, una enfrente de otra a 10 bloques como mucho, hacen una esclusa: nunca se abren a la vez y no se escapa el aire. Agachado y clic derecho, sus ajustes.");
        info(r, EspacioBlocks.GENERADOR_GRAVEDAD.get(), "Cambia la gravedad de toda la habitación cerrada donde está, o de 4 a 24 bloques a su alrededor si está al aire libre o eliges Esfera: normal, lunar, cero (saltar sube y agacharse baja) o pesada. Afecta también a los monstruos y a lo que cae.");
        info(r, EspacioBlocks.GENERADOR_HELIO.get(), "Cada cristal de helio-3 da 2.500 FE/t durante un minuto: 3 millones de FE. Guarda 4 millones y los reparte a lo que tenga pegado.");
        info(r, EspacioBlocks.BANDERA.get(), "Para plantarla donde llegues. Con un tinte cambia de color.");
        info(r, EspacioItems.HELIO3.get(), "Sale de los cristales de las geodas turquesa, bajo el suelo de la Luna. Es el combustible del Generador de helio-3.");
        info(r, EspacioBlocks.CRISTAL_HELIO.get(), "Crece en las geodas de roca de helio, entre las alturas 15 y 50 de la Luna.");
        info(r, EspacioItems.TITANIO_BRUTO.get(), "Sale de la mena de titanio, que solo está en la Luna. Hace falta un pico de hierro.");
        info(r, EspacioBlocks.MENA_TITANIO.get(), "Solo en la Luna, por debajo de la altura 70, y más cuanto más abajo. Pide un pico de hierro.");
        info(r, EspacioBlocks.HIELO_LUNAR.get(), "En las cuevas y en el fondo de los cráteres de la Luna. Un bloque da 1.000 mB de agua en el Generador de oxígeno.");
        info(r, EspacioBlocks.METEORITO.get(), "La dejan los meteoritos que caen en la Luna. Al picarla suelta minerales al azar.");
    }

    private static void info(IRecipeRegistration r, ItemLike cosa, String texto) {
        r.addIngredientInfo(List.of(new ItemStack(cosa)), VanillaTypes.ITEM_STACK, Component.literal(texto));
    }
}
