package com.voltaje.enjambre.compat;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.voltaje.enjambre.EnjambreItems;
import com.voltaje.enjambre.VoltajeEnjambre;
import com.voltaje.enjambre.ser.Alimento;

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
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Lo que da cada cosa al absorberla: las que dan lo mismo van juntas. */
public class AbsorberCategoria implements IRecipeCategory<AbsorberCategoria.Comida> {

    public record Comida(List<ItemStack> que, Alimento.Da da) {
    }

    public static final RecipeType<Comida> TIPO = RecipeType.create(VoltajeEnjambre.MOD_ID, "absorber", Comida.class);

    private final IDrawable icono, flecha;

    AbsorberCategoria(IGuiHelper g) {
        icono = g.createDrawableIngredient(VanillaTypes.ITEM_STACK, EnjambreItems.NANITES.asStack());
        flecha = g.getRecipeArrow();
    }

    static List<Comida> todos() {
        Map<Alimento.Da, List<ItemStack>> juntos = new LinkedHashMap<>();
        // primero lo que da materia, en el orden de las materias
        List<ItemStack> todo = new ArrayList<>();
        BuiltInRegistries.ITEM.forEach(i -> {
            if (i != Items.AIR && Alimento.de(new ItemStack(i)) != null)
                todo.add(new ItemStack(i));
        });
        todo.sort(java.util.Comparator.comparingInt(s -> {
            var m = Alimento.de(s).materia();
            return m == null ? 99 : m.ordinal();
        }));
        for (ItemStack s : todo)
            juntos.computeIfAbsent(Alimento.de(s), d -> new ArrayList<>()).add(s);
        List<Comida> r = new ArrayList<>();
        juntos.forEach((d, l) -> r.add(new Comida(l, d)));
        return r;
    }

    @Override
    public RecipeType<Comida> getRecipeType() {
        return TIPO;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.voltaje_enjambre.absorber");
    }

    @Override
    public IDrawable getIcon() {
        return icono;
    }

    @Override
    public int getWidth() {
        return 150;
    }

    @Override
    public int getHeight() {
        return 28;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder b, Comida r, IFocusGroup f) {
        b.addSlot(RecipeIngredientRole.INPUT, 6, 6).setStandardSlotBackground().addItemStacks(r.que);
    }

    @Override
    public void draw(Comida r, IRecipeSlotsView v, GuiGraphics g, double x, double y) {
        var f = Minecraft.getInstance().font;
        flecha.draw(g, 28, 6);
        String m = r.da.masa() == Math.round(r.da.masa()) ? "" + Math.round(r.da.masa()) : String.format("%.1f", r.da.masa()).replace('.', ',');
        g.drawString(f, Component.translatable("jei.voltaje_enjambre.masa", m), 58, r.da.materia() == null ? 10 : 4, 0xFF303840, false);
        if (r.da.materia() != null) {
            g.fill(58, 16, 65, 23, 0xFF303840);
            g.fill(59, 17, 64, 22, 0xFF000000 | r.da.materia().color);
            g.drawString(f, Component.literal("+" + r.da.cuanta() + " ").append(r.da.materia().texto()), 68, 16, 0xFF303840, false);
        }
    }
}
