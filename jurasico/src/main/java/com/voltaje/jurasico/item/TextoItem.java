package com.voltaje.jurasico.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un objeto que explica para qué sirve. */
public class TextoItem extends Item {

    private final String[] texto;

    public TextoItem(Properties p, String... texto) {
        super(p);
        this.texto = texto;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        for (String x : texto)
            t.add(Component.literal(x).withStyle(ChatFormatting.GRAY));
    }
}
