package com.voltaje.item;

import java.util.List;

import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Batería portátil: guarda FE en el inventario. Si está activada (clic derecho), va recargando
 * poco a poco las demás herramientas eléctricas del jugador.
 */
public class BateriaPortatilItem extends Item implements ObjetoConEnergia {

    public BateriaPortatilItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public int getCapacidad() {
        return VoltajeConfig.get(VoltajeConfig.BATERIA_PORTATIL_CAPACITY);
    }

    @Override
    public int getMaxTransferencia() {
        return VoltajeConfig.get(VoltajeConfig.BATERIA_PORTATIL_TRANSFER);
    }

    public static boolean activa(ItemStack stack) {
        return stack.getOrDefault(VoltajeComponents.ACTIVA.get(), false);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        boolean on = !activa(stack);
        stack.set(VoltajeComponents.ACTIVA.get(), on);
        if (!level.isClientSide)
            player.displayClientMessage(Component.literal(on ? "Batería portátil: cargando tus herramientas"
                    : "Batería portátil: apagada").withStyle(on ? ChatFormatting.GREEN : ChatFormatting.GRAY), true);
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    /** Se llama cada tick mientras está en el inventario de un jugador. */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !activa(stack) || !(entity instanceof Player player) || level.getGameTime() % 10 != 0)
            return;
        IEnergyStorage self = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (self == null || self.getEnergyStored() <= 0)
            return;
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack other = player.getInventory().getItem(i);
            if (other == stack || other.isEmpty() || other.getItem() instanceof BateriaPortatilItem)
                continue;
            IEnergyStorage target = other.getCapability(Capabilities.EnergyStorage.ITEM);
            if (target == null || !target.canReceive())
                continue;
            int offered = self.extractEnergy(getMaxTransferencia() * 10, true);
            int accepted = target.receiveEnergy(offered, false);
            self.extractEnergy(accepted, false);
        }
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return activa(stack);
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
        tooltip.add(Component.literal(activa(stack) ? "Activada: recarga tus herramientas" : "Clic derecho para activarla")
                .withStyle(ChatFormatting.DARK_GRAY));
    }
}
