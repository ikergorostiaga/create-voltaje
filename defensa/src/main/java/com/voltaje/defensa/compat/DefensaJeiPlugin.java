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
        info(r, DefensaBlocks.NUCLEO.get(), "Atrae oleadas de enemigos: cada noche (si lo activas en su pantalla), con el botón o con un pulso de redstone. Cada oleada es más dura y cada 5 llega un Coloso de asedio. Si acabas con todos suelta el botín encima. Si le quitan la vida bajas una oleada. Se cura con energía: 200 FE por punto de vida.");
        info(r, DefensaBlocks.AMETRALLADORA.get(), "Dispara balas muy rápido a los monstruos que ve. Alcance 20 bloques, 3 de daño, 40 FE por disparo. Acepta mejoras de daño, velocidad, área y eficiencia.");
        info(r, DefensaBlocks.LANZALLAMAS.get(), "Quema a todos los monstruos que tenga delante. Alcance 8 bloques. Gasta biocombustible (4 de daño) o gasolina (6 de daño): 5 mB cada 2 ticks, y 20 FE. Se llena con cubos o tuberías.");
        info(r, DefensaBlocks.MORTERO.get(), "Lanza proyectiles por encima de los muros. Alcance de 6 a 40 bloques, 14 de daño en un radio de 4, 500 FE por disparo. Necesita cielo libre. No rompe bloques.");
        info(r, DefensaBlocks.CRIOGENICA.get(), "Congela a los monstruos para que vayan muy lentos. Va cambiando de uno a otro. Alcance 16 bloques, 150 FE por disparo. No usa munición.");
        info(r, DefensaBlocks.ANTIAEREA.get(), "Lanza misiles que persiguen a los monstruos que vuelan. Alcance 48 bloques, 20 de daño, 800 FE por disparo.");
        info(r, DefensaBlocks.FABRICA.get(), "Hace munición con energía, gastando menos que a mano. Balas: 1 hierro y 1 pólvora dan 8. Proyectiles: 2 hierros y 2 pólvoras dan 4. Misiles: 1 acero, 2 pólvoras y 1 circuito dan 2. Lo suelta en el cofre o tubo que tenga pegado.");
        info(r, DefensaBlocks.CENTRO_MANDO.get(), "Junta en una pantalla las torretas a menos de 48 bloques para verlas, encenderlas, apagarlas o cambiar a quién disparan. Da señal de redstone si a alguna le falta energía o munición. Gasta 5 FE/t.");
        info(r, DefensaBlocks.RADAR_BASE.get(), "Enseña a los monstruos al aire libre a menos de 96 bloques, y cómo va el núcleo. Da más señal de redstone cuantos más hay. Gasta 10 FE/t.");
        info(r, DefensaBlocks.MURO.get(), "Las explosiones y los golpes del Coloso solo lo agrietan: aguanta tres y cae al cuarto. Se repara con un lingote de hierro o de acero.");
        info(r, DefensaBlocks.PUERTA.get(), "Se abre con la mano o con redstone. Ni las explosiones ni los zombis la rompen. El Coloso puede tirarla, pero le cuesta.");
        info(r, DefensaBlocks.ALAMBRADA.get(), "Frena mucho a los monstruos, y con energía les da calambrazos (3 de daño, 50 FE). Las que se tocan se pasan la energía. Con redstone se apaga.");
        info(r, DefensaBlocks.MINA_EXPLOSIVA.get(), "Explota cuando la pisa un monstruo: 20 de daño a los que estén cerca. No rompe bloques ni te hace daño. Un solo uso.");
        info(r, DefensaBlocks.MINA_ELECTRICA.get(), "Aturde 3 segundos a los monstruos a menos de 3 bloques. Gasta 2.000 FE por descarga y se vuelve a armar sola.");
        info(r, DefensaBlocks.MINA_HUMO.get(), "Suelta una nube que frena, debilita y hace brillar a los monstruos. Un solo uso.");
        info(r, DefensaItems.BALAS.get(), "Munición de la torreta ametralladora. Cada caja da para 10 disparos.");
        info(r, DefensaItems.PROYECTIL_MORTERO.get(), "Munición del mortero.");
        info(r, DefensaItems.MISIL.get(), "Munición de la torreta antiaérea.");
        info(r, DefensaItems.CHATARRA_ASEDIO.get(), "La dejan las oleadas superadas (más cuanto más alta es la oleada) y el Coloso de asedio. Sirve para las mejoras de daño.");
        info(r, DefensaItems.MEJORA_DANO.get(), "Clic derecho en una torreta de Defensa: 25% más de daño cada una.");
    }

    private static void info(IRecipeRegistration r, ItemLike item, String texto) {
        r.addIngredientInfo(List.of(new ItemStack(item)), VanillaTypes.ITEM_STACK, Component.literal(texto));
    }
}
