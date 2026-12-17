package com.voltaje.hidrogeno;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Generador de hidrógeno: quema el hidrógeno que le llega por tuberías y suelta energía por todas sus caras. */
public class GeneradorHidrogenoBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 8000;
    private int generando = 0;
    private final FluidTank hidrogeno = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.HIDROGENO.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Las máquinas solo pueden sacarle energía (no meterle). */
    private final IEnergyStorage salida = new IEnergyStorage() {
        public int receiveEnergy(int max, boolean sim) { return 0; }
        public int extractEnergy(int max, boolean sim) {
            int n = Math.min(max, energy.getEnergyStored());
            if (!sim)
                energy.consume(n);
            return n;
        }
        public int getEnergyStored() { return energy.getEnergyStored(); }
        public int getMaxEnergyStored() { return energy.getMaxEnergyStored(); }
        public boolean canExtract() { return true; }
        public boolean canReceive() { return false; }
    };

    public GeneradorHidrogenoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 100_000, 0, 0);
    }

    public IFluidHandler getFluidHandler() {
        return hidrogeno;
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return salida;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int mb = VoltajeConfig.get(VoltajeConfig.GEN_HIDROGENO_MB_PER_TICK);
        int fe = VoltajeConfig.get(VoltajeConfig.GEN_HIDROGENO_FE_PER_TICK);
        trabajando = hidrogeno.getFluidAmount() >= mb && energy.getMaxEnergyStored() - energy.getEnergyStored() >= fe;
        generando = trabajando ? fe : 0;
        if (trabajando) {
            hidrogeno.drain(mb, IFluidHandler.FluidAction.EXECUTE);
            energy.setEnergy(energy.getEnergyStored() + fe);
        }
        for (Direction d : Direction.values()) {
            if (energy.getEnergyStored() <= 0)
                break;
            IEnergyStorage t = level.getCapability(Capabilities.EnergyStorage.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (t != null && t.canReceive())
                energy.consume(t.receiveEnergy(energy.getEnergyStored(), false));
        }
        setChanged();
    }

    @Override
    protected String nombre() {
        return "Generador de hidrógeno";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (generando > 0)
            tooltip.add(Component.literal("    Generando: " + generando + " FE/t").withStyle(ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Hidrógeno: " + hidrogeno.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Hidrogeno", hidrogeno.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Generando", generando);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        hidrogeno.readFromNBT(registries, tag.getCompound("Hidrogeno"));
        generando = tag.getInt("Generando");
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo == com.voltaje.item.MejoraItem.Tipo.VELOCIDAD;
    }
}
