package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeArmor;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Jetpack eléctrico: póntelo en el pecho y, mientras le quede energía, puedes volar
 * como en creativo (pulsa dos veces el salto). Gasta FE solo mientras vuelas.
 * La parte del vuelo está en JetpackEventos.
 */
public class JetpackItem extends ArmorItem implements ObjetoConEnergia {

    public JetpackItem(Properties properties) {
        super(VoltajeArmor.JETPACK, ArmorItem.Type.CHESTPLATE, properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.JETPACK_CAPACITY);
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Póntelo y pulsa dos veces el salto para volar").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Gasta " + VoltajeConfig.get(VoltajeConfig.JETPACK_FE_PER_TICK) + " FE/t mientras vuelas")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
