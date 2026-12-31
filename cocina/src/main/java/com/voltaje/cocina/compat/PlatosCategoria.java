package com.voltaje.cocina.compat;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaItems;
import com.voltaje.cocina.VoltajeCocina;
import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.carta.Receta;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Las recetas de cocina en JEI: lo que se echa, dónde, y lo que sale. Los cortes con el cuchillo salen en la misma página. */
public class PlatosCategoria implements IRecipeCategory<PlatosCategoria.Paso> {

    /** Un paso de cocina: lo que entra, el sitio, lo que sale y cómo se hace. */
    public record Paso(List<Ingredient> entra, ItemStack donde, ItemStack sale, String texto) {
    }

    public static final RecipeType<Paso> TIPO = RecipeType.create(VoltajeCocina.MOD_ID, "cocinar", Paso.class);

    private final IDrawable icono, flecha;

    PlatosCategoria(IGuiHelper g) {
        icono = g.createDrawableIngredient(VanillaTypes.ITEM_STACK, CocinaItems.RECETARIO.asStack());
        flecha = g.getRecipeArrow();
    }

    static List<Paso> todos() {
        List<Paso> l = new ArrayList<>();
        for (Receta r : Receta.TODAS) {
            List<Ingredient> i = new ArrayList<>(r.lleva().stream().map(Ing::ingrediente).toList());
            if (r.plato() != null)
                i.add(Ingredient.of(CocinaItems.PLATO.get()));
            l.add(new Paso(i, sitio(r.puesto()), r.salida(3), r.puesto().nombre + (r.tarda() > 0 ? ", " + r.tarda() / 20 + " segundos" : ", cógelo con un plato")));
        }
        for (Corte c : Corte.TODOS)
            l.add(new Paso(List.of(c.entra().ingrediente(), Ingredient.of(CocinaItems.CUCHILLO.get())), CocinaBlocks.ENCIMERA.asStack(), c.salida(), "Encimera, " + c.golpes() + " golpes de cuchillo"));
        return l;
    }

    private static ItemStack sitio(Puesto p) {
        return switch (p) {
            case ENCIMERA -> CocinaBlocks.ENCIMERA.asStack();
            case SARTEN -> CocinaItems.SARTEN.asStack();
            case OLLA -> CocinaItems.OLLA.asStack();
            case FREIDORA -> CocinaBlocks.FREIDORA.asStack();
            case HORNO -> CocinaBlocks.HORNO.asStack();
        };
    }

    @Override
    public RecipeType<Paso> getRecipeType() {
        return TIPO;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Cocinar");
    }

    @Override
    public IDrawable getIcon() {
        return icono;
    }

    @Override
    public int getWidth() {
        return 170;
    }

    @Override
    public int getHeight() {
        return 42;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder b, Paso r, IFocusGroup f) {
        for (int i = 0; i < r.entra.size(); i++)
            b.addSlot(RecipeIngredientRole.INPUT, 1 + i * 17, 5).setStandardSlotBackground().addIngredients(r.entra.get(i));
        b.addSlot(RecipeIngredientRole.CATALYST, 108, 5).addItemStack(r.donde);
        b.addSlot(RecipeIngredientRole.OUTPUT, 151, 5).setStandardSlotBackground().addItemStack(r.sale);
    }

    @Override
    public void draw(Paso r, IRecipeSlotsView v, GuiGraphics g, double x, double y) {
        flecha.draw(g, 126, 5);
        g.drawString(Minecraft.getInstance().font, r.texto, 1, 30, 0xFF505050, false);
    }
}
