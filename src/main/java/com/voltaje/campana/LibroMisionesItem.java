package com.voltaje.campana;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** El libro de misiones: clic derecho abre la campaña. */
public class LibroMisionesItem extends Item {

    public LibroMisionesItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide)
            com.voltaje.client.CampanaCliente.abrir();
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.literal("Clic derecho: ver las misiones y recoger los premios").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("También se abre con una tecla (la J, si no la cambias)").withStyle(ChatFormatting.DARK_GRAY));
    }
}
