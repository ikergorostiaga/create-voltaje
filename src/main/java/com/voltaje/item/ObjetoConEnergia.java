package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeComponents;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Cosas comunes a los objetos que guardan FE: la barra y el texto con la energía. */
public interface ObjetoConEnergia {

    int getCapacidad();

    int getMaxTransferencia();

    static int energia(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.ENERGIA.get(), 0);
    }

    static void setEnergia(ItemStack stack, int value) {
        stack.set(VoltajeComponents.ENERGIA.get(), value);
    }

    default int barWidth(ItemStack stack) {
        return Math.min(13, Math.round(13f * energia(stack) / getCapacidad()));
    }

    default int barColor(ItemStack stack) {
        float f = (float) energia(stack) / getCapacidad();
        return Mth.hsvToRgb(0.08f + f * 0.1f, 0.9f, 1f);
    }

    default void energyTooltip(ItemStack stack, List<Component> tooltip) {
        tooltip.add(Component.literal("Energía: " + energia(stack) + " / " + getCapacidad() + " FE")
                .withStyle(ChatFormatting.GRAY));
    }
}
