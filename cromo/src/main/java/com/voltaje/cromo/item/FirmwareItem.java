package com.voltaje.cromo.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Un programa que mejora un implante en la mesa de herrería. */
public class FirmwareItem extends Item {

    private final String de, a;

    public FirmwareItem(Properties properties, String de, String a) {
        super(properties);
        this.de = de;
        this.a = a;
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("En la mesa de herrería, con una placa de cromo,").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("convierte " + de + " en " + a).withStyle(ChatFormatting.GRAY));
    }
}
