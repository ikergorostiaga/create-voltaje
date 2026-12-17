package com.voltaje.fundicion;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.hidrogeno.VoltajeFluidos;
import com.voltaje.hidrogeno.VoltajeFluidos.Liquido;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;

/** Qué se funde en la fundición y en qué lingote se convierte cada metal en la mesa de colada. */
public final class Metales {

    public static final int LINGOTE = 90;

    public record Fusion(TagKey<Item> tag, Liquido metal, int mb) {
    }

    private static TagKey<Item> c(String p) {
        return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", p));
    }

    private static List<Fusion> metal(String n, Liquido l) {
        return List.of(new Fusion(c("ores/" + n), l, LINGOTE * 2), new Fusion(c("raw_materials/" + n), l, LINGOTE * 2),
                new Fusion(c("ingots/" + n), l, LINGOTE), new Fusion(c("nuggets/" + n), l, LINGOTE / 9),
                new Fusion(c("storage_blocks/raw_" + n), l, LINGOTE * 18), new Fusion(c("storage_blocks/" + n), l, LINGOTE * 9));
    }

    private static List<Fusion> tabla;

    public static List<Fusion> tabla() {
        if (tabla == null) {
            java.util.ArrayList<Fusion> t = new java.util.ArrayList<>();
            t.addAll(metal("iron", VoltajeFluidos.HIERRO_FUNDIDO));
            t.addAll(metal("gold", VoltajeFluidos.ORO_FUNDIDO));
            t.addAll(metal("copper", VoltajeFluidos.COBRE_FUNDIDO));
            t.addAll(metal("zinc", VoltajeFluidos.ZINC_FUNDIDO));
            t.addAll(metal("steel", VoltajeFluidos.ACERO_FUNDIDO));
            t.addAll(metal("brass", VoltajeFluidos.LATON_FUNDIDO));
            tabla = t;
        }
        return tabla;
    }

    @Nullable
    public static Fusion fusion(ItemStack s) {
        if (s.isEmpty())
            return null;
        for (Fusion f : tabla())
            if (s.is(f.tag()))
                return f;
        return null;
    }

    public static boolean esCarbon(ItemStack s) {
        return s.is(Items.COAL) || s.is(Items.CHARCOAL);
    }

    /** El lingote de cada metal fundido. */
    public static ItemStack lingote(Fluid f) {
        String id = null;
        if (f.isSame(VoltajeFluidos.HIERRO_FUNDIDO.quieto().get())) id = "minecraft:iron_ingot";
        else if (f.isSame(VoltajeFluidos.ORO_FUNDIDO.quieto().get())) id = "minecraft:gold_ingot";
        else if (f.isSame(VoltajeFluidos.COBRE_FUNDIDO.quieto().get())) id = "minecraft:copper_ingot";
        else if (f.isSame(VoltajeFluidos.ZINC_FUNDIDO.quieto().get())) id = "create:zinc_ingot";
        else if (f.isSame(VoltajeFluidos.ACERO_FUNDIDO.quieto().get())) id = "voltaje:lingote_acero";
        else if (f.isSame(VoltajeFluidos.LATON_FUNDIDO.quieto().get())) id = "create:brass_ingot";
        if (id == null)
            return ItemStack.EMPTY;
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
    }

    public static boolean esMetal(Fluid f) {
        return !lingote(f).isEmpty();
    }

    private Metales() {
    }
}
