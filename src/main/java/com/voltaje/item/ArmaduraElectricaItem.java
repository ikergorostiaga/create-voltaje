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
 * Armadura eléctrica: casco con visión nocturna, pantalones que te hacen correr más y subir bloques
 * sin saltar, y botas que evitan el daño de caída. Funcionan mientras tengan energía (lo hace ArmaduraEventos).
 */
public class ArmaduraElectricaItem extends ArmorItem implements ObjetoConEnergia {

    public ArmaduraElectricaItem(ArmorItem.Type tipo, Properties properties) {
        super(VoltajeArmor.ELECTRICA, tipo, properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.ARMADURA_CAPACITY);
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
        String texto = switch (getType()) {
            case HELMET -> "Visión nocturna mientras tenga energía";
            case LEGGINGS -> "Corres más y subes bloques sin saltar";
            case BOOTS -> "Sin daño de caída mientras tengan energía";
            default -> "";
        };
        tooltip.add(Component.literal(texto).withStyle(ChatFormatting.DARK_GRAY));
        if (com.voltaje.comedero.ModuloComederoItem.tiene(stack))
            tooltip.add(Component.literal("Módulo comedero: te da de comer cuando tienes hambre").withStyle(ChatFormatting.GREEN));
        if (com.voltaje.minimapa.ModuloMinimapaItem.tiene(stack))
            tooltip.add(Component.literal("Módulo minimapa: mapa en la esquina de la pantalla").withStyle(ChatFormatting.GREEN));
    }
}
