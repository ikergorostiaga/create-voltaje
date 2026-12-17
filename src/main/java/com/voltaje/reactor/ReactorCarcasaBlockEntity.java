package com.voltaje.reactor;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/**
 * La carcasa (y el cristal) del reactor. No hace nada por sí misma: solo pasa el hidrógeno y la energía
 * al controlador. Hace falta que sea un "block entity" porque las tuberías de Create solo se enganchan
 * a bloques que lo tienen. Si el reactor no está montado, se comporta como un depósito vacío y cerrado.
 */
public class ReactorCarcasaBlockEntity extends BlockEntity {

    public ReactorCarcasaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Nullable
    private IFluidHandler tanque() {
        return level == null ? null : ReactorBlockEntity.desdeCarcasa(level, worldPosition, ReactorBlockEntity::getFluidHandler);
    }

    @Nullable
    private IEnergyStorage bateria() {
        return level == null ? null : ReactorBlockEntity.desdeCarcasa(level, worldPosition, ReactorBlockEntity::getEnergyStorage);
    }

    private final IFluidHandler fluidos = new IFluidHandler() {
        public int getTanks() {
            IFluidHandler t = tanque();
            return t == null ? 1 : t.getTanks();
        }

        public FluidStack getFluidInTank(int tank) {
            IFluidHandler t = tanque();
            return t == null ? FluidStack.EMPTY : t.getFluidInTank(tank);
        }

        public int getTankCapacity(int tank) {
            IFluidHandler t = tanque();
            return t == null ? 0 : t.getTankCapacity(tank);
        }

        public boolean isFluidValid(int tank, FluidStack stack) {
            IFluidHandler t = tanque();
            return t != null && t.isFluidValid(tank, stack);
        }

        public int fill(FluidStack resource, FluidAction action) {
            IFluidHandler t = tanque();
            return t == null ? 0 : t.fill(resource, action);
        }

        public FluidStack drain(FluidStack resource, FluidAction action) {
            IFluidHandler t = tanque();
            return t == null ? FluidStack.EMPTY : t.drain(resource, action);
        }

        public FluidStack drain(int maxDrain, FluidAction action) {
            IFluidHandler t = tanque();
            return t == null ? FluidStack.EMPTY : t.drain(maxDrain, action);
        }
    };

    private final IEnergyStorage energia = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) {
            IEnergyStorage b = bateria();
            return b == null ? 0 : b.receiveEnergy(max, sim);
        }

        public int extractEnergy(int max, boolean sim) {
            IEnergyStorage b = bateria();
            return b == null ? 0 : b.extractEnergy(max, sim);
        }

        public int getEnergyStored() {
            IEnergyStorage b = bateria();
            return b == null ? 0 : b.getEnergyStored();
        }

        public int getMaxEnergyStored() {
            IEnergyStorage b = bateria();
            return b == null ? 0 : b.getMaxEnergyStored();
        }

        public boolean canExtract() {
            IEnergyStorage b = bateria();
            return b != null && b.canExtract();
        }

        public boolean canReceive() {
            IEnergyStorage b = bateria();
            return b != null && b.canReceive();
        }
    };

    public IFluidHandler getFluidHandler() {
        return fluidos;
    }

    public IEnergyStorage getEnergyStorage() {
        return energia;
    }
}
