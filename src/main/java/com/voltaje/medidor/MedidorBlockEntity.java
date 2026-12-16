package com.voltaje.medidor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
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
import net.neoforged.neoforge.energy.IEnergyStorage;

public class MedidorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Cuántos ticks se usan para calcular la media. */
    private static final int WINDOW = 20;

    private int counted = 0;
    private int ticks = 0;
    /** FE/t medios en el último segundo. */
    private int flow = 0;
    private long total = 0;
    private boolean busy = false;

    /** Entrada: lo que entra se manda directamente al bloque de delante. */
    private final IEnergyStorage input = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean simulate) {
            return passThrough(max, simulate);
        }
        public int extractEnergy(int max, boolean simulate) { return 0; }
        public int getEnergyStored() { return 0; }
        public int getMaxEnergyStored() { return Integer.MAX_VALUE; }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return true; }
    };

    /** Salida: no acepta nada (solo sirve para que el cable se vea conectado). */
    private static final IEnergyStorage OUTPUT = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean simulate) { return 0; }
        public int extractEnergy(int max, boolean simulate) { return 0; }
        public int getEnergyStored() { return 0; }
        public int getMaxEnergyStored() { return 0; }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return false; }
    };

    public MedidorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Nullable
    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        Direction out = getBlockState().getValue(MedidorBlock.FACING);
        if (side == out)
            return OUTPUT;
        if (side == null || side == out.getOpposite())
            return input;
        return null;
    }

    private int passThrough(int max, boolean simulate) {
        if (level == null || level.isClientSide || busy || max <= 0)
            return 0;
        busy = true;
        try {
            Direction out = getBlockState().getValue(MedidorBlock.FACING);
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(out), out.getOpposite());
            if (target == null || !target.canReceive())
                return 0;
            int accepted = target.receiveEnergy(max, simulate);
            if (!simulate) {
                counted += accepted;
                total += accepted;
            }
            return accepted;
        } finally {
            busy = false;
        }
    }

    /** FE/t que pasaron en la última medida. */
    public int getFlow() {
        return flow;
    }

    /** FE que han pasado en total. */
    public long getTotal() {
        return total;
    }

    public int getRedstoneSignal() {
        if (flow <= 0)
            return 0;
        int max = VoltajeConfig.get(VoltajeConfig.MEDIDOR_REDSTONE_MAX);
        return Math.max(1, Math.min(15, (int) Math.ceil(15.0 * flow / max)));
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (++ticks < WINDOW)
            return;
        ticks = 0;
        int oldSignal = getRedstoneSignal();
        flow = counted / WINDOW;
        counted = 0;

        int max = VoltajeConfig.get(VoltajeConfig.MEDIDOR_REDSTONE_MAX);
        int nivel = flow <= 0 ? 0 : Math.max(1, Math.min(4, (int) Math.ceil(4.0 * flow / max)));
        BlockState state = getBlockState();
        if (state.getValue(MedidorBlock.NIVEL) != nivel)
            level.setBlockAndUpdate(worldPosition, state.setValue(MedidorBlock.NIVEL, nivel));
        if (getRedstoneSignal() != oldSignal)
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Medidor de energía").withStyle(ChatFormatting.WHITE));
        Direction out = getBlockState().getValue(MedidorBlock.FACING);
        tooltip.add(Component.literal("    Entra por: " + com.voltaje.Direcciones.nombre(out.getOpposite())
                + "  ·  Sale por: " + com.voltaje.Direcciones.nombre(out)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Pasando: " + flow + " FE/t").withStyle(ChatFormatting.AQUA));
        tooltip.add(Component.literal("    Total: " + total + " FE").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Señal de redstone: " + getRedstoneSignal()).withStyle(ChatFormatting.RED));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Flow", flow);
        compound.putLong("Total", total);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        flow = compound.getInt("Flow");
        total = compound.getLong("Total");
    }
}
