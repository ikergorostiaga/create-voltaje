package com.voltaje.espacio.venus;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Como cualquier bloque, pero también se puede poner en mitad del aire, delante de uno. */
public class VejigaItem extends BlockItem {

    public VejigaItem(Block b, Properties p) {
        super(b, p);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        BlockHitResult mira = getPlayerPOVHitResult(level, p, net.minecraft.world.level.ClipContext.Fluid.NONE);
        if (mira.getType() != HitResult.Type.MISS)
            return InteractionResultHolder.pass(s);
        BlockPos b = BlockPos.containing(p.getEyePosition().add(p.getLookAngle().scale(2.6)));
        InteractionResult r = place(new BlockPlaceContext(p, mano, s, new BlockHitResult(b.getCenter(), Direction.UP, b, false)));
        return new InteractionResultHolder<>(r, p.getItemInHand(mano));
    }

    @Override
    public void appendHoverText(ItemStack s, TooltipContext context, List<Component> t, TooltipFlag flag) {
        t.add(Component.literal("Flota: se puede poner en mitad del aire, y se rebota encima").withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
