package com.voltaje.defensa.compat;

import java.util.List;

import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.VoltajeDefensa;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Defensa (solo se carga si JEI está instalado). */
@JeiPlugin
public class DefensaJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, DefensaBlocks.NUCLEO.get(), "Atrae oleadas de enemigos: cada noche (si lo activas en su pantalla), con el botón o con un pulso de redstone. Cada oleada es más dura y cada 5 llega un jefe: el Coloso de asedio, o el Dirigible de guerra en las que acaban en 0. Si acabas con todos suelta el botín encima. Si le quitan la vida bajas una oleada. Se cura con energía: 200 FE por punto de vida.");
        info(r, DefensaBlocks.AMETRALLADORA.get(), "Dispara balas muy rápido a los monstruos que ve. Alcance 20 bloques, 3 de daño, 40 FE por disparo. Acepta mejoras de daño, velocidad, área y eficiencia.");
        info(r, DefensaBlocks.LANZALLAMAS.get(), "Quema a todos los monstruos que tenga delante. Alcance 8 bloques. Gasta biocombustible (4 de daño) o gasolina (6 de daño): 5 mB cada 2 ticks, y 20 FE. Se llena con cubos o tuberías.");
        info(r, DefensaBlocks.MORTERO.get(), "Lanza proyectiles por encima de los muros. Alcance de 6 a 40 bloques, 14 de daño en un radio de 4, 500 FE por disparo. Necesita cielo libre. No rompe bloques.");
        info(r, DefensaBlocks.CRIOGENICA.get(), "Congela a los monstruos para que vayan muy lentos. Va cambiando de uno a otro. Alcance 16 bloques, 150 FE por disparo. No usa munición.");
        info(r, DefensaBlocks.ANTIAEREA.get(), "Lanza misiles que persiguen a los monstruos que vuelan. Alcance 48 bloques, 20 de daño, 800 FE por disparo.");
        info(r, DefensaBlocks.FRANCOTIRADORA.get(), "Un disparo cada 5 segundos, pero desde 80 bloques y siempre al que más vida tiene. 40 de daño que atraviesa la armadura y los escudos de los Escuderos. Gasta 1 bala perforante y 2.000 FE por disparo.");
        info(r, DefensaBlocks.SONICA.get(), "Cada 2 segundos suelta una onda que empuja hacia atrás a todos los monstruos que tenga delante. Alcance 10 bloques, 2 de daño, 400 FE. No usa munición.");
        info(r, DefensaBlocks.REPARADORA.get(), "Quita las grietas de los muros blindados y cura a su dueño, a su equipo, a sus mascotas y a los gólems de hierro. Alcance 12 bloques, 500 FE cada vez. En su pantalla eliges si solo repara o solo cura.");
        info(r, DefensaBlocks.TRIPULADA.get(), "Clic derecho para sentarte y disparar tú: apunta con la mirada y mantén el clic. Agáchate para bajar. Alcance 48 bloques, 5 de daño, usa balas de ametralladora (también las que lleves encima). Agachado y clic derecho abre su pantalla.");
        info(r, DefensaBlocks.CANON_PESADO.get(), "Se pone encima del centro de un cuadrado de 3x3 bases de cañón. Cada 6 segundos dispara un obús: 60 de daño en un radio de 5, hasta 64 bloques. Prefiere a los más duros. No llega a los que tiene a menos de 7 bloques. 8.000 FE por disparo.");
        info(r, DefensaBlocks.BASE_CANON.get(), "Nueve en cuadrado de 3x3 y el cañón pesado encima de la del centro. Los cables y las tolvas funcionan pegados a cualquiera de las nueve.");
        info(r, DefensaBlocks.HANGAR_DRON.get(), "Con energía saca un dron que da vueltas a la base, dispara a los monstruos a menos de 26 bloques (4 de daño) y vuelve solo a cargarse. Clic derecho para sacarlo o hacer que vuelva. No lo pueden derribar.");
        info(r, DefensaBlocks.SENUELO.get(), "Proyecta un holograma, y los monstruos a menos de 24 bloques van a por él en vez de a por el núcleo. Cada golpe le quita 400 FE. Gasta 20 FE/t. Con redstone o clic derecho se apaga. Al Coloso no le engaña.");
        info(r, DefensaBlocks.FABRICA.get(), "Hace munición con energía, gastando menos que a mano. Balas: 1 hierro y 1 pólvora dan 8. Proyectiles: 2 hierros y 2 pólvoras dan 4. Misiles: 1 acero, 2 pólvoras y 1 circuito dan 2. Balas perforantes: 1 acero y 2 pólvoras dan 4. Obuses: 2 aceros y 3 pólvoras dan 2. Lo suelta en el cofre o tubo que tenga pegado.");
        info(r, DefensaBlocks.CENTRO_MANDO.get(), "Junta en una pantalla las torretas a menos de 48 bloques para verlas, encenderlas, apagarlas o cambiar a quién disparan. Da señal de redstone si a alguna le falta energía o munición. Gasta 5 FE/t.");
        info(r, DefensaBlocks.RADAR_BASE.get(), "Enseña a los monstruos al aire libre a menos de 96 bloques, y cómo va el núcleo. Da más señal de redstone cuantos más hay. Gasta 10 FE/t.");
        info(r, DefensaBlocks.MURO.get(), "Las explosiones y los golpes del Coloso solo lo agrietan: aguanta tres y cae al cuarto. Se repara con un lingote de hierro o de acero.");
        info(r, DefensaBlocks.PUERTA.get(), "Se abre con la mano o con redstone. Ni las explosiones ni los zombis la rompen. El Coloso puede tirarla, pero le cuesta.");
        info(r, DefensaBlocks.PORTON.get(), "Se pone como un muro: un rectángulo de 2 a 5 bloques de alto y hasta 5 de ancho es un solo portón. Se abre con clic derecho o con redstone: sube y se guarda detrás de la fila de arriba. Al bajar aplasta a los monstruos.");
        info(r, DefensaBlocks.POSTE_ENERGIA.get(), "Dos postes enfrentados (hasta 10 bloques entre medias) hacen un campo de fuerza: tú pasas, los monstruos y sus flechas no. Se apilan para hacerlo más alto. Basta con dar energía a uno. Gasta 2 FE/t por bloque de campo. Con redstone se apaga.");
        info(r, DefensaBlocks.PINCHOS.get(), "Van en el suelo. Cuando los pisa un monstruo salen de golpe: 7 de daño y lo frenan. 150 FE cada vez. Los que se tocan se pasan la energía.");
        info(r, DefensaBlocks.ALAMBRADA.get(), "Frena mucho a los monstruos, y con energía les da calambrazos (3 de daño, 50 FE). Las que se tocan se pasan la energía. Con redstone se apaga.");
        info(r, DefensaBlocks.MINA_EXPLOSIVA.get(), "Explota cuando la pisa un monstruo: 20 de daño a los que estén cerca. No rompe bloques ni te hace daño. Un solo uso.");
        info(r, DefensaBlocks.MINA_ELECTRICA.get(), "Aturde 3 segundos a los monstruos a menos de 3 bloques. Gasta 2.000 FE por descarga y se vuelve a armar sola.");
        info(r, DefensaBlocks.MINA_HUMO.get(), "Suelta una nube que frena, debilita y hace brillar a los monstruos. Un solo uso.");
        info(r, DefensaItems.BALAS.get(), "Munición de la torreta ametralladora. Cada caja da para 10 disparos.");
        info(r, DefensaItems.PROYECTIL_MORTERO.get(), "Munición del mortero.");
        info(r, DefensaItems.MISIL.get(), "Munición de la torreta antiaérea.");
        info(r, DefensaItems.BALA_PERFORANTE.get(), "Munición de la torreta francotiradora.");
        info(r, DefensaItems.OBUS.get(), "Munición del cañón pesado.");
        info(r, DefensaItems.MANDO_ORBITAL.get(), "Clic derecho mirando al suelo (hasta 160 bloques): un satélite tuyo dispara una columna de plasma que persigue a los monstruos durante 5 segundos y abre un cráter. A ti no te hiere, y aguantan lo blindado, la obsidiana y las máquinas de Voltaje. Agachado y clic derecho: que no rompa bloques. Necesita 250.000 FE y haber lanzado un satélite con el cohete de Voltaje.");
        info(r, DefensaItems.CHATARRA_ASEDIO.get(), "La dejan las oleadas superadas (más cuanto más alta es la oleada) y el Coloso de asedio. Sirve para las mejoras de daño.");
        info(r, DefensaItems.MEJORA_DANO.get(), "Clic derecho en una torreta de Defensa: 25% más de daño cada una.");
    }

    private static void info(IRecipeRegistration r, ItemLike item, String texto) {
        r.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(texto));
    }
}
