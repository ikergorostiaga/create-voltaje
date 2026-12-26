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

    /** El libro de misiones abre las recetas al pulsar en un objeto. */
    @Override
    public void onRuntimeAvailable(mezz.jei.api.runtime.IJeiRuntime runtime) {
        com.voltaje.client.CampanaCliente.receta = s -> runtime.getRecipesGui().show(runtime.getJeiHelpers().getFocusFactory()
                .createFocus(mezz.jei.api.recipe.RecipeIngredientRole.OUTPUT, VanillaTypes.ITEM_STACK, s));
    }

    @Override
    public void onRuntimeUnavailable() {
        com.voltaje.client.CampanaCliente.receta = null;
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
        info(registration, VoltajeBlocks.BATERIA.get(), "Guarda 1.000.000 FE. Entra por cualquier cara y sale por la del borne de cobre. Agachado + clic derecho (o el botón Caras de su pantalla): elegir la cara de salida. Conserva la energía al romperla.");
        info(registration, VoltajeBlocks.MEDIDOR.get(), "Mide los FE/t que pasan por él. Entra por detrás y sale por la flecha. Clic derecho con la mano vacía: elegir por dónde entra y sale. Da señal a un comparador.");
        info(registration, VoltajeBlocks.HORNO.get(), "Funde como un horno normal, el doble de rápido, gastando 20 FE/t.");
        info(registration, VoltajeBlocks.TESLA.get(), "Lanza rayos a los monstruos cercanos (2.000 FE cada uno) y carga los objetos eléctricos de los jugadores. Con redstone se apaga.");
        info(registration, VoltajeBlocks.PANEL_SOLAR.get(), "Genera 20 FE/t de día, sin lluvia y viendo el cielo.");
        info(registration, VoltajeBlocks.LAMPARA.get(), "Da luz mientras le llega energía. Gasta 2 FE/t.");
        info(registration, VoltajeBlocks.ELECTROIMAN.get(), "Atrae hacia él a los animales y monstruos que haya a 6 bloques, para juntarlos en un corral o llevarlos al matadero. Clic derecho: atraer a todos, solo animales o solo monstruos. No afecta a jugadores ni mascotas. Gasta 10 FE/t; con redstone se apaga.");
        info(registration, VoltajeBlocks.TRITURADORA.get(), "Hace las recetas de las ruedas trituradoras de Create con 40 FE/t.");
        info(registration, VoltajeBlocks.GENERADOR.get(), "Quema combustible (carbón, madera, lava...) y genera 40 FE/t mientras arde.");
        info(registration, VoltajeBlocks.ANTENA.get(), "Manda energía sin cables a las antenas receptoras del mismo canal. Clic derecho: cambiar canal. Agachado + clic derecho: emisora/receptora.");
        info(registration, VoltajeBlocks.CARGADOR.get(), "Carga la herramienta eléctrica que pongas en su hueco: 2.000 FE/t.");
        info(registration, VoltajeBlocks.BATERIA_CREATIVA.get(), "Energía infinita, solo para el modo creativo.");
        info(registration, VoltajeItems.BATERIA_PORTATIL.get(), "Guarda 200.000 FE. Clic derecho para activarla: entonces recarga las herramientas eléctricas de tu inventario.");
        info(registration, VoltajeItems.TALADRO.get(), "Pico y pala a la vez, más rápido que uno de diamante. Gasta 50 FE por bloque en vez de desgastarse.");
        info(registration, VoltajeItems.BOBINA_COBRE.get(), "Se hace compactando 3 láminas de cobre en una cubeta con prensa mecánica.");
        info(registration, VoltajeBlocks.MOTOR_POTENTE.get(), "Motor eléctrico de segundo nivel: aporta 32 SU por RPM (4 veces más) y gasta 6 FE/t por cada RPM. La velocidad se elige en sus laterales.");
        info(registration, VoltajeBlocks.BOMBA.get(), "Mueve fluidos por las tuberías de Create como una bomba mecánica a 128 RPM, sin rotación. Gasta 60 FE/t. Clic derecho con la mano vacía: elegir por dónde aspira y por dónde empuja. Con redstone se para.");
        info(registration, VoltajeBlocks.PARARRAYOS.get(), "Con un pararrayos normal encima, cada rayo le da 500.000 FE. En las tormentas atrae rayos él solo si ve el cielo. Guarda 2.000.000 FE.");
        info(registration, VoltajeBlocks.GEOTERMICO.get(), "Genera energía con la lava que lo toca: 15 FE/t por cada fuente de lava pegada. La lava que corre y el magma dan menos.");
        info(registration, VoltajeBlocks.VALLA.get(), "Valla que da descargas a los monstruos que la tocan (200 FE cada una). La energía pasa de un tramo a otro. A los jugadores no les hace daño.");
        info(registration, VoltajeItems.JETPACK.get(), "Póntelo en el pecho y podrás volar como en creativo mientras tenga carga (25 FE/t volando). Se recarga en el Cargador o con la batería portátil.");
        info(registration, VoltajeItems.MOTOSIERRA.get(), "Hacha eléctrica: tala el árbol entero de un golpe (agáchate para cortar solo un tronco). Gasta 50 FE por bloque.");
        info(registration, VoltajeBlocks.COSECHADORA.get(), "Recoge los cultivos maduros en 9x9 a su alrededor y los vuelve a plantar. Lo recogido va al inventario pegado. 100 FE por planta. Con redstone se para.");
        info(registration, VoltajeBlocks.ACELERADOR.get(), "Hace crecer mucho más rápido los cultivos, brotes, caña, cactus y verrugas que tiene en 9x9. Gasta 40 FE/t.");
        info(registration, VoltajeBlocks.CRIADORA.get(), "Mete comida de animales en ella: da de comer a parejas cercanas (9x9) para que críen. 200 FE por animal. Se para con 16 animales o más.");
        info(registration, VoltajeBlocks.ESQUILADORA.get(), "Esquila las ovejas cercanas, ordeña vacas si le metes cubos vacíos y recoge lana y huevos del suelo. 150 FE cada vez.");
        info(registration, VoltajeBlocks.TALADORA.get(), "Planta los brotes que le metas (uno cada 3 bloques, en 9x9) y tala los árboles enteros cuando crecen. 40 FE por bloque.");
        info(registration, VoltajeBlocks.EXCAVADORA.get(), "Cava todo lo que tiene debajo en 9x9, capa a capa, hasta abajo del todo. Lo que saca va al inventario pegado. 200 FE por bloque. Con redstone se para.");
        info(registration, VoltajeBlocks.TUBO_COBRE.get(), "Mueve 8 objetos por segundo de un inventario a otro. Clic derecho con la mano vacía: elegir qué hace cada cara (meter, sacar o nada).");
        info(registration, VoltajeBlocks.TUBO_ORO.get(), "Tubo rápido: mueve 32 objetos cada medio segundo. Clic derecho con la mano vacía: elegir qué hace cada cara.");
        info(registration, VoltajeBlocks.TUBO_SUPER.get(), "Tubo de final de partida: mueve 64 objetos cada 2 ticks. Clic derecho con la mano vacía: elegir qué hace cada cara.");
        info(registration, VoltajeBlocks.TUBO_FILTRO.get(), "Tubo que solo deja pasar lo que diga su filtro de Create. Clic derecho: poner el filtro. Agachado + clic derecho: elegir las caras.");
        info(registration, VoltajeBlocks.ANTENA_OBJETOS.get(), "Manda objetos sin tubos a las antenas receptoras del mismo canal (10 FE por objeto). Clic derecho: canal. Agachado + clic derecho: emisora/receptora.");
        info(registration, VoltajeBlocks.MOLINO.get(), "Genera energía con el viento: más cuanto más alto (nada bajo Y=64, máximo 60 FE/t desde Y=160) y con más aire libre alrededor. Con lluvia genera más.");
        info(registration, VoltajeBlocks.CARGADOR_CHUNKS.get(), "Mantiene cargados los chunks de su alrededor aunque no haya nadie cerca. Clic derecho con la mano vacía: tamaño (su chunk, 3x3 o 5x5). Gasta 10 FE/t por chunk. Con redstone se apaga.");
        info(registration, VoltajeBlocks.ENRIQUECEDORA.get(), "Lava los minerales: cada bloque de mineral da 3 lingotes y cada mineral en bruto da 2. Los lingotes van al inventario pegado. Gasta 60 FE/t.");
        info(registration, VoltajeBlocks.CARGADOR_INALAMBRICO.get(), "Carga las cosas eléctricas que llevan encima los jugadores a 16 bloques o menos: hasta 1.000 FE/t a cada una.");
        info(registration, VoltajeBlocks.AUTOCRAFTEO.get(), "Fabrica solo cualquier receta de mesa de crafteo. Pon la receta a la izquierda de su pantalla (uno de cada, no se gastan) y los ingredientes a la derecha (también con tubos o embudos). 200 FE por crafteo.");
        info(registration, VoltajeBlocks.ALMACEN.get(), "Guarda hasta 64 objetos distintos con 32.768 de cada uno. Pantalla con buscador: clic para coger un montón, clic derecho para coger uno, mayúsculas + clic para mandarlo al inventario. Al romperlo conserva todo. Necesita 5 FE/t.");
        info(registration, VoltajeBlocks.MATADERO.get(), "Golpea a los monstruos que tiene encima (5x5) como un jugador: sueltan todo y dan experiencia. Recoge lo que sueltan y guarda la experiencia (clic derecho para cogerla). 300 FE por golpe.");
        info(registration, VoltajeBlocks.ELECTROLIZADOR.get(), "Convierte agua en hidrógeno con 100 FE/t. El agua entra por tuberías o la coge de una fuente de agua pegada. El hidrógeno sale solo a lo que tenga al lado (generador de hidrógeno, tuberías o tanques).");
        info(registration, VoltajeBlocks.GENERADOR_HIDROGENO.get(), "Quema hidrógeno y genera 120 FE/t. Ponlo pegado a un electrolizador o llévale el hidrógeno por tuberías de Create.");
        info(registration, VoltajeBlocks.TELETRANSPORTADOR.get(), "Clic derecho: viajar al siguiente teletransportador del mismo canal. Agachado + clic derecho: cambiar de canal (16). 5.000 FE + 20 FE por bloque; a otra dimensión 100.000 FE.");
        info(registration, VoltajeBlocks.BATERIA_LITIO.get(), "Batería grande: guarda 10.000.000 FE y mueve hasta 100.000 FE/t. Funciona igual que la batería normal.");
        info(registration, VoltajeBlocks.MINERAL_LITIO.get(), "Sale bajo tierra entre Y=-48 e Y=48. Da litio en bruto (más con fortuna). La enriquecedora saca 3 lingotes de cada bloque.");
        info(registration, VoltajeBlocks.MINERAL_LITIO_PROFUNDO.get(), "Sale bajo tierra entre Y=-48 e Y=48. Da litio en bruto (más con fortuna). La enriquecedora saca 3 lingotes de cada bloque.");
        info(registration, VoltajeItems.CASCO_ELECTRICO.get(), "Te da visión nocturna mientras tenga carga (2 FE/t).");
        info(registration, VoltajeItems.PANTALONES_ELECTRICOS.get(), "Corres mucho más rápido y subes bloques enteros sin saltar mientras tengan carga (5 FE/t andando).");
        info(registration, VoltajeItems.BOTAS_ELECTRICAS.get(), "Anulan el daño de caída gastando 500 FE por cada punto de daño evitado.");
        info(registration, VoltajeItems.LANZARRAYOS.get(), "Clic derecho: dispara un rayo eléctrico a lo que apuntes (hasta 24 bloques, 5 corazones de daño). 1.000 FE por disparo. Se recarga en el Cargador.");
        info(registration, VoltajeItems.LINGOTE_LITIO.get(), "Se funde del litio en bruto o del mineral de litio. Sirve para la batería de litio, la armadura eléctrica, el lanzarrayos y el teletransportador.");
        info(registration, VoltajeItems.CIRCUITO.get(), "Se hace con montaje secuencial sobre una lámina de latón: redstone, pepita de cobre y prensa, 2 vueltas.");
        // v0.11
        for (var m : List.of(VoltajeItems.MEJORA_VELOCIDAD.get(), VoltajeItems.MEJORA_AREA.get(), VoltajeItems.MEJORA_EFICIENCIA.get()))
            info(registration, m, "Clic derecho con ella en una máquina para ponerla (hasta 4 de cada tipo). Velocidad: trabaja una vez más por tick. Área: más zona de trabajo. Eficiencia: un 20% menos de energía cada una. Al romper la máquina se recuperan.");
        info(registration, VoltajeBlocks.RAIL_ASCENSOR.get(), "Ponlo en una pared, de abajo arriba. El Motor de ascensor sube y baja pegado a él, con la cabina que le pegues con Pegamento de Create.");
        info(registration, VoltajeBlocks.MOTOR_ASCENSOR.get(), "Va delante del raíl. Todo lo que le pegues con Pegamento de Create viaja con él. Cada viaje gasta 500 FE + 50 FE por bloque; se carga por cable mientras está parado.");
        info(registration, VoltajeBlocks.SENSOR_PISO.get(), "Un piso del ascensor: ponlo al lado del raíl, a la altura a la que debe parar el motor. Un botón o señal de redstone (o clic derecho) llama al ascensor. Da señal mientras el ascensor está en ese piso.");
        info(registration, VoltajeBlocks.BOTONERA.get(), "Ponla en la cabina del ascensor. Clic derecho: subir un piso. Agachado + clic derecho: bajar uno. Funciona también con el ascensor en marcha.");
        info(registration, VoltajeBlocks.REACTOR_CONTROLADOR.get(), "Cubo hueco de 3x3x3 de carcasa (o cristal) del reactor con el controlador en el centro de una cara. Se enciende con 1.000.000 FE y luego quema 20 mB/t de hidrógeno dando 4.000 FE/t por todos sus lados. Sin hidrógeno o con redstone se apaga.");
        info(registration, VoltajeBlocks.REACTOR_CARCASA.get(), "Para montar el reactor de fusión. Por la carcasa le entran el hidrógeno y la energía de la chispa.");
        info(registration, VoltajeBlocks.REACTOR_CRISTAL.get(), "Como la carcasa del reactor, pero deja ver el plasma de dentro.");
        info(registration, VoltajeBlocks.INVERNADERO.get(), "Pon semillas, brotes o plantas en sus 3 huecos: sin gastarlas, cada 30 segundos da su cosecha. 40 FE/t.");
        info(registration, VoltajeBlocks.RECICLADOR.get(), "Se come cualquier objeto y a veces saca chatarra (50%). 9 de chatarra = caja de chatarra, que da un material al azar. 20 FE/t.");
        info(registration, VoltajeBlocks.ESCUDO.get(), "No deja que aparezcan monstruos a 16 bloques y echa a los que entran. 50 FE/t encendido y 50 FE por empujón. Acepta mejoras de área y eficiencia.");
        info(registration, VoltajeBlocks.TERMINAL.get(), "Pégalo a un cable: clic derecho enseña las baterías de esa red, cuánta energía entra y sale y cuánto falta para llenarse o vaciarse.");
        info(registration, VoltajeItems.ESPADA_ELECTRICA.get(), "Con carga, cada golpe hace 5 de daño extra y la descarga salta a los monstruos de alrededor. 100 FE por golpe; no se desgasta.");
        info(registration, VoltajeItems.RADAR.get(), "Clic derecho: marca las menas a 16 bloques durante 10 segundos (se ven a través de la piedra) y dice cuáles hay. 500 FE por uso.");
        info(registration, VoltajeItems.IMAN.get(), "Clic derecho para encenderlo: atrae los objetos y la experiencia a 8 bloques. 5 FE por objeto.");
        info(registration, VoltajeItems.CHATARRA.get(), "Sale del reciclador. Con 9 se fabrica una caja de chatarra.");
        info(registration, VoltajeItems.CAJA_CHATARRA.get(), "Clic derecho para abrirla: da un material al azar (hierro, cobre, zinc, oro, redstone... y a veces diamante o netherita).");
        // v0.12
        info(registration, VoltajeBlocks.HORNO_ARCO.get(), "Hueco de arriba: lingote de hierro. Hueco de abajo: carbón o carbón vegetal. Cada pareja da un lingote de acero en 10 segundos gastando 80 FE/t.");
        info(registration, VoltajeItems.LINGOTE_ACERO.get(), "Se hace en el Horno de arco con un lingote de hierro y un carbón. Sirve para la torreta, el replicador, los drones, la multiherramienta y el gancho.");
        info(registration, VoltajeBlocks.RELE.get(), "Va en medio de un cable: entra por detrás y sale por delante. Solo deja pasar la energía mientras le llega una señal de redstone.");
        info(registration, VoltajeBlocks.DISYUNTOR.get(), "Va en medio de un cable. Deja pasar hasta un límite (clic derecho para cambiarlo, de 100 a 1.000.000 FE/t). Si se le pide más durante 2 segundos, salta; clic derecho para rearmarlo.");
        info(registration, VoltajeBlocks.TORRETA.get(), "Dispara un láser a los monstruos que ve a 16 bloques: 400 FE y 3 corazones por disparo. No ataca a jugadores ni animales. Con redstone se apaga.");
        info(registration, VoltajeBlocks.CONGELADOR.get(), "Con agua (fuente pegada o tuberías) hace hielo. En su hueco congela: hielo → compacto → azul, cubo de agua → nieve en polvo, bola de nieve → bloque de nieve, cubo de lava → obsidiana. 30 FE/t.");
        info(registration, VoltajeBlocks.REPLICADOR.get(), "Copia el objeto del hueco de muestra sin gastarlo. 500.000 FE por copia (poco comunes x4, raros x10, épicos x40). Lo creativo no se copia.");
        info(registration, VoltajeBlocks.PLATAFORMA_DRONES.get(), "Emisora (roja): coge lo del cofre pegado y lo manda en dron a una receptora (verde) del mismo canal, hasta 256 bloques. Clic derecho: canal. Agachado + clic derecho: emisora/receptora. 200 FE + 10 FE por bloque.");
        info(registration, VoltajeItems.DRON.get(), "Pieza para fabricar la Plataforma de drones. Cada plataforma emisora ya trae su dron: sale solo, lleva un montón de objetos a la receptora y vuelve.");
        info(registration, VoltajeItems.MULTIHERRAMIENTA.get(), "Pico, hacha, pala y azada en una. 50 FE por bloque. Agachado + clic derecho al aire: modo 3x3. Clic derecho en un bloque: descorteza, ara o hace caminos.");
        info(registration, VoltajeItems.GANCHO.get(), "Mantén clic derecho apuntando a un bloque (hasta 32 bloques): te lleva hasta allí. 20 FE/t mientras tira. Al soltar no te haces daño de caída.");
        for (var neon : VoltajeBlocks.NEON.values())
            info(registration, neon.get(), "Se enciende con energía (1 FE/t) y se la pasa a los tubos de neón pegados. Se puede teñir de otro color en la mesa de trabajo.");
        // v0.13
        info(registration, VoltajeBlocks.TORRE.get(), "Lleva energía por el aire. Con la Bobina de cable: clic derecho en una torre y luego en otra (hasta 32 bloques y 6 cables por torre). Lo que entra en una torre sale por las demás de la línea. Agachado + clic derecho con la mano vacía: quita sus cables.");
        info(registration, VoltajeBlocks.CELOSIA.get(), "Poste de acero para subir las torres. También conduce la energía como un cable (100.000 FE/t).");
        info(registration, VoltajeItems.BOBINA_ALTA_TENSION.get(), "Clic derecho en una torre y luego en otra para tender un cable entre las dos (se gasta una bobina). Agachado + clic derecho al aire: olvida la primera torre.");
        info(registration, VoltajeBlocks.TURBINA.get(), "Genera energía con el agua que se mueve a su lado: 8 FE/t por cada lado con agua corriendo y 24 FE/t con agua cayendo. Las fuentes quietas no cuentan.");
        info(registration, VoltajeItems.PATINETE.get(), "Clic derecho en el suelo para ponerlo y otra vez para subirte. W/S acelera y frena, giras con el ratón. Agachado + clic derecho (o pegarle) lo recoge con su carga. Se carga en el Cargador.");
        info(registration, VoltajeItems.ROBOT.get(), "Te sigue, pelea contra los monstruos (menos creepers) y recoge los objetos del suelo. Clic derecho: quieto/seguir. Agachado + clic derecho: te da lo que ha recogido. Se recarga solo encima o al lado de una batería, o con un objeto con energía.");
        info(registration, VoltajeBlocks.ENCANTADORA.get(), "Elige el encantamiento exacto: pon el objeto (o un libro) y lapislázuli, elige con las flechas y pulsa Encantar. 60.000 FE y 1 lapislázuli por nivel, sin gastar experiencia.");
        info(registration, VoltajeItems.JAULA.get(), "Clic derecho en un bicho para meterlo dentro, y clic derecho en el suelo para soltarlo. Los jefes no se pueden atrapar. Llena, va en la Clonadora.");
        info(registration, VoltajeBlocks.CLONADORA.get(), "Con una Jaula de captura llena crea una copia del bicho cada 20 segundos (40.000 FE). Para si ya hay 6 iguales cerca. Con redstone se apaga.");
        info(registration, VoltajeBlocks.CLIMA.get(), "Clic derecho: elige despejar, lluvia, tormenta, hacer de día o de noche. Agachado + clic derecho o una señal de redstone lo hace. El tiempo cuesta 500.000 FE y la hora 1.000.000 FE.");
        info(registration, VoltajeBlocks.SENSOR.get(), "Da señal de redstone cuando algo se mueve delante (hasta 6 bloques). Clic derecho: detecta todo, jugadores, monstruos o animales. Gasta 1 FE/t.");
        info(registration, VoltajeBlocks.SIRENA.get(), "Suena y se ilumina mientras le llega redstone. Gasta 5 FE/t mientras suena.");
        info(registration, VoltajeBlocks.PUERTA.get(), "Se abre sola cuando un jugador se acerca y se cierra al irse. También se abre con redstone. No gasta energía.");
        info(registration, VoltajeBlocks.PANEL_AVANZADO.get(), "80 FE/t a pleno sol (cuatro veces el panel normal). Suelta la energía por abajo y por los lados.");
        info(registration, VoltajeBlocks.PANEL_GIGANTE.get(), "Panel de 3x3 bloques: 300 FE/t a pleno sol. Necesita los 8 bloques de alrededor libres para ponerlo. La energía sale por debajo del poste del centro.");
        info(registration, VoltajeBlocks.FERMENTADOR.get(), "Convierte lo que se puede compostar en Biocombustible (hasta 200 mB por objeto). Lo saca al bloque de al lado o por tuberías de Create. 10 FE/t.");
        info(registration, VoltajeBlocks.GENERADOR_BIO.get(), "Quema Biocombustible: 2 mB por tick dan 120 FE/t. Lo recibe del Fermentador pegado o por tuberías de Create.");
        // v0.14
        info(registration, VoltajeBlocks.BATERIA_GIGANTE.get(), "Controlador de una batería hueca de 3x3x3 hasta 9x9x9 (paredes de Carcasa, Cristal y Puertos). Va en una pared mirando hacia fuera. Dentro, cada Celda de batería guarda 4.000.000 FE y cada Celda de antimateria 64.000.000 FE. Al montarse, toda la caja se ve como una sola batería. Al romperlo guarda la energía.");
        info(registration, VoltajeBlocks.BATERIA_GIGANTE_PUERTO.get(), "Por aquí entra o sale la energía de la batería gigante (hasta 1.000.000 FE/t). Clic derecho: cambia entre meter y sacar.");
        info(registration, VoltajeBlocks.CELDA_BATERIA.get(), "Va dentro de la batería gigante: 4.000.000 FE cada una.");
        info(registration, VoltajeBlocks.CELDA_ANTIMATERIA.get(), "Va dentro de la batería gigante: 64.000.000 FE cada una.");
        info(registration, VoltajeBlocks.RECEPTOR_SOLAR.get(), "Ponlo en alto. Los Heliostatos que tenga cerca (hasta 16 bloques) y más bajos le mandan la luz del sol: 40 FE/t por espejo, hasta 64 espejos.");
        info(registration, VoltajeBlocks.HELIOSTATO.get(), "Espejo que sigue al sol y refleja la luz al Receptor solar más cercano que esté más alto (hasta 16 bloques). Necesita ver el cielo y el receptor, de día y sin lluvia.");
        info(registration, VoltajeBlocks.GONDOLA.get(), "Ponla encima de 8 Mástiles de aerogenerador o más. Las aspas miden 6 bloques y necesitan sitio libre delante. Da hasta 600 FE/t a la altura 160, y más con lluvia o tormenta. La energía baja por el mástil.");
        info(registration, VoltajeBlocks.MASTIL_AERO.get(), "Torre del aerogenerador. También hace de cable: la energía baja por él.");
        info(registration, VoltajeBlocks.PRESA.get(), "Va metido en un muro plano de 3x3 hasta 15x15 de Muro de presa, con al menos una Compuerta, mirando hacia donde sale el agua. Cada compuerta con agua quieta detrás y sitio libre delante da 10 FE/t por cada bloque de agua que tenga detrás hacia arriba. La energía sale por delante del controlador.");
        info(registration, VoltajeBlocks.COMPUERTA_PRESA.get(), "Parte del muro de la presa por donde pasa el agua. Necesita agua quieta detrás y sitio libre delante.");
        info(registration, VoltajeBlocks.FUNDICION.get(), "Controlador de un cubo hueco de 3x3x3 de Carcasa de fundición. Funde minerales (el doble), metal en bruto, lingotes, pepitas y bloques de hierro, oro, cobre, zinc, acero y latón con 200 FE/t. Cobre + zinc = latón; hierro + carbón = acero. El metal cae a las Mesas de colada que toquen la fundición.");
        info(registration, VoltajeBlocks.MESA_COLADA.get(), "Recibe metal fundido (de la fundición pegada o por tuberías) y lo enfría en lingotes de 90 mB. Los suelta al inventario de debajo, o clic derecho para cogerlos.");
        info(registration, VoltajeBlocks.INYECTOR.get(), "Hace Antimateria. Necesita un anillo cerrado y plano de Imanes del acelerador (16 a 256 bloques) que pase por él, y 4.000 FE/t. Cuanto más grande el anillo, más rápido. Clic derecho: comprueba el anillo o recoge la antimateria.");
        info(registration, VoltajeBlocks.IMAN_ACELERADOR.get(), "Forma el anillo del acelerador de partículas. Se unen en un tubo cuando el anillo está bien.");
        info(registration, VoltajeItems.ANTIMATERIA.get(), "Se hace en el Acelerador de partículas. Sirve para la Celda de antimateria y el Generador de cúpula.");
        info(registration, VoltajeBlocks.TESLA_GIGANTE.get(), "Base de la bobina Tesla gigante: encima van 3 o más Espiras Tesla y arriba el Toroide. Alcance 8 + 4 por espira. Lanza rayos a los monstruos (2.000 FE cada uno) y carga los objetos de los jugadores. Con redstone se apaga.");
        info(registration, VoltajeBlocks.CUPULA.get(), "Crea una cúpula que echa a los monstruos y para las flechas y bolas de fuego. Radio 8, y 2 más por cada Amplificador pegado alrededor (misma altura, hasta 8). Gasta 10 FE/t por bloque de radio. Con redstone se apaga.");
        info(registration, VoltajeBlocks.BOMBA_PETROLEO.get(), "Saca petróleo del suelo con 40 FE/t (hasta 20 mB/t). Cada chunk tiene una cantidad distinta y algunos no tienen: clic derecho para verla. Lo suelta a los tanques, tuberías o la torre de destilación de al lado.");
        info(registration, VoltajeBlocks.DESTILACION.get(), "Base de la torre: pon de 2 a 6 Secciones de destilación encima. Cada sección destila 5 mB/t de petróleo (40 FE/t): sale Gasolina y, cada 1.000 mB, un Plástico, hacia los bloques de alrededor de la base.");
        info(registration, VoltajeBlocks.GENERADOR_GASOLINA.get(), "Quema Gasolina: 2 mB por tick dan 300 FE/t.");
        info(registration, VoltajeItems.PLASTICO.get(), "Sale de la Torre de destilación (uno por cada 1.000 mB de petróleo). La Impresora 3D lo usa para hacer piezas de Create.");
        info(registration, VoltajeBlocks.PROYECTOR.get(), "Dibuja delante un holograma del multibloque elegido. Clic derecho: cambia de plano. Agachado + clic derecho: lo apaga. En azul lo que falta, en rojo si algo estorba.");
        // v0.15
        info(registration, VoltajeBlocks.MINERAL_URANIO.get(), "Mineral radiactivo que sale en las profundidades (de Y -64 a 24), en vetas pequeñas. Hace falta pico de hierro. Cuidado: estar cerca o llevarlo encima hace daño sin traje antirradiación.");
        info(registration, VoltajeItems.LINGOTE_URANIO.get(), "Combustible del Reactor de fisión. Cada lingote dura 20.000 ticks de barra y deja un Residuo nuclear.");
        info(registration, VoltajeItems.RESIDUO_NUCLEAR.get(), "Lo que queda de un lingote de uranio gastado. Es muy radiactivo: guárdalo lejos o en bloques de residuos bien apartados.");
        info(registration, VoltajeBlocks.REACTOR_FISION.get(), "Controlador del reactor de fisión: caja hueca de 3x3x3 a 7x7x7 de Carcasa del reactor de fisión (o Cristal plomado) con Barras de combustible y de control dentro. Cada barra da 300 FE/t (+50 % por cada barra pegada) y calor: enfríalo con agua por tuberías o se funde a 1000 °C y explota. Con redstone bajan las barras de control.");
        info(registration, VoltajeBlocks.BARRA_COMBUSTIBLE.get(), "Va dentro del reactor de fisión. Da 300 FE/t y un 50 % más por cada barra de combustible pegada, pero calienta más.");
        info(registration, VoltajeBlocks.BARRA_CONTROL.get(), "Va dentro del reactor de fisión. Cuando el controlador recibe redstone, frena la reacción de hasta 4 barras de combustible.");
        info(registration, VoltajeItems.CONTADOR_GEIGER.get(), "Llévalo en la mano para oír la radiación (más clics = más peligro) y verla en la barra de abajo. Clic derecho: dice el nivel en el chat.");
        info(registration, VoltajeItems.TRAJE_PECHO.get(), "Cada pieza del traje antirradiación quita un 25 % de la radiación. Con las 4 piezas, nada.");
        info(registration, VoltajeBlocks.PLATAFORMA.get(), "Centro de la plataforma de lanzamiento: rodéalo con 8 Suelos de plataforma. Clic derecho con un Cohete y un Satélite solar, llénala con 4.000 mB de gasolina por tuberías y despega con la mano vacía o con redstone.");
        info(registration, VoltajeItems.SATELITE.get(), "Lánzalo al espacio con un cohete. En órbita manda 1.500 FE/t de día y de noche a una Antena de satélite (una antena por satélite).");
        info(registration, VoltajeBlocks.ANTENA_SATELITE.get(), "Recibe 1.500 FE/t de un satélite en órbita, de día y de noche. Necesita ver el cielo. Cada satélite lanzado alimenta a una antena.");
        info(registration, VoltajeItems.COCHE.get(), "Coche de dos plazas: W/S para acelerar y frenar, A/D para girar. Agachado + clic derecho: maletero. Pégale sin nadie dentro para recogerlo. Se carga cerca de un Poste de carga.");
        info(registration, VoltajeBlocks.POSTE_CARGA.get(), "Carga los coches y patinetes eléctricos que estén a menos de 3 bloques. La energía le llega por cables.");
        info(registration, VoltajeBlocks.IMPRESORA.get(), "Imprime piezas de Create con Plástico y 60 FE/t. Elige la pieza con los botones < y > de su pantalla.");
        info(registration, VoltajeBlocks.SUPERORDENADOR.get(), "Gasta 4.000 FE/t y da una esmeralda por cada 2.000.000 FE. Acepta mejoras de velocidad.");
        info(registration, VoltajeBlocks.CONTROLADOR_LOGICO.get(), "Mira el bloque de detrás (energía, objetos, fluido, redstone o si es de día) y da redstone por delante según hasta 4 reglas que pones en su pantalla (clic derecho).");
        info(registration, VoltajeItems.VARITA.get(), "Clic derecho en un bloque: pone copias de ese bloque, sacándolas de tu inventario (50 FE cada una). Agachado + clic derecho: cambia el modo (superficie, 3x3, 5x5, línea de 8).");
        info(registration, VoltajeItems.RAILGUN.get(), "Mantén clic derecho para cargarlo y suéltalo para disparar. La bala atraviesa hasta 5 bichos. Gasta 5.000 FE y una pepita de hierro por disparo.");
        // v0.16
        info(registration, VoltajeItems.MOCHILA.get(), "27 huecos para llevar encima. Clic derecho o la tecla B (aunque no la tengas en la mano): abrir. Agachado + clic derecho: que recoja sola del suelo lo que ya lleva dentro, todo, o nada (gasta 5 FE por montón). Cárgala en un cargador.");
        info(registration, VoltajeItems.MOCHILA_GRANDE.get(), "Como la mochila, con 54 huecos (un cofre doble).");
        info(registration, VoltajeBlocks.TERMINAL_RED.get(), "Junta en una sola pantalla todo lo que hay en los cofres, barriles y almacenes eléctricos que tenga pegados o unidos con tubos de objetos. Buscador, orden por cantidad o nombre, y mesa de crafteo que se rellena sola desde la red. Clic con la rueda del ratón en un objeto: marca en el mundo los cofres donde está (100 FE). Gasta 4 FE/t.");
        info(registration, VoltajeItems.MANDO_RED.get(), "Clic derecho en una terminal de la red para unirlo. Después, clic derecho en el aire abre esa terminal desde cualquier sitio (si su chunk está cargado). 250 FE cada vez.");
        info(registration, VoltajeBlocks.REPARADOR.get(), "Arregla herramientas, armas y armaduras con energía (40 FE por punto de durabilidad), sin experiencia ni materiales.");
        info(registration, VoltajeBlocks.BANCO_XP.get(), "Guarda experiencia: en su pantalla guardas o sacas un nivel o todos. Con frascos vacíos hace frascos de experiencia. El matadero y la aspiradora que tenga pegados lo llenan solos. Al romperlo no pierde la experiencia.");
        info(registration, VoltajeBlocks.ASPIRADORA.get(), "Recoge los objetos del suelo en 6 bloques a la redonda (más con mejoras de área). En el hueco de filtro: un objeto (solo coge ese) o un filtro de Create. La experiencia la pasa a un banco de experiencia pegado.");
        info(registration, VoltajeBlocks.GENERADOR_BLOQUES.get(), "Hace roca, piedra, pizarra, andesita, granito, diorita, toba, calcita, basalto, piedra negra, netherrack, caliza, escoria u obsidiana sin parar, solo con energía. Se elige en su pantalla.");
        info(registration, VoltajeBlocks.INHIBIDOR.get(), "Mientras tiene energía, las explosiones (creepers, TNT, ghasts...) no rompen bloques a 16 bloques a la redonda. Gasta 5 FE/t y 2.000 FE por cada explosión que para. Con redstone se apaga.");
        info(registration, VoltajeBlocks.ALQUIMISTA.get(), "Hace pociones de tres en tres. Arriba, hasta 4 ingredientes que se echan en orden (por ejemplo: verruga, polvo de blaze, piedra luminosa, pólvora). Abajo, frascos de agua, pociones o frascos vacíos (los llena con el agua de su depósito: tuberías o una fuente de agua pegada). 20 FE/t.");
        // v0.17
        info(registration, VoltajeBlocks.PESCADOR.get(), "Pesca solo con energía (10 FE/t) si tiene agua en un cuadrado de 5x5 a su altura o justo debajo. Con una caña en su hueco usa sus encantamientos (Atracción, Suerte marina) y la va gastando. Con 16 bloques de agua o más también saca tesoros. Lo pescado va al cofre pegado.");
        info(registration, VoltajeBlocks.DESENCANTADOR.get(), "Quita los encantamientos de un objeto, de uno en uno, y los pasa a libros normales. El objeto sale limpio y sin coste de reparación. También separa libros con varios encantamientos.");
        info(registration, VoltajeBlocks.COMERCIANTE.get(), "Pon una jaula de captura con un aldeano (o un vendedor ambulante). Elige el trato con las flechas y pon el pago a la izquierda (también entra por tubos). Cada trato tarda 2 segundos y nunca se agota. 10 FE/t.");
        info(registration, VoltajeBlocks.IMPORTADOR_RED.get(), "Mete en la red de almacenamiento todo lo del inventario al que mira (o solo las muestras que le pongas). Se une a la terminal pegado a ella o por tubos de objetos. 2 FE por objeto.");
        info(registration, VoltajeBlocks.EXPORTADOR_RED.get(), "Mantiene en el inventario al que mira una cantidad de cada muestra (de 1 a 4.096, se elige en su pantalla), sacándola de la red de almacenamiento. 2 FE por objeto.");
        info(registration, VoltajeItems.TABLETA.get(), "Agachado + clic derecho en una máquina, batería o terminal: añadirla (hasta 24) o quitarla. Clic derecho en el aire: ver su energía y si trabajan, desde cualquier sitio (si su chunk está cargado). Clic en una terminal de la lista: abrirla. Cárgala en un cargador.");
        info(registration, VoltajeBlocks.CAJA_FUERTE.get(), "Un cofre doble que solo abre su dueño, o quien sepa el código. Agachado + clic derecho: poner o cambiar el código (hasta 8 cifras). Solo su dueño puede romperla y aguanta cualquier explosión.");
        info(registration, VoltajeBlocks.PUERTA_CODIGO.get(), "Su dueño la abre y la cierra con clic derecho; los demás tienen que teclear el código y se cierra sola a los 3 segundos. Agachado + clic derecho: poner el código. No se abre con redstone.");
        info(registration, VoltajeBlocks.MESA_HOLOGRAFICA.get(), "Proyecta encima una maqueta de los alrededores con los bloques de verdad y con todos los que andan por allí (jugadores en azul, monstruos en rojo, aldeanos en verde y animales en amarillo). Clic derecho: cambiar entre Terreno y Subsuelo (cuevas, lava, agua y minerales, con la cuenta de cada uno). Agachado + clic derecho: acercar o alejar. 8 FE/t; con redstone se apaga.");
        info(registration, VoltajeBlocks.ILUMINADOR.get(), "Pone antorchas o faroles (los que le metas) en los sitios totalmente oscuros donde podrían salir monstruos, en 16 bloques a la redonda y 8 hacia arriba y abajo. 50 FE por luz.");
        info(registration, VoltajeItems.MODULO_COMEDERO.get(), "Con el casco eléctrico puesto, clic derecho con el módulo para instalarlo. Desde entonces comes solo cuando tienes hambre, sacando la comida de tus mochilas o del inventario. Gasta 50 FE del casco por bocado.");
        // v0.18
        info(registration, VoltajeBlocks.YUNQUE_ELECTRICO.get(), "Pone libros encantados en tus objetos sin gastar experiencia y sin el «¡Demasiado caro!». Objeto en el primer hueco y libro encantado en el segundo. Dos encantamientos iguales del mismo nivel suben uno. También junta dos libros. 40 FE/t durante 3 segundos.");
        info(registration, VoltajeBlocks.APICULTOR.get(), "Vacía las colmenas y nidos llenos de alrededor (5 bloques) sin enfadar a las abejas. Con frascos vacíos en su hueco saca frascos de miel; sin frascos, panales. 200 FE por colmena.");
        info(registration, VoltajeBlocks.HORMIGONERA.get(), "Convierte cemento en polvo de cualquier color en hormigón. Coge el agua de una fuente pegada a ella o por tuberías (25 mB por bloque). 10 FE/t.");
        info(registration, VoltajeBlocks.COMPACTADOR.get(), "Junta 9 objetos iguales en su bloque (lingotes, pepitas, diamantes, trigo...) o, con el botón Modo, separa cada bloque en 9. Solo usa recetas que se pueden deshacer; lo demás lo deja pasar. 10 FE por vez.");
        info(registration, VoltajeBlocks.CULTIVADOR_AMATISTA.get(), "Hace crecer muy rápido los brotes de la amatista brotante que tenga a 4 bloques y recoge los racimos enteros sin romper la amatista brotante. 40 FE por cada empujón.");
        info(registration, VoltajeBlocks.CRISTAL_INTELIGENTE.get(), "Cristal que se vuelve opaco (y no deja pasar la luz) con una señal de redstone o con clic derecho. Todos los que se tocan cambian a la vez. No gasta energía.");
        info(registration, VoltajeItems.BALIZA_REGRESO.get(), "Agachado + clic derecho: guardar dónde estás. Mantén clic derecho 2 segundos: volver allí, aunque sea en otra dimensión. 20.000 FE por viaje (100.000 si cambias de dimensión) y 10 segundos de espera. Cárgala en un cargador.");
        info(registration, VoltajeItems.MODULO_MINIMAPA.get(), "Con el casco eléctrico puesto, clic derecho con el módulo para instalarlo. Desde entonces ves un minimapa en la esquina de la pantalla con tus coordenadas. Gasta 10 FE/s del casco.");
        info(registration, VoltajeItems.PROPULSOR_ELITROS.get(), "Volando con élitros, mantén clic derecho para impulsarte como con un cohete, pero sin gastar cohetes: gasta 60 FE/t mientras empuja. Cárgalo en un cargador.");
        info(registration, VoltajeItems.BOMBA_MANO.get(), "Clic derecho en agua o lava: se traga todas las fuentes conectadas (hasta 12 bloques, 128 cubos). Agachado + clic derecho: poner un bloque del líquido, o vaciarla en un depósito o tanque. 20 FE por bloque.");
        // v0.19
        info(registration, VoltajeBlocks.VENTILADOR_ELECTRICO.get(), "Lava, ahuma, funde o embruja como el ventilador de Create según el bloque que tenga pegado: agua, fuego, lava o fuego de almas. Un objeto por segundo, 20 FE/t.");
        info(registration, VoltajeBlocks.PRENSA_ELECTRICA.get(), "Hace las recetas de la prensa mecánica de Create (lingotes en planchas...) sin rotación ni cinta. Un objeto por segundo, 20 FE/t.");
        info(registration, VoltajeBlocks.MEZCLADORA_ELECTRICA.get(), "Hace las recetas de la mezcladora de Create que dan objetos. El líquido lo coge de una fuente pegada o por tuberías. Sin quemador: calentado gasta el doble y supercalentado el cuádruple. 20 FE/t de base.");
        info(registration, VoltajeBlocks.ROMPEDOR.get(), "Rompe el bloque que tiene delante con la herramienta de su hueco (que se va gastando, y usa su fortuna o toque de seda). Lo que saca va al cofre pegado. 100 FE por bloque; con redstone se para.");
        info(registration, VoltajeBlocks.COLOCADOR.get(), "Pone los bloques de su pantalla en el hueco que tiene delante. 50 FE por bloque; con redstone se para.");
        info(registration, VoltajeBlocks.PAPELERA_ELECTRICA.get(), "Destruye lo que le llega por tubos, tolvas o cintas. Con un objeto o filtro de Create en su hueco solo destruye eso. 1 FE por objeto.");
        info(registration, VoltajeBlocks.TRAMPOLIN.get(), "Te lanza hacia arriba al caer en él y nunca hace daño. Clic derecho: altura 1, 2 o 3 (unos 5, 9 o 15 bloques). Agachado no rebota. 100 FE por salto; comparte la energía con los trampolines pegados.");
        info(registration, VoltajeBlocks.PISTA.get(), "Empuja hacia delante (hacia donde mirabas al ponerla) a jugadores, bichos, objetos y vehículos. Las pistas pegadas se pasan la energía. Cada losa gasta 50 FE por empujón.");
        info(registration, VoltajeBlocks.PANTALLA_LED.get(), "Muestra un texto. Clic derecho: escribirlo, elegir color y si se desliza. Varias pantallas juntas mirando al mismo lado forman una grande. Con un tinte cambias el color. No gasta energía.");
        info(registration, VoltajeBlocks.FOCO.get(), "Lanza un haz de luz hacia fuera de la cara donde lo pones (gíralo con la llave) e ilumina donde acaba, hasta 24 bloques. Con un tinte cambias el color. 5 FE/t; con redstone se apaga.");
        info(registration, VoltajeItems.PECHERA_ELECTRICA.get(), "Escudo de energía: para el 80 % del daño gastando 1.000 FE por cada punto (medio corazón). No para el daño que atraviesa armaduras. Cárgala en un cargador.");
        info(registration, VoltajeItems.MODULO_FUNDIDOR.get(), "Con el módulo en el ratón, clic derecho sobre el taladro o la multiherramienta para instalarlo. Desde entonces lo que rompas sale ya fundido (hierro en lingotes, arena en cristal...). 20 FE más por objeto.");
        info(registration, VoltajeItems.MODULO_SELECTOR.get(), "Con el módulo en el ratón, clic derecho sobre el taladro o la multiherramienta para instalarlo. Le da Toque de seda o Fortuna III: agachado + clic derecho al aire cambia entre los dos.");
        info(registration, VoltajeItems.CONFIGURADOR.get(), "Agachado + clic derecho en un bloque: copia sus ajustes (hacia dónde mira, las caras de un tubo...). Clic derecho en otro bloque igual: los pega.");
        info(registration, VoltajeItems.CINTURON_HERRAMIENTAS.get(), "Llévalo en el inventario: al empezar a picar un bloque cambia solo a la mejor herramienta que tengas (pico, hacha, pala...). No usa herramientas casi rotas.");
        info(registration, VoltajeItems.MODULO_VISOR.get(), "Con el casco eléctrico puesto, clic derecho con el módulo para instalarlo. Desde entonces ves a los bichos cercanos (32 bloques) brillando a través de las paredes. 20 FE/s del casco.");
        info(registration, VoltajeItems.MODULO_DOBLE_SALTO.get(), "Con los pantalones eléctricos puestos, clic derecho con el módulo para instalarlo. Desde entonces puedes saltar otra vez en el aire. 200 FE de los pantalones por salto.");
        info(registration, VoltajeItems.ESCANER.get(), "Agachado + clic derecho: elegir qué buscar (aldea, fortaleza, monumento, mansión, ciudad antigua, templo, cámara de pruebas, fortaleza del Nether, bastión o chunks de slime). Clic derecho: busca el más cercano y te marca la distancia y la dirección. 500 FE por búsqueda.");
        info(registration, VoltajeItems.LANCHA_ELECTRICA.get(), "Una barca con motor: con energía va casi el doble de rápido. Clic derecho en el agua para ponerla. Agachado + clic derecho con una batería portátil: cargarla. Al romperla guarda la energía. 10 FE/t mientras avanza.");
        // v0.20
        info(registration, VoltajeBlocks.TUBO_VIAJE.get(), "Une dos o más estaciones con estos tubos y viaja por dentro a unos 30 bloques por segundo. Giran, suben, bajan y se cruzan. Si alguien rompe el tubo por el que vas, sales disparado por ahí.");
        info(registration, VoltajeBlocks.ESTACION_TUBO.get(), "Por su compuerta se entra y se sale de los tubos de viaje, que se unen por cualquier otro lado. Clic derecho: ver a qué estaciones se llega, ir a una y cambiar el nombre a esta. Gasta 15 FE por bloque de viaje, y solo la de salida.");
        info(registration, VoltajeItems.AVIONETA.get(), "Avioneta eléctrica de dos plazas. W/S: más o menos motor. Corre unos 25 bloques en llano y mira hacia arriba (o salta) para despegar; en el aire va hacia donde miras, y A/D ayudan a girar. Con la tecla de correr miras alrededor sin girar. Sin batería planea. Agachado + clic derecho: maletero. Se carga en un Poste de carga.");
        info(registration, VoltajeBlocks.RECREATIVA.get(), "Cinco juegos de verdad: Serpiente, Bloques, Ladrillos, Invasores y Avioneta. Clic derecho para jugar. Guarda los cinco mejores de cada juego, y al batir un récord da una señal de redstone de 2 segundos. Los demás ven tu partida en la pantalla del mueble. Gasta 4 FE/t.");
        info(registration, VoltajeBlocks.NEVERA.get(), "Guarda 36 montones de comida, bebida e ingredientes. Agachado + clic derecho: te comes lo que mejor te viene sin abrirla. Con energía (2 FE/t) está fría, y lo que comes así llena más.");
        info(registration, VoltajeBlocks.TELE.get(), "Se cuelga en la pared, y las que están juntas son una sola pantalla (hasta 16x16). Clic derecho: encender y cambiar de canal (dibujos, el tiempo de verdad, acuario, chimenea, paisajes y espacio). Agachado + clic derecho: apagar. También va con redstone. No gasta energía.");
        info(registration, VoltajeBlocks.EQUIPO_SONIDO.get(), "Guarda 9 discos y los pone solo: en orden, repitiendo uno o al azar. La música sale de todos los altavoces que haya a 48 bloques, o de él si no hay. 10 FE/t y 2 más por altavoz, solo mientras suena. Con redstone empieza y se para.");
        info(registration, VoltajeBlocks.ALTAVOZ.get(), "Se une solo al equipo de sonido más cercano (48 bloques como mucho), sin cables. Pon varios y oirás la música por toda la base.");
        // v0.22
        info(registration, VoltajeItems.LIBRO_MISIONES.get(), "Abre la campaña: capítulos con misiones que te enseñan los mods paso a paso y dan premios. También se abre con la tecla J. Pulsa una misión del mapa para ver qué pide; pulsa un objeto para ver su receta. Te lo dan al entrar por primera vez.");
        info(registration, VoltajeBlocks.BASE_CONSTRUCTORA.get(), "Mete un plano escrito y cuatro drones levantan el edificio delante de ella. Un holograma enseña cómo va a quedar: lo que está en rojo es que hay algo en medio. En su pantalla lo mueves, lo giras, ves los materiales que faltan y puedes ponerla a desmontar. Coge los bloques de sus huecos, de los cofres que haya a 8 bloques y de la red de almacenamiento si tiene una terminal cerca. 60 FE por bloque. Con mejoras de velocidad va más deprisa y con las de área llega a cofres más lejanos. Con redstone se para.");
        info(registration, VoltajeItems.PLANO_CONSTRUCCION.get(), "En blanco copia un edificio de hasta 48 bloques de lado: clic derecho en una esquina, clic derecho en la contraria y agachado + clic derecho para copiarlo. Después mételo en una Base constructora. Agachado + clic derecho al aire lo borra. Lo que haya dentro de los cofres no se copia.");
        info(registration, VoltajeBlocks.TROFEO.get(), "No se puede fabricar: es el premio de la última misión de la campaña.");
        // v0.23
        info(registration, VoltajeBlocks.LABORATORIO_GENETICO.get(), "Mezcla el ADN de dos bichos y cría una quimera domada. La primera muestra pone el cuerpo y la segunda el gen, que es su poder. En su pantalla eliges mascota o montura. Necesita comida y energía, y sitio delante para que salga.");
        info(registration, VoltajeItems.JERINGUILLA.get(), "Clic derecho en un bicho para sacarle una muestra de ADN. Solo le quita medio corazón. Los jefes y los robots no tienen.");
        info(registration, VoltajeItems.MUESTRA_ADN.get(), "Se saca con la Jeringuilla. Métela en el Laboratorio genético: pasa el ratón por encima para ver qué cuerpo y qué poder daría.");
        info(registration, VoltajeItems.SILBATO.get(), "Clic derecho y vienen todas tus quimeras. Agachado + clic derecho: se quedan donde están, o te vuelven a seguir.");
        info(registration, VoltajeBlocks.BARRERA_LASER.get(), "Tres rayos que queman a todo lo que los cruza, hasta 12 bloques. 12 FE/t. Da señal de redstone cuando algo la toca y se apaga si la recibe. Clic derecho: fija o a pulsos.");
        info(registration, VoltajeBlocks.VALVULA_REFRIGERANTE.get(), "Clic derecho o una señal de redstone y suelta un chorro helado que congela y empuja a los monstruos que tenga delante. A Argos lo tumba. Tarda 35 segundos en volver a tener presión.");
        info(registration, VoltajeBlocks.LUZ_EMERGENCIA.get(), "Una luz roja que gira. Clic derecho para dejarla encendida, o ponle una señal de redstone.");
        for (ItemLike q : new ItemLike[] { VoltajeBlocks.PUERTA_TARJETA_AMARILLA.get(), VoltajeBlocks.PUERTA_TARJETA_ROJA.get(), VoltajeItems.TARJETA_AMARILLA.get(), VoltajeItems.TARJETA_ROJA.get() })
            info(registration, q, "La puerta solo se abre a quien lleve su tarjeta en el inventario. No se gasta, y la puerta se cierra sola a los 4 segundos. En la central abandonada las dos tarjetas están en el sótano.");
        info(registration, VoltajeBlocks.CORIO.get(), "Lo que queda cuando un reactor se funde. Quema y da muchísima radiación: ni te acerques sin el traje antirradiación entero.");
        info(registration, VoltajeBlocks.BIDON_RESIDUOS.get(), "Da un poco de radiación. Si le das un tiro o le llega una explosión revienta, deja una nube radiactiva y contagia a los de al lado.");
        info(registration, VoltajeBlocks.CONSOLA_CENTRAL.get(), "Está en la sala más profunda de la central nuclear abandonada. Guarda el diario del último turno y el botón que despierta a Argos. Con un Núcleo de Argos en la mano lo vuelve a montar ocho bloques por detrás.");
        info(registration, VoltajeItems.NUCLEO_ARGOS.get(), "Lo deja Argos al caer. Úsalo en la Consola del reactor para volver a pelear con él.");
        info(registration, VoltajeItems.OJO_ARGOS.get(), "El arma que deja Argos: mantén el clic derecho y dispara su láser (250 FE/t). Agachado + clic derecho marca a los bichos cercanos a través de las paredes. Se recarga en el cargador.");
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String text) {
        registration.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(text));
    }
}
