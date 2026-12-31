package com.voltaje.cromo.ciudad;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El paraguas de neón: en la mano, se cae despacio. */
public class ParaguasItem extends Item {

    public ParaguasItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public void inventoryTick(ItemStack s, Level level, Entity e, int casilla, boolean enMano) {
        if (!(e instanceof LivingEntity v) || v.getMainHandItem() != s && v.getOffhandItem() != s || v.isPassenger())
            return;
        Vec3 m = v.getDeltaMovement();
        if (m.y < -0.16 && !v.onGround() && !v.isShiftKeyDown() && !v.isFallFlying())
            v.setDeltaMovement(m.x, -0.16, m.z);
        if (m.y < 0)
            v.resetFallDistance();
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext ctx, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("En la mano, caes despacio y sin daño").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Agachado no frena").withStyle(ChatFormatting.DARK_GRAY));
    }
}
