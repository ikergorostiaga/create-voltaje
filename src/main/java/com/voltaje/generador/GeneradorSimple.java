package com.voltaje.generador;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.solar.PanelSolarBlockEntity.SolarEnergy;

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

/** Base de los generadores sencillos (turbina, paneles): calculan cuánto dan y lo sueltan a lo que tengan pegado. */
public abstract class GeneradorSimple extends SmartBlockEntity implements IHaveGoggleInformation, TieneEnergia {

    protected final SolarEnergy energy;
    protected int generando = 0;
    private int calcularTimer = 0, syncTimer = 0;

    protected GeneradorSimple(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacidad) {
        super(type, pos, state);
        this.energy = new SolarEnergy(capacidad);
    }

    /** FE por tick que da ahora (se llama cada 10 ticks). */
    protected abstract int calcular();

    protected abstract String nombre();

    /** Por qué no genera (para las gafas). */
    protected abstract String motivoParado();

    /** Por qué caras suelta la energía. */
    protected boolean saleHacia(Direction d) {
        return true;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        if (--calcularTimer <= 0) {
            calcularTimer = 10;
            generando = calcular();
            BloqueConBE.activa(level, worldPosition, generando > 0);
        }
        energy.generate(generando);
        for (Direction d : Direction.values()) {
            if (energy.getEnergyStored() <= 0)
                break;
            if (!saleHacia(d))
                continue;
            IEnergyStorage t = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (t != null && t.canReceive())
                energy.extractEnergy(t.receiveEnergy(energy.getEnergyStored(), false), false);
        }
        setChanged();
        if (++syncTimer >= 20) {
            syncTimer = 0;
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        if (generando > 0)
            tooltip.add(Component.literal("    Generando: " + generando + " FE/t").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    " + motivoParado()).withStyle(ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energia", energy.getEnergyStored());
        tag.putInt("Generando", generando);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energia"));
        generando = tag.getInt("Generando");
    }
}
