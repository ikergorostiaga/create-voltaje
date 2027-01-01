package com.voltaje.heroe.traje;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un módulo suelto: se pone en el traje desde la pantalla de la Plataforma de montaje. */
public class ModuloItem extends Item {

    public final Modulo modulo;

    public ModuloItem(Properties p, Modulo modulo) {
        super(p);
        this.modulo = modulo;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal(modulo.cuenta).withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Se pone en la Plataforma de montaje").withStyle(ChatFormatting.DARK_GRAY));
    }
}
