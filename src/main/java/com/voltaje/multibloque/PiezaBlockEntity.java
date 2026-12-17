package com.voltaje.multibloque;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

/**
 * Pared de un multibloque que pasa objetos, líquidos y energía a su controlador. Hace falta que sea un
 * "block entity" para que las tuberías de Create se enganchen.
 */
public class PiezaBlockEntity extends BlockEntity {

    public PiezaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    private ControladorMultibloque ctrl() {
        return Enlaces.controlador(level, worldPosition, ControladorMultibloque.class);
    }

    @Nullable
    private IItemHandler o() {
        ControladorMultibloque c = ctrl();
        return c == null ? null : c.objetos();
    }

    @Nullable
    private IFluidHandler f() {
        ControladorMultibloque c = ctrl();
        return c == null ? null : c.fluidos();
    }

    @Nullable
    private IEnergyStorage e() {
        ControladorMultibloque c = ctrl();
        return c == null ? null : c.energia();
    }

    private final IItemHandler objetos = new IItemHandler() {
        public int getSlots() {
            IItemHandler h = o();
            return h == null ? 1 : h.getSlots();
        }

        public ItemStack getStackInSlot(int slot) {
            IItemHandler h = o();
            return h == null || slot >= h.getSlots() ? ItemStack.EMPTY : h.getStackInSlot(slot);
        }

        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            IItemHandler h = o();
            return h == null || slot >= h.getSlots() ? stack : h.insertItem(slot, stack, simulate);
        }

        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            IItemHandler h = o();
            return h == null || slot >= h.getSlots() ? ItemStack.EMPTY : h.extractItem(slot, amount, simulate);
        }

        public int getSlotLimit(int slot) {
            IItemHandler h = o();
            return h == null || slot >= h.getSlots() ? 0 : h.getSlotLimit(slot);
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            IItemHandler h = o();
            return h != null && slot < h.getSlots() && h.isItemValid(slot, stack);
        }
    };

    private final IFluidHandler fluidos = new IFluidHandler() {
        public int getTanks() {
            IFluidHandler t = f();
            return t == null ? 1 : t.getTanks();
        }

        public FluidStack getFluidInTank(int tank) {
            IFluidHandler t = f();
            return t == null || tank >= t.getTanks() ? FluidStack.EMPTY : t.getFluidInTank(tank);
        }

        public int getTankCapacity(int tank) {
            IFluidHandler t = f();
            return t == null || tank >= t.getTanks() ? 0 : t.getTankCapacity(tank);
        }

        public boolean isFluidValid(int tank, FluidStack stack) {
            IFluidHandler t = f();
            return t != null && tank < t.getTanks() && t.isFluidValid(tank, stack);
        }

        public int fill(FluidStack resource, FluidAction action) {
            IFluidHandler t = f();
            return t == null ? 0 : t.fill(resource, action);
        }

        public FluidStack drain(FluidStack resource, FluidAction action) {
            IFluidHandler t = f();
            return t == null ? FluidStack.EMPTY : t.drain(resource, action);
        }

        public FluidStack drain(int maxDrain, FluidAction action) {
            IFluidHandler t = f();
            return t == null ? FluidStack.EMPTY : t.drain(maxDrain, action);
        }
    };

    private final IEnergyStorage energia = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) {
            IEnergyStorage b = e();
            return b == null ? 0 : b.receiveEnergy(max, sim);
        }

        public int extractEnergy(int max, boolean sim) {
            IEnergyStorage b = e();
            return b == null ? 0 : b.extractEnergy(max, sim);
        }

        public int getEnergyStored() {
            IEnergyStorage b = e();
            return b == null ? 0 : b.getEnergyStored();
        }

        public int getMaxEnergyStored() {
            IEnergyStorage b = e();
            return b == null ? 0 : b.getMaxEnergyStored();
        }

        public boolean canExtract() {
            IEnergyStorage b = e();
            return b != null && b.canExtract();
        }

        public boolean canReceive() {
            IEnergyStorage b = e();
            return b != null && b.canReceive();
        }
    };

    public IItemHandler getItemHandler() {
        return objetos;
    }

    public IFluidHandler getFluidHandler() {
        return fluidos;
    }

    public IEnergyStorage getEnergyStorage() {
        return energia;
    }
}
