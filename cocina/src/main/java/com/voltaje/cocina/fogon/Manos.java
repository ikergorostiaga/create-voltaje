package com.voltaje.cocina.fogon;

import com.voltaje.cocina.CocinaItems;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** Cosas que hacen todas las máquinas de la cocina con lo que lleva el jugador. */
public final class Manos {

    private Manos() {
    }

    public static void di(Player p, String s, ChatFormatting color) {
        p.displayClientMessage(Component.literal(s).withStyle(color), true);
    }

    public static void dar(Player p, ItemStack s) {
        if (!s.isEmpty())
            p.getInventory().placeItemBackInInventory(s);
    }

    /** Uno de lo que lleva en la mano; en creativo no se gasta. */
    public static ItemStack uno(Player p, ItemStack mano) {
        ItemStack s = mano.copyWithCount(1);
        if (!p.hasInfiniteMaterials())
            mano.shrink(1);
        return s;
    }

    /** Con el gorro de chef puesto cerca, las cosas tardan más en quemarse. */
    public static boolean hayChef(Level l, BlockPos pos) {
        for (Player p : l.players())
            if (p.distanceToSqr(pos.getCenter()) < 49 && p.getItemBySlot(EquipmentSlot.HEAD).is(CocinaItems.GORRO.get()))
                return true;
        return false;
    }
}
