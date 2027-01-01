package com.voltaje.enjambre.caza;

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

/** El módulo de radio que llevan los cazadores: con él se les borra el rastro. */
public class ModuloItem extends Item {

    public ModuloItem(Properties p) {
        super(p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level l, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        if (com.voltaje.enjambre.ser.Cuerpo.alien(p) == null)
            return InteractionResultHolder.pass(s);
        if (!l.isClientSide && Caza.borrar(p)) {
            s.consume(1, p);
            p.getCooldowns().addCooldown(this, 40);
        }
        return InteractionResultHolder.sidedSuccess(s, l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.translatable("tooltip.voltaje_enjambre.modulo").withStyle(ChatFormatting.GRAY));
    }
}
