package com.voltaje.dinamo;

import java.util.List;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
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

/**
 * La lógica del dínamo: cada tick convierte la velocidad de giro en FE
 * y la envía a los bloques vecinos que acepten energía.
 */
public class DinamoBlockEntity extends KineticBlockEntity {

    /** FE que puede sacar por cada cara en un tick. */
    public static final int MAX_OUTPUT = 10_000;

    // Cuánto genera y cuánto guarda se cambia en config/voltaje-common.toml
    private final DinamoEnergyStorage energy =
            new DinamoEnergyStorage(VoltajeConfig.get(VoltajeConfig.DINAMO_CAPACITY), MAX_OUTPUT);
    private int lastGenerated = 0;
    /** Cada cuántos ticks se manda la energía al jugador para que las gafas la muestren al día. */
    private int syncTimer = 0;

    public DinamoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        // 1. Generar energía si gira y la red no está sobrecargada
        int generated = 0;
        if (getSpeed() != 0 && !isOverStressed()) {
            generated = (int) (Math.abs(getSpeed()) * VoltajeConfig.get(VoltajeConfig.DINAMO_FE_PER_RPM));
            energy.generate(generated);
        }
        if (generated != lastGenerated) {
            lastGenerated = generated;
            sendData(); // actualiza el texto de las gafas del ingeniero
        }

        // 2. Repartir la energía a los vecinos (todas las caras menos la del eje)
        Direction shaftSide = getBlockState().getValue(DinamoBlock.FACING);
        for (Direction side : Direction.values()) {
            if (side == shaftSide || energy.getEnergyStored() <= 0)
                continue;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int offered = energy.extractEnergy(MAX_OUTPUT, true);
            int accepted = target.receiveEnergy(offered, false);
            energy.extractEnergy(accepted, false);
        }
        if (energy.getEnergyStored() > 0)
            setChanged();
        if (++syncTimer >= 10) { // dos veces por segundo
            syncTimer = 0;
            sendData();
        }
    }

    /** Lo que se ve al mirar el dínamo con las gafas del ingeniero de Create. */
    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        super.addToGoggleTooltip(tooltip, isPlayerSneaking);
        tooltip.add(Component.literal("    Dínamo").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Generando: " + lastGenerated + " FE/t").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putInt("Generated", lastGenerated);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        lastGenerated = compound.getInt("Generated");
    }

    /** Batería que no acepta energía desde fuera, solo la que genera el propio dínamo. */
    public static class DinamoEnergyStorage extends EnergyStorage {
        public DinamoEnergyStorage(int capacity, int maxExtract) {
            super(capacity, 0, maxExtract);
        }

        public void generate(int amount) {
            energy = Math.min(capacity, energy + amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
