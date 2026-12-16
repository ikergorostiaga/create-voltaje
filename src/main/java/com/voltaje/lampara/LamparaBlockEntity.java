package com.voltaje.lampara;

import java.util.List;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class LamparaBlockEntity extends SmartBlockEntity implements com.voltaje.TieneEnergia {

    public static final int CAPACITY = 2_000;
    /** Para que no parpadee: se apaga solo si lleva este número de ticks sin energía. */
    private static final int GRACE = 10;

    private final LampEnergy energy = new LampEnergy(CAPACITY);
    private int sinEnergia = 0;

    public LamparaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int cost = VoltajeConfig.get(VoltajeConfig.LAMPARA_FE_PER_TICK);
        if (energy.getEnergyStored() >= cost) {
            energy.consume(cost);
            sinEnergia = 0;
        } else {
            sinEnergia++;
        }
        boolean lit = sinEnergia < GRACE;
        BlockState state = getBlockState();
        if (state.getValue(LamparaBlock.LIT) != lit)
            level.setBlockAndUpdate(worldPosition, state.setValue(LamparaBlock.LIT, lit));
        setChanged();
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
    }

    public static class LampEnergy extends EnergyStorage {
        public LampEnergy(int capacity) {
            super(capacity, capacity, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
