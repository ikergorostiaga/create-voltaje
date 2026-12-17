package com.voltaje.hidrogeno;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/** Electrolizador: con energía convierte agua en hidrógeno. Entra agua por tuberías y sale hidrógeno. */
public class ElectrolizadorBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 8000;
    private final FluidTank agua = new FluidTank(TANQUE, f -> f.getFluid().is(FluidTags.WATER)) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };
    private final FluidTank hidrogeno = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.HIDROGENO.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Lo que ven las tuberías: se puede meter agua y sacar hidrógeno. */
    private final IFluidHandler vistaFluidos = new IFluidHandler() {
        public int getTanks() { return 2; }
        public FluidStack getFluidInTank(int tank) { return tank == 0 ? agua.getFluid() : hidrogeno.getFluid(); }
        public int getTankCapacity(int tank) { return TANQUE; }
        public boolean isFluidValid(int tank, FluidStack stack) { return tank == 0 ? agua.isFluidValid(stack) : false; }
        public int fill(FluidStack resource, FluidAction action) { return agua.fill(resource, action); }
        public FluidStack drain(FluidStack resource, FluidAction action) { return hidrogeno.drain(resource, action); }
        public FluidStack drain(int maxDrain, FluidAction action) { return hidrogeno.drain(maxDrain, action); }
    };

    public ElectrolizadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 0, 0);
    }

    public IFluidHandler getFluidHandler() {
        return vistaFluidos;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int mb = VoltajeConfig.get(VoltajeConfig.ELECTROLIZADOR_MB_PER_TICK);
        int fe = VoltajeConfig.get(VoltajeConfig.ELECTROLIZADOR_FE_PER_TICK);
        trabajando = agua.getFluidAmount() >= mb && TANQUE - hidrogeno.getFluidAmount() >= mb && tieneEnergia(fe);
        if (!trabajando)
            return;
        gastar(fe);
        agua.drain(mb, IFluidHandler.FluidAction.EXECUTE);
        hidrogeno.fill(new FluidStack(VoltajeFluidos.HIDROGENO.get(), mb), IFluidHandler.FluidAction.EXECUTE);
    }

    @Override
    protected String nombre() {
        return "Electrolizador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Agua: " + agua.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.BLUE));
        tooltip.add(Component.literal("    Hidrógeno: " + hidrogeno.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.AQUA));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Agua", agua.writeToNBT(registries, new CompoundTag()));
        tag.put("Hidrogeno", hidrogeno.writeToNBT(registries, new CompoundTag()));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        agua.readFromNBT(registries, tag.getCompound("Agua"));
        hidrogeno.readFromNBT(registries, tag.getCompound("Hidrogeno"));
    }
}
