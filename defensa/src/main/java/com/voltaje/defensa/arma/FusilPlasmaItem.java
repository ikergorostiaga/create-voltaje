package com.voltaje.defensa.arma;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** El fusil de plasma, hecho con piezas de platillo: no gasta balas, gasta batería. */
public class FusilPlasmaItem extends ArmaItem implements ObjetoConEnergia {

    /** Lo que gasta cada disparo. */
    public static final int FE = 1_000;

    public FusilPlasmaItem(Properties p) {
        super(p, TipoArma.PLASMA);
    }

    @Override
    public int getCapacidad() {
        return FE * TipoArma.PLASMA.cargador;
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
        tooltip.add(Component.literal("Daño: " + Math.round(tipo.dano) + " · " + FE + " FE por disparo").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Dispara seguido y salpica un poco. No usa balas").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Clic izquierdo dispara y clic derecho apunta").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Se carga en un cargador, como las demás herramientas").withStyle(ChatFormatting.DARK_GRAY));
    }
}
