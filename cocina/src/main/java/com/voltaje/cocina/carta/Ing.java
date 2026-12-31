package com.voltaje.cocina.carta;

import com.voltaje.cocina.VoltajeCocina;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/** Un ingrediente: "tomate" es de este mod, "minecraft:egg" de otro, y "#c:crops/tomato" una etiqueta. */
public record Ing(String id) {

    private TagKey<Item> etiqueta() {
        return TagKey.create(Registries.ITEM, ResourceLocation.parse(id.substring(1)));
    }

    public static Item objeto(String id) {
        return BuiltInRegistries.ITEM.get(id.indexOf(':') < 0 ? VoltajeCocina.rl(id) : ResourceLocation.parse(id));
    }

    public boolean vale(ItemStack s) {
        return !s.isEmpty() && (id.startsWith("#") ? s.is(etiqueta()) : s.is(objeto(id)));
    }

    public Ingredient ingrediente() {
        return id.startsWith("#") ? Ingredient.of(etiqueta()) : Ingredient.of(objeto(id));
    }

    /** Uno cualquiera, para dibujarlo. */
    public ItemStack muestra() {
        ItemStack[] hay = ingrediente().getItems();
        return hay.length == 0 ? ItemStack.EMPTY : hay[0];
    }
}
