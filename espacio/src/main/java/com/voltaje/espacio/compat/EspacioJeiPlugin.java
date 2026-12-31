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
        info(r, EspacioBlocks.HIELO_EUROPEO.get(), "El suelo de Europa, una luna de Júpiter a la que se llega con el Cohete marciano. La corteza tiene unos 30 bloques, y debajo hay un océano. Un bloque da 1.000 mB de agua en el Generador de oxígeno.");
        info(r, EspacioBlocks.GEISER.get(), "Al lado de las grietas rojizas de Europa. Cada medio minuto revienta y lanza por los aires lo que tenga encima. Se puede coger y poner donde quieras.");
        info(r, EspacioItems.BATISCAFO.get(), "Un submarino para dos, con aire dentro. Aguanta cualquier presión, funde el hielo que tenga delante y dispara arpones eléctricos (clic izquierdo). Saltar sube y correr baja. Se carga en un Poste de carga o encima de una fumarola, y se arregla con lingotes de titanio.");
        info(r, EspacioItems.VISOR.get(), "Con el casco espacial puesto, clic derecho para montarlo en él. Con el traje entero aguantas la presión del fondo del océano de Europa y ves a oscuras debajo del agua. También sirve en la Tierra.");
        info(r, EspacioItems.ARPON.get(), "Dispara arpones que sueltan un calambrazo. Debajo del agua la descarga llega más lejos. Se carga como cualquier objeto eléctrico.");
        info(r, EspacioBlocks.FUMAROLA.get(), "En el fondo del océano de Europa, en grupos. No se puede coger: pon encima un Generador hidrotermal. También carga el batiscafo que se pose en ella.");
        info(r, EspacioBlocks.GENERADOR_HIDROTERMAL.get(), "Encima de una fumarola da 800 FE/t sin gastar nada, si tiene agua pegada (en seco, 200).");
        info(r, EspacioBlocks.NODULO.get(), "En las llanuras de barro del fondo de Europa. Al picarlo suelta hierro, cobre, oro, titanio, litio y a veces wolframio o un diamante.");
        info(r, EspacioItems.CRISTAL_ABISAL.get(), "Sale de la mena de cristal abisal, en la roca del fondo del océano de Europa. Brilla, así que se ve de lejos. Con uno, la Baliza de sónar llama al leviatán.");
        info(r, EspacioBlocks.MENA_CRISTAL.get(), "Solo en Europa: en la roca del fondo del océano y en sus cuevas. Pide un pico de hierro.");
        info(r, EspacioItems.ESENCIA.get(), "La sueltan las medusas y los rapes del océano de Europa. Al comerla respiras debajo del agua un minuto.");
        info(r, EspacioBlocks.BALIZA_SONAR.get(), "Ponla en el océano de Europa, con mar abierto alrededor, y dale un cristal abisal. Al quinto pitido viene el leviatán.");
        info(r, EspacioItems.CORAZON_LEVIATAN.get(), "Lo suelta el leviatán de Europa. Rodeado de sus escamas hace un conducto.");
        info(r, EspacioItems.ESCAMA.get(), "Las suelta el leviatán de Europa.");
        info(r, EspacioItems.TRIDENTE.get(), "Lo suelta el leviatán de Europa. Dentro del agua, clic derecho te lanza hacia donde miras. Fuera, dispara una descarga. No se gasta.");
        info(r, EspacioItems.LINGOTE_BISMUTO.get(), "Se funde el cristal de bismuto en un horno. Con él se hacen las cosas de las ciudades flotantes.");
        info(r, EspacioItems.CRISTAL_BISMUTO.get(), "Sale de la mena de bismuto y de las drusas de colores que crecen en las tierras altas y en los tubos de lava de Venus. Es la moneda de las ciudades flotantes y la plantilla para poner placas térmicas al traje.");
        info(r, EspacioItems.PLACA_TERMICA.get(), "En una mesa de herrería: cristal de bismuto, la pieza del traje espacial y una placa. Con las cuatro piezas térmicas aguantas diez minutos en el llano de Venus, y el ácido de las nubes no les hace nada.");
        info(r, EspacioItems.CAPSULA_FRIO.get(), "Clic derecho para romperla. Enfría tu traje y el de quien tengas al lado, apaga la lava de alrededor, congela a los cangrejos y le abre el pecho al coloso.");
        info(r, EspacioItems.CAPARAZON.get(), "Lo sueltan los cangrejos de escoria de Venus. Cerrados son una piedra: espera a que saquen las pinzas o pégales por detrás.");
        info(r, EspacioItems.AZUFRE.get(), "Lo saca el Condensador de nubes en Venus. Sirve para hacer pólvora y cápsulas de frío.");
        info(r, EspacioItems.PLANCTON.get(), "Flota en las nubes de Venus: a veces lo recoge el Condensador de nubes, y lo compran en las ciudades. Las mantas se amansan con él.");
        info(r, EspacioItems.CORAZON_MAGMA.get(), "Lo suelta el coloso de Venus, que duerme en un círculo de columnas de basalto. Con él se hace un Corazón de ciudad.");
        info(r, EspacioItems.MARTILLO.get(), "Lo suelta el coloso de Venus. Clic derecho para abrir una grieta de fuego de 12 bloques hacia donde miras. No se gasta.");
        info(r, EspacioItems.GLOBO.get(), "Un globo para dos. Saltar sube, correr baja y las teclas de andar lo llevan adonde miras. En Venus, si no tocas nada, sube él solo hasta por encima de las nubes. Se carga como cualquier objeto eléctrico. En la Tierra también vuela; en la Luna no hay aire que lo levante.");
        info(r, EspacioBlocks.CABRESTANTE.get(), "Una grúa con su góndola. Ponlo en un borde con al menos 4 bloques de caída delante. Dentro caben cuatro: saltar la pone en marcha o la para. Baja hasta el suelo, esté a la distancia que esté.");
        info(r, EspacioBlocks.CONDENSADOR.get(), "Al aire libre y por encima de la altura 176 de Venus saca agua, azufre y a veces plancton. En la Tierra, entre las alturas 180 y 210, solo agua.");
        info(r, EspacioBlocks.CORAZON_CIUDAD.get(), "Da aire y buena temperatura en una esfera de hasta 64 bloques, sin paredes y en cualquier planeta. En su pantalla eliges el tamaño: cuanto más grande, más energía.");
        info(r, EspacioBlocks.VEJIGA.get(), "De los jardines que flotan sobre las nubes de Venus. Se puede poner en mitad del aire, y encima se rebota.");
        info(r, EspacioBlocks.ALGA_AEREA.get(), "Cuelga de los jardines flotantes de Venus. Se puede colgar de cualquier techo.");
        info(r, EspacioItems.NAVE_MINERA.get(), "Para uno, con aire dentro. Vuela hacia donde miras (saltar sube, correr baja) y con clic izquierdo pica un túnel de 3x3 que va directo a su bodega de 54 huecos. Su escáner marca los minerales cercanos. Se carga en un Poste de carga y se arregla con lingotes de titanio.");
        info(r, EspacioBlocks.ROCA_ASTEROIDE.get(), "En el cinturón de asteroides, al que se llega con el Cohete marciano (12.000 mB desde la Tierra). Triturada suelta polvo, algo de hierro y, con mucha suerte, platino.");
        info(r, EspacioBlocks.HIERRO_METEORICO.get(), "En los asteroides de metal. Cada bloque da de 2 a 4 de hierro en bruto, y triturado, todavía más.");
        info(r, EspacioBlocks.HIELO_COMETA.get(), "Cubre los asteroides de hielo. Da agua en el Generador de oxígeno y en el Terraformador.");
        info(r, EspacioItems.PLATINO_BRUTO.get(), "Sale de la mena de platino, en los asteroides: sobre todo en los de metal. Pide un pico de hierro.");
        info(r, EspacioBlocks.MENA_PLATINO.get(), "Solo en el cinturón de asteroides, y más en los de metal. Pide un pico de hierro.");
        info(r, EspacioItems.IRIDIO_BRUTO.get(), "Sale de la mena de iridio, en el centro de los asteroides grandes. No se funde en un horno normal: usa un alto horno, o un ventilador de Create que sople a través de lava.");
        info(r, EspacioBlocks.MENA_IRIDIO.get(), "Solo en el cinturón de asteroides: en el centro de las rocas más grandes. Pide un pico de diamante.");
        info(r, EspacioBlocks.TERRAFORMADOR.get(), "Solo funciona en Marte. Ocupa 3x3 y 7 de alto. Con energía, agua (o hielo) y plantas va volviendo verde el suelo hasta 48 bloques a la redonda, con lagos, árboles y animales. Mientras tenga energía (500 FE/t) hay aire en toda la zona. Cada bloque cuesta 6.000 FE, 20 mB de agua y un poco de plantas.");
        info(r, EspacioBlocks.PORTAL.get(), "Une dos sitios de cualquier mundo. Pon uno en cada lado (la receta da dos), con un hueco de 7x7 y un bloque libre delante y detrás. Abrirlo cuesta 5 millones de FE y luego 5.000 FE/t: lo paga el que llama. Se abre desde su pantalla o con redstone. No te pongas delante cuando se abra.");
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
