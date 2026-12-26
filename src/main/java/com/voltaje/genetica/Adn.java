package com.voltaje.genetica;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeItems;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** Las muestras de ADN: de qué bicho son, a cuáles no se les puede sacar y cómo se llama la mezcla. */
public final class Adn {

    /** Los que no sirven para mezclar (jefes, robots...). */
    public static final TagKey<EntityType<?>> SIN_ADN = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "sin_adn"));

    private Adn() {
    }

    public static ItemStack muestra(EntityType<?> tipo) {
        ItemStack s = new ItemStack(VoltajeItems.MUESTRA_ADN.get());
        CompoundTag t = new CompoundTag();
        t.putString("Bicho", id(tipo));
        CustomData.set(DataComponents.CUSTOM_DATA, s, t);
        return s;
    }

    @Nullable
    public static EntityType<?> bicho(ItemStack s) {
        if (!s.is(VoltajeItems.MUESTRA_ADN.get()))
            return null;
        CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return t.contains("Bicho") ? EntityType.byString(t.getString("Bicho")).orElse(null) : null;
    }

    public static String id(EntityType<?> tipo) {
        return BuiltInRegistries.ENTITY_TYPE.getKey(tipo).toString();
    }

    public static EntityType<?> tipo(String id) {
        return EntityType.byString(id).orElse(EntityType.PIG);
    }

    /** El principio del nombre de uno y el final del nombre del otro: lobo y creeper, lobeper. */
    public static String nombre(EntityType<?> a, EntityType<?> b) {
        String x = palabra(a), y = palabra(b);
        if (a == b)
            return x;
        int i = (x.length() + 1) / 2, j = y.length() / 2;
        while (i < x.length() - 1 && vocal(x.charAt(i - 1)))
            i++;
        while (j > 0 && !vocal(y.charAt(j)))
            j--;
        return x.substring(0, i) + y.substring(j).toLowerCase(Locale.ROOT);
    }

    private static String palabra(EntityType<?> t) {
        String s = t.getDescription().getString().trim();
        int i = s.indexOf(' ');
        return i > 2 ? s.substring(0, i) : s;
    }

    private static boolean vocal(char c) {
        return "aeiouáéíóúüAEIOUÁÉÍÓÚ".indexOf(c) >= 0;
    }
}
