package com.voltaje.feria.puesto;

import java.util.List;

import com.voltaje.feria.FeriaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Un globo con helio: con él en la mano se cae despacio, y con uno en cada mano se flota. */
public class GloboItem extends Item {

    public GloboItem(Properties p) {
        super(p);
    }

    public static int color(ItemStack s) {
        return DyeColor.byId(s.getOrDefault(FeriaRegistro.COLOR.get(), 14)).getTextureDiffuseColor() | 0xFF000000;
    }

    /** Cuántos lleva en las manos. */
    public static int lleva(LivingEntity e) {
        return (e.getMainHandItem().getItem() instanceof GloboItem ? 1 : 0) + (e.getOffhandItem().getItem() instanceof GloboItem ? 1 : 0);
    }

    @Override
    public void inventoryTick(ItemStack s, Level l, Entity e, int hueco, boolean elegido) {
        if (!(e instanceof Player p) || s != p.getMainHandItem() && s != p.getOffhandItem() || p.isFallFlying() || p.getAbilities().flying)
            return;
        double tope = lleva(p) > 1 ? -0.06 : -0.16;
        Vec3 v = p.getDeltaMovement();
        if (v.y < tope && !p.isInWater())
            p.setDeltaMovement(v.x, tope, v.z);
        if (v.y < 0)
            p.fallDistance = 0;
    }

    @Override
    public Component getName(ItemStack s) {
        return Component.literal("Globo ").append(Component.translatable("color.minecraft." + DyeColor.byId(s.getOrDefault(FeriaRegistro.COLOR.get(), 14)).getName()));
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("En la mano: caes despacio y sin daño").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con uno en cada mano, casi flotas").withStyle(ChatFormatting.DARK_GRAY));
    }
}
