package com.voltaje.cocina.carta;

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

/** El libro con todas las recetas: enseña qué lleva cada plato, y puede dejar una fija en la pantalla mientras cocinas. */
public class RecetarioItem extends Item {

    public RecetarioItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        if (l.isClientSide)
            com.voltaje.cocina.client.PantallasCocina.recetario();
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(mano), l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Todas las recetas. Fija una y la verás mientras cocinas").withStyle(ChatFormatting.GRAY));
    }
}
