package com.voltaje;

import java.util.EnumMap;
import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Materiales de armadura: solo el del jetpack. */
public class VoltajeArmor {

    public static final DeferredRegister<ArmorMaterial> MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, Voltaje.MOD_ID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> JETPACK = MATERIALS.register("jetpack", () -> {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 1);
        defensa.put(ArmorItem.Type.CHESTPLATE, 3);
        defensa.put(ArmorItem.Type.LEGGINGS, 2);
        defensa.put(ArmorItem.Type.BOOTS, 1);
        defensa.put(ArmorItem.Type.BODY, 3);
        return new ArmorMaterial(defensa, 10, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "jetpack"))),
                0.0f, 0.0f);
    });

    /** La armadura eléctrica (casco, pantalones y botas). */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ELECTRICA = MATERIALS.register("electrica", () -> {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 3);
        defensa.put(ArmorItem.Type.CHESTPLATE, 7);
        defensa.put(ArmorItem.Type.LEGGINGS, 6);
        defensa.put(ArmorItem.Type.BOOTS, 3);
        defensa.put(ArmorItem.Type.BODY, 7);
        return new ArmorMaterial(defensa, 12, SoundEvents.ARMOR_EQUIP_IRON, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "electrica"))),
                1.0f, 0.0f);
    });

    /** El traje antirradiación (v0.15): protege poco de los golpes, pero quita la radiación. */
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> ANTIRRADIACION = MATERIALS.register("antirradiacion", () -> {
        EnumMap<ArmorItem.Type, Integer> defensa = new EnumMap<>(ArmorItem.Type.class);
        defensa.put(ArmorItem.Type.HELMET, 1);
        defensa.put(ArmorItem.Type.CHESTPLATE, 3);
        defensa.put(ArmorItem.Type.LEGGINGS, 2);
        defensa.put(ArmorItem.Type.BOOTS, 1);
        defensa.put(ArmorItem.Type.BODY, 3);
        return new ArmorMaterial(defensa, 8, SoundEvents.ARMOR_EQUIP_LEATHER, () -> Ingredient.EMPTY,
                List.of(new ArmorMaterial.Layer(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "antirradiacion"))),
                0.0f, 0.0f);
    });
}
