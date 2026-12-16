package com.voltaje.generador;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.MaquinaConGui;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.ItemStackHandler;

public class GeneradorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui, TieneEnergia {

    public static final int CAPACITY = 50_000;

    private final GenEnergy energy = new GenEnergy(CAPACITY);
    private final ItemStackHandler fuel = new ItemStackHandler(1) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.getBurnTime(RecipeType.SMELTING) > 0;
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
        }
    };
    private int burnTime = 0;
    private int burnTotal = 0;
    private int syncTimer = 0;

    public GeneradorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IItemHandler getItemHandler(@Nullable Direction side) {
        return fuel;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int rate = VoltajeConfig.get(VoltajeConfig.GENERADOR_FE_PER_TICK);

        // Enciende otro combustible si se ha acabado y aún cabe energía
        if (burnTime <= 0 && energy.getEnergyStored() + rate <= energy.getMaxEnergyStored()) {
            ItemStack stack = fuel.getStackInSlot(0);
            int time = stack.getBurnTime(RecipeType.SMELTING);
            if (time > 0) {
                burnTime = burnTotal = time;
                ItemStack remainder = stack.getCraftingRemainingItem();
                stack.shrink(1);
                if (stack.isEmpty() && !remainder.isEmpty())
                    fuel.setStackInSlot(0, remainder); // p. ej. el cubo vacío de la lava
                else
                    fuel.setStackInSlot(0, stack);
            }
        }
        boolean burning = burnTime > 0;
        if (burning) {
            burnTime--;
            energy.generate(rate);
        }

        // Reparte por todas las caras menos la de delante
        Direction front = getBlockState().getValue(GeneradorBlock.FACING);
        for (Direction side : Direction.values()) {
            if (side == front || energy.getEnergyStored() <= 0)
                continue;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int sent = target.receiveEnergy(energy.getEnergyStored(), false);
            energy.extractEnergy(sent, false);
        }

        BlockState state = getBlockState();
        if (state.getValue(GeneradorBlock.LIT) != burning)
            level.setBlockAndUpdate(worldPosition, state.setValue(GeneradorBlock.LIT, burning));
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    public void dropContents() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    fuel.getStackInSlot(0));
    }

    // --- Pantalla ---
    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public int getProgresoGui() {
        return Math.min(Short.MAX_VALUE, burnTime);
    }

    @Override
    public int getProgresoMaxGui() {
        return Math.min(Short.MAX_VALUE, burnTotal);
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return fuel;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Generador de combustión").withStyle(ChatFormatting.WHITE));
        if (burnTime > 0)
            tooltip.add(Component.literal("    Generando: " + VoltajeConfig.get(VoltajeConfig.GENERADOR_FE_PER_TICK)
                    + " FE/t (" + burnTime / 20 + " s)").withStyle(ChatFormatting.GOLD));
        else
            tooltip.add(Component.literal("    Sin combustible").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Burn", burnTime);
        compound.putInt("BurnTotal", burnTotal);
        compound.put("Fuel", fuel.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        burnTime = compound.getInt("Burn");
        burnTotal = compound.getInt("BurnTotal");
        if (compound.contains("Fuel"))
            fuel.deserializeNBT(registries, compound.getCompound("Fuel"));
    }

    public static class GenEnergy extends EnergyStorage {
        public GenEnergy(int capacity) {
            super(capacity, 0, capacity);
        }

        public void generate(int amount) {
            energy = Math.min(capacity, energy + amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
