package com.voltaje.feria.montana;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un trozo de vía de montaña rusa: el constructor los gasta al poner cada pieza. */
public class TramoItem extends Item {

    public TramoItem(Properties p) {
        super(p);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Se gastan al construir desde la Estación").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Al quitar una pieza vuelven a ti").withStyle(ChatFormatting.DARK_GRAY));
    }
}
