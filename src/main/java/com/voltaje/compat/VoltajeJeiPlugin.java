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
        info(registration, VoltajeBlocks.BATERIA.get(), "Guarda 1.000.000 FE. Entra por cualquier cara y sale por la del borne de cobre. Agachado + clic derecho (o el botón Caras de su pantalla): elegir la cara de salida. Conserva la energía al romperla.");
        info(registration, VoltajeBlocks.MEDIDOR.get(), "Mide los FE/t que pasan por él. Entra por detrás y sale por la flecha. Clic derecho con la mano vacía: elegir por dónde entra y sale. Da señal a un comparador.");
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
    }

    private static void info(IRecipeRegistration registration, ItemLike item, String text) {
        registration.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(text));
    }
}
