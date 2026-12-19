package com.voltaje.vehiculo;

import java.util.List;

import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** La lancha eléctrica en el inventario: se carga en el cargador y se pone en el agua con clic derecho. */
public class LanchaItem extends Item implements ObjetoConEnergia {

    public LanchaItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return LanchaEntity.CAPACIDAD;
    }

    @Override
    public int getMaxTransferencia() {
        return 10_000;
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
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        if (hit.getType() != HitResult.Type.BLOCK)
            return InteractionResultHolder.pass(stack);
        LanchaEntity lancha = new LanchaEntity(VehiculoRegistro.LANCHA.get(), level);
        lancha.setPos(hit.getLocation().x, hit.getLocation().y, hit.getLocation().z);
        lancha.setYRot(player.getYRot());
        if (!level.noCollision(lancha, lancha.getBoundingBox()))
            return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            lancha.setEnergia(ObjetoConEnergia.energia(stack));
            level.addFreshEntity(lancha);
            if (!player.isCreative())
                stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        energyTooltip(stack, tooltip);
        tooltip.add(Component.literal("Clic derecho en el agua para ponerla").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Con energía va casi el doble de rápido que una barca").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("Agachado + clic derecho con una batería portátil: cargarla").withStyle(ChatFormatting.DARK_GRAY));
    }
}
