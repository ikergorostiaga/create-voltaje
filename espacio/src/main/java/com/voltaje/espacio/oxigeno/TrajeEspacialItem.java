package com.voltaje.espacio.oxigeno;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.europa.Presion;
import com.voltaje.espacio.venus.Calor;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.propulsores.Propulsores;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Las cuatro piezas del traje espacial. El aire va en la mochila, que es la pieza del pecho. En la mesa de herrería se blindan con
 * wolframio: siguen siendo la misma pieza (con su aire, sus propulsores y sus encantamientos), pero protegen como la netherita.
 */
public class TrajeEspacialItem extends ArmorItem {

    public TrajeEspacialItem(ArmorItem.Type tipo, Properties p) {
        super(EspacioRegistro.TRAJE, tipo, p.durability(tipo.getDurability(24)));
    }

    private boolean mochila() {
        return getType() == ArmorItem.Type.CHESTPLATE;
    }

    // ------------------------------------------------------------------ blindado con wolframio

    public static boolean blindado(ItemStack s) {
        return s.getOrDefault(EspacioRegistro.BLINDADO.get(), false);
    }

    @Override
    public String getDescriptionId(ItemStack s) {
        return super.getDescriptionId(s) + (Calor.termico(s) ? "_termico" : blindado(s) ? "_blindado" : "");
    }

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack s) {
        if (!blindado(s))
            return super.getDefaultAttributeModifiers(s);
        int defensa = switch (getType()) {
            case HELMET, BOOTS -> 3;
            case LEGGINGS -> 6;
            default -> 8;
        };
        ResourceLocation id = ResourceLocation.withDefaultNamespace("armor." + getType().getName());
        EquipmentSlotGroup hueco = EquipmentSlotGroup.bySlot(getEquipmentSlot());
        return ItemAttributeModifiers.builder()
                .add(Attributes.ARMOR, new AttributeModifier(id, defensa, AttributeModifier.Operation.ADD_VALUE), hueco)
                .add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, 3, AttributeModifier.Operation.ADD_VALUE), hueco)
                .add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, 0.1, AttributeModifier.Operation.ADD_VALUE), hueco)
                .build();
    }

    @Override
    @Nullable
    public ResourceLocation getArmorTexture(ItemStack s, Entity quien, EquipmentSlot hueco, ArmorMaterial.Layer capa, boolean dentro) {
        return Calor.termico(s) ? VoltajeEspacio.rl("textures/models/armor/espacial_termico_layer_" + (dentro ? 2 : 1) + ".png") : blindado(s) ? VoltajeEspacio.rl("textures/models/armor/espacial_blindado_layer_" + (dentro ? 2 : 1) + ".png") : super.getArmorTexture(s, quien, hueco, capa, dentro);
    }

    // ------------------------------------------------------------------ la barra y la ayuda

    @Override
    public boolean isBarVisible(ItemStack s) {
        return mochila() || super.isBarVisible(s);
    }

    @Override
    public int getBarWidth(ItemStack s) {
        return mochila() ? Math.round(13f * Oxigeno.aire(s) / Oxigeno.TRAJE) : super.getBarWidth(s);
    }

    @Override
    public int getBarColor(ItemStack s) {
        return mochila() ? Oxigeno.aire(s) > 120 ? 0x59D8FF : 0xFF5A4A : super.getBarColor(s);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        if (mochila())
            t.add(Component.literal("Aire: " + Oxigeno.reloj(Oxigeno.aire(s)) + " / " + Oxigeno.reloj(Oxigeno.TRAJE)).withStyle(ChatFormatting.AQUA));
        if (Propulsores.tiene(s))
            t.add(Component.literal("Propulsores: " + ObjetoConEnergia.energia(s) + " / " + Propulsores.CAPACIDAD + " FE").withStyle(ChatFormatting.GOLD));
        if (blindado(s))
            t.add(Component.literal("Blindado con wolframio: protege como la netherita").withStyle(ChatFormatting.LIGHT_PURPLE));
        if (Calor.termico(s))
            t.add(Component.literal("Placas térmicas: con las cuatro piezas aguantas diez minutos en el suelo de Venus").withStyle(ChatFormatting.GOLD));
        if (Presion.visor(s))
            t.add(Component.literal("Visor abisal: ves debajo del agua y aguantas cualquier presión").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Con las cuatro piezas respiras en la Luna, en Marte, en Venus, en Europa y debajo del agua").withStyle(ChatFormatting.GRAY));
        if (!blindado(s))
            t.add(Component.literal("Se blinda en una mesa de herrería con olivino y wolframio").withStyle(ChatFormatting.DARK_GRAY));
        if (mochila())
            t.add(Component.literal("Se llena con el aire de un Generador de oxígeno o con una Bombona").withStyle(ChatFormatting.DARK_GRAY));
    }
}
