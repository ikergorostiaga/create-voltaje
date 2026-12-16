package com.voltaje.cargador;

import java.util.List;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.HuecoDeCarga;
import com.voltaje.gui.MaquinaConGui;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

public class CargadorBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui, TieneEnergia {

    public static final int CAPACITY = 100_000;

    private final ChargerEnergy energy = new ChargerEnergy(CAPACITY);
    private final HuecoDeCarga carga = new HuecoDeCarga(this::onSlotChanged);
    private int syncTimer = 0;

    public CargadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private void onSlotChanged() {
        setChanged();
        if (level != null && !level.isClientSide)
            sendData();
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public IItemHandlerModifiable getItemHandler() {
        return carga;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;
        int rate = VoltajeConfig.get(VoltajeConfig.CARGADOR_FE_PER_TICK);
        carga.cargar(Math.min(rate, energy.getEnergyStored()), energy::consume);
        setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            sendData();
        }
    }

    public void dropContents() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    carga.getStackInSlot(0));
    }

    @Override
    public int getEnergiaGui() {
        return energy.getEnergyStored();
    }

    @Override
    public int getCapacidadGui() {
        return energy.getMaxEnergyStored();
    }

    @Override
    public IItemHandlerModifiable getItemsGui() {
        return carga;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal("    Cargador").withStyle(ChatFormatting.WHITE));
        ItemStack stack = carga.getStackInSlot(0);
        if (!stack.isEmpty()) {
            IEnergyStorage item = stack.getCapability(Capabilities.EnergyStorage.ITEM);
            tooltip.add(Component.literal("    Cargando: ").append(stack.getHoverName()).withStyle(ChatFormatting.AQUA));
            if (item != null)
                tooltip.add(Component.literal("    " + item.getEnergyStored() + " / " + item.getMaxEnergyStored() + " FE")
                        .withStyle(ChatFormatting.AQUA));
        }
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACITY + " FE")
                .withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.put("Carga", carga.serializeNBT(registries));
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        if (compound.contains("Carga"))
            carga.deserializeNBT(registries, compound.getCompound("Carga"));
    }

    public static class ChargerEnergy extends EnergyStorage {
        public ChargerEnergy(int capacity) {
            super(capacity, 20_000, 0);
        }

        public void consume(int amount) {
            energy = Math.max(0, energy - amount);
        }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
