package com.voltaje.robot;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.vehiculo.VehiculoRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El robot apagado y guardado: clic derecho en el suelo para ponerlo. Se carga en el cargador. */
public class RobotItem extends Item implements ObjetoConEnergia {

    public RobotItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.ROBOT_CAPACIDAD);
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
            RobotEntity r = new RobotEntity(VehiculoRegistro.ROBOT.get(), level);
            r.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, ctx.getPlayer() != null ? ctx.getPlayer().getYRot() + 180 : 0, 0);
            r.setEnergia(ObjetoConEnergia.energia(ctx.getItemInHand()));
            if (ctx.getPlayer() != null)
                r.setDueno(ctx.getPlayer().getUUID());
            if (ctx.getItemInHand().has(net.minecraft.core.component.DataComponents.CUSTOM_NAME))
                r.setCustomName(ctx.getItemInHand().getHoverName());
            level.addFreshEntity(r);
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
        tooltip.add(Component.literal("Clic derecho en el suelo para encenderlo").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Te sigue, recoge objetos y pelea con los monstruos").withStyle(ChatFormatting.DARK_GRAY));
    }
}
