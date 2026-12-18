package com.voltaje.vehiculo;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** El coche guardado: clic derecho en el suelo para ponerlo. */
public class CocheItem extends Item implements ObjetoConEnergia {

    public CocheItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return CocheEntity.capacidad();
    }

    @Override
    public int getMaxTransferencia() {
        return 20_000;
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        if (!level.isClientSide) {
            BlockPos p = ctx.getClickedPos().relative(ctx.getClickedFace());
            CocheEntity e = new CocheEntity(VehiculoRegistro.COCHE.get(), level);
            e.setPos(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
            e.setYRot(ctx.getPlayer() != null ? ctx.getPlayer().getYRot() : 0);
            if (!level.noCollision(e, e.getBoundingBox())) {
                if (ctx.getPlayer() != null)
                    ctx.getPlayer().displayClientMessage(Component.literal("No cabe aquí").withStyle(ChatFormatting.RED), true);
                return InteractionResult.FAIL;
            }
            e.setEnergia(ObjetoConEnergia.energia(ctx.getItemInHand()));
            e.cargarMaletero(ctx.getItemInHand().get(DataComponents.CONTAINER));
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
        tooltip.add(Component.literal("Clic derecho en el suelo para ponerlo; clic derecho para subirte (caben 2)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("W/S: acelerar y frenar · A/D: girar · Agachado + clic derecho: maletero").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Golpéalo para recogerlo · Se carga en el Poste de carga").withStyle(ChatFormatting.DARK_GRAY));
    }
}
