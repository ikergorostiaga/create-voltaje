package com.voltaje.jurasico.compat;

import java.util.List;

import com.voltaje.jurasico.JurasicoBlocks;
import com.voltaje.jurasico.JurasicoItems;
import com.voltaje.jurasico.JurasicoRegistro;
import com.voltaje.jurasico.VoltajeJurasico;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.HuevoItem;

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

/** Una página de información en JEI para cada cosa de Jurásico (solo se carga si JEI está instalado). */
@JeiPlugin
public class JurasicoJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return VoltajeJurasico.rl("jei");
    }

    /** Un huevo de raptor y uno de tiranosaurio no son el mismo objeto. */
    @Override
    public void registerItemSubtypes(ISubtypeRegistration r) {
        ISubtypeInterpreter<ItemStack> i = new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack s, UidContext c) {
                return s.get(JurasicoRegistro.ESPECIE.get());
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack s, UidContext c) {
                return String.valueOf(s.get(JurasicoRegistro.ESPECIE.get()));
            }
        };
        r.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, JurasicoItems.ADN.get(), i);
        r.registerSubtypeInterpreter(VanillaTypes.ITEM_STACK, JurasicoItems.HUEVO.get(), i);
    }

    @Override
    public void registerRecipes(IRecipeRegistration r) {
        info(r, JurasicoItems.FOSIL.get(), "Sale en la piedra y en la pizarra profunda, y mucho más en la arenisca de los desiertos. También en los yacimientos y en el parque abandonado. En la Limpiadora da ADN de un dinosaurio de tierra.");
        info(r, JurasicoItems.FOSIL_MARINO.get(), "Sale en el fondo del mar, entre la grava y la arena. En la Limpiadora da ADN de mosasaurio o de pteranodon.");
        info(r, JurasicoItems.AMBAR.get(), "Sale en la piedra, sobre todo debajo de las selvas y los pantanos. En la Limpiadora da ADN de cualquier dinosaurio, mucho mejor guardado que el de un fósil.");
        info(r, JurasicoBlocks.LIMPIADORA.get(), "Saca el ADN de los fósiles y del ámbar. 40 FE/t. Acepta mejoras, tuberías y tubos de objetos.");
        info(r, JurasicoBlocks.SECUENCIADOR.get(), "Junta muestras de ADN de una misma especie. Hasta un 40 % se puede rellenar con muestras de otros animales (Jeringuilla). Al 100 %, un huevo de gallina, tortuga u olfateador se convierte en el del dinosaurio. 60 FE/t.");
        info(r, JurasicoBlocks.INCUBADORA.get(), "Calienta hasta tres huevos de dinosaurio a la vez. Nacen a los cuatro minutos, y son tuyos. 30 FE/t. Ocupa 3x3 y 3 de alto.");
        info(r, JurasicoBlocks.POSTE.get(), "Mide cinco bloques. Entre dos postes a nueve bloques o menos se tienden los cables solos. 4 FE/t por tramo. Sin corriente, los dinosaurios grandes la tiran. Un tramo roto se arregla con cable de cobre o cadena.");
        info(r, JurasicoBlocks.PUERTA.get(), "La puerta gigante del parque: ocho bloques de ancho y nueve de alto. Clic derecho o redstone para abrirla. Si le cambias el nombre en un yunque, el cartel dirá lo que pongas.");
        info(r, JurasicoBlocks.COMEDERO.get(), "Los dinosaurios con hambre vienen a comer solos. Carne para los carnívoros, pescado para el pteranodon y el mosasaurio, y plantas para los demás. Se llena también con tolvas y tubos.");
        info(r, JurasicoItems.RIFLE.get(), "Dispara dardos que duermen a los dinosaurios: de 2 a 9 según su tamaño. 500 FE por disparo. Se carga en el Cargador.");
        info(r, JurasicoItems.VENENO.get(), "Lo sueltan los dilofosaurios. Con él salen 16 dardos en vez de 4.");
        info(r, JurasicoItems.SILLA.get(), "Clic derecho en un dinosaurio adulto tuyo para ponérsela. Con unas tijeras se la quitas.");
        for (Especie e : Especie.values()) {
            String t = "Come " + e.dieta.nombre + ". Montado, espacio para su poder: " + e.poder + " (" + e.detalle + ").";
            r.addIngredientInfo(List.of(HuevoItem.de(e, 0), AdnDinoItem.de(e, 100)), VanillaTypes.ITEM_STACK, Component.empty().append(e.nombre()).append(". " + t));
        }
    }

    private static void info(IRecipeRegistration r, ItemLike i, String t) {
        r.addIngredientInfo(new ItemStack(i), VanillaTypes.ITEM_STACK, Component.literal(t));
    }
}
