package com.voltaje.feria.choque;

import java.util.List;

import com.voltaje.feria.FeriaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** El coche de choque, para ponerlo en la pista. */
public class AutoChoqueItem extends Item {

    public AutoChoqueItem(Properties p) {
        super(p.stacksTo(8));
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel();
        Vec3 p = c.getClickLocation();
        AutoChoqueEntity a = FeriaRegistro.AUTO.get().create(l);
        if (a == null)
            return InteractionResult.FAIL;
        a.moveTo(p.x, c.getClickedPos().getY() + (c.getClickedFace().getStepY() > 0 ? 1 : 0), p.z, c.getRotation(), 0);
        a.pintar(c.getItemInHand().getOrDefault(FeriaRegistro.COLOR.get(), 14));
        if (!l.noCollision(a, a.getBoundingBox().deflate(0.05).move(0, 0.05, 0)))
            return InteractionResult.FAIL;
        if (!l.isClientSide) {
            l.addFreshEntity(a);
            c.getItemInHand().consume(1, c.getPlayer());
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Ponlo sobre la Pista de choque").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con un tinte se pinta, y a golpes se recoge").withStyle(ChatFormatting.DARK_GRAY));
    }
}
