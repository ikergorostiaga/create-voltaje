package com.voltaje.bateria;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.VoltajeConfig;
import com.voltaje.gui.HuecoDeCarga;
import com.voltaje.gui.MaquinaConGui;
import net.minecraft.world.Containers;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.energy.IEnergyStorage;

public class BateriaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, MaquinaConGui {

    private final BatteryStorage energy;

    /** Lo que ven las máquinas por la cara de salida: solo se puede sacar. */
    private final IEnergyStorage output = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return 0; }
        public int extractEnergy(int max, boolean sim) { return energy.extractEnergy(max, sim); }
        public int getEnergyStored() { return energy.getEnergyStored(); }
        public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
        public boolean canExtract() { return true; }
        public boolean canReceive() { return false; }
    };

    /** Lo que ven las máquinas por el resto de caras: solo se puede meter. */
    private final IEnergyStorage input = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return energy.receiveEnergy(max, sim); }
        public int extractEnergy(int max, boolean sim) { return 0; }
        public int getEnergyStored() { return energy.getEnergyStored(); }
        public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
        public boolean canExtract() { return false; }
        public boolean canReceive() { return true; }
    };

    private final HuecoDeCarga carga = new HuecoDeCarga(this::setChanged);
    private int syncTimer = 0;
    private int lastIn = 0, lastOut = 0;

    public BateriaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        // La batería de litio guarda 10 veces más
        boolean litio = state.getBlock() instanceof BateriaLitioBlock;
        energy = new BatteryStorage(
                VoltajeConfig.get(litio ? VoltajeConfig.BATERIA_LITIO_CAPACITY : VoltajeConfig.BATERIA_CAPACITY),
                VoltajeConfig.get(litio ? VoltajeConfig.BATERIA_LITIO_MAX_TRANSFER : VoltajeConfig.BATERIA_MAX_TRANSFER));
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public IEnergyStorage getEnergyStorage(@Nullable Direction side) {
        if (side == null)
            return energy;
        return side == getBlockState().getValue(BateriaBlock.FACING) ? output : input;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide)
            return;

        int before = energy.getEnergyStored();
        // Empuja la energía por la cara de salida
        Direction out = getBlockState().getValue(BateriaBlock.FACING);
        IEnergyStorage target = level.getCapability(Capabilities.EnergyStorage.BLOCK,
                worldPosition.relative(out), out.getOpposite());
        int sent = 0;
        if (target != null && target.canReceive() && energy.getEnergyStored() > 0) {
            int offered = energy.extractEnergy(energy.getMaxTransfer(), true);
            sent = target.receiveEnergy(offered, false);
            energy.extractEnergy(sent, false);
        }

        // Carga el objeto que haya en su hueco
        if (carga.cargar(Math.min(energy.getEnergyStored(), energy.getMaxTransfer()), n -> energy.extractEnergy(n, false)) > 0)
            sent++;

        // Cambia la textura según lo llena que esté
        int charge = (int) Math.ceil(4.0 * energy.getEnergyStored() / energy.getMaxEnergyStored());
        if (getBlockState().getValue(BateriaBlock.CHARGE) != charge)
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(BateriaBlock.CHARGE, charge));

        if (energy.getEnergyStored() != before || sent > 0)
            setChanged();
        if (++syncTimer >= 10) {
            syncTimer = 0;
            // media de los últimos 10 ticks
            lastOut = energy.takeOut() / 10;
            lastIn = energy.takeIn() / 10;
            sendData();
        }
        if (lastOut > 0 || lastIn > 0)
            com.voltaje.sonido.VoltajeSonidos.cada(level, worldPosition, com.voltaje.sonido.VoltajeSonidos.BATERIA, 40, 0.18f, 1f);
    }

    // --- Pantalla ---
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

    public void dropContents() {
        if (level != null)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    carga.getStackInSlot(0));
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        tooltip.add(Component.literal(getBlockState().getBlock() instanceof BateriaLitioBlock ? "    Batería de litio" : "    Batería").withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Sale por: " + com.voltaje.Direcciones.nombre(getBlockState().getValue(BateriaBlock.FACING)))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Entrando: " + lastIn + " FE/t").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Saliendo: " + lastOut + " FE/t").withStyle(ChatFormatting.GOLD));
        return true;
    }

    /** Al romperla, la batería guarda su energía en el objeto (ver la loot table). */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        CompoundTag tag = new CompoundTag();
        tag.putInt("Energy", energy.getEnergyStored());
        BlockEntity.addEntityType(tag, getType());
        components.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        compound.putInt("Energy", energy.getEnergyStored());
        compound.put("Carga", carga.serializeNBT(registries));
        if (clientPacket) {
            compound.putInt("In", lastIn);
            compound.putInt("Out", lastOut);
        }
    }

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        energy.setEnergy(compound.getInt("Energy"));
        if (compound.contains("Carga"))
            carga.deserializeNBT(registries, compound.getCompound("Carga"));
        if (clientPacket) {
            lastIn = compound.getInt("In");
            lastOut = compound.getInt("Out");
        }
    }

    public static class BatteryStorage extends EnergyStorage {
        private int in = 0, out = 0;

        public BatteryStorage(int capacity, int maxTransfer) {
            super(capacity, maxTransfer, maxTransfer);
        }

        public int getMaxTransfer() {
            return maxExtract;
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int r = super.receiveEnergy(toReceive, simulate);
            if (!simulate)
                in += r;
            return r;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            int r = super.extractEnergy(toExtract, simulate);
            if (!simulate)
                out += r;
            return r;
        }

        int takeIn() { int v = in; in = 0; return v; }
        int takeOut() { int v = out; out = 0; return v; }

        public void setEnergy(int amount) {
            energy = Math.max(0, Math.min(capacity, amount));
        }
    }
}
