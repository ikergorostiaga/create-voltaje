package com.voltaje.feria.compat;

import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.VoltajeFeria;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Una página de información en JEI para cada cosa de Feria (solo se carga si JEI está instalado). */
@JeiPlugin
public class FeriaJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeFeria.rl("jei");
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, FeriaBlocks.ESTACION.get(), "La estación sale detrás. Clic: se abre el constructor. Pon piezas una tras otra (o una montaña ya hecha), cierra el circuito, dale energía y súbete. La cadena gasta 90 FE/t y el impulso 400 FE/t, solo mientras pasa el tren.");
        info(r, FeriaItems.TRAMO.get(), "Lo que gasta la montaña rusa: recta y cuestas 1, curvas 2, looping y sacacorchos 7, cierre 6. Al quitar una pieza te los devuelve.");
        info(r, FeriaBlocks.NORIA.get(), "Se monta sola detrás, en tres tamaños (18, 24 y 32 bloques de alto). 40 FE/t.");
        info(r, FeriaBlocks.CHOQUE.get(), "Al lado de una pista de 25 bloques o más. Empieza las rondas y da corriente a los coches: 20 FE/t, y 30 más por cada coche con conductor.");
        info(r, FeriaBlocks.PISTA.get(), "El suelo de los coches de choque. Los coches rebotan en el borde.");
        info(r, FeriaItems.AUTO.get(), "Se pone encima de la pista. Clic para subir, clic con un tinte para pintarlo y un golpe para recogerlo.");
        info(r, FeriaBlocks.TAQUILLA.get(), "Abierta, trae visitantes a las atracciones que haya a menos de 80 bloques. Pagan en esmeraldas: con más estrellas puedes cobrar más. 8 FE/t.");
        info(r, FeriaBlocks.ALGODON.get(), "Un azúcar y 1.400 FE hacen un algodón de azúcar. Los visitantes los compran por una esmeralda.");
        info(r, FeriaItems.ALGODON.get(), "Se hace en el Puesto de algodón. Quita un poco de hambre y da velocidad y salto 20 segundos.");
        info(r, FeriaBlocks.MARTILLO.get(), "Primer clic: se enciende la luz. Segundo clic: el golpe. Si la luz está arriba del todo suena la campana y ganas un peluche. 400 FE cada vez.");
        info(r, FeriaBlocks.POSTE.get(), "Se apilan. La punta se une sola con las de otros postes a menos de 14 bloques. Clic con un tinte: bombillas de ese color. Con la mano vacía, de todos.");
        info(r, FeriaItems.GLOBO.get(), "En la mano caes despacio y sin hacerte daño. Con uno en cada mano, casi flotas.");
        for (var p : new ItemLike[] { FeriaBlocks.PELUCHE_CREEPER.get(), FeriaBlocks.PELUCHE_VACA.get(), FeriaBlocks.PELUCHE_DINO.get(), FeriaBlocks.PELUCHE_PATO.get() })
            info(r, p, "Es el premio del Martillo de fuerza. Clic para apretarlo.");
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
