package com.voltaje.infeccion.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un objeto con un par de líneas que explican para qué sirve. */
public class TextoItem extends Item {

    private final String[] lineas;

    public TextoItem(Properties p, String... lineas) {
        super(p);
        this.lineas = lineas;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        for (String l : lineas)
            t.add(Component.literal(l).withStyle(ChatFormatting.GRAY));
    }
}
