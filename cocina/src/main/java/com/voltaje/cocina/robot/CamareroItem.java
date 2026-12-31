package com.voltaje.cocina.robot;

import java.util.List;

import com.voltaje.cocina.CocinaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El robot camarero guardado: se pone en el suelo cerca de un pase. */
public class CamareroItem extends Item {

    public CamareroItem(Properties p) {
        super(p.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext c) {
        Level l = c.getLevel();
        if (c.getClickedFace() != Direction.UP)
            return InteractionResult.PASS;
        BlockPos p = c.getClickedPos().above();
        if (!l.getBlockState(p).getCollisionShape(l, p).isEmpty())
            return InteractionResult.FAIL;
        if (!l.isClientSide) {
            CamareroEntity e = CocinaRegistro.CAMARERO.get().create(l);
            e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, c.getRotation() + 180, 0);
            e.setYHeadRot(e.getYRot());
            e.setYBodyRot(e.getYRot());
            e.de(c.getItemInHand());
            l.addFreshEntity(e);
            c.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(l.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext c, List<Component> t, TooltipFlag f) {
        t.add(Component.literal("Batería: " + s.getOrDefault(CocinaRegistro.ENERGIA.get(), 0) * 100 / CamareroEntity.CAPACIDAD + " %").withStyle(ChatFormatting.AQUA));
        t.add(Component.literal("Ponlo cerca de un pase con energía: ahí se carga").withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("Con un tinte cambia de color. Agachado, lo recoges").withStyle(ChatFormatting.DARK_GRAY));
    }
}
