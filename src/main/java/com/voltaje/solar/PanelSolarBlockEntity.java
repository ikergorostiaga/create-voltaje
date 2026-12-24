package com.voltaje.solar;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.clima.Ambiente;
import com.voltaje.VoltajeConfig;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class PanelSolarBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, com.voltaje.TieneEnergia {

    public static final int CAPACITY = 10_000;
    private final SolarEnergy energy = new SolarEnergy(CAPACITY);
    private int generating = 0;
    private int syncTimer = 0;

    public PanelSolarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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

        // Solo de día, sin lluvia y viendo el cielo
        generating = 0;
        float sol = Ambiente.sol(level);
        if (sol > 0 && level.canSeeSky(worldPosition.above()))
            generating = Math.round(VoltajeConfig.get(VoltajeConfig.SOLAR_FE_PER_TICK) * sol);
        energy.generate(generating);

        // Reparte por abajo y los lados
        for (Direction side : Direction.values()) {
            if (side == Direction.UP || energy.getEnergyStored() <= 0)
                continue;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int sent = target.receiveEnergy(energy.getEnergyStored(), false);
            energy.extractEnergy(sent, false);
        }
        setChanged();
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Panel solar").withStyle(ChatFormatting.WHITE));
        if (generating > 0)
            tooltip.add(Component.literal("    Generando: " + generating + " FE/t").withStyle(ChatFormatting.YELLOW));
        else
            tooltip.add(Component.literal("    Sin sol (noche, lluvia o techo)").withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Generating", generating);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        generating = compound.getInt("Generating");
    }

    /** Batería del panel: solo se puede sacar energía de ella. */
    public static class SolarEnergy extends EnergyStorage {
        public SolarEnergy(int capacity) {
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
