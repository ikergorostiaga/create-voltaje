package com.voltaje.defensa;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un objeto normal con una explicación debajo del nombre. */
public class ItemConTexto extends Item {

    private final String[] lineas;

    public ItemConTexto(Properties properties, String... lineas) {
        super(properties);
        this.lineas = lineas;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        for (int i = 0; i < lineas.length; i++)
            tooltip.add(Component.literal(lineas[i]).withStyle(i == 0 ? ChatFormatting.GRAY : ChatFormatting.DARK_GRAY));
    }
}
