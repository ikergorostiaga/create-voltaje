package com.voltaje.bomba;

import java.util.List;

import com.simibubi.create.content.fluids.pump.PumpBlockEntity;
import com.voltaje.Direcciones;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * Por dentro es una bomba de Create: le decimos que "gira" a cierta velocidad mientras tiene energía,
 * y Create se encarga de mover los fluidos por las tuberías.
 */
public class BombaElectricaBlockEntity extends PumpBlockEntity implements TieneEnergia {

    public static final int CAPACITY = 20_000;

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACITY, 5_000);
    private boolean running = false;
    private int syncTimer = 0;

    public BombaElectricaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    /** La "velocidad" que ve el sistema de tuberías de Create. */
    @Override
    public float getSpeed() {
        return running ? VoltajeConfig.get(VoltajeConfig.BOMBA_VELOCIDAD) : 0;
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide && running)
            updatePressureChange();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int cost = VoltajeConfig.get(VoltajeConfig.BOMBA_FE_PER_TICK);
        boolean canRun = energy.getEnergyStored() >= cost && !level.hasNeighborSignal(worldPosition);
        if (canRun)
            energy.consume(cost);
        if (canRun != running) {
            running = canRun;
            updatePressureChange();
            BlockState state = getBlockState();
            if (state.hasProperty(BombaElectricaBlock.ACTIVA))
                level.setBlockAndUpdate(worldPosition, state.setValue(BombaElectricaBlock.ACTIVA, running));
        }
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    /** Después de girarla: las tuberías de antes y las de ahora tienen que recalcular por dónde va el fluido. */
    public void alGirar(Direction antes) {
        if (level == null || level.isClientSide)
            return;
        for (Direction d : new Direction[] { antes, antes.getOpposite() }) {
            BlockPos p = worldPosition.relative(d);
            com.simibubi.create.content.fluids.FluidPropagator.propagateChangedPipe(level, p, level.getBlockState(p));
        }
        updatePressureChange();
        sendData();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Bomba eléctrica").withStyle(ChatFormatting.WHITE));
        Direction front = getBlockState().getValue(BombaElectricaBlock.FACING);
        tooltip.add(Component.literal("    Aspira por: " + Direcciones.nombre(front.getOpposite())
                + "  ·  Empuja por: " + Direcciones.nombre(front)).withStyle(ChatFormatting.GRAY));
        int cost = VoltajeConfig.get(VoltajeConfig.BOMBA_FE_PER_TICK);
        if (running)
            tooltip.add(Component.literal("    Bombeando: " + cost + " FE/t").withStyle(ChatFormatting.AQUA));
        else if (level != null && level.hasNeighborSignal(worldPosition))
            tooltip.add(Component.literal("    Apagada por redstone").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal("    Sin energía (necesita " + cost + " FE/t)").withStyle(ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.putBoolean("Running", running);
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        running = compound.getBoolean("Running");
    }
}
