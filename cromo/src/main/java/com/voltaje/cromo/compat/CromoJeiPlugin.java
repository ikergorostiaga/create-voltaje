package com.voltaje.cromo.compat;

import java.util.List;

import com.voltaje.cromo.CromoBlocks;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.ciber.CiberBlocks;
import com.voltaje.cromo.ciber.CiberItems;
import com.voltaje.cromo.ciber.Programa;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.ciudad.CiudadBlocks;
import com.voltaje.cromo.ciudad.CiudadItems;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Implante;
import com.voltaje.cromo.item.ImplanteItem;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Cromo (solo se carga si JEI está instalado). */
@JeiPlugin
public class CromoJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeCromo.rl("jei");
    }

    /** Cada calidad cuenta como un objeto distinto. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration r) {
        for (var i : CromoItems.IMPLANTES.values())
            r.registerSubtypeInterpreter(i.get(), new ISubtypeInterpreter<ItemStack>() {
                @Override
                public Object getSubtypeData(ItemStack s, UidContext contexto) {
                    return ImplanteItem.calidad(s);
                }

                @Override
                public String getLegacyStringSubtypeInfo(ItemStack s, UidContext contexto) {
                    return ImplanteItem.calidad(s).id;
                }
            });
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, CromoBlocks.SILLON.get(), "Ocupa dos bloques y necesita energía: 10.000 FE por operación. Clic derecho para tumbarte: se abre la pantalla de tu cuerpo. Elige una parte y el implante que quieras ponerte. Mientras estás tumbado, llena la batería de tu cuerpo.");
        info(r, CromoItems.INYECTOR.get(), "Guarda 100.000 FE. Mantén clic derecho para pasarlos a la batería de tu cuerpo. Se carga en cualquier cargador.");
        info(r, CromoItems.INHIBIDOR.get(), "Mantén clic derecho para pinchártelo: durante 20 minutos la ciberpsicosis no te afecta, lleves el cromo que lleves. Cada implante se lleva un poco de tu humanidad: por debajo de 50 ves cosas raras, por debajo de 25 se te escapan los brazos y por debajo de 8 pierdes el control.");
        info(r, CromoItems.LINGOTE_CROMO.get(), "Dos lingotes de acero y un cuarzo, en una mezcladora de Create con calor debajo.");
        info(r, CromoItems.FIRMWARE_RARO.get(), "En una mesa de herrería, con un implante común y una placa de cromo, lo vuelve raro. A veces sale en los cofres de mazmorras y ruinas.");
        info(r, CromoItems.FIRMWARE_LEGENDARIO.get(), "En una mesa de herrería, con un implante raro y una placa de cromo, lo vuelve legendario. Es muy difícil verlo en un cofre.");
        info(r, CromoItems.MOTO.get(), "Ponla en el suelo y móntate con clic derecho: caben dos. Se conduce con las teclas de moverte, y con el espacio sale el turbo, que deja detrás un muro de luz que corta a los monstruos. Con un tinte cambia de color. Se recarga junto a un Poste de carga. Para recogerla, pégale un golpe.");
        info(r, CromoItems.PISTOLA.get(), "Guarda 60.000 FE. Mantén clic derecho: dispara en ráfaga y las balas persiguen solas al enemigo que tengas más cerca de la mira. Se carga en cualquier cargador.");
        info(r, CromoItems.KATANA.get(), "Clic derecho: un tajo hacia delante que corta a todos los que pilles de camino. Eso gasta batería de tu cuerpo.");
        info(r, CromoItems.CONTACTO.get(), "Clic derecho: te dice dónde está la clínica clandestina más cercana y te guía. Agachado cambias la pregunta: también busca guaridas de bandas. Solo salen en terreno nuevo.");
        info(r, CromoItems.CONTRATO.get(), "Fírmalo al aire libre con clic derecho: aparece cerca un ciberpsicópata y viene a por ti. Si le ganas, te quedas con implantes de los que llevaba. Se fabrica o se le compra al cirujano.");
        info(r, CiudadItems.TELEFONO.get(), "Clic derecho para encenderlo. Taxi: baja un aerocoche a por ti y te lleva a la Ciudad de Neón, de un barrio a otro o a casa. Encargos: los trabajos que hay ahora. Perfil: tu fama con las bandas y lo que te busca la policía.");
        info(r, CiudadItems.CREDITO.get(), "El dinero de la Ciudad de Neón. Los cajeros lo cambian por esmeraldas, y al revés. También se gana con los encargos, y lo hay en los pisos y en las cajas fuertes.");
        info(r, CiudadItems.AEROCOCHE.get(), "Ponlo en el suelo y móntate con clic derecho. Va hacia donde mires: espacio para subir, y la tecla de correr para bajar. Con un tinte se pinta, con lingotes de hierro se arregla y con un Poste de carga se recarga. El furgón tiene maletero (clic derecho agachado). Se compra en los concesionarios, se fabrica o se roba.");
        info(r, CiudadItems.PARAGUAS.get(), "Con él en la mano caes despacio, como una pluma.");
        info(r, CiudadItems.CHIP_DATOS.get(), "Sale de las cajas fuertes de la Ciudad de Neón. En una casa de empeños lo compran muy bien.");
        info(r, CiudadBlocks.CAJA.get(), "Clic derecho para forzarla: tarda diez segundos y no puedes alejarte. La alarma suena desde el principio, y viene la policía. Se vuelve a llenar a los tres días.");
        info(r, CiudadBlocks.CAJERO.get(), "Clic derecho con esmeraldas o con créditos en la mano para cambiarlos. Con la Cubierta de hackeo suelta dinero, pero salta la alarma.");
        info(r, CiudadBlocks.ANUNCIO.get(), "En una pared es una pantalla; en el suelo, un holograma. Clic derecho para cambiar de anuncio, y agachado para cambiar el tamaño.");
        info(r, CiudadBlocks.ELEVADOR.get(), "Pon una en cada piso, en la misma vertical. Encima de una: salta para subir a la siguiente y agáchate para bajar.");
        info(r, CiudadBlocks.ASFALTO.get(), "Con la llave de Create le cambias el dibujo: liso, una raya o un paso de cebra.");
        info(r, CiberBlocks.SILLON.get(), "Ocupa dos bloques y guarda un millón de FE. Clic derecho para elegir servidor y conectarte: cuesta 40.000 FE por nivel, y dentro gasta 150 FE por tick. Tu cuerpo y tus cosas se quedan fuera. Si alguien golpea tu cuerpo o se acaba la energía, vuelves de golpe con la tercera parte de los datos.");
        info(r, CiberItems.CUBIERTA.get(), "Lo mismo que el Sillón de inmersión, pero en cualquier sitio: clic derecho y a dormir en el suelo. Guarda un millón de FE y se carga en cualquier cargador.");
        info(r, CiberItems.DISCO.get(), "Clic derecho para leerlo: dentro hay créditos, chips, placas o algo mejor. Se graba con 120 datos en la pantalla del sillón, y también sale al terminar un servidor.");
        info(r, CiberItems.MASCOTA.get(), "A veces te lo llevas al terminar la Bóveda Negra. Clic derecho para soltarlo: te sigue volando y muerde a los monstruos que te ataquen. Agachado y con la mano vacía, vuelve a su cápsula.");
        info(r, CiberItems.PROGRAMAS.get(Programa.FILO).get(), "Programa de la red. Clic izquierdo para cortar. No gasta memoria. Se mejora con datos en la pantalla del sillón.");
        info(r, CiberItems.PROGRAMAS.get(Programa.PULSO).get(), "Programa de la red. Mantén clic derecho para disparar. Cada disparo gasta 7 de memoria, que se recupera sola.");
        info(r, CiberItems.PROGRAMAS.get(Programa.SALTO).get(), "Programa de la red. Clic derecho para aparecer unos bloques más allá, hacia donde mires. También cruza el vacío.");
        info(r, CiberItems.PROGRAMAS.get(Programa.PARCHE).get(), "Programa de la red. Clic derecho para curarte. Gasta casi la mitad de la memoria.");
        for (var x : CromoItems.IMPLANTES.entrySet()) {
            Implante i = x.getKey();
            List<ItemStack> l = List.of(ImplanteItem.con(i, Calidad.COMUN), ImplanteItem.con(i, Calidad.RARO), ImplanteItem.con(i, Calidad.LEGENDARIO));
            StringBuilder t = new StringBuilder(i.resumen);
            for (Calidad c : Calidad.values())
                t.append("\n\n").append(c.nombre).append(": ").append(String.join(". ", i.datos(c)).replaceAll("%[zvgxnh]", "su tecla"));
            t.append("\n\nSe pone en un Sillón de operaciones.");
            r.addIngredientInfo(l, VanillaTypes.ITEM_STACK, Component.literal(t.toString()));
        }
    }

    private static void info(IRecipeRegistration r, ItemLike item, String texto) {
        r.addIngredientInfo(new ItemStack(item), VanillaTypes.ITEM_STACK, Component.literal(texto));
    }
}
