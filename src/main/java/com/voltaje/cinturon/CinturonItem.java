package com.voltaje.cinturon;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * Cinturón de herramientas: llevándolo en el inventario, al empezar a picar un bloque cambia solo a la mejor
 * herramienta que tengas (de la barra o del resto del inventario). No gasta energía.
 */
public class CinturonItem extends Item {

    public CinturonItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    public static boolean lleva(Player p) {
        for (ItemStack s : p.getInventory().items)
            if (s.getItem() instanceof CinturonItem)
                return true;
        return p.getOffhandItem().getItem() instanceof CinturonItem;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Llévalo en el inventario: al picar coges solo la mejor herramienta").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("No cambia si la que llevas ya vale igual").withStyle(ChatFormatting.DARK_GRAY));
    }
}
