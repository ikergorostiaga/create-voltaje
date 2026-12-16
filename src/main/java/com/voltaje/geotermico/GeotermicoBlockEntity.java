package com.voltaje.geotermico;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.solar.PanelSolarBlockEntity.SolarEnergy;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class GeotermicoBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    public static final int CAPACITY = 50_000;

    private final SolarEnergy energy = new SolarEnergy(CAPACITY);
    /** Calor de la lava que tiene alrededor: 4 por cada fuente, 2 por lava que fluye, 1 por bloque de magma. */
    private int calor = 0;
    private int generating = 0;
    private int syncTimer = 0;
    private int checkTimer = 0;

    public GeotermicoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    private int medirCalor() {
        int total = 0;
        for (Direction d : Direction.values()) {
            BlockPos p = worldPosition.relative(d);
            FluidState fluid = level.getFluidState(p);
            if (fluid.is(FluidTags.LAVA))
                total += fluid.isSource() ? 4 : 2;
            else if (level.getBlockState(p).is(Blocks.MAGMA_BLOCK))
                total += 1;
        }
        return total;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        if (checkTimer-- <= 0) {
            checkTimer = 20;
            calor = medirCalor();
        }
        generating = calor * VoltajeConfig.get(VoltajeConfig.GEOTERMICO_FE_POR_LAVA) / 4;
        energy.generate(generating);

        for (Direction side : Direction.values()) {
            if (energy.getEnergyStored() <= 0)
                break;
            IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                    worldPosition.relative(side), side.getOpposite());
            if (target == null || !target.canReceive())
                continue;
            int sent = target.receiveEnergy(energy.getEnergyStored(), false);
            energy.extractEnergy(sent, false);
        }

        boolean lit = generating > 0;
        BlockState state = getBlockState();
        if (state.getValue(GeotermicoBlock.LIT) != lit)
            level.setBlockAndUpdate(worldPosition, state.setValue(GeotermicoBlock.LIT, lit));
        setChanged();
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Generador geotérmico").withStyle(ChatFormatting.WHITE));
        if (generating > 0)
            tooltip.add(Component.literal("    Generando: " + generating + " FE/t").withStyle(ChatFormatting.GOLD));
        else
            tooltip.add(Component.literal("    Sin lava alrededor").withStyle(ChatFormatting.DARK_GRAY));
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
}
