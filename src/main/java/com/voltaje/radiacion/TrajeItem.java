package com.voltaje.radiacion;

import java.util.List;

import com.voltaje.VoltajeArmor;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Una pieza del traje antirradiación: cada una quita un 25 % de la radiación; con las cuatro no te afecta. */
public class TrajeItem extends ArmorItem {

    public TrajeItem(Type type, Properties properties) {
        super(VoltajeArmor.ANTIRRADIACION, type, properties.durability(type.getDurability(12)));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Quita un 25 % de la radiación").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("Con las 4 piezas puestas la radiación no te hace nada").withStyle(ChatFormatting.DARK_GRAY));
    }
}
