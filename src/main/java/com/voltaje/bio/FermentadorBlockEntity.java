package com.voltaje.bio;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;
import com.voltaje.hidrogeno.VoltajeFluidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * Fermentador: convierte plantas (todo lo que vale para el compostador) en biocombustible. Lo que más vale en el
 * compostador, más combustible da. Lo suelta solo al generador o a las tuberías que tenga pegadas.
 */
public class FermentadorBlockEntity extends MaquinaGranja {

    public static final int TANQUE = 8000;
    private int progreso = 0;
    private final FluidTank tanque = new FluidTank(TANQUE, f -> f.getFluid().isSame(VoltajeFluidos.BIOCOMBUSTIBLE.get())) {
        @Override
        protected void onContentsChanged() {
            setChanged();
        }
    };

    /** Desde fuera solo se puede sacar. */
    private final IFluidHandler vistaFluidos = new IFluidHandler() {
        public int getTanks() { return 1; }
        public FluidStack getFluidInTank(int t) { return tanque.getFluid(); }
        public int getTankCapacity(int t) { return TANQUE; }
        public boolean isFluidValid(int t, FluidStack s) { return false; }
        public int fill(FluidStack s, FluidAction a) { return 0; }
        public FluidStack drain(FluidStack s, FluidAction a) { return tanque.drain(s, a); }
        public FluidStack drain(int n, FluidAction a) { return tanque.drain(n, a); }
    };

    public FermentadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 20_000, 1, 0);
    }

    public IFluidHandler getFluidHandler() {
        return vistaFluidos;
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return ComposterBlock.COMPOSTABLES.getFloat(stack.getItem()) > 0;
    }

    private int mbDe(ItemStack stack) {
        return Math.max(1, Math.round(ComposterBlock.COMPOSTABLES.getFloat(stack.getItem()) * VoltajeConfig.get(VoltajeConfig.FERMENTADOR_MB_POR_PLANTA)));
    }

    @Override
    protected void trabajar(ServerLevel level) {
        if (level.getGameTime() % 10 == 0)
            empujar(level);
        ItemStack s = items.getStackInSlot(0);
        trabajando = false;
        if (s.isEmpty() || TANQUE - tanque.getFluidAmount() < mbDe(s)) {
            progreso = 0;
            return;
        }
        if (!gastar(VoltajeConfig.get(VoltajeConfig.FERMENTADOR_FE_PER_TICK)))
            return;
        trabajando = true;
        if (++progreso < VoltajeConfig.get(VoltajeConfig.FERMENTADOR_TICKS))
            return;
        progreso = 0;
        tanque.fill(new FluidStack(VoltajeFluidos.BIOCOMBUSTIBLE.get(), mbDe(s)), IFluidHandler.FluidAction.EXECUTE);
        items.extractItem(0, 1, false);
    }

    private void empujar(ServerLevel level) {
        for (Direction d : Direction.values()) {
            if (tanque.isEmpty())
                return;
            IFluidHandler otro = level.getCapability(Capabilities.FluidHandler.BLOCK, worldPosition.relative(d), d.getOpposite());
            if (otro == null || otro == vistaFluidos || level.getBlockEntity(worldPosition.relative(d)) instanceof FermentadorBlockEntity)
                continue;
            int metido = otro.fill(tanque.getFluid().copyWithAmount(Math.min(tanque.getFluidAmount(), 500)), IFluidHandler.FluidAction.EXECUTE);
            if (metido > 0)
                tanque.drain(metido, IFluidHandler.FluidAction.EXECUTE);
        }
    }

    @Override
    public int getProgresoGui() {
        return progreso;
    }

    @Override
    public int getProgresoMaxGui() {
        return VoltajeConfig.get(VoltajeConfig.FERMENTADOR_TICKS);
    }

    @Override
    public int getTanqueGui() {
        return tanque.getFluidAmount() * 1000 / TANQUE;
    }

    @Override
    protected String nombre() {
        return "Fermentador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        tooltip.add(Component.literal("    Biocombustible: " + tanque.getFluidAmount() + " / " + TANQUE + " mB").withStyle(ChatFormatting.YELLOW));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Tanque", tanque.writeToNBT(registries, new CompoundTag()));
        tag.putInt("Progreso", progreso);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        tanque.readFromNBT(registries, tag.getCompound("Tanque"));
        progreso = tag.getInt("Progreso");
    }
}
