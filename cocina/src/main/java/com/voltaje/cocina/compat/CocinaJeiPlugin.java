package com.voltaje.cocina.compat;

import java.util.stream.Stream;

import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.VoltajeCocina;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/** Cocina en JEI: las recetas de los fogones y una página de información para cada cosa (solo se carga si JEI está instalado). */
@JeiPlugin
public class CocinaJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeCocina.rl("jei");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration r) {
        r.addRecipeCategories(new PlatosCategoria(r.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration r) {
        Stream.of(CocinaBlocks.ENCIMERA.asStack(), CocinaBlocks.COCINA.asStack(), CocinaBlocks.FREIDORA.asStack(), CocinaBlocks.HORNO.asStack(), CocinaBlocks.CHEF.asStack()).forEach(s -> r.addRecipeCatalyst(s, PlatosCategoria.TIPO));
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        r.addRecipes(PlatosCategoria.TIPO, PlatosCategoria.todos());
        info(r, CocinaItems.RECETARIO.get(), "Todas las recetas, con lo que lleva cada plato y lo que hace. Con el botón Fijar se queda la receta en la pantalla y va marcando lo que ya llevas encima.");
        info(r, CocinaBlocks.ENCIMERA.get(), "Aquí se corta con el cuchillo y se montan los platos fríos. Clic con cada ingrediente, y al final clic con un plato vacío. Con la mano vacía recoges lo último.");
        info(r, CocinaBlocks.COCINA.get(), "Ponle encima una sartén o una olla y echa los ingredientes: empieza sola. Cuando suena el timbre, sírvelo con un plato. Si te despistas se pasa, y al final se quema. 40 FE/t.");
        info(r, CocinaBlocks.FREIDORA.get(), "Patatas fritas, churros y alitas. Clic con cada ingrediente y, cuando suene el timbre, clic con un plato.");
        info(r, CocinaBlocks.HORNO.get(), "Pizza, tarta Tesla y macarons. Clic con cada ingrediente y, cuando suene el timbre, clic con un plato.");
        info(r, CocinaBlocks.CAJA.get(), "El mando del restaurante. Pon mesas con sillas a menos de 20 bloques, elige la carta y abre: vienen clientes, piden y pagan en esmeraldas. Las flores, las lámparas y las alfombras gustan. 10 FE/t.");
        info(r, CocinaBlocks.MESA.get(), "Caben cuatro, uno por lado. Con un tinte cambia el mantel. Los platos vacíos se recogen con la mano vacía.");
        info(r, CocinaBlocks.SILLA.get(), "Tiene que mirar a una mesa para que se siente un cliente. Con un tinte cambia el cojín. Tú también te puedes sentar.");
        info(r, CocinaBlocks.PANTALLA.get(), "Se cuelga en la pared de la cocina y enseña lo que han pedido, en qué mesa y la prisa que tienen.");
        info(r, CocinaBlocks.PASE.get(), "La repisa con lámparas de calor: caben seis platos. El robot cocinero los deja aquí y el robot camarero los reparte, y aquí se carga. 5 FE/t.");
        info(r, CocinaBlocks.CHEF.get(), "Coge los ingredientes y los platos de los cofres y neveras que tenga a menos de 3 bloques, los corta, los cocina y deja el plato en el pase (a menos de 6). Puede hacer lo que vayan pidiendo o siempre el mismo plato. Le salen con dos estrellas. 120 FE/t.");
        info(r, CocinaItems.CAMARERO.get(), "Ponlo en el suelo cerca de un pase. Lleva los platos a las mesas y recoge los vacíos. Clic: mimos. Con un tinte cambia de color, y agachado lo recoges.");
        info(r, CocinaBlocks.ESTRELLA.get(), "La trae el crítico gastronómico, que viene cada diez clientes. Quiere el plato con tres estrellas y a tiempo. Puedes ganar tres.");
        info(r, CocinaItems.GORRO.get(), "Con él puesto, lo que haya al fuego cerca de ti tarda el doble en pasarse.");
        info(r, CocinaItems.TENTACULO.get(), "Lo sueltan los calamares, también los brillantes.");
        info(r, CocinaItems.QUEMADO.get(), "Lo que sale si te olvidas algo en el fuego.");
        for (ItemLike s : new ItemLike[] { CocinaItems.SEMILLAS_TOMATE.get(), CocinaItems.SEMILLAS_LECHUGA.get(), CocinaItems.CEBOLLA.get(), CocinaItems.ARROZ.get() })
            info(r, s, "Sale a veces al segar hierba. Se planta en tierra de cultivo, como el trigo.");
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
