package com.voltaje.vehiculo;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El patinete guardado: clic derecho en el suelo para ponerlo. Se carga en el cargador. */
public class PatineteItem extends Item implements ObjetoConEnergia {

    public PatineteItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.PATINETE_CAPACIDAD);
    }

    @Override
    public int getMaxTransferencia() {
        return 5_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
            PatineteEntity e = new PatineteEntity(VehiculoRegistro.PATINETE.get(), level);
            e.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            e.setYRot(ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0);
            e.setEnergia(ObjetoConEnergia.energia(ctx.getItemInHand()));
            level.addFreshEntity(e);
            if (ctx.getPlayer() == null || !ctx.getPlayer().isCreative())
                ctx.getItemInHand().shrink(1);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return barWidth(stack);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return barColor(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Clic derecho en el suelo para ponerlo y otra vez para subirte").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Golpéalo para recogerlo").withStyle(ChatFormatting.DARK_GRAY));
    }
}
